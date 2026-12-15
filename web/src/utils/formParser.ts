import type {
  DetectedField,
  FormTemplate,
  KnowledgeBase,
  OcrOutcome,
  ScanSourceType,
  UnknownField,
} from '../types';

const BOILERPLATE_MARKERS = [
  'government',
  'revenue department',
  'application for',
  'meeseva',
  'tehsildar office',
  'tahsildar office',
  'affix passport',
  'photo here',
  'declaration',
  'enclosures',
  'signature of applicant',
  'form ic-',
  'i hereby declare',
];

export type RecognizedLine = {
  text: string;
  confidence?: number;
};

export function normalizeForMatching(input: string): string {
  return input
    .toLowerCase()
    .replace(/adhaar/g, 'aadhaar')
    .replace(/aadhar/g, 'aadhaar')
    .replace(/tahsildar/g, 'tehsildar')
    .replace(/['’`._]+/g, ' ')
    .replace(/\s+/g, ' ')
    .trim();
}

function findLabelSeparatorIndex(line: string): number {
  const colonIdx = line.indexOf(':');
  if (colonIdx > 0) return colonIdx;
  const semiIdx = line.indexOf(';');
  if (semiIdx > 0 && semiIdx < line.length - 1) return semiIdx;
  return -1;
}

function cleanPlaceholderUnderscores(input: string): string {
  const stripped = input.replace(/[_]{2,}/g, '').trim();
  return stripped === '-' || stripped === ':' || stripped === ';' ? '' : stripped;
}

function looksLikeUnknownFieldLine(
  rawLine: string,
  labelPart: string,
  hasSeparator: boolean
): boolean {
  if (hasSeparator && labelPart.length >= 3) return true;
  const hasBlankPrompt = rawLine.includes('___') || rawLine.includes('---');
  return hasBlankPrompt && labelPart.replace(/[_-]/g, '').trim().length >= 4;
}

function averageConfidence(a?: number, b?: number): number | undefined {
  if (a !== undefined && b !== undefined) return (a + b) / 2;
  return a !== undefined ? a : b;
}

export function isFieldFilled(field: DetectedField): boolean {
  const trimmed = field.userValue.trim();
  if (!trimmed) return false;
  if (field.definition.inputType === 'digits_12') {
    const digits = trimmed.replace(/\D/g, '');
    return digits.length === 12;
  }
  return true;
}

export function createManualFields(template: FormTemplate): DetectedField[] {
  return template.fields.map((def) => ({
    definition: def,
    ocrExtractedValue: '',
    userValue: '',
    wasDetectedInScan: false,
  }));
}

export function parseOcrDocument(
  rawTextInput: string,
  detailedLinesInput: RecognizedLine[],
  knowledgeBase: KnowledgeBase,
  sourceType: ScanSourceType,
  overallConfidence?: number
): OcrOutcome {
  const raw = rawTextInput.trim();
  const lines: RecognizedLine[] =
    detailedLinesInput.length > 0
      ? detailedLinesInput.filter((l) => l.text.trim().length > 0)
      : raw
          .split(/\r?\n/)
          .map((l) => ({ text: l.trim() }))
          .filter((l) => l.text.length > 0);

  if (!raw || lines.length === 0) {
    return {
      kind: 'error',
      message: 'No printed text detected in this image or input.',
      isEmptyText: true,
    };
  }

  const normalizedFull = normalizeForMatching(raw);
  const supportedForms = knowledgeBase.forms.filter((f) => f.supported);

  let bestForm: FormTemplate | null = null;
  let bestScore = 0;
  let bestKeywordCount = 0;

  for (const form of supportedForms) {
    const keywordHits = form.detectionKeywords.filter((kw) =>
      normalizedFull.includes(normalizeForMatching(kw))
    ).length;
    const aliasHits = form.fields.filter((field) =>
      field.ocrAliases.some((alias) => normalizedFull.includes(normalizeForMatching(alias)))
    ).length;
    const totalScore = keywordHits * 2 + aliasHits * 3;
    if (totalScore > bestScore) {
      bestScore = totalScore;
      bestForm = form;
      bestKeywordCount = keywordHits;
    }
  }

  if (!bestForm || bestScore < 6) {
    const headline = lines[0]?.text.slice(0, 60) || 'Unrecognized Document';
    return {
      kind: 'unsupported',
      rawText: raw,
      detectedHeadline: headline,
      reason: `Found ${bestKeywordCount} matching form keywords. Currently only Income Certificate forms are supported.`,
      sourceType,
    };
  }

  const matchedFieldValues = new Map<
    string,
    { ocrLabel: string; value: string; confidence?: number }
  >();
  const unknownFields: UnknownField[] = [];

  let idx = 0;
  while (idx < lines.length) {
    const current = lines[idx];
    const line = current.text.trim();
    const normalizedLine = normalizeForMatching(line);
    const isBoilerplate = BOILERPLATE_MARKERS.some((m) => normalizedLine.includes(m));

    const separatorIndex = findLabelSeparatorIndex(line);
    const hasSeparator = separatorIndex > 0 && separatorIndex < line.length;
    const labelPart = hasSeparator ? line.slice(0, separatorIndex).trim() : line;
    const valuePartRaw = hasSeparator ? line.slice(separatorIndex + 1).trim() : '';
    const cleanValue = cleanPlaceholderUnderscores(valuePartRaw);
    const normalizedLabel = normalizeForMatching(labelPart);

    const matchedDef = bestForm.fields.find((fieldDef) =>
      fieldDef.ocrAliases.some((alias) => {
        const normAlias = normalizeForMatching(alias);
        return (
          normalizedLabel.includes(normAlias) ||
          (!hasSeparator && normalizedLine.startsWith(normAlias))
        );
      })
    );

    if (matchedDef) {
      let extractedVal = cleanValue;
      let combinedConfidence = current.confidence;

      if (idx + 1 < lines.length) {
        const nextLineObj = lines[idx + 1];
        const nextLine = nextLineObj.text.trim();
        const nextNorm = normalizeForMatching(nextLine);
        const nextHasSep = findLabelSeparatorIndex(nextLine) > 0;
        const nextMatchesKnown = bestForm.fields.some((f) =>
          f.ocrAliases.some((a) => nextNorm.includes(normalizeForMatching(a)))
        );
        const nextIsBoilerplate = BOILERPLATE_MARKERS.some((m) => nextNorm.includes(m));
        const nextIsBlankLine = cleanPlaceholderUnderscores(nextLine).length === 0;

        if (
          !extractedVal &&
          !nextHasSep &&
          !nextMatchesKnown &&
          !nextIsBoilerplate &&
          !nextIsBlankLine &&
          nextLine.length >= 2 &&
          nextLine.length <= 90
        ) {
          extractedVal = cleanPlaceholderUnderscores(nextLine);
          combinedConfidence = averageConfidence(current.confidence, nextLineObj.confidence);
          idx++;
        } else if (
          matchedDef.inputType === 'multiline' &&
          extractedVal.length > 0 &&
          !nextHasSep &&
          !nextMatchesKnown &&
          !nextIsBoilerplate &&
          !nextIsBlankLine &&
          nextLine.length >= 3 &&
          nextLine.length <= 80
        ) {
          extractedVal = `${extractedVal}, ${cleanPlaceholderUnderscores(nextLine)}`;
          combinedConfidence = averageConfidence(current.confidence, nextLineObj.confidence);
          idx++;
        }
      }

      if (!matchedFieldValues.has(matchedDef.id)) {
        matchedFieldValues.set(matchedDef.id, {
          ocrLabel: labelPart,
          value: extractedVal,
          confidence: combinedConfidence,
        });
      }
    } else if (!isBoilerplate && looksLikeUnknownFieldLine(line, labelPart, hasSeparator)) {
      unknownFields.push({
        id: `unknown_${unknownFields.length + 1}`,
        rawLine: line,
        labelGuess: cleanPlaceholderUnderscores(labelPart) || line,
        valueGuess: cleanValue,
        ocrConfidence: current.confidence,
      });
    }
    idx++;
  }

  const detectedFields: DetectedField[] = bestForm.fields.map((def) => {
    const match = matchedFieldValues.get(def.id);
    const extracted = match?.value ?? '';
    return {
      definition: def,
      ocrDetectedLabel: match?.ocrLabel,
      ocrExtractedValue: extracted,
      userValue: extracted,
      wasDetectedInScan: match !== undefined,
      ocrConfidence: match?.confidence,
    };
  });

  const lineConfidences = lines
    .map((l) => l.confidence)
    .filter((c): c is number => typeof c === 'number');
  const computedAvg =
    overallConfidence ??
    (lineConfidences.length > 0
      ? lineConfidences.reduce((sum, c) => sum + c, 0) / lineConfidences.length
      : undefined);

  return {
    kind: 'supported',
    formTemplate: bestForm,
    rawText: raw,
    matchedKeywordsCount: bestKeywordCount,
    averageConfidence: computedAvg,
    detectedFields,
    unknownFields,
    sourceType,
  };
}

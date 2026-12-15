export type AppLanguage = 'en' | 'te' | 'hi';

export type LocalizedText = {
  en: string;
  te: string;
  hi: string;
};

export type AuthorityProfile = {
  id: string;
  name: LocalizedText;
  portalName: string;
  sourceUrl: string;
  lastVerifiedDate: string;
  note: LocalizedText;
};

export type FormFieldDef = {
  id: string;
  required: boolean;
  inputType: 'text' | 'digits_12' | 'multiline' | 'currency' | string;
  ocrAliases: string[];
  label: LocalizedText;
  explanation: LocalizedText;
  example: LocalizedText;
  tip: LocalizedText;
  voiceScript: LocalizedText;
};

export type RequiredDocumentRule = {
  id: string;
  mandatoryRule: string;
  verificationStatus: 'verified' | 'provisional_demo' | string;
  issuingAuthority: string;
  sourceUrl: string;
  lastVerifiedDate: string;
  applicableAuthorityIds: string[];
  title: LocalizedText;
  description: LocalizedText;
  whereToGet: LocalizedText;
};

export type FormTemplate = {
  id: string;
  supported: boolean;
  title: LocalizedText;
  department: LocalizedText;
  description: LocalizedText;
  estimatedTime: LocalizedText;
  detectionKeywords: string[];
  fields: FormFieldDef[];
  requiredDocuments: RequiredDocumentRule[];
};

export type KnowledgeBase = {
  version: string;
  authorityProfiles: AuthorityProfile[];
  forms: FormTemplate[];
};

export type DetectedField = {
  definition: FormFieldDef;
  ocrDetectedLabel?: string;
  ocrExtractedValue: string;
  userValue: string;
  wasDetectedInScan: boolean;
  ocrConfidence?: number;
};

export type UnknownField = {
  id: string;
  rawLine: string;
  labelGuess: string;
  valueGuess: string;
  ocrConfidence?: number;
};

export type ScanSourceType = 'sample_income' | 'sample_receipt' | 'upload' | 'text' | 'manual';

export type OcrOutcome =
  | {
      kind: 'supported';
      formTemplate: FormTemplate;
      rawText: string;
      matchedKeywordsCount: number;
      averageConfidence?: number;
      detectedFields: DetectedField[];
      unknownFields: UnknownField[];
      sourceType: ScanSourceType;
    }
  | {
      kind: 'unsupported';
      rawText: string;
      detectedHeadline: string;
      reason: string;
      sourceType: ScanSourceType;
    }
  | {
      kind: 'error';
      message: string;
      isEmptyText: boolean;
    };

export type DocumentAvailability = 'unchecked' | 'available' | 'unavailable';

export type EvaluatedDocument = {
  rule: RequiredDocumentRule;
  isMandatory: boolean;
  ruleReason: LocalizedText;
  availability: DocumentAvailability;
};

export type ReadinessStatus = 'READY' | 'ALMOST_READY' | 'ACTION_REQUIRED';

export type ReadinessReport = {
  readinessPercent: number;
  status: ReadinessStatus;
  filledRequiredFields: number;
  totalRequiredFields: number;
  availableMandatoryDocs: number;
  totalMandatoryDocs: number;
  missingMandatoryDocs: EvaluatedDocument[];
  missingOptionalDocs: EvaluatedDocument[];
  uncheckedDocs: EvaluatedDocument[];
  incompleteRequiredFields: DetectedField[];
  activeUnknownFieldsCount: number;
  actionSteps: string[];
};

export type ScreenId = 'home' | 'scanner' | 'review' | 'guide' | 'checklist' | 'readiness';

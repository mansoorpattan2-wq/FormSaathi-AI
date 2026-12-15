package com.example.ocr

import com.example.model.DetectedField
import com.example.model.FormTemplate
import com.example.model.KnowledgeBase
import com.example.model.OcrOutcome
import com.example.model.ScanSourceType
import com.example.model.UnknownField
import java.util.Locale

class FormParser {

    private val boilerplateMarkers = listOf(
        "government",
        "revenue department",
        "application for",
        "meeseva",
        "tehsildar office",
        "tahsildar office",
        "affix passport",
        "photo here",
        "declaration",
        "enclosures",
        "signature of applicant",
        "form ic-",
        "i hereby declare"
    )

    fun parse(
        recognized: RecognizedDocument,
        knowledgeBase: KnowledgeBase,
        sourceType: ScanSourceType
    ): OcrOutcome {
        val raw = recognized.rawText.trim()
        val lines = recognized.detailedLines.ifEmpty {
            recognized.orderedLines.map { RecognizedLine(it, null) }
        }
        if (raw.isBlank() || lines.isEmpty()) {
            return OcrOutcome.Error(
                message = "No printed text detected in this image.",
                isEmptyText = true
            )
        }

        val normalizedFull = normalizeForMatching(raw)
        val supportedForms = knowledgeBase.forms.filter { it.supported }

        var bestForm: FormTemplate? = null
        var bestScore = 0
        var bestKeywordCount = 0

        for (form in supportedForms) {
            val keywordHits = form.detectionKeywords.count { kw ->
                normalizedFull.contains(normalizeForMatching(kw))
            }
            val aliasHits = form.fields.count { field ->
                field.ocrAliases.any { alias ->
                    normalizedFull.contains(normalizeForMatching(alias))
                }
            }
            val totalScore = keywordHits * 2 + aliasHits * 3
            if (totalScore > bestScore) {
                bestScore = totalScore
                bestForm = form
                bestKeywordCount = keywordHits
            }
        }

        if (bestForm == null || bestScore < 6) {
            val headline = lines.firstOrNull()?.text?.take(60) ?: "Unrecognized Document"
            return OcrOutcome.UnsupportedForm(
                rawText = raw,
                detectedHeadline = headline,
                reason = "Found $bestKeywordCount matching form keywords. Currently only Income Certificate forms are supported.",
                sourceType = sourceType
            )
        }

        data class MatchedFieldEntry(
            val ocrLabel: String,
            val value: String,
            val confidence: Float?
        )

        val matchedFieldValues = mutableMapOf<String, MatchedFieldEntry>()
        val unknownFields = mutableListOf<UnknownField>()

        var idx = 0
        while (idx < lines.size) {
            val current = lines[idx]
            val line = current.text.trim()
            val normalizedLine = normalizeForMatching(line)

            val isBoilerplate = boilerplateMarkers.any { normalizedLine.contains(it) }

            // Handle colon or semicolon OCR substitution
            val separatorIndex = findLabelSeparatorIndex(line)
            val hasSeparator = separatorIndex in 1 until line.length

            val labelPart = if (hasSeparator) line.substring(0, separatorIndex).trim() else line
            val valuePartRaw = if (hasSeparator) line.substring(separatorIndex + 1).trim() else ""
            val cleanValue = cleanPlaceholderUnderscores(valuePartRaw)
            val normalizedLabel = normalizeForMatching(labelPart)

            val matchedDef = bestForm.fields.firstOrNull { fieldDef ->
                fieldDef.ocrAliases.any { alias ->
                    val normAlias = normalizeForMatching(alias)
                    normalizedLabel.contains(normAlias) ||
                        (!hasSeparator && normalizedLine.startsWith(normAlias))
                }
            }

            if (matchedDef != null) {
                var extractedVal = cleanValue
                var combinedConfidence = current.confidence

                // Look ahead for multi-line values or value placed on the next line
                if (idx + 1 < lines.size) {
                    val nextLineObj = lines[idx + 1]
                    val nextLine = nextLineObj.text.trim()
                    val nextNorm = normalizeForMatching(nextLine)
                    val nextHasSep = findLabelSeparatorIndex(nextLine) > 0
                    val nextMatchesKnown = bestForm.fields.any { f ->
                        f.ocrAliases.any { a -> nextNorm.contains(normalizeForMatching(a)) }
                    }
                    val nextIsBoilerplate = boilerplateMarkers.any { nextNorm.contains(it) }
                    val nextIsBlankLine = cleanPlaceholderUnderscores(nextLine).isBlank()

                    if (extractedVal.isBlank() && !nextHasSep && !nextMatchesKnown && !nextIsBoilerplate && !nextIsBlankLine && nextLine.length in 2..90) {
                        extractedVal = cleanPlaceholderUnderscores(nextLine)
                        combinedConfidence = averageConfidence(current.confidence, nextLineObj.confidence)
                        idx++
                    } else if (matchedDef.inputType == "multiline" && extractedVal.isNotBlank() &&
                        !nextHasSep && !nextMatchesKnown && !nextIsBoilerplate && !nextIsBlankLine && nextLine.length in 3..80
                    ) {
                        extractedVal = "$extractedVal, ${cleanPlaceholderUnderscores(nextLine)}"
                        combinedConfidence = averageConfidence(current.confidence, nextLineObj.confidence)
                        idx++
                    }
                }

                if (!matchedFieldValues.containsKey(matchedDef.id)) {
                    matchedFieldValues[matchedDef.id] = MatchedFieldEntry(
                        ocrLabel = labelPart,
                        value = extractedVal,
                        confidence = combinedConfidence
                    )
                }
            } else if (!isBoilerplate && looksLikeUnknownFieldLine(line, labelPart, hasSeparator)) {
                unknownFields.add(
                    UnknownField(
                        id = "unknown_${unknownFields.size + 1}",
                        rawLine = line,
                        labelGuess = cleanPlaceholderUnderscores(labelPart).ifBlank { line },
                        valueGuess = cleanValue,
                        ocrConfidence = current.confidence
                    )
                )
            }
            idx++
        }

        val detectedFields = bestForm.fields.map { def ->
            val match = matchedFieldValues[def.id]
            val extracted = match?.value ?: ""
            DetectedField(
                definition = def,
                ocrDetectedLabel = match?.ocrLabel,
                ocrExtractedValue = extracted,
                userValue = extracted,
                wasDetectedInScan = match != null,
                ocrConfidence = match?.confidence
            )
        }

        return OcrOutcome.SupportedMatch(
            formTemplate = bestForm,
            rawText = raw,
            matchedKeywordsCount = bestKeywordCount,
            averageConfidence = recognized.averageConfidence,
            detectedFields = detectedFields,
            unknownFields = unknownFields,
            sourceType = sourceType
        )
    }

    private fun normalizeForMatching(input: String): String {
        return input.lowercase(Locale.ROOT)
            .replace("adhaar", "aadhaar")
            .replace("aadhar", "aadhaar")
            .replace("tahsildar", "tehsildar")
            .replace(Regex("['’`._]+"), " ")
            .replace(Regex("\\s+"), " ")
            .trim()
    }

    private fun findLabelSeparatorIndex(line: String): Int {
        val colonIdx = line.indexOf(':')
        if (colonIdx > 0) return colonIdx
        val semiIdx = line.indexOf(';')
        if (semiIdx > 0 && semiIdx < line.length - 1) return semiIdx
        return -1
    }

    private fun looksLikeUnknownFieldLine(
        rawLine: String,
        labelPart: String,
        hasSeparator: Boolean
    ): Boolean {
        if (hasSeparator && labelPart.length >= 3) return true
        // Also catch colonless form prompt lines with blanks like "Ward Number ______"
        val hasBlankPrompt = rawLine.contains("___") || rawLine.contains("---")
        return hasBlankPrompt && labelPart.replace("_", "").replace("-", "").trim().length >= 4
    }

    private fun cleanPlaceholderUnderscores(input: String): String {
        val stripped = input.replace(Regex("[_]{2,}"), "").trim()
        return if (stripped == "-" || stripped == ":" || stripped == ";") "" else stripped
    }

    private fun averageConfidence(a: Float?, b: Float?): Float? {
        return when {
            a != null && b != null -> (a + b) / 2f
            a != null -> a
            else -> b
        }
    }
}

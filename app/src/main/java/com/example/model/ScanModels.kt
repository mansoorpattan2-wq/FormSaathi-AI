package com.example.model

data class DetectedField(
    val definition: FormFieldDefinition,
    val ocrDetectedLabel: String?,
    val ocrExtractedValue: String,
    val userValue: String,
    val wasDetectedInScan: Boolean,
    val ocrConfidence: Float? = null
) {
    val isFilled: Boolean
        get() = userValue.isNotBlank()
}

data class UnknownField(
    val id: String,
    val rawLine: String,
    val labelGuess: String,
    val valueGuess: String,
    val userNote: String = "",
    val dismissed: Boolean = false,
    val ocrConfidence: Float? = null
)

enum class ScanSourceType {
    CAMERA,
    GALLERY,
    SAMPLE_INCOME_FORM,
    SAMPLE_UNSUPPORTED_RECEIPT
}

sealed interface OcrOutcome {
    data object Idle : OcrOutcome
    data class Processing(val sourceLabel: String) : OcrOutcome
    data class SupportedMatch(
        val formTemplate: FormTemplate,
        val rawText: String,
        val matchedKeywordsCount: Int,
        val averageConfidence: Float?,
        val detectedFields: List<DetectedField>,
        val unknownFields: List<UnknownField>,
        val sourceType: ScanSourceType
    ) : OcrOutcome

    data class UnsupportedForm(
        val rawText: String,
        val detectedHeadline: String,
        val reason: String,
        val sourceType: ScanSourceType
    ) : OcrOutcome

    data class Error(
        val message: String,
        val isEmptyText: Boolean = false
    ) : OcrOutcome
}

enum class DocumentAvailability {
    UNCHECKED,
    AVAILABLE,
    UNAVAILABLE
}

data class EvaluatedDocument(
    val rule: RequiredDocumentRule,
    val isMandatory: Boolean,
    val ruleReason: LocalizedText,
    val availability: DocumentAvailability
)

enum class ReadinessStatus {
    READY,
    ALMOST_READY,
    ACTION_REQUIRED
}

data class ReadinessReport(
    val readinessPercent: Int,
    val status: ReadinessStatus,
    val filledRequiredFields: Int,
    val totalRequiredFields: Int,
    val availableMandatoryDocs: Int,
    val totalMandatoryDocs: Int,
    val missingMandatoryDocs: List<EvaluatedDocument>,
    val missingOptionalDocs: List<EvaluatedDocument>,
    val uncheckedDocs: List<EvaluatedDocument>,
    val incompleteRequiredFields: List<DetectedField>,
    val activeUnknownFieldsCount: Int,
    val actionSteps: List<String>
)

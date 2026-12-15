package com.example.viewmodel

import android.app.Application
import android.graphics.Bitmap
import android.net.Uri
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.KnowledgeBaseRepository
import com.example.data.LocalPreferencesRepository
import com.example.data.SampleDocumentGenerator
import com.example.data.SavedFormProgress
import com.example.domain.DocumentValidator
import com.example.model.AppLanguage
import com.example.model.AuthorityProfile
import com.example.model.DetectedField
import com.example.model.DocumentAvailability
import com.example.model.EvaluatedDocument
import com.example.model.FormTemplate
import com.example.model.KnowledgeBase
import com.example.model.OcrOutcome
import com.example.model.ReadinessReport
import com.example.model.ReadinessStatus
import com.example.model.ScanSourceType
import com.example.model.UnknownField
import com.example.ocr.BitmapLoader
import com.example.ocr.FormParser
import com.example.ocr.MlKitOcrEngine
import com.example.ocr.OcrEngine
import com.example.voice.VoiceAssistantManager
import com.example.voice.VoiceUiState
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

data class FormSaathiUiState(
    val isInitializing: Boolean = true,
    val language: AppLanguage = AppLanguage.ENGLISH,
    val hasCompletedOnboarding: Boolean = false,
    val formsCatalog: List<FormTemplate> = emptyList(),
    val authorityProfiles: List<AuthorityProfile> = emptyList(),
    val selectedAuthorityId: String = "tg_meeseva",
    val activeTemplate: FormTemplate? = null,
    val scannedBitmap: Bitmap? = null,
    val ocrOutcome: OcrOutcome = OcrOutcome.Idle,
    val detectedFields: List<DetectedField> = emptyList(),
    val unknownFields: List<UnknownField> = emptyList(),
    val selectedFieldIndex: Int = 0,
    val documentAvailability: Map<String, DocumentAvailability> = emptyMap(),
    val evaluatedDocuments: List<EvaluatedDocument> = emptyList(),
    val readinessReport: ReadinessReport? = null,
    val savedProgress: SavedFormProgress? = null,
    val voiceState: VoiceUiState = VoiceUiState()
)

class FormSaathiViewModel(application: Application) : AndroidViewModel(application) {

    private val knowledgeRepo = KnowledgeBaseRepository(application)
    private val prefsRepo = LocalPreferencesRepository(application)
    private val ocrEngine: OcrEngine = MlKitOcrEngine()
    private val formParser = FormParser()
    private val validator = DocumentValidator()
    private val voiceManager = VoiceAssistantManager(application)

    private var knowledgeBase: KnowledgeBase? = null

    private val _uiState = MutableStateFlow(FormSaathiUiState())
    val uiState: StateFlow<FormSaathiUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            voiceManager.state.collect { vState ->
                _uiState.update { it.copy(voiceState = vState) }
            }
        }
        viewModelScope.launch {
            BitmapLoader.cleanupScanCache(getApplication())
            val kb = knowledgeRepo.getKnowledgeBase()
            knowledgeBase = kb
            val prefs = prefsRepo.preferencesFlow.first()
            voiceManager.updateLanguage(prefs.language)
            voiceManager.setSpeechRate(prefs.speechRate)
            _uiState.update {
                it.copy(
                    isInitializing = false,
                    language = prefs.language,
                    hasCompletedOnboarding = prefs.hasCompletedOnboarding,
                    formsCatalog = kb.forms,
                    authorityProfiles = kb.authorityProfiles,
                    selectedAuthorityId = prefs.authorityId,
                    savedProgress = prefs.savedProgress
                )
            }
        }
        viewModelScope.launch {
            prefsRepo.preferencesFlow.collect { prefs ->
                _uiState.update {
                    it.copy(
                        language = prefs.language,
                        selectedAuthorityId = prefs.authorityId,
                        savedProgress = prefs.savedProgress
                    )
                }
            }
        }
    }

    fun selectAuthority(authorityId: String) {
        _uiState.update { current ->
            recomputeDerived(current.copy(selectedAuthorityId = authorityId))
        }
        viewModelScope.launch {
            prefsRepo.setAuthorityId(authorityId)
        }
    }

    fun selectLanguage(language: AppLanguage) {
        voiceManager.stop()
        voiceManager.updateLanguage(language)
        _uiState.update { current ->
            val updated = current.copy(language = language)
            recomputeDerived(updated)
        }
        viewModelScope.launch {
            prefsRepo.setLanguage(language)
        }
    }

    fun completeOnboarding(language: AppLanguage) {
        voiceManager.stop()
        voiceManager.updateLanguage(language)
        _uiState.update { it.copy(language = language, hasCompletedOnboarding = true) }
        viewModelScope.launch {
            prefsRepo.completeOnboarding(language)
        }
    }

    fun speakWelcomeSample(language: AppLanguage) {
        voiceManager.updateLanguage(language)
        val sample = when (language) {
            AppLanguage.ENGLISH -> "Welcome to FormSaathi. Government forms made simple, in your language."
            AppLanguage.TELUGU -> "ఫారమ్ సాథీకి స్వాగతం. ప్రభుత్వ ఫారాలు ఇప్పుడు మీ భాషలో సులభంగా అర్థమవుతాయి."
            AppLanguage.HINDI -> "फॉर्म साथी में आपका स्वागत है। सरकारी फॉर्म अब आपकी भाषा में आसान।"
        }
        voiceManager.speak(sample, "welcome_${language.code}")
    }

    fun scanSampleIncomeForm() {
        viewModelScope.launch {
            _uiState.update { it.copy(ocrOutcome = OcrOutcome.Processing("Sample Income Certificate")) }
            val bitmap = withContext(Dispatchers.Default) {
                SampleDocumentGenerator.createIncomeCertificateBitmap()
            }
            processBitmapWithOcr(bitmap, ScanSourceType.SAMPLE_INCOME_FORM)
        }
    }

    fun scanSampleUnsupportedReceipt() {
        viewModelScope.launch {
            _uiState.update { it.copy(ocrOutcome = OcrOutcome.Processing("Sample Store Receipt")) }
            val bitmap = withContext(Dispatchers.Default) {
                SampleDocumentGenerator.createUnsupportedReceiptBitmap()
            }
            processBitmapWithOcr(bitmap, ScanSourceType.SAMPLE_UNSUPPORTED_RECEIPT)
        }
    }

    fun scanUri(uri: Uri, sourceType: ScanSourceType) {
        viewModelScope.launch {
            _uiState.update { it.copy(ocrOutcome = OcrOutcome.Processing(sourceType.name)) }
            val bitmap = BitmapLoader.decodeUriSafely(getApplication(), uri)
            BitmapLoader.cleanupScanCache(getApplication())
            if (bitmap == null) {
                _uiState.update {
                    it.copy(
                        ocrOutcome = OcrOutcome.Error(
                            message = "Could not open the selected image. Please try another photo.",
                            isEmptyText = false
                        )
                    )
                }
                return@launch
            }
            processBitmapWithOcr(bitmap, sourceType)
        }
    }

    private suspend fun processBitmapWithOcr(bitmap: Bitmap, sourceType: ScanSourceType) {
        val kb = knowledgeBase ?: knowledgeRepo.getKnowledgeBase().also { knowledgeBase = it }
        _uiState.update { it.copy(scannedBitmap = bitmap) }

        val ocrResult = ocrEngine.recognizeText(bitmap)
        ocrResult.onFailure { err ->
            _uiState.update {
                it.copy(
                    ocrOutcome = OcrOutcome.Error(
                        message = err.localizedMessage ?: "Offline OCR engine failed to process this image.",
                        isEmptyText = false
                    )
                )
            }
            return
        }

        val recognizedDoc = ocrResult.getOrThrow()
        val parsed = formParser.parse(recognizedDoc, kb, sourceType)

        when (parsed) {
            is OcrOutcome.SupportedMatch -> {
                val initialDocs = parsed.formTemplate.requiredDocuments.associate {
                    it.id to DocumentAvailability.UNCHECKED
                }
                _uiState.update { current ->
                    recomputeDerived(
                        current.copy(
                            activeTemplate = parsed.formTemplate,
                            ocrOutcome = parsed,
                            detectedFields = parsed.detectedFields,
                            unknownFields = parsed.unknownFields,
                            selectedFieldIndex = 0,
                            documentAvailability = initialDocs
                        )
                    )
                }
                persistCurrentProgress()
            }

            is OcrOutcome.UnsupportedForm, is OcrOutcome.Error -> {
                _uiState.update {
                    it.copy(
                        ocrOutcome = parsed,
                        detectedFields = emptyList(),
                        unknownFields = emptyList()
                    )
                }
            }

            else -> Unit
        }
    }

    fun openIncomeCertificateTemplateDirectly() {
        viewModelScope.launch {
            val kb = knowledgeBase ?: knowledgeRepo.getKnowledgeBase().also { knowledgeBase = it }
            val template = kb.forms.first { it.id == "income_certificate" }
            val blankFields = template.fields.map { def ->
                DetectedField(
                    definition = def,
                    ocrDetectedLabel = null,
                    ocrExtractedValue = "",
                    userValue = "",
                    wasDetectedInScan = false
                )
            }
            val initialDocs = template.requiredDocuments.associate { it.id to DocumentAvailability.UNCHECKED }
            val outcome = OcrOutcome.SupportedMatch(
                formTemplate = template,
                rawText = "",
                matchedKeywordsCount = 0,
                averageConfidence = null,
                detectedFields = blankFields,
                unknownFields = emptyList(),
                sourceType = ScanSourceType.SAMPLE_INCOME_FORM
            )
            _uiState.update { current ->
                recomputeDerived(
                    current.copy(
                        activeTemplate = template,
                        scannedBitmap = null,
                        ocrOutcome = outcome,
                        detectedFields = blankFields,
                        unknownFields = emptyList(),
                        selectedFieldIndex = 0,
                        documentAvailability = initialDocs
                    )
                )
            }
            persistCurrentProgress()
        }
    }

    fun resumeSavedProgress(): Boolean {
        val saved = _uiState.value.savedProgress ?: return false
        val kb = knowledgeBase ?: return false
        val template = kb.forms.firstOrNull { it.id == saved.formId } ?: return false

        val fields = template.fields.map { def ->
            val savedVal = saved.fieldValues[def.id].orEmpty()
            DetectedField(
                definition = def,
                ocrDetectedLabel = def.label.en,
                ocrExtractedValue = savedVal,
                userValue = savedVal,
                wasDetectedInScan = savedVal.isNotBlank()
            )
        }
        val docs = template.requiredDocuments.associate { rule ->
            val statusStr = saved.docAvailability[rule.id]
            val availability = runCatching {
                DocumentAvailability.valueOf(statusStr ?: DocumentAvailability.UNCHECKED.name)
            }.getOrDefault(DocumentAvailability.UNCHECKED)
            rule.id to availability
        }

        _uiState.update { current ->
            recomputeDerived(
                current.copy(
                    activeTemplate = template,
                    scannedBitmap = null,
                    ocrOutcome = OcrOutcome.SupportedMatch(
                        formTemplate = template,
                        rawText = "Resumed from saved local progress",
                        matchedKeywordsCount = fields.count { it.isFilled },
                        averageConfidence = null,
                        detectedFields = fields,
                        unknownFields = emptyList(),
                        sourceType = ScanSourceType.SAMPLE_INCOME_FORM
                    ),
                    detectedFields = fields,
                    unknownFields = emptyList(),
                    selectedFieldIndex = 0,
                    documentAvailability = docs
                )
            )
        }
        return true
    }

    fun updateFieldValue(fieldId: String, newValue: String) {
        _uiState.update { current ->
            val updatedFields = current.detectedFields.map { field ->
                if (field.definition.id == fieldId) field.copy(userValue = newValue) else field
            }
            recomputeDerived(current.copy(detectedFields = updatedFields))
        }
        persistCurrentProgress()
    }

    fun dismissUnknownField(unknownId: String) {
        _uiState.update { current ->
            val updatedUnknowns = current.unknownFields.map {
                if (it.id == unknownId) it.copy(dismissed = true) else it
            }
            recomputeDerived(current.copy(unknownFields = updatedUnknowns))
        }
    }

    fun selectFieldIndex(index: Int) {
        val size = _uiState.value.detectedFields.size
        if (size == 0) return
        voiceManager.stop()
        _uiState.update { it.copy(selectedFieldIndex = index.coerceIn(0, size - 1)) }
    }

    fun setDocumentAvailability(docId: String, availability: DocumentAvailability) {
        _uiState.update { current ->
            val updatedDocs = current.documentAvailability.toMutableMap().apply {
                put(docId, availability)
            }
            recomputeDerived(current.copy(documentAvailability = updatedDocs))
        }
        persistCurrentProgress()
    }

    fun speakField(field: DetectedField) {
        val lang = _uiState.value.language
        val script = field.definition.voiceScript.get(lang)
        voiceManager.speak(script, "field_${field.definition.id}")
    }

    fun speakDocument(doc: EvaluatedDocument) {
        val lang = _uiState.value.language
        val text = "${doc.rule.title.get(lang)}. ${doc.rule.description.get(lang)}. ${doc.ruleReason.get(lang)}"
        voiceManager.speak(text, "doc_${doc.rule.id}")
    }

    fun speakReadinessReport() {
        val report = _uiState.value.readinessReport ?: return
        val lang = _uiState.value.language
        val statusText = when (report.status) {
            ReadinessStatus.READY -> when (lang) {
                AppLanguage.ENGLISH -> "Your application is ready to submit."
                AppLanguage.TELUGU -> "మీ దరఖాస్తు సమర్పించడానికి సిద్ధంగా ఉంది."
                AppLanguage.HINDI -> "आपका आवेदन जमा करने के लिए तैयार है।"
            }
            ReadinessStatus.ALMOST_READY -> when (lang) {
                AppLanguage.ENGLISH -> "Your application is almost ready with minor gaps."
                AppLanguage.TELUGU -> "మీ దరఖాస్తు దాదాపు సిద్ధంగా ఉంది, చిన్న మార్పులు అవసరం."
                AppLanguage.HINDI -> "आपका आवेदन लगभग तैयार है, कुछ छोटे सुधार बाकी हैं।"
            }
            ReadinessStatus.ACTION_REQUIRED -> when (lang) {
                AppLanguage.ENGLISH -> "Action is required before submission."
                AppLanguage.TELUGU -> "సమర్పించే ముందు కొన్ని పత్రాలు లేదా వివరాలు పూర్తి చేయాలి."
                AppLanguage.HINDI -> "जमा करने से पहले कुछ दस्तावेज़ या विवरण पूरे करने आवश्यक हैं।"
            }
        }
        val scoreLine = when (lang) {
            AppLanguage.ENGLISH -> "Readiness score ${report.readinessPercent} percent."
            AppLanguage.TELUGU -> "సిద్ధత స్కోరు ${report.readinessPercent} శాతం."
            AppLanguage.HINDI -> "तैयारी स्कोर ${report.readinessPercent} प्रतिशत है।"
        }
        val stepsJoined = report.actionSteps.joinToString(separator = ". ")
        voiceManager.speak("$statusText $scoreLine $stepsJoined", "readiness_report")
    }

    fun stopVoice() {
        voiceManager.stop()
    }

    fun setSpeechRate(rate: Float) {
        voiceManager.setSpeechRate(rate)
        viewModelScope.launch {
            prefsRepo.setSpeechRate(rate)
        }
    }

    fun resetCurrentScan() {
        voiceManager.stop()
        _uiState.update {
            it.copy(
                scannedBitmap = null,
                ocrOutcome = OcrOutcome.Idle
            )
        }
    }

    fun buildShareableReportText(): String {
        val state = _uiState.value
        val lang = state.language
        val report = state.readinessReport ?: return ""
        val formTitle = state.activeTemplate?.title?.get(lang) ?: "Income Certificate"
        val authorityName = state.authorityProfiles
            .firstOrNull { it.id == state.selectedAuthorityId }
            ?.name?.get(lang) ?: state.selectedAuthorityId

        val sb = StringBuilder()
        sb.appendLine("FormSaathi — $formTitle")
        sb.appendLine("Authority: $authorityName")
        sb.appendLine("Readiness: ${report.readinessPercent}% (${report.status.name})")
        sb.appendLine("Mandatory Fields: ${report.filledRequiredFields}/${report.totalRequiredFields}")
        sb.appendLine("Mandatory Documents: ${report.availableMandatoryDocs}/${report.totalMandatoryDocs}")
        sb.appendLine()
        sb.appendLine("Document Status:")
        state.evaluatedDocuments.forEach { doc ->
            val mark = when (doc.availability) {
                DocumentAvailability.AVAILABLE -> "[READY]"
                DocumentAvailability.UNAVAILABLE -> "[MISSING]"
                DocumentAvailability.UNCHECKED -> "[UNCHECKED]"
            }
            sb.appendLine("$mark ${doc.rule.title.get(lang)}")
        }
        sb.appendLine()
        sb.appendLine("Next Steps:")
        report.actionSteps.forEachIndexed { idx, step ->
            sb.appendLine("${idx + 1}. $step")
        }
        return sb.toString()
    }

    private fun recomputeDerived(state: FormSaathiUiState): FormSaathiUiState {
        val template = state.activeTemplate ?: return state
        val evaluated = validator.evaluateDocuments(
            template = template,
            fields = state.detectedFields,
            availabilityMap = state.documentAvailability,
            authorityId = state.selectedAuthorityId
        )
        val activeUnknownCount = state.unknownFields.count { !it.dismissed }
        val report = validator.generateReadinessReport(
            language = state.language,
            fields = state.detectedFields,
            evaluatedDocs = evaluated,
            activeUnknownFieldsCount = activeUnknownCount
        )
        return state.copy(
            evaluatedDocuments = evaluated,
            readinessReport = report
        )
    }

    private fun persistCurrentProgress() {
        val state = _uiState.value
        val template = state.activeTemplate ?: return
        val fieldMap = state.detectedFields.associate { it.definition.id to it.userValue }
        viewModelScope.launch {
            prefsRepo.saveFormProgress(
                formId = template.id,
                fieldValues = fieldMap,
                docAvailability = state.documentAvailability
            )
        }
    }

    override fun onCleared() {
        voiceManager.shutdown()
        super.onCleared()
    }
}

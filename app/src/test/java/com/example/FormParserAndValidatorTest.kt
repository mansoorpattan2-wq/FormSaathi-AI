package com.example

import com.example.domain.DocumentValidator
import com.example.model.AppLanguage
import com.example.model.DocumentAvailability
import com.example.model.FormFieldDefinition
import com.example.model.FormTemplate
import com.example.model.KnowledgeBase
import com.example.model.LocalizedText
import com.example.model.OcrOutcome
import com.example.model.ReadinessStatus
import com.example.model.RequiredDocumentRule
import com.example.model.ScanSourceType
import com.example.ocr.FormParser
import com.example.ocr.RecognizedDocument
import com.example.ocr.RecognizedLine
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class FormParserAndValidatorTest {

    private fun sampleKnowledgeBase(): KnowledgeBase {
        val dummyLoc = LocalizedText("en", "te", "hi")
        val fields = listOf(
            FormFieldDefinition(
                id = "applicant_name",
                required = true,
                inputType = "text",
                ocrAliases = listOf("applicant name", "full name"),
                label = LocalizedText("Applicant Name", "పేరు", "नाम"),
                explanation = dummyLoc,
                example = dummyLoc,
                tip = dummyLoc,
                voiceScript = dummyLoc
            ),
            FormFieldDefinition(
                id = "ration_card_number",
                required = false,
                inputType = "text",
                ocrAliases = listOf("ration card", "rice card"),
                label = LocalizedText("Ration Card", "రేషన్ కార్డు", "राशन कार्ड"),
                explanation = dummyLoc,
                example = dummyLoc,
                tip = dummyLoc,
                voiceScript = dummyLoc
            ),
            FormFieldDefinition(
                id = "annual_income",
                required = true,
                inputType = "currency",
                ocrAliases = listOf("annual income", "family income"),
                label = LocalizedText("Annual Income", "వార్షిక ఆదాయం", "वार्षिक आय"),
                explanation = dummyLoc,
                example = dummyLoc,
                tip = dummyLoc,
                voiceScript = dummyLoc
            ),
            FormFieldDefinition(
                id = "purpose",
                required = true,
                inputType = "text",
                ocrAliases = listOf("purpose", "purpose of certificate"),
                label = LocalizedText("Purpose", "ఉద్దేశ్యం", "उद्देश्य"),
                explanation = dummyLoc,
                example = dummyLoc,
                tip = dummyLoc,
                voiceScript = dummyLoc
            )
        )
        val docs = listOf(
            RequiredDocumentRule(
                id = "doc_aadhaar",
                mandatoryRule = "always",
                verificationStatus = "verified",
                issuingAuthority = "State Revenue Department",
                sourceUrl = "https://services.india.gov.in/",
                lastVerifiedDate = "2026-12-01",
                title = dummyLoc,
                description = dummyLoc,
                whereToGet = dummyLoc
            ),
            RequiredDocumentRule(
                id = "doc_ration_card",
                mandatoryRule = "always_or_family",
                verificationStatus = "verified",
                issuingAuthority = "Telangana MeeSeva",
                sourceUrl = "https://ts.meeseva.telangana.gov.in/",
                lastVerifiedDate = "2026-12-01",
                title = dummyLoc,
                description = dummyLoc,
                whereToGet = dummyLoc
            ),
            RequiredDocumentRule(
                id = "doc_bonafide",
                mandatoryRule = "if_student_purpose",
                verificationStatus = "provisional_demo",
                issuingAuthority = "Provisional Rule",
                sourceUrl = "",
                lastVerifiedDate = "2026-12-01",
                title = dummyLoc,
                description = dummyLoc,
                whereToGet = dummyLoc
            )
        )
        return KnowledgeBase(
            version = "1.1",
            forms = listOf(
                FormTemplate(
                    id = "income_certificate",
                    supported = true,
                    title = dummyLoc,
                    department = dummyLoc,
                    description = dummyLoc,
                    estimatedTime = dummyLoc,
                    detectionKeywords = listOf("income certificate", "revenue department", "tehsildar"),
                    fields = fields,
                    requiredDocuments = docs
                )
            )
        )
    }

    @Test
    fun parserExtractsKnownFieldsConfidenceAndUnknownFields() {
        val parser = FormParser()
        val kb = sampleKnowledgeBase()
        val detailed = listOf(
            RecognizedLine("GOVERNMENT REVENUE DEPARTMENT", 0.98f),
            RecognizedLine("APPLICATION FOR INCOME CERTIFICATE", 0.96f),
            RecognizedLine("Applicant Name: Ramesh Kumar", 0.94f),
            RecognizedLine("Annual Income; 144000", 0.88f),
            RecognizedLine("Purpose of Certificate: College Scholarship", 0.91f),
            RecognizedLine("Mandal Revenue Inspector Code: MRI-08", 0.85f),
            RecognizedLine("Ward Officer Remarks _____", 0.80f)
        )
        val outcome = parser.parse(
            recognized = RecognizedDocument(
                rawText = detailed.joinToString("\n") { it.text },
                orderedLines = detailed.map { it.text },
                detailedLines = detailed,
                averageConfidence = 0.90f
            ),
            knowledgeBase = kb,
            sourceType = ScanSourceType.SAMPLE_INCOME_FORM
        )

        assertTrue(outcome is OcrOutcome.SupportedMatch)
        val match = outcome as OcrOutcome.SupportedMatch
        val applicantField = match.detectedFields.first { it.definition.id == "applicant_name" }
        assertEquals("Ramesh Kumar", applicantField.userValue)
        assertEquals(0.94f, applicantField.ocrConfidence)
        assertEquals("144000", match.detectedFields.first { it.definition.id == "annual_income" }.userValue)
        assertEquals(2, match.unknownFields.size)
        assertEquals("Mandal Revenue Inspector Code", match.unknownFields[0].labelGuess)
    }

    @Test
    fun parserDetectsUnsupportedReceipt() {
        val parser = FormParser()
        val kb = sampleKnowledgeBase()
        val lines = listOf(
            "SRINIVASA SUPER MARKET",
            "TAX INVOICE",
            "Rice 10kg: Rs. 580",
            "Grand Total: Rs. 1219"
        )
        val outcome = parser.parse(
            recognized = RecognizedDocument(lines.joinToString("\n"), lines),
            knowledgeBase = kb,
            sourceType = ScanSourceType.SAMPLE_UNSUPPORTED_RECEIPT
        )
        assertTrue(outcome is OcrOutcome.UnsupportedForm)
    }

    @Test
    fun parserHandlesEmptyOcrText() {
        val parser = FormParser()
        val kb = sampleKnowledgeBase()
        val outcome = parser.parse(
            recognized = RecognizedDocument("", emptyList()),
            knowledgeBase = kb,
            sourceType = ScanSourceType.CAMERA
        )
        assertTrue(outcome is OcrOutcome.Error)
        assertTrue((outcome as OcrOutcome.Error).isEmptyText)
    }

    @Test
    fun validatorSeparatesVerifiedMandatoryAndProvisionalRulesAcrossAuthorities() {
        val parser = FormParser()
        val validator = DocumentValidator()
        val kb = sampleKnowledgeBase()
        val lines = listOf(
            "GOVERNMENT REVENUE DEPARTMENT",
            "APPLICATION FOR INCOME CERTIFICATE",
            "Applicant Name: Ramesh Kumar",
            "Annual Income: 144000",
            "Purpose of Certificate: College Scholarship"
        )
        val match = parser.parse(
            RecognizedDocument(lines.joinToString("\n"), lines),
            kb,
            ScanSourceType.SAMPLE_INCOME_FORM
        ) as OcrOutcome.SupportedMatch

        // Under tg_meeseva, ration card is mandatory; under general_tehsildar without ration number, it is recommended
        val tgDocs = validator.evaluateDocuments(
            template = match.formTemplate,
            fields = match.detectedFields,
            availabilityMap = mapOf(
                "doc_aadhaar" to DocumentAvailability.AVAILABLE,
                "doc_ration_card" to DocumentAvailability.UNAVAILABLE,
                "doc_bonafide" to DocumentAvailability.UNAVAILABLE
            ),
            authorityId = "tg_meeseva"
        )
        assertTrue(tgDocs.first { it.rule.id == "doc_ration_card" }.isMandatory)
        assertFalse(tgDocs.first { it.rule.id == "doc_bonafide" }.isMandatory)

        val reportTg = validator.generateReadinessReport(
            language = AppLanguage.ENGLISH,
            fields = match.detectedFields,
            evaluatedDocs = tgDocs,
            activeUnknownFieldsCount = 0
        )
        assertEquals(ReadinessStatus.ACTION_REQUIRED, reportTg.status)
        assertEquals(75, reportTg.readinessPercent)

        val generalDocs = validator.evaluateDocuments(
            template = match.formTemplate,
            fields = match.detectedFields,
            availabilityMap = mapOf(
                "doc_aadhaar" to DocumentAvailability.AVAILABLE,
                "doc_ration_card" to DocumentAvailability.UNAVAILABLE
            ),
            authorityId = "general_tehsildar"
        )
        assertFalse(generalDocs.first { it.rule.id == "doc_ration_card" }.isMandatory)
    }
}

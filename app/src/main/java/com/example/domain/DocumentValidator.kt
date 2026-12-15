package com.example.domain

import com.example.model.AppLanguage
import com.example.model.DetectedField
import com.example.model.DocumentAvailability
import com.example.model.EvaluatedDocument
import com.example.model.FormTemplate
import com.example.model.LocalizedText
import com.example.model.ReadinessReport
import com.example.model.ReadinessStatus
import com.example.model.RequiredDocumentRule
import java.util.Locale

class DocumentValidator {

    fun evaluateDocuments(
        template: FormTemplate,
        fields: List<DetectedField>,
        availabilityMap: Map<String, DocumentAvailability>,
        authorityId: String = "tg_meeseva"
    ): List<EvaluatedDocument> {
        val valuesById = fields.associate { it.definition.id to it.userValue.trim() }
        val purpose = valuesById["purpose"].orEmpty().lowercase(Locale.ROOT)
        val occupation = valuesById["occupation"].orEmpty().lowercase(Locale.ROOT)
        val annualIncome = valuesById["annual_income"].orEmpty()
        val rationCard = valuesById["ration_card_number"].orEmpty()

        return template.requiredDocuments
            .filter { rule ->
                rule.applicableAuthorityIds.isEmpty() || rule.applicableAuthorityIds.contains(authorityId)
            }
            .map { rule ->
                val (isMandatory, reason) = evaluateRule(
                    rule = rule,
                    purpose = purpose,
                    occupation = occupation,
                    annualIncome = annualIncome,
                    rationCard = rationCard,
                    authorityId = authorityId
                )
                val availability = availabilityMap[rule.id] ?: DocumentAvailability.UNCHECKED
                EvaluatedDocument(
                    rule = rule,
                    isMandatory = isMandatory,
                    ruleReason = reason,
                    availability = availability
                )
            }
    }

    private fun evaluateRule(
        rule: RequiredDocumentRule,
        purpose: String,
        occupation: String,
        annualIncome: String,
        rationCard: String,
        authorityId: String
    ): Pair<Boolean, LocalizedText> {
        return when (rule.mandatoryRule) {
            "always" -> true to LocalizedText(
                en = "Verified baseline requirement for Income Certificate applications.",
                te = "ఆదాయ ధృవీకరణ దరఖాస్తులకు ధృవీకరించబడిన ప్రాథమిక అవసరం.",
                hi = "आय प्रमाण पत्र आवेदन के लिए सत्यापित बुनियादी आवश्यकता।"
            )

            "always_or_family" -> {
                val isTgOrAp = authorityId == "tg_meeseva" || authorityId == "ap_sachivalayam"
                val hasRationNumber = rationCard.isNotBlank() &&
                    !rationCard.contains("not", ignoreCase = true) &&
                    !rationCard.contains("no", ignoreCase = true)
                if (isTgOrAp || hasRationNumber) {
                    true to LocalizedText(
                        en = "Required under selected authority profile (or because a Ration/Rice Card number was entered).",
                        te = "ఎంచుకున్న అధికార సంస్థ ప్రొఫైల్ ప్రకారం (లేదా రేషన్/రైస్ కార్డ్ నంబర్ వల్ల) అవసరం.",
                        hi = "चयनित प्राधिकरण प्रोफ़ाइल (या राशन कार्ड नंबर दर्ज होने) के अनुसार आवश्यक।"
                    )
                } else {
                    false to LocalizedText(
                        en = "Recommended if your household has a Ration Card; otherwise provide Address Proof.",
                        te = "మీ కుటుంబానికి రేషన్ కార్డు ఉంటే జత చేయడం మంచిది; లేకపోతే చిరునామా రుజువు ఇవ్వండి.",
                        hi = "परिवार के पास राशन कार्ड होने पर अनुशंसित; अन्यथा पते का अन्य प्रमाण दें।"
                    )
                }
            }

            "if_income_or_occupation" -> {
                val isSalariedOrBusiness = listOf(
                    "salary", "salaried", "employee", "assistant", "job", "private", "govt", "shop", "business"
                ).any { occupation.contains(it) }
                val hasIncome = annualIncome.any { it.isDigit() }
                if (isSalariedOrBusiness) {
                    true to LocalizedText(
                        en = "Provisional rule: employment/business occupation typically requires salary slip or income proof.",
                        te = "తాత్కాలిక నియమం: ఉద్యోగం/వ్యాపారం ఉన్నందున జీతం స్లిప్ లేదా ఆదాయ రుజువు అవసరం కావచ్చు.",
                        hi = "अस्थायी नियम: नौकरी/व्यापार के लिए प्रायः वेतन पर्ची या आय प्रमाण मांगा जाता है।"
                    )
                } else if (hasIncome) {
                    false to LocalizedText(
                        en = "Provisional rule: carry supporting income proof if requested during field verification.",
                        te = "తాత్కాలిక నియమం: తనిఖీ సమయంలో అడిగితే చూపడానికి ఆదాయ రుజువు సిద్ధంగా ఉంచుకోండి.",
                        hi = "अस्थायी नियम: यदि सत्यापन के समय मांगा जाए तो आय का प्रमाण साथ रखें।"
                    )
                } else {
                    false to LocalizedText(
                        en = "Provisional rule: depends on occupation and annual income details.",
                        te = "తాత్కాలిక నియమం: వృత్తి మరియు ఆదాయ వివరాలపై ఆధారపడి ఉంటుంది.",
                        hi = "अस्थायी नियम: व्यवसाय और वार्षिक आय विवरण पर निर्भर करता है।"
                    )
                }
            }

            "if_student_purpose" -> {
                val isEducationPurpose = listOf(
                    "scholar", "college", "school", "fee", "reimbursement", "student", "education", "study"
                ).any { purpose.contains(it) }
                if (isEducationPurpose) {
                    false to LocalizedText(
                        en = "Provisional recommendation: Purpose mentions Scholarship/College—carry Bonafide/Fee Receipt if requested locally.",
                        te = "తాత్కాలిక సూచన: స్కాలర్‌షిప్/కళాశాల ఉద్దేశ్యం ఉన్నందున స్థానికంగా అడిగితే బోనఫైడ్ సిద్ధంగా ఉంచుకోండి.",
                        hi = "अस्थायी सुझाव: उद्देश्य में छात्रवृत्ति/कॉलेज है—स्थानीय स्तर पर मांगे जाने पर बोनाफाइड साथ रखें।"
                    )
                } else {
                    false to LocalizedText(
                        en = "Provisional rule: only relevant if applying for student scholarship or fee reimbursement.",
                        te = "తాత్కాలిక నియమం: విద్యార్థి స్కాలర్‌షిప్ కోసం దరఖాస్తు చేస్తేనే ఉపయోగపడుతుంది.",
                        hi = "अस्थायी नियम: केवल छात्रवृत्ति या शुल्क प्रतिपूर्ति के लिए प्रासंगिक।"
                    )
                }
            }

            else -> false to LocalizedText(
                en = "Supporting document.",
                te = "సహాయక పత్రం.",
                hi = "सहायक दस्तावेज़।"
            )
        }
    }

    fun generateReadinessReport(
        language: AppLanguage,
        fields: List<DetectedField>,
        evaluatedDocs: List<EvaluatedDocument>,
        activeUnknownFieldsCount: Int
    ): ReadinessReport {
        val requiredFields = fields.filter { it.definition.required }
        val incompleteRequired = requiredFields.filter { !it.isFilled }
        val filledRequiredCount = requiredFields.size - incompleteRequired.size

        val mandatoryDocs = evaluatedDocs.filter { it.isMandatory }
        val availableMandatoryDocs = mandatoryDocs.count { it.availability == DocumentAvailability.AVAILABLE }
        val missingMandatoryDocs = mandatoryDocs.filter { it.availability == DocumentAvailability.UNAVAILABLE }
        val missingOptionalDocs = evaluatedDocs.filter { !it.isMandatory && it.availability == DocumentAvailability.UNAVAILABLE }
        val uncheckedDocs = evaluatedDocs.filter { it.availability == DocumentAvailability.UNCHECKED }

        val fieldScore = if (requiredFields.isEmpty()) 50f else (filledRequiredCount.toFloat() / requiredFields.size) * 50f
        val docScore = if (mandatoryDocs.isEmpty()) 50f else (availableMandatoryDocs.toFloat() / mandatoryDocs.size) * 50f
        val rawPercent = (fieldScore + docScore).toInt().coerceIn(0, 100)

        val status = when {
            incompleteRequired.isEmpty() &&
                missingMandatoryDocs.isEmpty() &&
                mandatoryDocs.all { it.availability == DocumentAvailability.AVAILABLE } -> ReadinessStatus.READY
            missingMandatoryDocs.isEmpty() && incompleteRequired.size <= 1 -> ReadinessStatus.ALMOST_READY
            else -> ReadinessStatus.ACTION_REQUIRED
        }

        val actionSteps = buildActionSteps(
            language = language,
            incompleteFields = incompleteRequired,
            missingMandatoryDocs = missingMandatoryDocs,
            uncheckedMandatoryCount = mandatoryDocs.count { it.availability == DocumentAvailability.UNCHECKED },
            activeUnknownCount = activeUnknownFieldsCount
        )

        return ReadinessReport(
            readinessPercent = rawPercent,
            status = status,
            filledRequiredFields = filledRequiredCount,
            totalRequiredFields = requiredFields.size,
            availableMandatoryDocs = availableMandatoryDocs,
            totalMandatoryDocs = mandatoryDocs.size,
            missingMandatoryDocs = missingMandatoryDocs,
            missingOptionalDocs = missingOptionalDocs,
            uncheckedDocs = uncheckedDocs,
            incompleteRequiredFields = incompleteRequired,
            activeUnknownFieldsCount = activeUnknownFieldsCount,
            actionSteps = actionSteps
        )
    }

    private fun buildActionSteps(
        language: AppLanguage,
        incompleteFields: List<DetectedField>,
        missingMandatoryDocs: List<EvaluatedDocument>,
        uncheckedMandatoryCount: Int,
        activeUnknownCount: Int
    ): List<String> {
        val steps = mutableListOf<String>()
        incompleteFields.forEach { field ->
            val label = field.definition.label.get(language)
            steps.add(
                when (language) {
                    AppLanguage.ENGLISH -> "Fill in mandatory field: $label"
                    AppLanguage.TELUGU -> "తప్పనిసరి ఫీల్డ్ నింపండి: $label"
                    AppLanguage.HINDI -> "अनिवार्य कॉलम भरें: $label"
                }
            )
        }
        missingMandatoryDocs.forEach { doc ->
            val title = doc.rule.title.get(language)
            val where = doc.rule.whereToGet.get(language)
            steps.add(
                when (language) {
                    AppLanguage.ENGLISH -> "Obtain missing document: $title ($where)"
                    AppLanguage.TELUGU -> "లేని పత్రాన్ని సిద్ధం చేయండి: $title ($where)"
                    AppLanguage.HINDI -> "अनुपलब्ध दस्तावेज़ प्राप्त करें: $title ($where)"
                }
            )
        }
        if (uncheckedMandatoryCount > 0) {
            steps.add(
                when (language) {
                    AppLanguage.ENGLISH -> "Confirm availability of $uncheckedMandatoryCount unchecked mandatory document(s) in the checklist."
                    AppLanguage.TELUGU -> "చెక్‌లిస్ట్‌లో ఇంకా తనిఖీ చేయని $uncheckedMandatoryCount తప్పనిసరి పత్రాలను నిర్ధారించండి."
                    AppLanguage.HINDI -> "चेकलिस्ट में $uncheckedMandatoryCount अपरीक्षित अनिवार्य दस्तावेज़ों की पुष्टि करें।"
                }
            )
        }
        if (activeUnknownCount > 0) {
            steps.add(
                when (language) {
                    AppLanguage.ENGLISH -> "Verify $activeUnknownCount unrecognized form line(s) at the Revenue / Citizen Service desk before submission."
                    AppLanguage.TELUGU -> "సమర్పించే ముందు కౌంటర్‌లో $activeUnknownCount గుర్తించని ఫారం అంశాలను నిర్ధారించుకోండి."
                    AppLanguage.HINDI -> "जमा करने से पहले काउंटर पर $activeUnknownCount अज्ञात पंक्तियों की पुष्टि करें।"
                }
            )
        }
        if (steps.isEmpty()) {
            steps.add(
                when (language) {
                    AppLanguage.ENGLISH -> "Everything looks complete! Carry originals and photocopies to your Revenue / Citizen Service counter."
                    AppLanguage.TELUGU -> "అన్నీ సిద్ధంగా ఉన్నాయి! అసలు పత్రాలు మరియు జిరాక్స్ కాపీలతో మీ సేవా కేంద్రానికి వెళ్లండి."
                    AppLanguage.HINDI -> "सब कुछ तैयार है! मूल दस्तावेज़ और फोटोकॉपी लेकर अपने जनसेवा या तहसील कार्यालय जाएं।"
                }
            )
        }
        return steps
    }
}

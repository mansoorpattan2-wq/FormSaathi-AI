package com.example.model

import com.squareup.moshi.JsonClass

@JsonClass(generateAdapter = true)
data class LocalizedText(
    val en: String,
    val te: String,
    val hi: String
) {
    fun get(language: AppLanguage): String = when (language) {
        AppLanguage.ENGLISH -> en
        AppLanguage.TELUGU -> te
        AppLanguage.HINDI -> hi
    }
}

@JsonClass(generateAdapter = true)
data class AuthorityProfile(
    val id: String,
    val name: LocalizedText,
    val portalName: String,
    val sourceUrl: String,
    val lastVerifiedDate: String,
    val note: LocalizedText
)

@JsonClass(generateAdapter = true)
data class KnowledgeBase(
    val version: String,
    val authorityProfiles: List<AuthorityProfile> = emptyList(),
    val forms: List<FormTemplate>
)

@JsonClass(generateAdapter = true)
data class FormTemplate(
    val id: String,
    val supported: Boolean,
    val title: LocalizedText,
    val department: LocalizedText,
    val description: LocalizedText,
    val estimatedTime: LocalizedText,
    val detectionKeywords: List<String>,
    val fields: List<FormFieldDefinition>,
    val requiredDocuments: List<RequiredDocumentRule>
)

@JsonClass(generateAdapter = true)
data class FormFieldDefinition(
    val id: String,
    val required: Boolean,
    val inputType: String,
    val ocrAliases: List<String>,
    val label: LocalizedText,
    val explanation: LocalizedText,
    val example: LocalizedText,
    val tip: LocalizedText,
    val voiceScript: LocalizedText
)

@JsonClass(generateAdapter = true)
data class RequiredDocumentRule(
    val id: String,
    val mandatoryRule: String,
    val verificationStatus: String = "provisional_demo",
    val issuingAuthority: String = "State Revenue Department",
    val sourceUrl: String = "",
    val lastVerifiedDate: String = "",
    val applicableAuthorityIds: List<String> = emptyList(),
    val title: LocalizedText,
    val description: LocalizedText,
    val whereToGet: LocalizedText
)

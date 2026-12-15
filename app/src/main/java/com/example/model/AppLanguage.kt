package com.example.model

import java.util.Locale

enum class AppLanguage(
    val code: String,
    val nativeName: String,
    val englishName: String,
    val shortCode: String,
    val ttsLocale: Locale
) {
    ENGLISH(
        code = "en",
        nativeName = "English",
        englishName = "English",
        shortCode = "EN",
        ttsLocale = Locale("en", "IN")
    ),
    TELUGU(
        code = "te",
        nativeName = "తెలుగు",
        englishName = "Telugu",
        shortCode = "తె",
        ttsLocale = Locale("te", "IN")
    ),
    HINDI(
        code = "hi",
        nativeName = "हिन्दी",
        englishName = "Hindi",
        shortCode = "हि",
        ttsLocale = Locale("hi", "IN")
    );

    companion object {
        fun fromCode(code: String?): AppLanguage =
            entries.firstOrNull { it.code == code } ?: ENGLISH
    }
}

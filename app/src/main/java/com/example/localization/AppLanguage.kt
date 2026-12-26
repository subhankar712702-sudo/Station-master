package com.example.localization

import java.util.Locale

enum class AppLanguage(val code: String, val nativeLabel: String, val locale: Locale) {
    ENGLISH("EN", "English", Locale.forLanguageTag("en-IN")),
    BENGALI("BN", "বাংলা", Locale.forLanguageTag("bn-IN")),
    HINDI("HI", "हिन्दी", Locale.forLanguageTag("hi-IN"));

    companion object {
        fun fromCode(code: String): AppLanguage =
            entries.firstOrNull { it.code.equals(code, ignoreCase = true) } ?: ENGLISH
    }
}

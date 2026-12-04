package com.example.data

import java.util.Locale

enum class AppLanguage(
    val code: String,
    val displayCode: String,
    val nativeName: String
) {
    EN(code = "en", displayCode = "EN", nativeName = "English"),
    VI(code = "vi", displayCode = "VI", nativeName = "Tiếng Việt"),
    ID(code = "id", displayCode = "ID", nativeName = "Bahasa Indonesia"),
    ZH_CN(code = "zh-CN", displayCode = "ZH-CN", nativeName = "简体中文");

    companion object {
        fun fromCode(raw: String?): AppLanguage? {
            if (raw.isNullOrBlank()) return null
            val normalized = raw.trim().lowercase(Locale.ROOT)
            return when {
                normalized == "vi" || normalized.startsWith("vi-") -> VI
                normalized == "id" || normalized == "in" || normalized.startsWith("id-") || normalized.startsWith("in-") -> ID
                normalized.startsWith("zh") -> {
                    if (normalized.contains("hant") || normalized.contains("tw") || normalized.contains("hk") || normalized.contains("mo")) {
                        null
                    } else {
                        ZH_CN
                    }
                }
                normalized == "en" || normalized.startsWith("en-") -> EN
                else -> null
            }
        }

        fun resolveSystemLanguage(locale: Locale = Locale.getDefault()): AppLanguage {
            val lang = locale.language.lowercase(Locale.ROOT)
            val country = locale.country.lowercase(Locale.ROOT)
            val script = locale.script.lowercase(Locale.ROOT)
            return when {
                lang == "vi" -> VI
                lang == "id" || lang == "in" -> ID
                lang == "zh" -> {
                    if (script == "hant" || country in setOf("tw", "hk", "mo")) EN else ZH_CN
                }
                lang == "en" -> EN
                else -> EN
            }
        }
    }
}

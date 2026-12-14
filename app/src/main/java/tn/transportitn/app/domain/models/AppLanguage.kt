package tn.transportitn.app.domain.models

enum class AppLanguage(val tag: String) {
    FRENCH("fr"),
    ARABIC("ar"),
    ENGLISH("en");

    companion object {
        fun fromTag(tag: String?): AppLanguage? = AppLanguage.entries.firstOrNull { it.tag == tag }
    }
}
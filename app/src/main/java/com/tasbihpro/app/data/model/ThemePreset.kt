package com.tasbihpro.app.data.model

enum class ThemePreset(val label: String, val accent: Long, val paper: Long) {
    Emerald("Emerald Mosque", 0xFF166452, 0xFFF8F7F1),
    Indigo("Midnight Indigo", 0xFF414F88, 0xFFF4F3FA),
    Parchment("Warm Parchment", 0xFF884F36, 0xFFFBF4E6),
    Sand("Desert Sand", 0xFF765D33, 0xFFF6EFE2),
    Minimal("AMOLED Minimal", 0xFF80CBC4, 0xFF000000)
}
enum class Night { System, Light, Dark, AMOLED }

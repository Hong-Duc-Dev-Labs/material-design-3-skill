package com.md3eval.studio

enum class ThemeMode(val label: String) {
    SYSTEM("System"),
    LIGHT("Light"),
    DARK("Dark"),
}

enum class Accent(val label: String, val description: String) {
    PLUM("Plum", "Warm purple accent"),
    OCEAN("Ocean", "Teal blue accent"),
    FOREST("Forest", "Deep green accent"),
}

enum class FontSize(val label: String, val description: String, val scale: Float) {
    PERCENT_100("100%", "Default text size", 1f),
    PERCENT_125("125%", "Larger text", 1.25f),
    PERCENT_150("150%", "Largest text", 1.5f),
}

enum class ProfilePreset(val label: String) {
    WORK("Work"),
    PERSONAL("Personal"),
    TRAVEL("Travel"),
}

data class SettingsUiState(
    val accountName: String = "Hong Duc",
    val accountEmail: String = "hongduc@example.com",
    val preset: ProfilePreset = ProfilePreset.WORK,
    val themeMode: ThemeMode = ThemeMode.SYSTEM,
    val dynamicColor: Boolean = true,
    val accent: Accent = Accent.PLUM,
    val fontSize: FontSize = FontSize.PERCENT_100,
    val notifications: Boolean = true,
    val practiceReminders: Boolean = true,
    val weeklySummary: Boolean = false,
    val cacheMb: Int = 84,
)

data class ProfileValidation(
    val nameError: String?,
    val emailError: String?,
) {
    val isValid: Boolean get() = nameError == null && emailError == null
}

fun validateProfile(name: String, email: String): ProfileValidation {
    val trimmedName = name.trim()
    val trimmedEmail = email.trim()
    val nameError = if (trimmedName.isEmpty()) "Enter a display name" else null
    val emailError = when {
        trimmedEmail.isEmpty() -> "Enter an email address"
        !trimmedEmail.contains("@") -> "Email must contain @"
        else -> null
    }
    return ProfileValidation(nameError = nameError, emailError = emailError)
}

fun resolveDarkTheme(mode: ThemeMode, systemDark: Boolean): Boolean = when (mode) {
    ThemeMode.SYSTEM -> systemDark
    ThemeMode.LIGHT -> false
    ThemeMode.DARK -> true
}

fun shouldUseDynamicColor(dynamicColor: Boolean, supportsDynamicColor: Boolean): Boolean =
    dynamicColor && supportsDynamicColor

fun formatCacheSize(sizeMb: Int): String = "${sizeMb.coerceAtLeast(0)} MB"

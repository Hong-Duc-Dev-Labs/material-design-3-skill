package com.md3eval.studio

import androidx.compose.runtime.saveable.Saver
import androidx.compose.runtime.saveable.listSaver

enum class ThemeMode(val label: String, val supporting: String) {
    System("System", "Follow device setting"),
    Light("Light", "Always use light theme"),
    Dark("Dark", "Always use dark theme"),
}

enum class AccentOption(val label: String, val supporting: String) {
    Plum("Plum", "Warm violet palette"),
    Ocean("Ocean", "Deep blue palette"),
    Forest("Forest", "Grove green palette"),
}

enum class FontSizeOption(val label: String, val scale: Float, val supporting: String) {
    Default("100%", 1f, "Default text size"),
    Large("125%", 1.25f, "Comfortable reading"),
    Larger("150%", 1.5f, "Extra large text"),
}

enum class ProfilePreset(val label: String, val profileName: String, val email: String) {
    Work("Work", "Hong Duc", "hongduc@example.com"),
    Personal("Personal", "Hong Duc", "hongduc.personal@example.com"),
    Travel("Travel", "Hong Duc", "hongduc.travel@example.com"),
}

data class Profile(val name: String, val email: String)

data class ProfileErrors(
    val name: String? = null,
    val email: String? = null,
) {
    val hasErrors: Boolean get() = name != null || email != null
}

data class SettingsState(
    val profile: Profile = Profile("Hong Duc", "hongduc@example.com"),
    val preset: ProfilePreset = ProfilePreset.Work,
    val themeMode: ThemeMode = ThemeMode.System,
    val dynamicColor: Boolean = true,
    val accent: AccentOption = AccentOption.Plum,
    val fontSize: FontSizeOption = FontSizeOption.Default,
    val notifications: Boolean = true,
    val practiceReminders: Boolean = true,
    val weeklySummary: Boolean = false,
    val cacheSizeMb: Int = 84,
) {
    val cacheLabel: String get() = "$cacheSizeMb MB"

    val appearanceSummary: String
        get() = buildString {
            append(themeMode.label)
            append(" · ")
            append(if (dynamicColor) "Dynamic color" else accent.label)
            append(" · ")
            append(fontSize.label)
        }
}

object SnackbarMessages {
    const val SAVED = "Settings saved"
    const val SAVED_AS_COPY = "Saved a copy"
    const val SETTINGS_JSON_EXPORTED = "Settings JSON exported"
    const val EXPORT_STARTED = "Export started"
    const val CACHE_CLEARED = "Cache cleared"
    const val PROFILE_UPDATED = "Profile updated"
}

fun validateProfile(name: String, email: String): ProfileErrors {
    val trimmedName = name.trim()
    val trimmedEmail = email.trim()
    val nameError = if (trimmedName.isEmpty()) "Enter a display name" else null
    val emailError = when {
        trimmedEmail.isEmpty() -> "Enter an email address"
        !trimmedEmail.contains("@") -> "Email must include @"
        else -> null
    }
    return ProfileErrors(name = nameError, email = emailError)
}

fun SettingsState.withPreset(preset: ProfilePreset): SettingsState =
    copy(preset = preset, profile = Profile(preset.profileName, preset.email))

/** Returns an updated state only when both fields are valid; otherwise the state is unchanged. */
fun SettingsState.saveProfile(name: String, email: String): SettingsState {
    if (validateProfile(name, email).hasErrors) return this
    return copy(profile = Profile(name.trim(), email.trim()))
}

fun SettingsState.clearCache(): SettingsState = copy(cacheSizeMb = 0)

enum class SaveBranch { Expressive, Fallback }

val SettingsStateSaver: Saver<SettingsState, Any> = listSaver(
    save = { state ->
        listOf(
            state.profile.name,
            state.profile.email,
            state.preset.name,
            state.themeMode.name,
            state.dynamicColor,
            state.accent.name,
            state.fontSize.name,
            state.notifications,
            state.practiceReminders,
            state.weeklySummary,
            state.cacheSizeMb,
        )
    },
    restore = { values ->
        SettingsState(
            profile = Profile(values[0] as String, values[1] as String),
            preset = ProfilePreset.valueOf(values[2] as String),
            themeMode = ThemeMode.valueOf(values[3] as String),
            dynamicColor = values[4] as Boolean,
            accent = AccentOption.valueOf(values[5] as String),
            fontSize = FontSizeOption.valueOf(values[6] as String),
            notifications = values[7] as Boolean,
            practiceReminders = values[8] as Boolean,
            weeklySummary = values[9] as Boolean,
            cacheSizeMb = values[10] as Int,
        )
    },
)

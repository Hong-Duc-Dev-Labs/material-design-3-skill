package com.md3eval.app.ui

import android.util.Log
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.foundation.focusable
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.md3eval.app.BranchInfo
import com.md3eval.app.SaveWithOptions
import com.md3eval.app.state.AccentOption
import com.md3eval.app.state.FontSizeOption
import com.md3eval.app.state.ProfilePresets
import com.md3eval.app.state.ProfileValidation
import com.md3eval.app.state.SettingsState
import com.md3eval.app.state.ThemeMode
import com.md3eval.app.state.validateProfile

@Composable
fun SettingsScreen(
    settings: SettingsState,
    onSettingsChange: (SettingsState) -> Unit,
    snackbar: SnackbarController,
    modifier: Modifier = Modifier,
) {
    var saveMenuOpen by remember { mutableStateOf(false) }
    var showProfile by remember { mutableStateOf(false) }
    var showClearCache by remember { mutableStateOf(false) }
    val editProfileFocus = remember { FocusRequester() }
    var restoreProfileFocus by remember { mutableStateOf(false) }
    var editProfileFocused by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        Log.i(
            "Md3Eval",
            "save_branch=${BranchInfo.TIER} symbols=${BranchInfo.SAVE_SYMBOLS} componentSet=${BranchInfo.SAVE_COMPONENT_SET} motion=${BranchInfo.MOTION_SOURCE}",
        )
    }
    LaunchedEffect(showProfile, restoreProfileFocus) {
        if (!showProfile && restoreProfileFocus) {
            // The dialog window dismisses asynchronously; retry until the button
            // actually holds focus so keyboard/D-pad users are not stranded.
            repeat(60) {
                withFrameNanos { }
                editProfileFocus.requestFocus()
                if (editProfileFocused) {
                    restoreProfileFocus = false
                    return@LaunchedEffect
                }
            }
            restoreProfileFocus = false
        }
    }

    Box(modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        Column(
            Modifier
                .widthIn(max = 720.dp)
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(16.dp)
                .testTag("settings_content"),
        ) {
            Text(
                text = "Studio Settings",
                style = MaterialTheme.typography.headlineMedium,
            )
            Spacer(Modifier.height(4.dp))
            Text(
                text = "Save branch: ${BranchInfo.SAVE_LABEL}",
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.primary,
                modifier = Modifier.testTag("save_branch_label"),
            )
            Spacer(Modifier.height(8.dp))
            SaveWithOptions(
                expanded = saveMenuOpen,
                onExpandedChange = { saveMenuOpen = it },
                onSave = { snackbar.show("Settings saved") },
                onSaveAsCopy = { snackbar.show("Settings saved as copy") },
                onExportJson = { snackbar.show("Exported settings JSON") },
            )

            SectionHeader("Account")
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text(
                        text = settings.name,
                        style = MaterialTheme.typography.titleMedium,
                        modifier = Modifier.testTag("settings_account_name"),
                    )
                    Text(
                        text = settings.email,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.testTag("settings_account_email"),
                    )
                }
                TextButton(
                    onClick = { showProfile = true },
                    modifier = Modifier
                        .focusRequester(editProfileFocus)
                        .onFocusChanged { editProfileFocused = it.isFocused }
                        // Compose 1.12 delegates clickable's focus target, so the
                        // requester needs a direct focusable target in the chain.
                        .focusable()
                        .testTag("edit_profile_button"),
                ) {
                    Text("Edit profile")
                }
            }
            HorizontalDivider()

            SectionHeader("Profile presets")
            ProfilePresets.forEach { preset ->
                ChoiceRow(
                    label = preset,
                    selected = settings.profilePreset == preset,
                    onClick = { onSettingsChange(settings.copy(profilePreset = preset)) },
                    modifier = Modifier.testTag("preset_$preset"),
                )
            }

            SectionHeader("Appearance")
            ThemeMode.entries.forEach { mode ->
                ChoiceRow(
                    label = mode.label,
                    selected = settings.themeMode == mode,
                    onClick = { onSettingsChange(settings.copy(themeMode = mode)) },
                    modifier = Modifier.testTag("theme_${mode.name}"),
                )
            }
            SwitchRow(
                title = "Dynamic color",
                supporting = "Use wallpaper colors on Android 12+; accent fallback otherwise",
                checked = settings.dynamicColor,
                onCheckedChange = { onSettingsChange(settings.copy(dynamicColor = it)) },
                switchModifier = Modifier.testTag("switch_dynamic_color"),
            )
            AccentOption.entries.forEach { accent ->
                ChoiceRow(
                    label = accent.label,
                    selected = settings.accent == accent,
                    onClick = { onSettingsChange(settings.copy(accent = accent)) },
                    modifier = Modifier.testTag("accent_${accent.name}"),
                )
            }
            FontSizeOption.entries.forEach { option ->
                ChoiceRow(
                    label = option.label,
                    selected = settings.fontSize == option,
                    onClick = { onSettingsChange(settings.copy(fontSize = option)) },
                    modifier = Modifier.testTag("font_${option.percent}"),
                )
            }
            Text(
                text = "Preview: ${settings.fontSize.label}",
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.primary,
                modifier = Modifier
                    .padding(top = 4.dp)
                    .testTag("font_preview"),
            )

            SectionHeader("Notifications")
            SwitchRow(
                title = "Notifications",
                supporting = "All app notifications",
                checked = settings.notifications,
                onCheckedChange = { onSettingsChange(settings.copy(notifications = it)) },
                switchModifier = Modifier.testTag("switch_master_notifications"),
            )
            SwitchRow(
                title = "Practice reminders",
                supporting = "Daily practice nudge",
                checked = settings.practiceReminders,
                onCheckedChange = { onSettingsChange(settings.copy(practiceReminders = it)) },
                switchModifier = Modifier.testTag("switch_practice_reminders"),
            )
            SwitchRow(
                title = "Weekly summary",
                supporting = "Sunday recap email",
                checked = settings.weeklySummary,
                onCheckedChange = { onSettingsChange(settings.copy(weeklySummary = it)) },
                switchModifier = Modifier.testTag("switch_weekly_summary"),
            )

            SectionHeader("Data & privacy")
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 56.dp)
                    .clickable { snackbar.show("Export started") }
                    .testTag("export_data_row")
                    .padding(vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(Modifier.weight(1f)) {
                    Text("Export data", style = MaterialTheme.typography.bodyLarge)
                    Text(
                        text = "Export your settings as JSON",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                Text("›", style = MaterialTheme.typography.titleLarge)
            }
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 56.dp)
                    .padding(vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(Modifier.weight(1f).padding(end = 8.dp)) {
                    Text("Clear cache", style = MaterialTheme.typography.bodyLarge)
                    Text(
                        text = "Cached temporary files",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                Text(
                    text = settings.cacheLabel(),
                    style = MaterialTheme.typography.bodyMedium,
                    modifier = Modifier
                        .padding(end = 8.dp)
                        .testTag("settings_cache_value"),
                )
                OutlinedButton(
                    onClick = { showClearCache = true },
                    colors = ButtonDefaults.outlinedButtonColors(
                        contentColor = MaterialTheme.colorScheme.error,
                    ),
                    modifier = Modifier.testTag("clear_cache_button"),
                ) {
                    Text("Clear")
                }
            }

            SectionHeader("About")
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 48.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text("Version", style = MaterialTheme.typography.bodyLarge, modifier = Modifier.weight(1f))
                Text(
                    text = settings.versionLabel,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.testTag("settings_version"),
                )
            }
            Spacer(Modifier.height(24.dp))
        }
    }

    if (showProfile) {
        ProfileDialog(
            initialName = settings.name,
            initialEmail = settings.email,
            onDismiss = {
                showProfile = false
                restoreProfileFocus = true
            },
            onSave = { name, email ->
                onSettingsChange(settings.copy(name = name, email = email))
                showProfile = false
                restoreProfileFocus = true
                snackbar.show("Profile saved")
            },
        )
    }

    if (showClearCache) {
        AlertDialog(
            onDismissRequest = { showClearCache = false },
            title = { Text("Clear cache?") },
            text = { Text("Clear ${settings.cacheLabel()} of cached data?") },
            confirmButton = {
                Button(
                    onClick = {
                        onSettingsChange(settings.copy(cacheMb = 0))
                        showClearCache = false
                        snackbar.show("Cache cleared")
                    },
                    modifier = Modifier.testTag("confirm_clear_cache"),
                ) {
                    Text("Clear")
                }
            },
            dismissButton = {
                TextButton(onClick = { showClearCache = false }) { Text("Cancel") }
            },
        )
    }
}

@Composable
private fun ProfileDialog(
    initialName: String,
    initialEmail: String,
    onDismiss: () -> Unit,
    onSave: (String, String) -> Unit,
) {
    var name by remember { mutableStateOf(initialName) }
    var email by remember { mutableStateOf(initialEmail) }
    var validation by remember { mutableStateOf(ProfileValidation()) }
    val nameFocus = remember { FocusRequester() }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Edit profile") },
        text = {
            Column {
                LaunchedEffect(Unit) {
                    withFrameNanos { }
                    withFrameNanos { }
                    nameFocus.requestFocus()
                }
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("Display name") },
                    isError = validation.nameError != null,
                    supportingText = { validation.nameError?.let { Text(it) } },
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .focusRequester(nameFocus)
                        .testTag("profile_name_field"),
                )
                Spacer(Modifier.height(8.dp))
                OutlinedTextField(
                    value = email,
                    onValueChange = { email = it },
                    label = { Text("Email") },
                    isError = validation.emailError != null,
                    supportingText = { validation.emailError?.let { Text(it) } },
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("profile_email_field"),
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val result = validateProfile(name, email)
                    validation = result
                    if (result.isValid) onSave(name.trim(), email.trim())
                },
                modifier = Modifier.testTag("profile_save"),
            ) {
                Text("Save")
            }
        },
        dismissButton = {
            TextButton(
                onClick = onDismiss,
                modifier = Modifier.testTag("profile_cancel"),
            ) {
                Text("Cancel")
            }
        },
    )
}

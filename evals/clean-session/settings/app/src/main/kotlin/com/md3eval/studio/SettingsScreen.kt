package com.md3eval.studio

import android.os.Build
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.relocation.BringIntoViewRequester
import androidx.compose.foundation.relocation.bringIntoViewRequester
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Create
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.ListItem
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.launch

private data class SectionSpec(
    val title: String,
    val railLabel: String,
    val icon: ImageVector,
)

private val Sections = listOf(
    SectionSpec("Account", "Account", Icons.Default.Person),
    SectionSpec("Appearance", "Style", Icons.Default.Create),
    SectionSpec("Notifications", "Alerts", Icons.Default.Notifications),
    SectionSpec("Data & privacy", "Privacy", Icons.Default.Lock),
    SectionSpec("About", "About", Icons.Default.Info),
)

@Composable
fun StudioSettingsApp(
    saveBranch: SaveBranch = SaveBranch.Expressive,
    reducedMotionOverride: Boolean? = null,
) {
    var state by rememberSaveable(stateSaver = SettingsStateSaver) {
        mutableStateOf(SettingsState())
    }
    val reducedMotion = rememberReducedMotion(reducedMotionOverride)
    StudioTheme(
        themeMode = state.themeMode,
        dynamicColor = state.dynamicColor,
        accent = state.accent,
        fontScale = state.fontSize.scale,
    ) {
        SettingsScreen(
            state = state,
            saveBranch = saveBranch,
            reducedMotion = reducedMotion,
            onStateChange = { state = it },
        )
    }
}

@Composable
fun SettingsScreen(
    state: SettingsState,
    saveBranch: SaveBranch,
    reducedMotion: Boolean,
    onStateChange: (SettingsState) -> Unit,
) {
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    val showMessage: (String) -> Unit = { message ->
        scope.launch {
            snackbarHostState.currentSnackbarData?.dismiss()
            snackbarHostState.showSnackbar(message)
        }
    }

    var showProfileDialog by rememberSaveable { mutableStateOf(false) }
    var showClearCacheDialog by rememberSaveable { mutableStateOf(false) }
    var saveMenuExpanded by remember { mutableStateOf(false) }
    var selectedSection by rememberSaveable { mutableStateOf(0) }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.surface,
        snackbarHost = { SnackbarHost(snackbarHostState) },
        bottomBar = {
            SaveBar(
                branch = saveBranch,
                expanded = saveMenuExpanded,
                onExpandedChange = { saveMenuExpanded = it },
                onSave = { showMessage(SnackbarMessages.SAVED) },
                onSaveAsCopy = { showMessage(SnackbarMessages.SAVED_AS_COPY) },
                onExportJson = { showMessage(SnackbarMessages.SETTINGS_JSON_EXPORTED) },
                reducedMotion = reducedMotion,
            )
        },
    ) { innerPadding ->
        BoxWithConstraints(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
        ) {
            val wideLayout = maxWidth >= 840.dp
            val scrollState = rememberScrollState()
            val sectionRequesters = remember { List(Sections.size) { BringIntoViewRequester() } }

            Row(modifier = Modifier.fillMaxSize()) {
                if (wideLayout) {
                    NavigationRail(
                        containerColor = MaterialTheme.colorScheme.surface,
                    ) {
                        Sections.forEachIndexed { index, section ->
                            NavigationRailItem(
                                selected = selectedSection == index,
                                onClick = {
                                    selectedSection = index
                                    scope.launch { sectionRequesters[index].bringIntoView() }
                                },
                                icon = { Icon(section.icon, contentDescription = null) },
                                label = { Text(section.railLabel, maxLines = 1, overflow = TextOverflow.Ellipsis) },
                            )
                        }
                    }
                }

                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight(),
                ) {
                    Column(
                        modifier = Modifier
                            .align(Alignment.TopCenter)
                            .widthIn(max = 720.dp)
                            .fillMaxWidth()
                            .verticalScroll(scrollState)
                            .padding(horizontal = 16.dp)
                            .padding(top = 16.dp, bottom = 24.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Text(
                            text = "Studio Settings",
                            style = MaterialTheme.typography.titleLarge,
                            modifier = Modifier.semantics { heading() },
                        )
                        Text(
                            text = "Manage your profile, appearance, and studio data.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                        ProfileSummaryCard(
                            profile = state.profile,
                            onEditProfile = { showProfileDialog = true },
                        )
                        Spacer(Modifier.size(4.dp))

                        // 1. Account
                        SectionBlock(requester = sectionRequesters[0]) {
                            SectionHeader(Sections[0])
                            SectionContainer {
                                SubHeader("Profile preset")
                                ProfilePreset.entries.forEachIndexed { optionIndex, preset ->
                                    if (optionIndex > 0) InsetDivider()
                                    RadioOptionRow(
                                        label = preset.label,
                                        supporting = preset.email,
                                        selected = state.preset == preset,
                                        onClick = { onStateChange(state.withPreset(preset)) },
                                            tag = "preset_${preset.name}",
                                    )
                                }
                            }
                        }

                        // 2. Appearance
                        SectionBlock(requester = sectionRequesters[1]) {
                            SectionHeader(Sections[1])
                            SectionContainer {
                                AppearancePreview(state)
                                InsetDivider()
                                SubHeader("Theme mode")
                                Column(modifier = Modifier.selectableGroup()) {
                                    ThemeMode.entries.forEachIndexed { optionIndex, mode ->
                                        if (optionIndex > 0) InsetDivider()
                                        RadioOptionRow(
                                            label = mode.label,
                                            supporting = mode.supporting,
                                            selected = state.themeMode == mode,
                                            onClick = { onStateChange(state.copy(themeMode = mode)) },
                                            tag = "theme_${mode.name}",
                                        )
                                    }
                                }
                                InsetDivider()
                                DynamicColorRow(
                                    state = state,
                                    onCheckedChange = { onStateChange(state.copy(dynamicColor = it)) },
                                )
                                InsetDivider()
                                SubHeader("Accent")
                                Column(modifier = Modifier.selectableGroup()) {
                                    AccentOption.entries.forEachIndexed { optionIndex, accent ->
                                        if (optionIndex > 0) InsetDivider()
                                        RadioOptionRow(
                                            label = accent.label,
                                            supporting = accent.supporting,
                                            selected = state.accent == accent,
                                            onClick = { onStateChange(state.copy(accent = accent)) },
                                            tag = "accent_${accent.name}",
                                        )
                                    }
                                }
                                InsetDivider()
                                SubHeader("Font size")
                                Column(modifier = Modifier.selectableGroup()) {
                                    FontSizeOption.entries.forEachIndexed { optionIndex, size ->
                                        if (optionIndex > 0) InsetDivider()
                                        RadioOptionRow(
                                            label = size.label,
                                            supporting = size.supporting,
                                            selected = state.fontSize == size,
                                            onClick = { onStateChange(state.copy(fontSize = size)) },
                                            tag = "font_${size.name}",
                                        )
                                    }
                                }
                            }
                        }

                        // 3. Notifications
                        SectionBlock(requester = sectionRequesters[2]) {
                            SectionHeader(Sections[2])
                            SectionContainer {
                                SwitchRow(
                                    title = "Notifications",
                                    supporting = if (state.notifications) {
                                        "All studio notifications"
                                    } else {
                                        "Notifications are off"
                                    },
                                    checked = state.notifications,
                                    onCheckedChange = { onStateChange(state.copy(notifications = it)) },
                                    icon = Icons.Default.Notifications,
                                    tag = "switch_notifications",
                                )
                                InsetDivider()
                                SwitchRow(
                                    title = "Practice reminders",
                                    supporting = if (state.notifications) {
                                        "Daily reminder to practice"
                                    } else {
                                        "Turn on Notifications to change"
                                    },
                                    checked = state.practiceReminders,
                                    onCheckedChange = { onStateChange(state.copy(practiceReminders = it)) },
                                    enabled = state.notifications,
                                    icon = Icons.Default.Refresh,
                                    tag = "switch_practice_reminders",
                                )
                                InsetDivider()
                                SwitchRow(
                                    title = "Weekly summary",
                                    supporting = if (state.notifications) {
                                        "Sunday progress email"
                                    } else {
                                        "Turn on Notifications to change"
                                    },
                                    checked = state.weeklySummary,
                                    onCheckedChange = { onStateChange(state.copy(weeklySummary = it)) },
                                    enabled = state.notifications,
                                    icon = Icons.Default.Email,
                                    tag = "switch_weekly_summary",
                                )
                            }
                        }

                        // 4. Data & privacy
                        SectionBlock(requester = sectionRequesters[3]) {
                            SectionHeader(Sections[3])
                            SectionContainer {
                                ListItem(
                                    supportingContent = { Text("Download a copy of your studio data") },
                                    leadingContent = {
                                        Icon(Icons.Default.Share, contentDescription = null)
                                    },
                                    trailingContent = {
                                        Icon(
                                            Icons.AutoMirrored.Filled.KeyboardArrowRight,
                                            contentDescription = null,
                                        )
                                    },
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clickable(role = Role.Button) {
                                            showMessage(SnackbarMessages.EXPORT_STARTED)
                                        },
                                ) {
                                    Text("Export data")
                                }
                                InsetDivider()
                                val cacheAvailable = state.cacheSizeMb > 0
                                ListItem(
                                    supportingContent = {
                                        Text(
                                            if (cacheAvailable) "Free up temporary files" else "Nothing to clear",
                                        )
                                    },
                                    leadingContent = {
                                        Icon(
                                            imageVector = Icons.Default.Delete,
                                            contentDescription = null,
                                            tint = if (cacheAvailable) {
                                                MaterialTheme.colorScheme.error
                                            } else {
                                                MaterialTheme.colorScheme.onSurface.copy(alpha = 0.38f)
                                            },
                                        )
                                    },
                                    trailingContent = {
                                        Text(
                                            text = state.cacheLabel,
                                            style = MaterialTheme.typography.labelLarge,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        )
                                    },
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clickable(enabled = cacheAvailable, role = Role.Button) {
                                            showClearCacheDialog = true
                                        },
                                ) {
                                    Text(
                                        text = "Clear cache",
                                        color = if (cacheAvailable) {
                                            MaterialTheme.colorScheme.error
                                        } else {
                                            MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
                                        },
                                    )
                                }
                            }
                        }

                        // 5. About
                        SectionBlock(requester = sectionRequesters[4]) {
                            SectionHeader(Sections[4])
                            SectionContainer {
                                ListItem(
                                    supportingContent = { Text("Version 1.4.2 (build 260)") },
                                    leadingContent = {
                                        Icon(Icons.Default.Info, contentDescription = null)
                                    },
                                ) {
                                    Text("Studio Settings")
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (showProfileDialog) {
        ProfileDialog(
            profile = state.profile,
            onDismiss = { showProfileDialog = false },
            onSave = { name, email ->
                onStateChange(state.saveProfile(name, email))
                showProfileDialog = false
                showMessage(SnackbarMessages.PROFILE_UPDATED)
            },
        )
    }

    if (showClearCacheDialog) {
        ClearCacheDialog(
            cacheMb = state.cacheSizeMb,
            onDismiss = { showClearCacheDialog = false },
            onConfirm = {
                onStateChange(state.clearCache())
                showClearCacheDialog = false
                showMessage(SnackbarMessages.CACHE_CLEARED)
            },
        )
    }
}

@Composable
private fun SaveBar(
    branch: SaveBranch,
    expanded: Boolean,
    onExpandedChange: (Boolean) -> Unit,
    onSave: () -> Unit,
    onSaveAsCopy: () -> Unit,
    onExportJson: () -> Unit,
    reducedMotion: Boolean,
) {
    Surface(color = MaterialTheme.colorScheme.surfaceContainer) {
        Column(modifier = Modifier.navigationBarsPadding()) {
            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                SaveWithOptions(
                    branch = branch,
                    expanded = expanded,
                    onExpandedChange = onExpandedChange,
                    onSave = onSave,
                    onSaveAsCopy = onSaveAsCopy,
                    onExportJson = onExportJson,
                    reducedMotion = reducedMotion,
                )
            }
        }
    }
}

@Composable
private fun SectionBlock(
    requester: BringIntoViewRequester,
    content: @Composable () -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .bringIntoViewRequester(requester),
        verticalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        content()
    }
}

@Composable
private fun SectionHeader(section: SectionSpec) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 8.dp, bottom = 2.dp)
            .semantics { heading() },
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Icon(
            imageVector = section.icon,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.primary,
            modifier = Modifier.size(20.dp),
        )
        Text(
            text = section.title,
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.primary,
        )
    }
}

@Composable
private fun SectionContainer(content: @Composable ColumnScope.() -> Unit) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.medium,
        color = MaterialTheme.colorScheme.surfaceContainerLow,
    ) {
        Column(content = content)
    }
}

@Composable
private fun SubHeader(text: String) {
    Text(
        text = text,
        style = MaterialTheme.typography.labelLarge,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        modifier = Modifier
            .padding(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 4.dp)
            .semantics { heading() },
    )
}

@Composable
private fun InsetDivider() {
    HorizontalDivider(
        modifier = Modifier.padding(horizontal = 16.dp),
        color = MaterialTheme.colorScheme.outlineVariant,
    )
}

@Composable
private fun ProfileSummaryCard(
    profile: Profile,
    onEditProfile: () -> Unit,
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.large,
        color = MaterialTheme.colorScheme.surfaceContainerHigh,
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(16.dp),
            ) {
                Surface(
                    shape = CircleShape,
                    color = MaterialTheme.colorScheme.primaryContainer,
                    modifier = Modifier.size(56.dp),
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Text(
                            text = initialsOf(profile.name),
                            style = MaterialTheme.typography.titleLarge,
                            color = MaterialTheme.colorScheme.onPrimaryContainer,
                        )
                    }
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = profile.name,
                        style = MaterialTheme.typography.titleMedium,
                    )
                    Text(
                        text = profile.email,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
            FilledTonalButton(onClick = onEditProfile) {
                Icon(
                    imageVector = Icons.Default.Edit,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp),
                )
                Spacer(Modifier.width(8.dp))
                Text("Edit profile")
            }
        }
    }
}

private fun initialsOf(name: String): String {
    val parts = name.trim().split(Regex("\\s+")).filter { it.isNotEmpty() }
    if (parts.isEmpty()) return "?"
    return parts.take(2).map { it.first().uppercaseChar() }.joinToString("")
}

@Composable
private fun AppearancePreview(state: SettingsState) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .padding(16.dp),
        shape = MaterialTheme.shapes.medium,
        color = MaterialTheme.colorScheme.primaryContainer,
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            Text(
                text = "Live preview",
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onPrimaryContainer,
            )
            Text(
                text = "Studio settings preview",
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onPrimaryContainer,
            )
            Text(
                text = state.appearanceSummary,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onPrimaryContainer,
            )
        }
    }
}

@Composable
private fun DynamicColorRow(
    state: SettingsState,
    onCheckedChange: (Boolean) -> Unit,
) {
    val dynamicAvailable = Build.VERSION.SDK_INT >= Build.VERSION_CODES.S
    val supporting = when {
        !dynamicAvailable -> "Needs Android 12+; using ${state.accent.label} accent"
        state.dynamicColor -> "Use wallpaper colors (overrides accent)"
        else -> "Off; using ${state.accent.label} accent"
    }
    SwitchRow(
        title = "Dynamic color",
        supporting = supporting,
        checked = state.dynamicColor,
        onCheckedChange = onCheckedChange,
        icon = Icons.Default.Create,
        tag = "switch_dynamic_color",
    )
}

@Composable
private fun RadioOptionRow(
    label: String,
    supporting: String?,
    selected: Boolean,
    onClick: () -> Unit,
    tag: String,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 48.dp)
            .selectable(
                selected = selected,
                role = Role.RadioButton,
                onClick = onClick,
            )
            .testTag(tag)
            .padding(horizontal = 8.dp, vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        RadioButton(
            selected = selected,
            onClick = null,
            modifier = Modifier.padding(12.dp),
        )
        Column(
            modifier = Modifier
                .weight(1f)
                .padding(start = 4.dp, end = 12.dp, top = 4.dp, bottom = 4.dp),
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.bodyLarge,
            )
            if (supporting != null) {
                Text(
                    text = supporting,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
    }
}

@Composable
private fun SwitchRow(
    title: String,
    supporting: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    icon: ImageVector,
    tag: String,
    enabled: Boolean = true,
) {
    ListItem(
        supportingContent = { Text(supporting) },
        leadingContent = {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = if (enabled) {
                    MaterialTheme.colorScheme.onSurfaceVariant
                } else {
                    MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f)
                },
            )
        },
        trailingContent = {
            Switch(
                checked = checked,
                onCheckedChange = null,
                enabled = enabled,
            )
        },
        modifier = Modifier
            .fillMaxWidth()
            .toggleable(
                value = checked,
                enabled = enabled,
                role = Role.Switch,
                onValueChange = onCheckedChange,
            )
            .testTag(tag)
            .then(if (enabled) Modifier else Modifier.alpha(0.6f)),
    ) {
        Text(title)
    }
}

@Composable
private fun ProfileDialog(
    profile: Profile,
    onDismiss: () -> Unit,
    onSave: (String, String) -> Unit,
) {
    var name by remember { mutableStateOf(profile.name) }
    var email by remember { mutableStateOf(profile.email) }
    var attemptedSave by remember { mutableStateOf(false) }
    val errors = if (attemptedSave) validateProfile(name, email) else ProfileErrors()
    val nameError = errors.name
    val emailError = errors.email
    val focusRequester = remember { FocusRequester() }

    LaunchedEffect(Unit) {
        runCatching { focusRequester.requestFocus() }
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Edit profile") },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("Display name") },
                    isError = nameError != null,
                    supportingText = nameError?.let { error -> { Text(error) } },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Next),
                    modifier = Modifier
                        .fillMaxWidth()
                        .focusRequester(focusRequester)
                        .testTag("profile_name_field"),
                )
                OutlinedTextField(
                    value = email,
                    onValueChange = { email = it },
                    label = { Text("Email") },
                    isError = emailError != null,
                    supportingText = emailError?.let { error -> { Text(error) } },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(
                        keyboardType = KeyboardType.Email,
                        imeAction = ImeAction.Done,
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("profile_email_field"),
                )
            }
        },
        confirmButton = {
            TextButton(
                onClick = {
                    attemptedSave = true
                    if (!validateProfile(name, email).hasErrors) {
                        onSave(name, email)
                    }
                },
                modifier = Modifier.testTag("profile_save_button"),
            ) {
                Text("Save")
            }
        },
        dismissButton = {
            TextButton(
                onClick = onDismiss,
                modifier = Modifier.testTag("profile_cancel_button"),
            ) {
                Text("Cancel")
            }
        },
    )
}

@Composable
private fun ClearCacheDialog(
    cacheMb: Int,
    onDismiss: () -> Unit,
    onConfirm: () -> Unit,
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Clear cache?") },
        text = {
            Text(
                "This removes $cacheMb MB of temporary files from this device. " +
                    "Your profile and settings stay saved.",
            )
        },
        confirmButton = {
            TextButton(
                onClick = onConfirm,
                colors = ButtonDefaults.textButtonColors(
                    contentColor = MaterialTheme.colorScheme.error,
                ),
                modifier = Modifier.testTag("confirm_clear_cache"),
            ) {
                Text("Clear cache")
            }
        },
        dismissButton = {
            TextButton(
                onClick = onDismiss,
                modifier = Modifier.testTag("cancel_clear_cache"),
            ) {
                Text("Cancel")
            }
        },
    )
}

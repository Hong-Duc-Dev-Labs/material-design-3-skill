package com.md3eval.studio

import android.os.Build
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.snap
import androidx.compose.foundation.clickable
import androidx.compose.foundation.focusable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.filled.List
import androidx.compose.material.icons.filled.AccountCircle
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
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
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.VerticalDivider
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.listSaver
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.error
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp

/**
 * Design decision record (per md3-design workflow):
 * Brief: people managing Studio profiles and preferences one-handed on phone, at a desk on wide windows |
 *   primary action: Save (with related menu options) | priority: account summary, appearance, notifications, data, about |
 *   constraints: expressive_supported (material3 1.5.0-alpha26 with SplitButton), compact light/dark at 200% text,
 *   wide 1280x800, reduced motion, static accent/dynamic-color fallback, no network.
 * Option A (selected): grouped preference list with section headers; pinned Save bar with Expressive split button;
 *   wide = navigation rail section navigation + constrained detail pane (max 720dp).
 * Option B (rejected): profile-first control center with a large live-preview hero card; the hero pushes dense
 *   settings below the fold and inflates a utilitarian settings task with L2 hierarchy.
 * Option C (rejected): top tabs per section with Save inside an overflow; hides section overview and makes the
 *   primary Save less prominent and harder to reach.
 * Expressive level: L1 Utilitarian/Calm — hero <= 10% (small top app bar only), >= 7 rows visible, 8dp grid,
 *   16dp section spacing, 56dp two-line rows, small/medium shapes, surface + surfaceContainerLow/Container roles,
 *   MotionScheme.standard(), effects-only tint changes with reduced-motion snap.
 */
@Composable
fun SettingsScreen(
    state: SettingsUiState,
    onStateChange: (SettingsUiState) -> Unit,
    snackbarHostState: SnackbarHostState,
    onMessage: (String) -> Unit,
    onSave: () -> Unit,
    onSaveAsCopy: () -> Unit,
    onExportJson: () -> Unit,
) {
    var profileOpen by rememberSaveable { mutableStateOf(false) }
    var clearCacheOpen by rememberSaveable { mutableStateOf(false) }
    var saveMenuOpen by remember { mutableStateOf(false) }
    var selectedSectionName by rememberSaveable { mutableStateOf(SettingsSection.ACCOUNT.name) }
    val selectedSection = SettingsSection.valueOf(selectedSectionName)
    val profileFocusRequester = remember { FocusRequester() }
    var profileWasOpen by remember { mutableStateOf(false) }
    LaunchedEffect(profileOpen) {
        if (profileOpen) {
            profileWasOpen = true
        } else if (profileWasOpen) {
            profileWasOpen = false
            runCatching { profileFocusRequester.requestFocus() }
        }
    }

    val supportsDynamic = Build.VERSION.SDK_INT >= Build.VERSION_CODES.S

    BoxWithConstraints(Modifier.fillMaxSize()) {
        val wide = maxWidth >= 840.dp
        Scaffold(
            modifier = Modifier.fillMaxSize(),
            containerColor = MaterialTheme.colorScheme.surface,
            topBar = {
                TopAppBar(
                    title = { Text("Studio Settings") },
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = MaterialTheme.colorScheme.surface,
                        titleContentColor = MaterialTheme.colorScheme.onSurface,
                    ),
                )
            },
            bottomBar = {
                SaveBar(
                    expanded = saveMenuOpen,
                    onExpandedChange = { saveMenuOpen = it },
                    onSave = onSave,
                    onSaveAsCopy = onSaveAsCopy,
                    onExportJson = onExportJson,
                )
            },
            snackbarHost = { SnackbarHost(snackbarHostState) },
        ) { innerPadding ->
            if (wide) {
                Row(Modifier.fillMaxSize().padding(innerPadding)) {
                    NavigationRail(
                        containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
                        windowInsets = WindowInsets(0),
                    ) {
                        SettingsSection.entries.forEach { section ->
                            NavigationRailItem(
                                selected = selectedSection == section,
                                onClick = { selectedSectionName = section.name },
                                icon = { Icon(section.icon, contentDescription = null) },
                                label = { Text(section.label) },
                            )
                        }
                    }
                    VerticalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                    Box(
                        modifier = Modifier.weight(1f).fillMaxHeight().fillMaxWidth(),
                        contentAlignment = Alignment.TopCenter,
                    ) {
                        key(selectedSection) {
                            Column(
                                modifier = Modifier
                                    .widthIn(max = 720.dp)
                                    .fillMaxWidth()
                                    .verticalScroll(rememberScrollState())
                                    .padding(horizontal = 24.dp, vertical = 16.dp),
                            ) {
                                SectionHeader(title = selectedSection.label, large = true)
                                SectionContent(
                                    section = selectedSection,
                                    state = state,
                                    supportsDynamic = supportsDynamic,
                                    onStateChange = onStateChange,
                                    profileRowModifier = Modifier
                                        .focusRequester(profileFocusRequester)
                                        .focusable()
                                        .testTag("profile_row"),
                                    onEditProfile = { profileOpen = true },
                                    onExport = onExportJson,
                                    onClearCache = { clearCacheOpen = true },
                                )
                                Spacer(Modifier.height(24.dp))
                            }
                        }
                    }
                }
            } else {
                Box(Modifier.fillMaxSize().padding(innerPadding)) {
                    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState())) {
                        Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.TopCenter) {
                            Column(Modifier.widthIn(max = 720.dp).fillMaxWidth()) {
                                SettingsSection.entries.forEachIndexed { index, section ->
                                    if (index > 0) {
                                        HorizontalDivider(
                                            modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
                                            color = MaterialTheme.colorScheme.outlineVariant,
                                        )
                                    }
                                    SectionHeader(title = section.label, large = false)
                                    SectionContent(
                                        section = section,
                                        state = state,
                                        supportsDynamic = supportsDynamic,
                                        onStateChange = onStateChange,
                                        profileRowModifier = Modifier
                                            .focusRequester(profileFocusRequester)
                                            .focusable()
                                            .testTag("profile_row"),
                                        onEditProfile = { profileOpen = true },
                                        onExport = onExportJson,
                                        onClearCache = { clearCacheOpen = true },
                                    )
                                }
                                Spacer(Modifier.height(24.dp))
                            }
                        }
                    }
                }
            }
        }
    }

    if (profileOpen) {
        ProfileDialog(
            initialName = state.accountName,
            initialEmail = state.accountEmail,
            onDismiss = { profileOpen = false },
            onSave = { name, email ->
                profileOpen = false
                onStateChange(state.copy(accountName = name, accountEmail = email))
                onMessage("Profile updated")
            },
        )
    }

    if (clearCacheOpen) {
        ClearCacheDialog(
            cacheMb = state.cacheMb,
            onDismiss = { clearCacheOpen = false },
            onConfirm = {
                clearCacheOpen = false
                onStateChange(state.copy(cacheMb = 0))
                onMessage("Cache cleared")
            },
        )
    }
}

private enum class SettingsSection(val label: String, val icon: ImageVector) {
    ACCOUNT("Account", Icons.Default.AccountCircle),
    APPEARANCE("Appearance", Icons.Default.Settings),
    NOTIFICATIONS("Notifications", Icons.Default.Notifications),
    DATA("Data & privacy", Icons.Default.Lock),
    ABOUT("About", Icons.Default.Info),
}

val SettingsUiStateSaver = listSaver<SettingsUiState, Any>(
    save = { s ->
        listOf(
            s.accountName,
            s.accountEmail,
            s.preset.name,
            s.themeMode.name,
            s.dynamicColor,
            s.accent.name,
            s.fontSize.name,
            s.notifications,
            s.practiceReminders,
            s.weeklySummary,
            s.cacheMb,
        )
    },
    restore = { v ->
        SettingsUiState(
            accountName = v[0] as String,
            accountEmail = v[1] as String,
            preset = ProfilePreset.valueOf(v[2] as String),
            themeMode = ThemeMode.valueOf(v[3] as String),
            dynamicColor = v[4] as Boolean,
            accent = Accent.valueOf(v[5] as String),
            fontSize = FontSize.valueOf(v[6] as String),
            notifications = v[7] as Boolean,
            practiceReminders = v[8] as Boolean,
            weeklySummary = v[9] as Boolean,
            cacheMb = v[10] as Int,
        )
    },
)

@Composable
private fun SaveBar(
    expanded: Boolean,
    onExpandedChange: (Boolean) -> Unit,
    onSave: () -> Unit,
    onSaveAsCopy: () -> Unit,
    onExportJson: () -> Unit,
) {
    Surface(color = MaterialTheme.colorScheme.surfaceContainer, tonalElevation = 3.dp) {
        Column(Modifier.fillMaxWidth().navigationBarsPadding()) {
            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
            Box(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 12.dp),
                contentAlignment = Alignment.Center,
            ) {
                Box(Modifier.widthIn(max = 720.dp).fillMaxWidth()) {
                    Box(modifier = Modifier.align(Alignment.Center)) {
                        SaveWithOptionsExpressive(
                            expanded = expanded,
                            onExpandedChange = onExpandedChange,
                            onSave = onSave,
                            onSaveAsCopy = onSaveAsCopy,
                            onExportJson = onExportJson,
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun SectionHeader(title: String, large: Boolean) {
    Text(
        text = title,
        style = if (large) MaterialTheme.typography.titleLarge else MaterialTheme.typography.titleSmall,
        color = if (large) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.primary,
        modifier = Modifier
            .padding(
                start = 16.dp,
                end = 16.dp,
                top = if (large) 4.dp else 20.dp,
                bottom = 8.dp,
            )
            .semantics { heading() },
    )
}

@Composable
private fun SubgroupLabel(text: String) {
    Text(
        text = text,
        style = MaterialTheme.typography.labelLarge,
        color = MaterialTheme.colorScheme.primary,
        modifier = Modifier.padding(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 4.dp),
    )
}

@Composable
private fun SectionContent(
    section: SettingsSection,
    state: SettingsUiState,
    supportsDynamic: Boolean,
    onStateChange: (SettingsUiState) -> Unit,
    profileRowModifier: Modifier,
    onEditProfile: () -> Unit,
    onExport: () -> Unit,
    onClearCache: () -> Unit,
) {
    when (section) {
        SettingsSection.ACCOUNT -> {
            ActionSettingRow(
                icon = Icons.Default.Person,
                title = state.accountName,
                supporting = state.accountEmail,
                trailingText = "Edit",
                trailingIcon = Icons.Default.Edit,
                modifier = profileRowModifier,
                onClick = onEditProfile,
            )
            ProfilePresetRow(
                selected = state.preset,
                onSelect = { onStateChange(state.copy(preset = it)) },
            )
        }

        SettingsSection.APPEARANCE -> {
            AppearancePreview(state = state, supportsDynamic = supportsDynamic)
            SubgroupLabel("Theme mode")
            Column(Modifier.selectableGroup()) {
                ThemeMode.entries.forEach { mode ->
                    RadioSettingRow(
                        title = mode.label,
                        supporting = when (mode) {
                            ThemeMode.SYSTEM -> "Follow device appearance"
                            ThemeMode.LIGHT -> "Always use light theme"
                            ThemeMode.DARK -> "Always use dark theme"
                        },
                        selected = state.themeMode == mode,
                        onClick = { onStateChange(state.copy(themeMode = mode)) },
                        modifier = Modifier.testTag("theme_${mode.name.lowercase()}"),
                    )
                }
            }
            SwitchSettingRow(
                icon = null,
                title = "Dynamic color",
                supporting = when {
                    !supportsDynamic -> "Needs Android 12+; using ${state.accent.label} accent palette"
                    state.dynamicColor -> "Use wallpaper colors for surfaces and accents"
                    else -> "Off — using ${state.accent.label} accent palette"
                },
                checked = state.dynamicColor,
                onCheckedChange = { onStateChange(state.copy(dynamicColor = it)) },
                modifier = Modifier.testTag("dynamic_color_row"),
            )
            SubgroupLabel("Accent")
            if (supportsDynamic && state.dynamicColor) {
                Text(
                    text = "Accent applies when Dynamic color is off.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 2.dp),
                )
            }
            Column(Modifier.selectableGroup()) {
                Accent.entries.forEach { accent ->
                    RadioSettingRow(
                        title = accent.label,
                        supporting = accent.description,
                        selected = state.accent == accent,
                        onClick = { onStateChange(state.copy(accent = accent)) },
                        modifier = Modifier.testTag("accent_${accent.name.lowercase()}"),
                    )
                }
            }
            SubgroupLabel("Font size")
            Column(Modifier.selectableGroup()) {
                FontSize.entries.forEach { size ->
                    RadioSettingRow(
                        title = size.label,
                        supporting = size.description,
                        selected = state.fontSize == size,
                        onClick = { onStateChange(state.copy(fontSize = size)) },
                        modifier = Modifier.testTag("font_${size.name.lowercase()}"),
                    )
                }
            }
        }

        SettingsSection.NOTIFICATIONS -> {
            SwitchSettingRow(
                icon = Icons.Default.Notifications,
                title = "Notifications",
                supporting = "Master switch for reminders and summaries",
                checked = state.notifications,
                onCheckedChange = { onStateChange(state.copy(notifications = it)) },
                modifier = Modifier.testTag("notifications_master"),
            )
            SwitchSettingRow(
                icon = Icons.Default.DateRange,
                title = "Practice reminders",
                supporting = "Nudges on your scheduled practice days",
                checked = state.practiceReminders,
                onCheckedChange = { onStateChange(state.copy(practiceReminders = it)) },
                modifier = Modifier.testTag("practice_reminders"),
            )
            SwitchSettingRow(
                icon = Icons.AutoMirrored.Filled.List,
                title = "Weekly summary",
                supporting = "A Sunday recap of completed sessions",
                checked = state.weeklySummary,
                onCheckedChange = { onStateChange(state.copy(weeklySummary = it)) },
                modifier = Modifier.testTag("weekly_summary"),
            )
        }

        SettingsSection.DATA -> {
            ActionSettingRow(
                icon = Icons.Default.Share,
                title = "Export data",
                supporting = "Download a JSON copy of profiles and preferences",
                trailingText = null,
                trailingIcon = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                modifier = Modifier.testTag("export_data_row"),
                onClick = onExport,
            )
            ActionSettingRow(
                icon = Icons.Default.Delete,
                title = "Clear cache",
                supporting = "Cached artwork and previews",
                trailingText = formatCacheSize(state.cacheMb),
                trailingIcon = null,
                destructive = true,
                modifier = Modifier.testTag("clear_cache_row"),
                onClick = onClearCache,
            )
        }

        SettingsSection.ABOUT -> {
            ActionSettingRow(
                icon = Icons.Default.Info,
                title = "Version",
                supporting = "Build 260",
                trailingText = "1.4.2",
                trailingIcon = null,
                modifier = Modifier.testTag("about_version_row"),
                onClick = null,
            )
        }
    }
}

@Composable
private fun AppearancePreview(state: SettingsUiState, supportsDynamic: Boolean) {
    val reducedMotion = LocalReducedMotion.current
    val motion = MaterialTheme.motionScheme
    val containerTarget = MaterialTheme.colorScheme.primaryContainer
    val contentTarget = MaterialTheme.colorScheme.onPrimaryContainer
    val containerColor by animateColorAsState(
        targetValue = containerTarget,
        animationSpec = if (reducedMotion) snap() else motion.fastEffectsSpec(),
        label = "appearancePreviewContainer",
    )
    val contentColor by animateColorAsState(
        targetValue = contentTarget,
        animationSpec = if (reducedMotion) snap() else motion.fastEffectsSpec(),
        label = "appearancePreviewContent",
    )
    val dynamicActive = shouldUseDynamicColor(state.dynamicColor, supportsDynamic)
    val summary = buildString {
        append(if (dynamicActive) "Dynamic color" else "${state.accent.label} accent")
        append(" · ")
        append(state.themeMode.label)
        append(" theme · ")
        append(state.fontSize.label)
        append(" text")
    }
    Surface(
        color = containerColor,
        contentColor = contentColor,
        shape = MaterialTheme.shapes.medium,
        modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 8.dp),
    ) {
        Column(Modifier.padding(16.dp)) {
            Text("Appearance preview", style = MaterialTheme.typography.titleMedium)
            Spacer(Modifier.height(4.dp))
            Text("Aa · The quick brown fox", style = MaterialTheme.typography.bodyLarge)
            Spacer(Modifier.height(4.dp))
            Text(summary, style = MaterialTheme.typography.bodySmall)
        }
    }
}

@Composable
private fun ProfilePresetRow(
    selected: ProfilePreset,
    onSelect: (ProfilePreset) -> Unit,
) {
    Column(Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 8.dp)) {
        Text(
            text = "Profile preset",
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Spacer(Modifier.height(8.dp))
        Row(
            modifier = Modifier.horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            ProfilePreset.entries.forEach { preset ->
                FilterChip(
                    selected = selected == preset,
                    onClick = { onSelect(preset) },
                    label = { Text(preset.label) },
                    leadingIcon = if (selected == preset) {
                        {
                            Icon(
                                imageVector = Icons.Default.Check,
                                contentDescription = null,
                                modifier = Modifier.size(FilterChipDefaults.IconSize),
                            )
                        }
                    } else {
                        null
                    },
                    modifier = Modifier.testTag("preset_${preset.name.lowercase()}"),
                )
            }
        }
    }
}

@Composable
private fun SwitchSettingRow(
    icon: ImageVector?,
    title: String,
    supporting: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .heightIn(min = 56.dp)
            .toggleable(
                value = checked,
                onValueChange = onCheckedChange,
                role = Role.Switch,
            )
            .padding(horizontal = 16.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (icon != null) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(end = 16.dp),
            )
        }
        Column(Modifier.weight(1f).padding(end = 12.dp)) {
            Text(
                text = title,
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurface,
            )
            Text(
                text = supporting,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        Switch(checked = checked, onCheckedChange = null)
    }
}

@Composable
private fun RadioSettingRow(
    title: String,
    supporting: String?,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .heightIn(min = 48.dp)
            .selectable(
                selected = selected,
                onClick = onClick,
                role = Role.RadioButton,
            )
            .padding(horizontal = 16.dp, vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        RadioButton(selected = selected, onClick = null)
        Column(Modifier.weight(1f).padding(start = 12.dp)) {
            Text(
                text = title,
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurface,
            )
            if (supporting != null) {
                Text(
                    text = supporting,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
    }
}

@Composable
private fun ActionSettingRow(
    icon: ImageVector,
    title: String,
    supporting: String,
    trailingText: String?,
    trailingIcon: ImageVector?,
    modifier: Modifier = Modifier,
    onClick: (() -> Unit)?,
    destructive: Boolean = false,
) {
    val titleColor = if (destructive) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurface
    val supportingColor = MaterialTheme.colorScheme.onSurfaceVariant
    val iconColor = if (destructive) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurfaceVariant
    val trailingColor = if (destructive) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.primary
    val base = Modifier
        .fillMaxWidth()
        .heightIn(min = 56.dp)
    val clickableModifier = if (onClick != null) {
        base.clickable(role = Role.Button, onClick = onClick)
    } else {
        base
    }
    Row(
        modifier = clickableModifier
            .then(modifier)
            .padding(horizontal = 16.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = iconColor,
            modifier = Modifier.padding(end = 16.dp),
        )
        Column(Modifier.weight(1f).padding(end = 12.dp)) {
            Text(
                text = title,
                style = MaterialTheme.typography.bodyLarge,
                color = titleColor,
            )
            Text(
                text = supporting,
                style = MaterialTheme.typography.bodySmall,
                color = supportingColor,
            )
        }
        if (trailingText != null) {
            Text(
                text = trailingText,
                style = MaterialTheme.typography.labelLarge,
                color = trailingColor,
                modifier = Modifier.padding(end = if (trailingIcon != null) 8.dp else 0.dp),
            )
        }
        if (trailingIcon != null) {
            Icon(
                imageVector = trailingIcon,
                contentDescription = null,
                tint = iconColor,
            )
        }
    }
}

@Composable
private fun ProfileDialog(
    initialName: String,
    initialEmail: String,
    onDismiss: () -> Unit,
    onSave: (String, String) -> Unit,
) {
    var name by remember(initialName) { mutableStateOf(initialName) }
    var email by remember(initialEmail) { mutableStateOf(initialEmail) }
    var attempted by remember { mutableStateOf(false) }
    val validation = validateProfile(name, email)
    val nameError = if (attempted) validation.nameError else null
    val emailError = if (attempted) validation.emailError else null
    val nameFocusRequester = remember { FocusRequester() }
    LaunchedEffect(Unit) { nameFocusRequester.requestFocus() }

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
                    supportingText = nameError?.let { message -> { Text(message) } },
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .focusRequester(nameFocusRequester)
                        .testTag("profile_name_field")
                        .semantics { if (nameError != null) error(nameError) },
                )
                OutlinedTextField(
                    value = email,
                    onValueChange = { email = it },
                    label = { Text("Email") },
                    isError = emailError != null,
                    supportingText = emailError?.let { message -> { Text(message) } },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("profile_email_field")
                        .semantics { if (emailError != null) error(emailError) },
                )
            }
        },
        confirmButton = {
            TextButton(
                onClick = {
                    attempted = true
                    val current = validateProfile(name, email)
                    if (current.isValid) {
                        onSave(name.trim(), email.trim())
                    }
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

@Composable
private fun ClearCacheDialog(
    cacheMb: Int,
    onDismiss: () -> Unit,
    onConfirm: () -> Unit,
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        icon = { Icon(Icons.Default.Delete, contentDescription = null) },
        title = { Text("Clear cache?") },
        text = {
            Text(
                if (cacheMb > 0) {
                    "This removes ${formatCacheSize(cacheMb)} of cached artwork and previews. Your profile and settings stay as they are."
                } else {
                    "There is no cached data to clear right now."
                },
            )
        },
        confirmButton = {
            TextButton(
                onClick = onConfirm,
                colors = ButtonDefaults.textButtonColors(contentColor = MaterialTheme.colorScheme.error),
                modifier = Modifier.testTag("clear_cache_confirm"),
            ) {
                Text("Clear cache")
            }
        },
        dismissButton = {
            TextButton(
                onClick = onDismiss,
                modifier = Modifier.testTag("clear_cache_cancel"),
            ) {
                Text("Cancel")
            }
        },
    )
}

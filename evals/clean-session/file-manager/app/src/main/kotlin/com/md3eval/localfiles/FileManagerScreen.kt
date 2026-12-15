package com.md3eval.localfiles

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.togetherWith
import androidx.compose.animation.core.snap
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Checkbox
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.ListItem
import androidx.compose.material3.ListItemDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
import androidx.compose.material3.Surface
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
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.launch

@Composable
fun FileManagerApp() {
    var currentFolderId by rememberSaveable { mutableStateOf(MockFiles.DOCUMENTS_ID) }
    var sortOption by rememberSaveable { mutableStateOf(SortOption.NAME) }
    var selectedIds by rememberSaveable { mutableStateOf(emptyList<String>()) }
    var contents by rememberSaveable { mutableStateOf(MockFiles.contents) }
    var meta by rememberSaveable { mutableStateOf(MockFiles.meta) }
    var nextCreatedId by rememberSaveable { mutableStateOf(1) }
    var nextDeleteBatchId by remember { mutableStateOf(1) }
    var pendingDelete by remember { mutableStateOf<PendingDelete?>(null) }
    var showDeleteDialog by remember { mutableStateOf(false) }
    var showCreateDialog by remember { mutableStateOf(false) }

    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    val reducedMotion = LocalReducedMotion.current

    val selected = selectedIds.toSet()
    val currentEntries = contents[currentFolderId].orEmpty()
    val sortedEntries = remember(currentEntries, sortOption) { sortEntries(currentEntries, sortOption) }
    val currentMeta = meta[currentFolderId] ?: FolderMeta("Internal storage", null)
    val parentName = currentMeta.parentId?.let { meta[it]?.name }
    val selecting = selectedIds.isNotEmpty()

    fun navigateTo(folderId: String) {
        if (folderId == currentFolderId) return
        currentFolderId = folderId
        selectedIds = emptyList()
    }

    fun goUp() {
        val parent = meta[currentFolderId]?.parentId ?: return
        navigateTo(parent)
    }

    fun toggleSelection(entry: FileEntry) {
        selectedIds = if (entry.id in selectedIds) selectedIds - entry.id else selectedIds + entry.id
    }

    fun openEntry(entry: FileEntry) {
        val child = entry.childFolderId
        if (entry.kind == EntryKind.FOLDER && child != null) {
            navigateTo(child)
        } else {
            scope.launch {
                snackbarHostState.currentSnackbarData?.dismiss()
                snackbarHostState.showSnackbar("Opened ${entry.name}", duration = SnackbarDuration.Short)
            }
        }
    }

    fun confirmDelete() {
        showDeleteDialog = false
        val folderId = currentFolderId
        val (remaining, removed) = removeEntries(contents[folderId].orEmpty(), selectedIds.toSet())
        selectedIds = emptyList()
        if (removed.isEmpty()) return
        contents = contents + (folderId to remaining)
        val batch = PendingDelete(nextDeleteBatchId, folderId, removed)
        nextDeleteBatchId += 1
        pendingDelete = batch
        val message = if (removed.size == 1) "Deleted 1 item" else "Deleted ${removed.size} items"
        scope.launch {
            snackbarHostState.currentSnackbarData?.dismiss()
            val result = snackbarHostState.showSnackbar(
                message = message,
                actionLabel = "Undo",
                duration = SnackbarDuration.Long,
            )
            if (result == SnackbarResult.ActionPerformed && pendingDelete?.batchId == batch.batchId) {
                val restored = restoreEntries(contents[batch.folderId].orEmpty(), batch.removed)
                contents = contents + (batch.folderId to restored)
                pendingDelete = null
            }
        }
    }

    fun createFolder(rawName: String) {
        val existing = contents[currentFolderId].orEmpty().map { it.name }
        if (validateFolderName(rawName, existing) != null) return
        val folderId = "created-folder-$nextCreatedId"
        nextCreatedId += 1
        val entry = buildFolderEntry(folderId, rawName.trim())
        contents = contents +
            (currentFolderId to (contents[currentFolderId].orEmpty() + entry)) +
            (folderId to emptyList())
        meta = meta + (folderId to FolderMeta(rawName.trim(), currentFolderId))
        showCreateDialog = false
    }

    BackHandler(enabled = selecting || currentMeta.parentId != null) {
        if (selecting) selectedIds = emptyList() else goUp()
    }

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        containerColor = MaterialTheme.colorScheme.surface,
        topBar = {
            BrowserTopBar(
                selecting = selecting,
                selectedCount = selectedIds.size,
                title = currentMeta.name,
                parentName = parentName,
                reducedMotion = reducedMotion,
                onUp = { goUp() },
                onClearSelection = { selectedIds = emptyList() },
                onDeleteSelected = { if (selectedIds.isNotEmpty()) showDeleteDialog = true },
            )
        },
        snackbarHost = {
            SnackbarHost(
                hostState = snackbarHostState,
                modifier = Modifier.padding(bottom = 96.dp).testTag("snackbar_host"),
            )
        },
    ) { innerPadding ->
        BoxWithConstraints(modifier = Modifier.fillMaxSize().padding(innerPadding)) {
            val wide = maxWidth >= 840.dp
            Row(modifier = Modifier.fillMaxSize()) {
                if (wide) {
                    WideNavigationRail(
                        currentFolderId = currentFolderId,
                        meta = meta,
                        onNavigate = { navigateTo(it) },
                    )
                }
                Box(
                    modifier = Modifier.weight(1f).fillMaxHeight(),
                    contentAlignment = Alignment.TopCenter,
                ) {
                    FilePane(
                        modifier = Modifier
                            .widthIn(max = 840.dp)
                            .fillMaxWidth()
                            .fillMaxHeight()
                            .testTag("file_pane"),
                        folderId = currentFolderId,
                        folderMeta = meta,
                        entries = sortedEntries,
                        contents = contents,
                        sortOption = sortOption,
                        selectedIds = selected,
                        reducedMotion = reducedMotion,
                        onNavigate = { navigateTo(it) },
                        onSortChange = { sortOption = it },
                        onRowClick = { entry ->
                            if (selecting) toggleSelection(entry) else openEntry(entry)
                        },
                        onToggleSelection = { toggleSelection(it) },
                        onNewFolder = { showCreateDialog = true },
                    )
                }
            }
        }
    }

    if (showCreateDialog) {
        NewFolderDialog(
            existingNames = currentEntries.map { it.name },
            onDismiss = { showCreateDialog = false },
            onCreate = { createFolder(it) },
        )
    }

    if (showDeleteDialog) {
        DeleteDialog(
            folderName = currentMeta.name,
            entries = sortedEntries.filter { it.id in selected },
            onDismiss = { showDeleteDialog = false },
            onConfirm = { confirmDelete() },
        )
    }
}

@Composable
private fun BrowserTopBar(
    selecting: Boolean,
    selectedCount: Int,
    title: String,
    parentName: String?,
    reducedMotion: Boolean,
    onUp: () -> Unit,
    onClearSelection: () -> Unit,
    onDeleteSelected: () -> Unit,
) {
    val colors = MaterialTheme.colorScheme
    val motion = MaterialTheme.motionScheme
    val containerColor by animateColorAsState(
        targetValue = if (selecting) colors.surfaceContainerHigh else colors.surface,
        animationSpec = if (reducedMotion) snap() else motion.fastEffectsSpec(),
        label = "topBarContainer",
    )
    Surface(color = containerColor, contentColor = colors.onSurface) {
        Column(modifier = Modifier.fillMaxWidth().statusBarsPadding()) {
            AnimatedContent(
                targetState = selecting,
                transitionSpec = {
                    if (reducedMotion) {
                        EnterTransition.None togetherWith ExitTransition.None
                    } else {
                        fadeIn(motion.fastEffectsSpec()) togetherWith fadeOut(motion.fastEffectsSpec())
                    }
                },
                label = "topBarMode",
            ) { inSelection ->
                if (inSelection) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 64.dp)
                            .padding(horizontal = 4.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        IconButton(
                            onClick = onClearSelection,
                            modifier = Modifier.testTag("clear_selection"),
                        ) {
                            Icon(AppIcons.Close, contentDescription = "Clear selection")
                        }
                        Text(
                            text = "$selectedCount selected",
                            style = MaterialTheme.typography.titleLarge,
                            modifier = Modifier
                                .weight(1f)
                                .padding(horizontal = 8.dp)
                                .testTag("selection_count")
                                .semantics { heading() },
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis,
                        )
                        IconButton(
                            onClick = onDeleteSelected,
                            modifier = Modifier.testTag("delete_selected"),
                        ) {
                            Icon(
                                imageVector = AppIcons.Delete,
                                contentDescription = "Delete selected",
                                tint = colors.error,
                            )
                        }
                    }
                } else {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 64.dp)
                            .padding(horizontal = 4.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        if (parentName != null) {
                            IconButton(
                                onClick = onUp,
                                modifier = Modifier.testTag("up_button"),
                            ) {
                                Icon(AppIcons.ArrowBack, contentDescription = "Go up to $parentName")
                            }
                        } else {
                            Spacer(Modifier.width(12.dp))
                        }
                        Text(
                            text = title,
                            style = MaterialTheme.typography.titleLarge,
                            modifier = Modifier
                                .weight(1f)
                                .padding(horizontal = 8.dp)
                                .testTag("screen_title")
                                .semantics { heading() },
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                }
            }
            HorizontalDivider(color = colors.outlineVariant)
        }
    }
}

@Composable
private fun WideNavigationRail(
    currentFolderId: String,
    meta: Map<String, FolderMeta>,
    onNavigate: (String) -> Unit,
) {
    val colors = MaterialTheme.colorScheme
    val fontScale = LocalDensity.current.fontScale
    val railWidth = if (fontScale >= 1.4f) 128.dp else 80.dp
    Surface(
        color = colors.surfaceContainerLow,
        contentColor = colors.onSurface,
        modifier = Modifier.fillMaxHeight().width(railWidth),
    ) {
        NavigationRail(
            modifier = Modifier.fillMaxHeight().testTag("navigation_rail"),
            containerColor = Color.Transparent,
            windowInsets = WindowInsets(0, 0, 0, 0),
            header = {
                Text(
                    text = "Locations",
                    style = MaterialTheme.typography.labelMedium,
                    color = colors.onSurfaceVariant,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 4.dp, vertical = 8.dp),
                )
            },
        ) {
            MockFiles.rootDestinations.forEach { id ->
                val label = meta[id]?.name ?: id
                NavigationRailItem(
                    selected = isInSubtree(currentFolderId, id, meta),
                    onClick = { onNavigate(id) },
                    icon = {
                        Icon(
                            imageVector = AppIcons.Folder,
                            contentDescription = null,
                            modifier = Modifier.size(24.dp),
                        )
                    },
                    label = {
                        Text(
                            text = label,
                            maxLines = 2,
                            textAlign = TextAlign.Center,
                            overflow = TextOverflow.Ellipsis,
                        )
                    },
                    alwaysShowLabel = true,
                    modifier = Modifier.testTag("rail_$id"),
                )
            }
        }
    }
}

@Composable
private fun FilePane(
    modifier: Modifier = Modifier,
    folderId: String,
    folderMeta: Map<String, FolderMeta>,
    entries: List<FileEntry>,
    contents: Map<String, List<FileEntry>>,
    sortOption: SortOption,
    selectedIds: Set<String>,
    reducedMotion: Boolean,
    onNavigate: (String) -> Unit,
    onSortChange: (SortOption) -> Unit,
    onRowClick: (FileEntry) -> Unit,
    onToggleSelection: (FileEntry) -> Unit,
    onNewFolder: () -> Unit,
) {
    val motion = MaterialTheme.motionScheme
    Box(modifier = modifier) {
        Column(modifier = Modifier.fillMaxSize()) {
            Breadcrumb(folderId = folderId, meta = folderMeta, onNavigate = onNavigate)
            StorageSummary()
            ListHeader(itemCount = entries.size, sortOption = sortOption, onSortChange = onSortChange)
            Box(modifier = Modifier.fillMaxWidth().weight(1f)) {
                if (entries.isEmpty()) {
                    EmptyFolder()
                } else {
                    LazyColumn(
                        modifier = Modifier.fillMaxSize().testTag("file_list"),
                        contentPadding = PaddingValues(top = 4.dp, bottom = 112.dp),
                    ) {
                        items(entries, key = { it.id }) { entry ->
                            val liveCount = entry.childFolderId?.let { contents[it]?.size }
                            FileRow(
                                entry = entry,
                                metadata = entryMetadata(entry, liveCount),
                                isSelected = entry.id in selectedIds,
                                selectionMode = selectedIds.isNotEmpty(),
                                reducedMotion = reducedMotion,
                                onClick = { onRowClick(entry) },
                                onToggleSelected = { onToggleSelection(entry) },
                            )
                        }
                    }
                }
            }
        }
        AnimatedVisibility(
            visible = selectedIds.isEmpty(),
            modifier = Modifier.align(Alignment.BottomEnd).padding(16.dp),
            enter = if (reducedMotion) {
                EnterTransition.None
            } else {
                scaleIn(animationSpec = motion.fastSpatialSpec(), initialScale = 0.85f) +
                    fadeIn(motion.fastEffectsSpec())
            },
            exit = if (reducedMotion) {
                ExitTransition.None
            } else {
                scaleOut(animationSpec = motion.fastSpatialSpec(), targetScale = 0.85f) +
                    fadeOut(motion.fastEffectsSpec())
            },
        ) {
            ExtendedFloatingActionButton(
                onClick = onNewFolder,
                modifier = Modifier
                    .testTag("fab_new_folder")
                    .semantics { contentDescription = "New folder" },
                icon = { Icon(AppIcons.Add, contentDescription = null) },
                text = { Text("New folder") },
            )
        }
    }
}

@Composable
private fun Breadcrumb(
    folderId: String,
    meta: Map<String, FolderMeta>,
    onNavigate: (String) -> Unit,
) {
    val ids = remember(folderId, meta) { pathIds(folderId, meta) }
    val colors = MaterialTheme.colorScheme
    FlowRow(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 8.dp).testTag("breadcrumb"),
        horizontalArrangement = Arrangement.Start,
    ) {
        ids.forEachIndexed { index, id ->
            val folder = meta[id] ?: return@forEachIndexed
            val isCurrent = index == ids.lastIndex
            if (isCurrent) {
                Text(
                    text = folder.name,
                    style = MaterialTheme.typography.labelLarge,
                    color = colors.onSurface,
                    maxLines = 1,
                    modifier = Modifier
                        .padding(horizontal = 8.dp, vertical = 12.dp)
                        .testTag("crumb_$id"),
                )
            } else {
                TextButton(
                    onClick = { onNavigate(id) },
                    modifier = Modifier.heightIn(min = 48.dp).testTag("crumb_$id"),
                ) {
                    Text(folder.name, maxLines = 1)
                }
                Text(
                    text = "/",
                    style = MaterialTheme.typography.bodyMedium,
                    color = colors.onSurfaceVariant,
                    modifier = Modifier.align(Alignment.CenterVertically),
                )
            }
        }
    }
}

@Composable
private fun StorageSummary() {
    val colors = MaterialTheme.colorScheme
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 4.dp)
            .testTag("storage_summary")
            .semantics(mergeDescendants = true) {},
    ) {
        Text(
            text = MockFiles.STORAGE_SUMMARY,
            style = MaterialTheme.typography.bodyMedium,
            color = colors.onSurfaceVariant,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
        )
        Spacer(Modifier.height(4.dp))
        LinearProgressIndicator(
            progress = { MockFiles.STORAGE_USED_GB / MockFiles.STORAGE_TOTAL_GB },
            modifier = Modifier
                .fillMaxWidth()
                .height(4.dp)
                .clip(MaterialTheme.shapes.extraSmall),
            color = colors.primary,
            trackColor = colors.surfaceVariant,
        )
    }
}

@Composable
private fun ListHeader(
    itemCount: Int,
    sortOption: SortOption,
    onSortChange: (SortOption) -> Unit,
) {
    val colors = MaterialTheme.colorScheme
    val fontScale = LocalDensity.current.fontScale
    val stacked = fontScale >= 1.3f
    var menuExpanded by remember { mutableStateOf(false) }
    val countLabel = "$itemCount ${if (itemCount == 1) "item" else "items"}"

    val sortControl: @Composable () -> Unit = {
        Box {
            OutlinedButton(
                onClick = { menuExpanded = true },
                modifier = Modifier.heightIn(min = 48.dp).testTag("sort_button"),
                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
            ) {
                Icon(
                    imageVector = AppIcons.Sort,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp),
                )
                Spacer(Modifier.width(8.dp))
                Text(
                    text = "Sort: ${sortOption.label}",
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
                Spacer(Modifier.width(4.dp))
                Icon(
                    imageVector = AppIcons.ArrowDropDown,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp),
                )
            }
            DropdownMenu(
                expanded = menuExpanded,
                onDismissRequest = { menuExpanded = false },
            ) {
                SortOption.entries.forEach { option ->
                    val isCurrent = option == sortOption
                    DropdownMenuItem(
                        text = { Text(option.label) },
                        onClick = {
                            menuExpanded = false
                            if (!isCurrent) onSortChange(option)
                        },
                        modifier = Modifier
                            .testTag("sort_option_${option.name.lowercase()}")
                            .semantics { selected = isCurrent },
                        leadingIcon = {
                            if (isCurrent) {
                                Icon(
                                    imageVector = AppIcons.Check,
                                    contentDescription = null,
                                    modifier = Modifier.size(18.dp),
                                )
                            } else {
                                Spacer(Modifier.size(18.dp))
                            }
                        },
                    )
                }
            }
        }
    }

    if (stacked) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 16.dp, end = 16.dp, top = 4.dp, bottom = 4.dp),
        ) {
            Text(
                text = countLabel,
                style = MaterialTheme.typography.labelLarge,
                color = colors.onSurfaceVariant,
                modifier = Modifier.padding(vertical = 4.dp),
            )
            sortControl()
        }
    } else {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 16.dp, end = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = countLabel,
                style = MaterialTheme.typography.labelLarge,
                color = colors.onSurfaceVariant,
                modifier = Modifier.weight(1f),
            )
            sortControl()
        }
    }
}

@Composable
private fun FileRow(
    entry: FileEntry,
    metadata: String,
    isSelected: Boolean,
    selectionMode: Boolean,
    reducedMotion: Boolean,
    onClick: () -> Unit,
    onToggleSelected: () -> Unit,
) {
    val colors = MaterialTheme.colorScheme
    val motion = MaterialTheme.motionScheme
    val background by animateColorAsState(
        targetValue = if (isSelected) colors.secondaryContainer else Color.Transparent,
        animationSpec = if (reducedMotion) snap() else motion.fastEffectsSpec(),
        label = "rowBackground",
    )
    val contentColor = if (isSelected) colors.onSecondaryContainer else colors.onSurface
    val supportingColor = if (isSelected) colors.onSecondaryContainer else colors.onSurfaceVariant
    val clickLabel = when {
        selectionMode && isSelected -> "Deselect"
        selectionMode -> "Select"
        entry.kind == EntryKind.FOLDER -> "Open folder"
        else -> "Open file"
    }

    ListItem(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 8.dp, vertical = 1.dp)
            .clip(MaterialTheme.shapes.small)
            .background(background)
            .testTag("row_${entry.name}")
            .semantics {
                stateDescription = if (isSelected) "Selected" else "Not selected"
            }
            .clickable(onClickLabel = clickLabel, role = Role.Button) { onClick() },
        colors = ListItemDefaults.colors(
            containerColor = Color.Transparent,
            headlineColor = contentColor,
            supportingColor = supportingColor,
        ),
        leadingContent = {
            Box(modifier = Modifier.size(40.dp), contentAlignment = Alignment.Center) {
                Icon(
                    imageVector = if (entry.kind == EntryKind.FOLDER) AppIcons.Folder else AppIcons.File,
                    contentDescription = null,
                    tint = when {
                        isSelected -> colors.onSecondaryContainer
                        entry.kind == EntryKind.FOLDER -> colors.primary
                        else -> colors.onSurfaceVariant
                    },
                )
            }
        },
        headlineContent = {
            Text(
                text = entry.name,
                style = MaterialTheme.typography.bodyLarge,
                fontWeight = FontWeight.Medium,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
        },
        supportingContent = {
            Text(
                text = metadata,
                style = MaterialTheme.typography.bodyMedium,
                maxLines = 3,
                overflow = TextOverflow.Ellipsis,
            )
        },
        trailingContent = {
            Checkbox(
                checked = isSelected,
                onCheckedChange = { onToggleSelected() },
                modifier = Modifier
                    .testTag("select_${entry.name}")
                    .semantics { contentDescription = "Select ${entry.name}" },
            )
        },
    )
}

@Composable
private fun EmptyFolder() {
    val colors = MaterialTheme.colorScheme
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp)
            .testTag("empty_state"),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Icon(
            imageVector = AppIcons.Folder,
            contentDescription = null,
            tint = colors.onSurfaceVariant,
            modifier = Modifier.size(48.dp),
        )
        Spacer(Modifier.height(12.dp))
        Text(
            text = "This folder is empty",
            style = MaterialTheme.typography.titleMedium,
            textAlign = TextAlign.Center,
        )
        Spacer(Modifier.height(4.dp))
        Text(
            text = "Use New folder to add one.",
            style = MaterialTheme.typography.bodyMedium,
            color = colors.onSurfaceVariant,
            textAlign = TextAlign.Center,
        )
    }
}

@Composable
private fun NewFolderDialog(
    existingNames: List<String>,
    onDismiss: () -> Unit,
    onCreate: (String) -> Unit,
) {
    var name by rememberSaveable { mutableStateOf("") }
    var error by remember { mutableStateOf<FolderNameError?>(null) }
    val focusRequester = remember { FocusRequester() }

    LaunchedEffect(Unit) {
        withFrameNanos { }
        focusRequester.requestFocus()
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        modifier = Modifier.testTag("new_folder_dialog"),
        title = { Text("New folder") },
        text = {
            OutlinedTextField(
                value = name,
                onValueChange = { updated ->
                    name = updated
                    if (error != null) error = validateFolderName(updated, existingNames)
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .focusRequester(focusRequester)
                    .testTag("folder_name_field"),
                label = { Text("Folder name") },
                singleLine = true,
                isError = error != null,
                supportingText = if (error != null) {
                    {
                        val message = when (error) {
                            FolderNameError.EMPTY -> "Enter a folder name"
                            FolderNameError.DUPLICATE -> "A folder named \"${name.trim()}\" already exists"
                            null -> ""
                        }
                        Text(
                            text = message,
                            modifier = Modifier
                                .testTag("folder_name_error")
                                .semantics { liveRegion = LiveRegionMode.Assertive },
                        )
                    }
                } else {
                    null
                },
            )
        },
        confirmButton = {
            TextButton(
                onClick = {
                    val result = validateFolderName(name, existingNames)
                    if (result == null) onCreate(name.trim()) else error = result
                },
                modifier = Modifier.testTag("confirm_create_folder"),
            ) {
                Text("Create")
            }
        },
        dismissButton = {
            TextButton(
                onClick = onDismiss,
                modifier = Modifier.testTag("cancel_create_folder"),
            ) {
                Text("Cancel")
            }
        },
    )
}

@Composable
private fun DeleteDialog(
    folderName: String,
    entries: List<FileEntry>,
    onDismiss: () -> Unit,
    onConfirm: () -> Unit,
) {
    val count = entries.size
    val title = if (count == 1) "Delete 1 item?" else "Delete $count items?"
    val names = if (entries.size <= 3) {
        entries.joinToString(", ") { it.name }
    } else {
        entries.take(3).joinToString(", ") { it.name } + ", and ${entries.size - 3} more"
    }
    val message = if (count == 1) {
        "\"$names\" will be removed from $folderName. You can undo this right after."
    } else {
        "$names will be removed from $folderName. You can undo this right after."
    }
    AlertDialog(
        onDismissRequest = onDismiss,
        modifier = Modifier.testTag("delete_dialog"),
        title = { Text(title) },
        text = { Text(message) },
        confirmButton = {
            TextButton(
                onClick = onConfirm,
                modifier = Modifier.testTag("confirm_delete"),
            ) {
                Text("Delete", color = MaterialTheme.colorScheme.error)
            }
        },
        dismissButton = {
            TextButton(
                onClick = onDismiss,
                modifier = Modifier.testTag("cancel_delete"),
            ) {
                Text("Cancel")
            }
        },
    )
}

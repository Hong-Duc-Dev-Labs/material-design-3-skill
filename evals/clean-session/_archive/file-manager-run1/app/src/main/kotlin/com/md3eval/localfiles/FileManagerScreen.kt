package com.md3eval.localfiles

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.snap
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.focusable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.VerticalDivider
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.listSaver
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.launch

private val SelectedIdsSaver = listSaver<Set<String>, String>(
    save = { it.toList() },
    restore = { it.toSet() },
)

@Composable
fun FileManagerScreen(
    reducedMotion: Boolean,
    modifier: Modifier = Modifier,
) {
    val repository = remember { FileRepository() }
    var revision by remember { mutableIntStateOf(0) }
    var currentPath by rememberSaveable { mutableStateOf(DOCUMENTS_PATH) }
    var sortOrder by rememberSaveable { mutableStateOf(SortOrder.NAME) }
    var selectedIds by rememberSaveable(stateSaver = SelectedIdsSaver) {
        mutableStateOf(emptySet<String>())
    }
    var deleteRequest by remember { mutableStateOf<List<FileItem>?>(null) }
    var createFolderOpen by rememberSaveable { mutableStateOf(false) }
    var newFolderName by rememberSaveable { mutableStateOf("") }
    var createError by remember { mutableStateOf<String?>(null) }
    var previewItem by remember { mutableStateOf<FileItem?>(null) }
    var locationsExpanded by remember { mutableStateOf(false) }
    var focusFabAfterDialog by remember { mutableStateOf(false) }
    var restoreDeleteFocus by remember { mutableStateOf(false) }

    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    val fabFocus = remember { FocusRequester() }
    val deleteActionFocus = remember { FocusRequester() }

    val items = remember(revision, currentPath, sortOrder) {
        repository.itemsAt(currentPath, sortOrder)
    }
    val selectionMode = selectedIds.isNotEmpty()
    val selectedItems = remember(items, selectedIds) {
        items.filter { it.id in selectedIds }
    }
    val folderCount = items.count { it.isFolder }
    val fileCount = items.size - folderCount
    val parent = parentPath(currentPath)
    val title = if (selectionMode) {
        if (selectedIds.size == 1) "1 selected" else "${selectedIds.size} selected"
    } else {
        folderTitle(currentPath)
    }

    fun navigateTo(path: String) {
        currentPath = path
        selectedIds = emptySet()
        locationsExpanded = false
        previewItem = null
    }

    fun toggleSelection(id: String) {
        selectedIds = if (id in selectedIds) selectedIds - id else selectedIds + id
    }

    fun openItem(item: FileItem) {
        if (item.isFolder) {
            navigateTo(childPath(currentPath, item.name))
        } else {
            previewItem = item
        }
    }

    fun confirmDelete() {
        val request = deleteRequest ?: return
        val ids = request.map { it.id }.toSet()
        val batch = repository.delete(currentPath, ids)
        revision++
        deleteRequest = null
        selectedIds = emptySet()
        restoreDeleteFocus = false
        focusFabAfterDialog = true
        val message = if (request.size == 1) {
            "Deleted \"${request.single().name}\""
        } else {
            "Deleted ${request.size} items"
        }
        scope.launch {
            snackbarHostState.currentSnackbarData?.dismiss()
            val result = snackbarHostState.showSnackbar(
                message = message,
                actionLabel = "Undo",
                withDismissAction = true,
                duration = SnackbarDuration.Long,
            )
            if (result == SnackbarResult.ActionPerformed) {
                repository.undo(batch)
                revision++
            }
        }
    }

    fun submitNewFolder() {
        when (val result = repository.createFolder(currentPath, newFolderName)) {
            is CreateFolderResult.Created -> {
                revision++
                createFolderOpen = false
                createError = null
                newFolderName = ""
                focusFabAfterDialog = true
                scope.launch {
                    snackbarHostState.showSnackbar("Folder \"${result.item.name}\" created")
                }
            }
            is CreateFolderResult.Invalid -> createError = result.message
        }
    }

    LaunchedEffect(items) {
        if (selectedIds.isNotEmpty()) {
            val validIds = selectedIds.filter { id -> items.any { it.id == id } }.toSet()
            if (validIds != selectedIds) selectedIds = validIds
        }
    }

    LaunchedEffect(focusFabAfterDialog) {
        if (focusFabAfterDialog) {
            focusFabAfterDialog = false
            runCatching { fabFocus.requestFocus() }
        }
    }

    LaunchedEffect(deleteRequest, restoreDeleteFocus) {
        if (deleteRequest == null && restoreDeleteFocus) {
            restoreDeleteFocus = false
            runCatching { deleteActionFocus.requestFocus() }
        }
    }

    BackHandler(
        enabled = selectedIds.isNotEmpty() || currentPath != ROOT_PATH,
    ) {
        if (selectedIds.isNotEmpty()) {
            selectedIds = emptySet()
        } else {
            parentPath(currentPath)?.let { navigateTo(it) }
        }
    }

    BoxWithConstraints(modifier = modifier.fillMaxSize()) {
        val isWide = maxWidth >= 840.dp
        Scaffold(
            modifier = Modifier.fillMaxSize(),
            containerColor = MaterialTheme.colorScheme.surface,
            topBar = {
                FileTopBar(
                    title = title,
                    selectionMode = selectionMode,
                    parent = parent,
                    isWide = isWide,
                    locationsExpanded = locationsExpanded,
                    currentPath = currentPath,
                    onUp = { parent?.let { navigateTo(it) } },
                    onClearSelection = { selectedIds = emptySet() },
                    onDelete = {
                        val request = items.filter { it.id in selectedIds }
                        if (request.isNotEmpty()) deleteRequest = request
                    },
                    onOpenLocations = { locationsExpanded = true },
                    onDismissLocations = { locationsExpanded = false },
                    onSelectLocation = { path -> navigateTo(path) },
                    deleteFocusRequester = deleteActionFocus,
                    reducedMotion = reducedMotion,
                )
            },
            snackbarHost = {
                SnackbarHost(hostState = snackbarHostState)
            },
            floatingActionButton = {
                val fab: @Composable () -> Unit = {
                    ExtendedFloatingActionButton(
                        onClick = {
                            newFolderName = ""
                            createError = null
                            createFolderOpen = true
                        },
                        modifier = Modifier
                            .focusRequester(fabFocus)
                            .focusable(),
                        icon = { Icon(AppIcons.Add, contentDescription = null) },
                        text = { Text("New folder") },
                    )
                }
                if (reducedMotion) {
                    if (!selectionMode) fab()
                } else {
                    AnimatedVisibility(
                        visible = !selectionMode,
                        enter = scaleIn(
                            animationSpec = MaterialTheme.motionScheme.fastSpatialSpec<Float>(),
                            initialScale = 0.85f,
                        ) + fadeIn(
                            animationSpec = MaterialTheme.motionScheme.fastEffectsSpec<Float>(),
                        ),
                        exit = scaleOut(
                            animationSpec = MaterialTheme.motionScheme.fastSpatialSpec<Float>(),
                            targetScale = 0.85f,
                        ) + fadeOut(
                            animationSpec = MaterialTheme.motionScheme.fastEffectsSpec<Float>(),
                        ),
                        label = "newFolderFab",
                    ) { fab() }
                }
            },
        ) { innerPadding ->
            if (isWide) {
                WideFileBrowser(
                    modifier = Modifier.fillMaxSize().padding(innerPadding),
                    currentPath = currentPath,
                    sortOrder = sortOrder,
                    items = items,
                    selectedIds = selectedIds,
                    selectedItems = selectedItems,
                    selectionMode = selectionMode,
                    folderCount = folderCount,
                    fileCount = fileCount,
                    reducedMotion = reducedMotion,
                    onNavigate = { path -> navigateTo(path) },
                    onOpenItem = { item -> openItem(item) },
                    onToggleSelect = { id -> toggleSelection(id) },
                    onSortSelected = { order -> sortOrder = order },
                )
            } else {
                Box(
                    modifier = Modifier.fillMaxSize().padding(innerPadding),
                    contentAlignment = Alignment.TopCenter,
                ) {
                    FilePane(
                        modifier = Modifier.fillMaxHeight().widthIn(max = 720.dp),
                        currentPath = currentPath,
                        sortOrder = sortOrder,
                        items = items,
                        selectedIds = selectedIds,
                        selectionMode = selectionMode,
                        folderCount = folderCount,
                        fileCount = fileCount,
                        reducedMotion = reducedMotion,
                        onNavigate = { path -> navigateTo(path) },
                        onOpenItem = { item -> openItem(item) },
                        onToggleSelect = { id -> toggleSelection(id) },
                        onSortSelected = { order -> sortOrder = order },
                    )
                }
            }
        }
    }

    deleteRequest?.let { request ->
        DeleteConfirmationDialog(
            items = request,
            folderName = folderTitle(currentPath),
            onConfirm = { confirmDelete() },
            onDismiss = {
                deleteRequest = null
                restoreDeleteFocus = true
            },
        )
    }

    if (createFolderOpen) {
        NewFolderDialog(
            folderName = folderTitle(currentPath),
            name = newFolderName,
            error = createError,
            onNameChange = {
                newFolderName = it
                if (createError != null) createError = null
            },
            onCancel = {
                createFolderOpen = false
                createError = null
                focusFabAfterDialog = true
            },
            onCreate = { submitNewFolder() },
        )
    }

    previewItem?.let { item ->
        FilePreviewDialog(
            item = item,
            path = currentPath,
            onDismiss = { previewItem = null },
        )
    }
}

@Composable
private fun FileTopBar(
    title: String,
    selectionMode: Boolean,
    parent: String?,
    isWide: Boolean,
    locationsExpanded: Boolean,
    currentPath: String,
    onUp: () -> Unit,
    onClearSelection: () -> Unit,
    onDelete: () -> Unit,
    onOpenLocations: () -> Unit,
    onDismissLocations: () -> Unit,
    onSelectLocation: (String) -> Unit,
    deleteFocusRequester: FocusRequester,
    reducedMotion: Boolean,
) {
    val colors = MaterialTheme.colorScheme
    val motion = MaterialTheme.motionScheme
    val containerColor by animateColorAsState(
        targetValue = if (selectionMode) colors.secondaryContainer else colors.surface,
        animationSpec = if (reducedMotion) snap() else motion.fastEffectsSpec(),
        label = "topBarContainer",
    )
    val contentColor by animateColorAsState(
        targetValue = if (selectionMode) colors.onSecondaryContainer else colors.onSurface,
        animationSpec = if (reducedMotion) snap() else motion.fastEffectsSpec(),
        label = "topBarContent",
    )
    TopAppBar(
        title = {
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        },
        navigationIcon = {
            if (selectionMode) {
                IconButton(onClick = onClearSelection) {
                    Icon(AppIcons.Close, contentDescription = "Clear selection")
                }
            } else if (parent != null) {
                IconButton(onClick = onUp) {
                    Icon(
                        AppIcons.ArrowUp,
                        contentDescription = "Go up to ${folderTitle(parent)}",
                    )
                }
            }
        },
        actions = {
            if (selectionMode) {
                IconButton(
                    onClick = onDelete,
                    modifier = Modifier
                        .focusRequester(deleteFocusRequester)
                        .focusable(),
                ) {
                    Icon(
                        AppIcons.Delete,
                        contentDescription = "Delete selected",
                        tint = colors.error,
                    )
                }
            } else if (!isWide) {
                Box {
                    IconButton(onClick = onOpenLocations) {
                        Icon(AppIcons.Storage, contentDescription = "Switch location")
                    }
                    DropdownMenu(
                        expanded = locationsExpanded,
                        onDismissRequest = onDismissLocations,
                    ) {
                        for (location in RAIL_LOCATIONS) {
                            val current = isLocationSelected(currentPath, location.path)
                            DropdownMenuItem(
                                text = { Text(location.label) },
                                leadingIcon = {
                                    Icon(iconForLocation(location.label), contentDescription = null)
                                },
                                trailingIcon = {
                                    if (current) {
                                        Icon(AppIcons.Check, contentDescription = "Current location")
                                    }
                                },
                                onClick = { onSelectLocation(location.path) },
                            )
                        }
                    }
                }
            }
        },
        colors = TopAppBarDefaults.topAppBarColors(
            containerColor = containerColor,
            titleContentColor = contentColor,
            navigationIconContentColor = contentColor,
            actionIconContentColor = contentColor,
        ),
    )
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun BreadcrumbBar(
    path: String,
    onNavigate: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val crumbs = remember(path) { breadcrumbFor(path) }
    FlowRow(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 8.dp)
            .semantics { contentDescription = "Current path: $path" },
        verticalArrangement = Arrangement.Center,
    ) {
        crumbs.forEachIndexed { index, crumb ->
            Row(verticalAlignment = Alignment.CenterVertically) {
                if (index > 0) {
                    Icon(
                        AppIcons.ChevronRight,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp),
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                val isCurrent = index == crumbs.lastIndex
                if (isCurrent) {
                    Text(
                        text = crumb.label,
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 1,
                        modifier = Modifier
                            .padding(horizontal = 8.dp, vertical = 12.dp)
                            .semantics { stateDescription = "Current folder" },
                    )
                } else {
                    TextButton(
                        onClick = { onNavigate(crumb.path) },
                        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 0.dp),
                    ) {
                        Text(crumb.label, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    }
                }
            }
        }
    }
}

@Composable
private fun StorageSummary(modifier: Modifier = Modifier) {
    Surface(
        color = MaterialTheme.colorScheme.surfaceContainerLow,
        modifier = modifier.fillMaxWidth(),
    ) {
        Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    AppIcons.Storage,
                    contentDescription = null,
                    modifier = Modifier.size(20.dp),
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Spacer(Modifier.width(8.dp))
                Text(
                    text = STORAGE_SUMMARY,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                )
            }
            Spacer(Modifier.height(8.dp))
            LinearProgressIndicator(
                progress = { STORAGE_USED_FRACTION },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(6.dp)
                    .semantics { contentDescription = "Storage usage" },
                color = MaterialTheme.colorScheme.primary,
                trackColor = MaterialTheme.colorScheme.surfaceContainerHighest,
            )
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun ListHeader(
    folderCount: Int,
    fileCount: Int,
    sortOrder: SortOrder,
    onSortSelected: (SortOrder) -> Unit,
    modifier: Modifier = Modifier,
) {
    var expanded by remember { mutableStateOf(false) }
    val summary = buildString {
        if (folderCount > 0 || fileCount == 0) {
            append(if (folderCount == 1) "1 folder" else "$folderCount folders")
        }
        if (fileCount > 0) {
            if (isNotEmpty()) append(" · ")
            append(if (fileCount == 1) "1 file" else "$fileCount files")
        }
    }
    FlowRow(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 2.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalArrangement = Arrangement.Center,
    ) {
        Text(
            text = summary,
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(vertical = 12.dp),
        )
        Box {
            TextButton(
                onClick = { expanded = true },
                contentPadding = PaddingValues(horizontal = 8.dp, vertical = 0.dp),
            ) {
                Icon(
                    AppIcons.Sort,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp),
                )
                Spacer(Modifier.width(6.dp))
                Text(
                    text = "Sort: ${sortOrder.label}",
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                    textAlign = TextAlign.Start,
                )
            }
            DropdownMenu(
                expanded = expanded,
                onDismissRequest = { expanded = false },
            ) {
                SortOrder.entries.forEach { option ->
                    DropdownMenuItem(
                        text = { Text(option.label) },
                        leadingIcon = {
                            if (option == sortOrder) {
                                Icon(
                                    AppIcons.Check,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary,
                                )
                            } else {
                                Spacer(Modifier.size(24.dp))
                            }
                        },
                        onClick = {
                            expanded = false
                            onSortSelected(option)
                        },
                        modifier = Modifier.semantics {
                            stateDescription = if (option == sortOrder) "Selected" else "Not selected"
                        },
                    )
                }
            }
        }
    }
}

@Composable
private fun FilePane(
    currentPath: String,
    sortOrder: SortOrder,
    items: List<FileItem>,
    selectedIds: Set<String>,
    selectionMode: Boolean,
    folderCount: Int,
    fileCount: Int,
    reducedMotion: Boolean,
    onNavigate: (String) -> Unit,
    onOpenItem: (FileItem) -> Unit,
    onToggleSelect: (String) -> Unit,
    onSortSelected: (SortOrder) -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(modifier = modifier) {
        BreadcrumbBar(path = currentPath, onNavigate = onNavigate)
        StorageSummary()
        ListHeader(
            folderCount = folderCount,
            fileCount = fileCount,
            sortOrder = sortOrder,
            onSortSelected = onSortSelected,
        )
        if (items.isEmpty()) {
            EmptyFolder(modifier = Modifier.weight(1f).fillMaxWidth())
        } else {
            LazyColumn(
                modifier = Modifier.weight(1f).fillMaxWidth(),
                contentPadding = PaddingValues(bottom = 96.dp),
            ) {
                itemsIndexed(items, key = { _, item -> item.id }) { index, item ->
                    FileRow(
                        item = item,
                        selected = item.id in selectedIds,
                        selectionMode = selectionMode,
                        reducedMotion = reducedMotion,
                        onOpen = { onOpenItem(item) },
                        onToggleSelect = { onToggleSelect(item.id) },
                    )
                    if (index < items.lastIndex) {
                        HorizontalDivider(
                            modifier = Modifier.padding(start = 68.dp, end = 16.dp),
                            color = MaterialTheme.colorScheme.outlineVariant,
                        )
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun FileRow(
    item: FileItem,
    selected: Boolean,
    selectionMode: Boolean,
    reducedMotion: Boolean,
    onOpen: () -> Unit,
    onToggleSelect: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = MaterialTheme.colorScheme
    val motion = MaterialTheme.motionScheme
    val background by animateColorAsState(
        targetValue = if (selected) colors.secondaryContainer else colors.surface,
        animationSpec = if (reducedMotion) snap() else motion.fastEffectsSpec(),
        label = "rowTint",
    )
    val iconContainerColor by animateColorAsState(
        targetValue = if (selected) colors.primaryContainer else colors.surfaceContainerHigh,
        animationSpec = if (reducedMotion) snap() else motion.fastEffectsSpec(),
        label = "rowIconContainer",
    )
    val iconTint by animateColorAsState(
        targetValue = if (selected) colors.onPrimaryContainer else colors.onSurfaceVariant,
        animationSpec = if (reducedMotion) snap() else motion.fastEffectsSpec(),
        label = "rowIconTint",
    )
    val contentColor = if (selected) colors.onSecondaryContainer else colors.onSurface
    val supportingColor = if (selected) colors.onSecondaryContainer else colors.onSurfaceVariant

    Row(
        modifier = modifier
            .fillMaxWidth()
            .background(background)
            .combinedClickable(
                onClick = { if (selectionMode) onToggleSelect() else onOpen() },
                onLongClick = onToggleSelect,
            )
            .semantics {
                contentDescription = "${item.name}, ${item.metadataLine}"
                this.selected = selected
                stateDescription = if (selected) "Selected" else "Not selected"
                role = Role.Button
            }
            .heightIn(min = 64.dp)
            .padding(start = 16.dp, end = 4.dp, top = 8.dp, bottom = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Surface(
            color = iconContainerColor,
            shape = MaterialTheme.shapes.small,
            modifier = Modifier.size(40.dp),
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(
                    imageVector = iconForItem(item),
                    contentDescription = null,
                    tint = iconTint,
                    modifier = Modifier.size(24.dp),
                )
            }
        }
        Spacer(Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = item.name,
                style = MaterialTheme.typography.bodyLarge,
                fontWeight = FontWeight.Medium,
                color = contentColor,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
            Spacer(Modifier.height(2.dp))
            Text(
                text = item.metadataLine,
                style = MaterialTheme.typography.bodySmall,
                color = supportingColor,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
        }
        Spacer(Modifier.width(4.dp))
        Checkbox(
            checked = selected,
            onCheckedChange = { onToggleSelect() },
            modifier = Modifier.semantics { contentDescription = "Select ${item.name}" },
            colors = CheckboxDefaults.colors(
                checkedColor = colors.primary,
                uncheckedColor = if (selected) colors.onSecondaryContainer else colors.onSurfaceVariant,
                checkmarkColor = colors.onPrimary,
            ),
        )
    }
}

@Composable
private fun EmptyFolder(modifier: Modifier = Modifier) {
    Column(
        modifier = modifier.padding(32.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        Icon(
            AppIcons.Folder,
            contentDescription = null,
            modifier = Modifier.size(48.dp),
            tint = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Spacer(Modifier.height(12.dp))
        Text(
            text = "This folder is empty",
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onSurface,
            textAlign = TextAlign.Center,
        )
        Spacer(Modifier.height(4.dp))
        Text(
            text = "Create a folder to get started.",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
        )
    }
}

@Composable
private fun WideFileBrowser(
    currentPath: String,
    sortOrder: SortOrder,
    items: List<FileItem>,
    selectedIds: Set<String>,
    selectedItems: List<FileItem>,
    selectionMode: Boolean,
    folderCount: Int,
    fileCount: Int,
    reducedMotion: Boolean,
    onNavigate: (String) -> Unit,
    onOpenItem: (FileItem) -> Unit,
    onToggleSelect: (String) -> Unit,
    onSortSelected: (SortOrder) -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(modifier = modifier) {
        NavigationRail(
            modifier = Modifier.fillMaxHeight(),
            containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
        ) {
            Spacer(Modifier.height(8.dp))
            for (location in RAIL_LOCATIONS) {
                NavigationRailItem(
                    selected = isLocationSelected(currentPath, location.path),
                    onClick = { onNavigate(location.path) },
                    icon = {
                        Icon(iconForLocation(location.label), contentDescription = null)
                    },
                    label = {
                        Text(
                            text = location.label,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    },
                )
            }
        }
        Box(
            modifier = Modifier.weight(1f).fillMaxHeight(),
            contentAlignment = Alignment.TopCenter,
        ) {
            Row(modifier = Modifier.widthIn(max = 1120.dp).fillMaxSize()) {
                FilePane(
                    modifier = Modifier.weight(1.25f).fillMaxHeight(),
                    currentPath = currentPath,
                    sortOrder = sortOrder,
                    items = items,
                    selectedIds = selectedIds,
                    selectionMode = selectionMode,
                    folderCount = folderCount,
                    fileCount = fileCount,
                    reducedMotion = reducedMotion,
                    onNavigate = onNavigate,
                    onOpenItem = onOpenItem,
                    onToggleSelect = onToggleSelect,
                    onSortSelected = onSortSelected,
                )
                VerticalDivider(
                    modifier = Modifier.fillMaxHeight(),
                    color = MaterialTheme.colorScheme.outlineVariant,
                )
                DetailsPane(
                    modifier = Modifier.weight(1f).fillMaxHeight(),
                    currentPath = currentPath,
                    totalItems = items.size,
                    selectedItems = selectedItems,
                    sortOrder = sortOrder,
                )
            }
        }
    }
}

@Composable
private fun DetailsPane(
    currentPath: String,
    totalItems: Int,
    selectedItems: List<FileItem>,
    sortOrder: SortOrder,
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier = modifier,
        color = MaterialTheme.colorScheme.surfaceContainerLow,
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(20.dp),
        ) {
            Text(
                text = "Details",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.semantics { heading() },
            )
            Spacer(Modifier.height(16.dp))
            if (selectedItems.isNotEmpty()) {
                Text(
                    text = if (selectedItems.size == 1) "1 item selected" else "${selectedItems.size} items selected",
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurface,
                )
                Spacer(Modifier.height(8.dp))
                Text(
                    text = "Use the delete action in the top bar to remove the selection. Undo is available right after.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            } else {
                Text(
                    text = "Current location",
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Spacer(Modifier.height(4.dp))
                Text(
                    text = currentPath,
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurface,
                )
                Spacer(Modifier.height(16.dp))
                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                Spacer(Modifier.height(16.dp))
                Text(
                    text = "Items in view",
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Spacer(Modifier.height(4.dp))
                Text(
                    text = if (totalItems == 1) "1 item" else "$totalItems items",
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurface,
                )
                Spacer(Modifier.height(16.dp))
                Text(
                    text = "Sort order",
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Spacer(Modifier.height(4.dp))
                Text(
                    text = "Sorted by ${sortOrder.label}",
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurface,
                )
            }
        }
    }
}

@Composable
private fun DeleteConfirmationDialog(
    items: List<FileItem>,
    folderName: String,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit,
) {
    val cancelFocus = remember { FocusRequester() }
    val title = if (items.size == 1) {
        "Delete \"${items.single().name}\"?"
    } else {
        "Delete ${items.size} items?"
    }
    val body = if (items.size == 1) {
        "This item will be removed from $folderName. You can undo right after."
    } else {
        "These ${items.size} items will be removed from $folderName. You can undo right after."
    }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(title, maxLines = 3, overflow = TextOverflow.Ellipsis) },
        text = { Text(body) },
        confirmButton = {
            TextButton(onClick = onConfirm) {
                Text("Delete", color = MaterialTheme.colorScheme.error)
            }
        },
        dismissButton = {
            TextButton(
                onClick = onDismiss,
                modifier = Modifier.focusRequester(cancelFocus).focusable(),
            ) {
                Text("Cancel")
            }
        },
    )
    LaunchedEffect(Unit) {
        runCatching { cancelFocus.requestFocus() }
    }
}

@Composable
private fun NewFolderDialog(
    folderName: String,
    name: String,
    error: String?,
    onNameChange: (String) -> Unit,
    onCancel: () -> Unit,
    onCreate: () -> Unit,
) {
    val fieldFocus = remember { FocusRequester() }
    AlertDialog(
        onDismissRequest = onCancel,
        title = { Text("New folder") },
        text = {
            Column {
                Text(
                    text = "Location: $folderName",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Spacer(Modifier.height(12.dp))
                OutlinedTextField(
                    value = name,
                    onValueChange = onNameChange,
                    label = { Text("Folder name") },
                    isError = error != null,
                    supportingText = {
                        if (error != null) {
                            Text(error)
                        }
                    },
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .focusRequester(fieldFocus),
                )
            }
        },
        confirmButton = {
            TextButton(onClick = onCreate) {
                Text("Create")
            }
        },
        dismissButton = {
            TextButton(onClick = onCancel) {
                Text("Cancel")
            }
        },
    )
    LaunchedEffect(Unit) {
        runCatching { fieldFocus.requestFocus() }
    }
}

@Composable
private fun FilePreviewDialog(
    item: FileItem,
    path: String,
    onDismiss: () -> Unit,
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        icon = {
            Icon(
                imageVector = iconForItem(item),
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
            )
        },
        title = { Text(item.name, maxLines = 3, overflow = TextOverflow.Ellipsis) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    text = item.kind.typeLabel,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                )
                Text(
                    text = "Size: ${formatSize(item.sizeBytes)}",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Text(
                    text = "Modified: ${item.modifiedLabel}",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Text(
                    text = "Location: $path",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text("Done")
            }
        },
    )
}

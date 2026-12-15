package com.md3eval.app.ui

import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Checkbox
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.md3eval.app.state.EntryKind
import com.md3eval.app.state.FileBrowserState
import com.md3eval.app.state.FileEntry
import com.md3eval.app.state.SortMode

@Composable
fun FileScreen(snackbar: SnackbarController, modifier: Modifier = Modifier) {
    var browser by remember { mutableStateOf(FileBrowserState()) }
    var deleteConfirm by remember { mutableStateOf(false) }
    var showCreate by remember { mutableStateOf(false) }
    var createName by remember { mutableStateOf("") }
    var createError by remember { mutableStateOf<String?>(null) }
    var sortMenuOpen by remember { mutableStateOf(false) }
    val wide = LocalWideLayout.current

    val onOpenEntry: (FileEntry) -> Unit = { entry ->
        val next = browser.open(entry)
        if (next != null) {
            browser = next
            sortMenuOpen = false
        } else {
            snackbar.show("Opened ${entry.name}")
        }
    }

    if (wide) {
        Row(Modifier.fillMaxSize()) {
            Box(Modifier.weight(1f).fillMaxHeight()) {
                FileListPane(
                    browser = browser,
                    sortMenuOpen = sortMenuOpen,
                    onSortMenuChange = { sortMenuOpen = it },
                    onSort = { browser = browser.changeSort(it) },
                    onUp = { browser = browser.goUp() },
                    onOpenEntry = onOpenEntry,
                    onToggleSelect = { browser = browser.toggleSelection(it) },
                    onDelete = { deleteConfirm = true },
                    onNewFolder = {
                        createName = ""
                        createError = null
                        showCreate = true
                    },
                )
            }
            Column(
                Modifier
                    .width(300.dp)
                    .verticalScroll(rememberScrollState())
                    .padding(16.dp),
            ) {
                Text("Storage", style = MaterialTheme.typography.titleMedium)
                Text(
                    text = browser.storageSummary,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Spacer(Modifier.height(12.dp))
                Text("Selection", style = MaterialTheme.typography.titleMedium)
                Text(
                    text = if (browser.selected.isEmpty()) "No items selected" else "${browser.selected.size} selected",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Spacer(Modifier.height(12.dp))
                Text("Sort", style = MaterialTheme.typography.titleMedium)
                Text(
                    text = browser.sortMode.label,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
    } else {
        FileListPane(
            browser = browser,
            sortMenuOpen = sortMenuOpen,
            onSortMenuChange = { sortMenuOpen = it },
            onSort = { browser = browser.changeSort(it) },
            onUp = { browser = browser.goUp() },
            onOpenEntry = onOpenEntry,
            onToggleSelect = { browser = browser.toggleSelection(it) },
            onDelete = { deleteConfirm = true },
            onNewFolder = {
                createName = ""
                createError = null
                showCreate = true
            },
            modifier = Modifier.fillMaxSize(),
        )
    }

    if (deleteConfirm) {
        AlertDialog(
            onDismissRequest = { deleteConfirm = false },
            title = { Text("Delete items?") },
            text = { Text("Delete ${browser.selected.size} item(s) from this folder?") },
            confirmButton = {
                Button(
                    onClick = {
                        val previous = browser
                        val (next, removed) = browser.deleteSelected()
                        browser = next
                        deleteConfirm = false
                        snackbar.show("Deleted ${removed.size} item(s)", actionLabel = "Undo") {
                            browser = previous.clearSelection()
                        }
                    },
                    modifier = Modifier.testTag("confirm_delete"),
                ) {
                    Text("Delete")
                }
            },
            dismissButton = {
                TextButton(onClick = { deleteConfirm = false }) { Text("Cancel") }
            },
        )
    }

    if (showCreate) {
        AlertDialog(
            onDismissRequest = { showCreate = false },
            title = { Text("New folder") },
            text = {
                Column {
                    OutlinedTextField(
                        value = createName,
                        onValueChange = {
                            createName = it
                            createError = null
                        },
                        label = { Text("Folder name") },
                        isError = createError != null,
                        supportingText = { createError?.let { Text(it) } },
                        singleLine = true,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("file_create_field"),
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        val (next, error) = browser.createFolder(createName)
                        if (error == null) {
                            browser = next
                            showCreate = false
                            createName = ""
                            createError = null
                            snackbar.show("Folder created")
                        } else {
                            createError = error
                        }
                    },
                    modifier = Modifier.testTag("file_create_confirm"),
                ) {
                    Text("Create")
                }
            },
            dismissButton = {
                TextButton(onClick = { showCreate = false }) { Text("Cancel") }
            },
        )
    }
}

@Composable
private fun FileListPane(
    browser: FileBrowserState,
    sortMenuOpen: Boolean,
    onSortMenuChange: (Boolean) -> Unit,
    onSort: (SortMode) -> Unit,
    onUp: () -> Unit,
    onOpenEntry: (FileEntry) -> Unit,
    onToggleSelect: (String) -> Unit,
    onDelete: () -> Unit,
    onNewFolder: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val rows = remember(browser.entries, browser.sortMode) { browser.sortedEntries() }
    Box(modifier) {
        Column(
            Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(16.dp)
                .padding(bottom = 88.dp),
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(
                    onClick = onUp,
                    enabled = browser.canGoUp(),
                    modifier = Modifier
                        .size(48.dp)
                        .testTag("file_up")
                        .semantics { contentDescription = "Up one folder" },
                ) {
                    Text("↑")
                }
                Column(Modifier.weight(1f)) {
                    Text(
                        text = "Local Files",
                        style = MaterialTheme.typography.titleSmall,
                        color = MaterialTheme.colorScheme.primary,
                    )
                    Text(
                        text = browser.pathLabel,
                        style = MaterialTheme.typography.titleMedium,
                        modifier = Modifier.testTag("file_path"),
                    )
                }
            }
            Text(
                text = browser.storageSummary,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier
                    .padding(top = 2.dp, bottom = 8.dp)
                    .testTag("file_storage"),
            )

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Box {
                    OutlinedButton(
                        onClick = { onSortMenuChange(true) },
                        modifier = Modifier.testTag("file_sort_button"),
                    ) {
                        Text("Sort: ${browser.sortMode.label}")
                    }
                    DropdownMenu(
                        expanded = sortMenuOpen,
                        onDismissRequest = { onSortMenuChange(false) },
                    ) {
                        SortMode.entries.forEach { mode ->
                            DropdownMenuItem(
                                text = { Text(mode.label) },
                                onClick = {
                                    onSort(mode)
                                    onSortMenuChange(false)
                                },
                                modifier = Modifier.testTag("sort_option_${mode.name.lowercase()}"),
                            )
                        }
                    }
                }
            }

            if (browser.selected.isNotEmpty()) {
                Spacer(Modifier.height(8.dp))
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = MaterialTheme.colorScheme.secondaryContainer,
                    tonalElevation = 3.dp,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("file_selection_bar"),
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            text = "${browser.selected.size} selected",
                            style = MaterialTheme.typography.bodyMedium,
                            modifier = Modifier.weight(1f),
                        )
                        Button(
                            onClick = onDelete,
                            modifier = Modifier.testTag("file_delete"),
                        ) {
                            Text("Delete")
                        }
                    }
                }
            }

            Spacer(Modifier.height(8.dp))

            if (rows.isEmpty()) {
                Text(
                    text = "This folder is empty",
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier
                        .padding(vertical = 24.dp)
                        .testTag("file_empty"),
                )
            }

            rows.forEach { entry ->
                val selected = entry.name in browser.selected
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 56.dp)
                        .clickable { onOpenEntry(entry) }
                        .testTag("file_row")
                        .padding(vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Checkbox(
                        checked = selected,
                        onCheckedChange = { onToggleSelect(entry.name) },
                        modifier = Modifier
                            .testTag("file_select_${entry.name}")
                            .semantics { contentDescription = "Select ${entry.name}" },
                    )
                    Text(
                        text = if (entry.kind == EntryKind.Folder) "▸" else "•",
                        modifier = Modifier.width(28.dp),
                        color = if (entry.kind == EntryKind.Folder) {
                            MaterialTheme.colorScheme.primary
                        } else {
                            MaterialTheme.colorScheme.onSurfaceVariant
                        },
                    )
                    Column(Modifier.weight(1f)) {
                        Text(
                            text = entry.name,
                            style = MaterialTheme.typography.bodyLarge,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis,
                        )
                        Text(
                            text = "${entry.meta} · ${entry.modified}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                }
                HorizontalDivider()
            }
        }

        FloatingActionButton(
            onClick = onNewFolder,
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(16.dp)
                .testTag("file_new_folder")
                .semantics { contentDescription = "New folder" },
        ) {
            Text("+")
        }
    }
}

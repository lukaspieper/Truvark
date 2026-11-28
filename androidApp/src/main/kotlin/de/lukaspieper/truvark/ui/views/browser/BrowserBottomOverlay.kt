/*
 * SPDX-FileCopyrightText: 2024 Lukas Pieper
 *
 * SPDX-License-Identifier: GPL-3.0-or-later
 */

package de.lukaspieper.truvark.ui.views.browser

import androidx.annotation.StringRes
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.slideInVertically
import androidx.compose.foundation.layout.Arrangement.spacedBy
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.FloatingToolbarDefaults
import androidx.compose.material3.HorizontalFloatingToolbar
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.PlainTooltip
import androidx.compose.material3.Text
import androidx.compose.material3.TooltipAnchorPosition
import androidx.compose.material3.TooltipBox
import androidx.compose.material3.TooltipDefaults
import androidx.compose.material3.rememberTooltipState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.key
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.PreviewParameter
import androidx.compose.ui.unit.dp
import de.lukaspieper.truvark.R
import de.lukaspieper.truvark.ui.controls.SafeDrawingScaffold
import de.lukaspieper.truvark.ui.icons.MaterialSymbols
import de.lukaspieper.truvark.ui.preview.BrowserSelectionStatePreviewParameterProvider
import de.lukaspieper.truvark.ui.preview.PagePreviews
import de.lukaspieper.truvark.ui.preview.PreviewHost
import de.lukaspieper.truvark.ui.preview.PreviewSampleData
import de.lukaspieper.truvark.ui.theme.paddings
import de.lukaspieper.truvark.ui.views.browser.dialogs.BrowserDialogs

@Composable
internal fun BrowserBottomOverlay(
    folderHierarchyLevel: BrowserViewModel.FolderHierarchyLevel,
    selectionState: SelectionState,
    isRootLevel: Boolean,
    decryptSelectedCipherEntities: () -> Unit,
    relocateSelectedCipherEntities: () -> Unit,
    showDialog: (BrowserDialogs) -> Unit,
) {
    Box(contentAlignment = Alignment.BottomEnd) {
        AnimatedVisibility(
            visible = selectionState.mode == SelectionState.SelectionMode.NONE,
            enter = EnterTransition.None
        ) {
            Column(
                verticalArrangement = spacedBy(MaterialTheme.paddings.medium),
                horizontalAlignment = Alignment.End
            ) {
                FloatingActionButton(
                    onClick = { showDialog(BrowserDialogs.ENCRYPT) },
                    content = { Icon(MaterialSymbols.FileOpen, null) }
                )

                FloatingActionButton(
                    onClick = { showDialog(BrowserDialogs.NEW_FOLDER) },
                    content = { Icon(MaterialSymbols.CreateNewFolder, null) }
                )
            }
        }

        AnimatedVisibility(
            visible = selectionState.mode != SelectionState.SelectionMode.NONE,
            enter = slideInVertically { height -> height },
            exit = ExitTransition.None
        ) {
            BrowserModeBar(
                folderHierarchyLevel = folderHierarchyLevel,
                selectionState = selectionState,
                isRootLevel = isRootLevel,
                decryptSelectedCipherEntities = decryptSelectedCipherEntities,
                relocateSelectedCipherEntities = relocateSelectedCipherEntities,
                showDialog = showDialog
            )
        }
    }
}

@Composable
private fun BrowserModeBar(
    folderHierarchyLevel: BrowserViewModel.FolderHierarchyLevel,
    selectionState: SelectionState,
    isRootLevel: Boolean,
    decryptSelectedCipherEntities: () -> Unit,
    relocateSelectedCipherEntities: () -> Unit,
    showDialog: (BrowserDialogs) -> Unit
) {
    HorizontalFloatingToolbar(
        expanded = true,
        colors = FloatingToolbarDefaults.vibrantFloatingToolbarColors(),
        floatingActionButton = {
            FloatingToolbarDefaults.VibrantFloatingActionButton(
                onClick = selectionState::disableSelectionMode,
                content = { Icon(MaterialSymbols.Close, null) }
            )
        }
    ) {
        when (selectionState.mode) {
            SelectionState.SelectionMode.NONE -> Unit

            SelectionState.SelectionMode.SELECTION -> {
                SelectionModeBar(
                    numberOfSelections = selectionState.numberOfSelections,
                    numberOfCipherEntities = folderHierarchyLevel.entitySize,
                    enableRelocationMode = { selectionState.enableRelocationMode(folderHierarchyLevel.folder) },
                    selectAll = {
                        selectionState.selectFolders(folderHierarchyLevel.folders)
                        selectionState.selectFiles(folderHierarchyLevel.files)
                    },
                    showDeleteSelectionDialog = { showDialog(BrowserDialogs.DELETE_SELECTION) },
                    decryptSelectedCipherEntities = decryptSelectedCipherEntities
                )
            }

            SelectionState.SelectionMode.RELOCATION -> {
                val destinationMessage = when {
                    folderHierarchyLevel.folder.id == selectionState.relocationSourceFolder?.id -> {
                        R.string.relocation_same_folder
                    }

                    isRootLevel && selectionState.selectedFiles.isNotEmpty() -> {
                        R.string.note_relocate_files_to_root
                    }

                    else -> null
                }

                RelocationModeBar(
                    numberOfSelectedFolders = selectionState.selectedFolders.size,
                    numberOfSelectedFiles = selectionState.selectedFiles.size,
                    destinationMessage = destinationMessage,
                    relocateSelectedCipherEntities = relocateSelectedCipherEntities
                )
            }
        }
    }
}

@Composable
private fun SelectionModeBar(
    numberOfSelections: Int,
    numberOfCipherEntities: Int,
    enableRelocationMode: () -> Unit,
    selectAll: () -> Unit,
    showDeleteSelectionDialog: () -> Unit,
    decryptSelectedCipherEntities: () -> Unit
) {
    Text(
        text = "$numberOfSelections/$numberOfCipherEntities",
        modifier = Modifier.padding(horizontal = MaterialTheme.paddings.medium)
    )

    IconButton(
        onClick = selectAll,
        content = { Icon(MaterialSymbols.SelectAll, null) }
    )
    IconButton(
        onClick = decryptSelectedCipherEntities,
        content = { Icon(MaterialSymbols.LockOpen, null) }
    )
    IconButton(
        onClick = enableRelocationMode,
        content = { Icon(MaterialSymbols.DriveFileMove, null) }
    )
    IconButton(
        onClick = showDeleteSelectionDialog,
        content = { Icon(MaterialSymbols.Delete, null) }
    )
}

@Composable
private fun RelocationModeBar(
    numberOfSelectedFolders: Int,
    numberOfSelectedFiles: Int,
    @StringRes destinationMessage: Int?,
    relocateSelectedCipherEntities: () -> Unit
) {
    RelocationSelectionCount(
        icon = MaterialSymbols.Folder,
        count = numberOfSelectedFolders
    )

    RelocationSelectionCount(
        icon = MaterialSymbols.InsertDriveFile,
        count = numberOfSelectedFiles
    )

    RelocationMoveButton(
        destinationMessage = destinationMessage,
        onClick = relocateSelectedCipherEntities,
        modifier = Modifier.padding(start = MaterialTheme.paddings.medium)
    )
}

@Composable
private fun RelocationSelectionCount(
    icon: ImageVector,
    count: Int,
    modifier: Modifier = Modifier
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = spacedBy(MaterialTheme.paddings.extraSmall),
        modifier = modifier.padding(start = MaterialTheme.paddings.small)
    ) {
        Icon(icon, contentDescription = null, modifier = Modifier.size(20.dp))
        Text(
            text = count.toString(),
            style = MaterialTheme.typography.labelLarge
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun RelocationMoveButton(
    @StringRes destinationMessage: Int?,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val tooltipState = key(destinationMessage != null) {
        rememberTooltipState(initialIsVisible = destinationMessage != null, isPersistent = true)
    }

    TooltipBox(
        positionProvider = TooltipDefaults.rememberTooltipPositionProvider(TooltipAnchorPosition.Above),
        tooltip = {
            if (destinationMessage != null) {
                PlainTooltip(caretShape = TooltipDefaults.caretShape()) {
                    Text(stringResource(destinationMessage))
                }
            }
        },
        state = tooltipState,
        modifier = modifier,
        onDismissRequest = {},
        enableUserInput = false
    ) {
        Button(onClick = onClick, enabled = destinationMessage == null) {
            Text(stringResource(R.string.move_here))
        }
    }
}

@PagePreviews
@Composable
private fun BrowserBottomOverlayPreview(
    @PreviewParameter(BrowserSelectionStatePreviewParameterProvider::class) selectionState: SelectionState
) = PreviewHost {
    SafeDrawingScaffold(
        largeTopAppBarTitle = PreviewSampleData.folderHierarchyLevel.folder.displayName,
        bottomOverlay = {
            BrowserBottomOverlay(
                folderHierarchyLevel = PreviewSampleData.folderHierarchyLevel,
                selectionState = selectionState,
                isRootLevel = false,
                decryptSelectedCipherEntities = {},
                relocateSelectedCipherEntities = {},
                showDialog = {},
            )
        },
    ) { _ ->
        Spacer(Modifier.fillMaxSize())
    }
}

/*
 * SPDX-FileCopyrightText: 2024 Lukas Pieper
 *
 * SPDX-License-Identifier: GPL-3.0-or-later
 */

package de.lukaspieper.truvark.ui.views.browser

import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.tooling.preview.PreviewParameter
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil3.ImageLoader
import de.lukaspieper.truvark.KoinModule
import de.lukaspieper.truvark.ListPaneRoute
import de.lukaspieper.truvark.R
import de.lukaspieper.truvark.Route
import de.lukaspieper.truvark.SinglePaneRoute
import de.lukaspieper.truvark.domain.browser.BrowserLayout
import de.lukaspieper.truvark.domain.entities.CipherFileEntity
import de.lukaspieper.truvark.domain.entities.CipherFolderEntity
import de.lukaspieper.truvark.ui.controls.SafeDrawingScaffold
import de.lukaspieper.truvark.ui.icons.MaterialSymbols
import de.lukaspieper.truvark.ui.preview.BooleanPreviewParameterProvider
import de.lukaspieper.truvark.ui.preview.PagePreviews
import de.lukaspieper.truvark.ui.preview.PreviewHost
import de.lukaspieper.truvark.ui.preview.PreviewSampleData
import de.lukaspieper.truvark.ui.views.browser.dialogs.BrowserDialogHost
import de.lukaspieper.truvark.ui.views.browser.dialogs.BrowserDialogs
import kotlinx.coroutines.delay
import kotlin.time.Duration.Companion.seconds
import kotlin.uuid.Uuid

@Composable
public fun BrowserPage(
    route: SinglePaneRoute.Browser,
    navigateTo: (Route) -> Unit,
    navigateBack: () -> Unit,
    viewModel: BrowserViewModel,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val layout by viewModel.layout.collectAsStateWithLifecycle(BrowserLayout.GRID)
    var visibleDialog by rememberSaveable { mutableStateOf(BrowserDialogs.NONE) }
    var isVaultLockingConfirmed by rememberSaveable { mutableStateOf(false) }

    BackHandler {
        if (viewModel.isRootLevel.not()) {
            viewModel.navigateToParentFolder()
        } else if (isVaultLockingConfirmed) {
            isVaultLockingConfirmed = false
            KoinModule.closeUnlockedVaultScope(route.vaultId)
            navigateBack()
        } else {
            isVaultLockingConfirmed = true
            // TODO: Replace Toast with Snackbar.
            Toast.makeText(context, R.string.confirm_lock_vault, Toast.LENGTH_SHORT).show()
        }
    }

    LaunchedEffect(isVaultLockingConfirmed) {
        if (isVaultLockingConfirmed) {
            delay(2.seconds)
            isVaultLockingConfirmed = false
        }
    }

    LifecycleEventEffect(Lifecycle.Event.ON_RESUME) {
        viewModel.checkForVaultNameUpdates()
    }

    BrowserView(
        folderHierarchyLevel = viewModel.sortedCurrentFolderHierarchyLevel,
        selectionState = viewModel.selectionState,
        isRootLevel = viewModel.isRootLevel,
        layout = layout,
        decryptSelectedCipherEntities = viewModel::decryptSelectedCipherEntities,
        relocateSelectedCipherEntities = viewModel::relocateSelectedCipherEntities,
        showDialog = { visibleDialog = it },
        navigateToSettings = {
            isVaultLockingConfirmed = false
            navigateTo(ListPaneRoute.SettingsHome(route.vaultId))
        },
        lockVault = {
            isVaultLockingConfirmed = false
            KoinModule.closeUnlockedVaultScope(route.vaultId)
            navigateBack()
        },
        navigateToFilePresenter = { cipherFileEntity ->
            isVaultLockingConfirmed = false
            navigateTo(
                SinglePaneRoute.Presenter(
                    route.vaultId,
                    viewModel.sortedCurrentFolderHierarchyLevel.folder.id,
                    cipherFileEntity.id
                )
            )
        },
        navigateToFolder = viewModel::navigateToFolder,
        navigateToParentFolder = viewModel::navigateToParentFolder,
        imageLoader = viewModel.imageLoader,
        modifier = modifier,
    )

    BrowserDialogHost(
        visibleDialog = visibleDialog,
        hideDialog = { visibleDialog = BrowserDialogs.NONE },
        layout = layout,
        folderName = viewModel.sortedCurrentFolderHierarchyLevel.folder.displayName,
        isRootLevel = viewModel.isRootLevel,
        createFolder = viewModel::createCipherFolderEntity,
        renameFolder = viewModel::renameCipherFolderEntity,
        encryptFiles = viewModel::encryptFiles,
        encryptDirectory = viewModel::encryptDirectory,
        deleteSelectedCipherEntities = viewModel::deleteSelectedCipherEntities,
        updateLayout = viewModel::updateLayout,
        sortState = viewModel.browserSortState,
        updateSortCriterion = viewModel::updateSortCriterion,
        updateSortDirection = viewModel::updateSortDirection,
    )
}

@Composable
private fun BrowserView(
    folderHierarchyLevel: BrowserViewModel.FolderHierarchyLevel,
    selectionState: SelectionState,
    isRootLevel: Boolean,
    layout: BrowserLayout,
    decryptSelectedCipherEntities: () -> Unit,
    relocateSelectedCipherEntities: () -> Unit,
    showDialog: (BrowserDialogs) -> Unit,
    navigateToSettings: () -> Unit,
    lockVault: () -> Unit,
    navigateToFilePresenter: (CipherFileEntity) -> Unit,
    navigateToFolder: (Uuid, CipherFolderEntity) -> Unit,
    navigateToParentFolder: () -> Unit,
    imageLoader: ImageLoader,
    modifier: Modifier = Modifier
) {
    SafeDrawingScaffold(
        modifier = modifier,
        largeTopAppBarTitle = folderHierarchyLevel.folder.displayName,
        largeTopAppBarActions = {
            IconButton(
                onClick = { showDialog(BrowserDialogs.BROWSER_OPTIONS) },
                content = { Icon(MaterialSymbols.Sort, null) }
            )

            if (isRootLevel) {
                IconButton(
                    onClick = navigateToSettings,
                    content = { Icon(MaterialSymbols.Settings, null) }
                )
            } else {
                IconButton(
                    onClick = { showDialog(BrowserDialogs.RENAME_FOLDER) },
                    content = { Icon(MaterialSymbols.Edit, null) }
                )
            }
        },
        largeTopAppBarNavigationIcon = {
            if (!isRootLevel) {
                IconButton(
                    onClick = navigateToParentFolder,
                    content = { Icon(MaterialSymbols.ArrowBack, null) }
                )
            } else {
                IconButton(
                    onClick = lockVault,
                    content = {
                        Icon(
                            imageVector = MaterialSymbols.Close,
                            contentDescription = null
                        )
                    }
                )
            }
        },
        bottomOverlay = {
            BrowserBottomOverlay(
                folderHierarchyLevel = folderHierarchyLevel,
                selectionState = selectionState,
                isRootLevel = isRootLevel,
                decryptSelectedCipherEntities = decryptSelectedCipherEntities,
                relocateSelectedCipherEntities = relocateSelectedCipherEntities,
                showDialog = showDialog
            )
        }
    ) { paddingValues ->
        CipherEntityGrid(
            folderHierarchyLevel = folderHierarchyLevel,
            selectionState = selectionState,
            isListLayout = layout == BrowserLayout.LIST,
            onFileClick = navigateToFilePresenter,
            onFolderClick = navigateToFolder,
            contentPadding = paddingValues,
            imageLoader = imageLoader
        )
    }
}

@PagePreviews
@Composable
private fun NonRootFolderPreview(
    @PreviewParameter(BooleanPreviewParameterProvider::class) isListLayout: Boolean
) = PreviewHost {
    BrowserView(
        folderHierarchyLevel = PreviewSampleData.folderHierarchyLevel,
        selectionState = SelectionState(),
        isRootLevel = false,
        layout = if (isListLayout) BrowserLayout.LIST else BrowserLayout.GRID,
        decryptSelectedCipherEntities = {},
        relocateSelectedCipherEntities = {},
        showDialog = {},
        navigateToSettings = {},
        lockVault = {},
        navigateToFilePresenter = {},
        navigateToFolder = { _, _ -> },
        navigateToParentFolder = {},
        imageLoader = ImageLoader(LocalContext.current)
    )
}

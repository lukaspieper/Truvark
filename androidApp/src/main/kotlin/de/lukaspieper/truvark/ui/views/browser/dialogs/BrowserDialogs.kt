/*
 * SPDX-FileCopyrightText: 2026 Lukas Pieper
 *
 * SPDX-License-Identifier: GPL-3.0-or-later
 */

package de.lukaspieper.truvark.ui.views.browser.dialogs

import android.net.Uri
import androidx.compose.runtime.Composable
import de.lukaspieper.truvark.domain.browser.BrowserViewOptions

internal enum class BrowserDialogs {
    NONE,
    BROWSER_OPTIONS,
    NEW_FOLDER,
    RENAME_FOLDER,
    ENCRYPT,
    DELETE_SELECTION
}

@Composable
internal fun BrowserDialogHost(
    visibleDialog: BrowserDialogs,
    hideDialog: () -> Unit,
    folderName: String,
    isRootLevel: Boolean,
    createFolder: suspend (String) -> Boolean,
    renameFolder: suspend (String) -> Boolean,
    encryptFiles: (List<Uri>, Boolean) -> Unit,
    encryptDirectory: (Uri, Boolean) -> Unit,
    deleteSelectedCipherEntities: () -> Unit,
    browserViewOptions: BrowserViewOptions,
    applyBrowserViewOptions: (BrowserViewOptions) -> Unit,
    saveBrowserViewOptions: () -> Unit,
) {
    when (visibleDialog) {
        BrowserDialogs.NONE -> Unit

        BrowserDialogs.BROWSER_OPTIONS -> BrowserOptionsDialog(
            hideDialog = hideDialog,
            browserViewOptions = browserViewOptions,
            applyBrowserViewOptions = applyBrowserViewOptions,
            saveBrowserViewOptions = saveBrowserViewOptions,
        )

        BrowserDialogs.NEW_FOLDER -> NewFolderDialog(
            hideDialog = hideDialog,
            createFolder = createFolder,
        )

        BrowserDialogs.RENAME_FOLDER -> RenameFolderDialog(
            hideDialog = hideDialog,
            folderName = folderName,
            renameFolder = renameFolder,
        )

        BrowserDialogs.ENCRYPT -> EncryptFilesDialog(
            hideDialog = hideDialog,
            encryptFiles = encryptFiles,
            encryptDirectory = encryptDirectory,
            forceDirectoryEncryption = isRootLevel,
        )

        BrowserDialogs.DELETE_SELECTION -> DeleteSelectionDialog(
            hideDialog = hideDialog,
            deleteSelectedCipherEntities = deleteSelectedCipherEntities,
        )
    }
}

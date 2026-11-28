/*
 * SPDX-FileCopyrightText: 2026 Lukas Pieper
 *
 * SPDX-License-Identifier: GPL-3.0-or-later
 */

package de.lukaspieper.truvark.ui.preview

import androidx.compose.ui.tooling.preview.PreviewParameterProvider
import de.lukaspieper.truvark.ui.preview.PreviewSampleData.cipherFileEntities
import de.lukaspieper.truvark.ui.preview.PreviewSampleData.cipherFolderEntities
import de.lukaspieper.truvark.ui.preview.PreviewSampleData.folderHierarchyLevel
import de.lukaspieper.truvark.ui.views.browser.SelectionState

internal class BrowserSelectionStatePreviewParameterProvider : PreviewParameterProvider<SelectionState> {

    override val values: Sequence<SelectionState>
        get() = sequenceOf(
            SelectionState(),
            createSelectionState(),
            createSelectionState().apply { enableRelocationMode(folderHierarchyLevel.folder) },
        )

    override fun getDisplayName(index: Int): String? = when (index) {
        0 -> "None"
        1 -> "Selection"
        2 -> "Relocation"
        else -> null
    }

    private fun createSelectionState(): SelectionState {
        return SelectionState(
            initialSelectedFolders = setOf(cipherFolderEntities[2], cipherFolderEntities[4]),
            initialSelectedFiles = setOf(cipherFileEntities[2], cipherFileEntities[5], cipherFileEntities[6]),
        )
    }
}

/*
 * SPDX-FileCopyrightText: 2026 Lukas Pieper
 *
 * SPDX-License-Identifier: GPL-3.0-or-later
 */

package de.lukaspieper.truvark.domain.browser

import androidx.compose.runtime.Immutable
import de.lukaspieper.truvark.domain.entities.CipherFileEntity
import de.lukaspieper.truvark.domain.entities.CipherFolderEntity

@Immutable
public data class BrowserViewOptions(
    public val layout: BrowserLayout = BrowserLayout.GRID,
    public val sortCriterion: BrowserSortCriterion = BrowserSortCriterion.CREATION_TIMESTAMP,
    public val sortDirection: BrowserSortDirection = BrowserSortDirection.DESCENDING,
) {
    public val folderComparator: Comparator<CipherFolderEntity> =
        sortCriterion.folderComparator.withDirection(sortDirection)

    public val fileComparator: Comparator<CipherFileEntity> = sortCriterion.fileComparator.withDirection(sortDirection)

    private fun <T> Comparator<T>.withDirection(direction: BrowserSortDirection): Comparator<T> {
        return when (direction) {
            BrowserSortDirection.ASCENDING -> this
            BrowserSortDirection.DESCENDING -> reversed()
        }
    }
}

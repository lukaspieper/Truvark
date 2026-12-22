/*
 * SPDX-FileCopyrightText: 2026 Lukas Pieper
 *
 * SPDX-License-Identifier: GPL-3.0-or-later
 */

package de.lukaspieper.truvark.domain.browser

import androidx.compose.runtime.Immutable
import de.lukaspieper.truvark.domain.entities.CipherFileEntity
import de.lukaspieper.truvark.domain.entities.CipherFolderEntity
import kotlinx.serialization.Serializable
import kotlinx.serialization.Transient
import kotlinx.serialization.protobuf.ProtoNumber

@Immutable
@Serializable
public data class BrowserViewOptions(
    @ProtoNumber(1)
    public val layout: BrowserLayout = BrowserLayout.GRID,

    @ProtoNumber(2)
    public val sortCriterion: BrowserSortCriterion = BrowserSortCriterion.CREATION_TIMESTAMP,

    @ProtoNumber(3)
    public val sortDirection: BrowserSortDirection = BrowserSortDirection.DESCENDING,
) {
    @Transient
    public val folderComparator: Comparator<CipherFolderEntity> =
        sortCriterion.folderComparator.withDirection(sortDirection)

    @Transient
    public val fileComparator: Comparator<CipherFileEntity> = sortCriterion.fileComparator.withDirection(sortDirection)

    private fun <T> Comparator<T>.withDirection(direction: BrowserSortDirection): Comparator<T> {
        return when (direction) {
            BrowserSortDirection.ASCENDING -> this
            BrowserSortDirection.DESCENDING -> reversed()
        }
    }
}

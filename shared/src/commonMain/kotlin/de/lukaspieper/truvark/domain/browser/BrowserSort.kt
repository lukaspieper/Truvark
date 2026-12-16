/*
 * SPDX-FileCopyrightText: 2026 Lukas Pieper
 *
 * SPDX-License-Identifier: GPL-3.0-or-later
 */

package de.lukaspieper.truvark.domain.browser

import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.vector.ImageVector
import de.lukaspieper.truvark.domain.entities.CipherFileEntity
import de.lukaspieper.truvark.domain.entities.CipherFolderEntity
import de.lukaspieper.truvark.shared.generated.resources.Res
import de.lukaspieper.truvark.shared.generated.resources.browser_sort_creation_timestamp
import de.lukaspieper.truvark.shared.generated.resources.browser_sort_name
import de.lukaspieper.truvark.ui.icons.MaterialSymbols
import org.jetbrains.compose.resources.StringResource

public enum class BrowserSortCriterion(
    public val label: StringResource,
    public val icon: ImageVector,
    public val folderComparator: Comparator<CipherFolderEntity>,
    public val fileComparator: Comparator<CipherFileEntity>,
) {
    NAME(
        label = Res.string.browser_sort_name,
        icon = MaterialSymbols.TextFields,
        folderComparator = compareByName(CipherFolderEntity::displayName),
        fileComparator = compareByName(CipherFileEntity::fullName),
    ),
    CREATION_TIMESTAMP(
        label = Res.string.browser_sort_creation_timestamp,
        icon = MaterialSymbols.CalendarToday,
        folderComparator = compareBy(CipherFolderEntity::creationTimestamp),
        fileComparator = compareBy(CipherFileEntity::creationTimestamp),
    ),
}

public enum class BrowserSortDirection {
    ASCENDING,
    DESCENDING
}

@Immutable
public data class BrowserSortState(
    public val criterion: BrowserSortCriterion = BrowserSortCriterion.CREATION_TIMESTAMP,
    public val direction: BrowserSortDirection = BrowserSortDirection.DESCENDING,
) {
    public val folderComparator: Comparator<CipherFolderEntity>
        get() = this.criterion.folderComparator.withDirection(direction)

    public val fileComparator: Comparator<CipherFileEntity>
        get() = this.criterion.fileComparator.withDirection(direction)
}

/** Compares names case-insensitively first, then case-sensitively for equal spellings. */
private fun <T> compareByName(name: (T) -> String): Comparator<T> {
    return compareBy(String.CASE_INSENSITIVE_ORDER, name).thenBy(name)
}

private fun <T> Comparator<T>.withDirection(direction: BrowserSortDirection): Comparator<T> {
    return when (direction) {
        BrowserSortDirection.ASCENDING -> this
        BrowserSortDirection.DESCENDING -> reversed()
    }
}

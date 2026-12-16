/*
 * SPDX-FileCopyrightText: 2026 Lukas Pieper
 *
 * SPDX-License-Identifier: GPL-3.0-or-later
 */

package de.lukaspieper.truvark.domain.browser

import androidx.compose.ui.graphics.vector.ImageVector
import de.lukaspieper.truvark.shared.generated.resources.Res
import de.lukaspieper.truvark.shared.generated.resources.browser_grid_view
import de.lukaspieper.truvark.shared.generated.resources.browser_list_view
import de.lukaspieper.truvark.ui.icons.MaterialSymbols
import org.jetbrains.compose.resources.StringResource

public enum class BrowserLayout(
    public val label: StringResource,
    public val icon: ImageVector
) {
    LIST(
        label = Res.string.browser_list_view,
        icon = MaterialSymbols.ViewList,
    ),
    GRID(
        label = Res.string.browser_grid_view,
        icon = MaterialSymbols.ViewModule,
    )
}

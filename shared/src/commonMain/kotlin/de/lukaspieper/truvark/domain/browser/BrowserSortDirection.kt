/*
 * SPDX-FileCopyrightText: 2026 Lukas Pieper
 *
 * SPDX-License-Identifier: GPL-3.0-or-later
 */

package de.lukaspieper.truvark.domain.browser

import kotlinx.serialization.Serializable

// The default serializer persists each enum's ordinal, so never reorder or remove existing entries.
// If that is ever required, introduce a custom serializer first.
@Serializable
public enum class BrowserSortDirection {
    ASCENDING,
    DESCENDING
}

/*
 * SPDX-FileCopyrightText: 2026 Lukas Pieper
 *
 * SPDX-License-Identifier: GPL-3.0-or-later
 */

package de.lukaspieper.truvark.domain

import kotlin.uuid.Uuid

/**
 * Represents an entity that can be managed by an [IndexHandler].
 */
public interface Indexable {
    public val id: Uuid
}

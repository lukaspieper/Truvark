/*
 * SPDX-FileCopyrightText: 2026 Lukas Pieper
 *
 * SPDX-License-Identifier: GPL-3.0-or-later
 */

package de.lukaspieper.truvark.domain.vault

public class UnsupportedVaultVersionException internal constructor(
    vaultVersion: Int,
    supportedVersion: Int
) : IllegalStateException("Vault version $vaultVersion is newer than supported version $supportedVersion.")

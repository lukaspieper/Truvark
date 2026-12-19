/*
 * SPDX-FileCopyrightText: 2026 Lukas Pieper
 *
 * SPDX-License-Identifier: GPL-3.0-or-later
 */

package de.lukaspieper.truvark.data.serialization

import de.lukaspieper.truvark.domain.entities.CipherFileEntity
import de.lukaspieper.truvark.domain.entities.CipherFolderEntity
import de.lukaspieper.truvark.domain.entities.OriginalFileMetadata
import de.lukaspieper.truvark.domain.vault.VaultConfig
import kotlinx.serialization.protobuf.schema.ProtoBufSchemaGenerator
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test

/**
 * Ensures persisted protobuf descriptors remain exactly equal to the committed schema baseline.
 *
 * Equality detects structural format changes from application or serialization library updates, but does not determine
 * whether two different schemas are wire-compatible.
 */
class ProtobufSchemaCompatibilityTests {

    private val schemaResourcePath = "/protobuf/shared-schema.proto"

    private val schemaDescriptors = listOf(
        VaultConfig.serializer().descriptor,
        CipherFolderEntity.serializer().descriptor,
        CipherFileEntity.serializer().descriptor,
        OriginalFileMetadata.serializer().descriptor,
    )

    @Test
    fun `shared protobuf schema matches committed baseline`() {
        // Arrange
        val resource = requireNotNull(javaClass.getResource(schemaResourcePath)) {
            "Missing protobuf schema baseline: $schemaResourcePath"
        }
        val expected = resource.readText()

        // Act
        val actual = ProtoBufSchemaGenerator.generateSchemaText(schemaDescriptors)

        // Assert
        assertEquals(expected.trim(), actual.trim())
    }
}

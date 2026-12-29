/*
 * SPDX-FileCopyrightText: 2026 Lukas Pieper
 *
 * SPDX-License-Identifier: GPL-3.0-or-later
 */

@file:UseSerializers(UuidByteArraySerializer::class)

package de.lukaspieper.truvark.data.serialization

import de.lukaspieper.truvark.domain.entities.CipherFileEntity
import de.lukaspieper.truvark.domain.entities.CipherFolderEntity
import de.lukaspieper.truvark.domain.entities.OriginalFileMetadata
import de.lukaspieper.truvark.domain.vault.VaultConfig
import kotlinx.serialization.Serializable
import kotlinx.serialization.UseSerializers
import kotlinx.serialization.builtins.ListSerializer
import kotlinx.serialization.protobuf.ProtoBuf
import kotlinx.serialization.protobuf.ProtoNumber
import org.junit.jupiter.api.Assertions.assertArrayEquals
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.params.ParameterizedTest
import org.junit.jupiter.params.provider.MethodSource
import kotlin.time.Duration
import kotlin.time.Duration.Companion.seconds
import kotlin.time.Instant
import kotlin.uuid.Uuid

/**
 * Verifies downgrade compatibility by decoding current payloads with [Schemas200].
 */
class ProtobufDowngradeCompatibilityTests {

    @ParameterizedTest
    @MethodSource("vaultConfigs")
    fun `current vault config can be decoded by v2_0_0`(current: VaultConfig) {
        // Arrange
        val bytes = ProtoBuf.encodeToByteArray(VaultConfig.serializer(), current)

        // Act
        val decoded = ProtoBuf.decodeFromByteArray(Schemas200.VaultConfig.serializer(), bytes)

        // Assert
        assertEquals(current.id, decoded.id)
        assertEquals(current.name, decoded.name)
        assertEquals(current.argon2Config, decoded.argon2Config)
        assertArrayEquals(current.encryptedStreamingAeadKeyset, decoded.encryptedStreamingAeadKeyset)
        assertArrayEquals(current.encryptedPrfKeyset, decoded.encryptedPrfKeyset)
    }

    @ParameterizedTest
    @MethodSource("folderIndexes")
    fun `current folder index can be decoded by v2_0_0`(current: List<CipherFolderEntity>) {
        // Arrange
        val bytes = ProtoBuf.encodeToByteArray(ListSerializer(CipherFolderEntity.serializer()), current)

        // Act
        val decoded = ProtoBuf.decodeFromByteArray(ListSerializer(Schemas200.CipherFolderEntity.serializer()), bytes)

        // Assert
        assertEquals(current.size, decoded.size)
        current.zip(decoded).forEach { (expected, actual) ->
            assertEquals(expected.id, actual.id)
            assertEquals(expected.displayName, actual.displayName)
            assertEquals(expected.parentFolderId, actual.parentFolderId)
            assertEquals(expected.creationTimestamp, actual.creationTimestamp)
        }
    }

    @ParameterizedTest
    @MethodSource("fileIndexes")
    fun `current file index can be decoded by v2_0_0`(current: List<CipherFileEntity>) {
        // Arrange
        val bytes = ProtoBuf.encodeToByteArray(ListSerializer(CipherFileEntity.serializer()), current)

        // Act
        val decoded = ProtoBuf.decodeFromByteArray(ListSerializer(Schemas200.CipherFileEntity.serializer()), bytes)

        // Assert
        assertEquals(current.size, decoded.size)
        current.zip(decoded).forEach { (expected, actual) ->
            assertEquals(expected.id, actual.id)
            assertEquals(expected.fullName, actual.fullName)
            assertEquals(expected.mimeType, actual.mimeType)
            assertEquals(expected.fileSize, actual.fileSize)
            assertEquals(expected.mediaDuration, actual.mediaDuration)
            assertEquals(expected.creationTimestamp, actual.creationTimestamp)
            assertArrayEquals(expected.sha256Digest, actual.sha256Digest)
        }
    }

    @ParameterizedTest
    @MethodSource("originalFileMetadata")
    fun `current original file metadata can be decoded by v2_0_0`(current: OriginalFileMetadata) {
        // Arrange
        val bytes = ProtoBuf.encodeToByteArray(OriginalFileMetadata.serializer(), current)

        // Act
        val decoded = ProtoBuf.decodeFromByteArray(Schemas200.OriginalFileMetadata.serializer(), bytes)

        // Assert
        assertEquals(current.fullName, decoded.fullName)
        assertEquals(current.mimeType, decoded.mimeType)
        assertEquals(current.fileSize, decoded.fileSize)
    }

    private companion object {
        @JvmStatic
        fun vaultConfigs(): List<VaultConfig> {
            return listOf(
                VaultConfig(
                    id = Uuid.random(),
                    name = "Primary vault",
                    argon2Config = $$"$argon2id$v=19$m=65536,t=3,p=1$AAECAwQFBgcICQoLDA0ODw",
                    encryptedStreamingAeadKeyset = ByteArray(162) { it.toByte() },
                    encryptedPrfKeyset = ByteArray(141) { it.toByte() },
                ),
                VaultConfig(
                    id = Uuid.random(),
                    name = "Versioned vault",
                    argon2Config = $$"$argon2id$v=19$m=65536,t=3,p=1$AAECAwQFBgcICQoLDA0ODw",
                    encryptedStreamingAeadKeyset = ByteArray(162) { it.toByte() },
                    encryptedPrfKeyset = ByteArray(141) { it.toByte() },
                    version = 2,
                ),
            )
        }

        @JvmStatic
        fun folderIndexes(): List<List<CipherFolderEntity>> {
            val parentFolderId = Uuid.random()

            return listOf(
                List(2) { index ->
                    CipherFolderEntity(
                        id = Uuid.random(),
                        displayName = "Folder $index",
                        parentFolderId = parentFolderId,
                        creationTimestamp = Instant.parse("2026-01-02T03:04:05Z"),
                    )
                },
            )
        }

        @JvmStatic
        fun fileIndexes(): List<List<CipherFileEntity>> {
            val folderId = Uuid.random()

            return listOf(
                List(2) { index ->
                    CipherFileEntity(
                        id = Uuid.random(),
                        fullName = "photo-$index.jpg",
                        mimeType = "image/jpeg",
                        fileSize = 4_321_987L + index,
                        creationTimestamp = Instant.parse("2026-03-04T05:06:07Z"),
                        folderId = folderId,
                        mediaDuration = if (index == 0) 90.seconds else null,
                        mediaWidth = 4032,
                        mediaHeight = 3024,
                    ).apply {
                        sha256Digest = ByteArray(32) { index.toByte() }
                    }
                },
            )
        }

        @JvmStatic
        fun originalFileMetadata(): List<OriginalFileMetadata> {
            return listOf(
                OriginalFileMetadata(
                    fullName = "holiday.jpg",
                    mimeType = "image/jpeg",
                    fileSize = 42_123_456L,
                ),
            )
        }
    }
}

/**
 * Frozen protobuf schemas used by versions 2.0.0 through 2.1.0 (inclusive).
 */
private object Schemas200 {
    @Suppress("ArrayInDataClass")
    @Serializable
    data class VaultConfig(
        @ProtoNumber(1)
        val id: Uuid,
        @ProtoNumber(2)
        val name: String,
        @ProtoNumber(3)
        val argon2Config: String,
        @ProtoNumber(4)
        val encryptedStreamingAeadKeyset: ByteArray,
        @ProtoNumber(5)
        val encryptedPrfKeyset: ByteArray,
    )

    @Serializable
    data class CipherFolderEntity(
        @ProtoNumber(1)
        val id: Uuid,
        @ProtoNumber(2)
        val displayName: String,
        @ProtoNumber(3)
        val parentFolderId: Uuid,
        @ProtoNumber(4)
        val creationTimestamp: Instant,
    )

    @Serializable
    data class CipherFileEntity(
        @ProtoNumber(1)
        val id: Uuid,
        @ProtoNumber(2)
        val fullName: String,
        @ProtoNumber(3)
        val mimeType: String,
        @ProtoNumber(4)
        val fileSize: Long,
        @ProtoNumber(5)
        val mediaDuration: Duration?,
        @ProtoNumber(6)
        val creationTimestamp: Instant,
    ) {
        @ProtoNumber(7)
        lateinit var sha256Digest: ByteArray
    }

    @Serializable
    data class OriginalFileMetadata(
        @ProtoNumber(1)
        val fullName: String,
        @ProtoNumber(2)
        val mimeType: String,
        @ProtoNumber(3)
        val fileSize: Long,
    )
}

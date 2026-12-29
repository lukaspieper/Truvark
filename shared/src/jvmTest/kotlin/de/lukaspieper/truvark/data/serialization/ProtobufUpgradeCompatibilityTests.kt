/*
 * SPDX-FileCopyrightText: 2026 Lukas Pieper
 *
 * SPDX-License-Identifier: GPL-3.0-or-later
 */

package de.lukaspieper.truvark.data.serialization

import de.lukaspieper.truvark.domain.browser.BrowserLayout
import de.lukaspieper.truvark.domain.browser.BrowserSortCriterion
import de.lukaspieper.truvark.domain.browser.BrowserSortDirection
import de.lukaspieper.truvark.domain.browser.BrowserViewOptions
import de.lukaspieper.truvark.domain.entities.CipherFileEntity
import de.lukaspieper.truvark.domain.entities.CipherFolderEntity
import de.lukaspieper.truvark.domain.entities.OriginalFileMetadata
import de.lukaspieper.truvark.domain.vault.VaultConfig
import kotlinx.serialization.KSerializer
import kotlinx.serialization.builtins.ListSerializer
import kotlinx.serialization.protobuf.ProtoBuf
import org.junit.jupiter.api.Assertions.assertArrayEquals
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Disabled
import org.junit.jupiter.api.Test
import org.junit.jupiter.params.ParameterizedTest
import org.junit.jupiter.params.provider.CsvFileSource
import java.util.Base64
import kotlin.time.Duration.Companion.minutes
import kotlin.time.Instant
import kotlin.uuid.Uuid

/**
 * Fixtures are immutable Base64-encoded protobuf bytes. For each released schema, a CSV file contains one or more rows
 * with the schema version and the corresponding fixture.
 */
class ProtobufUpgradeCompatibilityTests {

    @Disabled("Only used to generate new CSV rows for the current schema")
    @Test
    internal fun `generate csv rows for current schema`() {
        fun <T> printCsvRow(
            serializer: KSerializer<T>,
            value: T,
            extraColumns: List<Any?> = emptyList()
        ) {
            val csvColumns = listOf(
                "2.2.0",
                Base64.getEncoder().encodeToString(ProtoBuf.encodeToByteArray(serializer, value))
            ) + extraColumns.map { it?.toString() ?: "<null>" }

            println(csvColumns.joinToString(","))
        }

        println("\ncipher-file-entities.csv")
        val cipherFileEntity = FixedFixtureValues.cipherFileEntities.single()
        printCsvRow(
            serializer = ListSerializer(CipherFileEntity.serializer()),
            value = FixedFixtureValues.cipherFileEntities,
            extraColumns = listOf(cipherFileEntity.mediaWidth, cipherFileEntity.mediaHeight)
        )

        println("\ncipher-folder-entities.csv")
        listOf(
            BrowserViewOptions(BrowserLayout.LIST, BrowserSortCriterion.NAME, BrowserSortDirection.ASCENDING),
            BrowserViewOptions(
                BrowserLayout.GRID,
                BrowserSortCriterion.CREATION_TIMESTAMP,
                BrowserSortDirection.DESCENDING
            )
        ).forEach { options ->
            val folderEntities = FixedFixtureValues.cipherFolderEntities.map { it.copy(browserViewOptions = options) }
            printCsvRow(
                serializer = ListSerializer(CipherFolderEntity.serializer()),
                value = folderEntities,
                extraColumns = listOf(options.layout.name, options.sortCriterion.name, options.sortDirection.name)
            )
        }

        println("\noriginal-file-metadata.csv")
        printCsvRow(
            serializer = OriginalFileMetadata.serializer(),
            value = FixedFixtureValues.originalFileMetadata
        )

        println("\nvault-config.csv")
        printCsvRow(
            serializer = VaultConfig.serializer(),
            value = FixedFixtureValues.vaultConfig,
            extraColumns = listOf(FixedFixtureValues.vaultConfig.version)
        )
    }

    @ParameterizedTest(name = "{0}")
    @CsvFileSource(files = ["src/jvmTest/resources/protobuf/compatibility/vault-config.csv"], numLinesToSkip = 1)
    internal fun `released vault config can be decoded by current schema`(
        schema: String,
        fixtureBase64: String,
        expectedVersion: Int,
    ) {
        // Arrange
        val bytes = Base64.getDecoder().decode(fixtureBase64)

        // Act
        val decoded = VaultConfig.fromByteArray(bytes)

        // Assert
        assertEquals(FixedFixtureValues.vaultConfig.copy(version = expectedVersion), decoded, schema)
    }

    @ParameterizedTest(name = "{0}: {2}/{3}/{4}")
    @CsvFileSource(
        files = ["src/jvmTest/resources/protobuf/compatibility/cipher-folder-entities.csv"],
        numLinesToSkip = 1,
        nullValues = ["<null>"],
    )
    internal fun `released cipher folder entity list can be decoded by current schema`(
        schema: String,
        fixtureBase64: String,
        expectedLayout: BrowserLayout?,
        expectedSortCriterion: BrowserSortCriterion?,
        expectedSortDirection: BrowserSortDirection?,
    ) {
        // Arrange
        val bytes = Base64.getDecoder().decode(fixtureBase64)

        // Act
        val decoded = ProtoBuf.decodeFromByteArray(ListSerializer(CipherFolderEntity.serializer()), bytes)

        // Assert
        assertEquals(FixedFixtureValues.cipherFolderEntities.size, decoded.size, schema)
        FixedFixtureValues.cipherFolderEntities.zip(decoded).forEach { (expected, actual) ->
            assertEquals(expected.id, actual.id, schema)
            assertEquals(expected.displayName, actual.displayName, schema)
            assertEquals(expected.parentFolderId, actual.parentFolderId, schema)
            assertEquals(expected.creationTimestamp, actual.creationTimestamp, schema)
            assertEquals(expectedLayout, actual.browserViewOptions?.layout, schema)
            assertEquals(expectedSortCriterion, actual.browserViewOptions?.sortCriterion, schema)
            assertEquals(expectedSortDirection, actual.browserViewOptions?.sortDirection, schema)
        }
    }

    @ParameterizedTest(name = "{0}")
    @CsvFileSource(
        files = ["src/jvmTest/resources/protobuf/compatibility/cipher-file-entities.csv"],
        numLinesToSkip = 1,
        nullValues = ["<null>"],
    )
    internal fun `released cipher file entity list can be decoded by current schema`(
        schema: String,
        fixtureBase64: String,
        expectedMediaWidth: Int?,
        expectedMediaHeight: Int?,
    ) {
        // Arrange
        val bytes = Base64.getDecoder().decode(fixtureBase64)

        // Act
        val decoded = ProtoBuf.decodeFromByteArray(ListSerializer(CipherFileEntity.serializer()), bytes)

        // Assert
        assertEquals(FixedFixtureValues.cipherFileEntities.size, decoded.size, schema)
        FixedFixtureValues.cipherFileEntities.zip(decoded).forEach { (expected, actual) ->
            assertEquals(expected.id, actual.id, schema)
            assertEquals(expected.fullName, actual.fullName, schema)
            assertEquals(expected.mimeType, actual.mimeType, schema)
            assertEquals(expected.fileSize, actual.fileSize, schema)
            assertEquals(expected.mediaDuration, actual.mediaDuration, schema)
            assertEquals(expected.creationTimestamp, actual.creationTimestamp, schema)
            assertArrayEquals(expected.sha256Digest, actual.sha256Digest, schema)
            assertEquals(expectedMediaWidth, actual.mediaWidth, schema)
            assertEquals(expectedMediaHeight, actual.mediaHeight, schema)
        }
    }

    @ParameterizedTest(name = "{0}")
    @CsvFileSource(
        files = ["src/jvmTest/resources/protobuf/compatibility/original-file-metadata.csv"],
        numLinesToSkip = 1,
    )
    internal fun `released original file metadata can be decoded by current schema`(
        schema: String,
        fixtureBase64: String,
    ) {
        // Arrange
        val bytes = Base64.getDecoder().decode(fixtureBase64)

        // Act
        val decoded = OriginalFileMetadata.fromByteArray(bytes)

        // Assert
        assertEquals(FixedFixtureValues.originalFileMetadata, decoded, schema)
    }

    /**
     * Values used to generate compatibility fixtures and as expectations for fields already present in the original
     * schema. For fields added in a later schema, the CSV contains the expected value, and these values are only used
     * while generating a new row. Changing the original-schema fields will break upgrade compatibility tests.
     */
    private object FixedFixtureValues {
        val vaultConfig = VaultConfig(
            id = Uuid.parse("13cb3c31-558c-4fb8-8463-9f6ac863e25d"),
            name = "vault",
            argon2Config = $$"$argon2id$v=19$m=128,t=1,p=1$rJ1spVunk2I1NWBmJgcZhA",
            encryptedStreamingAeadKeyset = Base64.getDecoder().decode(
                "Ep8BVjM0bVOVFE899YySzd5NR48+QRXhhideI3H+CJErWgstPryVqN7Nmz5R7NDvDSs6lS9EC1hELTfmkY/1fgDkvX5SA02isSIQTzYRr5ph9ge+Sz+kIW1E9IUZCDK+hBx42I3AP/g+/YXzZNJ+6rUp1oEkOzrlbakjfJb0HaH6aUUgbUYu+dVbsyi07+L+g2vMF4Ssu7/t+d/ALIiap//Q"
            ),
            encryptedPrfKeyset = Base64.getDecoder().decode(
                "Eo0BQ92JGa3boMjYcwyvaV165CzujsNRHU6SCOZW2dNXQEqSpsxy+XzN6thWajwABaERh6G4sP6EtoyHMICk02PTUMU33PtAJXpluMDIDMEcmeCeHaRPCtKNhrIUl8NOpD3XIRwbavecAafKElKdPmRkgF/bA+pI+G007tAJVYR0Ma9Tn1nRjjc2ld5gBf6h"
            ),
            version = VaultConfig.CURRENT_VERSION // Not in original schema
        )

        val cipherFolderEntities = listOf(
            CipherFolderEntity(
                id = Uuid.parse("c133bbf2-12f7-4a51-8f94-882e39adde0c"),
                displayName = "Root level folder",
                parentFolderId = Uuid.NIL,
                creationTimestamp = Instant.parse("2026-01-02T03:04:05Z"),
                browserViewOptions = null // Not in original schema
            )
        )

        val cipherFileEntities = listOf(
            CipherFileEntity(
                id = Uuid.parse("c18e9711-bf68-4204-9075-e4f0bc653439"),
                fullName = "VID.mp4",
                mimeType = "video/mp4",
                fileSize = 412_321_987L,
                creationTimestamp = Instant.parse("2026-03-04T05:06:07Z"),
                folderId = Uuid.NIL, // Transient property
                mediaDuration = 90.minutes,
                mediaWidth = 1920, // Not in original schema
                mediaHeight = 1080 // Not in original schema
            ).apply {
                sha256Digest = Base64.getDecoder().decode("f1clWE9wqmWhzN3THWfA7ulHttneB/9c7Y3ewyMxfQM=")
            }
        )

        val originalFileMetadata = OriginalFileMetadata(
            fullName = "VID.mp4",
            mimeType = "video/mp4",
            fileSize = 412_321_987L,
        )
    }
}

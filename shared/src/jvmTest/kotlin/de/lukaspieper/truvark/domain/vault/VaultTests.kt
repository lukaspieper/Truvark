/*
 * SPDX-FileCopyrightText: 2023 Lukas Pieper
 *
 * SPDX-License-Identifier: GPL-3.0-or-later
 */

package de.lukaspieper.truvark.domain.vault

import de.lukaspieper.truvark.domain.browser.BrowserLayout
import de.lukaspieper.truvark.domain.browser.BrowserSortCriterion
import de.lukaspieper.truvark.domain.browser.BrowserSortDirection
import de.lukaspieper.truvark.domain.browser.BrowserViewOptions
import de.lukaspieper.truvark.domain.vault.VaultConfig.Companion.MAX_VAULT_NAME_LENGTH
import de.lukaspieper.truvark.test.TestContext
import de.lukaspieper.truvark.test.data.AmountProvider
import de.lukaspieper.truvark.test.data.BlankStringProvider
import de.lukaspieper.truvark.test.data.DisplayNameProvider
import kotlinx.coroutines.flow.first
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Nested
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertDoesNotThrow
import org.junit.jupiter.api.assertThrows
import org.junit.jupiter.params.ParameterizedTest
import org.junit.jupiter.params.provider.ArgumentsSource
import kotlin.time.Instant

class VaultTests : TestContext() {

    @Nested
    inner class FindCipherFolderEntity {

        @Test
        fun `findCipherFolderEntity returns root folder`() {
            // Act
            val rootFolder = vault.findCipherFolderEntity(Vault.ROOT_FOLDER_ID)

            // Assert
            assertEquals(Vault.ROOT_FOLDER_ID, rootFolder.id)
            assertEquals(Vault.ROOT_FOLDER_ID, rootFolder.parentFolderId)
            assertEquals(vault.name, rootFolder.displayName)
            assertEquals(Instant.DISTANT_PAST, rootFolder.creationTimestamp)
        }
    }

    @Nested
    inner class FindCipherFolderEntitySubfolders {

        @ParameterizedTest
        @ArgumentsSource(AmountProvider::class)
        suspend fun `findCipherFolderEntitySubfolders with given root level folders return matching list`(
            amountOfFolders: Int
        ) {
            // Arrange
            val createdFolders = vault.createRandomCipherFolderEntities(amountOfFolders)
            reloadVault()
            val rootFolder = vault.findCipherFolderEntity(Vault.ROOT_FOLDER_ID)

            // Act
            val rootFolders = vault.findCipherFolderEntitySubfolders(rootFolder).first()

            // Assert
            assertEquals(createdFolders.sortedBy { it.id }, rootFolders.sortedBy { it.id })
        }

        @ParameterizedTest
        @ArgumentsSource(AmountProvider::class)
        suspend fun `findCipherFolderEntitySubfolders with given subfolders return matching list`(
            amountOfSubfolders: Int
        ) {
            // Arrange
            val parentFolder = vault.createRandomCipherFolderEntity()
            val createdSubfolders = vault.createRandomCipherFolderEntities(amountOfSubfolders, parentFolder)
            reloadVault()

            // Act
            val subfolders = vault.findCipherFolderEntitySubfolders(parentFolder).first()

            // Assert
            assertEquals(createdSubfolders.sortedBy { it.id }, subfolders.sortedBy { it.id })
        }
    }

    @Nested
    inner class FindCipherFileEntitiesForFolder {

        @ParameterizedTest
        @ArgumentsSource(AmountProvider::class)
        suspend fun `findCipherFileEntitiesForFolder with given fileEntities return same amount`(
            amountOfFileEntities: Int
        ) {
            // Arrange
            val parentFolder = vault.createRandomCipherFolderEntity()
            val createdFiles = vault.createRandomCipherFileEntities(amountOfFileEntities, parentFolder)

            // Act
            val fileEntities = vault.findCipherFileEntitiesForFolder(parentFolder).first()

            // Assert
            assertTrue { fileEntities.all { file -> file.folderId == parentFolder.id } }
            assertEquals(createdFiles.sortedBy { it.id }, fileEntities.sortedBy { it.id })
        }
    }

    @Nested
    inner class UpdateFolderViewOptions {

        @Test
        suspend fun `updateFolderViewOptions persists options for a folder`() {
            // Arrange
            val folder = vault.createRandomCipherFolderEntity()
            val options = BrowserViewOptions(
                layout = BrowserLayout.LIST,
                sortCriterion = BrowserSortCriterion.NAME,
                sortDirection = BrowserSortDirection.ASCENDING
            )

            // Act
            vault.updateFolderViewOptions(folder, options)

            // Assert
            reloadVault() // to ensure data is persisted to disk.

            val folderFromDisk = vault.findCipherFolderEntity(folder.id)
            assertEquals(options, folderFromDisk.browserViewOptions)
        }

        @Test
        suspend fun `updateFolderViewOptions persists options for the root folder`() {
            // Arrange
            val options = BrowserViewOptions(layout = BrowserLayout.LIST)
            val rootFolder = vault.findCipherFolderEntity(Vault.ROOT_FOLDER_ID)

            // Act
            vault.updateFolderViewOptions(rootFolder, options)

            // Assert
            reloadVault() // to ensure data is persisted to disk.

            val rootFolderFromDisk = vault.findCipherFolderEntity(Vault.ROOT_FOLDER_ID)
            assertEquals(options, rootFolderFromDisk.browserViewOptions)
        }
    }

    @Nested
    inner class UpdateName {

        @ParameterizedTest
        @ArgumentsSource(DisplayNameProvider::class)
        suspend fun `updateName updates name successfully`(updatedName: String) {
            // Act
            vault.updateName(updatedName)

            // Assert
            reloadVault()
            assertEquals(updatedName, vault.name)
            assertEquals(updatedName, vault.findCipherFolderEntity(Vault.ROOT_FOLDER_ID).displayName)
        }

        @Test
        suspend fun `updateName with unchanged name does not fail`() {
            // Act
            val vaultName = vault.name
            vault.updateName(vaultName)

            // Assert
            reloadVault()
            assertEquals(vaultName, vault.name)
        }

        @ParameterizedTest
        @ArgumentsSource(BlankStringProvider::class)
        suspend fun `updateName with invalid name throws IllegalArgumentException`(invalidName: String) {
            // Act, Assert
            assertThrows<IllegalArgumentException> {
                vault.updateName(invalidName)
            }
        }

        @Test
        suspend fun `updateName with too long name throws IllegalArgumentException`() {
            // Arrange
            val invalidName = "1".repeat(MAX_VAULT_NAME_LENGTH + 1)

            // Act, Assert
            assertThrows<IllegalArgumentException> {
                vault.updateName(invalidName)
            }
        }
    }

    @Nested
    inner class RenameFolder {

        @ParameterizedTest
        @ArgumentsSource(DisplayNameProvider::class)
        suspend fun `renameFolder updates folder name successfully`(displayName: String) {
            // Arrange
            val folder = vault.createRandomCipherFolderEntity()
            reloadVault() // cannot rename "unknown" folders, must be in cache.

            // Act
            vault.renameFolder(folder, displayName)

            // Assert
            reloadVault() // to ensure data is persisted to disk.

            val folderFromDisk = vault.findCipherFolderEntity(folder.id)
            assertEquals(displayName, folderFromDisk.displayName)
        }

        @ParameterizedTest
        @ArgumentsSource(DisplayNameProvider::class)
        suspend fun `renameFolder with unchanged folder name does not fail`(displayName: String) {
            // Arrange
            val folder = vault.createFolder(displayName, vault.findCipherFolderEntity(Vault.ROOT_FOLDER_ID))

            // Act, Assert
            assertDoesNotThrow {
                vault.renameFolder(folder, folder.displayName)
            }
        }

        @ParameterizedTest
        @ArgumentsSource(BlankStringProvider::class)
        suspend fun `renameFolder with invalid folder name throws IllegalArgumentException`(invalidFolderName: String) {
            // Arrange
            val folder = vault.createRandomCipherFolderEntity()

            // Act, Assert
            assertThrows<IllegalArgumentException> {
                vault.renameFolder(folder, invalidFolderName)
            }
        }
    }
}

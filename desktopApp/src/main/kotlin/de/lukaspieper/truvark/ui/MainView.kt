/*
 * SPDX-FileCopyrightText: 2023 Lukas Pieper
 *
 * SPDX-License-Identifier: GPL-3.0-or-later
 */

package de.lukaspieper.truvark.ui

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.material3.Button
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextOverflow
import de.lukaspieper.truvark.shared.generated.resources.Res
import de.lukaspieper.truvark.shared.generated.resources.confirm_vaults_password
import de.lukaspieper.truvark.shared.generated.resources.create_or_open_vault
import de.lukaspieper.truvark.shared.generated.resources.create_vault
import de.lukaspieper.truvark.shared.generated.resources.repeat_password
import de.lukaspieper.truvark.shared.generated.resources.select_directory
import de.lukaspieper.truvark.shared.generated.resources.set_password
import de.lukaspieper.truvark.shared.generated.resources.storage_location_text
import de.lukaspieper.truvark.shared.generated.resources.unlock_vault
import de.lukaspieper.truvark.ui.controls.MaterialDialog
import de.lukaspieper.truvark.ui.controls.PasswordField
import de.lukaspieper.truvark.ui.icons.MaterialSymbols
import de.lukaspieper.truvark.ui.theme.paddings
import org.jetbrains.compose.resources.stringResource
import javax.swing.JFileChooser

@Composable
public fun MainView(viewModel: MainViewModel) {
    val scrollBehavior = TopAppBarDefaults.pinnedScrollBehavior()
    val openDialog by rememberSaveable { derivedStateOf { viewModel.vault == null } }

    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                title = {
                    Text(
                        text = viewModel.vault?.name ?: "Truvark",
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                },
                actions = {
                    IconButton(onClick = { /*TODO*/ }) {
                        Icon(
                            imageVector = MaterialSymbols.Settings,
                            contentDescription = null
                        )
                    }
                },
                scrollBehavior = scrollBehavior
            )
        }
    ) {
        // TODO
    }

    if (openDialog) {
        when {
            viewModel.directory == null -> DirectorySelectionDialog(viewModel)
            viewModel.vaultConfig == null -> VaultCreationDialog(viewModel)
            else -> VaultUnlockingDialog(viewModel)
        }
    }
}

@Composable
private fun DirectorySelectionDialog(viewModel: MainViewModel) {
    val selectDirectoryText = stringResource(Res.string.select_directory)

    MaterialDialog(
        title = Res.string.create_or_open_vault,
        confirmButton = {
            Button(onClick = {
                JFileChooser().apply {
                    dialogTitle = selectDirectoryText
                    fileSelectionMode = JFileChooser.DIRECTORIES_ONLY
                    isAcceptAllFileFilterUsed = false

                    if (showOpenDialog(null) == JFileChooser.APPROVE_OPTION) {
                        viewModel.inspectDirectory(selectedFile)
                    }
                }
            }) {
                Text(selectDirectoryText)
            }
        }
    ) {
        Text(stringResource(Res.string.storage_location_text))
    }
}

@Composable
private fun VaultCreationDialog(viewModel: MainViewModel) {
    val passwordState = remember { TextFieldState() }
    val passwordConfirmationState = remember { TextFieldState() }

    MaterialDialog(
        title = Res.string.set_password,
        confirmButton = {
            Button(
                onClick = {
                    if (passwordState.text == passwordConfirmationState.text) {
                        viewModel.createVault(passwordState.text.toString())
                    }
                }
            ) {
                Text(stringResource(Res.string.create_vault))
            }
        }
    ) {
        Column {
            PasswordField(passwordState, modifier = Modifier.fillMaxWidth())
            Spacer(modifier = Modifier.height(MaterialTheme.paddings.medium))
            PasswordField(
                state = passwordConfirmationState,
                label = Res.string.repeat_password,
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}

@Composable
private fun VaultUnlockingDialog(viewModel: MainViewModel) {
    val passwordState = remember { TextFieldState() }

    MaterialDialog(
        title = Res.string.confirm_vaults_password,
        confirmButton = {
            Button(onClick = { viewModel.unlockVault(passwordState.text.toString()) }) {
                Text(stringResource(Res.string.unlock_vault))
            }
        }
    ) {
        PasswordField(passwordState, modifier = Modifier.fillMaxWidth())
    }
}

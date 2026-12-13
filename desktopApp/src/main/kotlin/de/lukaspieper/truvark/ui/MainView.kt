/*
 * SPDX-FileCopyrightText: 2023 Lukas Pieper
 *
 * SPDX-License-Identifier: GPL-3.0-or-later
 */

package de.lukaspieper.truvark.ui

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.foundation.layout.wrapContentWidth
import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.material3.AlertDialogDefaults
import androidx.compose.material3.BasicAlertDialog
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme.shapes
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import de.lukaspieper.truvark.shared.generated.resources.Res
import de.lukaspieper.truvark.shared.generated.resources.repeat_password
import de.lukaspieper.truvark.ui.controls.PasswordField
import de.lukaspieper.truvark.ui.icons.MaterialSymbols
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
        BasicAlertDialog(
            onDismissRequest = {
                // This dialog cannot be dismissed by pressing outside
            }
        ) {
            Surface(
                modifier = Modifier
                    .wrapContentWidth()
                    .wrapContentHeight(),
                shape = shapes.large,
                tonalElevation = AlertDialogDefaults.TonalElevation
            ) {
                if (viewModel.directory == null) {
                    DirectorySelection(viewModel)
                } else if (viewModel.vaultConfig == null) {
                    VaultCreation(viewModel)
                } else {
                    VaultUnlocking(viewModel)
                }
            }
        }
    }
}

@Composable
public fun DirectorySelection(viewModel: MainViewModel) {
    Column(modifier = Modifier.padding(16.dp)) {
        Text("Open an existing vault or choose an empty directory to create a new vault.")
        Spacer(modifier = Modifier.height(24.dp))
        TextButton(
            onClick = {
                JFileChooser().apply {
                    dialogTitle = "Select a directory"
                    fileSelectionMode = JFileChooser.DIRECTORIES_ONLY
                    isAcceptAllFileFilterUsed = false

                    if (showOpenDialog(null) == JFileChooser.APPROVE_OPTION) {
                        viewModel.inspectDirectory(selectedFile)
                    }
                }
            },
            modifier = Modifier.align(Alignment.End)
        ) {
            Text("Select")
        }
    }
}

@Composable
public fun VaultCreation(viewModel: MainViewModel) {
    Column(modifier = Modifier.padding(16.dp)) {
        val passwordState = remember { TextFieldState() }
        PasswordField(passwordState)

        Spacer(modifier = Modifier.height(12.dp))

        val passwordConfirmationState = remember { TextFieldState() }
        PasswordField(passwordConfirmationState, label = Res.string.repeat_password)

        Spacer(modifier = Modifier.height(24.dp))

        TextButton(
            onClick = {
                if (passwordState.text == passwordConfirmationState.text) {
                    viewModel.createVault(passwordState.text.toString())
                }
            },
            modifier = Modifier.align(Alignment.End)
        ) {
            Text("Create vault")
        }
    }
}

@Composable
public fun VaultUnlocking(viewModel: MainViewModel) {
    Column(modifier = Modifier.padding(16.dp)) {
        val passwordState = remember { TextFieldState() }
        PasswordField(passwordState)

        Spacer(modifier = Modifier.height(24.dp))

        TextButton(
            onClick = {
                viewModel.unlockVault(passwordState.text.toString())
            },
            modifier = Modifier.align(Alignment.End)
        ) {
            Text("Unlock vault")
        }
    }
}

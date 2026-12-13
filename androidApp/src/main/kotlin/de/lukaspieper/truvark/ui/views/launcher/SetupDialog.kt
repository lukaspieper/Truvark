/*
 * SPDX-FileCopyrightText: 2023 Lukas Pieper
 *
 * SPDX-License-Identifier: GPL-3.0-or-later
 */

package de.lukaspieper.truvark.ui.views.launcher

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.PreviewParameter
import androidx.compose.ui.tooling.preview.PreviewParameterProvider
import androidx.compose.ui.unit.dp
import de.lukaspieper.truvark.R
import de.lukaspieper.truvark.data.io.DirectoryInfo
import de.lukaspieper.truvark.domain.vault.VaultConfig
import de.lukaspieper.truvark.shared.generated.resources.Res
import de.lukaspieper.truvark.shared.generated.resources.create_or_open_vault
import de.lukaspieper.truvark.shared.generated.resources.create_vault
import de.lukaspieper.truvark.shared.generated.resources.repeat_password
import de.lukaspieper.truvark.shared.generated.resources.set_password
import de.lukaspieper.truvark.shared.generated.resources.storage_location_text
import de.lukaspieper.truvark.ui.controls.MaterialDialog
import de.lukaspieper.truvark.ui.controls.PasswordField
import de.lukaspieper.truvark.ui.preview.PagePreviews
import de.lukaspieper.truvark.ui.preview.PreviewHost
import de.lukaspieper.truvark.ui.views.ActivityResultContracts
import de.lukaspieper.truvark.ui.views.launcher.LauncherViewModel.LauncherState.DirectorySelection
import de.lukaspieper.truvark.ui.views.launcher.LauncherViewModel.LauncherState.Processing
import de.lukaspieper.truvark.ui.views.launcher.LauncherViewModel.LauncherState.VaultCreation
import org.jetbrains.compose.resources.stringResource as composeStringResource

@Composable
public fun SetupDialog(
    state: LauncherViewModel.LauncherState,
    dismissDialog: () -> Unit,
    inspectDirectory: (Uri) -> Unit,
    createVault: (ByteArray) -> Unit
) {
    when (state) {
        Processing -> MaterialDialog(isLoadingIndicator = true, content = {})
        DirectorySelection -> {
            val openDocumentTreeLauncher = rememberLauncherForActivityResult(
                contract = ActivityResultContracts.OpenDocumentTreeWithFlags(),
                onResult = { uri -> uri?.let { inspectDirectory(it) } }
            )

            MaterialDialog(
                title = Res.string.create_or_open_vault,
                dismissButton = {
                    TextButton(
                        onClick = dismissDialog,
                    ) {
                        Text(stringResource(R.string.cancel))
                    }
                },
                confirmButton = {
                    Button(
                        onClick = { openDocumentTreeLauncher.launch(null) },
                    ) {
                        Text(stringResource(R.string.choose_vault_root_dir))
                    }
                }
            ) {
                Image(
                    painter = painterResource(R.drawable.ic_vault_filesystem),
                    colorFilter = ColorFilter.tint(MaterialTheme.colorScheme.primary),
                    contentDescription = null,
                    alignment = Alignment.CenterStart,
                    modifier = Modifier
                        .height(200.dp)
                        .fillMaxWidth()
                )

                Text(
                    text = composeStringResource(Res.string.storage_location_text),
                    textAlign = TextAlign.Justify
                )
            }
        }

        is VaultCreation -> {
            val passwordState = remember { TextFieldState() }
            val passwordConfirmationState = remember { TextFieldState() }
            var errorText by rememberSaveable { mutableStateOf<Int?>(null) }

            MaterialDialog(
                title = Res.string.set_password,
                confirmButton = {
                    Button(
                        onClick = {
                            if (passwordState.text != passwordConfirmationState.text) {
                                errorText = R.string.inputs_do_not_match
                            } else if (passwordState.text.length < VaultConfig.MIN_PASSWORD_LENGTH) {
                                errorText = R.string.password_length
                            } else {
                                createVault(passwordState.text.toString().toByteArray())
                            }
                        }
                    ) {
                        Text(composeStringResource(Res.string.create_vault))
                    }
                }
            ) {
                Text(
                    text = stringResource(R.string.setup_password_text),
                    textAlign = TextAlign.Justify
                )

                PasswordField(
                    state = passwordState,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 12.dp)
                )

                PasswordField(
                    state = passwordConfirmationState,
                    label = Res.string.repeat_password,
                    modifier = Modifier.fillMaxWidth()
                )

                Text(
                    text = if (errorText != null) stringResource(errorText!!, VaultConfig.MIN_PASSWORD_LENGTH) else "",
                    color = MaterialTheme.colorScheme.error,
                )
            }
        }

        else -> Unit
    }
}

private class LauncherStatePreviewParameterProvider : PreviewParameterProvider<LauncherViewModel.LauncherState> {
    override val values: Sequence<LauncherViewModel.LauncherState>
        get() = sequenceOf(
            DirectorySelection,
            VaultCreation(DirectoryInfo(Uri.EMPTY, "Preview"), Uri.EMPTY),
            Processing
        )
}

@PagePreviews
@Composable
private fun SetupDialogPreview(
    @PreviewParameter(LauncherStatePreviewParameterProvider::class) state: LauncherViewModel.LauncherState
) = PreviewHost {
    SetupDialog(
        state = state,
        dismissDialog = {},
        inspectDirectory = {},
        createVault = {}
    )
}

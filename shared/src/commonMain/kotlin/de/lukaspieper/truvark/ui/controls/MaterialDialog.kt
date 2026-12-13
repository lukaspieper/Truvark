/*
 * SPDX-FileCopyrightText: 2024 Lukas Pieper
 *
 * SPDX-License-Identifier: GPL-3.0-or-later
 */

package de.lukaspieper.truvark.ui.controls

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Card
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import de.lukaspieper.truvark.ui.theme.paddings
import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.stringResource

@Composable
public fun MaterialDialog(
    modifier: Modifier = Modifier,
    onDismissRequest: () -> Unit = {},
    title: StringResource? = null,
    titleAction: @Composable (() -> Unit)? = null,
    confirmButton: @Composable (() -> Unit)? = null,
    dismissButton: @Composable (() -> Unit)? = null,
    isLoadingIndicator: Boolean = false,
    content: @Composable () -> Unit
) {
    Dialog(onDismissRequest = onDismissRequest) {
        Card(
            shape = MaterialTheme.shapes.extraLarge,
            modifier = modifier
        ) {
            Column(
                modifier = Modifier
                    .padding(MaterialTheme.paddings.extraLarge)
                    .verticalScroll(rememberScrollState())
            ) {
                if ((title != null) || (titleAction != null)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = MaterialTheme.paddings.large),
                    ) {
                        if (title != null) {
                            Text(
                                text = stringResource(title),
                                style = MaterialTheme.typography.headlineMedium,
                                modifier = Modifier.weight(1f),
                            )
                        } else {
                            Spacer(modifier = Modifier.weight(1f))
                        }
                        titleAction?.invoke()
                    }
                }

                if (isLoadingIndicator) {
                    CircularProgressIndicator()
                } else {
                    content()
                }

                if (confirmButton != null || dismissButton != null) {
                    Row(
                        horizontalArrangement = Arrangement.End,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = MaterialTheme.paddings.extraLarge)
                    ) {
                        dismissButton?.invoke()

                        Spacer(modifier = Modifier.width(8.dp))

                        confirmButton?.invoke()
                    }
                }
            }
        }
    }
}

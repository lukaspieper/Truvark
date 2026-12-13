/*
 * SPDX-FileCopyrightText: 2023 Lukas Pieper
 *
 * SPDX-License-Identifier: GPL-3.0-or-later
 */

package de.lukaspieper.truvark.ui.controls

import androidx.compose.foundation.text.input.KeyboardActionHandler
import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.foundation.text.input.TextObfuscationMode
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.SecureTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import de.lukaspieper.truvark.shared.generated.resources.Res
import de.lukaspieper.truvark.shared.generated.resources.enter_password
import de.lukaspieper.truvark.shared.generated.resources.incorrect_password
import de.lukaspieper.truvark.ui.icons.MaterialSymbols
import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.stringResource

@Composable
public fun PasswordField(
    state: TextFieldState,
    modifier: Modifier = Modifier,
    passwordIsIncorrect: Boolean = false,
    onKeyboardDone: KeyboardActionHandler? = null,
    label: StringResource = Res.string.enter_password,
    incorrectPasswordText: StringResource = Res.string.incorrect_password
) {
    var showPassword by remember { mutableStateOf(false) }

    SecureTextField(
        state = state,
        modifier = modifier,
        label = { Text(stringResource(label)) },
        isError = passwordIsIncorrect,
        supportingText = { if (passwordIsIncorrect) Text(stringResource(incorrectPasswordText)) },
        textObfuscationMode = when {
            showPassword -> TextObfuscationMode.Visible
            else -> TextObfuscationMode.Hidden
        },
        onKeyboardAction = onKeyboardDone,
        trailingIcon = {
            IconButton(onClick = { showPassword = !showPassword }) {
                val visibilityIcon = if (showPassword) MaterialSymbols.VisibilityOff else MaterialSymbols.Visibility
                Icon(imageVector = visibilityIcon, contentDescription = null)
            }
        }
    )
}

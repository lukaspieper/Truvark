/*
 * SPDX-FileCopyrightText: 2022 Lukas Pieper
 *
 * SPDX-License-Identifier: GPL-3.0-or-later
 */

package de.lukaspieper.truvark.ui.views.presenter.views

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialShapes
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import de.lukaspieper.truvark.R
import de.lukaspieper.truvark.ui.icons.MaterialSymbols
import de.lukaspieper.truvark.ui.preview.ElementPreviews
import de.lukaspieper.truvark.ui.preview.PreviewHost

@Composable
public fun NotSupportedContentView(
    fileName: String,
    modifier: Modifier = Modifier
) {
    PresenterFallbackContentView(
        icon = MaterialSymbols.ImageNotSupported,
        iconShape = MaterialShapes.Sunny,
        title = stringResource(R.string.file_not_supported_title),
        description = stringResource(R.string.file_not_supported_description),
        modifier = modifier,
    ) {
        CopyableMetadataItem(
            label = stringResource(R.string.file_display_name),
            value = fileName
        )
    }
}

@ElementPreviews
@Composable
private fun NotSupportedContentViewPreview() = PreviewHost(backgroundColor = Color.Black) {
    Box(
        contentAlignment = Alignment.Center,
        modifier = Modifier.fillMaxSize()
    ) {
        NotSupportedContentView(fileName = "example.jpg")
    }
}

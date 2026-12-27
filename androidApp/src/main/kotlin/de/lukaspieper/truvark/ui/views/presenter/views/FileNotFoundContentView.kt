/*
 * SPDX-FileCopyrightText: 2022 Lukas Pieper
 *
 * SPDX-License-Identifier: GPL-3.0-or-later
 */

package de.lukaspieper.truvark.ui.views.presenter.views

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.ListItemDefaults
import androidx.compose.material3.MaterialShapes
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import de.lukaspieper.truvark.R
import de.lukaspieper.truvark.ui.icons.MaterialSymbols
import de.lukaspieper.truvark.ui.preview.ElementPreviews
import de.lukaspieper.truvark.ui.preview.PreviewHost
import de.lukaspieper.truvark.ui.preview.PreviewSampleData.toPreviewUuid
import kotlin.uuid.Uuid

@Composable
public fun FileNotFoundContentView(
    folderId: Uuid,
    fileId: Uuid,
    fileName: String,
    modifier: Modifier = Modifier
) {
    PresenterFallbackContentView(
        icon = MaterialSymbols.ManageSearch,
        iconShape = MaterialShapes.Arch,
        iconTint = MaterialTheme.colorScheme.onErrorContainer,
        iconBackground = MaterialTheme.colorScheme.errorContainer,
        title = stringResource(R.string.encrypted_file_not_found),
        description = stringResource(R.string.encrypted_file_not_found_description),
        modifier = modifier,
    ) {
        CopyableMetadataItem(
            label = stringResource(R.string.file_display_name),
            value = fileName,
            shapes = ListItemDefaults.segmentedShapes(index = 0, count = 3)
        )
        CopyableMetadataItem(
            label = stringResource(R.string.folder_id),
            value = folderId.toHexString(),
            shapes = ListItemDefaults.segmentedShapes(index = 1, count = 3)
        )
        CopyableMetadataItem(
            label = stringResource(R.string.file_id),
            value = fileId.toHexString(),
            shapes = ListItemDefaults.segmentedShapes(index = 2, count = 3)
        )
    }
}

@ElementPreviews
@Composable
private fun FileNotFoundContentViewPreview() = PreviewHost(backgroundColor = Color.Black) {
    Box(
        contentAlignment = Alignment.Center,
        modifier = Modifier.fillMaxSize()
    ) {
        FileNotFoundContentView(
            folderId = 1.toPreviewUuid(),
            fileId = 2.toPreviewUuid(),
            fileName = "example.txt"
        )
    }
}

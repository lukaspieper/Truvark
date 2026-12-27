/*
 * SPDX-FileCopyrightText: 2026 Lukas Pieper
 *
 * SPDX-License-Identifier: GPL-3.0-or-later
 */

package de.lukaspieper.truvark.ui.views.presenter.views

import android.content.ClipData
import android.content.ClipboardManager
import androidx.compose.foundation.layout.Arrangement.spacedBy
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.ListItemDefaults
import androidx.compose.material3.ListItemShapes
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SegmentedListItem
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.graphics.shapes.RoundedPolygon
import de.lukaspieper.truvark.ui.controls.ShapedIcon
import de.lukaspieper.truvark.ui.controls.SingleLineText
import de.lukaspieper.truvark.ui.icons.MaterialSymbols
import de.lukaspieper.truvark.ui.theme.paddings

@Composable
internal fun PresenterFallbackContentView(
    icon: ImageVector,
    iconShape: RoundedPolygon,
    title: String,
    description: String,
    modifier: Modifier = Modifier,
    iconTint: Color = MaterialTheme.colorScheme.onPrimaryContainer,
    iconBackground: Color = MaterialTheme.colorScheme.primaryContainer,
    metadata: @Composable () -> Unit
) {
    Card(
        shape = MaterialTheme.shapes.extraExtraLarge,
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
            contentColor = MaterialTheme.colorScheme.onSurface
        ),
        modifier = modifier
            .padding(horizontal = MaterialTheme.paddings.large)
            .widthIn(max = 420.dp)
    ) {
        Column(
            verticalArrangement = spacedBy(MaterialTheme.paddings.extraLarge),
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(MaterialTheme.paddings.extraLarge)
        ) {
            ShapedIcon(
                imageVector = icon,
                tint = iconTint,
                background = iconBackground,
                shape = iconShape,
                size = 96.dp,
                iconSize = 48.dp
            )

            Column(
                verticalArrangement = spacedBy(MaterialTheme.paddings.small),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.headlineSmall,
                    textAlign = TextAlign.Center
                )

                Text(
                    text = description,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center
                )
            }

            Column(verticalArrangement = spacedBy(ListItemDefaults.SegmentedGap)) {
                metadata()
            }
        }
    }
}

@Composable
internal fun CopyableMetadataItem(
    label: String,
    value: String,
    modifier: Modifier = Modifier,
    shapes: ListItemShapes = ListItemDefaults.shapes(MaterialTheme.shapes.large)
) {
    val context = LocalContext.current

    SegmentedListItem(
        onClick = {
            val clipboardManager = context.getSystemService(ClipboardManager::class.java)
            clipboardManager.setPrimaryClip(ClipData.newPlainText(label, value))
        },
        colors = ListItemDefaults.colors(
            containerColor = MaterialTheme.colorScheme.surfaceContainer,
            contentColor = MaterialTheme.colorScheme.onSurface,
            supportingContentColor = MaterialTheme.colorScheme.onSurfaceVariant,
            trailingContentColor = MaterialTheme.colorScheme.onSurfaceVariant
        ),
        shapes = shapes,
        content = {
            Text(text = label, style = MaterialTheme.typography.labelLarge)
        },
        supportingContent = {
            SingleLineText(
                text = value,
                style = MaterialTheme.typography.bodySmall.copy(fontFamily = FontFamily.Monospace)
            )
        },
        trailingContent = {
            Icon(MaterialSymbols.ContentCopy, contentDescription = null)
        },
        modifier = modifier.fillMaxWidth()
    )
}

/*
 * SPDX-FileCopyrightText: 2026 Lukas Pieper
 *
 * SPDX-License-Identifier: GPL-3.0-or-later
 */

package de.lukaspieper.truvark.ui.views.browser.dialogs

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ButtonGroupDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SplitButtonDefaults
import androidx.compose.material3.SplitButtonLayout
import androidx.compose.material3.Text
import androidx.compose.material3.ToggleButton
import androidx.compose.material3.ToggleButtonDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.dp
import de.lukaspieper.truvark.domain.browser.BrowserLayout
import de.lukaspieper.truvark.domain.browser.BrowserSortCriterion
import de.lukaspieper.truvark.domain.browser.BrowserSortDirection
import de.lukaspieper.truvark.domain.browser.BrowserViewOptions
import de.lukaspieper.truvark.shared.generated.resources.Res
import de.lukaspieper.truvark.shared.generated.resources.browser_options_layout
import de.lukaspieper.truvark.shared.generated.resources.browser_options_sort_by
import de.lukaspieper.truvark.shared.generated.resources.browser_options_title
import de.lukaspieper.truvark.shared.generated.resources.browser_sort_ascending
import de.lukaspieper.truvark.shared.generated.resources.browser_sort_descending
import de.lukaspieper.truvark.ui.controls.MaterialDialog
import de.lukaspieper.truvark.ui.controls.SingleLineText
import de.lukaspieper.truvark.ui.icons.MaterialSymbols
import de.lukaspieper.truvark.ui.preview.PagePreviews
import de.lukaspieper.truvark.ui.preview.PreviewHost
import de.lukaspieper.truvark.ui.theme.paddings
import de.lukaspieper.truvark.ui.views.settings.SettingsSection
import org.jetbrains.compose.resources.stringResource as sharedStringResource

@Composable
internal fun BrowserOptionsDialog(
    hideDialog: () -> Unit,
    browserViewOptions: BrowserViewOptions,
    applyBrowserViewOptions: (BrowserViewOptions) -> Unit,
    saveBrowserViewOptions: () -> Unit,
    modifier: Modifier = Modifier
) {
    val closeDialog = {
        saveBrowserViewOptions()
        hideDialog()
    }

    MaterialDialog(
        modifier = modifier,
        onDismissRequest = closeDialog,
        title = Res.string.browser_options_title,
        titleAction = {
            IconButton(onClick = closeDialog) {
                Icon(
                    imageVector = MaterialSymbols.Close,
                    contentDescription = null,
                )
            }
        },
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(MaterialTheme.paddings.extraLarge)) {
            SettingsSection(title = sharedStringResource(Res.string.browser_options_layout)) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(ButtonGroupDefaults.ConnectedSpaceBetween),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    BrowserLayout.entries.forEachIndexed { index, layoutOption ->
                        val isSelected = layoutOption == browserViewOptions.layout

                        ToggleButton(
                            checked = isSelected,
                            onCheckedChange = { checked ->
                                if (checked) {
                                    applyBrowserViewOptions(browserViewOptions.copy(layout = layoutOption))
                                }
                            },
                            shapes = when (index) {
                                0 -> ButtonGroupDefaults.connectedLeadingButtonShapes()

                                BrowserLayout.entries.lastIndex -> {
                                    ButtonGroupDefaults.connectedTrailingButtonShapes()
                                }

                                else -> ButtonGroupDefaults.connectedMiddleButtonShapes()
                            },
                            modifier = Modifier.weight(if (isSelected) 2f else 1f)
                        ) {
                            Icon(layoutOption.icon, null)

                            if (isSelected) {
                                Spacer(Modifier.size(ToggleButtonDefaults.IconSpacing))
                                SingleLineText(text = sharedStringResource(layoutOption.label))
                            }
                        }
                    }
                }
            }

            SettingsSection(title = sharedStringResource(Res.string.browser_options_sort_by)) {
                Column(verticalArrangement = Arrangement.spacedBy(MaterialTheme.paddings.medium)) {
                    BrowserSortSplitButton(
                        criterion = browserViewOptions.sortCriterion,
                        updateSortCriterion = { criterion ->
                            applyBrowserViewOptions(browserViewOptions.copy(sortCriterion = criterion))
                        }
                    )

                    BrowserSortDirectionButtonGroup(
                        direction = browserViewOptions.sortDirection,
                        updateSortDirection = { direction ->
                            applyBrowserViewOptions(browserViewOptions.copy(sortDirection = direction))
                        },
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
        }
    }
}

@Composable
private fun BrowserSortSplitButton(
    criterion: BrowserSortCriterion,
    updateSortCriterion: (BrowserSortCriterion) -> Unit,
) {
    var isSortCriterionMenuExpanded by remember { mutableStateOf(false) }
    var anchorWidth by remember { mutableIntStateOf(0) }

    val density = LocalDensity.current
    val size = SplitButtonDefaults.MediumContainerHeight
    val colors = ButtonDefaults.buttonColors(
        containerColor = MaterialTheme.colorScheme.primary,
        contentColor = MaterialTheme.colorScheme.onPrimary,
    )

    Box(modifier = Modifier.fillMaxWidth()) {
        SplitButtonLayout(
            leadingButton = {
                SplitButtonDefaults.TonalLeadingButton(
                    onClick = { isSortCriterionMenuExpanded = true },
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(size),
                    shapes = SplitButtonDefaults.leadingButtonShapesFor(size),
                    colors = colors,
                    contentPadding = SplitButtonDefaults.leadingButtonContentPaddingFor(size),
                ) {
                    Icon(
                        imageVector = criterion.icon,
                        contentDescription = null,
                        modifier = Modifier.size(SplitButtonDefaults.leadingButtonIconSizeFor(size))
                    )
                    Spacer(Modifier.size(ButtonDefaults.iconSpacingFor(size)))
                    SingleLineText(
                        text = sharedStringResource(criterion.label),
                        modifier = Modifier.weight(1f),
                        style = ButtonDefaults.textStyleFor(size),
                    )
                }
            },
            trailingButton = {
                SplitButtonDefaults.TonalTrailingButton(
                    checked = isSortCriterionMenuExpanded,
                    onCheckedChange = { isSortCriterionMenuExpanded = it },
                    modifier = Modifier.heightIn(size),
                    shapes = SplitButtonDefaults.trailingButtonShapesFor(size),
                    colors = colors,
                    contentPadding = SplitButtonDefaults.trailingButtonContentPaddingFor(size),
                ) {
                    Icon(
                        imageVector = MaterialSymbols.ArrowDropDown,
                        contentDescription = null,
                        modifier = Modifier.size(SplitButtonDefaults.trailingButtonIconSizeFor(size))
                    )
                }
            },
            modifier = Modifier
                .fillMaxWidth()
                .onGloballyPositioned { anchorWidth = it.size.width }
        )

        DropdownMenu(
            expanded = isSortCriterionMenuExpanded,
            onDismissRequest = { isSortCriterionMenuExpanded = false },
            modifier = Modifier.width(with(density) { anchorWidth.toDp() })
        ) {
            BrowserSortCriterion.entries.forEach { option ->
                DropdownMenuItem(
                    text = { Text(sharedStringResource(option.label)) },
                    onClick = {
                        updateSortCriterion(option)
                        isSortCriterionMenuExpanded = false
                    },
                    leadingIcon = {
                        Icon(
                            imageVector = option.icon,
                            contentDescription = null,
                            modifier = Modifier.size(20.dp)
                        )
                    },
                    trailingIcon = if (option == criterion) {
                        {
                            Icon(
                                imageVector = MaterialSymbols.Check,
                                contentDescription = null,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    } else {
                        null
                    },
                )
            }
        }
    }
}

@Composable
private fun BrowserSortDirectionButtonGroup(
    direction: BrowserSortDirection,
    updateSortDirection: (BrowserSortDirection) -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(
        horizontalArrangement = Arrangement.spacedBy(ButtonGroupDefaults.ConnectedSpaceBetween),
        modifier = modifier,
    ) {
        ToggleButton(
            checked = direction == BrowserSortDirection.ASCENDING,
            onCheckedChange = { if (it) updateSortDirection(BrowserSortDirection.ASCENDING) },
            shapes = ButtonGroupDefaults.connectedLeadingButtonShapes(),
            modifier = Modifier.weight(if (direction == BrowserSortDirection.ASCENDING) 2f else 1f)
        ) {
            Icon(
                imageVector = MaterialSymbols.ListArrow,
                contentDescription = null,
                modifier = Modifier.graphicsLayer(scaleY = -1f)
            )

            if (direction == BrowserSortDirection.ASCENDING) {
                Spacer(Modifier.size(ToggleButtonDefaults.IconSpacing))
                SingleLineText(sharedStringResource(Res.string.browser_sort_ascending))
            }
        }
        ToggleButton(
            checked = direction == BrowserSortDirection.DESCENDING,
            onCheckedChange = { if (it) updateSortDirection(BrowserSortDirection.DESCENDING) },
            shapes = ButtonGroupDefaults.connectedTrailingButtonShapes(),
            modifier = Modifier.weight(if (direction == BrowserSortDirection.DESCENDING) 2f else 1f)
        ) {
            Icon(MaterialSymbols.ListArrow, null)

            if (direction == BrowserSortDirection.DESCENDING) {
                Spacer(Modifier.size(ToggleButtonDefaults.IconSpacing))
                SingleLineText(sharedStringResource(Res.string.browser_sort_descending))
            }
        }
    }
}

@PagePreviews
@Composable
private fun BrowserOptionsDialogPreview() = PreviewHost {
    BrowserOptionsDialog(
        hideDialog = {},
        browserViewOptions = BrowserViewOptions(layout = BrowserLayout.LIST),
        applyBrowserViewOptions = {},
        saveBrowserViewOptions = {},
    )
}

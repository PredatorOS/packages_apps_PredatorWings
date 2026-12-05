/*
 * Copyright (C) 2026 The PredatorOS Project
 * SPDX-License-Identifier: Apache-2.0
 */

@file:OptIn(ExperimentalMaterial3ExpressiveApi::class, ExperimentalMaterial3Api::class)

package com.predator.wings.tabs

import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.widget.Toast
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.Icon
import androidx.compose.material3.ListItemDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SegmentedListItem
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringArrayResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.predator.wings.R
import com.predator.wings.ui.BentoShape
import com.predator.wings.ui.BentoTone
import com.predator.wings.ui.ConnectedChoice
import com.predator.wings.ui.DropdownItem
import com.predator.wings.ui.PredatorSquircleIcon
import com.predator.wings.ui.PredatorStatusPill
import com.predator.wings.ui.SectionHeader
import com.predator.wings.ui.SegmentedBlock
import com.predator.wings.ui.SegmentedGroup

/** Settings' entry for opening one of its pages from PredatorWings, guarded by WRITE_SECURE_SETTINGS. */
private const val SETTINGS_LINK = "com.android.settings.action.PREDATOR_WINGS_LINK"
private const val EXTRA_FRAGMENT = "fragment"
private const val EXTRA_TITLE = "title"

fun openSettingsPage(context: Context, fragment: String, title: String) {
    val intent =
        Intent(SETTINGS_LINK)
            .setPackage("com.android.settings")
            .putExtra(EXTRA_FRAGMENT, fragment)
            .putExtra(EXTRA_TITLE, title)
    try {
        context.startActivity(intent)
    } catch (e: ActivityNotFoundException) {
        Toast.makeText(context, R.string.tab_link_missing, Toast.LENGTH_SHORT).show()
    }
}

/**
 * One PredatorWings category page: a live overview strip followed by PredatorOS segmented
 * option groups with Monet squircle icon badges.
 */
@Composable
fun LabTabPage(tab: LabTab, padding: PaddingValues, state: LazyListState, generation: Int) {
    val context = LocalContext.current
    val largeScreen = LocalConfiguration.current.smallestScreenWidthDp >= 600
    val visibleSections =
        remember(tab, largeScreen) {
            tab.sections.filter { largeScreen || !it.largeScreenOnly }
        }
    val toggles =
        remember(generation, visibleSections) {
            mutableStateMapOf<String, Boolean>().apply {
                visibleSections.forEach { section ->
                    section.rows.filterIsInstance<LabRow.Toggle>().forEach { row ->
                        put(row.key, row.read(context))
                    }
                }
            }
        }
    val choices = remember(generation) { mutableStateMapOf<String, String>() }
    val activeToggles = toggles.values.count { it }
    val badgeText =
        if (activeToggles > 0) {
            context.resources.getQuantityString(
                R.plurals.wings_toggle_active_count,
                activeToggles,
                activeToggles,
            )
        } else {
            context.resources.getQuantityString(
                R.plurals.wings_section_count,
                visibleSections.size,
                visibleSections.size,
            )
        }

    LazyColumn(state = state, contentPadding = padding) {
        item {
            TabOverviewBanner(
                tab = tab,
                badgeText = badgeText,
                active = activeToggles > 0,
            )
        }
        visibleSections.forEach { section ->
            section.title?.let { item { SectionHeader(stringResource(it)) } }
            item {
                SegmentedGroup {
                    section.rows.forEachIndexed { index, row ->
                        val count = section.rows.size
                        when (row) {
                            is LabRow.Toggle -> {
                                val on = toggles.getOrPut(row.key) { row.read(context) }
                                val parentOn =
                                    row.parent?.let { key ->
                                        toggles.getOrPut(key) {
                                            section.rows
                                                .filterIsInstance<LabRow.Toggle>()
                                                .first { it.key == key }
                                                .read(context)
                                        }
                                    } ?: true
                                ToggleRow(row, on, parentOn, index, count) {
                                    row.write(context, it)
                                    toggles[row.key] = it
                                }
                            }
                            is LabRow.Choice -> {
                                val value = choices.getOrPut(row.key) { row.read(context) }
                                val enabled =
                                    row.disabledWhen?.let { (key, off) ->
                                        val other =
                                            choices.getOrPut(key) {
                                                section.rows
                                                    .filterIsInstance<LabRow.Choice>()
                                                    .first { it.key == key }
                                                    .read(context)
                                            }
                                        other != off
                                    } ?: true
                                ChoiceRow(row, value, enabled, index, count) {
                                    row.write(context, it)
                                    choices[row.key] = it
                                }
                            }
                            is LabRow.Link -> LinkRow(row, index, count)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun TabOverviewBanner(tab: LabTab, badgeText: String, active: Boolean) {
    Surface(
        shape = BentoShape.Standalone,
        color = MaterialTheme.colorScheme.surface,
        modifier = Modifier.fillMaxWidth().padding(top = 4.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            PredatorSquircleIcon(
                icon = tab.icon,
                containerColor = MaterialTheme.colorScheme.primaryContainer,
                contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
                size = 42.dp,
                iconSize = 21.dp,
                cornerRadius = 13.dp,
            )
            Spacer(Modifier.width(14.dp))
            Column(Modifier.weight(1f)) {
                Text(
                    text = stringResource(tab.title),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = stringResource(tab.subtitle),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            Spacer(Modifier.width(10.dp))
            PredatorStatusPill(
                text = badgeText,
                active = active,
                tone = BentoTone.Primary,
            )
        }
    }
}

@Composable
private fun ToggleRow(
    row: LabRow.Toggle,
    on: Boolean,
    parentOn: Boolean,
    index: Int,
    count: Int,
    onChange: (Boolean) -> Unit,
) {
    val active = on && parentOn
    // A dependent switch can't be changed while its parent is off, but keeps showing its value.
    SegmentedListItem(
        checked = on,
        onCheckedChange = onChange,
        enabled = parentOn,
        shapes = ListItemDefaults.segmentedShapes(index, count),
        leadingContent =
            row.icon?.let {
                {
                    PredatorSquircleIcon(
                        icon = it,
                        containerColor =
                            if (active) MaterialTheme.colorScheme.primaryContainer
                            else MaterialTheme.colorScheme.surfaceContainerHigh,
                        contentColor =
                            if (active) MaterialTheme.colorScheme.onPrimaryContainer
                            else MaterialTheme.colorScheme.onSurfaceVariant,
                        size = 36.dp,
                        iconSize = 19.dp,
                        cornerRadius = 11.dp,
                    )
                }
            },
        supportingContent = row.summary?.let { { Text(stringResource(it)) } },
        trailingContent = {
            Switch(checked = on, onCheckedChange = null, enabled = parentOn)
        },
    ) {
        Text(stringResource(row.title))
    }
}

@Composable
private fun ChoiceRow(
    row: LabRow.Choice,
    value: String,
    enabled: Boolean,
    index: Int,
    count: Int,
    onChange: (String) -> Unit,
) {
    val labels = stringArrayResource(row.labels)
    val labelOf = { v: String -> labels.getOrNull(row.values.indexOf(v)) ?: v }
    // Two to four short options read best as connected buttons; longer lists get a menu.
    if (row.values.size <= 4 && labels.all { it.length <= 10 }) {
        SegmentedBlock(index, count) {
            Text(
                stringResource(row.title),
                style = MaterialTheme.typography.bodyLarge,
                color =
                    if (enabled) MaterialTheme.colorScheme.onSurface
                    else MaterialTheme.colorScheme.onSurface.copy(alpha = 0.38f),
            )
            ConnectedChoice(
                options = row.values,
                selected = value,
                onSelect = onChange,
                label = { labelOf(it) },
                enabled = enabled,
                modifier = Modifier.padding(top = 12.dp, bottom = 8.dp),
            )
        }
    } else {
        DropdownItem(
            title = stringResource(row.title),
            options = row.values,
            selected = value,
            onSelect = onChange,
            label = { labelOf(it) },
            index = index,
            count = count,
            icon = row.icon,
            enabled = enabled,
        )
    }
}

@Composable
private fun LinkRow(row: LabRow.Link, index: Int, count: Int) {
    val context = LocalContext.current
    val title = stringResource(row.title)
    SegmentedListItem(
        onClick = { openSettingsPage(context, row.fragment, title) },
        shapes = ListItemDefaults.segmentedShapes(index, count),
        leadingContent =
            row.icon?.let {
                {
                    PredatorSquircleIcon(
                        icon = it,
                        containerColor = MaterialTheme.colorScheme.secondaryContainer,
                        contentColor = MaterialTheme.colorScheme.onSecondaryContainer,
                        size = 36.dp,
                        iconSize = 19.dp,
                        cornerRadius = 11.dp,
                    )
                }
            },
        supportingContent = row.summary?.let { { Text(stringResource(it)) } },
        trailingContent = {
            Icon(
                painterResource(R.drawable.materialsymbols_ic_chevron_right_rounded_filled),
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.55f),
                modifier = Modifier.size(18.dp),
            )
        },
    ) {
        Text(title)
    }
}

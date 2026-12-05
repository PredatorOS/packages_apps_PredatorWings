/*
 * Copyright (C) 2026 The PredatorOS Project
 * SPDX-License-Identifier: Apache-2.0
 */

package com.predator.wings.ui

import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.predator.wings.R

/** One top-level destination in PredatorWings' horizontal category rail. */
data class WingsDestination(
    @StringRes val chipLabel: Int,
    @StringRes val pageTitle: Int,
    @StringRes val pageSubtitle: Int,
    @DrawableRes val icon: Int,
)

/**
 * PredatorOS top command header paired with a scrollable squircle category rail.
 * Keeps the entire viewport bottom unobstructed while giving every category full readable labels.
 */
@Composable
fun PredatorWingsTopChrome(
    destinations: List<WingsDestination>,
    selectedIndex: Int,
    aboutIndex: Int,
    onSelect: (Int) -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val railState = rememberLazyListState()
    val haptics = LocalHapticFeedback.current
    val active = destinations[selectedIndex.coerceIn(0, destinations.lastIndex)]
    val isAbout = selectedIndex == aboutIndex

    LaunchedEffect(selectedIndex) {
        val target = (selectedIndex - 1).coerceAtLeast(0)
        railState.animateScrollToItem(target)
    }

    Column(
        modifier =
            modifier
                .fillMaxWidth()
                .background(MaterialTheme.colorScheme.surfaceContainer)
                .statusBarsPadding()
    ) {
        // Brand & active page title row
        Row(
            modifier =
                Modifier.fillMaxWidth()
                    .padding(start = 16.dp, end = 16.dp, top = 10.dp, bottom = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Surface(
                onClick = onBack,
                shape = RoundedCornerShape(12.dp),
                color = MaterialTheme.colorScheme.surface,
                contentColor = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.size(38.dp),
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        painter = painterResource(R.drawable.ic_back),
                        contentDescription = stringResource(R.string.wings_back_desc),
                        modifier = Modifier.size(20.dp),
                    )
                }
            }

            Spacer(Modifier.width(12.dp))

            AnimatedContent(
                targetState = active,
                transitionSpec = { fadeIn() togetherWith fadeOut() },
                modifier = Modifier.weight(1f),
                label = "wingsHeaderTitle",
            ) { dest ->
                Column {
                    Text(
                        text = stringResource(dest.pageTitle),
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Text(
                        text = stringResource(dest.pageSubtitle),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }

            Spacer(Modifier.width(8.dp))

            val pillBg by
                animateColorAsState(
                    targetValue =
                        if (isAbout) MaterialTheme.colorScheme.primary
                        else MaterialTheme.colorScheme.secondaryContainer,
                    label = "brandPillBg",
                )
            val pillFg by
                animateColorAsState(
                    targetValue =
                        if (isAbout) MaterialTheme.colorScheme.onPrimary
                        else MaterialTheme.colorScheme.onSecondaryContainer,
                    label = "brandPillFg",
                )

            Surface(
                onClick = {
                    if (!isAbout) {
                        haptics.performHapticFeedback(HapticFeedbackType.SegmentTick)
                        onSelect(aboutIndex)
                    }
                },
                shape = RoundedCornerShape(50),
                color = pillBg,
                contentColor = pillFg,
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(5.dp),
                ) {
                    Icon(
                        painter = painterResource(R.drawable.ic_predator_emblem),
                        contentDescription = null,
                        modifier = Modifier.size(14.dp),
                    )
                    Text(
                        text = stringResource(R.string.wings_brand_pill),
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 0.8.sp,
                        maxLines = 1,
                    )
                }
            }
        }

        // Scrollable squircle category rail
        LazyRow(
            state = railState,
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.fillMaxWidth(),
        ) {
            itemsIndexed(destinations) { index, dest ->
                val chosen = index == selectedIndex
                val chipShape = RoundedCornerShape(14.dp)
                val bgColor by
                    animateColorAsState(
                        targetValue =
                            if (chosen) MaterialTheme.colorScheme.primary
                            else MaterialTheme.colorScheme.surface,
                        label = "railChipBg",
                    )
                val fgColor by
                    animateColorAsState(
                        targetValue =
                            if (chosen) MaterialTheme.colorScheme.onPrimary
                            else MaterialTheme.colorScheme.onSurfaceVariant,
                        label = "railChipFg",
                    )
                val borderColor by
                    animateColorAsState(
                        targetValue =
                            if (chosen) Color.Transparent
                            else MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.45f),
                        label = "railChipBorder",
                    )

                Surface(
                    onClick = {
                        if (!chosen) {
                            haptics.performHapticFeedback(HapticFeedbackType.SegmentTick)
                            onSelect(index)
                        }
                    },
                    shape = chipShape,
                    color = bgColor,
                    contentColor = fgColor,
                    modifier =
                        Modifier.height(38.dp)
                            .border(1.dp, borderColor, chipShape)
                            .semantics {
                                role = Role.Tab
                                selected = chosen
                            },
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 13.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(7.dp),
                    ) {
                        Icon(
                            painter = painterResource(dest.icon),
                            contentDescription = null,
                            modifier = Modifier.size(17.dp),
                        )
                        Text(
                            text = stringResource(dest.chipLabel),
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = if (chosen) FontWeight.Bold else FontWeight.Medium,
                            maxLines = 1,
                        )
                    }
                }
            }
        }

        HorizontalDivider(
            thickness = 1.dp,
            color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.25f),
        )
    }
}

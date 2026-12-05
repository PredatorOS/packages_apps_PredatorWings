/*
 * Copyright (C) 2026 The PredatorOS Project
 * SPDX-License-Identifier: Apache-2.0
 */

package com.predator.wings.ui

import androidx.annotation.DrawableRes
import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.predator.wings.R

/** Sculpted asymmetric Bento geometry matching the PredatorOS Settings dashboard. */
object BentoShape {
    private val Outer = 22.dp
    private val Inner = 8.dp
    val Gap = 4.dp

    val Standalone = RoundedCornerShape(24.dp)
    val TopFull = RoundedCornerShape(topStart = Outer, topEnd = Outer, bottomStart = Inner, bottomEnd = Inner)
    val BottomFull = RoundedCornerShape(topStart = Inner, topEnd = Inner, bottomStart = Outer, bottomEnd = Outer)
    val MiddleFull = RoundedCornerShape(Inner)
    val TopStart = RoundedCornerShape(topStart = Outer, topEnd = Inner, bottomStart = Inner, bottomEnd = Inner)
    val TopEnd = RoundedCornerShape(topStart = Inner, topEnd = Outer, bottomStart = Inner, bottomEnd = Inner)
    val BottomStart = RoundedCornerShape(topStart = Inner, topEnd = Inner, bottomStart = Outer, bottomEnd = Inner)
    val BottomEnd = RoundedCornerShape(topStart = Inner, topEnd = Inner, bottomStart = Inner, bottomEnd = Outer)
    val PillStart = RoundedCornerShape(topStart = Outer, topEnd = Inner, bottomStart = Outer, bottomEnd = Inner)
    val PillEnd = RoundedCornerShape(topStart = Inner, topEnd = Outer, bottomStart = Inner, bottomEnd = Outer)
}

/** Monet tonal roles for PredatorOS squircle badges and Bento accents. */
enum class BentoTone {
    Primary,
    Secondary,
    Tertiary,
}

@Composable
fun BentoTone.containerColor(): Color =
    when (this) {
        BentoTone.Primary -> MaterialTheme.colorScheme.primaryContainer
        BentoTone.Secondary -> MaterialTheme.colorScheme.secondaryContainer
        BentoTone.Tertiary -> MaterialTheme.colorScheme.tertiaryContainer
    }

@Composable
fun BentoTone.onContainerColor(): Color =
    when (this) {
        BentoTone.Primary -> MaterialTheme.colorScheme.onPrimaryContainer
        BentoTone.Secondary -> MaterialTheme.colorScheme.onSecondaryContainer
        BentoTone.Tertiary -> MaterialTheme.colorScheme.onTertiaryContainer
    }

@Composable
fun BentoTone.accentColor(): Color =
    when (this) {
        BentoTone.Primary -> MaterialTheme.colorScheme.primary
        BentoTone.Secondary -> MaterialTheme.colorScheme.secondary
        BentoTone.Tertiary -> MaterialTheme.colorScheme.tertiary
    }

/** Uniform PredatorOS Monet squircle icon badge used across Bento tiles and list rows. */
@Composable
fun PredatorSquircleIcon(
    @DrawableRes icon: Int,
    containerColor: Color,
    contentColor: Color,
    modifier: Modifier = Modifier,
    size: Dp = 38.dp,
    iconSize: Dp = 20.dp,
    cornerRadius: Dp = 12.dp,
) {
    val bg by animateColorAsState(targetValue = containerColor, label = "squircleBg")
    val fg by animateColorAsState(targetValue = contentColor, label = "squircleFg")
    Box(
        modifier = modifier.size(size).background(bg, RoundedCornerShape(cornerRadius)),
        contentAlignment = Alignment.Center,
    ) {
        Icon(
            painter = painterResource(icon),
            contentDescription = null,
            tint = fg,
            modifier = Modifier.size(iconSize),
        )
    }
}

/** Compact status pill with an optional live indicator dot when active. */
@Composable
fun PredatorStatusPill(
    text: String,
    active: Boolean,
    tone: BentoTone = BentoTone.Primary,
    modifier: Modifier = Modifier,
) {
    val container =
        if (active) tone.containerColor()
        else MaterialTheme.colorScheme.surfaceContainerHigh
    val content =
        if (active) tone.onContainerColor()
        else MaterialTheme.colorScheme.onSurfaceVariant
    val dot = tone.accentColor()

    Surface(
        shape = RoundedCornerShape(50),
        color = container,
        contentColor = content,
        modifier = modifier,
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(5.dp),
        ) {
            if (active) {
                Box(Modifier.size(6.dp).background(dot, CircleShape))
            }
            Text(
                text = text,
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.Bold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

/** Two-column PredatorOS Bento tile with squircle icon, live status pill, and fixed 2-line summary. */
@Composable
fun PredatorBentoTile(
    title: String,
    summary: String,
    status: String,
    active: Boolean,
    @DrawableRes icon: Int,
    shape: Shape,
    tone: BentoTone,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val borderColor by
        animateColorAsState(
            targetValue =
                if (active) tone.accentColor().copy(alpha = 0.34f)
                else Color.Transparent,
            label = "bentoBorder",
        )
    val iconContainer =
        if (active) tone.containerColor()
        else MaterialTheme.colorScheme.surfaceContainerHigh
    val iconContent =
        if (active) tone.onContainerColor()
        else MaterialTheme.colorScheme.onSurfaceVariant

    Surface(
        onClick = onClick,
        shape = shape,
        color = MaterialTheme.colorScheme.surface,
        modifier = modifier.border(1.dp, borderColor, shape),
    ) {
        Column(Modifier.fillMaxWidth().padding(15.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                PredatorSquircleIcon(
                    icon = icon,
                    containerColor = iconContainer,
                    contentColor = iconContent,
                    size = 40.dp,
                    iconSize = 21.dp,
                    cornerRadius = 13.dp,
                )
                Spacer(Modifier.width(6.dp))
                PredatorStatusPill(text = status, active = active, tone = tone)
            }
            Spacer(Modifier.height(14.dp))
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Spacer(Modifier.height(3.dp))
            Text(
                text = summary,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                minLines = 2,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
                lineHeight = 16.sp,
            )
        }
    }
}

/** Full-width PredatorOS Bento row for highlighted modules inside a Bento cluster. */
@Composable
fun PredatorBentoWideCard(
    title: String,
    summary: String,
    status: String,
    active: Boolean,
    @DrawableRes icon: Int,
    shape: Shape,
    tone: BentoTone,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val borderColor by
        animateColorAsState(
            targetValue =
                if (active) tone.accentColor().copy(alpha = 0.34f)
                else Color.Transparent,
            label = "bentoWideBorder",
        )
    val iconContainer =
        if (active) tone.containerColor()
        else MaterialTheme.colorScheme.surfaceContainerHigh
    val iconContent =
        if (active) tone.onContainerColor()
        else MaterialTheme.colorScheme.onSurfaceVariant

    Surface(
        onClick = onClick,
        shape = shape,
        color = MaterialTheme.colorScheme.surface,
        modifier = modifier.fillMaxWidth().border(1.dp, borderColor, shape),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            PredatorSquircleIcon(
                icon = icon,
                containerColor = iconContainer,
                contentColor = iconContent,
                size = 42.dp,
                iconSize = 22.dp,
                cornerRadius = 13.dp,
            )
            Spacer(Modifier.width(14.dp))
            Column(Modifier.weight(1f)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Spacer(Modifier.height(2.dp))
                Text(
                    text = summary,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            Spacer(Modifier.width(10.dp))
            PredatorStatusPill(text = status, active = active, tone = tone)
            Spacer(Modifier.width(4.dp))
            Icon(
                painter = painterResource(R.drawable.materialsymbols_ic_chevron_right_rounded_filled),
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.55f),
                modifier = Modifier.size(18.dp),
            )
        }
    }
}

/** Compact horizontal Bento tile used for jumping to customization tabs from the Hub. */
@Composable
fun PredatorQuickJumpTile(
    title: String,
    subtitle: String,
    @DrawableRes icon: Int,
    shape: Shape,
    tone: BentoTone,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(
        onClick = onClick,
        shape = shape,
        color = MaterialTheme.colorScheme.surface,
        modifier = modifier,
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 13.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            PredatorSquircleIcon(
                icon = icon,
                containerColor = tone.containerColor(),
                contentColor = tone.onContainerColor(),
                size = 34.dp,
                iconSize = 18.dp,
                cornerRadius = 11.dp,
            )
            Spacer(Modifier.width(10.dp))
            Column(Modifier.weight(1f)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            Icon(
                painter = painterResource(R.drawable.materialsymbols_ic_chevron_right_rounded_filled),
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f),
                modifier = Modifier.size(16.dp),
            )
        }
    }
}

/*
 * Copyright (C) 2026 The PenguinOS Project
 * Copyright (C) 2026 The PredatorOS Project
 * SPDX-License-Identifier: Apache-2.0
 */

@file:OptIn(ExperimentalMaterial3ExpressiveApi::class, ExperimentalMaterial3Api::class)

package com.predator.wings

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.core.spring
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.Icon
import androidx.compose.material3.LargeFlexibleTopAppBar
import androidx.compose.material3.MaterialShapes
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.nestedscroll.NestedScrollConnection
import androidx.compose.ui.input.nestedscroll.NestedScrollSource
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.platform.LocalScrollCaptureInProgress
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.graphics.shapes.RoundedPolygon
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import com.predator.wings.cos.CosExperienceActivity
import com.predator.wings.cos.CosExperienceStore
import com.predator.wings.dex.DexActivity
import com.predator.wings.dex.DexStore
import com.predator.wings.edgelighting.EdgeLightingActivity
import com.predator.wings.edgelighting.EdgeLightingStore
import com.predator.wings.experiments.ExperimentsActivity
import com.predator.wings.experiments.ExperimentsStore
import com.predator.wings.glass.LiquidGlassActivity
import com.predator.wings.glass.LiquidGlassStore
import com.predator.wings.styles.StylesActivity
import com.predator.wings.styles.StylesStore
import com.predator.wings.tabs.AboutPredatorPage
import com.predator.wings.tabs.LabTabPage
import com.predator.wings.tabs.LabTabs
import com.predator.wings.ui.FloatingTabBar
import com.predator.wings.ui.LabTheme
import com.predator.wings.ui.TabBarClearance
import com.predator.wings.ui.TabItem
import com.predator.wings.ui.backdropSource
import com.predator.wings.ui.rememberBackdrop
import com.predator.wings.ui.rememberMorphShape
import com.predator.wings.wonderland.WonderlandActivity
import com.predator.wings.wonderland.WonderlandStore
import kotlinx.coroutines.launch

/** PredatorWings: PredatorOS 1.0 (Apex) customization hub with Wings Bubble Nav Bar. */
class WingsActivity : ComponentActivity() {

    private var requestedTab by mutableStateOf<String?>(null)

    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)
        requestedTab = extractRequestedTab(intent)
        setContent { LabTheme { PredatorWingsHub() } }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        requestedTab = extractRequestedTab(intent)
    }

    private fun extractRequestedTab(intent: Intent?): String? {
        if (intent == null) return null
        return intent.getStringExtra(EXTRA_TAB)
            ?: intent.getStringExtra(EXTRA_FRAGMENT)?.let {
                if (it.contains("About", ignoreCase = true)) TAB_ABOUT else null
            }
    }

    @Composable
    private fun PredatorWingsHub() {
        var generation by remember { mutableIntStateOf(0) }
        LifecycleEventEffect(Lifecycle.Event.ON_RESUME) { generation++ }
        val edgeOn = remember(generation) { EdgeLightingStore.isEnabled(this) }
        val wallpapers = remember(generation) { WonderlandStore.projects(this).size }
        val dexOn = remember(generation) { DexStore.isEnabled(this) }
        val glassOn = remember(generation) { LiquidGlassStore.isEnabled(this) }
        val cosParts = remember(generation) { CosExperienceStore.onCount(this) }
        val stylesChanged = remember(generation) { StylesStore.customised(this) }
        val experimentsOn = remember(generation) { ExperimentsStore.enabledCount(this) }

        val tabs = LabTabs.all
        val aboutIndex = tabs.size + 1

        // Signature Wings Bubble Nav Bar color palette per tab
        val tabAccents = listOf(
            Color(0xFF00897B) to Color(0x2E00897B), // Status: Teal
            Color(0xFF8E24AA) to Color(0x2E8E24AA), // Lock: Purple
            Color(0xFF3949AB) to Color(0x2E3949AB), // Gestures: Indigo
            Color(0xFFD81B60) to Color(0x2ED81B60), // Sound: Pink
            Color(0xFFEF6C00) to Color(0x2EEF6C00), // System: Amber
        )

        val items =
            listOf(
                TabItem(
                    R.string.tab_originals,
                    R.drawable.materialsymbols_ic_science_rounded_filled,
                    activeColor = Color(0xFF1A73E8),
                    pillBgColor = Color(0x2E1A73E8),
                )
            ) +
                tabs.mapIndexed { idx, tab ->
                    val (accent, pill) = tabAccents.getOrElse(idx) {
                        Color(0xFF1A73E8) to Color(0x2E1A73E8)
                    }
                    TabItem(tab.label, tab.icon, activeColor = accent, pillBgColor = pill)
                } +
                listOf(
                    TabItem(
                        R.string.tab_about,
                        R.drawable.ic_predator_emblem,
                        activeColor = Color(0xFFD93025),
                        pillBgColor = Color(0x2ED93025),
                    )
                )

        val initialPage = if (requestedTab == TAB_ABOUT) aboutIndex else 0
        val pager = rememberPagerState(initialPage = initialPage) { items.size }
        val scope = rememberCoroutineScope()
        val backdrop = rememberBackdrop()
        val listStates = remember { List(items.size) { LazyListState() } }

        LaunchedEffect(requestedTab) {
            if (requestedTab == TAB_ABOUT && pager.currentPage != aboutIndex) {
                pager.scrollToPage(aboutIndex)
            }
        }

        var collapsed by remember { mutableStateOf(false) }
        val hideOnScroll = remember {
            object : NestedScrollConnection {
                override fun onPostScroll(consumed: Offset, available: Offset, source: NestedScrollSource): Offset {
                    if (consumed.y < -12f) collapsed = true else if (consumed.y > 12f) collapsed = false
                    return Offset.Zero
                }
            }
        }
        LaunchedEffect(pager.currentPage) { collapsed = false }
        val page = pager.currentPage
        var jumpTo by remember { mutableIntStateOf(-1) }

        val scrollBehavior = TopAppBarDefaults.exitUntilCollapsedScrollBehavior()
        val capturing = LocalScrollCaptureInProgress.current
        Scaffold(
            modifier =
                if (capturing) Modifier
                else Modifier.nestedScroll(scrollBehavior.nestedScrollConnection).nestedScroll(hideOnScroll),
            containerColor = MaterialTheme.colorScheme.surfaceContainer,
            topBar = {
                LargeFlexibleTopAppBar(
                    title = {
                        Text(
                            when (page) {
                                0 -> stringResource(R.string.laboratory_title)
                                aboutIndex -> stringResource(R.string.tab_about_title)
                                else -> stringResource(tabs[page - 1].title)
                            }
                        )
                    },
                    subtitle = {
                        when (page) {
                            0 -> Text(stringResource(R.string.laboratory_summary))
                            aboutIndex -> Text(stringResource(R.string.about_subtitle))
                        }
                    },
                    colors =
                        TopAppBarDefaults.topAppBarColors(
                            containerColor = MaterialTheme.colorScheme.surfaceContainer,
                            scrolledContainerColor = MaterialTheme.colorScheme.surfaceContainer,
                        ),
                    scrollBehavior = scrollBehavior,
                )
            },
        ) { padding ->
            val listPadding =
                PaddingValues(
                    start = 16.dp,
                    end = 16.dp,
                    top = 8.dp,
                    bottom = padding.calculateBottomPadding() + if (capturing) 0.dp else TabBarClearance,
                )
            Box(Modifier.fillMaxSize()) {
                HorizontalPager(
                    state = pager,
                    modifier =
                        Modifier.fillMaxSize()
                            .backdropSource(backdrop)
                            .padding(top = padding.calculateTopPadding()),
                    beyondViewportPageCount = 1,
                ) { index ->
                    when (index) {
                        0 -> {
                            LazyColumn(
                                state = listStates[0],
                                contentPadding = listPadding,
                                verticalArrangement = Arrangement.spacedBy(12.dp),
                            ) {
                                item {
                                    WingsCategoryCard(
                                        title = stringResource(R.string.edge_lighting_title),
                                        summary = stringResource(R.string.edge_lighting_entry_summary),
                                        status =
                                            stringResource(
                                                if (edgeOn) R.string.laboratory_status_on
                                                else R.string.laboratory_status_off
                                            ),
                                        active = edgeOn,
                                        icon = R.drawable.materialsymbols_ic_bolt_rounded_filled,
                                        restShape = MaterialShapes.Cookie9Sided,
                                        pressedShape = MaterialShapes.Sunny,
                                        badgeColor = Color(0xFFEF6C00),
                                    ) {
                                        startActivity(Intent(this@WingsActivity, EdgeLightingActivity::class.java))
                                    }
                                }
                                item {
                                    WingsCategoryCard(
                                        title = stringResource(R.string.wonderland_title),
                                        summary = stringResource(R.string.wonderland_entry_summary),
                                        status =
                                            resources.getQuantityString(
                                                R.plurals.laboratory_wallpaper_count,
                                                wallpapers,
                                                wallpapers,
                                            ),
                                        active = wallpapers > 0,
                                        icon = R.drawable.materialsymbols_ic_wallpaper_rounded_filled,
                                        restShape = MaterialShapes.Flower,
                                        pressedShape = MaterialShapes.SoftBurst,
                                        badgeColor = Color(0xFF8E24AA),
                                    ) {
                                        startActivity(Intent(this@WingsActivity, WonderlandActivity::class.java))
                                    }
                                }
                                item {
                                    WingsCategoryCard(
                                        title = stringResource(R.string.dex_title),
                                        summary = stringResource(R.string.dex_entry_summary),
                                        status =
                                            stringResource(
                                                if (dexOn) R.string.laboratory_status_on
                                                else R.string.laboratory_status_off
                                            ),
                                        active = dexOn,
                                        icon = R.drawable.materialsymbols_ic_desktop_windows_rounded_filled,
                                        restShape = MaterialShapes.Slanted,
                                        pressedShape = MaterialShapes.Pill,
                                        badgeColor = Color(0xFF00897B),
                                    ) {
                                        startActivity(Intent(this@WingsActivity, DexActivity::class.java))
                                    }
                                }
                                item {
                                    WingsCategoryCard(
                                        title = stringResource(R.string.liquid_glass_title),
                                        summary = stringResource(R.string.liquid_glass_entry_summary),
                                        status =
                                            stringResource(
                                                if (glassOn) R.string.laboratory_status_on
                                                else R.string.laboratory_status_off
                                            ),
                                        active = glassOn,
                                        icon = R.drawable.materialsymbols_ic_water_drop_rounded_filled,
                                        restShape = MaterialShapes.Gem,
                                        pressedShape = MaterialShapes.Circle,
                                        badgeColor = Color(0xFF1A73E8),
                                    ) {
                                        startActivity(Intent(this@WingsActivity, LiquidGlassActivity::class.java))
                                    }
                                }
                                item {
                                    WingsCategoryCard(
                                        title = stringResource(R.string.cos_title),
                                        summary = stringResource(R.string.cos_entry_summary),
                                        status =
                                            resources.getQuantityString(R.plurals.cos_status, cosParts, cosParts),
                                        active = cosParts > 0,
                                        icon = R.drawable.materialsymbols_ic_motion_photos_on_rounded_filled,
                                        restShape = MaterialShapes.Cookie6Sided,
                                        pressedShape = MaterialShapes.Oval,
                                        badgeColor = Color(0xFFD81B60),
                                    ) {
                                        startActivity(Intent(this@WingsActivity, CosExperienceActivity::class.java))
                                    }
                                }
                                item {
                                    WingsCategoryCard(
                                        title = stringResource(R.string.styles_title),
                                        summary = stringResource(R.string.styles_entry_summary),
                                        status =
                                            resources.getQuantityString(
                                                R.plurals.styles_status,
                                                stylesChanged,
                                                stylesChanged,
                                            ),
                                        active = stylesChanged > 0,
                                        icon = R.drawable.materialsymbols_ic_palette_rounded_filled,
                                        restShape = MaterialShapes.Clover4Leaf,
                                        pressedShape = MaterialShapes.Square,
                                        badgeColor = Color(0xFF3949AB),
                                    ) {
                                        startActivity(Intent(this@WingsActivity, StylesActivity::class.java))
                                    }
                                }
                                item {
                                    WingsCategoryCard(
                                        title = stringResource(R.string.experiments_title),
                                        summary = stringResource(R.string.experiments_entry_summary),
                                        status =
                                            resources.getQuantityString(
                                                R.plurals.experiments_status,
                                                experimentsOn,
                                                experimentsOn,
                                            ),
                                        active = experimentsOn > 0,
                                        icon = R.drawable.materialsymbols_ic_science_rounded_filled,
                                        restShape = MaterialShapes.Puffy,
                                        pressedShape = MaterialShapes.Cookie4Sided,
                                        badgeColor = Color(0xFFD93025),
                                    ) {
                                        startActivity(Intent(this@WingsActivity, ExperimentsActivity::class.java))
                                    }
                                }
                            }
                        }
                        aboutIndex -> AboutPredatorPage(listPadding, listStates[aboutIndex])
                        else -> LabTabPage(tabs[index - 1], listPadding, listStates[index], generation)
                    }
                }
                FloatingTabBar(
                    items = items,
                    selected = if (jumpTo >= 0) jumpTo else pager.targetPage,
                    onSelect = { target ->
                        collapsed = false
                        jumpTo = target
                        scope.launch {
                            try {
                                val from = pager.currentPage
                                if (target - from > 1) pager.scrollToPage(target - 1)
                                else if (from - target > 1) pager.scrollToPage(target + 1)
                                pager.animateScrollToPage(
                                    target,
                                    animationSpec = spring(dampingRatio = 1f, stiffness = 300f),
                                )
                            } finally {
                                if (jumpTo == target) jumpTo = -1
                            }
                        }
                    },
                    glass = glassOn,
                    collapsed = collapsed,
                    onExpand = { collapsed = false },
                    backdrop = backdrop,
                    pagePosition =
                        if (pager.isScrollInProgress && jumpTo < 0) {
                            { pager.currentPage + pager.currentPageOffsetFraction }
                        } else null,
                    modifier =
                        Modifier.align(Alignment.BottomCenter)
                            .padding(bottom = padding.calculateBottomPadding() + 12.dp)
                            .alpha(if (capturing) 0f else 1f),
                )
            }
        }
    }

    /**
     * NusantaraWings-inspired 28dp rounded category card with colorful morphing squircle badge
     * and live feature status pill.
     */
    @Composable
    private fun WingsCategoryCard(
        title: String,
        summary: String,
        status: String,
        active: Boolean,
        icon: Int,
        restShape: RoundedPolygon,
        pressedShape: RoundedPolygon,
        badgeColor: Color,
        onClick: () -> Unit,
    ) {
        val interaction = remember { MutableInteractionSource() }
        val pressed by interaction.collectIsPressedAsState()
        Surface(
            onClick = onClick,
            shape = RoundedCornerShape(28.dp),
            color = MaterialTheme.colorScheme.surface,
            interactionSource = interaction,
            modifier = Modifier.fillMaxWidth(),
        ) {
            Row(Modifier.padding(20.dp), verticalAlignment = Alignment.CenterVertically) {
                Surface(
                    shape = rememberMorphShape(restShape, pressedShape, pressed),
                    color = badgeColor,
                    contentColor = Color.White,
                    modifier = Modifier.size(72.dp),
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            painterResource(icon),
                            contentDescription = null,
                            modifier = Modifier.size(32.dp),
                        )
                    }
                }
                Spacer(Modifier.width(18.dp))
                Column(Modifier.weight(1f)) {
                    Text(title, style = MaterialTheme.typography.titleLargeEmphasized)
                    Spacer(Modifier.height(4.dp))
                    Text(
                        summary,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    Spacer(Modifier.height(10.dp))
                    Surface(
                        shape = RoundedCornerShape(50),
                        color =
                            if (active) badgeColor.copy(alpha = 0.16f)
                            else MaterialTheme.colorScheme.surfaceContainerHighest,
                        contentColor =
                            if (active) badgeColor
                            else MaterialTheme.colorScheme.onSurfaceVariant,
                    ) {
                        Text(
                            status,
                            style = MaterialTheme.typography.labelMediumEmphasized,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp),
                        )
                    }
                }
            }
        }
    }

    companion object {
        const val ACTION_MAIN = "com.predator.wings.MAIN"
        const val EXTRA_TAB = "com.predator.wings.EXTRA_TAB"
        const val EXTRA_FRAGMENT = "com.predator.wings.EXTRA_FRAGMENT"
        const val TAB_ABOUT = "about"
    }
}

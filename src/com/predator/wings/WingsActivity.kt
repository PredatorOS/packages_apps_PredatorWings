/*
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
import androidx.compose.foundation.background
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
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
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
import com.predator.wings.tabs.LabTab
import com.predator.wings.tabs.LabTabPage
import com.predator.wings.tabs.LabTabs
import com.predator.wings.ui.BentoShape
import com.predator.wings.ui.BentoTone
import com.predator.wings.ui.LabTheme
import com.predator.wings.ui.PredatorBentoTile
import com.predator.wings.ui.PredatorBentoWideCard
import com.predator.wings.ui.PredatorQuickJumpTile
import com.predator.wings.ui.PredatorWingsTopChrome
import com.predator.wings.ui.SectionHeader
import com.predator.wings.ui.WingsDestination
import com.predator.wings.wonderland.WonderlandActivity
import com.predator.wings.wonderland.WonderlandStore
import kotlinx.coroutines.launch

/** PredatorWings: PredatorOS Apex Bento Command Hub & category customization center. */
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

        val destinations =
            remember(tabs) {
                listOf(
                    WingsDestination(
                        chipLabel = R.string.tab_originals,
                        pageTitle = R.string.laboratory_title,
                        pageSubtitle = R.string.tab_originals_subtitle,
                        icon = R.drawable.ic_predator_emblem,
                    )
                ) +
                    tabs.map { tab ->
                        WingsDestination(
                            chipLabel = tab.label,
                            pageTitle = tab.title,
                            pageSubtitle = tab.subtitle,
                            icon = tab.icon,
                        )
                    } +
                    listOf(
                        WingsDestination(
                            chipLabel = R.string.tab_about,
                            pageTitle = R.string.tab_about_title,
                            pageSubtitle = R.string.about_subtitle,
                            icon = R.drawable.materialsymbols_ic_verified_rounded_filled,
                        )
                    )
            }

        val initialPage = if (requestedTab == TAB_ABOUT) aboutIndex else 0
        val pager = rememberPagerState(initialPage = initialPage) { destinations.size }
        val scope = rememberCoroutineScope()
        val listStates = remember { List(destinations.size) { LazyListState() } }
        var jumpTo by remember { mutableIntStateOf(-1) }

        LaunchedEffect(requestedTab) {
            if (requestedTab == TAB_ABOUT && pager.currentPage != aboutIndex) {
                pager.scrollToPage(aboutIndex)
            }
        }

        fun navigateTo(target: Int) {
            if (target == pager.currentPage) return
            jumpTo = target
            scope.launch {
                try {
                    val from = pager.currentPage
                    if (target - from > 1) pager.scrollToPage(target - 1)
                    else if (from - target > 1) pager.scrollToPage(target + 1)
                    pager.animateScrollToPage(
                        target,
                        animationSpec = spring(dampingRatio = 1f, stiffness = 340f),
                    )
                } finally {
                    if (jumpTo == target) jumpTo = -1
                }
            }
        }

        val selectedTab = if (jumpTo >= 0) jumpTo else pager.targetPage

        Scaffold(
            containerColor = MaterialTheme.colorScheme.surfaceContainer,
            topBar = {
                PredatorWingsTopChrome(
                    destinations = destinations,
                    selectedIndex = selectedTab,
                    aboutIndex = aboutIndex,
                    onSelect = { navigateTo(it) },
                    onBack = { finish() },
                )
            },
        ) { padding ->
            val listPadding =
                PaddingValues(
                    start = 16.dp,
                    end = 16.dp,
                    top = 12.dp,
                    bottom = padding.calculateBottomPadding() + 24.dp,
                )

            HorizontalPager(
                state = pager,
                modifier = Modifier.fillMaxSize().padding(top = padding.calculateTopPadding()),
                beyondViewportPageCount = 1,
            ) { index ->
                when (index) {
                    0 ->
                        ApexHubPage(
                            padding = listPadding,
                            state = listStates[0],
                            tabs = tabs,
                            aboutIndex = aboutIndex,
                            edgeOn = edgeOn,
                            wallpapers = wallpapers,
                            dexOn = dexOn,
                            glassOn = glassOn,
                            cosParts = cosParts,
                            stylesChanged = stylesChanged,
                            experimentsOn = experimentsOn,
                            onJumpTab = { navigateTo(it) },
                        )
                    aboutIndex -> AboutPredatorPage(listPadding, listStates[aboutIndex])
                    else -> LabTabPage(tabs[index - 1], listPadding, listStates[index], generation)
                }
            }
        }
    }

    @Composable
    private fun ApexHubPage(
        padding: PaddingValues,
        state: LazyListState,
        tabs: List<LabTab>,
        aboutIndex: Int,
        edgeOn: Boolean,
        wallpapers: Int,
        dexOn: Boolean,
        glassOn: Boolean,
        cosParts: Int,
        stylesChanged: Int,
        experimentsOn: Int,
        onJumpTab: (Int) -> Unit,
    ) {
        val activeModules =
            listOf(
                stylesChanged > 0,
                glassOn,
                cosParts > 0,
                wallpapers > 0,
                edgeOn,
                dexOn,
                experimentsOn > 0,
            )
                .count { it }

        val onLabel = stringResource(R.string.laboratory_status_on)
        val offLabel = stringResource(R.string.laboratory_status_off)

        val stylesStatus =
            if (stylesChanged > 0) {
                resources.getQuantityString(
                    R.plurals.wings_toggle_active_count,
                    stylesChanged,
                    stylesChanged,
                )
            } else {
                stringResource(R.string.styles_default)
            }
        val cosStatus =
            if (cosParts > 0) {
                resources.getQuantityString(R.plurals.wings_toggle_active_count, cosParts, cosParts)
            } else {
                offLabel
            }
        val wonderlandStatus =
            if (wallpapers > 0) {
                resources.getQuantityString(R.plurals.wings_scene_count, wallpapers, wallpapers)
            } else {
                stringResource(R.string.wings_none)
            }
        val experimentsStatus =
            if (experimentsOn > 0) {
                resources.getQuantityString(
                    R.plurals.wings_toggle_active_count,
                    experimentsOn,
                    experimentsOn,
                )
            } else {
                offLabel
            }

        LazyColumn(state = state, contentPadding = padding) {
            // PredatorOS Command Hero Banner
            item {
                PredatorHeroBanner(
                    activeModules = activeModules,
                    onOpenAbout = { onJumpTab(aboutIndex) },
                )
            }

            // Section 1: 2x2 Visual Studio Bento Grid
            item {
                SectionHeader(stringResource(R.string.wings_section_visual_studio))
                Column(verticalArrangement = Arrangement.spacedBy(BentoShape.Gap)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(BentoShape.Gap),
                    ) {
                        PredatorBentoTile(
                            title = stringResource(R.string.styles_title),
                            summary = stringResource(R.string.wings_tile_styles_summary),
                            status = stylesStatus,
                            active = stylesChanged > 0,
                            icon = R.drawable.materialsymbols_ic_palette_rounded_filled,
                            shape = BentoShape.TopStart,
                            tone = BentoTone.Primary,
                            onClick = {
                                startActivity(Intent(this@WingsActivity, StylesActivity::class.java))
                            },
                            modifier = Modifier.weight(1f),
                        )
                        PredatorBentoTile(
                            title = stringResource(R.string.liquid_glass_title),
                            summary = stringResource(R.string.wings_tile_glass_summary),
                            status = if (glassOn) onLabel else offLabel,
                            active = glassOn,
                            icon = R.drawable.materialsymbols_ic_water_drop_rounded_filled,
                            shape = BentoShape.TopEnd,
                            tone = BentoTone.Tertiary,
                            onClick = {
                                startActivity(
                                    Intent(this@WingsActivity, LiquidGlassActivity::class.java)
                                )
                            },
                            modifier = Modifier.weight(1f),
                        )
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(BentoShape.Gap),
                    ) {
                        PredatorBentoTile(
                            title = stringResource(R.string.cos_title),
                            summary = stringResource(R.string.wings_tile_cos_summary),
                            status = cosStatus,
                            active = cosParts > 0,
                            icon = R.drawable.materialsymbols_ic_motion_photos_on_rounded_filled,
                            shape = BentoShape.BottomStart,
                            tone = BentoTone.Secondary,
                            onClick = {
                                startActivity(
                                    Intent(this@WingsActivity, CosExperienceActivity::class.java)
                                )
                            },
                            modifier = Modifier.weight(1f),
                        )
                        PredatorBentoTile(
                            title = stringResource(R.string.wonderland_title),
                            summary = stringResource(R.string.wings_tile_wonderland_summary),
                            status = wonderlandStatus,
                            active = wallpapers > 0,
                            icon = R.drawable.materialsymbols_ic_wallpaper_rounded_filled,
                            shape = BentoShape.BottomEnd,
                            tone = BentoTone.Primary,
                            onClick = {
                                startActivity(
                                    Intent(this@WingsActivity, WonderlandActivity::class.java)
                                )
                            },
                            modifier = Modifier.weight(1f),
                        )
                    }
                }
            }

            // Section 2: 2+1 Effects & Workspace Bento Cluster
            item {
                SectionHeader(stringResource(R.string.wings_section_effects_workspace))
                Column(verticalArrangement = Arrangement.spacedBy(BentoShape.Gap)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(BentoShape.Gap),
                    ) {
                        PredatorBentoTile(
                            title = stringResource(R.string.edge_lighting_title),
                            summary = stringResource(R.string.wings_tile_edge_summary),
                            status = if (edgeOn) onLabel else offLabel,
                            active = edgeOn,
                            icon = R.drawable.materialsymbols_ic_bolt_rounded_filled,
                            shape = BentoShape.TopStart,
                            tone = BentoTone.Tertiary,
                            onClick = {
                                startActivity(
                                    Intent(this@WingsActivity, EdgeLightingActivity::class.java)
                                )
                            },
                            modifier = Modifier.weight(1f),
                        )
                        PredatorBentoTile(
                            title = stringResource(R.string.dex_title),
                            summary = stringResource(R.string.wings_tile_dex_summary),
                            status = if (dexOn) onLabel else offLabel,
                            active = dexOn,
                            icon = R.drawable.materialsymbols_ic_desktop_windows_rounded_filled,
                            shape = BentoShape.TopEnd,
                            tone = BentoTone.Secondary,
                            onClick = {
                                startActivity(Intent(this@WingsActivity, DexActivity::class.java))
                            },
                            modifier = Modifier.weight(1f),
                        )
                    }
                    PredatorBentoWideCard(
                        title = stringResource(R.string.experiments_title),
                        summary = stringResource(R.string.wings_tile_experiments_summary),
                        status = experimentsStatus,
                        active = experimentsOn > 0,
                        icon = R.drawable.materialsymbols_ic_tune_rounded_filled,
                        shape = BentoShape.BottomFull,
                        tone = BentoTone.Primary,
                        onClick = {
                            startActivity(
                                Intent(this@WingsActivity, ExperimentsActivity::class.java)
                            )
                        },
                    )
                }
            }

            // Section 3: 2x3 Quick Category Jump Bento Grid
            item {
                SectionHeader(stringResource(R.string.wings_section_categories))
                val quickItems =
                    tabs.mapIndexed { idx, tab ->
                        val groups =
                            resources.getQuantityString(
                                R.plurals.wings_section_count,
                                tab.sections.size,
                                tab.sections.size,
                            )
                        Triple(
                            stringResource(tab.label),
                            groups,
                            Pair(tab.icon, idx + 1),
                        )
                    } +
                        listOf(
                            Triple(
                                stringResource(R.string.tab_about),
                                stringResource(R.string.wings_about_quick_summary),
                                Pair(
                                    R.drawable.materialsymbols_ic_verified_rounded_filled,
                                    aboutIndex,
                                ),
                            )
                        )

                val tones =
                    listOf(
                        BentoTone.Primary,
                        BentoTone.Secondary,
                        BentoTone.Tertiary,
                        BentoTone.Primary,
                        BentoTone.Secondary,
                        BentoTone.Tertiary,
                    )

                Column(verticalArrangement = Arrangement.spacedBy(BentoShape.Gap)) {
                    val rows = quickItems.chunked(2)
                    rows.forEachIndexed { rowIdx, pair ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(BentoShape.Gap),
                        ) {
                            pair.forEachIndexed { colIdx, (title, subtitle, iconAndTarget) ->
                                val shape =
                                    when {
                                        rowIdx == 0 && colIdx == 0 -> BentoShape.TopStart
                                        rowIdx == 0 && colIdx == 1 -> BentoShape.TopEnd
                                        rowIdx == rows.lastIndex && colIdx == 0 ->
                                            BentoShape.BottomStart
                                        rowIdx == rows.lastIndex && colIdx == 1 ->
                                            BentoShape.BottomEnd
                                        else -> BentoShape.MiddleFull
                                    }
                                val tone = tones[(rowIdx * 2 + colIdx) % tones.size]
                                PredatorQuickJumpTile(
                                    title = title,
                                    subtitle = subtitle,
                                    icon = iconAndTarget.first,
                                    shape = shape,
                                    tone = tone,
                                    onClick = { onJumpTab(iconAndTarget.second) },
                                    modifier = Modifier.weight(1f),
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    @Composable
    private fun PredatorHeroBanner(activeModules: Int, onOpenAbout: () -> Unit) {
        val version = remember { readSystemProp("ro.predator.build.version", "1.0") }
        val codename = remember { readSystemProp("ro.predator.codename", "Apex").replace('_', ' ') }
        val statusLine =
            if (activeModules > 0) {
                resources.getQuantityString(
                    R.plurals.wings_hero_active_count,
                    activeModules,
                    activeModules,
                )
            } else {
                stringResource(R.string.wings_hero_idle)
            }
        val gradient =
            Brush.linearGradient(
                listOf(
                    MaterialTheme.colorScheme.primaryContainer,
                    MaterialTheme.colorScheme.tertiaryContainer.copy(alpha = 0.7f),
                )
            )

        Surface(
            onClick = onOpenAbout,
            shape = BentoShape.Standalone,
            color = MaterialTheme.colorScheme.primaryContainer,
            contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
            modifier = Modifier.fillMaxWidth().padding(top = 2.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth().background(gradient).padding(18.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Box(
                    modifier =
                        Modifier.size(50.dp)
                            .background(
                                MaterialTheme.colorScheme.primary,
                                RoundedCornerShape(15.dp),
                            ),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        painter = painterResource(R.drawable.ic_predator_emblem),
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onPrimary,
                        modifier = Modifier.size(28.dp),
                    )
                }
                Spacer(Modifier.width(14.dp))
                Column(Modifier.weight(1f)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Text(
                            text = stringResource(R.string.predator_os_name),
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                        )
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = MaterialTheme.colorScheme.primary,
                            contentColor = MaterialTheme.colorScheme.onPrimary,
                        ) {
                            Text(
                                text = "v$version · $codename",
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                    }
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = statusLine,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.85f),
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
                Spacer(Modifier.width(6.dp))
                Icon(
                    painter =
                        painterResource(R.drawable.materialsymbols_ic_chevron_right_rounded_filled),
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.65f),
                    modifier = Modifier.size(18.dp),
                )
            }
        }
    }

    private fun readSystemProp(key: String, fallback: String): String {
        return try {
            val cls = Class.forName("android.os.SystemProperties")
            val method = cls.getMethod("get", String::class.java, String::class.java)
            val value = (method.invoke(null, key, "") as? String).orEmpty()
            if (value.isNotBlank()) value else fallback
        } catch (_: Throwable) {
            fallback
        }
    }

    companion object {
        const val ACTION_MAIN = "com.predator.wings.MAIN"
        const val EXTRA_TAB = "com.predator.wings.EXTRA_TAB"
        const val EXTRA_FRAGMENT = "com.predator.wings.EXTRA_FRAGMENT"
        const val TAB_ABOUT = "about"
    }
}

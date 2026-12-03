/*
 * Copyright (C) 2026 The PredatorOS Project
 * SPDX-License-Identifier: Apache-2.0
 */

@file:OptIn(ExperimentalMaterial3ExpressiveApi::class, ExperimentalMaterial3Api::class)

package com.predator.wings.tabs

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Build
import androidx.compose.foundation.background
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.Icon
import androidx.compose.material3.ListItemDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SegmentedListItem
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.predator.wings.R
import com.predator.wings.ui.SectionHeader
import com.predator.wings.ui.SegmentedGroup
import java.io.File

private const val URL_GITHUB = "https://github.com/PredatorOS"
private const val URL_OTA = "https://github.com/PredatorOS/OTA"

private fun readProp(key: String, fallback: String = ""): String {
    return try {
        val cls = Class.forName("android.os.SystemProperties")
        val method = cls.getMethod("get", String::class.java, String::class.java)
        val value = (method.invoke(null, key, "") as? String).orEmpty()
        if (value.isNotBlank()) value else fallback
    } catch (_: Throwable) {
        fallback
    }
}

private fun readKernelVersion(): String {
    return try {
        val raw = File("/proc/version").readText().trim()
        val parts = raw.split(Regex("\\s+"))
        if (parts.size >= 3) parts[2] else System.getProperty("os.version").orEmpty()
    } catch (_: Throwable) {
        System.getProperty("os.version").orEmpty()
    }
}

private fun openUrl(context: Context, url: String) {
    runCatching {
        context.startActivity(
            Intent(Intent.ACTION_VIEW, Uri.parse(url)).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        )
    }
}

private data class PredatorBuildInfo(
    val version: String,
    val codename: String,
    val buildType: String,
    val displayVersion: String,
    val maintainer: String,
    val deviceLabel: String,
    val buildDate: String,
    val secPatch: String,
    val kernel: String,
)

@Composable
fun AboutPredatorPage(padding: PaddingValues, state: LazyListState) {
    val context = LocalContext.current
    val unknown = stringResource(R.string.about_unknown)

    val info = remember {
        val version = readProp("ro.predator.build.version", "1.0")
        val codename = readProp("ro.predator.codename", "Apex").replace('_', ' ')
        val buildType = readProp("ro.predator.build.type", readProp("ro.aospa.build.variant", "UNOFFICIAL")).uppercase()
        val displayVersion = readProp("ro.predator.display.version", "v$version-$codename-$buildType").replace('_', ' ')
        val maintainer = readProp("ro.predator.maintainer", readProp("ro.aospa.maintainer", "Community")).replace('_', ' ')
        val deviceProp = readProp("ro.predator.device", readProp("ro.aospa.device", Build.DEVICE))
        val deviceLabel = if (deviceProp.isNotBlank()) "${Build.MODEL} ($deviceProp)" else Build.MODEL
        val buildDate = readProp("ro.predator.build.date", "")
        val kernel = readKernelVersion().ifBlank { unknown }
        PredatorBuildInfo(
            version = version,
            codename = codename,
            buildType = buildType,
            displayVersion = displayVersion,
            maintainer = maintainer,
            deviceLabel = deviceLabel,
            buildDate = buildDate.ifBlank { Build.DISPLAY },
            secPatch = Build.VERSION.SECURITY_PATCH.ifBlank { unknown },
            kernel = kernel,
        )
    }

    val specRows = listOf(
        Triple(R.string.about_version_label, info.displayVersion, R.drawable.ic_predator_emblem),
        Triple(R.string.about_codename_label, info.codename, R.drawable.materialsymbols_ic_rocket_launch_rounded_filled),
        Triple(R.string.about_build_type_label, info.buildType, R.drawable.materialsymbols_ic_verified_rounded_filled),
        Triple(R.string.about_maintainer_label, info.maintainer, R.drawable.materialsymbols_ic_person_rounded_filled),
        Triple(R.string.about_device_label, info.deviceLabel, R.drawable.materialsymbols_ic_devices_rounded_filled),
        Triple(R.string.about_build_date_label, info.buildDate, R.drawable.materialsymbols_ic_tune_rounded_filled),
        Triple(R.string.about_security_patch_label, info.secPatch, R.drawable.materialsymbols_ic_verified_rounded_filled),
        Triple(R.string.about_kernel_label, info.kernel, R.drawable.materialsymbols_ic_memory_rounded_filled),
    )

    LazyColumn(
        state = state,
        contentPadding = padding,
    ) {
        item {
            Surface(
                shape = RoundedCornerShape(28.dp),
                color = MaterialTheme.colorScheme.primaryContainer,
                contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
                modifier = Modifier.fillMaxWidth().padding(top = 4.dp, bottom = 8.dp),
            ) {
                Row(
                    modifier = Modifier.padding(22.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Box(
                        modifier =
                            Modifier.size(64.dp)
                                .background(
                                    MaterialTheme.colorScheme.primary,
                                    RoundedCornerShape(20.dp),
                                ),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            painter = painterResource(R.drawable.ic_predator_emblem),
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onPrimary,
                            modifier = Modifier.size(38.dp),
                        )
                    }
                    Spacer(Modifier.width(18.dp))
                    Column(Modifier.weight(1f)) {
                        Text(
                            text = stringResource(R.string.predator_os_name),
                            style = MaterialTheme.typography.headlineSmall,
                            fontWeight = FontWeight.Bold,
                        )
                        Spacer(Modifier.height(6.dp))
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            Surface(
                                shape = RoundedCornerShape(50),
                                color = MaterialTheme.colorScheme.primary,
                                contentColor = MaterialTheme.colorScheme.onPrimary,
                            ) {
                                Text(
                                    text = "v${info.version} · ${info.codename}",
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 3.dp),
                                )
                            }
                            Text(
                                text = "Android ${Build.VERSION.RELEASE} · ${info.buildType}",
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.85f),
                            )
                        }
                        Spacer(Modifier.height(6.dp))
                        Text(
                            text = stringResource(R.string.about_hero_tagline),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.8f),
                        )
                    }
                }
            }
        }

        item {
            SectionHeader(stringResource(R.string.about_section_system))
            SegmentedGroup {
                specRows.forEachIndexed { index, (labelRes, value, iconRes) ->
                    SegmentedListItem(
                        onClick = {},
                        shapes = ListItemDefaults.segmentedShapes(index, specRows.size),
                        leadingContent = {
                            Icon(
                                painter = painterResource(iconRes),
                                contentDescription = null,
                                modifier = Modifier.size(22.dp),
                            )
                        },
                        supportingContent = { Text(value) },
                    ) {
                        Text(stringResource(labelRes))
                    }
                }
            }
        }

        item {
            SectionHeader(stringResource(R.string.about_section_links))
            SegmentedGroup {
                SegmentedListItem(
                    onClick = { openUrl(context, URL_GITHUB) },
                    shapes = ListItemDefaults.segmentedShapes(0, 2),
                    leadingContent = {
                        Icon(
                            painter = painterResource(R.drawable.ic_predator_emblem),
                            contentDescription = null,
                            modifier = Modifier.size(22.dp),
                        )
                    },
                    supportingContent = { Text(URL_GITHUB) },
                    trailingContent = {
                        Icon(
                            painter = painterResource(R.drawable.materialsymbols_ic_chevron_right_rounded_filled),
                            contentDescription = null,
                        )
                    },
                ) {
                    Text(stringResource(R.string.about_github_title))
                }
                SegmentedListItem(
                    onClick = { openUrl(context, URL_OTA) },
                    shapes = ListItemDefaults.segmentedShapes(1, 2),
                    leadingContent = {
                        Icon(
                            painter = painterResource(R.drawable.materialsymbols_ic_rocket_launch_rounded_filled),
                            contentDescription = null,
                            modifier = Modifier.size(22.dp),
                        )
                    },
                    supportingContent = { Text(URL_OTA) },
                    trailingContent = {
                        Icon(
                            painter = painterResource(R.drawable.materialsymbols_ic_chevron_right_rounded_filled),
                            contentDescription = null,
                        )
                    },
                ) {
                    Text(stringResource(R.string.about_ota_title))
                }
            }
        }
    }
}

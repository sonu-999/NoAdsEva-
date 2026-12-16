package com.example.ui.screens

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Block
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.DeleteSweep
import androidx.compose.material.icons.rounded.QueryStats
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.Timeline
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.local.DnsQueryLogEntity
import com.example.domain.model.AnalysisTimeRange
import com.example.domain.model.TrackerCategory
import com.example.ui.components.AnimatedCounterText
import com.example.ui.components.CategoryBadgePill
import com.example.ui.components.LiquidGlassSurface
import com.example.ui.components.liquidGlassBorder
import com.example.ui.theme.ExpressiveMotion
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.LocalLiquidGlassStyle
import com.example.ui.theme.LocalShieldSemanticColors
import com.example.ui.theme.ShieldSemanticColors
import com.example.ui.viewmodel.AnalysisUiState
import com.example.ui.viewmodel.CategoryStatItem
import com.example.ui.viewmodel.TimeSeriesBucket
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AnalysisScreen(
    uiState: AnalysisUiState,
    isVpnRunning: Boolean,
    onSelectTimeRange: (AnalysisTimeRange) -> Unit,
    onClearLogs: () -> Unit,
    onToggleVpn: () -> Unit,
    onAllowDomain: (String) -> Unit,
    onBlockDomain: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val semantic = LocalShieldSemanticColors.current
    val hasData = uiState.blockedCount + uiState.allowedCount > 0L

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .testTag("analysis_screen_list"),
        contentPadding = PaddingValues(horizontal = 20.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        // Header with Live Pulse Pill
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Analysis",
                        style = MaterialTheme.typography.headlineLarge,
                    )
                    Spacer(Modifier.height(2.dp))
                    LiveStatusSubtitle(isVpnRunning = isVpnRunning)
                }

                if (uiState.recentLogs.isNotEmpty()) {
                    TextButton(
                        onClick = onClearLogs,
                        modifier = Modifier.testTag("clear_analysis_logs_button"),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.DeleteSweep,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp),
                        )
                        Spacer(Modifier.width(6.dp))
                        Text("Clear")
                    }
                }
            }
        }

        // Time Range Segmented Selector
        item {
            SingleChoiceSegmentedButtonRow(
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("analysis_time_range_selector"),
            ) {
                AnalysisTimeRange.entries.forEachIndexed { idx, range ->
                    SegmentedButton(
                        selected = uiState.timeRange == range,
                        onClick = { onSelectTimeRange(range) },
                        shape = SegmentedButtonDefaults.itemShape(
                            index = idx,
                            count = AnalysisTimeRange.entries.size,
                        ),
                    ) {
                        Text(range.label)
                    }
                }
            }
        }

        // Real-Time Summary KPI Bento Row + Efficiency Gauge
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                LiquidGlassSurface(
                    shape = MaterialTheme.shapes.large,
                    tintColor = semantic.blockedContainer.copy(alpha = 0.56f),
                    accentGlowColor = semantic.blockedAccent,
                    modifier = Modifier
                        .weight(1.25f)
                        .testTag("analysis_blocked_kpi_card"),
                ) {
                    Column(modifier = Modifier.padding(18.dp)) {
                        Text(
                            text = "Blocked (${uiState.timeRange.label})",
                            style = MaterialTheme.typography.labelLarge,
                            color = semantic.blockedAccent,
                        )
                        Spacer(Modifier.height(8.dp))
                        AnimatedCounterText(
                            count = uiState.blockedCount,
                            style = MaterialTheme.typography.displayMedium,
                            color = MaterialTheme.colorScheme.onSurface,
                        )
                        Spacer(Modifier.height(4.dp))
                        Text(
                            text = "${String.format("%,d", uiState.allowedCount)} clean queries allowed",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }

                LiquidGlassSurface(
                    shape = MaterialTheme.shapes.large,
                    elevated = true,
                    accentGlowColor = MaterialTheme.colorScheme.primary,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("analysis_rate_gauge_card"),
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center,
                    ) {
                        BlockEfficiencyGauge(
                            percent = uiState.blockRatePercent,
                            accentColor = MaterialTheme.colorScheme.primary,
                            trackColor = MaterialTheme.colorScheme.surfaceContainerHighest,
                        )
                        Spacer(Modifier.height(6.dp))
                        Text(
                            text = "Block Rate",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
            }
        }

        if (!hasData) {
            item {
                AnalysisEmptyStateCard(
                    isVpnRunning = isVpnRunning,
                    onToggleVpn = onToggleVpn,
                )
            }
        } else {
            // Blocking Activity Over Time Chart
            item {
                BlockingActivityChartCard(
                    buckets = uiState.seriesBuckets,
                    blockedColor = semantic.blockedAccent,
                    allowedColor = semantic.allowedAccent,
                )
            }

            // Category Breakdown
            if (uiState.categoryStats.isNotEmpty()) {
                item {
                    CategoryBreakdownCard(
                        stats = uiState.categoryStats,
                        semantic = semantic,
                    )
                }
            }

            // Top Blocked Domains
            if (uiState.topBlockedDomains.isNotEmpty()) {
                item {
                    LiquidGlassSurface(
                        shape = MaterialTheme.shapes.large,
                        elevated = false,
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Column(
                            modifier = Modifier.padding(18.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            Text(
                                text = "Top Blocked Trackers & Ads",
                                style = MaterialTheme.typography.titleMedium,
                            )
                            uiState.topBlockedDomains.forEach { item ->
                                val catColor = categoryAccentColor(item.category, semantic)
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = item.domain,
                                            style = MaterialTheme.typography.bodyMedium.copy(
                                                fontFamily = JetBrainsMonoFontFamily,
                                            ),
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis,
                                        )
                                        Text(
                                            text = item.category.displayName,
                                            style = MaterialTheme.typography.bodySmall,
                                            color = catColor,
                                        )
                                    }
                                    Spacer(Modifier.width(8.dp))
                                    CategoryBadgePill(
                                        label = "${item.count} hits",
                                        containerColor = catColor.copy(alpha = 0.14f),
                                        contentColor = catColor,
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Real-Time DNS Stream Header
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = "Live Query Feed",
                        style = MaterialTheme.typography.titleMedium,
                    )
                    Text(
                        text = "Latest ${uiState.recentLogs.size}",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }

            items(uiState.recentLogs, key = { it.id }) { log ->
                DnsQueryLogRow(
                    log = log,
                    semantic = semantic,
                    onAllowDomain = { onAllowDomain(log.domain) },
                    onBlockDomain = { onBlockDomain(log.domain) },
                )
            }
        }

        item { Spacer(Modifier.height(12.dp)) }
    }
}

@Composable
private fun LiveStatusSubtitle(isVpnRunning: Boolean) {
    val glassStyle = LocalLiquidGlassStyle.current
    val alpha = if (glassStyle.reducedMotion) {
        0.85f
    } else {
        val infiniteTransition = rememberInfiniteTransition(label = "live_dot")
        infiniteTransition.animateFloat(
            initialValue = 0.35f,
            targetValue = 1f,
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = 900),
                repeatMode = RepeatMode.Reverse,
            ),
            label = "dot_alpha",
        ).value
    }
    val semantic = LocalShieldSemanticColors.current
    val dotColor by animateColorAsState(
        targetValue = if (isVpnRunning) semantic.protectedAccent else MaterialTheme.colorScheme.outline,
        label = "dot_color",
    )

    Row(verticalAlignment = Alignment.CenterVertically) {
        Canvas(modifier = Modifier.size(9.dp)) {
            drawCircle(
                color = dotColor.copy(alpha = if (isVpnRunning) alpha else 0.7f),
                radius = size.minDimension / 2f,
            )
        }
        Spacer(Modifier.width(8.dp))
        Text(
            text = if (isVpnRunning) {
                "Real-time DNS telemetry active"
            } else {
                "Showing recorded query telemetry"
            },
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

@Composable
private fun BlockEfficiencyGauge(
    percent: Float,
    accentColor: Color,
    trackColor: Color,
) {
    val animatedSweep by animateFloatAsState(
        targetValue = (percent.coerceIn(0f, 100f) / 100f) * 260f,
        animationSpec = ExpressiveMotion.spatialSlow(),
        label = "gauge_sweep",
    )

    Box(
        contentAlignment = Alignment.Center,
        modifier = Modifier.size(84.dp),
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val stroke = 9.dp.toPx()
            val inset = stroke / 2f
            val arcSize = Size(size.width - stroke, size.height - stroke)
            drawArc(
                color = trackColor,
                startAngle = 140f,
                sweepAngle = 260f,
                useCenter = false,
                topLeft = Offset(inset, inset),
                size = arcSize,
                style = Stroke(width = stroke, cap = StrokeCap.Round),
            )
            drawArc(
                color = accentColor,
                startAngle = 140f,
                sweepAngle = animatedSweep,
                useCenter = false,
                topLeft = Offset(inset, inset),
                size = arcSize,
                style = Stroke(width = stroke, cap = StrokeCap.Round),
            )
        }
        Text(
            text = "${percent.toInt()}%",
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Bold,
        )
    }
}

@Composable
private fun BlockingActivityChartCard(
    buckets: List<TimeSeriesBucket>,
    blockedColor: Color,
    allowedColor: Color,
) {
    var selectedIdx by remember(buckets.size) { mutableIntStateOf(-1) }
    val animProgress by animateFloatAsState(
        targetValue = 1f,
        animationSpec = ExpressiveMotion.spatialSlow(),
        label = "chart_grow",
    )

    LiquidGlassSurface(
        shape = MaterialTheme.shapes.large,
        elevated = false,
        accentGlowColor = blockedColor.copy(alpha = 0.35f),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("blocking_activity_chart_card"),
    ) {
        Column(modifier = Modifier.padding(18.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Rounded.Timeline,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                    )
                    Spacer(Modifier.width(8.dp))
                    Text(
                        text = "Blocking Activity",
                        style = MaterialTheme.typography.titleMedium,
                    )
                }

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    ChartLegendDot(label = "Blocked", color = blockedColor)
                    ChartLegendDot(label = "Allowed", color = allowedColor)
                }
            }

            if (selectedIdx in buckets.indices) {
                val b = buckets[selectedIdx]
                Spacer(Modifier.height(8.dp))
                Surface(
                    shape = CircleShape,
                    color = MaterialTheme.colorScheme.secondaryContainer,
                ) {
                    Text(
                        text = "${b.label}: ${b.blockedCount} blocked • ${b.allowedCount} allowed",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSecondaryContainer,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp),
                    )
                }
            } else {
                Spacer(Modifier.height(4.dp))
                Text(
                    text = "Tap any column to inspect bucket breakdown",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }

            Spacer(Modifier.height(16.dp))

            val gridColor = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f)
            val maxValue = remember(buckets) {
                buckets.maxOfOrNull { maxOf(it.blockedCount, it.allowedCount) }?.coerceAtLeast(1) ?: 1
            }

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(168.dp)
                    .pointerInput(buckets) {
                        detectTapGestures { tap ->
                            if (buckets.isNotEmpty()) {
                                val slotW = size.width.toFloat() / buckets.size
                                val tapped = (tap.x / slotW).toInt().coerceIn(0, buckets.lastIndex)
                                selectedIdx = if (selectedIdx == tapped) -1 else tapped
                            }
                        }
                    },
            ) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    if (buckets.isEmpty()) return@Canvas
                    val chartH = size.height
                    val slotW = size.width / buckets.size

                    // Subtle horizontal guidelines
                    for (line in 0..3) {
                        val y = chartH * (line / 3f)
                        drawLine(
                            color = gridColor,
                            start = Offset(0f, y),
                            end = Offset(size.width, y),
                            strokeWidth = 1.dp.toPx(),
                        )
                    }

                    val curvePoints = ArrayList<Offset>(buckets.size)
                    val barW = (slotW * 0.28f).coerceIn(8.dp.toPx(), 18.dp.toPx())
                    val gap = 3.dp.toPx()

                    buckets.forEachIndexed { index, bucket ->
                        val centerX = slotW * index + slotW / 2f
                        val isSelected = selectedIdx == index

                        if (isSelected) {
                            drawRoundRect(
                                color = blockedColor.copy(alpha = 0.09f),
                                topLeft = Offset(slotW * index + 4.dp.toPx(), 0f),
                                size = Size(slotW - 8.dp.toPx(), chartH),
                                cornerRadius = CornerRadius(12.dp.toPx()),
                            )
                        }

                        val blockedH = (bucket.blockedCount.toFloat() / maxValue) * (chartH - 12.dp.toPx()) * animProgress
                        val allowedH = (bucket.allowedCount.toFloat() / maxValue) * (chartH - 12.dp.toPx()) * animProgress

                        // Allowed bar (right)
                        if (allowedH > 0f) {
                            drawRoundRect(
                                color = allowedColor.copy(alpha = if (isSelected || selectedIdx == -1) 0.72f else 0.35f),
                                topLeft = Offset(centerX + gap / 2f, chartH - allowedH),
                                size = Size(barW, allowedH),
                                cornerRadius = CornerRadius(6.dp.toPx()),
                            )
                        }

                        // Blocked bar (left)
                        val bHeight = blockedH.coerceAtLeast(if (bucket.blockedCount > 0) 4.dp.toPx() else 0f)
                        if (bHeight > 0f) {
                            drawRoundRect(
                                brush = Brush.verticalGradient(
                                    colors = listOf(
                                        blockedColor,
                                        blockedColor.copy(alpha = 0.65f),
                                    ),
                                    startY = chartH - bHeight,
                                    endY = chartH,
                                ),
                                topLeft = Offset(centerX - barW - gap / 2f, chartH - bHeight),
                                size = Size(barW, bHeight),
                                cornerRadius = CornerRadius(6.dp.toPx()),
                            )
                        }
                        curvePoints.add(Offset(centerX - barW / 2f - gap / 2f, chartH - bHeight))
                    }

                    // Smooth trend line overlay across blocked peaks
                    if (curvePoints.size >= 2) {
                        val linePath = Path().apply {
                            moveTo(curvePoints[0].x, curvePoints[0].y)
                            for (i in 1 until curvePoints.size) {
                                val prev = curvePoints[i - 1]
                                val curr = curvePoints[i]
                                val midX = (prev.x + curr.x) / 2f
                                cubicTo(midX, prev.y, midX, curr.y, curr.x, curr.y)
                            }
                        }
                        drawPath(
                            path = linePath,
                            color = blockedColor.copy(alpha = 0.85f),
                            style = Stroke(width = 2.5.dp.toPx(), cap = StrokeCap.Round),
                        )
                    }
                }
            }

            Spacer(Modifier.height(8.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                buckets.forEach { bucket ->
                    Text(
                        text = bucket.label,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
        }
    }
}

@Composable
private fun ChartLegendDot(label: String, color: Color) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Canvas(modifier = Modifier.size(8.dp)) {
            drawCircle(color = color)
        }
        Spacer(Modifier.width(4.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

@Composable
private fun CategoryBreakdownCard(
    stats: List<CategoryStatItem>,
    semantic: ShieldSemanticColors,
) {
    LiquidGlassSurface(
        shape = MaterialTheme.shapes.large,
        elevated = false,
        modifier = Modifier
            .fillMaxWidth()
            .testTag("category_breakdown_card"),
    ) {
        Column(
            modifier = Modifier.padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Text(
                text = "Blocked by Category",
                style = MaterialTheme.typography.titleMedium,
            )

            stats.forEach { item ->
                val accent = categoryAccentColor(item.category, semantic)
                val animatedFraction by animateFloatAsState(
                    targetValue = item.fraction.coerceIn(0.04f, 1f),
                    animationSpec = ExpressiveMotion.spatialSlow(),
                    label = "cat_bar_${item.category.name}",
                )
                val pct = (item.fraction * 100f).toInt().coerceAtLeast(1)

                Column(verticalArrangement = Arrangement.spacedBy(5.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            text = item.category.displayName,
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.Medium,
                        )
                        Text(
                            text = "${item.count} ($pct%)",
                            style = MaterialTheme.typography.labelSmall,
                            color = accent,
                        )
                    }

                    Surface(
                        shape = CircleShape,
                        color = MaterialTheme.colorScheme.surfaceContainerHighest,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(10.dp),
                    ) {
                        Box(modifier = Modifier.fillMaxSize()) {
                            Surface(
                                shape = CircleShape,
                                color = accent,
                                modifier = Modifier
                                    .fillMaxWidth(animatedFraction)
                                    .height(10.dp),
                            ) {}
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun DnsQueryLogRow(
    log: DnsQueryLogEntity,
    semantic: ShieldSemanticColors,
    onAllowDomain: () -> Unit,
    onBlockDomain: () -> Unit,
) {
    val isBlocked = log.action == "BLOCKED"
    val category = TrackerCategory.fromString(log.category)
    val accent = if (isBlocked) categoryAccentColor(category, semantic) else semantic.protectedAccent
    val timeFormat = remember { SimpleDateFormat("HH:mm:ss", Locale.getDefault()) }

    Surface(
        shape = MaterialTheme.shapes.medium,
        color = MaterialTheme.colorScheme.surfaceContainerLow,
        modifier = Modifier
            .fillMaxWidth()
            .clip(MaterialTheme.shapes.medium)
            .liquidGlassBorder(MaterialTheme.shapes.medium)
            .clickable { if (isBlocked) onAllowDomain() else onBlockDomain() },
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(
                imageVector = if (isBlocked) Icons.Rounded.Block else Icons.Rounded.CheckCircle,
                contentDescription = log.action,
                tint = accent,
                modifier = Modifier.size(20.dp),
            )
            Spacer(Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = log.domain,
                    style = MaterialTheme.typography.bodyMedium.copy(
                        fontFamily = JetBrainsMonoFontFamily,
                    ),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = "${log.sourceName} • ${timeFormat.format(Date(log.timestamp))} • ${log.latencyMs}ms",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            Spacer(Modifier.width(8.dp))
            CategoryBadgePill(
                label = if (isBlocked) category.shortLabel else "Clean",
                containerColor = accent.copy(alpha = 0.14f),
                contentColor = accent,
            )
        }
    }
}

@Composable
private fun AnalysisEmptyStateCard(
    isVpnRunning: Boolean,
    onToggleVpn: () -> Unit,
) {
    LiquidGlassSurface(
        shape = MaterialTheme.shapes.extraLarge,
        elevated = true,
        accentGlowColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.35f),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("analysis_empty_state"),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 24.dp, vertical = 32.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Surface(
                shape = CircleShape,
                color = MaterialTheme.colorScheme.primaryContainer,
                modifier = Modifier.size(64.dp),
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = Icons.Rounded.QueryStats,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onPrimaryContainer,
                        modifier = Modifier.size(32.dp),
                    )
                }
            }
            Spacer(Modifier.height(16.dp))
            Text(
                text = "Waiting for DNS Traffic",
                style = MaterialTheme.typography.headlineSmall,
            )
            Spacer(Modifier.height(6.dp))
            Text(
                text = if (isVpnRunning) {
                    "NoAdseva is actively listening. Browse the web or use other apps to see real-time ad & tracker charts populate here."
                } else {
                    "Enable the NoAdseva DNS tunnel or inspect a domain on the Shield tab to start recording real-time blocking analytics."
                },
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            if (!isVpnRunning) {
                Spacer(Modifier.height(18.dp))
                Button(
                    onClick = onToggleVpn,
                    shape = CircleShape,
                    modifier = Modifier.height(48.dp),
                ) {
                    Icon(Icons.Rounded.Shield, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(8.dp))
                    Text("Enable DNS Protection")
                }
            }
        }
    }
}

private fun categoryAccentColor(
    category: TrackerCategory,
    semantic: ShieldSemanticColors,
): Color = when (category) {
    TrackerCategory.ADVERTISING -> semantic.blockedAccent
    TrackerCategory.ANALYTICS_TRACKER -> semantic.trackerAccent
    TrackerCategory.SOCIAL_TRACKER -> semantic.socialAccent
    TrackerCategory.OEM_TELEMETRY -> semantic.telemetryAccent
    TrackerCategory.MALWARE_PHISHING -> semantic.malwareAccent
    TrackerCategory.CUSTOM_BLOCK -> semantic.blockedAccent
    TrackerCategory.ALLOWED -> semantic.allowedAccent
}

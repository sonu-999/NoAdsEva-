package com.example.ui.screens

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AddModerator
import androidx.compose.material.icons.rounded.Block
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Dns
import androidx.compose.material.icons.rounded.GppGood
import androidx.compose.material.icons.rounded.GppMaybe
import androidx.compose.material.icons.rounded.Insights
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.PowerSettingsNew
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Security
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.Sync
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material.icons.rounded.VerifiedUser
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.preferences.ShieldSettings
import com.example.domain.engine.DomainEvaluation
import com.example.domain.model.SurfaceMode
import com.example.domain.model.ThemeModePreference
import com.example.domain.model.UpstreamDnsProvider
import com.example.ui.components.AnimatedCounterText
import com.example.ui.components.CategoryBadgePill
import com.example.ui.components.ExpressiveInteractiveCard
import com.example.ui.components.ExpressiveLoadingIndicator
import com.example.ui.components.ExpressiveSplitButton
import com.example.ui.components.LiquidGlassSurface
import com.example.ui.components.SplitActionOption
import com.example.ui.components.liquidGlassBorder
import com.example.ui.theme.ExpressiveMotion
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.LocalLiquidGlassStyle
import com.example.ui.theme.LocalShieldSemanticColors
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ShieldScreen(
    isVpnRunning: Boolean,
    totalBlocked: Long,
    totalAllowed: Long,
    activeRuleCount: Int,
    enabledSourcesCount: Int,
    isSyncing: Boolean,
    vpnError: String?,
    settings: ShieldSettings,
    domainCheckResult: DomainEvaluation?,
    onToggleVpn: () -> Unit,
    onSyncLists: () -> Unit,
    onReloadEngine: () -> Unit,
    onInspectDomain: (String) -> Unit,
    onAddRule: (domain: String, ruleType: String) -> Unit,
    onNavigateToAnalysis: () -> Unit,
    onNavigateToFilters: () -> Unit,
    onNavigateToThemeStudio: () -> Unit,
    onSetDynamicColor: (Boolean) -> Unit,
    onSetThemeMode: (ThemeModePreference) -> Unit,
    onSetSurfaceMode: (SurfaceMode) -> Unit,
    onSetUpstreamDns: (UpstreamDnsProvider) -> Unit,
    onSetZeroIpResponse: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
) {
    var domainInput by rememberSaveable { mutableStateOf("") }
    var showAppearanceSheet by rememberSaveable { mutableStateOf(false) }
    val focusManager = LocalFocusManager.current
    val semantic = LocalShieldSemanticColors.current
    val glassStyle = LocalLiquidGlassStyle.current

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 20.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        // Expressive Top Header
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Image(
                            painter = painterResource(id = R.drawable.ic_shield_launcher_fg_1796394129163),
                            contentDescription = "NoAdseva app icon",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .size(34.dp)
                                .clip(RoundedCornerShape(10.dp)),
                        )
                        Spacer(Modifier.width(10.dp))
                        Text(
                            text = "NoAdseva",
                            style = MaterialTheme.typography.headlineLarge,
                            color = MaterialTheme.colorScheme.onSurface,
                        )
                        Spacer(Modifier.width(8.dp))
                        Surface(
                            shape = CircleShape,
                            color = MaterialTheme.colorScheme.secondaryContainer,
                        ) {
                            Text(
                                text = "AdAway",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSecondaryContainer,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                            )
                        }
                    }
                    Spacer(Modifier.height(2.dp))
                    Text(
                        text = if (isVpnRunning) {
                            "Local DNS tunnel active • ${settings.upstreamDns.label}"
                        } else {
                            "Tap shield to activate device-wide DNS protection"
                        },
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }

                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    LiquidGlassSurface(
                        shape = CircleShape,
                        elevated = true,
                        accentGlowColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.25f),
                        contentAlignment = Alignment.Center,
                        modifier = Modifier.size(48.dp),
                    ) {
                        FilledTonalIconButton(
                            onClick = onNavigateToThemeStudio,
                            modifier = Modifier
                                .size(48.dp)
                                .testTag("theme_studio_button"),
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Palette,
                                contentDescription = "Open Theme & Glass Studio",
                            )
                        }
                    }

                    LiquidGlassSurface(
                        shape = CircleShape,
                        elevated = true,
                        contentAlignment = Alignment.Center,
                        modifier = Modifier.size(48.dp),
                    ) {
                        FilledTonalIconButton(
                            onClick = { showAppearanceSheet = true },
                            modifier = Modifier
                                .size(48.dp)
                                .testTag("appearance_settings_button"),
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Tune,
                                contentDescription = "Theme and DNS settings",
                            )
                        }
                    }
                }
            }
        }

        // VPN Error banner if permission denied
        if (vpnError != null) {
            item {
                Surface(
                    shape = MaterialTheme.shapes.medium,
                    color = MaterialTheme.colorScheme.errorContainer,
                    contentColor = MaterialTheme.colorScheme.onErrorContainer,
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Row(
                        modifier = Modifier.padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Icon(Icons.Rounded.GppMaybe, contentDescription = null)
                        Spacer(Modifier.width(12.dp))
                        Text(text = vpnError, style = MaterialTheme.typography.bodyMedium)
                    }
                }
            }
        }

        // Hero Protection Card with Morphing Animated Shield Orb
        item {
            HeroShieldCard(
                isVpnRunning = isVpnRunning,
                activeRuleCount = activeRuleCount,
                enabledSourcesCount = enabledSourcesCount,
                isSyncing = isSyncing,
                onToggleVpn = onToggleVpn,
                onSyncLists = onSyncLists,
                onReloadEngine = onReloadEngine,
                onOpenSettings = { showAppearanceSheet = true },
            )
        }

        // Real-Time Metrics Bento Row
        item {
            val totalQueries = totalBlocked + totalAllowed
            val blockPct = if (totalQueries > 0) {
                ((totalBlocked.toFloat() / totalQueries.toFloat()) * 100f).toInt()
            } else {
                0
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                ExpressiveInteractiveCard(
                    onClick = onNavigateToAnalysis,
                    containerColor = semantic.blockedContainer.copy(alpha = 0.58f),
                    contentColor = MaterialTheme.colorScheme.onSurface,
                    accentGlowColor = semantic.blockedAccent,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("shield_blocked_summary_card"),
                ) {
                    Column(modifier = Modifier.padding(18.dp)) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween,
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Block,
                                contentDescription = null,
                                tint = semantic.blockedAccent,
                                modifier = Modifier.size(22.dp),
                            )
                            Text(
                                text = "$blockPct% rate",
                                style = MaterialTheme.typography.labelSmall,
                                color = semantic.blockedAccent,
                            )
                        }
                        Spacer(Modifier.height(12.dp))
                        AnimatedCounterText(
                            count = totalBlocked,
                            style = MaterialTheme.typography.displaySmall,
                            color = MaterialTheme.colorScheme.onSurface,
                        )
                        Spacer(Modifier.height(2.dp))
                        Text(
                            text = "Ads & trackers blocked",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }

                ExpressiveInteractiveCard(
                    onClick = onNavigateToFilters,
                    containerColor = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.62f),
                    contentColor = MaterialTheme.colorScheme.onSecondaryContainer,
                    accentGlowColor = MaterialTheme.colorScheme.secondary,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("shield_rules_summary_card"),
                ) {
                    Column(modifier = Modifier.padding(18.dp)) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween,
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Security,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(22.dp),
                            )
                            Text(
                                text = "$enabledSourcesCount lists",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.primary,
                            )
                        }
                        Spacer(Modifier.height(12.dp))
                        AnimatedCounterText(
                            count = activeRuleCount.toLong(),
                            style = MaterialTheme.typography.displaySmall,
                            color = MaterialTheme.colorScheme.onSecondaryContainer,
                        )
                        Spacer(Modifier.height(2.dp))
                        Text(
                            text = "Active AdAway rules",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSecondaryContainer.copy(alpha = 0.8f),
                        )
                    }
                }
            }
        }

        // Open Analysis CTA Card
        item {
            ExpressiveInteractiveCard(
                onClick = onNavigateToAnalysis,
                containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("open_analysis_cta_card"),
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 18.dp, vertical = 16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = MaterialTheme.colorScheme.primaryContainer,
                        modifier = Modifier.size(44.dp),
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Rounded.Insights,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onPrimaryContainer,
                            )
                        }
                    }
                    Spacer(Modifier.width(14.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Real-Time Traffic Analysis",
                            style = MaterialTheme.typography.titleMedium,
                        )
                        Text(
                            text = "View timeline charts, tracker categories & live queries",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
            }
        }

        // Interactive Domain Inspector (Live Engine Verification)
        item {
            LiquidGlassSurface(
                shape = MaterialTheme.shapes.large,
                elevated = false,
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(modifier = Modifier.padding(20.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Rounded.Dns,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                        )
                        Spacer(Modifier.width(10.dp))
                        Column {
                            Text(
                                text = "Live Domain Inspector",
                                style = MaterialTheme.typography.titleMedium,
                            )
                            Text(
                                text = "Test any host against the expanded AdAway filter engine",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    }

                    Spacer(Modifier.height(14.dp))

                    OutlinedTextField(
                        value = domainInput,
                        onValueChange = { domainInput = it },
                        placeholder = { Text("e.g. googleads.g.doubleclick.net") },
                        singleLine = true,
                        shape = RoundedCornerShape(20.dp),
                        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                        keyboardActions = KeyboardActions(
                            onSearch = {
                                if (domainInput.isNotBlank()) {
                                    onInspectDomain(domainInput)
                                    focusManager.clearFocus()
                                }
                            },
                        ),
                        trailingIcon = {
                            FilledTonalIconButton(
                                onClick = {
                                    if (domainInput.isNotBlank()) {
                                        onInspectDomain(domainInput)
                                        focusManager.clearFocus()
                                    }
                                },
                                modifier = Modifier.testTag("inspect_domain_button"),
                            ) {
                                Icon(Icons.Rounded.Search, contentDescription = "Inspect domain")
                            }
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("inspect_domain_input"),
                    )

                    Spacer(Modifier.height(10.dp))

                    // Quick domain test chips
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        listOf(
                            "ads.doubleclick.net",
                            "analytics.tiktok.com",
                            "wikipedia.org",
                        ).forEach { sample ->
                            Surface(
                                onClick = {
                                    domainInput = sample
                                    onInspectDomain(sample)
                                    focusManager.clearFocus()
                                },
                                shape = CircleShape,
                                color = MaterialTheme.colorScheme.surfaceContainerHighest,
                            ) {
                                Text(
                                    text = sample,
                                    style = MaterialTheme.typography.labelSmall,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                )
                            }
                        }
                    }

                    AnimatedVisibility(
                        visible = domainCheckResult != null,
                        enter = expandVertically(ExpressiveMotion.spatialDefault()) + fadeIn(),
                        exit = shrinkVertically(ExpressiveMotion.spatialDefault()) + fadeOut(),
                    ) {
                        domainCheckResult?.let { result ->
                            Spacer(Modifier.height(14.dp))
                            DomainEvaluationBanner(
                                evaluation = result,
                                onAddRule = { ruleType ->
                                    onAddRule(result.domain, ruleType)
                                    onInspectDomain(result.domain)
                                },
                            )
                        }
                    }
                }
            }
        }

        item { Spacer(Modifier.height(12.dp)) }
    }

    if (showAppearanceSheet) {
        val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
        ModalBottomSheet(
            onDismissRequest = { showAppearanceSheet = false },
            sheetState = sheetState,
            shape = MaterialTheme.shapes.extraLarge,
            containerColor = if (glassStyle.isAmoled) {
                Color(0xFF0A0B10)
            } else {
                MaterialTheme.colorScheme.surfaceContainerHigh
            },
        ) {
            AppearanceAndDnsSheetContent(
                settings = settings,
                onOpenThemeStudio = {
                    showAppearanceSheet = false
                    onNavigateToThemeStudio()
                },
                onSetDynamicColor = onSetDynamicColor,
                onSetThemeMode = onSetThemeMode,
                onSetSurfaceMode = onSetSurfaceMode,
                onSetUpstreamDns = onSetUpstreamDns,
                onSetZeroIpResponse = onSetZeroIpResponse,
            )
        }
    }
}

@Composable
private fun HeroShieldCard(
    isVpnRunning: Boolean,
    activeRuleCount: Int,
    enabledSourcesCount: Int,
    isSyncing: Boolean,
    onToggleVpn: () -> Unit,
    onSyncLists: () -> Unit,
    onReloadEngine: () -> Unit,
    onOpenSettings: () -> Unit,
) {
    val glassStyle = LocalLiquidGlassStyle.current
    val containerColor by animateColorAsState(
        targetValue = if (isVpnRunning) {
            MaterialTheme.colorScheme.primaryContainer.copy(alpha = if (glassStyle.isAmoled) 0.58f else 0.72f)
        } else {
            glassStyle.glassFillElevated
        },
        animationSpec = if (glassStyle.reducedMotion) tween(0) else ExpressiveMotion.effectsDefault(),
        label = "hero_container_color",
    )
    val contentColor by animateColorAsState(
        targetValue = if (isVpnRunning) {
            MaterialTheme.colorScheme.onPrimaryContainer
        } else {
            MaterialTheme.colorScheme.onSurface
        },
        animationSpec = if (glassStyle.reducedMotion) tween(0) else ExpressiveMotion.effectsDefault(),
        label = "hero_content_color",
    )

    val cornerRadius by animateDpAsState(
        targetValue = if (isVpnRunning) 36.dp else 28.dp,
        animationSpec = if (glassStyle.reducedMotion) tween(0) else ExpressiveMotion.spatialDefault(),
        label = "hero_corner_morph",
    )

    LiquidGlassSurface(
        shape = RoundedCornerShape(cornerRadius),
        tintColor = containerColor,
        contentColor = contentColor,
        accentGlowColor = if (isVpnRunning) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.secondary.copy(alpha = 0.45f),
        elevated = true,
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 22.dp, vertical = 24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            // Animated Concentric Pulsing Shield Button
            ExpressiveShieldOrb(
                isProtected = isVpnRunning,
                onClick = onToggleVpn,
            )

            Spacer(Modifier.height(18.dp))

            AnimatedContent(
                targetState = isVpnRunning,
                transitionSpec = {
                    fadeIn(tween(220)) togetherWith fadeOut(tween(160))
                },
                label = "shield_status_title",
            ) { running ->
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = if (running) "Protection Active" else "Protection Paused",
                        style = MaterialTheme.typography.headlineMedium,
                        fontWeight = FontWeight.Bold,
                    )
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = if (running) {
                            "Blocking ads & trackers across $enabledSourcesCount lists"
                        } else {
                            "Tap the shield orb to route DNS through AdAway filters"
                        },
                        style = MaterialTheme.typography.bodyMedium,
                        color = contentColor.copy(alpha = 0.78f),
                    )
                }
            }

            Spacer(Modifier.height(20.dp))

            // Primary action + Expressive Split Button
            if (isSyncing) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center,
                    modifier = Modifier.padding(vertical = 4.dp),
                ) {
                    ExpressiveLoadingIndicator(size = 40.dp)
                    Spacer(Modifier.width(12.dp))
                    Text(
                        text = "Syncing AdAway & GitHub lists...",
                        style = MaterialTheme.typography.labelLarge,
                    )
                }
            } else {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Button(
                        onClick = onToggleVpn,
                        shape = CircleShape,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (isVpnRunning) {
                                MaterialTheme.colorScheme.surface
                            } else {
                                MaterialTheme.colorScheme.primary
                            },
                            contentColor = if (isVpnRunning) {
                                MaterialTheme.colorScheme.onSurface
                            } else {
                                MaterialTheme.colorScheme.onPrimary
                            },
                        ),
                        modifier = Modifier
                            .height(48.dp)
                            .testTag("toggle_vpn_button"),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.PowerSettingsNew,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp),
                        )
                        Spacer(Modifier.width(8.dp))
                        Text(
                            text = if (isVpnRunning) "Pause" else "Enable Shield",
                            style = MaterialTheme.typography.labelLarge,
                        )
                    }

                    ExpressiveSplitButton(
                        primaryLabel = "Sync Lists",
                        primaryIcon = Icons.Rounded.Sync,
                        onPrimaryClick = onSyncLists,
                        testTagPrefix = "sync_lists_split",
                        options = listOf(
                            SplitActionOption(
                                label = "Reload Filter Engine (${String.format("%,d", activeRuleCount)})",
                                icon = Icons.Rounded.Refresh,
                                onClick = onReloadEngine,
                            ),
                            SplitActionOption(
                                label = "DNS & Theme Options",
                                icon = Icons.Rounded.Tune,
                                onClick = onOpenSettings,
                            ),
                        ),
                    )
                }
            }
        }
    }
}

@Composable
private fun ExpressiveShieldOrb(
    isProtected: Boolean,
    onClick: () -> Unit,
) {
    val glassStyle = LocalLiquidGlassStyle.current
    val interactionSource = remember { MutableInteractionSource() }
    val pressed by interactionSource.collectIsPressedAsState()
    val pressScale by animateFloatAsState(
        targetValue = if (pressed && !glassStyle.reducedMotion) 0.92f else 1f,
        animationSpec = if (glassStyle.reducedMotion) tween(0) else ExpressiveMotion.spatialFast(),
        label = "orb_press",
    )

    val pulse: Float
    val rotation: Float
    if (glassStyle.reducedMotion) {
        pulse = 0.25f
        rotation = 0f
    } else {
        val infiniteTransition = rememberInfiniteTransition(label = "orb_pulse")
        pulse = infiniteTransition.animateFloat(
            initialValue = 0f,
            targetValue = 1f,
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = 2400, easing = LinearEasing),
                repeatMode = RepeatMode.Restart,
            ),
            label = "pulse_ring",
        ).value
        rotation = infiniteTransition.animateFloat(
            initialValue = 0f,
            targetValue = 360f,
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = 14000, easing = LinearEasing),
                repeatMode = RepeatMode.Restart,
            ),
            label = "scallop_rot",
        ).value
    }

    val orbColor by animateColorAsState(
        targetValue = if (isProtected) {
            MaterialTheme.colorScheme.primary
        } else {
            MaterialTheme.colorScheme.surfaceContainerHighest
        },
        animationSpec = ExpressiveMotion.effectsDefault(),
        label = "orb_bg",
    )
    val orbContentColor by animateColorAsState(
        targetValue = if (isProtected) {
            MaterialTheme.colorScheme.onPrimary
        } else {
            MaterialTheme.colorScheme.onSurfaceVariant
        },
        animationSpec = ExpressiveMotion.effectsDefault(),
        label = "orb_fg",
    )
    val ringColor = MaterialTheme.colorScheme.primary

    Box(
        contentAlignment = Alignment.Center,
        modifier = Modifier
            .size(164.dp)
            .scale(pressScale)
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                onClick = onClick,
            )
            .testTag("shield_orb_toggle"),
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val center = Offset(size.width / 2f, size.height / 2f)
            val maxR = size.minDimension / 2f

            if (isProtected) {
                // Expanding breathing wave
                val waveRadius = maxR * (0.64f + 0.34f * pulse)
                val waveAlpha = (1f - pulse) * 0.32f
                drawCircle(
                    color = ringColor.copy(alpha = waveAlpha),
                    radius = waveRadius,
                    center = center,
                    style = Stroke(width = 3.dp.toPx()),
                )

                // Expressive rotating scalloped halo
                val path = Path()
                val lobes = 10
                val steps = 100
                val baseR = maxR * 0.72f
                val amp = maxR * 0.045f
                val rotRad = rotation * (PI / 180.0)
                for (i in 0..steps) {
                    val theta = (i.toDouble() / steps) * 2.0 * PI
                    val r = baseR + amp * cos(lobes * theta).toFloat()
                    val x = center.x + r * cos(theta + rotRad).toFloat()
                    val y = center.y + r * sin(theta + rotRad).toFloat()
                    if (i == 0) path.moveTo(x, y) else path.lineTo(x, y)
                }
                path.close()
                drawPath(
                    path = path,
                    brush = Brush.radialGradient(
                        colors = listOf(
                            ringColor.copy(alpha = 0.24f),
                            ringColor.copy(alpha = 0.06f),
                        ),
                        center = center,
                        radius = baseR + amp,
                    ),
                )
            } else {
                drawCircle(
                    color = ringColor.copy(alpha = 0.14f),
                    radius = maxR * 0.72f,
                    center = center,
                    style = Stroke(width = 2.dp.toPx()),
                )
            }
        }

        Surface(
            shape = CircleShape,
            color = orbColor,
            contentColor = orbContentColor,
            shadowElevation = if (isProtected) 8.dp else 2.dp,
            modifier = Modifier.size(96.dp),
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(
                    imageVector = if (isProtected) Icons.Rounded.VerifiedUser else Icons.Rounded.Shield,
                    contentDescription = if (isProtected) "Pause VPN shield" else "Start VPN shield",
                    modifier = Modifier.size(46.dp),
                )
            }
        }
    }
}

@Composable
private fun DomainEvaluationBanner(
    evaluation: DomainEvaluation,
    onAddRule: (String) -> Unit,
) {
    val semantic = LocalShieldSemanticColors.current
    val bgColor = if (evaluation.isBlocked) {
        semantic.blockedContainer
    } else {
        semantic.protectedContainer
    }
    val accent = if (evaluation.isBlocked) {
        semantic.blockedAccent
    } else {
        semantic.protectedAccent
    }

    Surface(
        shape = MaterialTheme.shapes.medium,
        color = bgColor,
        modifier = Modifier
            .fillMaxWidth()
            .testTag("domain_evaluation_result"),
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth(),
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.weight(1f),
                ) {
                    Icon(
                        imageVector = if (evaluation.isBlocked) Icons.Rounded.GppGood else Icons.Rounded.CheckCircle,
                        contentDescription = null,
                        tint = accent,
                    )
                    Spacer(Modifier.width(8.dp))
                    Text(
                        text = if (evaluation.isBlocked) "BLOCKED" else "ALLOWED",
                        style = MaterialTheme.typography.titleSmall,
                        color = accent,
                        fontWeight = FontWeight.Bold,
                    )
                }
                CategoryBadgePill(
                    label = evaluation.category.shortLabel,
                    containerColor = accent.copy(alpha = 0.16f),
                    contentColor = accent,
                )
            }
            Spacer(Modifier.height(6.dp))
            Text(
                text = evaluation.domain,
                style = MaterialTheme.typography.bodyMedium.copy(fontFamily = JetBrainsMonoFontFamily),
                color = MaterialTheme.colorScheme.onSurface,
            )
            Text(
                text = "Source: ${evaluation.sourceName}" +
                    (evaluation.matchedRule?.let { " (matched $it)" } ?: ""),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Spacer(Modifier.height(10.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                if (evaluation.isBlocked) {
                    OutlinedButton(
                        onClick = { onAddRule("ALLOW") },
                        shape = CircleShape,
                        modifier = Modifier.height(40.dp),
                    ) {
                        Text("Allowlist Domain", style = MaterialTheme.typography.labelMedium)
                    }
                } else {
                    FilledTonalButton(
                        onClick = { onAddRule("BLOCK") },
                        shape = CircleShape,
                        modifier = Modifier.height(40.dp),
                    ) {
                        Icon(Icons.Rounded.AddModerator, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Block Domain", style = MaterialTheme.typography.labelMedium)
                    }
                }
            }
        }
    }
}

@Composable
private fun AppearanceAndDnsSheetContent(
    settings: ShieldSettings,
    onOpenThemeStudio: () -> Unit,
    onSetDynamicColor: (Boolean) -> Unit,
    onSetThemeMode: (ThemeModePreference) -> Unit,
    onSetSurfaceMode: (SurfaceMode) -> Unit,
    onSetUpstreamDns: (UpstreamDnsProvider) -> Unit,
    onSetZeroIpResponse: (Boolean) -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 24.dp)
            .padding(bottom = 28.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(
                imageVector = Icons.Rounded.Palette,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
            )
            Spacer(Modifier.width(10.dp))
            Text("Appearance & DNS", style = MaterialTheme.typography.headlineSmall)
        }

        // Launch Full Theme & Glass Studio Card
        LiquidGlassSurface(
            shape = MaterialTheme.shapes.large,
            tintColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.65f),
            contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
            accentGlowColor = MaterialTheme.colorScheme.primary,
            onClick = onOpenThemeStudio,
            modifier = Modifier
                .fillMaxWidth()
                .testTag("sheet_open_theme_studio"),
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 14.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Theme & Glass Studio",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                    )
                    Text(
                        text = "${settings.surfaceMode.label} • ${settings.colorPalette.label} • Open Studio",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.85f),
                    )
                }
                Icon(
                    imageVector = Icons.Rounded.Palette,
                    contentDescription = "Open Theme & Glass Studio",
                    tint = MaterialTheme.colorScheme.primary,
                )
            }
        }

        // Dynamic Wallpaper Color Toggle
        Surface(
            shape = MaterialTheme.shapes.medium,
            color = MaterialTheme.colorScheme.surfaceContainerLow,
            modifier = Modifier.liquidGlassBorder(MaterialTheme.shapes.medium),
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text("Wallpaper Dynamic Color", style = MaterialTheme.typography.titleSmall)
                    Text(
                        "Adapt Material You palette from your Android wallpaper",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                Spacer(Modifier.width(12.dp))
                Switch(
                    checked = settings.dynamicColor,
                    onCheckedChange = onSetDynamicColor,
                    modifier = Modifier.testTag("dynamic_color_switch"),
                )
            }
        }

        // Quick Surface Mode Segmented Buttons
        Column {
            Text(
                text = "Surface Mode",
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Spacer(Modifier.height(8.dp))
            SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                SurfaceMode.entries.forEachIndexed { idx, mode ->
                    SegmentedButton(
                        selected = settings.surfaceMode == mode,
                        onClick = { onSetSurfaceMode(mode) },
                        shape = SegmentedButtonDefaults.itemShape(
                            index = idx,
                            count = SurfaceMode.entries.size,
                        ),
                    ) {
                        Text(
                            text = when (mode) {
                                SurfaceMode.PURE_BLACK_AMOLED -> "AMOLED"
                                SurfaceMode.FROST_WHITE -> "Frost"
                                SurfaceMode.DEEP_SLATE_DARK -> "Slate"
                                SurfaceMode.SYSTEM_ADAPTIVE -> "Auto"
                            },
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                }
            }
        }

        // Upstream DNS Selector
        Column {
            Text(
                text = "Upstream DNS Resolver",
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Spacer(Modifier.height(8.dp))
            UpstreamDnsProvider.entries.forEach { provider ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onSetUpstreamDns(provider) }
                        .padding(vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    RadioButton(
                        selected = settings.upstreamDns == provider,
                        onClick = { onSetUpstreamDns(provider) },
                    )
                    Spacer(Modifier.width(8.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(provider.label, style = MaterialTheme.typography.bodyLarge)
                        Text(provider.subtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    Text(
                        text = provider.address,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.primary,
                    )
                }
            }
        }

        // Block response mode
        Surface(
            shape = MaterialTheme.shapes.medium,
            color = MaterialTheme.colorScheme.surfaceContainerLow,
            modifier = Modifier.liquidGlassBorder(MaterialTheme.shapes.medium),
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text("Respond with 0.0.0.0", style = MaterialTheme.typography.titleSmall)
                    Text(
                        "Return unspecified IP instead of NXDOMAIN for blocked hosts",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                Spacer(Modifier.width(12.dp))
                Switch(
                    checked = settings.zeroIpResponse,
                    onCheckedChange = onSetZeroIpResponse,
                )
            }
        }
    }
}

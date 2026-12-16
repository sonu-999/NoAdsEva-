package com.example

import android.Manifest
import android.app.Activity
import android.content.Intent
import android.content.pm.PackageManager
import android.net.VpnService
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.FilterList
import androidx.compose.material.icons.outlined.Insights
import androidx.compose.material.icons.outlined.Rule
import androidx.compose.material.icons.outlined.Shield
import androidx.compose.material.icons.rounded.FilterList
import androidx.compose.material.icons.rounded.Insights
import androidx.compose.material.icons.rounded.Rule
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.domain.model.SurfaceMode
import com.example.ui.components.AmbientGlassBackdrop
import com.example.ui.components.GlassNavDestination
import com.example.ui.components.LiquidGlassNavigationBar
import com.example.ui.components.LiquidGlassNavigationRail
import com.example.ui.screens.AnalysisScreen
import com.example.ui.screens.FiltersScreen
import com.example.ui.screens.RulesScreen
import com.example.ui.screens.ShieldScreen
import com.example.ui.screens.ThemeGlassStudioScreen
import com.example.ui.theme.ExpressiveMotion
import com.example.ui.theme.ShieldAwayTheme
import com.example.ui.viewmodel.ShieldViewModel
import com.example.vpn.ShieldVpnService

private const val ROUTE_THEME_STUDIO = "theme_studio"

private enum class TopLevelRoute(
    val route: String,
    val labelRes: Int,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
    val order: Int,
) {
    SHIELD("shield", R.string.nav_shield, Icons.Rounded.Shield, Icons.Outlined.Shield, 0),
    ANALYSIS("analysis", R.string.nav_analysis, Icons.Rounded.Insights, Icons.Outlined.Insights, 1),
    FILTERS("filters", R.string.nav_filters, Icons.Rounded.FilterList, Icons.Outlined.FilterList, 2),
    RULES("rules", R.string.nav_rules, Icons.Rounded.Rule, Icons.Outlined.Rule, 3);

    companion object {
        fun orderOf(route: String?): Int = entries.firstOrNull { it.route == route }?.order ?: 4
    }
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val viewModel: ShieldViewModel = viewModel()
            val settings by viewModel.settings.collectAsStateWithLifecycle()
            val isVpnRunning by viewModel.isVpnRunning.collectAsStateWithLifecycle()
            val systemDark = isSystemInDarkTheme()
            val resolvedDark = when (settings.surfaceMode) {
                SurfaceMode.PURE_BLACK_AMOLED, SurfaceMode.DEEP_SLATE_DARK -> true
                SurfaceMode.FROST_WHITE -> false
                SurfaceMode.SYSTEM_ADAPTIVE -> systemDark
            }

            ShieldAwayTheme(
                darkTheme = resolvedDark,
                dynamicColor = settings.dynamicColor,
                surfaceMode = settings.surfaceMode,
                colorPalette = settings.colorPalette,
                isShieldActive = isVpnRunning,
                glassBlurIntensity = settings.glassBlurIntensity,
                glassTintIntensity = settings.glassTintIntensity,
                amoledAmbientGlow = settings.amoledAmbientGlow,
                reducedMotion = settings.reducedMotion,
            ) {
                ShieldAwayRootScreen(viewModel = viewModel)
            }
        }
    }
}

@Composable
private fun ShieldAwayRootScreen(viewModel: ShieldViewModel) {
    val context = LocalContext.current
    val navController = rememberNavController()
    val snackbarHostState = remember { SnackbarHostState() }

    val settings by viewModel.settings.collectAsStateWithLifecycle()
    val isVpnRunning by viewModel.isVpnRunning.collectAsStateWithLifecycle()
    val vpnError by viewModel.vpnError.collectAsStateWithLifecycle()
    val totalBlocked by viewModel.totalBlockedAllTime.collectAsStateWithLifecycle()
    val totalAllowed by viewModel.totalAllowedAllTime.collectAsStateWithLifecycle()
    val activeRuleCount by viewModel.activeRuleCount.collectAsStateWithLifecycle()
    val isSyncing by viewModel.isSyncing.collectAsStateWithLifecycle()
    val syncMessage by viewModel.syncMessage.collectAsStateWithLifecycle()
    val filterSources by viewModel.filterSources.collectAsStateWithLifecycle()
    val userRules by viewModel.userRules.collectAsStateWithLifecycle()
    val analysisState by viewModel.analysisState.collectAsStateWithLifecycle()
    val domainCheckResult by viewModel.domainCheckResult.collectAsStateWithLifecycle()

    LaunchedEffect(syncMessage) {
        syncMessage?.let { msg ->
            snackbarHostState.showSnackbar(msg)
            viewModel.dismissSyncMessage()
        }
    }

    val startVpnService: () -> Unit = {
        val intent = Intent(context, ShieldVpnService::class.java).apply {
            action = ShieldVpnService.ACTION_START
        }
        ContextCompat.startForegroundService(context, intent)
    }

    val vpnPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartActivityForResult(),
    ) { result ->
        if (result.resultCode == Activity.RESULT_OK) {
            startVpnService()
        }
    }

    val notificationPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission(),
    ) {
        val prepIntent = VpnService.prepare(context)
        if (prepIntent != null) {
            vpnPermissionLauncher.launch(prepIntent)
        } else {
            startVpnService()
        }
    }

    val toggleVpn: () -> Unit = {
        if (isVpnRunning) {
            val stopIntent = Intent(context, ShieldVpnService::class.java).apply {
                action = ShieldVpnService.ACTION_STOP
            }
            context.startService(stopIntent)
        } else {
            val needsNotificationPerm = Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
                ContextCompat.checkSelfPermission(
                    context,
                    Manifest.permission.POST_NOTIFICATIONS,
                ) != PackageManager.PERMISSION_GRANTED

            if (needsNotificationPerm) {
                notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
            } else {
                val prepIntent = VpnService.prepare(context)
                if (prepIntent != null) {
                    vpnPermissionLauncher.launch(prepIntent)
                } else {
                    startVpnService()
                }
            }
        }
    }

    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route ?: TopLevelRoute.SHIELD.route
    val showTopLevelNav = currentRoute != ROUTE_THEME_STUDIO

    val destinations = TopLevelRoute.entries.map { dest ->
        GlassNavDestination(
            route = dest.route,
            label = stringResource(dest.labelRes),
            selectedIcon = dest.selectedIcon,
            unselectedIcon = dest.unselectedIcon,
        )
    }

    val navigateToRoute: (String) -> Unit = { route ->
        navController.navigate(route) {
            popUpTo(navController.graph.findStartDestination().id) {
                saveState = true
            }
            launchSingleTop = true
            restoreState = true
        }
    }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val useRail = maxWidth >= 600.dp

        AmbientGlassBackdrop(modifier = Modifier.fillMaxSize())

        Scaffold(
            containerColor = Color.Transparent,
            contentWindowInsets = WindowInsets.safeDrawing,
            snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
            bottomBar = {
                if (!useRail && showTopLevelNav) {
                    LiquidGlassNavigationBar(
                        destinations = destinations,
                        currentRoute = currentRoute,
                        onNavigate = { dest -> navigateToRoute(dest.route) },
                    )
                }
            },
        ) { innerPadding ->
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding),
            ) {
                if (useRail && showTopLevelNav) {
                    LiquidGlassNavigationRail(
                        destinations = destinations,
                        currentRoute = currentRoute,
                        onNavigate = { dest -> navigateToRoute(dest.route) },
                    )
                }

                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.TopCenter,
                ) {
                    NavHost(
                        navController = navController,
                        startDestination = TopLevelRoute.SHIELD.route,
                        modifier = Modifier
                            .fillMaxSize()
                            .widthIn(max = 840.dp),
                        enterTransition = {
                            val from = TopLevelRoute.orderOf(initialState.destination.route)
                            val to = TopLevelRoute.orderOf(targetState.destination.route)
                            ExpressiveMotion.screenEnter(
                                forward = to >= from,
                                reducedMotion = settings.reducedMotion,
                            )
                        },
                        exitTransition = {
                            val from = TopLevelRoute.orderOf(initialState.destination.route)
                            val to = TopLevelRoute.orderOf(targetState.destination.route)
                            ExpressiveMotion.screenExit(
                                forward = to >= from,
                                reducedMotion = settings.reducedMotion,
                            )
                        },
                        popEnterTransition = {
                            ExpressiveMotion.screenEnter(
                                forward = false,
                                reducedMotion = settings.reducedMotion,
                            )
                        },
                        popExitTransition = {
                            ExpressiveMotion.screenExit(
                                forward = false,
                                reducedMotion = settings.reducedMotion,
                            )
                        },
                    ) {
                        composable(TopLevelRoute.SHIELD.route) {
                            ShieldScreen(
                                isVpnRunning = isVpnRunning,
                                totalBlocked = totalBlocked,
                                totalAllowed = totalAllowed,
                                activeRuleCount = activeRuleCount,
                                enabledSourcesCount = filterSources.count { it.isEnabled },
                                isSyncing = isSyncing,
                                vpnError = vpnError,
                                settings = settings,
                                domainCheckResult = domainCheckResult,
                                onToggleVpn = toggleVpn,
                                onSyncLists = viewModel::syncAllLists,
                                onReloadEngine = viewModel::reloadFilterEngine,
                                onInspectDomain = viewModel::inspectDomain,
                                onAddRule = { domain, type -> viewModel.addUserRule(domain, type) },
                                onNavigateToAnalysis = { navigateToRoute(TopLevelRoute.ANALYSIS.route) },
                                onNavigateToFilters = { navigateToRoute(TopLevelRoute.FILTERS.route) },
                                onNavigateToThemeStudio = {
                                    navController.navigate(ROUTE_THEME_STUDIO) {
                                        launchSingleTop = true
                                    }
                                },
                                onSetDynamicColor = viewModel::setDynamicColor,
                                onSetThemeMode = viewModel::setThemeMode,
                                onSetSurfaceMode = viewModel::setSurfaceMode,
                                onSetUpstreamDns = viewModel::setUpstreamDns,
                                onSetZeroIpResponse = viewModel::setZeroIpResponse,
                            )
                        }

                        composable(TopLevelRoute.ANALYSIS.route) {
                            AnalysisScreen(
                                uiState = analysisState,
                                isVpnRunning = isVpnRunning,
                                onSelectTimeRange = viewModel::selectTimeRange,
                                onClearLogs = viewModel::clearLogs,
                                onToggleVpn = toggleVpn,
                                onAllowDomain = { domain ->
                                    viewModel.addUserRule(domain, "ALLOW", "Allowed from Analysis")
                                },
                                onBlockDomain = { domain ->
                                    viewModel.addUserRule(domain, "BLOCK", "Blocked from Analysis")
                                },
                            )
                        }

                        composable(TopLevelRoute.FILTERS.route) {
                            FiltersScreen(
                                sources = filterSources,
                                activeRuleCount = activeRuleCount,
                                isSyncing = isSyncing,
                                onToggleSource = viewModel::toggleFilterSource,
                                onSyncAll = viewModel::syncAllLists,
                                onSyncSingle = viewModel::syncSingleList,
                                onAddCustomSource = viewModel::addCustomFilterSource,
                                onDeleteCustomSource = viewModel::deleteCustomFilterSource,
                            )
                        }

                        composable(TopLevelRoute.RULES.route) {
                            RulesScreen(
                                rules = userRules,
                                onAddRule = viewModel::addUserRule,
                                onDeleteRule = viewModel::deleteUserRule,
                            )
                        }

                        composable(ROUTE_THEME_STUDIO) {
                            ThemeGlassStudioScreen(
                                settings = settings,
                                isShieldActive = isVpnRunning,
                                onSetSurfaceMode = viewModel::setSurfaceMode,
                                onSetColorPalette = viewModel::setColorPalette,
                                onSetGlassBlurIntensity = viewModel::setGlassBlurIntensity,
                                onSetGlassTintIntensity = viewModel::setGlassTintIntensity,
                                onSetAmoledAmbientGlow = viewModel::setAmoledAmbientGlow,
                                onSetReducedMotion = viewModel::setReducedMotion,
                                onBack = { navController.popBackStack() },
                            )
                        }
                    }
                }
            }
        }
    }
}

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
import androidx.compose.foundation.layout.fillMaxHeight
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
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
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
import com.example.domain.model.ThemeModePreference
import com.example.ui.screens.AnalysisScreen
import com.example.ui.screens.FiltersScreen
import com.example.ui.screens.RulesScreen
import com.example.ui.screens.ShieldScreen
import com.example.ui.theme.ExpressiveMotion
import com.example.ui.theme.ShieldAwayTheme
import com.example.ui.viewmodel.ShieldViewModel
import com.example.vpn.ShieldVpnService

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
        fun orderOf(route: String?): Int = entries.firstOrNull { it.route == route }?.order ?: 0
    }
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val viewModel: ShieldViewModel = viewModel()
            val settings by viewModel.settings.collectAsStateWithLifecycle()
            val systemDark = isSystemInDarkTheme()
            val useDarkTheme = when (settings.themeMode) {
                ThemeModePreference.SYSTEM -> systemDark
                ThemeModePreference.LIGHT -> false
                ThemeModePreference.DARK -> true
            }

            ShieldAwayTheme(
                darkTheme = useDarkTheme,
                dynamicColor = settings.dynamicColor,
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

    val navigateToTab: (TopLevelRoute) -> Unit = { target ->
        navController.navigate(target.route) {
            popUpTo(navController.graph.findStartDestination().id) {
                saveState = true
            }
            launchSingleTop = true
            restoreState = true
        }
    }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val useRail = maxWidth >= 600.dp

        Scaffold(
            contentWindowInsets = WindowInsets.safeDrawing,
            snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
            bottomBar = {
                if (!useRail) {
                    NavigationBar(
                        containerColor = MaterialTheme.colorScheme.surfaceContainer,
                    ) {
                        TopLevelRoute.entries.forEach { dest ->
                            val selected = currentRoute == dest.route
                            val label = stringResource(dest.labelRes)
                            NavigationBarItem(
                                selected = selected,
                                onClick = { navigateToTab(dest) },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) dest.selectedIcon else dest.unselectedIcon,
                                        contentDescription = label,
                                    )
                                },
                                label = { Text(label) },
                                modifier = Modifier.testTag("nav_tab_${dest.route}"),
                            )
                        }
                    }
                }
            },
        ) { innerPadding ->
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding),
            ) {
                if (useRail) {
                    NavigationRail(
                        containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
                        modifier = Modifier.fillMaxHeight(),
                    ) {
                        TopLevelRoute.entries.forEach { dest ->
                            val selected = currentRoute == dest.route
                            val label = stringResource(dest.labelRes)
                            NavigationRailItem(
                                selected = selected,
                                onClick = { navigateToTab(dest) },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) dest.selectedIcon else dest.unselectedIcon,
                                        contentDescription = label,
                                    )
                                },
                                label = { Text(label) },
                                modifier = Modifier.testTag("nav_rail_${dest.route}"),
                            )
                        }
                    }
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
                            ExpressiveMotion.screenEnter(forward = to >= from)
                        },
                        exitTransition = {
                            val from = TopLevelRoute.orderOf(initialState.destination.route)
                            val to = TopLevelRoute.orderOf(targetState.destination.route)
                            ExpressiveMotion.screenExit(forward = to >= from)
                        },
                        popEnterTransition = { ExpressiveMotion.screenEnter(forward = false) },
                        popExitTransition = { ExpressiveMotion.screenExit(forward = false) },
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
                                onNavigateToAnalysis = { navigateToTab(TopLevelRoute.ANALYSIS) },
                                onNavigateToFilters = { navigateToTab(TopLevelRoute.FILTERS) },
                                onSetDynamicColor = viewModel::setDynamicColor,
                                onSetThemeMode = viewModel::setThemeMode,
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
                    }
                }
            }
        }
    }
}

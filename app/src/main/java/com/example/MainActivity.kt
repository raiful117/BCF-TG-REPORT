package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Flag
import androidx.compose.material.icons.filled.Help
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.outlined.Flag
import androidx.compose.material.icons.outlined.HelpOutline
import androidx.compose.material.icons.outlined.Security
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.windowsizeclass.ExperimentalMaterial3WindowSizeClassApi
import androidx.compose.material3.windowsizeclass.WindowWidthSizeClass
import androidx.compose.material3.windowsizeclass.calculateWindowSizeClass
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavDestination.Companion.hasRoute
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.ui.navigation.GuideRoute
import com.example.ui.navigation.ReportRoute
import com.example.ui.navigation.SessionsRoute
import com.example.ui.screens.GuideScreen
import com.example.ui.screens.ReportScreen
import com.example.ui.screens.SessionsScreen
import com.example.ui.theme.BcfReportTheme
import com.example.ui.theme.CyberCyan
import com.example.ui.theme.ObsidianBg
import com.example.ui.theme.ObsidianSurface
import com.example.ui.theme.TextSecondary
import com.example.ui.viewmodel.ReportViewModel
import com.example.ui.viewmodel.SessionsViewModel

private data class TopLevelDestination(
    val route: Any,
    val labelRes: Int,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
    val testTag: String
)

private val TOP_DESTINATIONS = listOf(
    TopLevelDestination(
        route = ReportRoute,
        labelRes = R.string.nav_report,
        selectedIcon = Icons.Filled.Flag,
        unselectedIcon = Icons.Outlined.Flag,
        testTag = "nav_report_tab"
    ),
    TopLevelDestination(
        route = SessionsRoute,
        labelRes = R.string.nav_sessions,
        selectedIcon = Icons.Filled.Security,
        unselectedIcon = Icons.Outlined.Security,
        testTag = "nav_sessions_tab"
    ),
    TopLevelDestination(
        route = GuideRoute,
        labelRes = R.string.nav_guide,
        selectedIcon = Icons.Filled.Help,
        unselectedIcon = Icons.Outlined.HelpOutline,
        testTag = "nav_guide_tab"
    )
)

class MainActivity : ComponentActivity() {
    @OptIn(ExperimentalMaterial3WindowSizeClassApi::class)
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(ObsidianBg.toArgb()),
            navigationBarStyle = SystemBarStyle.dark(ObsidianSurface.toArgb())
        )
        val repository = (application as BcfApplication).repository

        setContent {
            val windowSizeClass = calculateWindowSizeClass(this)
            val useNavRail = windowSizeClass.widthSizeClass != WindowWidthSizeClass.Compact

            BcfReportTheme {
                BcfAppShell(
                    useNavRail = useNavRail,
                    repository = repository
                )
            }
        }
    }
}

@Composable
private fun BcfAppShell(
    useNavRail: Boolean,
    repository: com.example.data.repository.BcfRepository
) {
    val navController = rememberNavController()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentDestination = backStackEntry?.destination

    val sessionsViewModel: SessionsViewModel = viewModel(
        factory = SessionsViewModel.Factory(repository)
    )
    val reportViewModel: ReportViewModel = viewModel(
        factory = ReportViewModel.Factory(repository)
    )

    val sessions by sessionsViewModel.sessions.collectAsStateWithLifecycle()
    val addSessionState by sessionsViewModel.addState.collectAsStateWithLifecycle()
    val sessionFeedback by sessionsViewModel.feedbackMessage.collectAsStateWithLifecycle()

    val reportUiState by reportViewModel.uiState.collectAsStateWithLifecycle()
    val recentRuns by reportViewModel.recentRuns.collectAsStateWithLifecycle()

    val navigateTo: (Any) -> Unit = { targetRoute ->
        navController.navigate(targetRoute) {
            popUpTo(navController.graph.findStartDestination().id) {
                saveState = true
            }
            launchSingleTop = true
            restoreState = true
        }
    }

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        containerColor = ObsidianBg,
        contentWindowInsets = WindowInsets.safeDrawing,
        bottomBar = {
            if (!useNavRail) {
                NavigationBar(
                    containerColor = ObsidianSurface,
                    windowInsets = WindowInsets.navigationBars
                ) {
                    TOP_DESTINATIONS.forEach { dest ->
                        val selected = when (dest.route) {
                            is ReportRoute -> currentDestination?.hasRoute<ReportRoute>() == true
                            is SessionsRoute -> currentDestination?.hasRoute<SessionsRoute>() == true
                            is GuideRoute -> currentDestination?.hasRoute<GuideRoute>() == true
                            else -> false
                        }
                        val label = stringResource(dest.labelRes)
                        NavigationBarItem(
                            selected = selected,
                            onClick = { navigateTo(dest.route) },
                            modifier = Modifier.testTag(dest.testTag),
                            icon = {
                                Icon(
                                    imageVector = if (selected) dest.selectedIcon else dest.unselectedIcon,
                                    contentDescription = label
                                )
                            },
                            label = { Text(label) },
                            colors = NavigationBarItemDefaults.colors(
                                selectedIconColor = ObsidianBg,
                                selectedTextColor = CyberCyan,
                                indicatorColor = CyberCyan,
                                unselectedIconColor = TextSecondary,
                                unselectedTextColor = TextSecondary
                            )
                        )
                    }
                }
            }
        }
    ) { innerPadding ->
        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            if (useNavRail) {
                NavigationRail(
                    containerColor = ObsidianSurface
                ) {
                    TOP_DESTINATIONS.forEach { dest ->
                        val selected = when (dest.route) {
                            is ReportRoute -> currentDestination?.hasRoute<ReportRoute>() == true
                            is SessionsRoute -> currentDestination?.hasRoute<SessionsRoute>() == true
                            is GuideRoute -> currentDestination?.hasRoute<GuideRoute>() == true
                            else -> false
                        }
                        val label = stringResource(dest.labelRes)
                        NavigationRailItem(
                            selected = selected,
                            onClick = { navigateTo(dest.route) },
                            modifier = Modifier.testTag(dest.testTag),
                            icon = {
                                Icon(
                                    imageVector = if (selected) dest.selectedIcon else dest.unselectedIcon,
                                    contentDescription = label
                                )
                            },
                            label = { Text(label) },
                            colors = NavigationRailItemDefaults.colors(
                                selectedIconColor = ObsidianBg,
                                selectedTextColor = CyberCyan,
                                indicatorColor = CyberCyan,
                                unselectedIconColor = TextSecondary,
                                unselectedTextColor = TextSecondary
                            )
                        )
                    }
                }
            }

            NavHost(
                navController = navController,
                startDestination = ReportRoute,
                modifier = Modifier.weight(1f)
            ) {
                composable<ReportRoute> {
                    ReportScreen(
                        uiState = reportUiState,
                        sessions = sessions,
                        recentRuns = recentRuns,
                        onSelectChannel = reportViewModel::selectChannel,
                        onSelectSession = reportViewModel::selectSession,
                        onNavigateToSessions = { navigateTo(SessionsRoute) },
                        onSelectMode = reportViewModel::selectTargetMode,
                        onTargetInputChanged = reportViewModel::updateTargetInput,
                        onFetchTargetInfo = reportViewModel::fetchTargetInfo,
                        onUseOfflinePreview = reportViewModel::useOfflinePreview,
                        onConfirmTarget = reportViewModel::setTargetConfirmed,
                        onSelectReason = reportViewModel::selectReason,
                        onCountChanged = reportViewModel::updateReportCount,
                        onEvidenceCommentChanged = reportViewModel::updateEvidenceComment,
                        onContactEmailChanged = reportViewModel::updateContactEmail,
                        onRandomizeGmail = reportViewModel::randomizeContactEmail,
                        onContactPhoneChanged = reportViewModel::updateContactPhone,
                        onToggleEmailRecipient = reportViewModel::toggleEmailRecipient,
                        onMixAllEmailRecipients = reportViewModel::selectAllEmailRecipients,
                        onOpenWebSupportSheet = reportViewModel::openWebSupportSheet,
                        onCloseWebSupportSheet = reportViewModel::closeWebSupportSheet,
                        onWebSupportAutoFill = reportViewModel::logWebSupportAutoFill,
                        onEmailComposerLaunched = reportViewModel::logEmailDispatchLaunched,
                        onStartReport = reportViewModel::startReportDispatch,
                        onStopReport = reportViewModel::stopReportDispatch,
                        onClearLogs = reportViewModel::clearLogs,
                        onClearHistory = reportViewModel::clearRunHistory
                    )
                }

                composable<SessionsRoute> {
                    SessionsScreen(
                        sessions = sessions,
                        addState = addSessionState,
                        feedbackMessage = sessionFeedback,
                        onOpenAddSheet = sessionsViewModel::openAddSessionSheet,
                        onCloseAddSheet = sessionsViewModel::closeAddSessionSheet,
                        onSessionNameChange = sessionsViewModel::updateSessionName,
                        onApiIdChange = sessionsViewModel::updateApiId,
                        onApiHashChange = sessionsViewModel::updateApiHash,
                        onPhoneChange = sessionsViewModel::updatePhone,
                        onOtpChange = sessionsViewModel::updateOtp,
                        onTwoFactorChange = sessionsViewModel::updateTwoFactor,
                        onToggleSimulate2Fa = sessionsViewModel::toggleSimulateTwoFactor,
                        onBackToCredentials = sessionsViewModel::backToCredentialsStep,
                        onSubmitCredentials = sessionsViewModel::submitCredentials,
                        onSubmitOtp = sessionsViewModel::submitOtp,
                        onSubmitTwoFactor = sessionsViewModel::submitTwoFactor,
                        onDeleteSession = sessionsViewModel::deleteSession,
                        onClearFeedback = sessionsViewModel::clearFeedback
                    )
                }

                composable<GuideRoute> {
                    GuideScreen()
                }
            }
        }
    }
}

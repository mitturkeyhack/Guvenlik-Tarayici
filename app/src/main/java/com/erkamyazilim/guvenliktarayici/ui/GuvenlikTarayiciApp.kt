package com.erkamyazilim.guvenliktarayici.ui

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.produceState
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.erkamyazilim.guvenliktarayici.analyzer.ScanFindings
import com.erkamyazilim.guvenliktarayici.ui.components.BottomNavBar
import com.erkamyazilim.guvenliktarayici.ui.components.BottomTab
import com.erkamyazilim.guvenliktarayici.ui.navigation.Routes
import com.erkamyazilim.guvenliktarayici.ui.screens.HistoryScreen
import com.erkamyazilim.guvenliktarayici.ui.screens.HomeScreen
import com.erkamyazilim.guvenliktarayici.ui.screens.ReportScreen
import com.erkamyazilim.guvenliktarayici.ui.screens.ResultsScreen
import com.erkamyazilim.guvenliktarayici.ui.screens.ScanningScreen
import com.erkamyazilim.guvenliktarayici.ui.screens.SettingsScreen
import com.erkamyazilim.guvenliktarayici.ui.theme.GuvenlikTarayiciTheme
import com.erkamyazilim.guvenliktarayici.viewmodel.ScanUiState
import com.erkamyazilim.guvenliktarayici.viewmodel.ScanViewModel

@Composable
fun GuvenlikTarayiciRoot(app: com.erkamyazilim.guvenliktarayici.GuvenlikTarayiciApp) {
    val viewModel: ScanViewModel = viewModel(factory = ScanViewModel.factory(app))
    val navController = rememberNavController()

    GuvenlikTarayiciTheme {
        val backStackEntry by navController.currentBackStackEntryAsState()
        val currentRoute = backStackEntry?.destination?.route
        val showBottomBar = currentRoute == Routes.HOME || currentRoute == Routes.HISTORY || currentRoute == Routes.SETTINGS

        Scaffold(
            containerColor = MaterialTheme.colorScheme.background,
            bottomBar = {
                if (showBottomBar) {
                    val current = when (currentRoute) {
                        Routes.HISTORY -> BottomTab.GECMIS
                        Routes.SETTINGS -> BottomTab.AYARLAR
                        else -> BottomTab.TARA
                    }
                    BottomNavBar(current = current) { tab ->
                        navController.navigate(tab.route) {
                            popUpTo(Routes.HOME) { inclusive = false }
                            launchSingleTop = true
                        }
                    }
                }
            },
        ) { padding ->
            NavGraph(
                navController = navController,
                viewModel = viewModel,
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding),
            )
        }
    }
}

@Composable
private fun NavGraph(
    navController: NavHostController,
    viewModel: ScanViewModel,
    modifier: Modifier = Modifier,
) {
    val uiState by viewModel.uiState.collectAsState()
    val history by viewModel.history.collectAsState(initial = emptyList())

    NavHost(navController = navController, startDestination = Routes.HOME, modifier = modifier) {
        composable(Routes.HOME) {
            HomeScreen(
                recentHistory = history,
                onFilePicked = { uri, name ->
                    viewModel.startScan(uri, name)
                    navController.navigate(Routes.SCANNING)
                },
                onOpenHistoryItem = { id -> navController.navigate(Routes.results(id)) },
            )
        }
        composable(Routes.HISTORY) {
            HistoryScreen(history = history, onOpenItem = { id -> navController.navigate(Routes.results(id)) })
        }
        composable(Routes.SETTINGS) {
            SettingsScreen()
        }
        composable(Routes.SCANNING) {
            when (val state = uiState) {
                is ScanUiState.Scanning -> ScanningScreen(fileName = state.fileName, currentStep = state.currentStep)
                is ScanUiState.Done -> {
                    LaunchedEffect(state.historyId) {
                        navController.navigate(Routes.results(Routes.CURRENT_SCAN_ID)) {
                            popUpTo(Routes.SCANNING) { inclusive = true }
                        }
                    }
                }
                is ScanUiState.Error -> {
                    Text(
                        "Tarama başarısız: ${state.message}",
                        color = MaterialTheme.colorScheme.error,
                        modifier = Modifier.fillMaxSize(),
                    )
                }
                ScanUiState.Idle -> Unit
            }
        }
        composable(Routes.RESULTS) { backStackEntry ->
            val id = backStackEntry.arguments?.getString("id")?.toLongOrNull() ?: Routes.CURRENT_SCAN_ID
            FindingsHost(viewModel, id) { findings ->
                ResultsScreen(
                    findings = findings,
                    onBack = { navController.popBackStack(Routes.HOME, inclusive = false) },
                    onViewReport = { navController.navigate(Routes.report(id)) },
                )
            }
        }
        composable(Routes.REPORT) { backStackEntry ->
            val id = backStackEntry.arguments?.getString("id")?.toLongOrNull() ?: Routes.CURRENT_SCAN_ID
            FindingsHost(viewModel, id) { findings ->
                ReportScreen(findings = findings, onBack = { navController.popBackStack() })
            }
        }
    }
}

@Composable
private fun FindingsHost(viewModel: ScanViewModel, id: Long, content: @Composable (ScanFindings) -> Unit) {
    val uiState by viewModel.uiState.collectAsState()
    if (id == Routes.CURRENT_SCAN_ID) {
        val state = uiState
        if (state is ScanUiState.Done) {
            content(state.findings)
        }
    } else {
        val findingsState = produceState<ScanFindings?>(initialValue = null, id) {
            value = viewModel.loadHistoryItem(id)
        }
        findingsState.value?.let { content(it) }
    }
}

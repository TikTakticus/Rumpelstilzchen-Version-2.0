package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ui.components.CitySearchSheet
import com.example.ui.components.HudHeader
import com.example.ui.components.HudNavigationTabs
import com.example.ui.screens.DashboardScreen
import com.example.ui.screens.FutureForecastScreen
import com.example.ui.screens.OrbitalScreen
import com.example.ui.screens.SeismicThreatScreen
import com.example.ui.screens.TacticalAiScreen
import com.example.ui.screens.ToolsArsenalScreen
import com.example.ui.theme.CyberBlack
import com.example.ui.theme.MyApplicationTheme
import com.example.ui.viewmodel.OsintTab
import com.example.ui.viewmodel.OsintViewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            MyApplicationTheme {
                OsintApp()
            }
        }
    }
}

@Composable
fun OsintApp(viewModel: OsintViewModel = viewModel()) {
    val selectedCity by viewModel.selectedCity.collectAsStateWithLifecycle()
    val atmosphericTelemetry by viewModel.atmosphericTelemetry.collectAsStateWithLifecycle()
    val satelliteTelemetry by viewModel.satelliteTelemetry.collectAsStateWithLifecycle()
    val earthquakes by viewModel.earthquakes.collectAsStateWithLifecycle()
    val threatIntel by viewModel.threatIntel.collectAsStateWithLifecycle()
    val osintTools by viewModel.osintTools.collectAsStateWithLifecycle()
    val threatIndex by viewModel.threatIndex.collectAsStateWithLifecycle()
    val sitrep by viewModel.sitrep.collectAsStateWithLifecycle()
    val isGeneratingSitrep by viewModel.isGeneratingSitrep.collectAsStateWithLifecycle()
    val terminalMessages by viewModel.terminalMessages.collectAsStateWithLifecycle()
    val isTerminalProcessing by viewModel.isTerminalProcessing.collectAsStateWithLifecycle()
    val activeTab by viewModel.activeTab.collectAsStateWithLifecycle()
    val savedTargets by viewModel.savedTargets.collectAsStateWithLifecycle()

    val selectedFutureHorizon by viewModel.selectedFutureHorizon.collectAsStateWithLifecycle()
    val selectedFutureScope by viewModel.selectedFutureScope.collectAsStateWithLifecycle()
    val customAiScenario by viewModel.customAiScenario.collectAsStateWithLifecycle()
    val isGeneratingAiScenario by viewModel.isGeneratingAiScenario.collectAsStateWithLifecycle()
    val currentProjections = remember(selectedCity, selectedFutureHorizon, selectedFutureScope) {
        viewModel.getProjectionsForCurrentSelection()
    }

    val tacticalScope by viewModel.tacticalScope.collectAsStateWithLifecycle()
    val tacticalSubTab by viewModel.tacticalSubTab.collectAsStateWithLifecycle()
    val tacticalDossier by viewModel.tacticalDossier.collectAsStateWithLifecycle()

    val searchQuery by viewModel.searchQuery.collectAsStateWithLifecycle()
    val searchResults by viewModel.searchResults.collectAsStateWithLifecycle()
    val isSearching by viewModel.isSearching.collectAsStateWithLifecycle()

    var showSearchSheet by remember { mutableStateOf(false) }

    // If on secondary tab, back press navigates to main dashboard
    BackHandler(enabled = activeTab != OsintTab.DASHBOARD) {
        viewModel.selectTab(OsintTab.DASHBOARD)
    }

    val isCurrentCitySaved = remember(savedTargets, selectedCity) {
        savedTargets.any { it.name.equals(selectedCity.name, ignoreCase = true) }
    }

    Scaffold(
        modifier = Modifier
            .fillMaxSize()
            .background(CyberBlack),
        containerColor = CyberBlack,
        topBar = {
            Column(modifier = Modifier.statusBarsPadding()) {
                HudHeader(
                    currentCity = selectedCity,
                    isSaved = isCurrentCitySaved,
                    onToggleSave = { viewModel.toggleSaveTarget() },
                    onRefresh = { viewModel.loadTelemetryForCurrentCity() },
                    onOpenSearch = { showSearchSheet = true }
                )
                HudNavigationTabs(
                    activeTab = activeTab,
                    onTabSelected = { viewModel.selectTab(it) }
                )
            }
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .navigationBarsPadding()
        ) {
            when (activeTab) {
                OsintTab.DASHBOARD -> {
                    DashboardScreen(
                        currentCity = selectedCity,
                        atmosphere = atmosphericTelemetry,
                        satellite = satelliteTelemetry,
                        earthquakes = earthquakes,
                        threatIndex = threatIndex,
                        onNavigateTab = { viewModel.selectTab(it) },
                        onNavigateTacticalSubTab = { subTab ->
                            viewModel.selectTacticalSubTab(subTab)
                            viewModel.selectTab(OsintTab.AI_SITREP)
                        },
                        onGenerateSitrep = { viewModel.generateTacticalSitrep() }
                    )
                }
                OsintTab.ORBITAL -> {
                    OrbitalScreen(
                        currentCity = selectedCity,
                        satellite = satelliteTelemetry,
                        atmosphere = atmosphericTelemetry
                    )
                }
                OsintTab.SEISMIC -> {
                    SeismicThreatScreen(
                        currentCity = selectedCity,
                        earthquakes = earthquakes,
                        threatIntel = threatIntel
                    )
                }
                OsintTab.FUTURE -> {
                    FutureForecastScreen(
                        currentCity = selectedCity,
                        selectedHorizon = selectedFutureHorizon,
                        selectedScope = selectedFutureScope,
                        projections = currentProjections,
                        customAiScenario = customAiScenario,
                        isGeneratingAiScenario = isGeneratingAiScenario,
                        onSelectHorizon = { viewModel.selectFutureHorizon(it) },
                        onSelectScope = { viewModel.selectFutureScope(it) },
                        onGenerateAiScenario = { viewModel.generateAiFutureScenario() }
                    )
                }
                OsintTab.AI_SITREP -> {
                    TacticalAiScreen(
                        currentCity = selectedCity,
                        tacticalScope = tacticalScope,
                        onSelectScope = { viewModel.setTacticalScope(it) },
                        tacticalSubTab = tacticalSubTab,
                        onSelectSubTab = { viewModel.selectTacticalSubTab(it) },
                        dossier = tacticalDossier,
                        sitrep = sitrep,
                        isGeneratingSitrep = isGeneratingSitrep,
                        onGenerateSitrep = { viewModel.generateTacticalSitrep() },
                        terminalMessages = terminalMessages,
                        isTerminalProcessing = isTerminalProcessing,
                        onSendQuery = { viewModel.sendTerminalQuery(it) },
                        onOpenSearch = { showSearchSheet = true }
                    )
                }
                OsintTab.ARSENAL -> {
                    ToolsArsenalScreen(
                        tools = osintTools
                    )
                }
            }
        }
    }

    if (showSearchSheet) {
        CitySearchSheet(
            query = searchQuery,
            onQueryChange = { viewModel.onSearchQueryChanged(it) },
            isSearching = isSearching,
            searchResults = searchResults,
            savedTargets = savedTargets,
            onSelectCity = { city ->
                viewModel.selectCity(city)
                showSearchSheet = false
            },
            onDismiss = { showSearchSheet = false }
        )
    }
}

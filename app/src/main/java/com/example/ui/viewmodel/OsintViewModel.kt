package com.example.ui.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import androidx.room.Room
import com.example.data.api.GeminiAiService
import com.example.data.api.HallunoxEngine
import com.example.data.db.AppDatabase
import com.example.data.model.AtmosphericTelemetry
import com.example.data.model.CityLocation
import com.example.data.model.CyberVulnerability
import com.example.data.model.FutureProjection
import com.example.data.model.HallunoxVerificationResult
import com.example.data.model.OsintTool
import com.example.data.model.PredictionScope
import com.example.data.model.SatelliteTelemetry
import com.example.data.model.SavedTargetEntity
import com.example.data.model.SeismicIncident
import com.example.data.model.TacticalDossier
import com.example.data.model.TacticalScope
import com.example.data.repository.FutureScenarioRepository
import com.example.data.repository.OsintRepository
import com.example.data.repository.TacticalIntelligenceRepository
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch

data class TerminalMessage(
    val sender: String, // "OPERATOR" or "AI_ANALYST"
    val text: String,
    val timestamp: Long = System.currentTimeMillis()
)

enum class OsintTab(val label: String) {
    DASHBOARD("HUD Übersicht"),
    AI_SITREP("Aufklärung & Taktik"),
    ORBITAL("Orbital-Tracking"),
    SEISMIC("Seismik & Gefahren"),
    FUTURE("Zukunfts-Prognose (5-100J)"),
    ARSENAL("OSINT-Arsenal")
}

enum class TacticalSubTab(val label: String) {
    OVERVIEW("ÜBERSICHT & LAGE"),
    VILLAGE_RECON("DORF & GEMEINDE"),
    ACTIVE_OPS("LIVE-EINSÄTZE & GEFÄHRDUNG"),
    SIGINT_RECON("SIGINT & FUNK-SCANNER"),
    SATELLITE_RECON("GEOINT & SATELLIT"),
    HALLUNOX("HALLUNOX-VERIFIKATION"),
    POLITICAL("POLITISCHE STRÖMUNGEN"),
    CRIME("KRIMINALSTATISTIK"),
    POLICE("POLIZEIBERICHTE"),
    AI_TERMINAL("KI-TERMINAL")
}

class OsintViewModel(application: Application) : AndroidViewModel(application) {

    private val db = Room.databaseBuilder(
        application,
        AppDatabase::class.java,
        "osint_nexus.db"
    ).fallbackToDestructiveMigration(dropAllTables = true).build()

    private val repository = OsintRepository(db)

    // Current Target City (defaulting to Berlin, fully searchable to ANY city globally)
    private val _selectedCity = MutableStateFlow(
        CityLocation(
            id = 2950159,
            name = "Berlin",
            latitude = 52.5200,
            longitude = 13.4050,
            country = "Germany",
            countryCode = "DE",
            adminRegion = "Berlin",
            elevation = 38.0,
            timezone = "Europe/Berlin",
            population = 3426354
        )
    )
    val selectedCity: StateFlow<CityLocation> = _selectedCity.asStateFlow()

    // City Search
    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    private val _searchResults = MutableStateFlow<List<CityLocation>>(emptyList())
    val searchResults: StateFlow<List<CityLocation>> = _searchResults.asStateFlow()

    private val _isSearching = MutableStateFlow(false)
    val isSearching: StateFlow<Boolean> = _isSearching.asStateFlow()

    // Live Telemetry
    private val _atmosphericTelemetry = MutableStateFlow<AtmosphericTelemetry?>(null)
    val atmosphericTelemetry: StateFlow<AtmosphericTelemetry?> = _atmosphericTelemetry.asStateFlow()

    private val _satelliteTelemetry = MutableStateFlow<SatelliteTelemetry?>(null)
    val satelliteTelemetry: StateFlow<SatelliteTelemetry?> = _satelliteTelemetry.asStateFlow()

    private val _earthquakes = MutableStateFlow<List<SeismicIncident>>(emptyList())
    val earthquakes: StateFlow<List<SeismicIncident>> = _earthquakes.asStateFlow()

    private val _threatIntel = MutableStateFlow<List<CyberVulnerability>>(repository.getCyberThreatIntel())
    val threatIntel: StateFlow<List<CyberVulnerability>> = _threatIntel.asStateFlow()

    private val _osintTools = MutableStateFlow<List<OsintTool>>(repository.getCuratedOsintTools())
    val osintTools: StateFlow<List<OsintTool>> = _osintTools.asStateFlow()

    private val _threatIndex = MutableStateFlow(25)
    val threatIndex: StateFlow<Int> = _threatIndex.asStateFlow()

    private val _sitrep = MutableStateFlow<String?>(null)
    val sitrep: StateFlow<String?> = _sitrep.asStateFlow()

    private val _isGeneratingSitrep = MutableStateFlow(false)
    val isGeneratingSitrep: StateFlow<Boolean> = _isGeneratingSitrep.asStateFlow()

    // Terminal Chat
    private val _terminalMessages = MutableStateFlow<List<TerminalMessage>>(
        listOf(
            TerminalMessage(
                sender = "AI_ANALYST",
                text = "OSINT NEXUS Aufklärungs-Terminal initialisiert. Satelliten-Orbitalkanäle und globale USGS-Telemetriestrecken verbunden. Frage eingeben oder Zielvektoren untersuchen."
            )
        )
    )
    val terminalMessages: StateFlow<List<TerminalMessage>> = _terminalMessages.asStateFlow()

    private val _isTerminalProcessing = MutableStateFlow(false)
    val isTerminalProcessing: StateFlow<Boolean> = _isTerminalProcessing.asStateFlow()

    // Future Projections (5 to 100 Years - FICTIONAL / SCENARIO-ANALYSIS)
    private val _selectedFutureHorizon = MutableStateFlow(5) // 5, 15, 30, 50, 100
    val selectedFutureHorizon: StateFlow<Int> = _selectedFutureHorizon.asStateFlow()

    private val _selectedFutureScope = MutableStateFlow(PredictionScope.CITY)
    val selectedFutureScope: StateFlow<PredictionScope> = _selectedFutureScope.asStateFlow()

    private val _customAiScenario = MutableStateFlow<String?>(null)
    val customAiScenario: StateFlow<String?> = _customAiScenario.asStateFlow()

    private val _isGeneratingAiScenario = MutableStateFlow(false)
    val isGeneratingAiScenario: StateFlow<Boolean> = _isGeneratingAiScenario.asStateFlow()

    // Tactical Intelligence (Politische Strömungen, Kriminalstatistik, Polizeiberichte für Städte & Länder)
    private val _tacticalScope = MutableStateFlow(TacticalScope.CITY)
    val tacticalScope: StateFlow<TacticalScope> = _tacticalScope.asStateFlow()

    private val _tacticalSubTab = MutableStateFlow(TacticalSubTab.OVERVIEW)
    val tacticalSubTab: StateFlow<TacticalSubTab> = _tacticalSubTab.asStateFlow()

    private val _tacticalDossier = MutableStateFlow<TacticalDossier?>(null)
    val tacticalDossier: StateFlow<TacticalDossier?> = _tacticalDossier.asStateFlow()

    private val _hallunoxAudit = MutableStateFlow<HallunoxVerificationResult?>(null)
    val hallunoxAudit: StateFlow<HallunoxVerificationResult?> = _hallunoxAudit.asStateFlow()

    // Navigation & UI
    private val _activeTab = MutableStateFlow(OsintTab.DASHBOARD)
    val activeTab: StateFlow<OsintTab> = _activeTab.asStateFlow()

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    val savedTargets: StateFlow<List<SavedTargetEntity>> = repository.savedTargets.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList()
    )

    private var satelliteTrackingJob: Job? = null

    init {
        loadTelemetryForCurrentCity()
        startSatelliteLiveTracking()
        updateTacticalDossier()
    }

    fun setTacticalScope(scope: TacticalScope) {
        _tacticalScope.value = scope
        updateTacticalDossier()
    }

    fun selectTacticalSubTab(tab: TacticalSubTab) {
        _tacticalSubTab.value = tab
    }

    fun updateTacticalDossier() {
        val city = _selectedCity.value
        val scope = _tacticalScope.value
        val dossier = TacticalIntelligenceRepository.generateDossier(city, scope)
        _tacticalDossier.value = dossier
        _hallunoxAudit.value = dossier.hallunoxVerification
    }


    fun selectTab(tab: OsintTab) {
        _activeTab.value = tab
    }

    fun onSearchQueryChanged(query: String) {
        _searchQuery.value = query
        if (query.length >= 2) {
            _isSearching.value = true
            viewModelScope.launch {
                delay(300) // Debounce
                val results = repository.searchCities(query)
                _searchResults.value = results
                _isSearching.value = false
            }
        } else {
            _searchResults.value = emptyList()
            _isSearching.value = false
        }
    }

    fun selectCity(city: CityLocation) {
        _selectedCity.value = city
        _searchQuery.value = ""
        _searchResults.value = emptyList()
        _sitrep.value = null // Invalidate previous SITREP
        loadTelemetryForCurrentCity()
        updateTacticalDossier()
    }

    fun loadTelemetryForCurrentCity() {
        val city = _selectedCity.value
        _isLoading.value = true
        viewModelScope.launch {
            try {
                val atmosphere = repository.getAtmosphericTelemetry(city.latitude, city.longitude)
                _atmosphericTelemetry.value = atmosphere

                val iss = repository.getIssTelemetry(city.latitude, city.longitude)
                _satelliteTelemetry.value = iss

                val quakes = repository.getRecentEarthquakes(city.latitude, city.longitude)
                _earthquakes.value = quakes

                val nearestQuake = quakes.firstOrNull()
                val score = repository.computeThreatIndex(
                    cloudCover = atmosphere.cloudCoverPercent,
                    windGusts = atmosphere.windGustsKmh,
                    nearestQuakeDistanceKm = nearestQuake?.distanceToTargetKm ?: 9999.0,
                    nearestQuakeMag = nearestQuake?.magnitude ?: 0.0
                )
                _threatIndex.value = score
            } catch (e: Exception) {
                // Keep resilient
            } finally {
                _isLoading.value = false
            }
        }
    }

    private fun startSatelliteLiveTracking() {
        satelliteTrackingJob?.cancel()
        satelliteTrackingJob = viewModelScope.launch {
            while (isActive) {
                val city = _selectedCity.value
                val iss = repository.getIssTelemetry(city.latitude, city.longitude)
                _satelliteTelemetry.value = iss
                delay(7000) // update satellite telemetry every 7 seconds
            }
        }
    }

    fun generateTacticalSitrep() {
        val city = _selectedCity.value
        val atmo = _atmosphericTelemetry.value ?: return
        val sat = _satelliteTelemetry.value
        val quakes = _earthquakes.value
        val nearestQuake = quakes.firstOrNull()
        val nearestQuakeStr = if (nearestQuake != null) {
            "M${nearestQuake.magnitude} in ${nearestQuake.place} (${nearestQuake.distanceToTargetKm.toInt()} km entfernt)"
        } else "Keine nennenswerten seismischen Erschütterungen im Umkreis von 2000 km"

        _isGeneratingSitrep.value = true
        viewModelScope.launch {
            val report = GeminiAiService.generateSitrep(
                cityName = city.name,
                country = city.country,
                lat = city.latitude,
                lon = city.longitude,
                weatherDesc = atmo.weatherDescription,
                cloudCover = atmo.cloudCoverPercent,
                pressure = atmo.surfacePressureHpa,
                windKmh = atmo.windSpeedKmh,
                nearestQuakeInfo = nearestQuakeStr,
                satelliteDistanceKm = sat?.distanceToTargetKm ?: 0.0,
                threatIndex = _threatIndex.value
            )
            val (sanitizedReport, audit) = HallunoxEngine.auditDossierAndSitrep(
                rawSitrep = report,
                city = city,
                isAiGenerated = true
            )
            _sitrep.value = sanitizedReport
            _hallunoxAudit.value = audit
            val currentDossier = _tacticalDossier.value
            if (currentDossier != null) {
                _tacticalDossier.value = currentDossier.copy(
                    sitrepSummary = sanitizedReport,
                    isAiEnhanced = true,
                    hallunoxVerification = audit
                )
            }
            _isGeneratingSitrep.value = false
        }
    }

    fun sendTerminalQuery(query: String) {
        if (query.isBlank()) return
        val currentCity = _selectedCity.value
        val atmo = _atmosphericTelemetry.value
        val sat = _satelliteTelemetry.value

        val userMsg = TerminalMessage(sender = "OPERATOR", text = query.trim())
        _terminalMessages.value = _terminalMessages.value + userMsg

        val contextInfo = "Target: ${currentCity.name}, ${currentCity.country} (Lat: ${currentCity.latitude}, Lon: ${currentCity.longitude}). Weather: ${atmo?.weatherDescription}, Cloud: ${atmo?.cloudCoverPercent}%. Satellite Distance: ${sat?.distanceToTargetKm?.toInt()} km. Threat Index: ${_threatIndex.value}/100."

        _isTerminalProcessing.value = true
        viewModelScope.launch {
            val rawResponse = GeminiAiService.queryOsintTerminal(query.trim(), contextInfo)
            val (sanitizedResponse, audit) = HallunoxEngine.auditTerminalResponse(
                userQuery = query.trim(),
                rawAiResponse = rawResponse,
                city = currentCity
            )
            _hallunoxAudit.value = audit
            val aiMsg = TerminalMessage(sender = "AI_ANALYST", text = sanitizedResponse)
            _terminalMessages.value = _terminalMessages.value + aiMsg
            _isTerminalProcessing.value = false
        }
    }

    fun toggleSaveTarget() {
        val city = _selectedCity.value
        viewModelScope.launch {
            val isSaved = savedTargets.value.any { it.name == city.name }
            if (isSaved) {
                repository.removeTarget(city.name)
            } else {
                repository.saveTarget(city)
            }
        }
    }

    fun selectFutureHorizon(years: Int) {
        _selectedFutureHorizon.value = years
        _customAiScenario.value = null
    }

    fun selectFutureScope(scope: PredictionScope) {
        _selectedFutureScope.value = scope
        _customAiScenario.value = null
    }

    fun getProjectionsForCurrentSelection(): List<FutureProjection> {
        return FutureScenarioRepository.generateProjections(
            city = _selectedCity.value,
            horizonYears = _selectedFutureHorizon.value,
            scope = _selectedFutureScope.value
        )
    }

    fun generateAiFutureScenario() {
        val city = _selectedCity.value
        val horizon = _selectedFutureHorizon.value
        val scope = _selectedFutureScope.value

        _isGeneratingAiScenario.value = true
        viewModelScope.launch {
            val scenario = GeminiAiService.generateFutureSimulationScenario(
                cityName = city.name,
                country = city.country,
                horizonYears = horizon,
                scope = scope
            )
            _customAiScenario.value = scenario
            _isGeneratingAiScenario.value = false
        }
    }

    override fun onCleared() {
        super.onCleared()
        satelliteTrackingJob?.cancel()
    }
}

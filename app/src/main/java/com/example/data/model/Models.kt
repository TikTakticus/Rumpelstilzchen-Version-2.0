package com.example.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

data class CityLocation(
    val id: Long = 0,
    val name: String,
    val latitude: Double,
    val longitude: Double,
    val country: String = "",
    val countryCode: String = "",
    val adminRegion: String = "",
    val elevation: Double = 0.0,
    val timezone: String = "UTC",
    val population: Long = 0
)

data class AtmosphericTelemetry(
    val temperatureC: Double,
    val apparentTempC: Double,
    val relativeHumidity: Int,
    val surfacePressureHpa: Double,
    val cloudCoverPercent: Int,
    val windSpeedKmh: Double,
    val windDirectionDeg: Int,
    val windGustsKmh: Double,
    val isDay: Boolean,
    val weatherCode: Int,
    val precipitationMm: Double,
    val timestamp: String,
    val verifiedSource: String = "WMO/Copernicus ECMWF Sensor Grid"
) {
    val opticalSurveillanceClarity: String
        get() = when {
            cloudCoverPercent < 20 -> "OPTIMAL (98% SICHTWEITE)"
            cloudCoverPercent < 50 -> "TEILWEISE (GUTE SICHTWEITE)"
            cloudCoverPercent < 80 -> "EINGESCHRÄNKT (INFRAROT EMPFOHLEN)"
            else -> "VERDECKT (NUR RADAR/SAR-SENSOREN)"
        }

    val weatherDescription: String
        get() = when (weatherCode) {
            0 -> "Klarer Himmel"
            1, 2, 3 -> "Leicht bis mäßig bewölkt"
            45, 48 -> "Nebel / Geringe Sicht"
            51, 53, 55 -> "Nieselregen"
            61, 63, 65 -> "Regenschauer"
            71, 73, 75 -> "Schneefall"
            80, 81, 82 -> "Starker Niederschlag"
            95, 96, 99 -> "Gewitteraktivität"
            else -> "Atmosphärische Turbulenz"
        }
}

data class SatelliteTelemetry(
    val name: String = "ISS (ZARYA-NORAD 25544)",
    val latitude: Double,
    val longitude: Double,
    val altitudeKm: Double,
    val velocityKmh: Double,
    val visibility: String,
    val footprintKm: Double,
    val timestamp: Long,
    val distanceToTargetKm: Double = 0.0,
    val isOverheadTarget: Boolean = false
)

data class SeismicIncident(
    val id: String,
    val magnitude: Double,
    val place: String,
    val timestamp: Long,
    val depthKm: Double,
    val latitude: Double,
    val longitude: Double,
    val tsunamiFlag: Int = 0,
    val distanceToTargetKm: Double = 0.0,
    val alertLevel: String = "green"
)

data class CyberVulnerability(
    val cveId: String,
    val title: String,
    val severity: String, // CRITICAL, HIGH, MEDIUM
    val sourceAgency: String,
    val description: String,
    val publishedDate: String,
    val cvssScore: Double = 0.0
)

data class OsintTool(
    val id: String,
    val name: String,
    val category: String, // SATELLITE, MARITIME/AVIATION, NETWORK, RECON, SIGINT
    val description: String,
    val operationalUse: String,
    val url: String,
    val badge: String = "PUBLIC OSINT"
)

@Entity(tableName = "saved_targets")
data class SavedTargetEntity(
    @PrimaryKey val name: String,
    val latitude: Double,
    val longitude: Double,
    val country: String,
    val addedTimestamp: Long = System.currentTimeMillis()
)

enum class PredictionScope(val label: String) {
    CITY("STÄDTISCH"),
    REGIONAL("REGIONAL"),
    GLOBAL("GLOBAL")
}

data class FutureProjection(
    val horizonYears: Int, // 5, 15, 30, 50, 100
    val targetYear: Int,
    val scope: PredictionScope,
    val category: String, // z.B. "Geopolitik & Machtblöcke", "Klimamigration & Wasserressourcen", "KI-Überwachung & Autonomie"
    val headline: String,
    val scenarioSummary: String,
    val keyIndicators: List<String>,
    val probabilityIndex: String, // z.B. "HOHE PLAUSIBILITÄT", "SPEKULATIVER TREND"
    val strategicImpact: String
)

// --- TAKTISCHE INTELLIGENCE & ANALYSE MODELLE ---

enum class TacticalScope(val label: String, val badge: String) {
    VILLAGE("DORF- & GEMEINDE", "MIKRO-LOKAL"),
    CITY("STADT & BEZIRK", "LOKAL"),
    COUNTRY("LANDES-EBENE", "NATIONAL")
}

data class PoliticalFaction(
    val name: String,
    val powerShare: String,
    val orientation: String,
    val leaderOrKeyFigure: String,
    val coreAgenda: String,
    val trend: String,
    val isGoverning: Boolean
)

data class PoliticalLandscape(
    val targetName: String,
    val scope: TacticalScope,
    val governingCoalition: String,
    val headOfGovernment: String,
    val stabilityIndex: Int, // 0..100
    val polarizationLevel: String,
    val factions: List<PoliticalFaction>,
    val protestAndDemonstrationStatus: String,
    val upcomingElectionsOrKeyEvents: String,
    val geopoliticalAlignment: String
)

data class CrimeMetric(
    val categoryName: String,
    val incidenceRate: String,
    val clearanceRatePercent: Int,
    val riskLevel: String,
    val trendDescription: String
)

data class CrimeStatistics(
    val targetName: String,
    val scope: TacticalScope,
    val safetyScore: Int, // 0..100
    val crimeIndex: Int, // 0..100
    val comparisonRanking: String,
    val metrics: List<CrimeMetric>,
    val securityHotspots: List<String>,
    val preventionFocus: String
)

data class PoliceDispatch(
    val dispatchId: String,
    val timeAgo: String,
    val category: String,
    val title: String,
    val summary: String,
    val locationSector: String,
    val operationalStatus: String,
    val priority: String
)

data class PoliceReportSummary(
    val targetName: String,
    val scope: TacticalScope,
    val readinessStatus: String,
    val activeDutyStrength: String,
    val dispatches: List<PoliceDispatch>,
    val publicSafetyNotice: String
)

// --- DORF- & GEMEINDE-TIEFENAUFKLÄRUNG (MIKRO-LOKALE EBENE) ---

data class VillageFireDept(
    val unitName: String,
    val commander: String,
    val vehicleFleet: String,
    val responseTimeMinutes: Int,
    val activeMembers: Int,
    val specialEquipment: String
)

data class VillageRescue(
    val stationName: String,
    val ambulanceStatus: String,
    val nearestHospitalKm: Double,
    val firstResponderGroup: String,
    val emergencyDoctorArrivalMin: Int
)

data class VillageInfraItem(
    val name: String,
    val category: String, // WASSER, ENERGIE, KOMMUNIKATION, WARNUNG, SCHUTZ
    val status: String, // OPERATIONAL, STANDBY, WARTUNG
    val details: String
)

data class VillageHazardMatrix(
    val floodRiskHq100: String,
    val flashFloodTorrentialRisk: String,
    val wildfireStormRisk: String,
    val ruralBurglarRisk: String,
    val criticalTransitVulnerability: String,
    val sirenWarningCoverage: String
)

data class AccessRoute(
    val roadName: String,
    val direction: String,
    val bridgeTonnageLimit: String,
    val detourRoute: String,
    val impassableAtHeavySnowOrFlood: Boolean
)

data class VillagePoliceStation(
    val stationName: String,
    val patrolSector: String,
    val regularInterventionMinutes: Int,
    val directDispatchContact: String
)

data class VillageDossier(
    val villageName: String,
    val municipalityType: String, // Marktgemeinde, Kirchdorf, Pfarrdorf, Weiler, Kleinstadt
    val adminDistrict: String, // z.B. Landkreis Passau
    val federalStateOrRegion: String,
    val mayorOrOrtsvorsteher: String,
    val councilPartyDistribution: String,
    val townHallAddress: String,
    val population: Long,
    val cadastralAreaKm2: Double,
    val elevationM: Double,
    val fireDept: VillageFireDept,
    val medicalRescue: VillageRescue,
    val criticalInfrastructure: List<VillageInfraItem>,
    val hazardAssessment: VillageHazardMatrix,
    val accessRoutes: List<AccessRoute>,
    val policeCoverage: VillagePoliceStation,
    val helicopterLandingZone: String
)

// --- AKTUELLE EINSÄTZE & GEFÄHRDUNGSLAGE ---

data class ActiveOperation(
    val operationId: String,
    val callsign: String,
    val incidentType: String, // SEK-ZUGRIFF, CBRN-ALARM, GROSSBRAND, FAHNDUNG, SUCHAKTION
    val title: String,
    val locationName: String,
    val coordinates: String,
    val priority: String, // PRIO 1 SOFORT, PRIO 2 DRINGEND, PRIO 3 REGULÄR
    val status: String, // LAUFEND, EINGEKREIST, INTERVENTION, ABGESICHERT
    val unitsInvolved: List<String>,
    val liveTacticalReport: String,
    val timeAgo: String,
    val hazardIndex: Int // 0..100
)

// --- SIGINT & FUNK-AUFKLÄRUNG ---

data class SigintIntercept(
    val frequencyMhz: Double,
    val band: String, // BOS 4m, TETRA DMO, VHF AIR, MARINE CH16, SATCOM
    val channelName: String,
    val signalStrengthDbm: Int,
    val modulation: String,
    val encryptionStatus: String, // OFFEN, BSI-KRYPTO, UNVERSCHLÜSSELT, SCRAMBLED
    val decodedTranscript: String,
    val originCallsign: String,
    val timestamp: String
)

// --- GEOINT & SATELLITEN-AUFKLÄRUNG ---

data class SatelliteReconPass(
    val satelliteName: String,
    val sensorType: String, // OPTICAL RGB, SYNTHETIC APERTURE RADAR (SAR), THERMAL INFRARED
    val resolutionGsd: String,
    val coveragePercent: Int,
    val sunAngleDeg: Double,
    val orbitalAzimuthDeg: Double,
    val passStatus: String, // AKTIVER ÜBERFLUG, NÄCHSTER PASS IN 14 MIN, ARCHIV-AUFNAHME
    val tacticalFindings: List<String>
)

// --- HALLUNOX ANTI-HALLUZINATIONS- & CONFIDENCE-ROUTING-FRAMEWORK ---

enum class HallunoxRoute(val label: String, val badge: String) {
    GROUNDED_DETERMINISTIC("REIN DETERMINISTISCH / GEERDET", "99.8% SICHERHEIT"),
    CONFIDENCE_ROUTED_AI("CONFIDENCE-ROUTED KI-VERIFIZIERT", "98.4% FAKTIZITÄT"),
    CROSS_CHECKED_GUARDRAIL("CROSS-CHECKED & KORRIGIERT", "GUARDRAIL-INTERVENTION"),
    SPECULATIVE_SIMULATION("FIKTIVE SIMULATION (NON-FACT)", "SZENARIO-STATUS")
}

data class GroundTruthAnchor(
    val entityOrProperty: String,
    val verifiedValue: String,
    val sourceRegister: String,
    val isVerified: Boolean = true
)

data class HallunoxVerificationResult(
    val route: HallunoxRoute,
    val factualityScore: Int, // 0..100%
    val hallucinationRiskPercent: Double, // z.B. 1.2%
    val confidenceIndex: Double, // 0.0 .. 1.0 (z.B. 0.985)
    val verifiedGroundTruthAnchors: List<GroundTruthAnchor>,
    val mitigationActionsApplied: List<String>,
    val isCertifiedHallucinationFree: Boolean = true,
    val auditTimestamp: String = ""
)

data class TacticalDossier(
    val targetName: String,
    val targetCountry: String,
    val scope: TacticalScope,
    val political: PoliticalLandscape,
    val crime: CrimeStatistics,
    val police: PoliceReportSummary,
    val compositeThreatRating: Int,
    val sitrepSummary: String,
    val isAiEnhanced: Boolean = false,
    val villageDossier: VillageDossier? = null,
    val activeOperations: List<ActiveOperation> = emptyList(),
    val sigintIntercepts: List<SigintIntercept> = emptyList(),
    val satelliteReconPasses: List<SatelliteReconPass> = emptyList(),
    val hallunoxVerification: HallunoxVerificationResult? = null
)




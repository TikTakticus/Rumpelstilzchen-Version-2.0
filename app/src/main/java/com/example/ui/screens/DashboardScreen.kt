package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Air
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Cloud
import androidx.compose.material.icons.filled.Compress
import androidx.compose.material.icons.filled.Grain
import androidx.compose.material.icons.filled.Psychology
import androidx.compose.material.icons.filled.Satellite
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.Thermostat
import androidx.compose.material.icons.filled.Timeline
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.AtmosphericTelemetry
import com.example.data.model.CityLocation
import com.example.data.model.SatelliteTelemetry
import com.example.data.model.SeismicIncident
import com.example.ui.components.DefconThreatGauge
import com.example.ui.components.TacticalWorldMap
import com.example.ui.components.TelemetryMetricTile
import com.example.ui.theme.AlertAmber
import com.example.ui.theme.CriticalRed
import com.example.ui.theme.CyberBlack
import com.example.ui.theme.CyberCardBg
import com.example.ui.theme.CyberCardBorder
import com.example.ui.theme.NeonCyan
import com.example.ui.theme.NeonEmerald
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.viewmodel.OsintTab
import com.example.ui.viewmodel.TacticalSubTab
import java.util.Locale

@Composable
fun DashboardScreen(
    currentCity: CityLocation,
    atmosphere: AtmosphericTelemetry?,
    satellite: SatelliteTelemetry?,
    earthquakes: List<SeismicIncident>,
    threatIndex: Int,
    onNavigateTab: (OsintTab) -> Unit,
    onNavigateTacticalSubTab: ((TacticalSubTab) -> Unit)? = null,
    onGenerateSitrep: () -> Unit,
    modifier: Modifier = Modifier
) {
    val scrollState = rememberScrollState()

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(CyberBlack)
            .verticalScroll(scrollState)
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // 1. Tactical World Map with Radar Sweep
        TacticalWorldMap(
            targetCity = currentCity,
            satellite = satellite,
            earthquakes = earthquakes
        )

        // 2. DEFCON Threat Level Gauge
        DefconThreatGauge(threatIndex = threatIndex)

        // 2b. Intelligence & Reconnaissance Quick Suite
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(8.dp))
                .background(Color(0xFF071220))
                .border(1.dp, NeonCyan.copy(alpha = 0.6f), RoundedCornerShape(8.dp))
                .padding(12.dp)
                .testTag("intelligence_suite_launcher")
        ) {
            Column {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(8.dp)
                                .clip(CircleShape)
                                .background(NeonCyan)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "GEHEIMDIENST- & AUFKLÄRUNGS-SUITE",
                            color = NeonCyan,
                            fontSize = 11.sp,
                            fontFamily = FontFamily.Monospace,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 0.5.sp
                        )
                    }

                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(3.dp))
                            .background(NeonCyan.copy(alpha = 0.2f))
                            .padding(horizontal = 6.dp, vertical = 2.dp)
                    ) {
                        Text(
                            text = "BND-OSINT LEVEL 5",
                            color = NeonCyan,
                            fontSize = 8.sp,
                            fontFamily = FontFamily.Monospace,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }

                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = "Tiefenaufklärung für ${currentCity.name} und jedes Dorf weltweit: Kataster, Rettungskräfte, Live-Einsätze, Funküberwachung & Satelliten-Radar.",
                    color = TextSecondary,
                    fontSize = 10.sp,
                    lineHeight = 14.sp
                )

                Spacer(modifier = Modifier.height(10.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    QuickTacticalButton(
                        title = "DORF-DOSSIER",
                        subtitle = "Bürgermeister, FFW, Schutz",
                        badge = "MIKRO",
                        color = NeonEmerald,
                        modifier = Modifier.weight(1f),
                        onClick = {
                            if (onNavigateTacticalSubTab != null) {
                                onNavigateTacticalSubTab(TacticalSubTab.VILLAGE_RECON)
                            } else {
                                onNavigateTab(OsintTab.AI_SITREP)
                            }
                        }
                    )

                    QuickTacticalButton(
                        title = "LIVE-EINSÄTZE",
                        subtitle = "Sonderlagen, SEK, Brand",
                        badge = "ALARM",
                        color = CriticalRed,
                        modifier = Modifier.weight(1f),
                        onClick = {
                            if (onNavigateTacticalSubTab != null) {
                                onNavigateTacticalSubTab(TacticalSubTab.ACTIVE_OPS)
                            } else {
                                onNavigateTab(OsintTab.AI_SITREP)
                            }
                        }
                    )
                }

                Spacer(modifier = Modifier.height(8.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    QuickTacticalButton(
                        title = "SIGINT-SCANNER",
                        subtitle = "BOS, TETRA, Flugfunk",
                        badge = "FUNK",
                        color = Color(0xFF00E5FF),
                        modifier = Modifier.weight(1f),
                        onClick = {
                            if (onNavigateTacticalSubTab != null) {
                                onNavigateTacticalSubTab(TacticalSubTab.SIGINT_RECON)
                            } else {
                                onNavigateTab(OsintTab.AI_SITREP)
                            }
                        }
                    )

                    QuickTacticalButton(
                        title = "GEOINT SATELLIT",
                        subtitle = "SAR-Radar & Multispektral",
                        badge = "ORBIT",
                        color = Color(0xFFD500F9),
                        modifier = Modifier.weight(1f),
                        onClick = {
                            if (onNavigateTacticalSubTab != null) {
                                onNavigateTacticalSubTab(TacticalSubTab.SATELLITE_RECON)
                            } else {
                                onNavigateTab(OsintTab.AI_SITREP)
                            }
                        }
                    )
                }

                Spacer(modifier = Modifier.height(8.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    QuickTacticalButton(
                        title = "HALLUNOX GUARD",
                        subtitle = "Fakten-Grounding & Audit",
                        badge = "VERIFIZIERT",
                        color = Color(0xFF00E676),
                        modifier = Modifier.weight(1f),
                        onClick = {
                            if (onNavigateTacticalSubTab != null) {
                                onNavigateTacticalSubTab(TacticalSubTab.HALLUNOX)
                            } else {
                                onNavigateTab(OsintTab.AI_SITREP)
                            }
                        }
                    )

                    QuickTacticalButton(
                        title = "SPRACH-ERUIERUNG",
                        subtitle = "OSINT Dialekt- & Textanalyse",
                        badge = "LINGUA",
                        color = AlertAmber,
                        modifier = Modifier.weight(1f),
                        onClick = {
                            onNavigateTab(OsintTab.ARSENAL)
                        }
                    )
                }
            }
        }

        // 3. Telemetry Grid Section Header
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(
                    text = "VERIFIZIERTE ECHTZEIT-TELEMETRIESENSOREN",
                    color = NeonCyan,
                    fontSize = 11.sp,
                    fontFamily = FontFamily.Monospace,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 1.sp
                )
                Text(
                    text = "STATUS: SYNCHRONISIERT ZUR TAGESZEIT // SENSORIK AKTIV",
                    color = NeonEmerald,
                    fontSize = 9.sp,
                    fontFamily = FontFamily.Monospace,
                    fontWeight = FontWeight.SemiBold
                )
            }
            Text(
                text = "ECMWF/WMO LIVE",
                color = TextMuted,
                fontSize = 9.sp,
                fontFamily = FontFamily.Monospace
            )
        }

        // 4. Key Atmospheric & Sensor Tiles (2x2 Grid)
        if (atmosphere != null) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                TelemetryMetricTile(
                    title = "BODENTEMPERATUR",
                    value = String.format(Locale.US, "%.1f", atmosphere.temperatureC),
                    unit = "°C",
                    statusBadge = atmosphere.weatherDescription,
                    badgeColor = NeonCyan,
                    icon = Icons.Default.Thermostat,
                    modifier = Modifier.weight(1f)
                )
                TelemetryMetricTile(
                    title = "OBERFLÄCHENDRUCK",
                    value = String.format(Locale.US, "%.1f", atmosphere.surfacePressureHpa),
                    unit = "hPa",
                    statusBadge = if (atmosphere.surfacePressureHpa < 1005.0) "TIEFER GRADIENT" else "STABIL",
                    badgeColor = if (atmosphere.surfacePressureHpa < 1005.0) AlertAmber else NeonEmerald,
                    icon = Icons.Default.Compress,
                    modifier = Modifier.weight(1f)
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                TelemetryMetricTile(
                    title = "WOLKENBEDECKUNG",
                    value = "${atmosphere.cloudCoverPercent}",
                    unit = "%",
                    statusBadge = if (atmosphere.cloudCoverPercent < 30) "KLAR" else "BEDECKT",
                    badgeColor = if (atmosphere.cloudCoverPercent < 30) NeonEmerald else AlertAmber,
                    icon = Icons.Default.Cloud,
                    modifier = Modifier.weight(1f)
                )
                TelemetryMetricTile(
                    title = "WINDVEKTOR",
                    value = String.format(Locale.US, "%.0f", atmosphere.windSpeedKmh),
                    unit = "km/h",
                    statusBadge = "BÖEN ${atmosphere.windGustsKmh.toInt()}",
                    badgeColor = if (atmosphere.windGustsKmh > 50) CriticalRed else NeonCyan,
                    icon = Icons.Default.Air,
                    modifier = Modifier.weight(1f)
                )
            }

            // Optical Surveillance Assessment Banner & Live Satellite Recon Portal
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(8.dp))
                    .background(CyberCardBg)
                    .border(1.dp, CyberCardBorder, RoundedCornerShape(8.dp))
                    .clickable { onNavigateTab(OsintTab.ORBITAL) }
                    .padding(12.dp)
            ) {
                Column {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Default.Visibility,
                                contentDescription = null,
                                tint = NeonCyan,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "SATELLITEN-AUFKLÄRUNGSFENSTER // BILD-FEED",
                                color = TextPrimary,
                                fontSize = 11.sp,
                                fontFamily = FontFamily.Monospace,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(3.dp))
                                .background(
                                    if (atmosphere.cloudCoverPercent < 40) NeonEmerald.copy(alpha = 0.15f)
                                    else AlertAmber.copy(alpha = 0.15f)
                                )
                                .padding(horizontal = 6.dp, vertical = 2.dp)
                        ) {
                            Text(
                                text = atmosphere.opticalSurveillanceClarity,
                                color = if (atmosphere.cloudCoverPercent < 40) NeonEmerald else AlertAmber,
                                fontSize = 9.sp,
                                fontWeight = FontWeight.Bold,
                                fontFamily = FontFamily.Monospace
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = if (atmosphere.cloudCoverPercent < 30)
                            "Atmosphärische Bedingungen über ${currentCity.name} sind optimal für hochauflösende 0,3m optische Aufklärung (Maxar/Sentinel-2). Minimale Infrarot-Dämpfung. Tippen zum Öffnen der Live-Satellitenbilder."
                        else
                            "Wolkendecke über ${currentCity.name}. Synthetic Aperture Radar (SAR) oder thermische Infrarot-Sensoren aktivierbar. Tippen für Multispektral- & SAR-Satellitenansicht.",
                        color = TextSecondary,
                        fontSize = 11.sp,
                        lineHeight = 16.sp
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "🛰️ ECHTE SATELLITENBILDER (SENTINEL / ARCGIS / NASA)",
                            color = NeonCyan,
                            fontSize = 9.sp,
                            fontFamily = FontFamily.Monospace,
                            fontWeight = FontWeight.Bold
                        )
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(3.dp))
                                .background(NeonCyan.copy(alpha = 0.2f))
                                .border(1.dp, NeonCyan, RoundedCornerShape(3.dp))
                                .padding(horizontal = 6.dp, vertical = 2.dp)
                        ) {
                            Text(
                                text = "SATELLITEN-FEED ÖFFNEN ▸",
                                color = NeonCyan,
                                fontSize = 9.sp,
                                fontWeight = FontWeight.Black,
                                fontFamily = FontFamily.Monospace
                            )
                        }
                    }
                }
            }
        }

        // 5. Orbital Intercept Card
        if (satellite != null) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(8.dp))
                    .background(CyberCardBg)
                    .border(1.dp, CyberCardBorder, RoundedCornerShape(8.dp))
                    .clickable { onNavigateTab(OsintTab.ORBITAL) }
                    .padding(12.dp)
            ) {
                Column {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Default.Satellite,
                                contentDescription = null,
                                tint = NeonCyan,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "AKTIVER ORBITAL-ABFANGKURS",
                                color = NeonCyan,
                                fontSize = 11.sp,
                                fontFamily = FontFamily.Monospace,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        Text(
                            text = "${satellite.distanceToTargetKm.toInt()} KM ZUM ZIEL",
                            color = AlertAmber,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            fontFamily = FontFamily.Monospace
                        )
                    }
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "NORAD 25544 umkreist die Erde in ${satellite.altitudeKm.toInt()} km Höhe mit einer Geschwindigkeit von ${satellite.velocityKmh.toInt()} km/h. Sensorabdeckung: ${satellite.footprintKm.toInt()} km.",
                        color = TextSecondary,
                        fontSize = 11.sp
                    )
                }
            }
        }

        // 6. Seismic Proximity Card
        val nearestQuake = earthquakes.firstOrNull()
        if (nearestQuake != null) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(8.dp))
                    .background(CyberCardBg)
                    .border(1.dp, CyberCardBorder, RoundedCornerShape(8.dp))
                    .clickable { onNavigateTab(OsintTab.SEISMIC) }
                    .padding(12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Default.Warning,
                                contentDescription = null,
                                tint = CriticalRed,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "NÄCHSTGELEGENE SEISMISCHE STÖRUNG",
                                color = CriticalRed,
                                fontSize = 10.sp,
                                fontFamily = FontFamily.Monospace,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = "${nearestQuake.place} (M${nearestQuake.magnitude})",
                            color = TextPrimary,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "Tiefe ${nearestQuake.depthKm.toInt()} km | Distanz: ${nearestQuake.distanceToTargetKm.toInt()} km",
                            color = TextMuted,
                            fontSize = 10.sp,
                            fontFamily = FontFamily.Monospace
                        )
                    }
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(4.dp))
                            .background(CriticalRed.copy(alpha = 0.2f))
                            .padding(horizontal = 8.dp, vertical = 4.dp)
                    ) {
                        Text(
                            text = "M${nearestQuake.magnitude}",
                            color = CriticalRed,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Black,
                            fontFamily = FontFamily.Monospace
                        )
                    }
                }
            }
        }

        // 7. Fictional Future Projections Quick Access Card
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(8.dp))
                .background(CyberCardBg)
                .border(1.dp, Color(0xFF1E3A6E), RoundedCornerShape(8.dp))
                .clickable { onNavigateTab(OsintTab.FUTURE) }
                .padding(12.dp)
                .testTag("future_projections_dashboard_card")
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.AutoAwesome,
                            contentDescription = null,
                            tint = NeonCyan,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "FIKTIVE ZUKUNFTS-SZENARIEN (5-100 JAHRE)",
                            color = NeonCyan,
                            fontSize = 11.sp,
                            fontFamily = FontFamily.Monospace,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = "Städtische, regionale & globale Modellrechnungen für ${currentCity.name} und die Welt.",
                        color = TextSecondary,
                        fontSize = 11.sp
                    )
                    Text(
                        text = "⚠️ AUSDRÜCKLICH FIKTIVE LANGZEIT-SIMULATIONEN",
                        color = AlertAmber,
                        fontSize = 9.sp,
                        fontFamily = FontFamily.Monospace,
                        fontWeight = FontWeight.Bold
                    )
                }
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(4.dp))
                        .background(Color(0xFF1E3A6E))
                        .padding(horizontal = 8.dp, vertical = 6.dp)
                ) {
                    Text(
                        text = "ÖFFNEN ▸",
                        color = NeonCyan,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        fontFamily = FontFamily.Monospace
                    )
                }
            }
        }

        // 8. Tactical AI SITREP Trigger Action
        Button(
            onClick = {
                onGenerateSitrep()
                onNavigateTab(OsintTab.AI_SITREP)
            },
            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp)
                .testTag("generate_sitrep_action_btn"),
            colors = ButtonDefaults.buttonColors(
                containerColor = NeonCyan,
                contentColor = CyberBlack
            ),
            shape = RoundedCornerShape(8.dp)
        ) {
            Icon(
                imageVector = Icons.Default.Psychology,
                contentDescription = null,
                modifier = Modifier.size(18.dp)
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = "TAKTIK-KI LAGEBERICHT ERSTELLEN",
                fontWeight = FontWeight.Black,
                fontSize = 12.sp,
                fontFamily = FontFamily.Monospace,
                letterSpacing = 1.sp
            )
        }

        Spacer(modifier = Modifier.height(16.dp))
    }
}

@Composable
private fun QuickTacticalButton(
    title: String,
    subtitle: String,
    badge: String,
    color: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(6.dp))
            .background(Color(0xFF0C1B2E))
            .border(1.dp, color.copy(alpha = 0.5f), RoundedCornerShape(6.dp))
            .clickable(onClick = onClick)
            .padding(10.dp)
    ) {
        Column {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = title,
                    color = color,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    fontFamily = FontFamily.Monospace
                )
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(3.dp))
                        .background(color.copy(alpha = 0.2f))
                        .padding(horizontal = 4.dp, vertical = 1.dp)
                ) {
                    Text(
                        text = badge,
                        color = color,
                        fontSize = 7.sp,
                        fontWeight = FontWeight.Bold,
                        fontFamily = FontFamily.Monospace
                    )
                }
            }
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = subtitle,
                color = TextSecondary,
                fontSize = 9.sp,
                lineHeight = 12.sp
            )
        }
    }
}


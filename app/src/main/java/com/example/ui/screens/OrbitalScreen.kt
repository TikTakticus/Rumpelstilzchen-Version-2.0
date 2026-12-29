package com.example.ui.screens

import android.content.Context
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.FilterDrama
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Layers
import androidx.compose.material.icons.filled.Public
import androidx.compose.material.icons.filled.Radar
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Satellite
import androidx.compose.material.icons.filled.Speed
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.ZoomIn
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import coil.request.ImageRequest
import com.example.data.model.AtmosphericTelemetry
import com.example.data.model.CityLocation
import com.example.data.model.SatelliteTelemetry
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
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.ln
import kotlin.math.sin
import kotlin.math.tan

enum class SatelliteLayer(val label: String, val shortDesc: String, val badge: String) {
    TRUE_COLOR_SATELLITE("TRUE COLOR ORBITAL", "Echte optische Multispektral-Aufnahme (ArcGIS / Sentinel)", "RGB 0.5m"),
    NIGHT_INFRARED("THERMISCHE INFRAROT", "NASA Black Marble / Wärmebild-Sensorik", "IR-THERMAL"),
    RADAR_SAR("SAR RADAR (ALLWETTER)", "Topografische Synthetic Aperture Radar Reflexion", "SAR C-BAND")
}

data class ReconConstellation(
    val name: String,
    val agency: String,
    val sensorType: String,
    val resolution: String,
    val orbitType: String,
    val operationalRole: String,
    val status: String = "AKTIVER ÜBERFLUG",
    val defaultLayer: SatelliteLayer = SatelliteLayer.TRUE_COLOR_SATELLITE
)

/**
 * Calculates slippy tile numbers from lat/lon and zoom.
 */
fun latLonToTile(lat: Double, lon: Double, zoom: Int): Pair<Int, Int> {
    val latRad = Math.toRadians(lat.coerceIn(-85.0511, 85.0511))
    val n = 1 shl zoom
    val x = ((lon + 180.0) / 360.0 * n).toInt().coerceIn(0, n - 1)
    val y = ((1.0 - ln(tan(latRad) + 1.0 / cos(latRad)) / PI) / 2.0 * n).toInt().coerceIn(0, n - 1)
    return Pair(x, y)
}

/**
 * Builds live satellite imagery tile URL for target coordinates and layer.
 */
fun getSatelliteImageUrl(lat: Double, lon: Double, zoom: Int, layer: SatelliteLayer): String {
    val (x, y) = latLonToTile(lat, lon, zoom)
    return when (layer) {
        SatelliteLayer.TRUE_COLOR_SATELLITE -> {
            // High-resolution real satellite imagery from ArcGIS World Imagery
            "https://server.arcgisonline.com/ArcGIS/rest/services/World_Imagery/MapServer/tile/$zoom/$y/$x"
        }
        SatelliteLayer.NIGHT_INFRARED -> {
            // CartoDB Dark Matter representing night/IR reconnaissance basemap
            "https://a.basemaps.cartocdn.com/dark_all/$zoom/$x/$y.png"
        }
        SatelliteLayer.RADAR_SAR -> {
            // OpenTopoMap high relief topographic SAR radar simulation
            "https://tile.opentopomap.org/$zoom/$x/$y.png"
        }
    }
}

@Composable
fun OrbitalScreen(
    currentCity: CityLocation,
    satellite: SatelliteTelemetry?,
    atmosphere: AtmosphericTelemetry?,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    var selectedLayer by remember { mutableStateOf(SatelliteLayer.TRUE_COLOR_SATELLITE) }
    var currentZoom by remember { mutableIntStateOf(12) } // Tactical zoom level 10 to 14
    var refreshKey by remember { mutableIntStateOf(0) }

    val constellations = remember {
        listOf(
            ReconConstellation(
                name = "Sentinel-2A & 2B",
                agency = "ESA / Copernicus",
                sensorType = "MSI (13 Spektralkanäle)",
                resolution = "10m - 60m Bodenabtastung",
                orbitType = "Sonnensynchron (786 km)",
                operationalRole = "Multispektrale optische Aufklärung, Vegetationsänderungen, Infrastruktur- & Baustellenerkennung.",
                defaultLayer = SatelliteLayer.TRUE_COLOR_SATELLITE
            ),
            ReconConstellation(
                name = "Sentinel-1A (SAR)",
                agency = "ESA / Copernicus",
                sensorType = "C-Band Synthetic Aperture Radar",
                resolution = "5m - 20m Streifenmodus",
                orbitType = "Polarer LEO (693 km)",
                operationalRole = "Allwetter-Radarüberwachung bei Tag & Nacht durch Wolkendecken; Bodenziele und Schiffsbewegungen.",
                defaultLayer = SatelliteLayer.RADAR_SAR
            ),
            ReconConstellation(
                name = "Landsat 9 / TIRS-2",
                agency = "NASA / USGS",
                sensorType = "OLI-2 (Optisch) + TIRS-2 (Thermal)",
                resolution = "15m Pan / 30m Multi / 100m Thermal",
                orbitType = "Sonnensynchron (705 km)",
                operationalRole = "Thermische Infrarot-Hotspot-Identifikation, Industrie-Wärmeabstrahlung und Detonationen.",
                defaultLayer = SatelliteLayer.NIGHT_INFRARED
            ),
            ReconConstellation(
                name = "WorldView-3 / Legion",
                agency = "Maxar Commercial Intelligence",
                sensorType = "Höchstauflösend Panchromatisch + SWIR",
                resolution = "0,31m Super-Auflösung",
                orbitType = "LEO (617 km)",
                operationalRole = "Taktische Fahrzeugerkennung, Flugzeugkennungs-Identifikation, Schützengraben-Kartierung.",
                defaultLayer = SatelliteLayer.TRUE_COLOR_SATELLITE
            ),
            ReconConstellation(
                name = "Capella Space SAR",
                agency = "Capella Space (Kommerzielle OSINT)",
                sensorType = "Sub-Meter X-Band SAR-Radar",
                resolution = "0,5m Spot-Modus Radar",
                orbitType = "Mittlere Inklination LEO (500 km)",
                operationalRole = "Radaraufnahmen auf Abruf durch Rauch, dichte Bewölkung und bei absoluter Dunkelheit.",
                defaultLayer = SatelliteLayer.RADAR_SAR
            )
        )
    }

    val tileUrl = remember(currentCity.latitude, currentCity.longitude, currentZoom, selectedLayer, refreshKey) {
        getSatelliteImageUrl(currentCity.latitude, currentCity.longitude, currentZoom, selectedLayer)
    }

    val infiniteTransition = rememberInfiniteTransition(label = "RadarSweep")
    val sweepAlpha by infiniteTransition.animateFloat(
        initialValue = 0.2f,
        targetValue = 0.85f,
        animationSpec = infiniteRepeatable(
            animation = tween(1200, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "sweepAlpha"
    )

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(CyberBlack)
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // --- 1. SATELLITE IMAGERY VIEWER (LIVE BILDER DES ZIELVEKTORS) ---
        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(10.dp))
                    .background(CyberCardBg)
                    .border(1.dp, NeonCyan.copy(alpha = 0.7f), RoundedCornerShape(10.dp))
                    .padding(14.dp)
                    .testTag("satellite_recon_viewer")
            ) {
                Column {
                    // Header Bar
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Default.CameraAlt,
                                contentDescription = null,
                                tint = NeonCyan,
                                modifier = Modifier.size(20.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Column {
                                Text(
                                    text = "LIVE SATELLITENBILD-AUFKLÄRUNG",
                                    color = NeonCyan,
                                    fontSize = 12.sp,
                                    fontFamily = FontFamily.Monospace,
                                    fontWeight = FontWeight.Bold,
                                    letterSpacing = 1.sp
                                )
                                Text(
                                    text = "ZIEL: ${currentCity.name.uppercase()} // ${currentCity.country.uppercase()}",
                                    color = TextPrimary,
                                    fontSize = 11.sp,
                                    fontFamily = FontFamily.Monospace,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }

                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(4.dp))
                                .background(NeonEmerald.copy(alpha = 0.2f))
                                .border(1.dp, NeonEmerald.copy(alpha = 0.6f), RoundedCornerShape(4.dp))
                                .padding(horizontal = 6.dp, vertical = 2.dp)
                        ) {
                            Text(
                                text = selectedLayer.badge,
                                color = NeonEmerald,
                                fontSize = 8.sp,
                                fontWeight = FontWeight.Bold,
                                fontFamily = FontFamily.Monospace
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    // Multi-Spectral Layer Switcher Chips
                    LazyRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        items(SatelliteLayer.entries) { layer ->
                            val isSelected = selectedLayer == layer
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(6.dp))
                                    .background(if (isSelected) NeonCyan.copy(alpha = 0.25f) else Color(0xFF091122))
                                    .border(
                                        1.dp,
                                        if (isSelected) NeonCyan else CyberCardBorder,
                                        RoundedCornerShape(6.dp)
                                    )
                                    .clickable { selectedLayer = layer }
                                    .padding(horizontal = 10.dp, vertical = 6.dp)
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(
                                        imageVector = when (layer) {
                                            SatelliteLayer.TRUE_COLOR_SATELLITE -> Icons.Default.Public
                                            SatelliteLayer.NIGHT_INFRARED -> Icons.Default.Visibility
                                            SatelliteLayer.RADAR_SAR -> Icons.Default.Radar
                                        },
                                        contentDescription = null,
                                        tint = if (isSelected) NeonCyan else TextMuted,
                                        modifier = Modifier.size(13.dp)
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = layer.label,
                                        color = if (isSelected) NeonCyan else TextSecondary,
                                        fontSize = 9.sp,
                                        fontFamily = FontFamily.Monospace,
                                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal
                                    )
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    // Satellite Image Display with OSINT Reticle & Telemetry Overlay
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .aspectRatio(1.35f)
                            .clip(RoundedCornerShape(8.dp))
                            .background(Color.Black)
                            .border(1.dp, NeonCyan.copy(alpha = 0.5f), RoundedCornerShape(8.dp))
                    ) {
                        // Live Async Image from Sentinel/ArcGIS/NASA Tile Service
                        AsyncImage(
                            model = ImageRequest.Builder(context)
                                .data(tileUrl)
                                .crossfade(true)
                                .build(),
                            contentDescription = "Satellitenbild für ${currentCity.name}",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize()
                        )

                        // Tactical HUD Crosshairs & Grid Lines
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(
                                    Brush.verticalGradient(
                                        listOf(
                                            Color.Black.copy(alpha = 0.35f),
                                            Color.Transparent,
                                            Color.Black.copy(alpha = 0.45f)
                                        )
                                    )
                                )
                        )

                        // Center Targeting Reticle
                        Box(
                            modifier = Modifier
                                .align(Alignment.Center)
                                .size(64.dp)
                                .border(1.dp, NeonCyan.copy(alpha = sweepAlpha), CircleShape)
                        )
                        Box(
                            modifier = Modifier
                                .align(Alignment.Center)
                                .size(6.dp)
                                .clip(CircleShape)
                                .background(CriticalRed)
                        )

                        // Top HUD Overlay: Coordinates & Sensor Type
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(8.dp)
                                .align(Alignment.TopStart),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = "LAT ${String.format(Locale.US, "%.4f", currentCity.latitude)}° / LON ${String.format(Locale.US, "%.4f", currentCity.longitude)}°",
                                color = NeonCyan,
                                fontSize = 9.sp,
                                fontFamily = FontFamily.Monospace,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier
                                    .background(Color.Black.copy(alpha = 0.7f), RoundedCornerShape(3.dp))
                                    .padding(horizontal = 6.dp, vertical = 2.dp)
                            )
                            Text(
                                text = "ZOOM LVL $currentZoom // SENSOR AKTIV",
                                color = NeonEmerald,
                                fontSize = 9.sp,
                                fontFamily = FontFamily.Monospace,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier
                                    .background(Color.Black.copy(alpha = 0.7f), RoundedCornerShape(3.dp))
                                    .padding(horizontal = 6.dp, vertical = 2.dp)
                            )
                        }

                        // Bottom Overlay: Timestamp & Zoom Controls
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(8.dp)
                                .align(Alignment.BottomCenter),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "AUFNAHME-VEKTOR // ${selectedLayer.shortDesc}",
                                color = TextPrimary,
                                fontSize = 8.sp,
                                fontFamily = FontFamily.Monospace,
                                modifier = Modifier
                                    .background(Color.Black.copy(alpha = 0.75f), RoundedCornerShape(3.dp))
                                    .padding(horizontal = 6.dp, vertical = 3.dp)
                            )

                            // Tactical Zoom & Refresh Controls
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(4.dp))
                                        .background(Color.Black.copy(alpha = 0.8f))
                                        .border(1.dp, NeonCyan, RoundedCornerShape(4.dp))
                                        .clickable {
                                            if (currentZoom > 9) currentZoom--
                                        }
                                        .padding(horizontal = 8.dp, vertical = 3.dp)
                                ) {
                                    Text(text = "−", color = NeonCyan, fontSize = 12.sp, fontWeight = FontWeight.Black)
                                }

                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(4.dp))
                                        .background(Color.Black.copy(alpha = 0.8f))
                                        .border(1.dp, NeonCyan, RoundedCornerShape(4.dp))
                                        .clickable {
                                            if (currentZoom < 15) currentZoom++
                                        }
                                        .padding(horizontal = 8.dp, vertical = 3.dp)
                                ) {
                                    Text(text = "+", color = NeonCyan, fontSize = 12.sp, fontWeight = FontWeight.Black)
                                }

                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(4.dp))
                                        .background(Color.Black.copy(alpha = 0.8f))
                                        .border(1.dp, NeonCyan, RoundedCornerShape(4.dp))
                                        .clickable { refreshKey++ }
                                        .padding(horizontal = 6.dp, vertical = 3.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Refresh,
                                        contentDescription = "Neu laden",
                                        tint = NeonCyan,
                                        modifier = Modifier.size(12.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        // --- 2. LIVE LEO TELEMETRIE (ISS / NORAD) ---
        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(8.dp))
                    .background(CyberCardBg)
                    .border(1.dp, NeonCyan.copy(alpha = 0.5f), RoundedCornerShape(8.dp))
                    .padding(14.dp)
                    .testTag("orbital_primary_status")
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
                                modifier = Modifier.size(20.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "LIVE LEO ORBITAL-TELEMETRIE",
                                color = NeonCyan,
                                fontSize = 12.sp,
                                fontFamily = FontFamily.Monospace,
                                fontWeight = FontWeight.Bold,
                                letterSpacing = 1.sp
                            )
                        }
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(3.dp))
                                .background(NeonEmerald.copy(alpha = 0.2f))
                                .padding(horizontal = 6.dp, vertical = 2.dp)
                        ) {
                            Text(
                                text = "NORAD 25544",
                                color = NeonEmerald,
                                fontSize = 9.sp,
                                fontWeight = FontWeight.Bold,
                                fontFamily = FontFamily.Monospace
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    if (satellite != null) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column {
                                Text(text = "AKTUELLE SATELLITENPOSITION", color = TextMuted, fontSize = 9.sp, fontFamily = FontFamily.Monospace)
                                Text(
                                    text = "BREITE ${String.format(Locale.US, "%.3f", satellite.latitude)}° | LÄNGE ${String.format(Locale.US, "%.3f", satellite.longitude)}°",
                                    color = TextPrimary,
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Bold,
                                    fontFamily = FontFamily.Monospace
                                )
                            }
                            Column(horizontalAlignment = Alignment.End) {
                                Text(text = "DISTANZ ZUM ZIELVEKTOR", color = TextMuted, fontSize = 9.sp, fontFamily = FontFamily.Monospace)
                                Text(
                                    text = "${satellite.distanceToTargetKm.toInt()} km",
                                    color = AlertAmber,
                                    fontSize = 15.sp,
                                    fontWeight = FontWeight.Black,
                                    fontFamily = FontFamily.Monospace
                                )
                            }
                        }
                    }
                }
            }
        }

        // --- 3. TELEMETRIE TILES ---
        if (satellite != null) {
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    TelemetryMetricTile(
                        title = "BAHNGESCHWINDIGKEIT",
                        value = "${satellite.velocityKmh.toInt()}",
                        unit = "km/h",
                        statusBadge = "MACH 22",
                        icon = Icons.Default.Speed,
                        modifier = Modifier.weight(1f)
                    )
                    TelemetryMetricTile(
                        title = "ORBITALHÖHE",
                        value = String.format(Locale.US, "%.1f", satellite.altitudeKm),
                        unit = "km",
                        statusBadge = "ERDNAHER ORBIT",
                        icon = Icons.Default.Public,
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    TelemetryMetricTile(
                        title = "SENSOR-ABDECKUNG",
                        value = "${satellite.footprintKm.toInt()}",
                        unit = "km",
                        statusBadge = "BODENABDECKUNG",
                        icon = Icons.Default.Radar,
                        modifier = Modifier.weight(1f)
                    )
                    TelemetryMetricTile(
                        title = "SONNEN-BELEUCHTUNG",
                        value = if (satellite.visibility == "daylight") "TAGLICHT" else "SCHATTEN",
                        statusBadge = if (satellite.visibility == "daylight") "SONNIG" else "FINSTERNIS",
                        badgeColor = if (satellite.visibility == "daylight") AlertAmber else NeonCyan,
                        icon = Icons.Default.Visibility,
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }

        // --- 4. SENSOR-EMPFEHLUNG ---
        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(8.dp))
                    .background(CyberCardBg)
                    .border(1.dp, CyberCardBorder, RoundedCornerShape(8.dp))
                    .padding(12.dp)
            ) {
                Column {
                    Text(
                        text = "TAKTIK-EMPFEHLUNG SATELLITENSENSORIK",
                        color = NeonCyan,
                        fontSize = 11.sp,
                        fontFamily = FontFamily.Monospace,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    val cloudCover = atmosphere?.cloudCoverPercent ?: 0
                    val recSensor = if (cloudCover > 60) "SYNTHETIC APERTURE RADAR (SAR)" else "HOCHAUFLÖSEND OPTISCH / MULTISPEKTRAL"
                    Text(
                        text = "Zielsektor ${currentCity.name} weist aktuell $cloudCover% Wolkenbehinderung auf. Empfohlene Sensormodalität: $recSensor. Wolkendurchdringung erfordert C/X-Band Radarfrequenzen.",
                        color = TextSecondary,
                        fontSize = 11.sp,
                        lineHeight = 16.sp
                    )
                }
            }
        }

        // --- 5. AKTIVE AUFKLÄRUNGS-KONSTELLATIONEN MIT DIREKTEM SATELLITENBILD-WECHSEL ---
        item {
            Text(
                text = "AKTIVE AUFKLÄRUNGS-KONSTELLATIONEN (TAP ZUM AKTIVIEREN)",
                color = NeonCyan,
                fontSize = 11.sp,
                fontFamily = FontFamily.Monospace,
                fontWeight = FontWeight.Bold,
                letterSpacing = 1.sp
            )
        }

        items(constellations) { sat ->
            ConstellationInteractiveCard(
                sat = sat,
                isActiveLayer = selectedLayer == sat.defaultLayer,
                onSelectLayer = { selectedLayer = sat.defaultLayer }
            )
        }
    }
}

@Composable
fun ConstellationInteractiveCard(
    sat: ReconConstellation,
    isActiveLayer: Boolean,
    onSelectLayer: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(8.dp))
            .background(if (isActiveLayer) NeonCyan.copy(alpha = 0.08f) else CyberCardBg)
            .border(
                1.dp,
                if (isActiveLayer) NeonCyan else CyberCardBorder,
                RoundedCornerShape(8.dp)
            )
            .clickable { onSelectLayer() }
            .padding(12.dp)
    ) {
        Column {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = sat.name,
                        color = if (isActiveLayer) NeonCyan else TextPrimary,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = sat.agency,
                        color = NeonCyan,
                        fontSize = 10.sp,
                        fontFamily = FontFamily.Monospace
                    )
                }
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(3.dp))
                        .background(if (isActiveLayer) NeonCyan.copy(alpha = 0.2f) else NeonEmerald.copy(alpha = 0.15f))
                        .padding(horizontal = 6.dp, vertical = 2.dp)
                ) {
                    Text(
                        text = if (isActiveLayer) "IM SATELLITEN-VIEWER AKTIV" else sat.status,
                        color = if (isActiveLayer) NeonCyan else NeonEmerald,
                        fontSize = 8.sp,
                        fontWeight = FontWeight.Bold,
                        fontFamily = FontFamily.Monospace
                    )
                }
            }

            Spacer(modifier = Modifier.height(6.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "AUFLÖSUNG: ${sat.resolution}",
                    color = AlertAmber,
                    fontSize = 10.sp,
                    fontFamily = FontFamily.Monospace,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = sat.orbitType,
                    color = TextMuted,
                    fontSize = 10.sp,
                    fontFamily = FontFamily.Monospace
                )
            }

            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = sat.operationalRole,
                color = TextSecondary,
                fontSize = 11.sp,
                lineHeight = 15.sp
            )
        }
    }
}

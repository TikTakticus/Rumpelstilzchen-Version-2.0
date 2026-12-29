package com.example.ui.components

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.data.model.CityLocation
import com.example.data.model.SatelliteTelemetry
import com.example.data.model.SeismicIncident
import com.example.ui.theme.AlertAmber
import com.example.ui.theme.CriticalRed
import com.example.ui.theme.CyberBlack
import com.example.ui.theme.CyberCardBorder
import com.example.ui.theme.NeonCyan
import com.example.ui.theme.NeonEmerald
import kotlin.math.PI
import kotlin.math.sin

@Composable
fun TacticalWorldMap(
    targetCity: CityLocation,
    satellite: SatelliteTelemetry?,
    earthquakes: List<SeismicIncident> = emptyList(),
    modifier: Modifier = Modifier
) {
    val infiniteTransition = rememberInfiniteTransition(label = "RadarSweep")
    val sweepProgress by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(4000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "sweepProgress"
    )

    val pulseScale by infiniteTransition.animateFloat(
        initialValue = 0.8f,
        targetValue = 1.4f,
        animationSpec = infiniteRepeatable(
            animation = tween(1800, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "pulseScale"
    )

    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(230.dp)
            .clip(RoundedCornerShape(12.dp))
            .background(CyberBlack)
            .border(1.dp, CyberCardBorder, RoundedCornerShape(12.dp))
            .testTag("tactical_world_map")
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val width = size.width
            val height = size.height

            fun latLonToOffset(lat: Double, lon: Double): Offset {
                val x = ((lon + 180.0) / 360.0 * width).toFloat()
                val y = ((90.0 - lat) / 180.0 * height).toFloat()
                return Offset(x.coerceIn(0f, width), y.coerceIn(0f, height))
            }

            // 1. Tactical Grid Lines (every 30° lon, 30° lat)
            val gridColor = Color(0x1800F0FF)
            for (lon in -180..180 step 45) {
                val x = ((lon + 180.0) / 360.0 * width).toFloat()
                drawLine(
                    color = gridColor,
                    start = Offset(x, 0f),
                    end = Offset(x, height),
                    strokeWidth = 1f
                )
            }
            for (lat in -60..60 step 30) {
                val y = ((90.0 - lat) / 180.0 * height).toFloat()
                drawLine(
                    color = if (lat == 0) Color(0x3500F0FF) else gridColor,
                    start = Offset(0f, y),
                    end = Offset(width, y),
                    strokeWidth = if (lat == 0) 1.5f else 1f
                )
            }

            // 2. Continents silhouettes (simplified schematic polygon approximations for tactical display)
            val landColor = Color(0x1A00F0FF)
            // Europe & Asia approximation
            val eurasia = Path().apply {
                val p1 = latLonToOffset(70.0, 10.0)
                moveTo(p1.x, p1.y)
                lineTo(latLonToOffset(70.0, 170.0).x, latLonToOffset(70.0, 170.0).y)
                lineTo(latLonToOffset(40.0, 140.0).x, latLonToOffset(40.0, 140.0).y)
                lineTo(latLonToOffset(10.0, 105.0).x, latLonToOffset(10.0, 105.0).y)
                lineTo(latLonToOffset(25.0, 60.0).x, latLonToOffset(25.0, 60.0).y)
                lineTo(latLonToOffset(35.0, 30.0).x, latLonToOffset(35.0, 30.0).y)
                lineTo(latLonToOffset(45.0, -5.0).x, latLonToOffset(45.0, -5.0).y)
                lineTo(latLonToOffset(60.0, 5.0).x, latLonToOffset(60.0, 5.0).y)
                close()
            }
            drawPath(eurasia, landColor)

            // Africa approximation
            val africa = Path().apply {
                val p1 = latLonToOffset(35.0, -5.0)
                moveTo(p1.x, p1.y)
                lineTo(latLonToOffset(35.0, 32.0).x, latLonToOffset(35.0, 32.0).y)
                lineTo(latLonToOffset(10.0, 50.0).x, latLonToOffset(10.0, 50.0).y)
                lineTo(latLonToOffset(-35.0, 20.0).x, latLonToOffset(-35.0, 20.0).y)
                lineTo(latLonToOffset(-5.0, 10.0).x, latLonToOffset(-5.0, 10.0).y)
                lineTo(latLonToOffset(15.0, -17.0).x, latLonToOffset(15.0, -17.0).y)
                close()
            }
            drawPath(africa, landColor)

            // North America approximation
            val northAmerica = Path().apply {
                val p1 = latLonToOffset(70.0, -165.0)
                moveTo(p1.x, p1.y)
                lineTo(latLonToOffset(70.0, -70.0).x, latLonToOffset(70.0, -70.0).y)
                lineTo(latLonToOffset(45.0, -60.0).x, latLonToOffset(45.0, -60.0).y)
                lineTo(latLonToOffset(25.0, -80.0).x, latLonToOffset(25.0, -80.0).y)
                lineTo(latLonToOffset(15.0, -90.0).x, latLonToOffset(15.0, -90.0).y)
                lineTo(latLonToOffset(35.0, -120.0).x, latLonToOffset(35.0, -120.0).y)
                lineTo(latLonToOffset(60.0, -145.0).x, latLonToOffset(60.0, -145.0).y)
                close()
            }
            drawPath(northAmerica, landColor)

            // South America approximation
            val southAmerica = Path().apply {
                val p1 = latLonToOffset(10.0, -75.0)
                moveTo(p1.x, p1.y)
                lineTo(latLonToOffset(-5.0, -35.0).x, latLonToOffset(-5.0, -35.0).y)
                lineTo(latLonToOffset(-50.0, -70.0).x, latLonToOffset(-50.0, -70.0).y)
                lineTo(latLonToOffset(-20.0, -70.0).x, latLonToOffset(-20.0, -70.0).y)
                close()
            }
            drawPath(southAmerica, landColor)

            // Australia approximation
            val australia = Path().apply {
                val p1 = latLonToOffset(-15.0, 130.0)
                moveTo(p1.x, p1.y)
                lineTo(latLonToOffset(-25.0, 153.0).x, latLonToOffset(-25.0, 153.0).y)
                lineTo(latLonToOffset(-38.0, 145.0).x, latLonToOffset(-38.0, 145.0).y)
                lineTo(latLonToOffset(-32.0, 115.0).x, latLonToOffset(-32.0, 115.0).y)
                close()
            }
            drawPath(australia, landColor)

            // 3. Orbital Trajectory sinusoidal path of ISS (Inclination 51.6°)
            val orbitPath = Path()
            val steps = 120
            val inclination = 51.6
            val phaseShift = ((satellite?.longitude ?: 0.0) / 360.0) * 2 * PI
            for (i in 0..steps) {
                val frac = i.toFloat() / steps
                val lon = -180.0 + frac * 360.0
                val lat = inclination * sin(frac * 4 * PI + phaseShift)
                val pt = latLonToOffset(lat, lon)
                if (i == 0) orbitPath.moveTo(pt.x, pt.y) else orbitPath.lineTo(pt.x, pt.y)
            }
            drawPath(
                orbitPath,
                color = Color(0x6000F0FF),
                style = Stroke(
                    width = 1.8f,
                    pathEffect = PathEffect.dashPathEffect(floatArrayOf(10f, 8f), 0f)
                )
            )

            // 4. Live Seismic Epicenters (USGS)
            earthquakes.take(8).forEach { q ->
                val qPt = latLonToOffset(q.latitude, q.longitude)
                val qRadius = (q.magnitude.toFloat() * 2.5f).coerceIn(4f, 16f)
                drawCircle(
                    color = CriticalRed.copy(alpha = 0.35f),
                    radius = qRadius * pulseScale,
                    center = qPt
                )
                drawCircle(
                    color = CriticalRed,
                    radius = 3.5f,
                    center = qPt
                )
            }

            // 5. Target City Reticle & Crosshair
            val targetPt = latLonToOffset(targetCity.latitude, targetCity.longitude)
            // Concentric target pulse
            drawCircle(
                color = NeonEmerald.copy(alpha = 0.25f),
                radius = 18f * pulseScale,
                center = targetPt,
                style = Stroke(width = 1.5f)
            )
            drawCircle(
                color = NeonEmerald.copy(alpha = 0.6f),
                radius = 9f,
                center = targetPt,
                style = Stroke(width = 1.5f)
            )
            drawCircle(
                color = NeonEmerald,
                radius = 3.5f,
                center = targetPt
            )
            // Crosshairs
            drawLine(
                color = NeonEmerald,
                start = Offset(targetPt.x - 14f, targetPt.y),
                end = Offset(targetPt.x + 14f, targetPt.y),
                strokeWidth = 1.5f
            )
            drawLine(
                color = NeonEmerald,
                start = Offset(targetPt.x, targetPt.y - 14f),
                end = Offset(targetPt.x, targetPt.y + 14f),
                strokeWidth = 1.5f
            )

            // 6. Live ISS Satellite Marker & Telemetry Vector
            if (satellite != null) {
                val satPt = latLonToOffset(satellite.latitude, satellite.longitude)

                // Intercept line to target
                drawLine(
                    color = AlertAmber.copy(alpha = 0.55f),
                    start = targetPt,
                    end = satPt,
                    strokeWidth = 1.2f,
                    pathEffect = PathEffect.dashPathEffect(floatArrayOf(6f, 6f), 0f)
                )

                // Satellite sensor footprint
                drawCircle(
                    color = NeonCyan.copy(alpha = 0.12f),
                    radius = 36f,
                    center = satPt
                )
                drawCircle(
                    color = NeonCyan.copy(alpha = 0.6f),
                    radius = 36f,
                    center = satPt,
                    style = Stroke(width = 1f)
                )
                // Satellite Core
                drawCircle(
                    color = NeonCyan,
                    radius = 4.5f,
                    center = satPt
                )
            }

            // 7. Radar sweep vertical beam line
            val sweepX = sweepProgress * width
            drawLine(
                color = NeonCyan.copy(alpha = 0.4f),
                start = Offset(sweepX, 0f),
                end = Offset(sweepX, height),
                strokeWidth = 2f
            )
        }
    }
}

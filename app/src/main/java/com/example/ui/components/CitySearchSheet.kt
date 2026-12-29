package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.LocationCity
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.CityLocation
import com.example.data.model.SavedTargetEntity
import com.example.ui.theme.CyberBlack
import com.example.ui.theme.CyberCardBg
import com.example.ui.theme.CyberCardBorder
import com.example.ui.theme.NeonCyan
import com.example.ui.theme.NeonEmerald
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CitySearchSheet(
    query: String,
    onQueryChange: (String) -> Unit,
    isSearching: Boolean,
    searchResults: List<CityLocation>,
    savedTargets: List<SavedTargetEntity>,
    onSelectCity: (CityLocation) -> Unit,
    onDismiss: () -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    val quickCapitals = listOf(
        CityLocation(name = "Obernzell", latitude = 48.5540, longitude = 13.6420, country = "Germany", countryCode = "DE", adminRegion = "Bayern", elevation = 295.0, population = 3850),
        CityLocation(name = "Passau", latitude = 48.5667, longitude = 13.4333, country = "Germany", countryCode = "DE", adminRegion = "Bayern", elevation = 312.0, population = 53000),
        CityLocation(name = "Windorf", latitude = 48.6250, longitude = 13.2240, country = "Germany", countryCode = "DE", adminRegion = "Bayern", elevation = 306.0, population = 4950),
        CityLocation(name = "Vilshofen", latitude = 48.6333, longitude = 13.1833, country = "Germany", countryCode = "DE", adminRegion = "Bayern", elevation = 308.0, population = 17800),
        CityLocation(name = "Berlin", latitude = 52.5200, longitude = 13.4050, country = "Germany", countryCode = "DE", adminRegion = "Berlin", elevation = 38.0, population = 3426354),
        CityLocation(name = "München", latitude = 48.1351, longitude = 11.5820, country = "Germany", countryCode = "DE", adminRegion = "Bayern", elevation = 519.0, population = 1488000),
        CityLocation(name = "Köln", latitude = 50.9375, longitude = 6.9603, country = "Germany", countryCode = "DE", adminRegion = "Nordrhein-Westfalen", elevation = 53.0, population = 1085000),
        CityLocation(name = "Hamburg", latitude = 53.5511, longitude = 9.9937, country = "Germany", countryCode = "DE", adminRegion = "Hamburg", elevation = 6.0, population = 1850000),
        CityLocation(name = "Washington", latitude = 38.8951, longitude = -77.0364, country = "United States", countryCode = "US", elevation = 7.0),
        CityLocation(name = "Kyiv", latitude = 50.4501, longitude = 30.5234, country = "Ukraine", countryCode = "UA", elevation = 168.0),
        CityLocation(name = "Tokyo", latitude = 35.6762, longitude = 139.6503, country = "Japan", countryCode = "JP", elevation = 40.0),
        CityLocation(name = "Geneva", latitude = 46.2044, longitude = 6.1432, country = "Switzerland", countryCode = "CH", elevation = 375.0)
    )

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = CyberBlack,
        dragHandle = {
            Box(
                modifier = Modifier
                    .padding(vertical = 10.dp)
                    .width(40.dp)
                    .height(4.dp)
                    .clip(RoundedCornerShape(2.dp))
                    .background(CyberCardBorder)
            )
        }
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .fillMaxHeight(0.85f)
                .padding(horizontal = 16.dp)
        ) {
            // Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "GLOBALE ZIELVEKTOR-SUCHE",
                        color = NeonCyan,
                        fontSize = 12.sp,
                        fontFamily = FontFamily.Monospace,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 1.sp
                    )
                    Text(
                        text = "Echtzeit-Geokodierung für jedes Dorf, jede Gemeinde und Stadt weltweit",
                        color = TextMuted,
                        fontSize = 10.sp
                    )
                }
                IconButton(onClick = onDismiss) {
                    Icon(imageVector = Icons.Default.Close, contentDescription = "Schließen", tint = TextSecondary)
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Search input field
            OutlinedTextField(
                value = query,
                onValueChange = onQueryChange,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("city_search_input"),
                placeholder = {
                    Text(
                        text = "Dorf, Gemeinde oder Stadt eingeben (z.B. Obernzell, Vilshofen, Sydney)...",
                        color = TextMuted,
                        fontSize = 12.sp
                    )
                },
                leadingIcon = {
                    Icon(imageVector = Icons.Default.Search, contentDescription = null, tint = NeonCyan)
                },
                trailingIcon = {
                    if (isSearching) {
                        CircularProgressIndicator(modifier = Modifier.size(18.dp), color = NeonCyan, strokeWidth = 2.dp)
                    } else if (query.isNotEmpty()) {
                        IconButton(onClick = { onQueryChange("") }) {
                            Icon(imageVector = Icons.Default.Close, contentDescription = "Löschen", tint = TextMuted)
                        }
                    }
                },
                singleLine = true,
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = NeonCyan,
                    unfocusedBorderColor = CyberCardBorder,
                    focusedTextColor = TextPrimary,
                    unfocusedTextColor = TextPrimary,
                    focusedContainerColor = CyberCardBg,
                    unfocusedContainerColor = CyberCardBg
                ),
                shape = RoundedCornerShape(8.dp)
            )

            Spacer(modifier = Modifier.height(12.dp))

            // Quick Vector Presets
            Text(
                text = "STRATEGISCHE HAUPTSTADT-KNOTENPUNKTE:",
                color = TextMuted,
                fontSize = 10.sp,
                fontFamily = FontFamily.Monospace,
                fontWeight = FontWeight.Bold
            )
            Spacer(modifier = Modifier.height(6.dp))
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(quickCapitals) { city ->
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(6.dp))
                            .background(CyberCardBg)
                            .border(1.dp, CyberCardBorder, RoundedCornerShape(6.dp))
                            .clickable {
                                onSelectCity(city)
                                onDismiss()
                            }
                            .padding(horizontal = 10.dp, vertical = 6.dp)
                    ) {
                        Text(
                            text = "${city.name} (${city.countryCode})",
                            color = NeonCyan,
                            fontSize = 11.sp,
                            fontFamily = FontFamily.Monospace,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Results List
            Text(
                text = if (searchResults.isNotEmpty()) "GEOKODIERTE SENSORZIELE (${searchResults.size}):" else if (savedTargets.isNotEmpty()) "GESPEICHERTE DOSSIER-ZIELE:" else "AKTIVES ÜBERWACHUNGSARCHIV:",
                color = TextMuted,
                fontSize = 10.sp,
                fontFamily = FontFamily.Monospace,
                fontWeight = FontWeight.Bold
            )

            Spacer(modifier = Modifier.height(8.dp))

            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                if (searchResults.isNotEmpty()) {
                    items(searchResults) { city ->
                        CitySearchResultTile(
                            city = city,
                            onClick = {
                                onSelectCity(city)
                                onDismiss()
                            }
                        )
                    }
                } else if (savedTargets.isNotEmpty()) {
                    items(savedTargets) { saved ->
                        val asCity = CityLocation(
                            name = saved.name,
                            latitude = saved.latitude,
                            longitude = saved.longitude,
                            country = saved.country
                        )
                        CitySearchResultTile(
                            city = asCity,
                            onClick = {
                                onSelectCity(asCity)
                                onDismiss()
                            }
                        )
                    }
                } else {
                    item {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 24.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "Geben Sie oben einen Stadtnamen ein, um verifizierte Echtzeit-Telemetriedaten für jeden Ort weltweit abzurufen.",
                                color = TextMuted,
                                fontSize = 12.sp,
                                fontFamily = FontFamily.Monospace,
                                lineHeight = 18.sp
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun CitySearchResultTile(
    city: CityLocation,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(8.dp))
            .background(CyberCardBg)
            .border(1.dp, CyberCardBorder, RoundedCornerShape(8.dp))
            .clickable { onClick() }
            .padding(12.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = city.name,
                    color = TextPrimary,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold
                )
                if (city.country.isNotBlank()) {
                    Text(
                        text = ", ${city.country}",
                        color = TextSecondary,
                        fontSize = 13.sp
                    )
                }
                if (city.countryCode.isNotBlank()) {
                    Spacer(modifier = Modifier.width(6.dp))
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(3.dp))
                            .background(Color(0xFF1E2F52))
                            .padding(horizontal = 4.dp, vertical = 1.dp)
                    ) {
                        Text(
                            text = city.countryCode,
                            color = NeonCyan,
                            fontSize = 9.sp,
                            fontWeight = FontWeight.Bold,
                            fontFamily = FontFamily.Monospace
                        )
                    }
                }
            }
            if (city.adminRegion.isNotBlank()) {
                Text(
                    text = city.adminRegion,
                    color = TextMuted,
                    fontSize = 11.sp
                )
            }
            Text(
                text = "LAT ${String.format(Locale.US, "%.3f", city.latitude)}° | LON ${String.format(Locale.US, "%.3f", city.longitude)}° | ELEV ${city.elevation.toInt()}m",
                color = NeonEmerald,
                fontSize = 10.sp,
                fontFamily = FontFamily.Monospace
            )
        }

        Icon(
            imageVector = Icons.Default.LocationOn,
            contentDescription = "Select Location",
            tint = NeonCyan,
            modifier = Modifier.size(20.dp)
        )
    }
}

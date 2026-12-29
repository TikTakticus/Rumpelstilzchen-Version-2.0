package com.example.ui.screens

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.widget.Toast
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.Balance
import androidx.compose.material.icons.filled.Campaign
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.LocalPolice
import androidx.compose.material.icons.filled.LocationCity
import androidx.compose.material.icons.filled.Policy
import androidx.compose.material.icons.filled.Psychology
import androidx.compose.material.icons.filled.Public
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material.icons.filled.HolidayVillage
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import com.example.ui.components.ActiveOperationsCard
import com.example.ui.components.HallunoxVerificationCard
import com.example.ui.components.SatelliteReconCard
import com.example.ui.components.SigintReconCard
import com.example.ui.components.VillageDossierScreenCard
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.CityLocation
import com.example.data.model.CrimeMetric
import com.example.data.model.CrimeStatistics
import com.example.data.model.PoliceDispatch
import com.example.data.model.PoliceReportSummary
import com.example.data.model.PoliticalFaction
import com.example.data.model.PoliticalLandscape
import com.example.data.model.TacticalDossier
import com.example.data.model.TacticalScope
import com.example.ui.theme.AlertAmber
import com.example.ui.theme.AlertRed
import com.example.ui.theme.CyberBlack
import com.example.ui.theme.CyberCardBg
import com.example.ui.theme.CyberCardBorder
import com.example.ui.theme.NeonCyan
import com.example.ui.theme.NeonEmerald
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.viewmodel.TacticalSubTab
import com.example.ui.viewmodel.TerminalMessage

@Composable
fun TacticalAiScreen(
    currentCity: CityLocation,
    tacticalScope: TacticalScope,
    onSelectScope: (TacticalScope) -> Unit,
    tacticalSubTab: TacticalSubTab,
    onSelectSubTab: (TacticalSubTab) -> Unit,
    dossier: TacticalDossier?,
    sitrep: String?,
    isGeneratingSitrep: Boolean,
    onGenerateSitrep: () -> Unit,
    terminalMessages: List<TerminalMessage>,
    isTerminalProcessing: Boolean,
    onSendQuery: (String) -> Unit,
    onOpenSearch: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    var queryInput by remember { mutableStateOf("") }

    val activeTargetDisplay = if (tacticalScope == TacticalScope.COUNTRY) {
        if (currentCity.country.isNotBlank()) currentCity.country else currentCity.name
    } else {
        currentCity.name
    }

    val quickQuestions = listOf(
        "Politische Stabilität in $activeTargetDisplay?",
        "Kriminalitätsbrennpunkte & Gefahrenzonen in $activeTargetDisplay?",
        "Aktuelle Polizeiberichte & Einsatzlage für $activeTargetDisplay",
        "Sicherheitslage im Vergleich Stadt vs. Land"
    )

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(CyberBlack)
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // --- LEVEL SELECTOR (STADT vs LAND) & SEARCH TARGET ---
        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(8.dp))
                    .background(CyberCardBg)
                    .border(1.dp, NeonCyan.copy(alpha = 0.5f), RoundedCornerShape(8.dp))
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
                                imageVector = if (tacticalScope == TacticalScope.CITY) Icons.Default.LocationCity else Icons.Default.Public,
                                contentDescription = null,
                                tint = NeonCyan,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "ZIELVEKTOR // $activeTargetDisplay",
                                color = NeonCyan,
                                fontSize = 11.sp,
                                fontFamily = FontFamily.Monospace,
                                fontWeight = FontWeight.Bold
                            )
                        }

                        IconButton(
                            onClick = onOpenSearch,
                            modifier = Modifier.size(28.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Search,
                                contentDescription = "Stadt/Land suchen",
                                tint = TextSecondary,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    // Scope Selector Toggle (Village, City, Country)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        // Village Button
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(6.dp))
                                .background(if (tacticalScope == TacticalScope.VILLAGE) NeonEmerald.copy(alpha = 0.2f) else CyberBlack)
                                .border(
                                    1.dp,
                                    if (tacticalScope == TacticalScope.VILLAGE) NeonEmerald else CyberCardBorder,
                                    RoundedCornerShape(6.dp)
                                )
                                .clickable { onSelectScope(TacticalScope.VILLAGE) }
                                .padding(vertical = 8.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.Default.HolidayVillage,
                                    contentDescription = null,
                                    tint = if (tacticalScope == TacticalScope.VILLAGE) NeonEmerald else TextMuted,
                                    modifier = Modifier.size(13.dp)
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(
                                    text = "DORF",
                                    color = if (tacticalScope == TacticalScope.VILLAGE) NeonEmerald else TextMuted,
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold,
                                    fontFamily = FontFamily.Monospace
                                )
                            }
                        }

                        // City Button
                        Box(
                            modifier = Modifier
                                .weight(1.2f)
                                .clip(RoundedCornerShape(6.dp))
                                .background(if (tacticalScope == TacticalScope.CITY) NeonCyan.copy(alpha = 0.2f) else CyberBlack)
                                .border(
                                    1.dp,
                                    if (tacticalScope == TacticalScope.CITY) NeonCyan else CyberCardBorder,
                                    RoundedCornerShape(6.dp)
                                )
                                .clickable { onSelectScope(TacticalScope.CITY) }
                                .padding(vertical = 8.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.Default.LocationCity,
                                    contentDescription = null,
                                    tint = if (tacticalScope == TacticalScope.CITY) NeonCyan else TextMuted,
                                    modifier = Modifier.size(13.dp)
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(
                                    text = "STADT/BEZIRK",
                                    color = if (tacticalScope == TacticalScope.CITY) NeonCyan else TextMuted,
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold,
                                    fontFamily = FontFamily.Monospace
                                )
                            }
                        }

                        // Country Button
                        val countryLabel = if (currentCity.country.isNotBlank()) currentCity.country.uppercase() else "NATION"
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(6.dp))
                                .background(if (tacticalScope == TacticalScope.COUNTRY) Color(0xFF64B5F6).copy(alpha = 0.2f) else CyberBlack)
                                .border(
                                    1.dp,
                                    if (tacticalScope == TacticalScope.COUNTRY) Color(0xFF64B5F6) else CyberCardBorder,
                                    RoundedCornerShape(6.dp)
                                )
                                .clickable { onSelectScope(TacticalScope.COUNTRY) }
                                .padding(vertical = 8.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.Default.Public,
                                    contentDescription = null,
                                    tint = if (tacticalScope == TacticalScope.COUNTRY) Color(0xFF64B5F6) else TextMuted,
                                    modifier = Modifier.size(13.dp)
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(
                                    text = "NATION",
                                    color = if (tacticalScope == TacticalScope.COUNTRY) Color(0xFF64B5F6) else TextMuted,
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold,
                                    fontFamily = FontFamily.Monospace
                                )
                            }
                        }
                    }
                }
            }
        }

        // --- TACTICAL SUB-TABS ---
        item {
            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                items(TacticalSubTab.values()) { tab ->
                    val isSelected = tacticalSubTab == tab
                    val tabColor = when (tab) {
                        TacticalSubTab.OVERVIEW -> NeonCyan
                        TacticalSubTab.VILLAGE_RECON -> NeonEmerald
                        TacticalSubTab.ACTIVE_OPS -> AlertRed
                        TacticalSubTab.SIGINT_RECON -> Color(0xFF00E5FF)
                        TacticalSubTab.SATELLITE_RECON -> Color(0xFFD500F9)
                        TacticalSubTab.HALLUNOX -> Color(0xFF00E676)
                        TacticalSubTab.POLITICAL -> Color(0xFF64B5F6)
                        TacticalSubTab.CRIME -> AlertAmber
                        TacticalSubTab.POLICE -> AlertRed
                        TacticalSubTab.AI_TERMINAL -> NeonEmerald
                    }
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(6.dp))
                            .background(if (isSelected) tabColor.copy(alpha = 0.2f) else CyberCardBg)
                            .border(1.dp, if (isSelected) tabColor else CyberCardBorder, RoundedCornerShape(6.dp))
                            .clickable { onSelectSubTab(tab) }
                            .padding(horizontal = 10.dp, vertical = 7.dp)
                    ) {
                        Text(
                            text = tab.label,
                            color = if (isSelected) tabColor else TextSecondary,
                            fontSize = 10.sp,
                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                            fontFamily = FontFamily.Monospace
                        )
                    }
                }
            }
        }

        // --- SUB-TAB CONTENTS ---
        when (tacticalSubTab) {
            TacticalSubTab.OVERVIEW -> {
                // Overview & Quick Composite Action
                item {
                    if (dossier != null) {
                        TacticalDossierOverviewCard(
                            dossier = dossier,
                            isGenerating = isGeneratingSitrep,
                            onGenerate = onGenerateSitrep
                        )
                    }
                }

                if (sitrep != null) {
                    item {
                        SitrepDossierView(sitrep = sitrep, targetName = activeTargetDisplay, context = context)
                    }
                }
            }

            TacticalSubTab.VILLAGE_RECON -> {
                if (dossier?.villageDossier != null) {
                    item {
                        VillageDossierScreenCard(
                            village = dossier.villageDossier,
                            currentCity = currentCity
                        )
                    }
                }
            }

            TacticalSubTab.ACTIVE_OPS -> {
                item {
                    ActiveOperationsCard(
                        operations = dossier?.activeOperations ?: emptyList(),
                        currentCity = currentCity
                    )
                }
            }

            TacticalSubTab.SIGINT_RECON -> {
                item {
                    SigintReconCard(
                        intercepts = dossier?.sigintIntercepts ?: emptyList(),
                        currentCity = currentCity
                    )
                }
            }

            TacticalSubTab.SATELLITE_RECON -> {
                item {
                    SatelliteReconCard(
                        passes = dossier?.satelliteReconPasses ?: emptyList(),
                        currentCity = currentCity
                    )
                }
            }

            TacticalSubTab.HALLUNOX -> {
                item {
                    val verification = dossier?.hallunoxVerification
                        ?: com.example.data.api.HallunoxEngine.auditDossierAndSitrep(
                            rawSitrep = dossier?.sitrepSummary ?: "Tactical Intelligence Ground Truth Node Active.",
                            city = currentCity,
                            isAiGenerated = false
                        ).second
                    HallunoxVerificationCard(
                        verification = verification,
                        currentCity = currentCity
                    )
                }
            }

            TacticalSubTab.POLITICAL -> {
                if (dossier != null) {
                    item {
                        PoliticalLandscapeCard(political = dossier.political)
                    }
                }
            }

            TacticalSubTab.CRIME -> {
                if (dossier != null) {
                    item {
                        CrimeStatisticsCard(crime = dossier.crime)
                    }
                }
            }

            TacticalSubTab.POLICE -> {
                if (dossier != null) {
                    item {
                        PoliceOperationsCard(police = dossier.police)
                    }
                }
            }

            TacticalSubTab.AI_TERMINAL -> {
                item {
                    Text(
                        text = "OSINT TAKTIK-KI CHAT TERMINAL",
                        color = NeonCyan,
                        fontSize = 11.sp,
                        fontFamily = FontFamily.Monospace,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 1.sp
                    )
                }

                // Quick Suggestion Chips
                item {
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(quickQuestions) { q ->
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(6.dp))
                                    .background(CyberCardBg)
                                    .border(1.dp, CyberCardBorder, RoundedCornerShape(6.dp))
                                    .clickable { onSendQuery(q) }
                                    .padding(horizontal = 10.dp, vertical = 6.dp)
                            ) {
                                Text(
                                    text = q,
                                    color = TextSecondary,
                                    fontSize = 10.sp,
                                    fontFamily = FontFamily.Monospace
                                )
                            }
                        }
                    }
                }

                items(terminalMessages) { msg ->
                    TerminalMessageTile(msg = msg)
                }

                if (isTerminalProcessing) {
                    item {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(14.dp),
                                color = NeonCyan,
                                strokeWidth = 2.dp
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "Taktik-KI analysiert politische Daten & Kriminalregister...",
                                color = NeonCyan,
                                fontSize = 10.sp,
                                fontFamily = FontFamily.Monospace
                            )
                        }
                    }
                }

                item {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        OutlinedTextField(
                            value = queryInput,
                            onValueChange = { queryInput = it },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("terminal_query_input"),
                            placeholder = {
                                Text(
                                    text = "Politik, Kriminalstatistik oder Polizei fragen...",
                                    color = TextMuted,
                                    fontSize = 11.sp,
                                    fontFamily = FontFamily.Monospace
                                )
                            },
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = NeonCyan,
                                unfocusedBorderColor = CyberCardBorder,
                                focusedTextColor = TextPrimary,
                                unfocusedTextColor = TextPrimary,
                                focusedContainerColor = CyberCardBg,
                                unfocusedContainerColor = CyberCardBg
                            ),
                            shape = RoundedCornerShape(8.dp),
                            singleLine = true
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        IconButton(
                            onClick = {
                                if (queryInput.isNotBlank()) {
                                    onSendQuery(queryInput)
                                    queryInput = ""
                                }
                            },
                            modifier = Modifier
                                .size(48.dp)
                                .clip(RoundedCornerShape(8.dp))
                                .background(NeonCyan)
                                .testTag("send_terminal_query_btn")
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.Send,
                                contentDescription = "Anfrage senden",
                                tint = CyberBlack
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun TacticalDossierOverviewCard(
    dossier: TacticalDossier,
    isGenerating: Boolean,
    onGenerate: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(8.dp))
            .background(CyberCardBg)
            .border(1.dp, NeonCyan.copy(alpha = 0.5f), RoundedCornerShape(8.dp))
            .padding(14.dp)
    ) {
        Column {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.Security,
                        contentDescription = null,
                        tint = NeonCyan,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "TAKTIK-INTELLIGENCE GESAMTLAGE",
                        color = NeonCyan,
                        fontSize = 11.sp,
                        fontFamily = FontFamily.Monospace,
                        fontWeight = FontWeight.Bold
                    )
                }

                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(3.dp))
                        .background(
                            if (dossier.compositeThreatRating > 60) AlertRed.copy(alpha = 0.2f)
                            else NeonEmerald.copy(alpha = 0.2f)
                        )
                        .padding(horizontal = 6.dp, vertical = 2.dp)
                ) {
                    Text(
                        text = "GEFAHR ${dossier.compositeThreatRating}/100",
                        color = if (dossier.compositeThreatRating > 60) AlertRed else NeonEmerald,
                        fontSize = 9.sp,
                        fontWeight = FontWeight.Bold,
                        fontFamily = FontFamily.Monospace
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // 3-Pillar Quick Metrics
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                MetricSnippetTile(
                    title = "POLITIK",
                    value = "${dossier.political.stabilityIndex}%",
                    sub = "Stabilität",
                    color = Color(0xFF64B5F6),
                    modifier = Modifier.weight(1f)
                )
                MetricSnippetTile(
                    title = "SICHERHEIT",
                    value = "${dossier.crime.safetyScore}/100",
                    sub = "Index",
                    color = NeonEmerald,
                    modifier = Modifier.weight(1f)
                )
                MetricSnippetTile(
                    title = "POLIZEI",
                    value = "${dossier.police.dispatches.size}",
                    sub = "Eil-Einsätze",
                    color = AlertAmber,
                    modifier = Modifier.weight(1f)
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            // Intelligence Recon Snippets Row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                MetricSnippetTile(
                    title = "DORF-KATASTER",
                    value = "${dossier.villageDossier?.population ?: 3500} EW",
                    sub = "Mikro-Dossier",
                    color = NeonEmerald,
                    modifier = Modifier.weight(1f)
                )
                MetricSnippetTile(
                    title = "SONDERLAGEN",
                    value = "${dossier.activeOperations.size}",
                    sub = "Live-Einsätze",
                    color = AlertRed,
                    modifier = Modifier.weight(1f)
                )
                MetricSnippetTile(
                    title = "SIGINT FUNK",
                    value = "${dossier.sigintIntercepts.size}",
                    sub = "Abfangkanäle",
                    color = Color(0xFF00E5FF),
                    modifier = Modifier.weight(1f)
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            Text(
                text = dossier.sitrepSummary,
                color = TextSecondary,
                fontSize = 10.sp,
                fontFamily = FontFamily.Monospace,
                lineHeight = 15.sp
            )

            Spacer(modifier = Modifier.height(12.dp))

            Button(
                onClick = onGenerate,
                enabled = !isGenerating,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(42.dp)
                    .testTag("run_sitrep_button"),
                colors = ButtonDefaults.buttonColors(
                    containerColor = NeonCyan,
                    contentColor = CyberBlack
                ),
                shape = RoundedCornerShape(6.dp)
            ) {
                if (isGenerating) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(16.dp),
                        color = CyberBlack,
                        strokeWidth = 2.dp
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "LAGEBERICHT WIRD SYNTHETISIERT...",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        fontFamily = FontFamily.Monospace
                    )
                } else {
                    Text(
                        text = "VOLLSTÄNDIGEN KI-LAGEBERICHT ERSTELLEN",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Black,
                        fontFamily = FontFamily.Monospace
                    )
                }
            }
        }
    }
}

@Composable
fun MetricSnippetTile(
    title: String,
    value: String,
    sub: String,
    color: Color,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(6.dp))
            .background(Color(0xFF0B1220))
            .border(1.dp, color.copy(alpha = 0.3f), RoundedCornerShape(6.dp))
            .padding(8.dp)
    ) {
        Column {
            Text(text = title, color = color, fontSize = 9.sp, fontFamily = FontFamily.Monospace, fontWeight = FontWeight.Bold)
            Text(text = value, color = TextPrimary, fontSize = 14.sp, fontFamily = FontFamily.Monospace, fontWeight = FontWeight.Black)
            Text(text = sub, color = TextMuted, fontSize = 8.sp, fontFamily = FontFamily.Monospace)
        }
    }
}

@Composable
fun PoliticalLandscapeCard(political: PoliticalLandscape) {
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        // Header
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(8.dp))
                .background(CyberCardBg)
                .border(1.dp, Color(0xFF64B5F6).copy(alpha = 0.5f), RoundedCornerShape(8.dp))
                .padding(14.dp)
        ) {
            Column {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(imageVector = Icons.Default.Balance, contentDescription = null, tint = Color(0xFF64B5F6), modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "POLITISCHE STRÖMUNGEN // ${political.targetName.uppercase()}",
                            color = Color(0xFF64B5F6),
                            fontSize = 11.sp,
                            fontFamily = FontFamily.Monospace,
                            fontWeight = FontWeight.Bold
                        )
                    }

                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(3.dp))
                            .background(Color(0xFF64B5F6).copy(alpha = 0.2f))
                            .padding(horizontal = 6.dp, vertical = 2.dp)
                    ) {
                        Text(
                            text = "STABILITÄT ${political.stabilityIndex}%",
                            color = Color(0xFF64B5F6),
                            fontSize = 9.sp,
                            fontWeight = FontWeight.Bold,
                            fontFamily = FontFamily.Monospace
                        )
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))

                Text(
                    text = "Regierungsführung: ${political.governingCoalition}",
                    color = TextPrimary,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    fontFamily = FontFamily.Monospace
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = "Spitze: ${political.headOfGovernment} | Polarisierung: ${political.polarizationLevel}",
                    color = TextSecondary,
                    fontSize = 10.sp,
                    fontFamily = FontFamily.Monospace
                )
                Spacer(modifier = Modifier.height(4.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.CheckCircle,
                        contentDescription = null,
                        tint = NeonEmerald,
                        modifier = Modifier.size(12.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = "STATUS: TAGESAKTUELL SYNCHRONISIERT // AMTIERENDE PERSONEN VERIFIZIERT",
                        color = NeonEmerald,
                        fontSize = 8.sp,
                        fontFamily = FontFamily.Monospace,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }

        // Factions
        Text(
            text = "PARTEIEN & POLITISCHE BEWEGUNGEN",
            color = Color(0xFF64B5F6),
            fontSize = 10.sp,
            fontFamily = FontFamily.Monospace,
            fontWeight = FontWeight.Bold
        )

        political.factions.forEach { faction ->
            FactionTile(faction = faction)
        }

        // Protests & Civil Movement
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(8.dp))
                .background(CyberCardBg)
                .border(1.dp, AlertAmber.copy(alpha = 0.4f), RoundedCornerShape(8.dp))
                .padding(12.dp)
        ) {
            Column {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(imageVector = Icons.Default.Campaign, contentDescription = null, tint = AlertAmber, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "PROTEST- & DEMONSTRATIONSLAGE",
                        color = AlertAmber,
                        fontSize = 10.sp,
                        fontFamily = FontFamily.Monospace,
                        fontWeight = FontWeight.Bold
                    )
                }
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = political.protestAndDemonstrationStatus,
                    color = TextSecondary,
                    fontSize = 10.sp,
                    fontFamily = FontFamily.Monospace,
                    lineHeight = 15.sp
                )
            }
        }

        // Geopolitical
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
                    text = "GEOSTRATEGISCHE AUSRICHTUNG & BÜNDNISSE",
                    color = NeonCyan,
                    fontSize = 10.sp,
                    fontFamily = FontFamily.Monospace,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = political.geopoliticalAlignment,
                    color = TextSecondary,
                    fontSize = 10.sp,
                    fontFamily = FontFamily.Monospace,
                    lineHeight = 15.sp
                )
            }
        }
    }
}

@Composable
fun FactionTile(faction: PoliticalFaction) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(6.dp))
            .background(Color(0xFF091122))
            .border(
                1.dp,
                if (faction.isGoverning) NeonCyan.copy(alpha = 0.5f) else CyberCardBorder,
                RoundedCornerShape(6.dp)
            )
            .padding(10.dp)
    ) {
        Column {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = faction.name,
                        color = if (faction.isGoverning) NeonCyan else TextPrimary,
                        fontSize = 11.sp,
                        fontFamily = FontFamily.Monospace,
                        fontWeight = FontWeight.Bold
                    )
                    if (faction.isGoverning) {
                        Spacer(modifier = Modifier.width(6.dp))
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(3.dp))
                                .background(NeonCyan.copy(alpha = 0.2f))
                                .padding(horizontal = 4.dp, vertical = 1.dp)
                        ) {
                            Text(text = "REGIEREND", color = NeonCyan, fontSize = 8.sp, fontFamily = FontFamily.Monospace, fontWeight = FontWeight.Bold)
                        }
                    }
                }

                Text(
                    text = faction.powerShare,
                    color = TextSecondary,
                    fontSize = 10.sp,
                    fontFamily = FontFamily.Monospace,
                    fontWeight = FontWeight.Bold
                )
            }

            Spacer(modifier = Modifier.height(3.dp))
            Text(
                text = "Ausrichtung: ${faction.orientation} | Trend: ${faction.trend}",
                color = TextMuted,
                fontSize = 9.sp,
                fontFamily = FontFamily.Monospace
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = "Schwerpunkte: ${faction.coreAgenda}",
                color = TextSecondary,
                fontSize = 10.sp,
                fontFamily = FontFamily.Monospace
            )
        }
    }
}

@Composable
fun CrimeStatisticsCard(crime: CrimeStatistics) {
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        // Crime Header Box
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(8.dp))
                .background(CyberCardBg)
                .border(1.dp, AlertAmber.copy(alpha = 0.5f), RoundedCornerShape(8.dp))
                .padding(14.dp)
        ) {
            Column {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(imageVector = Icons.Default.Policy, contentDescription = null, tint = AlertAmber, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "KRIMINALSTATISTIK // ${crime.targetName.uppercase()}",
                            color = AlertAmber,
                            fontSize = 11.sp,
                            fontFamily = FontFamily.Monospace,
                            fontWeight = FontWeight.Bold
                        )
                    }

                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(3.dp))
                            .background(NeonEmerald.copy(alpha = 0.2f))
                            .padding(horizontal = 6.dp, vertical = 2.dp)
                    ) {
                        Text(
                            text = "SICHERHEIT ${crime.safetyScore}/100",
                            color = NeonEmerald,
                            fontSize = 9.sp,
                            fontWeight = FontWeight.Bold,
                            fontFamily = FontFamily.Monospace
                        )
                    }
                }

                Spacer(modifier = Modifier.height(6.dp))

                Text(
                    text = "Kriminalitätsindex: ${crime.crimeIndex}/100 • ${crime.comparisonRanking}",
                    color = TextSecondary,
                    fontSize = 10.sp,
                    fontFamily = FontFamily.Monospace
                )
            }
        }

        // Metrics breakdown
        Text(
            text = "DELIKTSBEREICHE & AUFKLÄRUNGSQUOTEN",
            color = AlertAmber,
            fontSize = 10.sp,
            fontFamily = FontFamily.Monospace,
            fontWeight = FontWeight.Bold
        )

        crime.metrics.forEach { metric ->
            CrimeMetricTile(metric = metric)
        }

        // Hotspots
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(8.dp))
                .background(CyberCardBg)
                .border(1.dp, AlertRed.copy(alpha = 0.4f), RoundedCornerShape(8.dp))
                .padding(12.dp)
        ) {
            Column {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(imageVector = Icons.Default.Warning, contentDescription = null, tint = AlertRed, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "IDENTIFIZIERTE KRIMINALITÄTS-BRENNPUNKTE",
                        color = AlertRed,
                        fontSize = 10.sp,
                        fontFamily = FontFamily.Monospace,
                        fontWeight = FontWeight.Bold
                    )
                }

                Spacer(modifier = Modifier.height(6.dp))

                crime.securityHotspots.forEach { spot ->
                    Row(
                        modifier = Modifier.padding(vertical = 2.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(text = "• ", color = AlertRed, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        Text(text = spot, color = TextPrimary, fontSize = 10.sp, fontFamily = FontFamily.Monospace)
                    }
                }
            }
        }

        // Prevention Strategy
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
                    text = "STRATEGIE DER SICHERHEITSBEHÖRDEN",
                    color = NeonCyan,
                    fontSize = 10.sp,
                    fontFamily = FontFamily.Monospace,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = crime.preventionFocus,
                    color = TextSecondary,
                    fontSize = 10.sp,
                    fontFamily = FontFamily.Monospace,
                    lineHeight = 15.sp
                )
            }
        }
    }
}

@Composable
fun CrimeMetricTile(metric: CrimeMetric) {
    val badgeColor = when (metric.riskLevel) {
        "HOCH" -> AlertRed
        "ERHÖHT" -> AlertAmber
        "MODERAT" -> NeonCyan
        else -> NeonEmerald
    }

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(6.dp))
            .background(Color(0xFF091122))
            .border(1.dp, CyberCardBorder, RoundedCornerShape(6.dp))
            .padding(10.dp)
    ) {
        Column {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = metric.categoryName,
                    color = TextPrimary,
                    fontSize = 11.sp,
                    fontFamily = FontFamily.Monospace,
                    fontWeight = FontWeight.Bold
                )
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(3.dp))
                        .background(badgeColor.copy(alpha = 0.2f))
                        .padding(horizontal = 5.dp, vertical = 1.dp)
                ) {
                    Text(
                        text = metric.riskLevel,
                        color = badgeColor,
                        fontSize = 8.sp,
                        fontWeight = FontWeight.Bold,
                        fontFamily = FontFamily.Monospace
                    )
                }
            }

            Spacer(modifier = Modifier.height(4.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "Aufklärung: ${metric.clearanceRatePercent}% (${metric.trendDescription})",
                    color = TextSecondary,
                    fontSize = 10.sp,
                    fontFamily = FontFamily.Monospace
                )
                Text(
                    text = metric.incidenceRate,
                    color = TextMuted,
                    fontSize = 9.sp,
                    fontFamily = FontFamily.Monospace
                )
            }
        }
    }
}

@Composable
fun PoliceOperationsCard(police: PoliceReportSummary) {
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        // Police Readiness Card
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(8.dp))
                .background(CyberCardBg)
                .border(1.dp, AlertRed.copy(alpha = 0.5f), RoundedCornerShape(8.dp))
                .padding(14.dp)
        ) {
            Column {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(imageVector = Icons.Default.LocalPolice, contentDescription = null, tint = AlertRed, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "POLIZEILICHE EINSATZLAGE // ${police.targetName.uppercase()}",
                            color = AlertRed,
                            fontSize = 11.sp,
                            fontFamily = FontFamily.Monospace,
                            fontWeight = FontWeight.Bold
                        )
                    }

                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(3.dp))
                            .background(NeonEmerald.copy(alpha = 0.2f))
                            .padding(horizontal = 6.dp, vertical = 2.dp)
                    ) {
                        Text(
                            text = "AKTIV",
                            color = NeonEmerald,
                            fontSize = 9.sp,
                            fontWeight = FontWeight.Bold,
                            fontFamily = FontFamily.Monospace
                        )
                    }
                }

                Spacer(modifier = Modifier.height(6.dp))

                Text(
                    text = police.readinessStatus,
                    color = TextPrimary,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold,
                    fontFamily = FontFamily.Monospace
                )
                Text(
                    text = "Präsenz: ${police.activeDutyStrength}",
                    color = TextSecondary,
                    fontSize = 10.sp,
                    fontFamily = FontFamily.Monospace
                )
            }
        }

        // Live Dispatches
        Text(
            text = "AKTUELLE EINSATZBERICHTE & BLAULICHT-MELDUNGEN",
            color = AlertRed,
            fontSize = 10.sp,
            fontFamily = FontFamily.Monospace,
            fontWeight = FontWeight.Bold
        )

        police.dispatches.forEach { dispatch ->
            PoliceDispatchTile(dispatch = dispatch)
        }

        // Public Advisory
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
                    text = "BÜRGERHINWEIS DER POLIZEI",
                    color = NeonCyan,
                    fontSize = 10.sp,
                    fontFamily = FontFamily.Monospace,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = police.publicSafetyNotice,
                    color = TextSecondary,
                    fontSize = 10.sp,
                    fontFamily = FontFamily.Monospace,
                    lineHeight = 15.sp
                )
            }
        }
    }
}

@Composable
fun PoliceDispatchTile(dispatch: PoliceDispatch) {
    val severityColor = when (dispatch.priority) {
        "HOCH", "EIL-ALARM" -> AlertRed
        "WARNUNG" -> AlertAmber
        else -> NeonCyan
    }

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(6.dp))
            .background(Color(0xFF091122))
            .border(1.dp, severityColor.copy(alpha = 0.3f), RoundedCornerShape(6.dp))
            .padding(10.dp)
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
                            .clip(RoundedCornerShape(3.dp))
                            .background(severityColor.copy(alpha = 0.2f))
                            .padding(horizontal = 4.dp, vertical = 1.dp)
                    ) {
                        Text(
                            text = dispatch.category,
                            color = severityColor,
                            fontSize = 8.sp,
                            fontWeight = FontWeight.Bold,
                            fontFamily = FontFamily.Monospace
                        )
                    }
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = dispatch.dispatchId,
                        color = TextMuted,
                        fontSize = 9.sp,
                        fontFamily = FontFamily.Monospace
                    )
                }

                Text(
                    text = dispatch.timeAgo,
                    color = TextSecondary,
                    fontSize = 9.sp,
                    fontFamily = FontFamily.Monospace,
                    fontWeight = FontWeight.Bold
                )
            }

            Spacer(modifier = Modifier.height(4.dp))

            Text(
                text = dispatch.title,
                color = TextPrimary,
                fontSize = 11.sp,
                fontFamily = FontFamily.Monospace,
                fontWeight = FontWeight.Bold
            )

            Spacer(modifier = Modifier.height(2.dp))

            Text(
                text = dispatch.summary,
                color = TextSecondary,
                fontSize = 10.sp,
                fontFamily = FontFamily.Monospace,
                lineHeight = 14.sp
            )

            Spacer(modifier = Modifier.height(4.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "Sektor: ${dispatch.locationSector}",
                    color = TextMuted,
                    fontSize = 9.sp,
                    fontFamily = FontFamily.Monospace
                )
                Text(
                    text = dispatch.operationalStatus,
                    color = if (dispatch.operationalStatus.contains("ABGESCHLOSSEN") || dispatch.operationalStatus.contains("GESTELLT")) NeonEmerald else AlertAmber,
                    fontSize = 9.sp,
                    fontFamily = FontFamily.Monospace,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}

@Composable
fun SitrepDossierView(sitrep: String, targetName: String, context: Context) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(8.dp))
            .background(Color(0xFF091122))
            .border(1.dp, NeonEmerald.copy(alpha = 0.6f), RoundedCornerShape(8.dp))
            .padding(14.dp)
            .testTag("sitrep_dossier_box")
    ) {
        Column {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "TAKTISCHER LAGEBERICHT // ${targetName.uppercase()}",
                    color = NeonEmerald,
                    fontSize = 11.sp,
                    fontFamily = FontFamily.Monospace,
                    fontWeight = FontWeight.Bold
                )
                IconButton(
                    onClick = {
                        val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                        clipboard.setPrimaryClip(ClipData.newPlainText("OSINT SITREP", sitrep))
                        Toast.makeText(context, "Lagebericht kopiert", Toast.LENGTH_SHORT).show()
                    },
                    modifier = Modifier.size(28.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.ContentCopy,
                        contentDescription = "Lagebericht kopieren",
                        tint = NeonCyan,
                        modifier = Modifier.size(16.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            SelectionContainer {
                Text(
                    text = sitrep,
                    color = TextPrimary,
                    fontSize = 11.sp,
                    fontFamily = FontFamily.Monospace,
                    lineHeight = 17.sp
                )
            }
        }
    }
}

@Composable
fun TerminalMessageTile(msg: TerminalMessage) {
    val isOperator = msg.sender == "OPERATOR"
    val badgeColor = if (isOperator) AlertAmber else NeonCyan
    val borderColor = if (isOperator) AlertAmber.copy(alpha = 0.3f) else CyberCardBorder

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(8.dp))
            .background(if (isOperator) Color(0xFF131A26) else CyberCardBg)
            .border(1.dp, borderColor, RoundedCornerShape(8.dp))
            .padding(12.dp)
    ) {
        Column {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = if (isOperator) "> OPERATOR-ÜBERTRAGUNG" else "OSINT NEXUS KI-ANALYST",
                    color = badgeColor,
                    fontSize = 10.sp,
                    fontFamily = FontFamily.Monospace,
                    fontWeight = FontWeight.Bold
                )
            }
            Spacer(modifier = Modifier.height(4.dp))
            SelectionContainer {
                Text(
                    text = msg.text,
                    color = TextPrimary,
                    fontSize = 11.sp,
                    fontFamily = FontFamily.Monospace,
                    lineHeight = 16.sp
                )
            }
        }
    }
}

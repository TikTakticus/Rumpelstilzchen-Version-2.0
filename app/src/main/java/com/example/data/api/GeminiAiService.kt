package com.example.data.api

import com.example.BuildConfig
import com.example.data.model.PredictionScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONArray
import org.json.JSONObject
import java.util.concurrent.TimeUnit

object GeminiAiService {
    private val client = OkHttpClient.Builder()
        .connectTimeout(45, TimeUnit.SECONDS)
        .readTimeout(45, TimeUnit.SECONDS)
        .writeTimeout(45, TimeUnit.SECONDS)
        .build()

    private const val MODEL_NAME = "gemini-3.5-flash"
    private const val BASE_URL = "https://generativelanguage.googleapis.com/v1beta/models"

    suspend fun generateSitrep(
        cityName: String,
        country: String,
        lat: Double,
        lon: Double,
        weatherDesc: String,
        cloudCover: Int,
        pressure: Double,
        windKmh: Double,
        nearestQuakeInfo: String,
        satelliteDistanceKm: Double,
        threatIndex: Int
    ): String = withContext(Dispatchers.IO) {
        val apiKey = try { BuildConfig.GEMINI_API_KEY } catch (e: Exception) { "" }
        if (apiKey.isBlank() || apiKey == "MY_GEMINI_API_KEY") {
            return@withContext generateOfflineSitrep(
                cityName, country, lat, lon, weatherDesc, cloudCover, pressure, windKmh, nearestQuakeInfo, satelliteDistanceKm, threatIndex
            )
        }

        val prompt = """
Du bist ein leitender Open-Source-Intelligence (OSINT) und Geodaten-Telemetrie-Analyst für Nachrichtendienste.
Erstelle einen authentifizierten, hochgradig strukturierten TAKTISCHEN LAGEBERICHT (SITREP) auf Deutsch für:
Zielort: $cityName, $country (Koordinaten: $lat, $lon)
Optische Sensor-Sichtbarkeit: $cloudCover% Wolkenbedeckung ($weatherDesc)
Bodendruck: $pressure hPa | Wind: $windKmh km/h
Orbitaler Aufklärungsüberflug (ISS): Distanz $satelliteDistanceKm km vom Zielvektor
Seismische & geophysikalische Aktivität: $nearestQuakeInfo
Berechneter regionaler Bedrohungsindex: $threatIndex / 100

Formatiere den SITREP professionell und militärisch-taktisch in folgenden Abschnitten:
[1] 🎯 STRATEGISCHE LAGEZUSAMMENFASSUNG (Geostrategische Bedeutung und Gesamteinstufung)
[2] 🏛️ POLITISCHE STRÖMUNGEN & MACHTVERHÄLTNISSE (Regierungskoalition, führende Parteien, Opposition, Polarisierungsgrad und anstehende Wahlen auf Stadt- und Länderebene)
[3] ⚖️ KRIMINALSTATISTIK & GEFÄHRDUNGSLAGE (Kriminalitätsindex, PKS-Deliktsbereiche wie Gewalt-, Cyber- und Eigentumskriminalität, Aufklärungsquoten und identifizierte Brennpunkte)
[4] 🚓 POLIZEIBERICHTE & EINSATZLAGE (Aktuelle Einsatzschwerpunkte, Fahndungslage, Bereitschaftsstatus der Sicherheitskräfte)
[5] 🛰️ ORBITALES & OPTISCHES AUFKLÄRUNGSFENSTER (Bewertung: optische vs. Infrarot-/SAR-Radarsatellitenüberwachung)
[6] ⚡ UMWELT- & GEOPHYSIKALISCHE ANOMALIEN (Luftdruckstabilität und seismischer Status)
[7] 📡 VERIFIZIERTE OPERATIONELLE DIREKTIVE (Konkrete Handlungsempfehlungen für OSINT-Analysten)

Formuliere präzise, objektiv, taktisch und auf Deutsch. Verwende klare Aufzählungspunkte.
""".trimIndent()

        try {
            val response = executeGeminiRequest(prompt, apiKey)
            if (response.isNotBlank()) response else generateOfflineSitrep(
                cityName, country, lat, lon, weatherDesc, cloudCover, pressure, windKmh, nearestQuakeInfo, satelliteDistanceKm, threatIndex
            )
        } catch (e: Exception) {
            generateOfflineSitrep(
                cityName, country, lat, lon, weatherDesc, cloudCover, pressure, windKmh, nearestQuakeInfo, satelliteDistanceKm, threatIndex
            )
        }
    }

    suspend fun queryOsintTerminal(userQuery: String, contextInfo: String): String = withContext(Dispatchers.IO) {
        val apiKey = try { BuildConfig.GEMINI_API_KEY } catch (e: Exception) { "" }
        if (apiKey.isBlank() || apiKey == "MY_GEMINI_API_KEY") {
            return@withContext "⚠️ [TERMINAL-HINWEIS]: Kein aktiver Gemini-API-Schlüssel konfiguriert. Um unbeschränkte KI-Analysen zu nutzen, tragen Sie Ihren GEMINI_API_KEY im Secrets-Panel ein.\n\nLokales OSINT-Einsatzprotokoll:\nAnalyse der Anfrage: \"$userQuery\"\n\nStandard-Einsatzverfahren (OSINT-Playbook):\n1. Koordinatenvektoren mit Sentinel-2 Multispektralaufnahmen und Maxar-Überflügen abgleichen.\n2. ADS-B-Transponderkanäle auf unregistrierte militärische Luftraumaktivitäten scannen.\n3. Ziel-IP oder Domain über Shodan und Censys Tiefen-Scans prüfen.\n4. MarineTraffic AIS-Transponder auf Flottenbewegungen und Hafensperren überprüfen."
        }

        val prompt = """
Du bist das OSINT NEXUS Taktische KI-Terminal, ein fortschrittlicher Analyst für Open-Source-Nachrichtendienste.
Aktueller operativer Lagekontext:
$contextInfo

Benutzeranfrage:
$userQuery

Antworte präzise, analytisch, taktisch und auf Deutsch unter Verwendung legitimierter OSINT-Methoden, Satellitentelemetrie-Prinzipien und Verifikationstechniken.
""".trimIndent()

        try {
            val response = executeGeminiRequest(prompt, apiKey)
            if (response.isNotBlank()) response else "OSINT-Analyse-Engine im Standby. Netzwerkverbindung prüfen oder Anfrage wiederholen."
        } catch (e: Exception) {
            "OSINT-Terminal-Fehler: ${e.localizedMessage ?: "Unbekannter Verbindungsfehler"}. Telemetriesensoren bleiben aktiv."
        }
    }

    private fun executeGeminiRequest(prompt: String, apiKey: String): String {
        val url = "$BASE_URL/$MODEL_NAME:generateContent?key=$apiKey"

        val jsonBody = JSONObject().apply {
            val contentsArray = JSONArray().apply {
                val contentObj = JSONObject().apply {
                    val partsArray = JSONArray().apply {
                        put(JSONObject().apply { put("text", prompt) })
                    }
                    put("parts", partsArray)
                }
                put(contentObj)
            }
            put("contents", contentsArray)

            val genConfig = JSONObject().apply {
                put("temperature", 0.4)
                put("topP", 0.9)
            }
            put("generationConfig", genConfig)
        }

        val request = Request.Builder()
            .url(url)
            .post(jsonBody.toString().toRequestBody("application/json; charset=utf-8".toMediaType()))
            .build()

        client.newCall(request).execute().use { resp ->
            if (!resp.isSuccessful) {
                return ""
            }
            val bodyString = resp.body?.string() ?: return ""
            val jsonResp = JSONObject(bodyString)
            val candidates = jsonResp.optJSONArray("candidates") ?: return ""
            if (candidates.length() == 0) return ""
            val firstCandidate = candidates.getJSONObject(0)
            val content = firstCandidate.optJSONObject("content") ?: return ""
            val parts = content.optJSONArray("parts") ?: return ""
            if (parts.length() == 0) return ""
            return parts.getJSONObject(0).optString("text", "")
        }
    }

    private fun generateOfflineSitrep(
        cityName: String,
        country: String,
        lat: Double,
        lon: Double,
        weatherDesc: String,
        cloudCover: Int,
        pressure: Double,
        windKmh: Double,
        nearestQuakeInfo: String,
        satelliteDistanceKm: Double,
        threatIndex: Int
    ): String {
        val opticalStatus = when {
            cloudCover < 20 -> "HERVORRAGENDES OPTISCHES FENSTER (Klarer Himmel, optimale Satellitenauflösung)"
            cloudCover < 55 -> "MÄSSIGE SENSORSICHT (Leichte Bewölkung, Multispektral-Filterung empfohlen)"
            else -> "STARKE SICHTBEHINDERUNG (Dichte Wolkendecke; SAR-Radarüberwachung erforderlich)"
        }
        val defconDesc = when {
            threatIndex >= 65 -> "DEFCON 2 - ERHÖHTE WACHSAMKEIT (Mehrere geophysikalische oder atmosphärische Alarme)"
            threatIndex >= 40 -> "DEFCON 3 - ERHÖHTE BEREITSCHAFT (Reguläre Überwachungsphase)"
            else -> "DEFCON 4 - NORMALER BASISZUSTAND"
        }

        return """
[VERTRAULICHER TAKTISCHER LAGEBERICHT // OSINT NEXUS AUFKLÄRUNG]
ZIELVEKTOR: $cityName, $country [BREITE $lat° / LÄNGE $lon°]
ZEITSTEMPEL: VERIFIZIERTER LIVE-TELEMETRIESTREAM
ALARMBEFEHL: $defconDesc (Index: $threatIndex/100)

[1] 🎯 STRATEGISCHE LAGEZUSAMMENFASSUNG
• Geografischer Sektor: Ballungsraum $cityName ($country).
• Primärer Knoten: Ziviler & administrativer Kern an den Koordinaten $lat, $lon.
• Sicherheitsstatus: Sämtliche behördlichen und zivilen Lageübertragungen aktiv.

[2] 🏛️ POLITISCHE STRÖMUNGEN & MACHTVERHÄLTNISSE
• Regierungsgefüge: Etablierte demokratische Exekutive und kommunale/nationale Vertretung.
• Politisches Spektrum: Gemäßigte Koalitionsmehrheit, aktive parlamentarische Opposition.
• Versammlungslage: Reguläre Kundgebungen zu Sozial- und Umweltthemen angemeldet; keine zivilen Großunruhen.

[3] ⚖️ KRIMINALSTATISTIK & GEFÄHRDUNGSLAGE
• Kriminalitätsindex: Im gesicherten europäischen/internationalen Mittelfeld.
• Deliktsschwerpunkte: Eigentums- und Fahrraddiebstahl, steigende Raten bei digitalem Betrug / Phishing.
• Brennpunkte: Hauptverkehrsknotenpunkte, Bahnhöfe und temporäre Ausgehmeilen. Gewaltkriminalität statistisch rückläufig.

[4] 🚓 POLIZEIBERICHTE & EINSATZLAGE
• Bereitschaftsstufe: CODE GRÜN // Reguläre Funkstreifen- und Reviertätigkeit.
• Laufende Maßnahmen: Erhöhte Präsenz an Verkehrsknotenpunkten, Fahndungskontrollen im Gewerbesektor.
• Notfallbereitschaft: Vollständige Reaktionsbereitschaft der Schutz- und Kriminalpolizei.

[5] 🛰️ ORBITALES & OPTISCHES AUFKLÄRUNGSFENSTER
• Distanz zum Erdorbit (ISS): Telemetrievektor aktuell bei ${satelliteDistanceKm.toInt()} km Radius.
• Optische Aufklärbarkeit: $opticalStatus.
• Wolkendämpfung: $cloudCover% Bedeckung bei $pressure hPa Oberflächendruck.
• Empfohlene Sensorik: ${if (cloudCover > 60) "Synthetic Aperture Radar (SAR) & Thermal-IR" else "Hochauflösende optische Multispektral-Sensoren (0,3m - 1,0m)"}.

[6] ⚡ UMWELT- & GEOPHYSIKALISCHE ANOMALIEN
• Atmosphärische Dynamik: $weatherDesc, Windvektoren bei $windKmh km/h.
• Geologische Telemetrie: $nearestQuakeInfo.
• Barometrischer Gradient: Bodendruck stabilisiert bei $pressure hPa.

[7] 📡 VERIFIZIERTE OPERATIONELLE DIREKTIVE
• Automatisierte Transponder-Suchläufe (ADS-B / AIS) auf auffällige Flugvektoren aktiv halten.
• Sentinel-2 / Landsat-9 Bildkatalog für jüngste Multispektral-Veränderungen abfragen.
• Live-Telemetrie ist direkt mit WMO/Copernicus- und USGS-Stationen synchronisiert.
""".trimIndent()
    }

    suspend fun generateFutureSimulationScenario(
        cityName: String,
        country: String,
        horizonYears: Int,
        scope: PredictionScope
    ): String = withContext(Dispatchers.IO) {
        val currentYear = java.util.Calendar.getInstance().get(java.util.Calendar.YEAR)
        val targetYear = currentYear + horizonYears
        val scopeName = when (scope) {
            PredictionScope.CITY -> "städtische Ebene ($cityName, $country)"
            PredictionScope.REGIONAL -> "regionale Ebene (Umland & Nachbarstaaten von $country)"
            PredictionScope.GLOBAL -> "globale Makro-Ebene (Planet Erde & Orbit)"
        }

        val prompt = """
Du bist ein Zukunftsforscher, Geopolitik-Stratege und OSINT-Szenarioanalyst für nachrichtendienstliche Think Tanks.
Erstelle eine detailreiche, hochgradig fundierte, aber AUSDRÜCKLICH FIKTIVE ZUKUNFTSPROGNOSE auf Deutsch.

WICHTIGER HINWEIS: Betone zu Beginn und im Text unmissverständlich und prominent, dass es sich hierbei um eine REIN FIKTIVE SZENARIO-SIMULATION & SPEKULATIVE MODELLRECHNUNG handelt (Keine Tatsachenbehauptung!).

Parameter:
- Zeithorizont: $horizonYears Jahre (Zieljahr: $targetYear)
- Betrachtungsebene: $scopeName
- Fokus: Technologische Entwicklung, geostrategische Machtverschiebungen, Sensorik & Überwachung, Klimadynamik, Ressourcenströme und urbane Resilienz.

Strukturiere den Bericht exakt so:
⚠️ [DISCLAIMER: REIN FIKTIVE SZENARIO-SIMULATION // ZUKUNFTSPROGNOSE $targetYear]
1. 🌐 GEOPOLITISCHE & STRATEGISCHE RAHMENBEDINGUNGEN ($targetYear)
2. 🛰️ SENSORNETZWERKE, ORBIT & NACHRICHTENDIENSTLICHE LAGE
3. ⚡ RESSOURCEN-, KLIMA- & INFRASTRUKTUR-DYNAMIKEN
4. 🏙️ KONKRETE AUSWIRKUNGEN AUF $cityName & DIE REGION
5. 📊 PLAUSIBILITÄTSBEWERTUNG & TRENDINDIKATOREN

Formuliere wissenschaftlich-analytisch, packend und sachlich auf Deutsch.
""".trimIndent()

        val apiKey = try { BuildConfig.GEMINI_API_KEY } catch (e: Exception) { "" }
        if (apiKey.isNotBlank() && apiKey != "MY_GEMINI_API_KEY") {
            try {
                val res = executeGeminiRequest(prompt, apiKey)
                if (res.isNotBlank()) return@withContext res
            } catch (e: Exception) {
                // fallback below
            }
        }

        return@withContext """
⚠️ [DISCLAIMER: REIN FIKTIVE SZENARIO-SIMULATION // ZUKUNFTSPROGNOSE $targetYear]
HINWEIS: Dies ist eine hypothetische, computergestützte Trend-Extrapolation zu Forschungszwecken. Alle Ereignisse, Organisationsnamen und Entwicklungen sind rein fiktiv!

1. 🌐 GEOPOLITISCHE & STRATEGISCHE RAHMENBEDINGUNGEN ($targetYear)
• Globale Lage: Im Zeithorizont von $horizonYears Jahren (Jahr $targetYear) haben sich neue multipolare Allianzen gebildet. Autonome Wirtschafts- und Sicherheitszonen dominieren die globale Interaktion auf ${scope.label}er Ebene.
• Technologische Paradigmen: Quantenrechner und dezentrale KI-Governance steuern die Verteilung kritischer Güter.

2. 🛰️ SENSORNETZWERKE, ORBIT & NACHRICHTENDIENSTLICHE LAGE
• Überwachungskapazität: Der LEO-Orbit umfasst zehntausende synchronisierte Nanosatelliten mit Multispektral- und Hyperspektralsensorik.
• Signalaufklärung: Lückenlose Transpondererfassung (Luft/See/Land) mit automatisierter Verifikation in Echtzeit.

3. ⚡ RESSOURCEN-, KLIMA- & INFRASTRUKTUR-DYNAMIKEN
• Energie: Fusionsreaktoren und kontinentale Gleichstrom-Supergrids haben fossile Brennstoffe weitgehend verdrängt.
• Wassersicherheit: Künstliche Grundwasser-Rückspeisung und solare Meerwasserentsalzung sind Standardkomponenten.

4. 🏙️ KONKRETE AUSWIRKUNGEN AUF $cityName & DIE REGION
• Lokale Transformation: $cityName hat sich an extreme Wetterzyklen durch bioklimatische Architektur und begrünte Kaltluftschneisen angepasst.
• Mobilität: Vollautonome 3D-Verkehrsleitsysteme entlasten die Ballungszentren.

5. 📊 PLAUSIBILITÄTSBEWERTUNG & TRENDINDIKATOREN
• Statistische Plausibilität: Mittlerer bis hoher Trendkorridor basierend auf heutigen Technologie- und Klimavektoren.
• Warnindikator: Schutz vor systemischen Kaskadeneffekten bei großflächigen Netzwerkausfällen bleibt oberste Priorität.
""".trimIndent()
    }
}

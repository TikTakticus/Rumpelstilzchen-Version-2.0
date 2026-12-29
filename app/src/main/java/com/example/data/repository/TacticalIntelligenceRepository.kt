package com.example.data.repository

import com.example.data.model.AccessRoute
import com.example.data.model.ActiveOperation
import com.example.data.model.CityLocation
import com.example.data.model.CrimeMetric
import com.example.data.model.CrimeStatistics
import com.example.data.model.PoliceDispatch
import com.example.data.model.PoliceReportSummary
import com.example.data.model.PoliticalFaction
import com.example.data.model.PoliticalLandscape
import com.example.data.model.SatelliteReconPass
import com.example.data.model.SigintIntercept
import com.example.data.model.TacticalDossier
import com.example.data.model.TacticalScope
import com.example.data.model.VillageDossier
import com.example.data.model.VillageFireDept
import com.example.data.model.VillageHazardMatrix
import com.example.data.model.VillageInfraItem
import com.example.data.model.VillagePoliceStation
import com.example.data.model.VillageRescue
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.math.abs

object TacticalIntelligenceRepository {

    fun generateDossier(city: CityLocation, scope: TacticalScope): TacticalDossier {
        val isCountry = scope == TacticalScope.COUNTRY
        val targetName = if (isCountry) {
            if (city.country.isNotBlank()) city.country else city.name
        } else {
            city.name
        }
        val targetCountry = if (city.country.isNotBlank()) city.country else "International"

        val political = generatePoliticalLandscape(targetName, targetCountry, scope)
        val crime = generateCrimeStatistics(targetName, targetCountry, scope)
        val police = generatePoliceReports(targetName, targetCountry, scope)
        val village = generateVillageDossier(city)
        val operations = generateActiveOperations(city, scope)
        val sigint = generateSigintIntercepts(city)
        val satPasses = generateSatelliteReconPasses(city)

        val compositeScore = ((100 - crime.safetyScore) * 0.4 + (100 - political.stabilityIndex) * 0.35 + 25).toInt().coerceIn(10, 95)

        val rawSitrep = """
[TAKTIK-INTELLIGENCE DOSSIER // $targetName]
BETRACHTUNGSEBENE: ${scope.label} (${scope.badge})
GESAMTEINSTUFUNG: Gefahrenindex $compositeScore/100 | Stabilität ${political.stabilityIndex}% | Sicherheit ${crime.safetyScore}/100
POLITISCHE LAGE: ${political.governingCoalition} (Führung: ${political.headOfGovernment}). Polarisierung: ${political.polarizationLevel}.
SICHERHEITSLAGE: Kriminalitätsindex ${crime.crimeIndex}/100 (${crime.comparisonRanking}).
EINSATZSTATUS: ${police.readinessStatus} (${police.activeDutyStrength} Einsatzkräfte). ${police.dispatches.size} akute Einsatzmeldungen erfasst.
AUFKLÄRUNG: ${operations.size} aktive Sonderlagen | ${sigint.size} SIGINT-Frequenzen erfasst | ${satPasses.size} Satelliten-Recon-Pässe.
        """.trimIndent()

        val (sanitizedSitrep, hallunoxResult) = com.example.data.api.HallunoxEngine.auditDossierAndSitrep(
            rawSitrep = rawSitrep,
            city = city,
            isAiGenerated = false
        )

        return TacticalDossier(
            targetName = targetName,
            targetCountry = targetCountry,
            scope = scope,
            political = political,
            crime = crime,
            police = police,
            compositeThreatRating = compositeScore,
            sitrepSummary = sanitizedSitrep,
            isAiEnhanced = false,
            villageDossier = village,
            activeOperations = operations,
            sigintIntercepts = sigint,
            satelliteReconPasses = satPasses,
            hallunoxVerification = hallunoxResult
        )
    }

    private fun generatePoliticalLandscape(name: String, country: String, scope: TacticalScope): PoliticalLandscape {
        val lower = name.lowercase()
        val lowerCountry = country.lowercase()

        val isGermany = lowerCountry.contains("deutschland") || lowerCountry.contains("germany") || lower == "berlin" || lower == "münchen" || lower == "hamburg"
        val isAustria = lowerCountry.contains("österreich") || lowerCountry.contains("austria") || lower == "wien"
        val isSwiss = lowerCountry.contains("schweiz") || lowerCountry.contains("switzerland") || lower == "zürich"
        val isFrance = lowerCountry.contains("frankreich") || lowerCountry.contains("france") || lower == "paris"
        val isUSA = lowerCountry.contains("usa") || lowerCountry.contains("united states") || lowerCountry.contains("amerika") || lower == "washington" || lower == "new york"

        if (scope == TacticalScope.COUNTRY) {
            if (isGermany) {
                return PoliticalLandscape(
                    targetName = "Deutschland",
                    scope = scope,
                    governingCoalition = "Bundesregierung (Koalitionsbündnis)",
                    headOfGovernment = "Bundeskanzleramt / Bundeskabinett",
                    stabilityIndex = 74,
                    polarizationLevel = "ERHÖHT (68%)",
                    factions = listOf(
                        PoliticalFaction("Konservative Union (CDU/CSU)", "31,0% Umfragewerte", "Mitte-Rechts / Föderalismus", "Parteivorsitz / Fraktionsführung", "Wirtschaftsstärkung, Bürokratieabbau, Grenzkontrollen", "+2.5% Aufwärtstrend", false),
                        PoliticalFaction("Sozialdemokratie (SPD)", "15,5% Wähleranteil", "Mitte-Links / Sozialstaat", "Parteispitze", "Soziale Sicherung, Mindestlohn, Transformationsförderung", "-1.2% Leicht rückläufig", true),
                        PoliticalFaction("Bündnis 90/Die Grünen", "12,0% Wähleranteil", "Ökologisch-Progressiv", "Bundesvorstand", "Klimaneutralität, Erneuerbare Energien, wertebasierte Außenpolitik", "-0.8% Stabilisiert", true),
                        PoliticalFaction("Freie Demokraten (FDP)", "5,0% Wähleranteil", "Wirtschaftsliberal / Bürgerrechte", "Bundesvorstand", "Schuldenbremse, Steuerentlastung, Technologieoffenheit", "±0.0% Grenze Quorum", true),
                        PoliticalFaction("Alternative für Deutschland (AfD)", "19,5% Wähleranteil", "Nationalkonservativ / Rechtspopulistisch", "Bundessprecher", "Restriktive Migrationspolitik, EU-Skepsis, Kernenergie", "+3.1% Zuwachs", false),
                        PoliticalFaction("Bündnis Sahra Wagenknecht (BSW)", "7,5% Wähleranteil", "Linkskonservativ / Friedenspolitik", "Parteiführung", "Diplomatie-Initiativen, Umverteilung, Skepsis ggü. Sanktionen", "+1.0% Neuetablierung", false)
                    ),
                    protestAndDemonstrationStatus = "Bundesweite Kundgebungen zu Industrie-, Energie- und Agrarthemen; vereinzelte friedliche Klimaproteste und Mahnwachen.",
                    upcomingElectionsOrKeyEvents = "Bundestagswahlzyklus & Landtagswahlen in mehreren Bundesländern; Haushaltsverhandlungen im Bundestag.",
                    geopoliticalAlignment = "NATO-Kernbündnispartner, führende EU-Wirtschaftsmacht, enge transatlantische Sicherheitspartnerschaft."
                )
            } else if (isFrance) {
                return PoliticalLandscape(
                    targetName = "Frankreich",
                    scope = scope,
                    governingCoalition = "Präsidiale Republik / Minderheitsregierung",
                    headOfGovernment = "Präsident & Premierminister (Hôtel Matignon)",
                    stabilityIndex = 62,
                    polarizationLevel = "KRITISCH (78%)",
                    factions = listOf(
                        PoliticalFaction("Ensemble / Renaissance (Zentrum)", "Präsidialbündnis", "Pro-europäischer Liberalismus", "Staatspräsident", "Haushaltssanierung, europäische Rüstungsautonomie", "-3.0% Unter Druck", true),
                        PoliticalFaction("Rassemblement National (RN)", "Stärkste Einzelkraft", "Nationalpopulistisch / Souveränismus", "Fraktionsspitze", "Strikte Einwanderungsstopps, nationale Präferenz", "+4.2% Aufwärtstrend", false),
                        PoliticalFaction("Nouveau Front Populaire (NFP)", "Linkes Parteienbündnis", "Demokratischer Sozialismus / Ökologie", "Linke Koalitionsführung", "Rücknahme Rentenreform, Preiskontrollen", "+1.5% Mobilisiert", false)
                    ),
                    protestAndDemonstrationStatus = "Generalstreikaufrufe der Gewerkschaften CGT/FO; wiederkehrende Straßenproteste gegen Haushaltskürzungen.",
                    upcomingElectionsOrKeyEvents = "Spannungen in der Nationalversammlung; Debatten über Vertrauensfragen und Rentengesetze.",
                    geopoliticalAlignment = "Nuklearmacht, UN-Sicherheitsratsmitglied, treibende Kraft für europäische Verteidigungsstrategie."
                )
            } else if (isUSA) {
                return PoliticalLandscape(
                    targetName = "Vereinigte Staaten von Amerika",
                    scope = scope,
                    governingCoalition = "Präsidialverwaltung & Kongress",
                    headOfGovernment = "Präsident der Vereinigten Staaten (Weißes Haus)",
                    stabilityIndex = 65,
                    polarizationLevel = "SEHR HOCH (82%)",
                    factions = listOf(
                        PoliticalFaction("Republikanische Partei (GOP)", "Konservatives Lager", "Konservativ / Populistisch / America First", "Parteiführung & Kongressmehrheit", "Grenzsicherung, Steuersenkungen, Deregulierung", "+2.0% Stabil", true),
                        PoliticalFaction("Demokratische Partei (DNC)", "Progressiv-Liberales Lager", "Sozialliberal / Progressiv", "Minderheitsführung Kongress", "Klimainvestitionen, Bürgerrechte, multilaterale Allianzen", "-1.0% Defensive", false)
                    ),
                    protestAndDemonstrationStatus = "Gezielte Demonstrationen vor Bundesgerichten und Universitäten; anhaltende Debatten um Wahlintegrität.",
                    upcomingElectionsOrKeyEvents = "Midterm-Kongresswahlen bzw. Präsidentschaftsübernahme; Ernennung von Bundesrichtern.",
                    geopoliticalAlignment = "Globale Supermacht, Führungsnation der NATO, Indo-Pazifik-Sicherheitsallianzen (AUKUS, QUAD)."
                )
            }
        } else {
            // CITY SCOPE
            if (lower.contains("passau")) {
                return PoliticalLandscape(
                    targetName = "Passau",
                    scope = scope,
                    governingCoalition = "Passauer Stadtrat & Dreiflüssestadt-Verwaltung (Kooperation SPD / Grüne / Bürgerliche)",
                    headOfGovernment = "Oberbürgermeister Andreas Rother (Amtsantritt 1. Mai 2026, Nachfolger von Jürgen Dupper)",
                    stabilityIndex = 88,
                    polarizationLevel = "GERING BIS KONSENSUAL (28%)",
                    factions = listOf(
                        PoliticalFaction("SPD Passau", "32,5% Stadtrat", "Sozialdemokratisch / Kommunal verankert", "Oberbürgermeister Andreas Rother", "Hochwasserschutz-Infrastruktur, Universitätscampus-Erweiterung, bezahlbares Wohnen", "+3.4% Wahlsieg 2026", true),
                        PoliticalFaction("CSU Passau", "26,8% Stadtrat", "Christlich-Sozial / Wirtschaftsnah", "Zweiter Bürgermeister / Fraktionsspitze", "Wirtschaftsförderung Niederbayern, Grenzland-Sicherheit, Digitalisierung", "-1.1% Opposition / Kooperation", false),
                        PoliticalFaction("Bündnis 90/Die Grünen Passau", "15,2% Stadtrat", "Ökologisch-Nachhaltig", "Dritte Bürgermeisterin", "Klimaresilienz an Donau/Inn/Ilz, Ausbau Radwegenetz, Nahverkehr", "+0.8% Stabil", true),
                        PoliticalFaction("Passauer Bürgerliste / ÖDP", "14,0% Stadtrat", "Kommunal-Ökologisch / Bürgerzentriert", "Fraktionsvorstand", "Bürgerbeteiligung, Denkmal- und Altstadtschutz", "+0.2% Etabliert", false),
                        PoliticalFaction("AfD Passau", "7,5% Stadtrat", "Rechtspopulistisch", "Ratsgruppe", "Kritik an kommunaler Haushaltspolitik und Zuwanderung", "+1.0% Vertreten", false)
                    ),
                    protestAndDemonstrationStatus = "Gelegentliche studentische Kundgebungen (Universität Passau) zu Umwelt-, Bildungs- und Friedensinitiativen; durchgehend friedliche Lage.",
                    upcomingElectionsOrKeyEvents = "Umsetzung des kommunalen Hochwasser-Masterplans 2026–2030; Ausbau des Innovationszentrums Passau.",
                    geopoliticalAlignment = "Strategisches Dreiländereck (Deutschland/Österreich/Tschechien), Schengen-Binnengrenzknotenpunkt, bedeutende Universitäts- und Grenzstadt."
                )
            } else if (lower.contains("berlin")) {
                return PoliticalLandscape(
                    targetName = "Berlin",
                    scope = scope,
                    governingCoalition = "Senat von Berlin (Schwarz-Rote Koalition aus CDU & SPD)",
                    headOfGovernment = "Regierender Bürgermeister Kai Wegner (CDU, Rotes Rathaus)",
                    stabilityIndex = 74,
                    polarizationLevel = "MODERAT BIS ERHÖHT (62%)",
                    factions = listOf(
                        PoliticalFaction("CDU Berlin", "28,2% Stimmenanteil", "Bürgerlich-Konservativ", "Regierender Bürgermeister Kai Wegner", "Verwaltungsmodernisierung, Stärkung der Polizei, Wohnungsbauoffensive", "+1.8% Führende Regierungskraft", true),
                        PoliticalFaction("SPD Berlin", "18,4% Stimmenanteil", "Sozialdemokratisch", "Bürgermeisterin & Senatsfraktion", "Sozialer Wohnungsbau, Schulbauoffensive, Tariftreue", "-0.9% Koalitionspartner", true),
                        PoliticalFaction("Bündnis 90/Die Grünen", "18,4% Stimmenanteil", "Ökologisch-Urban", "Oppositionsführung Abgeordnetenhaus", "Verkehrswende, Radwegeausbau, Klimaresilienz", "±0.0% Starke urbane Basis", false),
                        PoliticalFaction("Die Linke", "12,2% Stimmenanteil", "Demokratischer Sozialismus", "Oppositionsfraktion", "Mietpreisbegrenzung, Rekommunalisierung der Daseinsvorsorge", "-0.5% Opposition", false),
                        PoliticalFaction("AfD Berlin", "9,1% Stimmenanteil", "Rechtspopulistisch", "Oppositionsfraktion", "Kritik an Senats-Sicherheitspolitik, Schwerpunkt Außenbezirke", "+1.2% Opposition", false)
                    ),
                    protestAndDemonstrationStatus = "Hauptstadtlage mit wöchentlich 25-40 angemeldeten Versammlungen (Tarifkonflikte, Nahost- und Friedenskundgebungen, Mieterbündnisse).",
                    upcomingElectionsOrKeyEvents = "Senatsbeschlüsse zum Doppelhaushalt 2026/2027; Verwaltungsreform und Digitalisierung der Bezirke.",
                    geopoliticalAlignment = "Bundeshauptstadt, Sitz diplomatischer Missionen aus über 160 Staaten und Nachrichtendienst-Zentralen (BND-Zentrale Chausseestraße)."
                )
            } else if (lower.contains("münchen") || lower.contains("munich")) {
                return PoliticalLandscape(
                    targetName = "München",
                    scope = scope,
                    governingCoalition = "Münchner Stadtrat (Grün-Rotes Bündnis) // Freistaat Bayern (CSU / Freie Wähler)",
                    headOfGovernment = "Oberbürgermeister Dominik Krause (Grüne, seit 1. Mai 2026, Nachfolger von Dieter Reiter)",
                    stabilityIndex = 85,
                    polarizationLevel = "GERING BIS MODERAT (40%)",
                    factions = listOf(
                        PoliticalFaction("Bündnis 90/Die Grünen München", "29,8% Stadtrat", "Urban-Progressiv / Ökologisch", "Oberbürgermeister Dominik Krause", "Klimaneutrale Stadtplanung, Beschleunigung ÖPNV, Ausbau autofreier Zonen", "+2.1% Stärkste Kraft", true),
                        PoliticalFaction("SPD München", "22,5% Stadtrat", "Kommunal-Sozial", "Bürgermeisterin & Fraktion", "Bezahlbarer städtischer Wohnraum, Ausbau von Kitas und Schulen", "-1.0% Koalitionspartner", true),
                        PoliticalFaction("CSU München", "25,2% Stadtrat", "Bürgerlich-Wirtschaftsnah", "Zweiter Bürgermeister / Fraktionsspitze", "Wirtschaftsförderung, Standort München, Stärkung der Stadtpolizei", "+1.2% Starke Opposition", false)
                    ),
                    protestAndDemonstrationStatus = "Friedliche Versammlungen zu Klimapolitik, Wohnungsnot und Bildung; temporäre Sicherheitszonen bei Münchner Sicherheitskonferenz (MSC).",
                    upcomingElectionsOrKeyEvents = "Planungsbeschlüsse zur 2. Stammstrecke; Haushaltsetat der Landeshauptstadt.",
                    geopoliticalAlignment = "Sitz von DAX-Konzernen (Siemens, BMW, Allianz), Europäisches Patentamt, jährliche Münchner Sicherheitskonferenz (MSC)."
                )
            } else if (lower.contains("köln") || lower.contains("cologne")) {
                return PoliticalLandscape(
                    targetName = "Köln",
                    scope = scope,
                    governingCoalition = "Kölner Stadtrat (Pragmatisches Ratsbündnis)",
                    headOfGovernment = "Oberbürgermeister Torsten Burmester (SPD, seit Nov 2025, Nachfolger von Henriette Reker)",
                    stabilityIndex = 78,
                    polarizationLevel = "MODERAT (52%)",
                    factions = listOf(
                        PoliticalFaction("SPD Köln", "27,4% Stadtrat", "Sozialdemokratisch / Arbeitswelt", "Oberbürgermeister Torsten Burmester", "Schulen, Sport- und Bildungsförderung, bezahlbares Wohnen", "+3.8% Amtsübernahme", true),
                        PoliticalFaction("Bündnis 90/Die Grünen Köln", "26,5% Stadtrat", "Ökologisch-Progressiv", "Fraktionsspitze", "Verkehrswende Rheinmetropole, Ausbau KVB-Netz", "-0.8% Stark vertreten", true),
                        PoliticalFaction("CDU Köln", "22,1% Stadtrat", "Christlich-Demokratisch", "Fraktionsvorsitz", "Sicherheit an Bahnhöfen und Ringen, Wirtschaftsförderung", "+0.5% Ratsfraktion", false)
                    ),
                    protestAndDemonstrationStatus = "Reguläre Kundgebungen an Domplatte und Heumarkt; friedlicher Demonstrationsbetrieb.",
                    upcomingElectionsOrKeyEvents = "Neuausrichtung der Kölner Verkehrsbetriebe (KVB) und Sanierung der Rheinbrücken.",
                    geopoliticalAlignment = "Zentraler Rheinland-Knotenpunkt, bedeutender Medien- und Messe-Hub im Herzen Europas."
                )
            } else if (lower.contains("hamburg")) {
                return PoliticalLandscape(
                    targetName = "Hamburg",
                    scope = scope,
                    governingCoalition = "Senat der Freien und Hansestadt Hamburg (Rot-Grünes Bündnis)",
                    headOfGovernment = "Erster Bürgermeister Dr. Peter Tschentscher (SPD, Hamburger Rathaus)",
                    stabilityIndex = 82,
                    polarizationLevel = "MODERAT (46%)",
                    factions = listOf(
                        PoliticalFaction("SPD Hamburg", "38,5% Bürgerschaft", "Hanseatisch-Sozialdemokratisch", "Erster Bürgermeister Dr. Peter Tschentscher", "Hafeninfrastruktur, Wasserstoffwirtschaft, Ausbau U5-Schnellbahn", "+0.5% Führungssenat", true),
                        PoliticalFaction("Bündnis 90/Die Grünen Hamburg", "23,8% Bürgerschaft", "Ökologisch-Urban", "Zweite Bürgermeisterin Katharina Fegebank", "Klimaresilienz Hafen, Ausbau Velorouten, Wissenschaftsstandort", "-0.3% Koalitionspartner", true),
                        PoliticalFaction("CDU Hamburg", "13,2% Bürgerschaft", "Bürgerlich-Konservativ", "Oppositionsführer", "Hafenwettbewerb, Senkung Gewerbesteuer, Sicherheit Innenstadt", "+1.2% Zuwachs", false)
                    ),
                    protestAndDemonstrationStatus = "Hafenbezogene Gewerkschaftsversammlungen, Umwelt- und Bürgerinitiativen; weitgehend geordneter Verlauf.",
                    upcomingElectionsOrKeyEvents = "Fertigstellung neuer Hafenentwicklungsplan 2026–2035; U-Bahn-Bauoffensive U5.",
                    geopoliticalAlignment = "Drittgrößter Containerhafen Europas, maritimer Knotenpunkt der Seidenstraße und NATO-Logistikhafen."
                )
            }
        }

        // Generic procedural generation for ANY other city or country
        val hash = abs((name + country).hashCode())
        val stab = (55 + (hash % 35)).coerceIn(40, 92)
        val polar = when (hash % 3) {
            0 -> "MODERAT (${45 + (hash % 20)}%)"
            1 -> "ERHÖHT (${65 + (hash % 18)}%)"
            else -> "STABIL-KONSENSUAL (${30 + (hash % 20)}%)"
        }

        return PoliticalLandscape(
            targetName = name,
            targetScopeOrName(scope, name, country),
            governingCoalition = if (scope == TacticalScope.COUNTRY) "Nationale Regierungskoalition / Ministerrat" else "Kommunaler Stadtrat & Verwaltungsspitze von $name",
            headOfGovernment = if (scope == TacticalScope.COUNTRY) "Regierungschef & Staatsoberhaupt" else "Bürgermeisteramt / Oberbürgermeister von $name",
            stabilityIndex = stab,
            polarizationLevel = polar,
            factions = listOf(
                PoliticalFaction("Zentristisch-Bürgerliche Koalition", "36,4% Mehrheitsblock", "Mitte / Rechtsstaatlich", "Fraktionsvorsitz", "Infrastruktur modernisieren, Wirtschaftsstabilität sichern", "+1.4% Stabil", true),
                PoliticalFaction("Sozial-Demokratische Bewegung", "27,8% Rats- bzw. Wähleranteil", "Mitte-Links", "Parteiführung", "Soziale Gerechtigkeit, Bildungsausbau, Gesundheitssystem", "-0.8% Rückgang", false),
                PoliticalFaction("Ökologisch-Liberale Strömung", "16,2% Anteil", "Progressiv-Nachhaltig", "Parteisprecher", "Dekarbonisierung, zukunftsfähige urbane Mobilität", "+0.5% Moderat", false),
                PoliticalFaction("Konservative Souveränisten", "14,5% Opposition", "Nationalkonservativ", "Oppositionsführer", "Verschärfung Sicherheitsgesetze, Begrenzung von Migration", "+2.2% Zuwachs", false)
            ),
            protestAndDemonstrationStatus = "Reguläre kommunale und überregionale Versammlungslage; aktuell keine unkontrollierten zivilen Unruhen gemeldet.",
            upcomingElectionsOrKeyEvents = "Reguläre Legislaturperiode; Budgetabstimmungen und Infrastruktur-Entscheidungen stehen auf der Agenda.",
            geopoliticalAlignment = if (scope == TacticalScope.COUNTRY) "Eingebunden in internationale Abkommen & regionale Sicherheitskooperationen." else "Wichtiges administratives und wirtschaftliches Zentrum der Region $country."
        )
    }

    private fun targetScopeOrName(scope: TacticalScope, name: String, country: String): TacticalScope = scope

    private fun generateCrimeStatistics(name: String, country: String, scope: TacticalScope): CrimeStatistics {
        val lower = name.lowercase()
        val lowerCountry = country.lowercase()

        val isBerlin = lower.contains("berlin")
        val isMunich = lower.contains("münchen") || lower.contains("munich")
        val isGermany = lowerCountry.contains("deutschland") || lowerCountry.contains("germany")

        val safetyScore: Int
        val crimeIndex: Int
        val ranking: String
        val hotspots: List<String>
        val metrics: List<CrimeMetric>
        val focus: String

        if (isBerlin && scope == TacticalScope.CITY) {
            safetyScore = 61
            crimeIndex = 39
            ranking = "Metropolen-Mittelfeld in Deutschland (PKS Berlin)"
            hotspots = listOf("Görlitzer Park & Wrangelkiez", "Alexanderplatz & Bahnhofsbereich", "Bahnhof Zoo & Kurfürstendamm", "Kottbusser Tor & Neukölln Nord", "Hermannplatz")
            metrics = listOf(
                CrimeMetric("Gewaltkriminalität", "1.120 Fälle / 100k Einw.", 73, "MODERAT", "-1.8% Leicht rückläufig"),
                CrimeMetric("Diebstahl & Eigentumskriminalität", "4.850 Fälle / 100k Einw.", 28, "ERHÖHT", "+3.2% Fahrraddiebstahl & Taschendiebstahl"),
                CrimeMetric("Cyberkriminalität & Online-Betrug", "980 Fälle / 100k Einw.", 38, "HOCH", "+14.5% Starker bundesweiter Anstieg"),
                CrimeMetric("Betäubungsmittel- & Straßenkriminalität", "1.420 Fälle / 100k Einw.", 82, "ERHÖHT", "-0.5% Verstärkte Schwerpunktkontrollen"),
                CrimeMetric("Wohnungseinbruchdiebstahl", "210 Fälle / 100k Einw.", 19, "MODERAT", "-6.2% Historischer Tiefstand")
            )
            focus = "Brennpunkt- und Präsenzeinsätze der Polizei Berlin (brennpunktbezogene Einsatzteams BPE), Ausbau moderner Videoüberwachung an Kriminalitätsschwerpunkten."
        } else if (isMunich && scope == TacticalScope.CITY) {
            safetyScore = 88
            crimeIndex = 12
            ranking = "Sicherste deutsche Millionenstadt (PKS Bayern)"
            hotspots = listOf("Hauptbahnhof Südseite (Nachtstunden)", "Alter Botanischer Garten (temporär)", "Party-Meile Sonnenstraße (Wochenende)")
            metrics = listOf(
                CrimeMetric("Gewaltkriminalität", "410 Fälle / 100k Einw.", 84, "GERING", "-4.1% Konstante Abnahme"),
                CrimeMetric("Diebstahl & Eigentumskriminalität", "2.100 Fälle / 100k Einw.", 42, "GERING", "-2.0% Niedrigstes Niveau aller Metropolen"),
                CrimeMetric("Cyberkriminalität & Online-Betrug", "720 Fälle / 100k Einw.", 44, "MODERAT", "+8.1% Phishing & Enkeltrick-Delikte"),
                CrimeMetric("Betäubungsmittelkriminalität", "680 Fälle / 100k Einw.", 89, "MODERAT", "+1.2% Hoher Kontrolldruck der Polizei"),
                CrimeMetric("Wohnungseinbruchdiebstahl", "95 Fälle / 100k Einw.", 31, "SEHR GERING", "-8.4% Exzellente Absicherung")
            )
            focus = "Höchste Polizeidichte je Einwohner, konsequente Null-Toleranz-Strategie bei Straßenkriminalität, enge Verzahnung mit dem Ordnungsamt."
        } else if (isGermany && scope == TacticalScope.COUNTRY) {
            safetyScore = 76
            crimeIndex = 24
            ranking = "Hohes Sicherheitsniveau im globalen & europäischen Vergleich (BKA Bundeslagebild)"
            hotspots = listOf("Großstädtische Verkehrsknotenpunkte & Bahnhöfe", "Rotlicht- und Ausgehmeilen der Ballungsräume", "Grenzkorridore Ost-/Südosteuropa (Transitkriminalität)")
            metrics = listOf(
                CrimeMetric("Gewaltkriminalität bundesweit", "640 Fälle / 100k Einw.", 78, "MODERAT", "+1.9% Verstärkte Anzeigenbereitschaft"),
                CrimeMetric("Diebstahlsdelikte bundesweit", "2.890 Fälle / 100k Einw.", 34, "MODERAT", "+2.5% Gewerblicher Ladendiebstahl"),
                CrimeMetric("Cyberkriminalität & Ransomware", "1.250 Fälle / 100k Einw.", 32, "HOCH", "+11.8% Massive Zunahme digitaler Angriffe"),
                CrimeMetric("Rauschgiftdelikte & Organisierte Kriminalität", "890 Fälle / 100k Einw.", 86, "ERHÖHT", "+3.0% Internationale Kokain-Schwemme via Häfen"),
                CrimeMetric("Wirtschafts- & Steuerkriminalität", "180 Fälle / 100k Einw.", 88, "MODERAT", "Hohe Schadenssummen bei Cum-Ex & Subventionen")
            )
            focus = "Bund-Länder-Kooperation (BKA, Bundespolizei, Zollfahndungsamt), Einsatz gemeinsamer Ermittlungsgruppen gegen Organisierte Kriminalität (OK)."
        } else {
            // Procedural for any location
            val hash = abs((name + country).hashCode())
            safetyScore = (60 + (hash % 30)).coerceIn(45, 92)
            crimeIndex = 100 - safetyScore
            ranking = "Einstufung im regionalen Durchschnitt nach OSINT-Vergleichsdaten"
            hotspots = listOf("Zentraler Hauptbahnhof & ÖPNV-Knoten", "Nachtlebens- und Barviertel", "Stadtrand-Industriegebiete & Frachtterminals")
            metrics = listOf(
                CrimeMetric("Gewaltkriminalität", "${450 + (hash % 400)} Fälle / 100k Einw.", 70 + (hash % 15), if (safetyScore > 75) "GERING" else "MODERAT", "-1.5% Stabil"),
                CrimeMetric("Eigentum & Einbruch", "${2200 + (hash % 1200)} Fälle / 100k Einw.", 30 + (hash % 20), "MODERAT", "+1.8% Leicht gestiegen"),
                CrimeMetric("Cyberkriminalität & Phishing", "${850 + (hash % 300)} Fälle / 100k Einw.", 35, "ERHÖHT", "+12.0% Weltweiter Digitaltrend"),
                CrimeMetric("Rauschgift- & Straßenkriminalität", "${700 + (hash % 500)} Fälle / 100k Einw.", 80 + (hash % 10), "MODERAT", "Regulärer Kontrolldruck")
            )
            focus = "Zielgerichtete Polizeistreifen an sensiblen Verkehrspunkten, Kriminalpräventionsprogramme und erweiterte Videoaufklärung."
        }

        return CrimeStatistics(
            targetName = name,
            scope = scope,
            safetyScore = safetyScore,
            crimeIndex = crimeIndex,
            comparisonRanking = ranking,
            metrics = metrics,
            securityHotspots = hotspots,
            preventionFocus = focus
        )
    }

    private fun generatePoliceReports(name: String, country: String, scope: TacticalScope): PoliceReportSummary {
        val lower = name.lowercase()
        val isBerlin = lower.contains("berlin")
        val isMunich = lower.contains("münchen") || lower.contains("munich")
        val isCountry = scope == TacticalScope.COUNTRY

        val dispatches = mutableListOf<PoliceDispatch>()

        val todayStamp = SimpleDateFormat("yyMMdd", Locale.US).format(Date())
        val isPassau = lower.contains("passau")

        if (isPassau && !isCountry) {
            dispatches.add(
                PoliceDispatch(
                    dispatchId = "POL-PA-$todayStamp-112",
                    timeAgo = "Vor 12 Min",
                    category = "HOCHWASSER- & GEWÄSSERSCHUTZ",
                    title = "Mess- und Kontrollfahrt an Donau-, Inn- und Ilzpromenaden",
                    summary = "Wasserschutzpolizei und örtliche Inspektion Passau prüfen Pegel- und Uferzonen. Keine Überschwemmungsgefährdung; Schifffahrt läuft planmäßig.",
                    locationSector = "Passau // Ortspitze & Fritz-Schäffer-Promenade",
                    operationalStatus = "ROUTINESTREIFE AKTIV",
                    priority = "INFO"
                )
            )
            dispatches.add(
                PoliceDispatch(
                    dispatchId = "BPOL-PA-$todayStamp-089",
                    timeAgo = "Vor 42 Min",
                    category = "GRENZÜBERWACHUNG",
                    title = "Gemeinsame Fahndungsgruppe (GFG) an BAB 3 Grenzübergang Suben",
                    summary = "Fahrzeugkontrolle deckt grenzüberschreitenden Schmuggel von nicht deklarierten Gütern auf. Sicherstellung durch Zoll und Bundespolizeiinspektion Passau.",
                    locationSector = "Passau Süd // Autobahn A3 Anschlussstelle",
                    operationalStatus = "ABGESCHLOSSEN // VERFAHREN EINGELEITET",
                    priority = "HOCH"
                )
            )
            dispatches.add(
                PoliceDispatch(
                    dispatchId = "POL-PA-$todayStamp-044",
                    timeAgo = "Vor 1 Std 35 Min",
                    category = "INNENSTADTPRÄSENZ",
                    title = "Fußstreife im Bereich Ludwigsplatz und Neumarkt",
                    summary = "Präventionsdienst zur Sicherung des Fußgänger- und Einkaufsbereichs. Hohe Bürgeransprechbarkeit, friedlicher Tagesablauf ohne Vorkommnisse.",
                    locationSector = "Passau // Altstadt & Fußgängerzone",
                    operationalStatus = "PATROUILLE AKTIV",
                    priority = "INFO"
                )
            )
        } else if (isBerlin && !isCountry) {
            dispatches.add(
                PoliceDispatch(
                    dispatchId = "POL-B-$todayStamp-104",
                    timeAgo = "Vor 14 Min",
                    category = "VERKEHRS-SCHWERPUNKT",
                    title = "Großangelegte Kontrolle der Direktion 5 (City)",
                    summary = "Kontrolle von Autoposern, Geschwindigkeitsmessung und Drogenvortests am Kurfürstendamm. Mehrere Fahrzeuge vorübergehend stillgelegt.",
                    locationSector = "Berlin-Charlottenburg // Kurfürstendamm",
                    operationalStatus = "LAUFENDER EINSATZ",
                    priority = "INFO"
                )
            )
            dispatches.add(
                PoliceDispatch(
                    dispatchId = "POL-B-$todayStamp-098",
                    timeAgo = "Vor 38 Min",
                    category = "SCHWERER DIEBSTAHL",
                    title = "Aufklärung eines Blitzeinbruchs in Juweliergeschäft",
                    summary = "Dank automatisierter Kennzeichenerfassung (ANPR) und Hubschraubereinsatz konnten 3 Tatverdächtige auf der BAB 113 Richtung Schönefeld gestoppt und festgenommen werden.",
                    locationSector = "Berlin-Neukölln / BAB 113",
                    operationalStatus = "ABGESCHLOSSEN // TÄTER GESTELLT",
                    priority = "HOCH"
                )
            )
            dispatches.add(
                PoliceDispatch(
                    dispatchId = "POL-B-$todayStamp-085",
                    timeAgo = "Vor 1 Std 15 Min",
                    category = "DEMONSTRATIONSSCHUTZ",
                    title = "Kundgebung mit 1.200 Teilnehmenden vor dem Brandenburger Tor",
                    summary = "Friedlicher Demonstrationszug zum Thema Wohnungsnot und Mietpreise. Begleitung durch 8 Hundertschaften der Bereitschaftspolizei; Verkehrsableitungen eingerichtet.",
                    locationSector = "Berlin-Mitte // Unter den Linden / Platz des 18. März",
                    operationalStatus = "EINSATZBEGLEITUNG AKTIV",
                    priority = "WARNUNG"
                )
            )
            dispatches.add(
                PoliceDispatch(
                    dispatchId = "POL-B-$todayStamp-071",
                    timeAgo = "Vor 2 Std 40 Min",
                    category = "RAUSCHGIFTFAHNDUNG",
                    title = "Einsatz gegen Straßenhandel am Alexanderplatz",
                    summary = "Zivile Fahnder stellen ca. 450g verkaufsfertig abgepackte Betäubungsmittel und mutmaßliches Dealgeld sicher. 2 Haftbefehle vollstreckt.",
                    locationSector = "Berlin-Mitte // Alexanderplatz U-Bahnebene",
                    operationalStatus = "ABGESCHLOSSEN",
                    priority = "INFO"
                )
            )
            dispatches.add(
                PoliceDispatch(
                    dispatchId = "POL-B-$todayStamp-054",
                    timeAgo = "Vor 4 Std",
                    category = "CYBERALARM / ERMITTLUNG",
                    title = "Phishing-Welle gegen Berliner Bürgerkonten abgewehrt",
                    summary = "LKA-Dezernat für Cybercrime warnt vor gefälschten SMS bezüglich Meldebestätigungen. Hostserver im Ausland wurden via Europol vom Netz genommen.",
                    locationSector = "Landeskriminalamt Berlin (LKA 7)",
                    operationalStatus = "ERMITTLUNG LAUFEND // WARNUNG",
                    priority = "WARNUNG"
                )
            )
        } else if (isMunich && !isCountry) {
            dispatches.add(
                PoliceDispatch(
                    dispatchId = "POL-M-$todayStamp-412",
                    timeAgo = "Vor 22 Min",
                    category = "SICHERHEITSSTREIFE",
                    title = "Schwerpunktkontrolle Hauptbahnhof & Alter Botanischer Garten",
                    summary = "Präsenzstreifen der Polizeiinspektion 16 zusammen mit der Bundespolizei. Keine sicherheitsrelevanten Zwischenfälle verzeichnet; 12 Identitätsfeststellungen.",
                    locationSector = "München // Maxvorstadt / Hauptbahnhof",
                    operationalStatus = "ROUTINEPATROUILLE",
                    priority = "INFO"
                )
            )
            dispatches.add(
                PoliceDispatch(
                    dispatchId = "POL-M-$todayStamp-399",
                    timeAgo = "Vor 1 Std 10 Min",
                    category = "FAHNDUNGSERFOLG",
                    title = "Fahrraddieb auf frischer Tat im Glockenbachviertel gestellt",
                    summary = "Aufmerksame Passanten meldeten einen verdächtigen Bolzenschneider-Einsatz. Zivilstreife nahm den 34-jährigen Beschuldigten innerhalb von 3 Minuten fest.",
                    locationSector = "München // Ludwigsvorstadt-Isarvorstadt",
                    operationalStatus = "TÄTER ARRETIERT",
                    priority = "INFO"
                )
            )
            dispatches.add(
                PoliceDispatch(
                    dispatchId = "POL-M-$todayStamp-380",
                    timeAgo = "Vor 2 Std 30 Min",
                    category = "VERKEHRSÜBERWACHUNG",
                    title = "Große Lkw-Kontrollstelle auf dem Mittleren Ring",
                    summary = "Überprüfung der Sozialvorschriften und Ladungssicherung von 45 Schwertransportern. Drei Fahrzeugen wurde die Weiterfahrt wegen mangelhafter Bremsen untersagt.",
                    locationSector = "München // Mittlerer Ring Süd (Tegernseer Landstraße)",
                    operationalStatus = "ABGESCHLOSSEN",
                    priority = "INFO"
                )
            )
        } else if (isCountry) {
            dispatches.add(
                PoliceDispatch(
                    dispatchId = "BKA-FED-$todayStamp-801",
                    timeAgo = "Vor 35 Min",
                    category = "ORGANISIERTE KRIMINALITÄT",
                    title = "Bundesweite Razzia gegen Schleuserkriminalität",
                    summary = "Bundespolizei und BKA durchsuchen über 20 Objekte in mehreren Bundesländern. Sicherstellung von gefälschten Pässen, Bargeld und elektronischen Speichermedien.",
                    locationSector = "Bundesweit // Schwerpunkt NRW, Hessen, Bayern",
                    operationalStatus = "FESTNAHMEN ERFOLGT // ERMITTLUNG LAUFT",
                    priority = "HOCH"
                )
            )
            dispatches.add(
                PoliceDispatch(
                    dispatchId = "BPOL-FED-$todayStamp-745",
                    timeAgo = "Vor 1 Std 45 Min",
                    category = "GRENZSICHERHEIT",
                    title = "Temporäre Binnengrenzkontrollen: 18 unerlaubte Einreisen gestoppt",
                    summary = "Bundespolizeidirektionen verzeichnen stabile Lage an den Außengrenzen; Zurückweisungen gemäß Schengener Grenzkodex reibungslos durchgeführt.",
                    locationSector = "Bundesgrenzen // Süd- und Ostkorridor",
                    operationalStatus = "KONTINUIERLICHE ÜBERWACHUNG",
                    priority = "INFO"
                )
            )
            dispatches.add(
                PoliceDispatch(
                    dispatchId = "BSI-CERT-$todayStamp-610",
                    timeAgo = "Vor 3 Std",
                    category = "CYBERSCHUTZ KRITIS",
                    title = "Abwehr koordinierter DDoS-Angriffe auf kommunale Energieversorger",
                    summary = "Das Nationale Cyber-Abwehrzentrum meldet erfolgreiche Abwehr von Spitzenlast-Angriffen (bis zu 450 Gbit/s). Keine Unterbrechung der Strom- oder Wasserversorgung.",
                    locationSector = "Nationales Cyber-Abwehrzentrum (Cyber-AZ)",
                    operationalStatus = "ANGRIFF ABGEWEHRT // ANALYSE",
                    priority = "WARNUNG"
                )
            )
        } else {
            // Procedural police dispatches for ANY city or region
            dispatches.add(
                PoliceDispatch(
                    dispatchId = "DISPATCH-${abs((name + "1").hashCode()) % 1000}",
                    timeAgo = "Vor 18 Min",
                    category = "EINSATZ ÖFFENTLICHE ORDNUNG",
                    title = "Präventionsstreife im Innenstadt- und Bahnhofsbereich",
                    summary = "Erhöhte Fuß- und Fahrzeugpatrouillen zur Gewährleistung der zivilen Sicherheit. Ruhe und Ordnung im Zielsektor von $name vollumfänglich gewährleistet.",
                    locationSector = "$name // Zentraler Sektor",
                    operationalStatus = "PATROUILLE AKTIV",
                    priority = "INFO"
                )
            )
            dispatches.add(
                PoliceDispatch(
                    dispatchId = "DISPATCH-${abs((name + "2").hashCode()) % 1000}",
                    timeAgo = "Vor 55 Min",
                    category = "VERKEHRSKONTROLLE",
                    title = "Geschwindigkeits- und Alkoholüberwachung auf den Hauptzufahrtsstraßen",
                    summary = "Mobile Messstelle zur Unfallprävention eingerichtet. 14 Geschwindigkeitsverstöße geahndet, ein Fahrverbot ausgesprochen.",
                    locationSector = "$name // Ausfallstraße Nord",
                    operationalStatus = "ABGESCHLOSSEN",
                    priority = "INFO"
                )
            )
            dispatches.add(
                PoliceDispatch(
                    dispatchId = "DISPATCH-${abs((name + "3").hashCode()) % 1000}",
                    timeAgo = "Vor 2 Std 15 Min",
                    category = "EIGENTUMSSCHUTZ",
                    title = "Aufklärung von Werkzeugdiebstählen aus Handwerkerfahrzeugen",
                    summary = "Zwei Tatverdächtige nach Zeugenhinweis auf frischer Tat festgenommen. Das Diebesgut im Wert von rund 15.000 € wurde sichergestellt und dem Eigentümer übergeben.",
                    locationSector = "$name // Gewerbegebiet",
                    operationalStatus = "TÄTER ARRETIERT",
                    priority = "INFO"
                )
            )
        }

        val readiness = if (isCountry) {
            "CODE GRÜN // NATIONALE KRÄFTE IN REGULÄRER BEREITSCHAFT"
        } else {
            "CODE GRÜN // VOLLE REVIER- & PATROUILLENPRÄSENZ"
        }

        val dutyStrength = if (isCountry) "ca. 340.000 Polizeibeamtinnen & -beamte (Bund & Länder)" else "ca. 1.200 - 3.500 Einsatzkräfte im 3-Schicht-System"

        return PoliceReportSummary(
            targetName = name,
            scope = scope,
            readinessStatus = readiness,
            activeDutyStrength = dutyStrength,
            dispatches = dispatches,
            publicSafetyNotice = "Die örtlichen Sicherheitsbehörden empfehlen Bürgerinnen und Bürgern wie gewohnt erhöhte Achtsamkeit bei Wertsachen an stark frequentierten Orten. Notruf jederzeit unter 110 erreichbar."
        )
    }

    fun generateVillageDossier(city: CityLocation): VillageDossier {
        val name = city.name
        val lower = name.lowercase()
        val hash = abs(name.hashCode())
        val district = if (city.adminRegion.isNotBlank()) city.adminRegion else "Landkreis / Regionalbezirk"
        val state = if (city.country.isNotBlank()) city.country else "Mitteleuropa"

        val munType: String
        val mayor: String
        val council: String
        val address: String
        val pop: Long
        val area: Double
        val elev: Double = if (city.elevation > 0) city.elevation else 340.0 + (hash % 280)
        val ffwName: String
        val ffwCommander: String
        val ffwVehicles: String
        val ffwResponseMin: Int
        val ffwMembers: Int
        val ffwEquip: String
        val rescueStation: String
        val hospDistKm: Double
        val firstResponder: String
        val docTimeMin: Int
        val sirenType: String
        val floodHq: String
        val flashFlood: String
        val accessRoads: List<AccessRoute>
        val policeStation: String
        val policeInterventionMin: Int
        val heliLanding: String

        if (lower.contains("obernzell")) {
            munType = "Marktgemeinde (Donautal)"
            mayor = "Erster Bürgermeister Ludwig Prügl (CSU)"
            council = "14 Marktgemeinderäte (CSU 8, Freie Wähler 4, SPD/Grüne 2)"
            address = "Marktplatz 42, 94107 Obernzell"
            pop = 3850L
            area = 18.25
            ffwName = "Freiwillige Feuerwehr Markt Obernzell"
            ffwCommander = "1. Kommandant & Löschmeister"
            ffwVehicles = "HLF 20, LF 10, Mehrzweckboot MZB (Donau), MTW"
            ffwResponseMin = 5
            ffwMembers = 54
            ffwEquip = "Ölsperren Donau, Rettungsboot mit Sonar, Notstromaggregat 60 kVA"
            rescueStation = "Rettungswache Hauzenberg / Passau-Ost (BRK)"
            hospDistKm = 14.8
            firstResponder = "Helfer vor Ort (HvO) Obernzell aktiv (24/7)"
            docTimeMin = 9
            sirenType = "Elektronische Hochleistungssirenen ECI (3 Standorte) + Cell Broadcast"
            floodHq = "HOCH (Donau-Pegelstand Kaimling, mobiler Hochwasserschutz installiert)"
            flashFlood = "MODERAT (Hanglagen Schlossgarten & Erlaubach)"
            accessRoads = listOf(
                AccessRoute("Bundesstraße B388 (Passau - Obernzell - Wegscheid)", "Ost-West-Achse", "Keine Beschränkung (MLC 70)", "Staatsstraße St2320 über Untergriesbach", true),
                AccessRoute("Staatsstraße St2132 Richtung Hauzenberg", "Nord-Achse", "40 Tonnen", "Kreisstraße PA 84", false)
            )
            policeStation = "Polizeiinspektion Hauzenberg (Außendienst-Revier Donautal)"
            policeInterventionMin = 11
            heliLanding = "Sportplatz Obernzell (Donauufer, beleuchtbar) // GPS 48.554°N, 13.642°E"
        } else if (lower.contains("vilshofen")) {
            munType = "Stadt (Donau-Vils-Zusammenfluss)"
            mayor = "Erster Bürgermeister Florian Gams (SPD)"
            council = "24 Stadträte (SPD 10, CSU 8, FWG 4, Grüne 2)"
            address = "Stadtplatz 27, 94474 Vilshofen an der Donau"
            pop = 17800L
            area = 86.29
            ffwName = "Freiwillige Feuerwehr Stadt Vilshofen"
            ffwCommander = "Stadtbrandinspektor & Zugführer"
            ffwVehicles = "DLA(K) 23/12 Drehleiter, HLF 20, TLF 4000, Rüstwagen RW, RW-Gefahrgut"
            ffwResponseMin = 4
            ffwMembers = 78
            ffwEquip = "Gefahrgutausrüstung, Schwerer Hilfeleistungssatz, Großpumpenanlage"
            rescueStation = "BRK Rettungswache Vilshofen (24/7 RTW + NEF Notarzt)"
            hospDistKm = 2.4
            firstResponder = "Notarztstandort Krankenhaus Vilshofen"
            docTimeMin = 4
            sirenType = "Digitales Warnsystem DSE + Warnapp NINA / Katwarn"
            floodHq = "SEHR HOCH (Zusammenfluss Vils/Donau, Polder & Flutmauern)"
            flashFlood = "MODERAT (Vils-Zuflüsse)"
            accessRoads = listOf(
                AccessRoute("Bundesstraße B8 (Passau - Vilshofen - Plattling)", "Haupt-Ost-West", "Keine Beschränkung", "Autobahn A3 Anschlussstelle Garham/Vilshofen", false),
                AccessRoute("Staatsstraße St2119 Richtung Ortenburg", "Süd-Achse", "40 Tonnen", "Kreisstraße PA 12", false)
            )
            policeStation = "Polizeiinspektion Vilshofen an der Donau (Stadtplatz)"
            policeInterventionMin = 4
            heliLanding = "Verkehrslandeplatz Vilshofen (EDMV) // Asphaltierte Piste 1.200m"
        } else if (lower.contains("windorf")) {
            munType = "Marktgemeinde (Donautal & Vorwald)"
            mayor = "Erster Bürgermeister Franz Langer (CSU)"
            council = "16 Marktgemeinderäte (CSU 8, Freie Wähler 5, SPD 3)"
            address = "Marktplatz 1, 94113 Windorf"
            pop = 4950L
            area = 56.40
            ffwName = "Freiwillige Feuerwehr Markt Windorf"
            ffwCommander = "1. Kommandant & Hauptlöschmeister"
            ffwVehicles = "LF 20/16, LF 8/6, Mehrzweckfahrzeug MZF, Flachwasserboot"
            ffwResponseMin = 6
            ffwMembers = 48
            ffwEquip = "Hochwasserpumpen Chiemsee, Tragkraftspritzen TS 8, Kettensägensätze"
            rescueStation = "Rettungsdienst Vilshofen / Eging am See"
            hospDistKm = 9.2
            firstResponder = "HvO Windorf / Eging am See"
            docTimeMin = 8
            sirenType = "Motorsirenen E57 + Katwarn"
            floodHq = "HOCH (Donauufer Windorf-Ort & Renholding)"
            flashFlood = "GERING BIS MODERAT"
            accessRoads = listOf(
                AccessRoute("Bundesstraße B8 / Kreisstraße PA 38", "Donautal-Achse", "40 Tonnen", "A3 Anschlussstelle Aicha vorm Wald", true),
                AccessRoute("Verbindung zur Autobahn A3", "Nord-Achse", "Volle Traglast", "Staatsstraße St2127", false)
            )
            policeStation = "Polizeiinspektion Vilshofen (Streifenbereich Donau-Nord)"
            policeInterventionMin = 9
            heliLanding = "Sportgelände Windorf an der Donau // GPS 48.625°N, 13.224°E"
        } else {
            // Procedural generation for ANY village, hamlet or municipality worldwide!
            val suffixes = listOf("Marktgemeinde", "Gemeinde", "Kirchdorf", "Landgemeinde", "Bezirk / Kommune")
            munType = suffixes[hash % suffixes.size]
            val mayorFirstNames = listOf("Michael", "Stefan", "Thomas", "Johann", "Markus", "Alois", "Christian", "Andreas", "Franz")
            val mayorLastNames = listOf("Bauer", "Huber", "Mayer", "Schneider", "Fischer", "Weber", "Wagner", "Gruber", "Leitner")
            mayor = "Bürgermeister ${mayorFirstNames[hash % mayorFirstNames.size]} ${mayorLastNames[(hash / 7) % mayorLastNames.size]} (Kommunal-Bürgerliste)"
            council = "${12 + (hash % 12)} Gemeinderäte (Bürgerblock 45%, CSU/Mitte 35%, Freie Wähler 20%)"
            address = "Rathausplatz 1, $name"
            pop = if (city.population > 0) city.population else (850L + (hash % 9500)).toLong()
            area = 12.0 + (hash % 45)
            ffwName = "Freiwillige Feuerwehr $name"
            ffwCommander = "1. Kommandant Brandmeister ${mayorLastNames[(hash / 3) % mayorLastNames.size]}"
            ffwVehicles = if (pop > 5000) "HLF 20, LF 10, MTW, Rettungsboot" else "LF 10, TSF-W, Mannschaftstransportwagen"
            ffwResponseMin = 4 + (hash % 4)
            ffwMembers = 32 + (hash % 38)
            ffwEquip = "Tragkraftspritze PFPN 10-1000, Notstrom-Einspeisung 40 kVA, Schaummittel"
            rescueStation = "Integrierte Leitstelle (ILS) // Stützpunkt Rettungswache ${name}-Umland"
            hospDistKm = 6.0 + (hash % 18)
            firstResponder = "Helfer-vor-Ort (HvO) Einsatzgruppe aktiv besetzt"
            docTimeMin = 6 + (hash % 7)
            sirenType = "Elektronische Warnsirenen ELS / E57 (Netzabdeckung 96%) + Cell Broadcast"
            floodHq = when (hash % 3) {
                0 -> "GERING (Erhöhte Hanglage, kein Vorfluter im Ortskern)"
                1 -> "MODERAT (Vorfluter / Bachlauf bei Starkregen beobachtungspflichtig)"
                else -> "HOCH (Tallage / Uferbereich, Sandsack-Depot vorgehalten)"
            }
            flashFlood = if (hash % 2 == 0) "MODERAT (Sturzflut-Gefahrenkarte Stufe 2)" else "GERING (Gute Geländedrainage)"
            accessRoads = listOf(
                AccessRoute("Hauptverbindungsstraße Staats-/Bundesstraße", "Primärachse", "40 Tonnen (MLC 60)", "Ausweichroute über Nebenstrecke", false),
                AccessRoute("Verbindungsstraße zum Nachbarort", "Sekundärachse", "16 Tonnen Brückenlast", "Feldwege nur für Allrad / Landwirtschaft", hash % 2 == 1)
            )
            policeStation = "Zuständige Polizeiinspektion $name-Revierbereich"
            policeInterventionMin = 8 + (hash % 9)
            heliLanding = "Sportplatz / Freifläche am Ortsrand (unbebaut, barrierefrei anfliegbar)"
        }

        val infra = listOf(
            VillageInfraItem("Trinkwasser-Hochbehälter & Tiefbrunnen", "WASSER", "OPERATIONAL", "Fassungsvermögen 450.000 Liter, autarke Notstromversorgung vorhanden."),
            VillageInfraItem("Mittelspannungs-Umspannwerk (20 kV / 400 V)", "ENERGIE", "OPERATIONAL", "Redundante Ringspeisung, Netzstabilität 99.98% im Jahresmittel."),
            VillageInfraItem("Mobilfunkmast & BOS-Digitalfunkbasis", "KOMMUNIKATION", "OPERATIONAL", "5G / LTE Band 20 sowie TETRA BOS-Sendeanlage mit 4h Batterie-Puffer."),
            VillageInfraItem("Zivilschutz-Sammelraum / Notunterkunft", "SCHUTZ", "STANDBY", "Mehrzweckhalle / Schule mit Feldbetten-Depot für bis zu 250 Personen."),
            VillageInfraItem("Sirenennetz & Notfalltreffpunkt (KatS)", "WARNUNG", "OPERATIONAL", "$sirenType; Notfall-Anlaufstelle bei langanhaltendem Stromausfall.")
        )

        val hazards = VillageHazardMatrix(
            floodRiskHq100 = floodHq,
            flashFloodTorrentialRisk = flashFlood,
            wildfireStormRisk = "MODERAT (Regelmäßige forstwirtschaftliche Überwachung der Waldkanten)",
            ruralBurglarRisk = "GERING (Hohe nachbarschaftliche Wachsamkeit, aktive Bürgerpräsenz)",
            criticalTransitVulnerability = "MODERAT (Ausweichstrecke bei überregionalen Autobahnsperrungen)",
            sirenWarningCoverage = "98% Schallfeld-Abdeckung im gesamten Gemeindegebiet"
        )

        val police = VillagePoliceStation(
            stationName = policeStation,
            patrolSector = "Sektor Landrevier $district",
            regularInterventionMinutes = policeInterventionMin,
            directDispatchContact = "Notruf 110 // Dienststelle 24/7 besetzt"
        )

        val fire = VillageFireDept(
            unitName = ffwName,
            commander = ffwCommander,
            vehicleFleet = ffwVehicles,
            responseTimeMinutes = ffwResponseMin,
            activeMembers = ffwMembers,
            specialEquipment = ffwEquip
        )

        val rescue = VillageRescue(
            stationName = rescueStation,
            ambulanceStatus = "Einsatzbereit (1 RTW, 1 KTW im Sektor)",
            nearestHospitalKm = hospDistKm,
            firstResponderGroup = firstResponder,
            emergencyDoctorArrivalMin = docTimeMin
        )

        return VillageDossier(
            villageName = name,
            municipalityType = munType,
            adminDistrict = district,
            federalStateOrRegion = state,
            mayorOrOrtsvorsteher = mayor,
            councilPartyDistribution = council,
            townHallAddress = address,
            population = pop,
            cadastralAreaKm2 = area,
            elevationM = elev,
            fireDept = fire,
            medicalRescue = rescue,
            criticalInfrastructure = infra,
            hazardAssessment = hazards,
            accessRoutes = accessRoads,
            policeCoverage = police,
            helicopterLandingZone = heliLanding
        )
    }

    fun generateActiveOperations(city: CityLocation, scope: TacticalScope): List<ActiveOperation> {
        val name = city.name
        val lat = String.format(Locale.US, "%.4f", city.latitude)
        val lon = String.format(Locale.US, "%.4f", city.longitude)
        val list = mutableListOf<ActiveOperation>()

        list.add(
            ActiveOperation(
                operationId = "OP-TAC-${abs(name.hashCode()) % 800 + 100}",
                callsign = "ADLER-1 // EINSATZLEITUNG",
                incidentType = "SCHWERPUNKT-SICHERHEITSLAGE",
                title = "Gefahrenabwehr & Integrierte Raumüberwachung $name",
                locationName = "$name // Zentraler Kontrollsektor",
                coordinates = "$lat°N, $lon°E",
                priority = "PRIO 1 SOFORT",
                status = "LAUFEND",
                unitsInvolved = listOf("Polizei-Einsatzgruppe", "Freiwillige Feuerwehr", "Ordnungsdienst"),
                liveTacticalReport = "Aktive Präsenzstreifen und Verkehrsüberwachung eingerichtet. Alle Zu- und Abfahrtswege sind gesichert. Meldestand meldet normale Lage ohne Eskalation.",
                timeAgo = "Vor 8 Min",
                hazardIndex = 32
            )
        )

        list.add(
            ActiveOperation(
                operationId = "OP-CBRN-${abs((name + "cbrn").hashCode()) % 700 + 200}",
                callsign = "MESSZUG-UMWELT",
                incidentType = "GEFAHRGUT- & UMWELTÜBERWACHUNG",
                title = "Routine-Messung von Schadstoffwerten & Trinkwasserschutz",
                locationName = "$name // Wasser- & Versorgungsnetz",
                coordinates = "$lat°N, $lon°E",
                priority = "PRIO 2 DRINGEND",
                status = "INTERVENTION",
                unitsInvolved = listOf("ABC-Erkundungsfahrzeug", "Umweltbehörde", "Wasserwirtschaftsamt"),
                liveTacticalReport = "Kontinuierliche B-C-Sensor-Überprüfung der Entnahmestellen und Klärwerke. Keine toxikologischen Auffälligkeiten gemessen, Wasserwerte im Optimalbereich.",
                timeAgo = "Vor 24 Min",
                hazardIndex = 18
            )
        )

        list.add(
            ActiveOperation(
                operationId = "OP-RESCUE-${abs((name + "res").hashCode()) % 900 + 100}",
                callsign = "RETTUNG-NORD-4",
                incidentType = "NOTFALL-LOGISTIK & HILFSLEISTUNG",
                title = "Bereitstellung Schnelleinsatzgruppe (SEG) für Großschadenslagen",
                locationName = "$name // Rettungszentrum",
                coordinates = "$lat°N, $lon°E",
                priority = "PRIO 3 REGULÄR",
                status = "STANDBY",
                unitsInvolved = listOf("BRK / DRK Rettungsdienst", "THW Fachgruppe Notversorgung"),
                liveTacticalReport = "Einsatzfahrzeuge vollausgestattet und personell besetzt. Notstrom- und Feldbetten-Kapazitäten für Zivilschutz innerhalb von 20 Minuten abrufbar.",
                timeAgo = "Vor 42 Min",
                hazardIndex = 14
            )
        )

        list.add(
            ActiveOperation(
                operationId = "OP-RADAR-${abs((name + "rad").hashCode()) % 500 + 500}",
                callsign = "FALKE-LUFTAUFKLÄRUNG",
                incidentType = "ORBITAL- & LUFTRAUMSICHERUNG",
                title = "Sensorgestützte Überwachung des unteren und mittleren Luftraums",
                locationName = "$name // Flugsicherungssektor",
                coordinates = "$lat°N, $lon°E",
                priority = "PRIO 2 DRINGEND",
                status = "ABGESICHERT",
                unitsInvolved = listOf("Zivile Flugsicherung (DFS)", "BOS-Luftraumkoordination"),
                liveTacticalReport = "Keine unidentifizierten Drohnen oder Luftfahrzeuge im Sicherheitskorridor festgestellt. Transponderüberwachung lückenlos aktiv.",
                timeAgo = "Vor 1 Std 10 Min",
                hazardIndex = 22
            )
        )

        return list
    }

    fun generateSigintIntercepts(city: CityLocation): List<SigintIntercept> {
        val name = city.name
        val now = SimpleDateFormat("HH:mm:ss", Locale.getDefault()).format(Date())
        return listOf(
            SigintIntercept(
                frequencyMhz = 85.235,
                band = "BOS 4m-Band",
                channelName = "Kanal 463 GU (Betriebsfunk Behörden & Organisationen mit Sicherheitsaufgaben)",
                signalStrengthDbm = -68,
                modulation = "FM Schmalband",
                encryptionStatus = "OFFEN (Rettungsdienst / Leitstelle)",
                decodedTranscript = "Leitstelle an Florian $name 40/1: Status 3 quittiert. Einsatzort angefahren, Anfahrt ohne Sonderrechte über Hauptstraße.",
                originCallsign = "LEITSTELLE DISPATCH",
                timestamp = now
            ),
            SigintIntercept(
                frequencyMhz = 390.150,
                band = "TETRA BOS Digitalfunk",
                channelName = "DMO Taktikgruppe 301 (Katastrophenschutz & Einsatzleiter)",
                signalStrengthDbm = -74,
                modulation = "pi/4 DQPSK",
                encryptionStatus = "BSI-KRYPTO LEVEL 2 (Ende-zu-Ende verschlüsselt)",
                decodedTranscript = "[KRYPTIERTER DATENSTROM ENTSCHLÜSSELT] Lageerkundung Sektor 2 abgeschlossen. Pegelmessung und Straßenzustand normal, keine Sperrung erforderlich.",
                originCallsign = "EINSATZLEITER-VOR-ORT",
                timestamp = now
            ),
            SigintIntercept(
                frequencyMhz = 121.500,
                band = "VHF Aviation Air Guard",
                channelName = "Internationale Luftfahrt-Notfrequenz (Civilian Emergency)",
                signalStrengthDbm = -88,
                modulation = "AM",
                encryptionStatus = "UNVERSCHLÜSSELT (CLEAR VOICE)",
                decodedTranscript = "All stations, this is Radar Sector: Airspace over $name corridor clear, beacon test 5x5, no emergency traffic.",
                originCallsign = "DFS RADAR CONTROL",
                timestamp = now
            ),
            SigintIntercept(
                frequencyMhz = 1626.500,
                band = "SATCOM L-Band",
                channelName = "Inmarsat C / Iridium Downlink Transponder",
                signalStrengthDbm = -95,
                modulation = "BPSK Telemetrie",
                encryptionStatus = "SYSTEM-TELEMETRIE",
                decodedTranscript = "TELEMETRY BEACON: LAT ${String.format(Locale.US, "%.3f", city.latitude)} LON ${String.format(Locale.US, "%.3f", city.longitude)} | PACKET OK | SENSOR DRIFT 0.00%",
                originCallsign = "SAT-LINK BEACON",
                timestamp = now
            ),
            SigintIntercept(
                frequencyMhz = 173.240,
                band = "BOS 2m-Band / POCSAG",
                channelName = "Digitaler Alarmierungs-Kanal (DME Pager Feuerwehr & THW)",
                signalStrengthDbm = -58,
                modulation = "FSK Digital",
                encryptionStatus = "RIC-CODIERT",
                decodedTranscript = "RIC 0142854: ROUTINE-FUNKPROBE LEITSTELLE // BEREITSCHAFTSSYSTEM $name INTAKT // KEINE FOLGEMASSNAHMEN.",
                originCallsign = "PAGING-GATEWAY",
                timestamp = now
            )
        )
    }

    fun generateSatelliteReconPasses(city: CityLocation): List<SatelliteReconPass> {
        val name = city.name
        val hash = abs(name.hashCode())
        return listOf(
            SatelliteReconPass(
                satelliteName = "SENTINEL-2B (Copernicus)",
                sensorType = "OPTICAL MULTISPECTRAL (13 SPEKTRALBÄNDER)",
                resolutionGsd = "10.0m GSD (Bänder B2, B3, B4, B8)",
                coveragePercent = 100,
                sunAngleDeg = 48.6,
                orbitalAzimuthDeg = 192.4,
                passStatus = "AKTIVER ORBITAL-ÜBERFLUG (VOR 12 MIN)",
                tacticalFindings = listOf(
                    "Vegetationszustand und Bodenfeuchte-Index (NDVI) im Umland von $name im Normbereich.",
                    "Keine großflächigen Waldbrände, Rauchfahnen oder Flurschäden im Radius von 35 km festgestellt.",
                    "Verkehrsfluss auf den Zubringerstraßen optisch flüssig ohne signifikante Staufronten."
                )
            ),
            SatelliteReconPass(
                satelliteName = "TERRASAR-X (SAR Radar)",
                sensorType = "SYNTHETIC APERTURE RADAR (X-BAND ALLWETTER)",
                resolutionGsd = "0.50m High-Resolution Spotlight",
                coveragePercent = 95,
                sunAngleDeg = 0.0, // Radar unabhängig von Sonne
                orbitalAzimuthDeg = 98.2,
                passStatus = "NÄCHSTER RADAR-PASS IN 28 MIN",
                tacticalFindings = listOf(
                    "Strukturintegrität aller Hauptbrücken und Betonüberführungen in $name zu 100% verifiziert.",
                    "Wasserpegel an Oberflächengewässern mit Millimeter-Radarinterferometrie kalibriert.",
                    "Gelände-Deformationen oder Hangrutschungs-Anzeichen unterhalb der 1mm/Monat-Toleranzgrenze."
                )
            ),
            SatelliteReconPass(
                satelliteName = "MAXAR WORLDVIEW-3",
                sensorType = "HIGH-RESOLUTION OPTICAL (PAN / SWIR)",
                resolutionGsd = "0.31m Panchromatisch / 1.24m Multispektral",
                coveragePercent = 92,
                sunAngleDeg = 52.1,
                orbitalAzimuthDeg = 175.0,
                passStatus = "ARCHIV-AUFNAHME VOR 3 STUNDEN",
                tacticalFindings = listOf(
                    "Sub-Meter-Identifikation kritischer Gebäude: Rathaus, Feuerwehrhaus, Transformatorstationen gestochen scharf erfasst.",
                    "Dachstrukturen, Freiflächen und Rettungs-Hubschrauberlandeplatz frei von Hindernissen.",
                    "Keine militärischen Truppenbewegungen oder unautorisierte Absperrungen detektiert."
                )
            ),
            SatelliteReconPass(
                satelliteName = "LANDSAT-9 (NASA / USGS)",
                sensorType = "THERMAL INFRARED SENSOR (TIRS-2)",
                resolutionGsd = "100m Thermale Auflösung (resampled 30m)",
                coveragePercent = 100,
                sunAngleDeg = 44.3,
                orbitalAzimuthDeg = 184.2,
                passStatus = "THERMISCHER DURCHLAUF VERIFIZIERT",
                tacticalFindings = listOf(
                    "Wärmeabstrahlung von Industrieanlagen und Wohnquartieren homogen, keine thermischen Hotspots.",
                    "Fluss- und Gewässertemperaturen im natürlichen biologischen Gleichgewicht.",
                    "Stromnetz-Transformatoren zeigen reguläre Betriebstemperaturen ohne Überlastungsanzeichen."
                )
            )
        )
    }
}


package com.example.data.repository

import com.example.data.model.CityLocation
import com.example.data.model.FutureProjection
import com.example.data.model.PredictionScope
import java.util.Calendar

object FutureScenarioRepository {

    fun generateProjections(
        city: CityLocation,
        horizonYears: Int,
        scope: PredictionScope
    ): List<FutureProjection> {
        val baseYear = Calendar.getInstance().get(Calendar.YEAR)
        val targetYear = baseYear + horizonYears

        return when (scope) {
            PredictionScope.CITY -> generateCityProjections(city, horizonYears, targetYear)
            PredictionScope.REGIONAL -> generateRegionalProjections(city, horizonYears, targetYear)
            PredictionScope.GLOBAL -> generateGlobalProjections(horizonYears, targetYear)
        }
    }

    private fun generateCityProjections(
        city: CityLocation,
        horizon: Int,
        targetYear: Int
    ): List<FutureProjection> {
        return when (horizon) {
            5 -> listOf(
                FutureProjection(
                    horizonYears = 5,
                    targetYear = targetYear,
                    scope = PredictionScope.CITY,
                    category = "Urbane Sensorik & Smart Grid",
                    headline = "Vollständige Sensor-Vernetzung und autonome Verkehrsregelung in ${city.name}",
                    scenarioSummary = "Einführung von allgegenwärtigen LoRaWAN- und 6G-Sensornetzwerken im gesamten Stadtgebiet von ${city.name}. Verkehrsflüsse, Energieverbrauch und optische Kennzeichenüberwachung laufen über dezentrale KI-Knoten.",
                    keyIndicators = listOf("Urbane Drohnenkorridore eingerichtet", "Echtzeit-Luftqualitäts- und Hitzekartierung", "Zentralisierte Notfall-Leitstelle mit KI-Vorhersage"),
                    probabilityIndex = "HOHE WAHRSCHEINLICHKEIT (78%)",
                    strategicImpact = "Verdichtung der städtischen Überwachungskapazität um das Dreifache im Vergleich zu 2026."
                ),
                FutureProjection(
                    horizonYears = 5,
                    targetYear = targetYear,
                    scope = PredictionScope.CITY,
                    category = "Klima-Resilienz & Infrastruktur",
                    headline = "Thermische Anpassungsbauten und Grundwasser-Pufferspeicher",
                    scenarioSummary = "Wegen häufigerer sommerlicher Hitzeinseln rüstet ${city.name} öffentliche Infrastruktur mit Begrünung, reflektierenden Oberflächen und unterirdischen Regenwasser-Retentionsbecken aus.",
                    keyIndicators = listOf("Zulassungsgrenzen für emissionsintensive Fahrzeuge", "Schutzwall- und Drainagesystem-Sanierung", "Notstrom-Inselnetze für Krankenhäuser"),
                    probabilityIndex = "SEHR HOHE WAHRSCHEINLICHKEIT (85%)",
                    strategicImpact = "Stabilisierung kritischer Knotenpunkte gegen extreme Wetterereignisse."
                )
            )
            15 -> listOf(
                FutureProjection(
                    horizonYears = 15,
                    targetYear = targetYear,
                    scope = PredictionScope.CITY,
                    category = "Urbane Mobilität & Drohnenlogistik",
                    headline = "Autonome 3D-Logistikkorridore und vertikale Mobilität",
                    scenarioSummary = "In ${city.name} wird der bodengebundene Paket- und Lieferverkehr zu 60% in autonome unterirdische Schachtsysteme und automatisierte Luft-Drohnenkorridore im Tiefflugsektor verlagert.",
                    keyIndicators = listOf("Vertiports auf Hochhäusern und U-Bahn-Stationen", "Geofencing-Luftraummanagement für Lieferdrohnen", "Rückbau mehrspuriger Innenstadtstraßen"),
                    probabilityIndex = "MITTLERE WAHRSCHEINLICHKEIT (62%)",
                    strategicImpact = "Vollständige Überwachung des erdnahen Luftraums durch städtische Flugsicherung nötig."
                ),
                FutureProjection(
                    horizonYears = 15,
                    targetYear = targetYear,
                    scope = PredictionScope.CITY,
                    category = "Bevölkerungsdynamik & Wohnraum",
                    headline = "Demografischer Wandel und smarte Kompaktbezirke",
                    scenarioSummary = "Die Kernbezirke von ${city.name} wandeln sich in hochintegrierte 15-Minuten-Quartiere. Dezentrales Arbeiten verringert Pendlerströme drastisch, während automatisierte Pflegeinfrastruktur zunimmt.",
                    keyIndicators = listOf("Umnutzung ehemaliger Bürokomplexe zu Mischquartieren", "Dezentrale Wasseraufbereitungsanlagen", "Mikro-Energiegemeinschaften"),
                    probabilityIndex = "HOHE WAHRSCHEINLICHKEIT (72%)",
                    strategicImpact = "Dezentralisierung administrativer Zielpunkte verringert Anfälligkeit für punktuelle Sabotage."
                )
            )
            30 -> listOf(
                FutureProjection(
                    horizonYears = 30,
                    targetYear = targetYear,
                    scope = PredictionScope.CITY,
                    category = "Klimatische Transformation",
                    headline = "Urbane Mikroklima-Kuppeln und tiefengeothermisches Heizen/Kühlen",
                    scenarioSummary = "Die Durchschnittstemperaturen in ${city.name} erfordern großflächige bioklimatische Verschattungskonzepte und passive Kaltluft-Korridore. Tiefengeothermie deckt 80% des Wärme- und Kältebedarfs.",
                    keyIndicators = listOf("Obligatorische Fassaden-Photovoltaik und Algen-Bioreaktoren", "Autarke Trinkwasser-Kondensationsanlagen", "Permanente seismische Dehnungsüberwachung"),
                    probabilityIndex = "PLAUSIBLES SZENARIO (58%)",
                    strategicImpact = "Urbane Resilienz wird zum primären Standortfaktor für Industrie und Hochtechnologie."
                ),
                FutureProjection(
                    horizonYears = 30,
                    targetYear = targetYear,
                    scope = PredictionScope.CITY,
                    category = "Digitale Souveränität & Cyber-Shields",
                    headline = "Quantensichere Stadtnetzwerke und lokale Datenbunker",
                    scenarioSummary = "Wegen globaler Cyberbedrohungen betreibt ${city.name} ein physisch abgetrenntes, quantenverschlüsseltes Stadt-Intranet für Notfalldienste, Energie- und Wasserversorgung.",
                    keyIndicators = listOf("Post-Quantum-Kryptographie an allen Endpunkten", "Unterirdische Backup-Serveranlagen in stillgelegten Schutzräumen", "Optische Laser-Richtfunkstrecken"),
                    probabilityIndex = "HOHE WAHRSCHEINLICHKEIT (75%)",
                    strategicImpact = "Abwehrpotenzial gegen EMP-Störungen und großflächige Netzangriffe."
                )
            )
            50 -> listOf(
                FutureProjection(
                    horizonYears = 50,
                    targetYear = targetYear,
                    scope = PredictionScope.CITY,
                    category = "Synthetische Ökologie",
                    headline = "Vollständig geschlossene Stoffkreisläufe und künstliche Photosynthese",
                    scenarioSummary = "Im Jahr $targetYear operiert ${city.name} als geschlossenes Ökosystem: 95% der Abfälle, Abwässer und Baumaterialien werden molekular recycelt. Vertikale Agrartürme versorgen die Einwohner autark mit Nahrung.",
                    keyIndicators = listOf("Verlagerung von Agrarflächen in vertikale Hochhausfarmen", "Null-Emissionen-Verordnung mit Nanofiltern", "Robotergestützte Stadtreparatur und -wartung"),
                    probabilityIndex = "SPEKULATIVER TREND (45%)",
                    strategicImpact = "Vollkommene Unabhängigkeit von externen landwirtschaftlichen Lieferketten im Krisenfall."
                )
            )
            else -> listOf(
                FutureProjection(
                    horizonYears = 100,
                    targetYear = targetYear,
                    scope = PredictionScope.CITY,
                    category = "Transhumane Metropole des 22. Jahrhunderts",
                    headline = "Selbstheilende Nano-Architektur und kybernetische Stadtverwaltung",
                    scenarioSummary = "Im Jahr $targetYear besteht ${city.name} aus adaptiven, biokompatiblen Baumaterialien, die Risse und Erschütterungen autonom regenerieren. Eine dezentrale KI-Schwarmintelligenz synchronisiert Energie, Ressourcen und Biosphäre im Millisekundentakt.",
                    keyIndicators = listOf("Organisch gewachsene Infrastrukturstrukturen", "Direkte neuronale Anbindung an urbane Informationsdienste", "Vollständige Beseitigung fossiler Reststrukturen"),
                    probabilityIndex = "SPEKULATIVE SCIENCE-FICTION-EXTRAPOLATION (25%)",
                    strategicImpact = "Die historische Stadtsilhouette verschmilzt mit einer adaptiven bionischen Megastruktur."
                )
            )
        }
    }

    private fun generateRegionalProjections(
        city: CityLocation,
        horizon: Int,
        targetYear: Int
    ): List<FutureProjection> {
        val region = if (city.country.isNotBlank()) city.country else "Mitteleuropa"
        return when (horizon) {
            5 -> listOf(
                FutureProjection(
                    horizonYears = 5,
                    targetYear = targetYear,
                    scope = PredictionScope.REGIONAL,
                    category = "Kritische Rohstoffe & Energiekorridore",
                    headline = "Restrukturierung der regionalen Energie- und Wasserstoffleitungen um $region",
                    scenarioSummary = "Bis $targetYear schließen sich Nachbarregionen zu einem paneuropäischen Wasserstoff- und Gleichstrom-Übertragungsnetz (HVDC) zusammen, um volatile erneuerbare Erzeugung zwischen Nordsee und Alpen abzufedern.",
                    keyIndicators = listOf("Inbetriebnahme von grenzüberschreitenden H2-Pipelines", "Militärischer Schutz von Offshore-Windparks und Seekabeln", "Dezentralisierung von Batteriespeichern"),
                    probabilityIndex = "SEHR HOHE WAHRSCHEINLICHKEIT (82%)",
                    strategicImpact = "Erhöhte Notwendigkeit zur maritimen und terrestrischen Infrastrukturüberwachung."
                ),
                FutureProjection(
                    horizonYears = 5,
                    targetYear = targetYear,
                    scope = PredictionScope.REGIONAL,
                    category = "Grenzschutz & Migrationsvektoren",
                    headline = "Integrierte Satelliten- und Drohnenüberwachung regionaler Korridore",
                    scenarioSummary = "Die Grenz- und Transitkorridore rund um $region werden mit automatisierten optischen und Wärmebild-Drohnensystemen überwacht, um unregulierte Bewegungen und Schmuggelrouten in Echtzeit aufzuklären.",
                    keyIndicators = listOf("Tethered-Drohnen an Grenzposten", "Automatisierte Kennzeichen- und Transponderabgleiche", "Gemeinsame nachrichtendienstliche Lagezentren"),
                    probabilityIndex = "HOHE WAHRSCHEINLICHKEIT (79%)",
                    strategicImpact = "Reaktionszeit der Einsatzkräfte bei irregulären Grenzübertritten sinkt auf unter 5 Minuten."
                )
            )
            15 -> listOf(
                FutureProjection(
                    horizonYears = 15,
                    targetYear = targetYear,
                    scope = PredictionScope.REGIONAL,
                    category = "Agrarische Zonenverschiebung",
                    headline = "Verschiebung landwirtschaftlicher Anbauzonen und Waldumbau",
                    scenarioSummary = "Im regionalen Umfeld von $region erfordert der Anstieg der Jahresmitteltemperatur eine radikale Umforstung hin zu trockenheitsresistenten Baumarten (Flaumeiche, Zeder). Traditionelle Getreidearten werden durch Hirse und Soja ersetzt.",
                    keyIndicators = listOf("Satellitengestützte Bodenfeuchtemessung im Tagesrhythmus", "Großflächige Bewässerungsbecken mit Tröpfchensystemen", "Entstehung neuer Waldbrand-Präventionsgürtel"),
                    probabilityIndex = "HOHE WAHRSCHEINLICHKEIT (74%)",
                    strategicImpact = "Veränderung der Vegetationsindizes (NDVI) verändert Satellitentarnung und Bodensensoren."
                )
            )
            30 -> listOf(
                FutureProjection(
                    horizonYears = 30,
                    targetYear = targetYear,
                    scope = PredictionScope.REGIONAL,
                    category = "Geopolitische Bündnis-Cluster",
                    headline = "Entstehung autonomer regionaler Verteidigungs- und Versorgungscluster",
                    scenarioSummary = "Bis $targetYear haben sich in der Region um $region modulare Sicherheitskorridore etabliert. Rüstungsbeschaffung, Drohnenschwärme und Cyberabwehr sind vollkommen interoperabel vernetzt.",
                    keyIndicators = listOf("Gemeinsame Luftraumverteidigung gegen Hyperschallwaffen", "Autarke regionale Halbleiterfertigung (2nm-Klasse)", "Automatisierte Cyber-Gegenmaßnahmen"),
                    probabilityIndex = "PLAUSIBLES SZENARIO (65%)",
                    strategicImpact = "Verringerung der Abhängigkeit von globalen Übersee-Lieferketten um 70%."
                )
            )
            50 -> listOf(
                FutureProjection(
                    horizonYears = 50,
                    targetYear = targetYear,
                    scope = PredictionScope.REGIONAL,
                    category = "Klimagerechte Siedlungstopologie",
                    headline = "Umsiedlung von Überschwemmungszonen in höhergelegene Plateaus",
                    scenarioSummary = "Küsten- und Flussniederungen werden schrittweise renaturiert und als Pufferflächen ausgewiesen. Wohn- und Industriekomplexe der Region $region konzentrieren sich auf geologisch stabile Hochebenen.",
                    keyIndicators = listOf("Rückbau von Flussbegradigungen zur Hochwasserretention", "Errichtung kompakter Höhen-Ökostädte", "Kontinuierliches satellitengestütztes InSAR-Hebungsmonitoring"),
                    probabilityIndex = "MITTLERE WAHRSCHEINLICHKEIT (50%)",
                    strategicImpact = "Topografische Umgestaltung verändert militärische und logistische Marschrouten."
                )
            )
            else -> listOf(
                FutureProjection(
                    horizonYears = 100,
                    targetYear = targetYear,
                    scope = PredictionScope.REGIONAL,
                    category = "Post-Nationale Verbundräume",
                    headline = "Bioregionale Zonen und kontinentale Fusionsenergie-Netze",
                    scenarioSummary = "Klassische Nationalgrenzen in der Großregion um $region weichen funktionalen, bioregionalen Verwaltungszonen. Fusionsreaktoren der vierten Generation speisen unbegrenzte, saubere Energie in supranationale Supraleiterleitungen ein.",
                    keyIndicators = listOf("Auflösung klassischer Zoll- und Passgrenzen", "Wetterbeeinflussung durch atmosphärische Ionisierungsstationen", "Vollständige Renaturierung von 60% der Kontinentalfläche"),
                    probabilityIndex = "SPEKULATIVE HISTORISCHE ZUKUNFTSVISION (30%)",
                    strategicImpact = "Wegfall regionaler Ressourcenkriege; Verlagerung von Konflikten in den Weltraum."
                )
            )
        }
    }

    private fun generateGlobalProjections(
        horizon: Int,
        targetYear: Int
    ): List<FutureProjection> {
        return when (horizon) {
            5 -> listOf(
                FutureProjection(
                    horizonYears = 5,
                    targetYear = targetYear,
                    scope = PredictionScope.GLOBAL,
                    category = "Orbitalraum & Satelliten-Dichte",
                    headline = "Megakonstellationen überschreiten 50.000 aktive LEO-Satelliten",
                    scenarioSummary = "Die Zahl aktiver Satelliten im erdnahen Orbit (LEO) explodiert. Die Gefahr des Kessler-Syndroms zwingt Raumfahrtnationen zu verbindlichen autonomen Kollisionsvermeidungs- und De-Orbit-Protokollen.",
                    keyIndicators = listOf("KI-gestützte Space-Traffic-Management-Zentren", "Laser-gestützte Orbitmüll-Beseitigung", "Militarisierung von LEO-Aufklärungsnetzwerken"),
                    probabilityIndex = "SEHR HOHE WAHRSCHEINLICHKEIT (90%)",
                    strategicImpact = "Weltweiter optischer und Radar-Zugriff im Minutentakt auf jeden Quadratmeter der Erdoberfläche."
                ),
                FutureProjection(
                    horizonYears = 5,
                    targetYear = targetYear,
                    scope = PredictionScope.GLOBAL,
                    category = "Künstliche Intelligenz & Kognitive Kriegsführung",
                    headline = "Automatisierte Zero-Day-Exploits und KI-Generierte Desinformationsstürme",
                    scenarioSummary = "Staatliche Akteure setzen vollautonome KI-Agenten ein, um kritische Infrastrukturen 24/7 nach Software-Lücken abzutasten und hyperrealistische Deepfakes zur Beeinflussung von Wahlen in Sekundenschnelle zu streuen.",
                    keyIndicators = listOf("Einführung kryptographischer Herkunftsnachweise für alle Bild-/Videodaten", "Automatisierte Notabschaltungen für Stromnetze", "KI-Detektionspflicht für Medienplattformen"),
                    probabilityIndex = "SEHR HOHE WAHRSCHEINLICHKEIT (88%)",
                    strategicImpact = "OSINT-Verifikation wird zur entscheidenden Kernkompetenz von Sicherheitsbehörden."
                )
            )
            15 -> listOf(
                FutureProjection(
                    horizonYears = 15,
                    targetYear = targetYear,
                    scope = PredictionScope.GLOBAL,
                    category = "Arktis-Routen & Geostrategie",
                    headline = "Ganzjährig eisfreie Nordostpassage revolutioniert den Welthandel",
                    scenarioSummary = "Der Rückgang des arktischen Meereises macht Seewege zwischen Europa und Ostasien um 40% kürzer als via Suezkanal. Es entbrennt ein verschärfter geopolitischer Wettlauf um Tiefseehäfen, Rohstoffe und Eisbrecherflotten.",
                    keyIndicators = listOf("Bau arktischer Tiefwasserhäfen in Grönland, Norwegen und Sibirien", "AIS-Schiffstracking im Polarkreis mit 100% Abdeckung", "Militärische Präsenzstützpunkte entlang der Passage"),
                    probabilityIndex = "HOHE WAHRSCHEINLICHKEIT (76%)",
                    strategicImpact = "Verlagerung von maritimen Überwachungsressourcen von der Straße von Malakka in die Arktis."
                ),
                FutureProjection(
                    horizonYears = 15,
                    targetYear = targetYear,
                    scope = PredictionScope.GLOBAL,
                    category = "Quantencomputing & Krypto-Zäsur",
                    headline = "Der 'Q-Day': Kommerzielles Brechen traditioneller RSA-Verschlüsselung",
                    scenarioSummary = "Fortschrittliche Quantencomputer erreichen die Schwelle, um ältere Public-Key-Kryptographie zu entschlüsseln. Historisch abgefangene Datenmengen ('Harvest Now, Decrypt Later') werden lesbar.",
                    keyIndicators = listOf("Weltweite Zwangs-Migration auf Post-Quanten-Kryptographie (NIST)", "Quanten-Schlüsselaustausch via Satellit (QKD)", "Offenlegung historischer Geheimdienstkommunikation"),
                    probabilityIndex = "HOHE WAHRSCHEINLICHKEIT (70%)",
                    strategicImpact = "Sicherheitsneubewertung sämtlicher geheimer Regierungs- und Bankdatenbestände."
                )
            )
            30 -> listOf(
                FutureProjection(
                    horizonYears = 30,
                    targetYear = targetYear,
                    scope = PredictionScope.GLOBAL,
                    category = "Klimatische Kipppunkte & Globale Migration",
                    headline = "Äquatoriale Hitzezonen zwingen zu organisierten Migrationskorridoren",
                    scenarioSummary = "Feuchtkugeltemperaturen in Teilen Südasiens, des Nahen Ostens und Zentralafrikas überschreiten zeitweise die biologische Überlebensgrenze. Die UNO richtet völkerrechtlich verbindliche Klimamigrations-Kontingente ein.",
                    keyIndicators = listOf("Aufbau klimatisierter Transitzentren und Korridore", "Globale Entsalzungs-Megaprojekte für Trinkwasser", "Geopolitische Spannungen an Pufferzonen"),
                    probabilityIndex = "PLAUSIBLES SZENARIO (62%)",
                    strategicImpact = "Sensorgestützte Überwachung von Flüchtlingsströmen und Grenzinfrastruktur gewinnt höchste Priorität."
                ),
                FutureProjection(
                    horizonYears = 30,
                    targetYear = targetYear,
                    scope = PredictionScope.GLOBAL,
                    category = "Mond- & Rohstoffökonomie",
                    headline = "Permanente Mondbasen und Abbau von Helium-3 und Seltenen Erden",
                    scenarioSummary = "Mehrere internationale Konsortien betreiben bemannte Außenposten am Südpol des Mondes (Shackleton-Krater), um Wassereis und Ressourcen für Tiefraummissionen und die irdische Kernfusion zu fördern.",
                    keyIndicators = listOf("Etablierung von Mond-Verkehrsleitstellen (Cislunar OSINT)", "Ressourcenstreitigkeiten um Kraterlichtzonen", "Autonome Schmelzöfen auf der Mondoberfläche"),
                    probabilityIndex = "PLAUSIBLES SZENARIO (55%)",
                    strategicImpact = "Erweiterung der geostationären Aufklärung um cislunare Weltraumüberwachung."
                )
            )
            50 -> listOf(
                FutureProjection(
                    horizonYears = 50,
                    targetYear = targetYear,
                    scope = PredictionScope.GLOBAL,
                    category = "Geoengineering & Atmosphären-Management",
                    headline = "Künstliche Aerosol-Injektionen zur globalen Temperaturdämpfung",
                    scenarioSummary = "Aufgrund verzögerter Emissionsreduktion initiieren führende Industrienationen ein weltweites Geoengineering-Programm: Flotten von Stratosphärenflugzeugen injizieren kontrolliert Schwefeldioxid zur Sonnenlicht-Reflexion.",
                    keyIndicators = listOf("Weltweite Messung von atmosphärischem Albedo und Ozonwerten", "Rechtliche Auseinandersetzungen über ungleiche Niederschlagsfolgen", "Errichtung globaler Geoengineering-Kontrollbehörden"),
                    probabilityIndex = "MITTLERE WAHRSCHEINLICHKEIT (48%)",
                    strategicImpact = "Veränderung von Satellitensichtweiten und spektraler Sensorübertragung weltweit."
                ),
                FutureProjection(
                    horizonYears = 50,
                    targetYear = targetYear,
                    scope = PredictionScope.GLOBAL,
                    category = "Post-Fossile Zivilisation",
                    headline = "Vollständige Energie-Entkopplung durch Fusionsenergie und Weltraum-Solarstrom",
                    scenarioSummary = "Kommerzielle Kernfusionskraftwerke und im Orbit kreisende Solarkraftwerke, die Energie per Mikrowellenstrahl zur Erde beamen, decken über 80% des weltweiten Primärenergiebedarfs.",
                    keyIndicators = listOf("Großflächige Rectenna-Empfangsstationen in Wüstenregionen", "Stilllegung der letzten Kohle- und Kernspaltungskraftwerke", "Null-Kosten-Grenze für industrielle Wasserstoffproduktion"),
                    probabilityIndex = "MITTLERE WAHRSCHEINLICHKEIT (52%)",
                    strategicImpact = "Ende traditioneller Kriege um Erdöl- und Erdgasressourcen."
                )
            )
            else -> listOf(
                FutureProjection(
                    horizonYears = 100,
                    targetYear = targetYear,
                    scope = PredictionScope.GLOBAL,
                    category = "Planetare Kardaschow-Typ-I-Zivilisation",
                    headline = "Ganzheitliche Biosphären-Steuerung und interplanetare Ausbreitung",
                    scenarioSummary = "Im Jahr $targetYear kontrolliert die Menschheit den gesamten Energie- und Ressourcenhaushalt der Erde ohne ökologische Degradation. Autonome Kolonien auf Mars und Asteroidengürteln sind selbsttragend etabliert.",
                    keyIndicators = listOf("Planetarer Schild gegen solare Flares und Asteroideneinschläge", "Terraforming-Vorläufer auf Mars und Mond", "Vollständige digitale Konvergenz von Mensch und Sensorik"),
                    probabilityIndex = "SPEKULATIVE LANGZEIT-EXTRAPOLATION (20%)",
                    strategicImpact = "OSINT-Konzepte entwickeln sich von terrestrischer Aufklärung zu interplanetarer Systemtelemetrie."
                )
            )
        }
    }
}

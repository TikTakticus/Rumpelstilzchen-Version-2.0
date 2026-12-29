# Rumpelstilzchen & System Echse

## 1. Was macht das Programm eigentlich?

In diesem Projekt stecken zwei Werkzeuge für **OSINT** *(kurz für „Open Source Intelligence“ – also das Sammeln von frei zugänglichen Infos aus dem Internet, wie ein digitales Nachschlagewerk für Wetter, Karten und Weltgeschehen)*:

1. **Rumpelstilzchen (Android-App):** Du gibst irgendeine Stadt oder ein kleines Dorf auf der Welt ein und bekommst auf dem Handy sofort echtes Live-Wetter, Satelliten- und Kartenbilder, die aktuelle Position der Raumstation ISS, aktuelle Erdbeben in deiner Nähe sowie eine Link-Sammlung zu 15 kostenlosen Recherche-Webseiten.
2. **System Echse (kleines Python-Web-Dashboard im Ordner `system_echse/`):** Ein lokales Kontroll-Fenster für deinen Browser am PC, das selbst erkennt, ob du nach einem kleinen Dorf oder einer größeren Stadt suchst, und die Ansicht automatisch von einer runden Radar-Ansicht auf ein Kachel-Raster umstellt.

> **Wichtiger ehrlicher Hinweis zu den Daten:** Wetter, weltweite Ortssuche, Raumstation ISS, Erdbeben und die Kartenbilder kommen **echt und live aus dem Internet**. Die Bereiche für *Dorf-Dossier*, *Live-Einsätze*, *Funk-Scanner*, *Politik*, *Kriminalstatistik*, *Polizeiberichte* und *Zukunfts-Prognosen* zeigen dagegen **lokal erzeugte Beispiel- und Übungsdaten** – die App zapft weder echten Polizeifunk noch echte Behörden-Computer an.

---

## 2. Die wichtigsten Funktionen (einfach erklärt)

### A. Android-App „Rumpelstilzchen“

#### Obere Leiste (immer sichtbar)
- **Orts-Feld / Lupe:** Öffnet die weltweite Suche für jede Stadt, Gemeinde und jedes Dorf (über Open-Meteo). Darunter findest du Schnellwahl-Knöpfe (z. B. *Obernzell, Passau, Windorf, Vilshofen, Berlin, München, Köln, Hamburg, Washington, Kyiv, Tokyo, Geneva*) sowie deine gespeicherten Orte.
- **Lesezeichen-Symbol:** Speichert den aktuellen Ort direkt auf deinem Handy, damit deine Favoriten nach dem Schließen der App nicht verloren gehen. Nochmal antippen entfernt ihn wieder.
- **Kreispfeil (Aktualisieren):** Lädt Wetter, ISS-Position und Erdbeben sofort neu.
- **Uhrzeit oben rechts:** Zeigt dir die aktuelle Ortszeit am gewählten Ort und daneben **UTC** *(die einheitliche Weltzeit – wie eine gemeinsame Uhr, nach der sich alle Länder und Wetterdienste richten)*.

#### Die 6 Reiter der App
1. **HUD Übersicht (Startseite):**
   - **Weltkarte:** Zeigt deinen gewählten Ort, die aktuelle Position der Raumstation ISS und weltweite Erdbeben.
   - **Gefahren-Anzeige (DEFCON 1–5 & Punktwert):** Rechnet automatisch einen Wert von 5 bis 95 aus echten Windböen, Bewölkung und dem Abstand zum nächsten Erdbeben aus.
   - **6 Schnellstart-Kacheln:** Springen direkt zu *Dorf-Dossier*, *Live-Einsätze*, *SIGINT-Scanner*, *GEOINT Satellit*, *Hallunox Guard* oder ins *OSINT-Arsenal* (*Sprach-Eruierung*).
   - **Echte Wetter-Kacheln:** Temperatur, Luftdruck, Wolkenbedeckung und Wind inklusive Böen. Darunter ein Hinweis, ob der Himmel klar genug für Satellitenfotos ist.
   - **ISS- & Erdbeben-Karten:** Zeigen, wie weit die Raumstation ISS gerade entfernt ist (aktualisiert sich alle 7 Sekunden automatisch) und welches Erdbeben am nächsten liegt.
   - **Knopf „Taktik-KI Lagebericht erstellen“:** Schreibt einen gegliederten Lagebericht für den gewählten Ort. *Hinweis:* Echte KI-Texte (Google Gemini) laufen nur, wenn du einen eigenen **API-Key** *(eine Art persönlicher Zugangsschlüssel für einen Internetdienst, wie ein digitaler Ausweis)* hinterlegt hast. Ohne Schlüssel erstellt die App automatisch eine lokale Offline-Vorlage.

2. **Aufklärung & Taktik:**
   - **3 Ebenen-Schalter oben:** Wechseln die Ansicht zwischen `Dorf- & Gemeinde`, `Stadt & Bezirk` und `Landes-Ebene`.
   - **10 Unter-Reiter:**
     - **Übersicht & Lage:** Zusammenfassung für den Ort plus Knopf zum Erstellen und Kopieren des Lageberichts.
     - **Dorf & Gemeinde:** Lokales Beispiel-Steckbrief-Modul (Verwaltung, Feuerwehr, Infrastruktur, Zufahrtswege).
     - **Live-Einsätze & Gefährdung:** Beispiel-Übersicht für lokale Einsatzlagen.
     - **SIGINT & Funk-Scanner:** *(SIGINT steht für Funk- und Signal-Auswertung – hier eine reine Simulations-Anzeige ohne echten Funkempfänger).*
     - **GEOINT & Satellit:** Übersicht geplanter Überflüge als lokale Demo-Ansicht.
     - **Hallunox-Verifikation:** Prüft erstellte Texte auf feste Eckdaten (z. B. Koordinaten und hinterlegte Amtsinhaber) und ersetzt bekannte veraltete Namen automatisch.
     - **Politische Strömungen / Kriminalstatistik / Polizeiberichte:** Lokal erzeugte Beispiel-Übersichten je Ort.
     - **KI-Terminal:** Chat-Fenster mit vorgefertigten Schnellfragen und eigenem Textfeld. Funktioniert mit Google-Gemini-Schlüssel live, ohne Schlüssel mit einer festen Offline-Hilfe.

3. **Orbital-Tracking:**
   - **Satelliten- & Karten-Ansicht:** Lädt echte Kartenkacheln für deinen gewählten Ort. Mit den drei Schaltern oben wechselst du zwischen:
     - `TRUE COLOR ORBITAL`: Echte Luft- und Satellitenbilder (ArcGIS World Imagery).
     - `THERMISCHE INFRAROT`: Dunkle Nacht-Übersichtskarte (CartoDB Dark Matter).
     - `SAR RADAR (ALLWETTER)`: *(SAR ist eigentlich ein wetterunabhängiges Satelliten-Radar; hier wird zur Orientierung eine Geländekarte von OpenTopoMap mit Höhenlinien geladen).*
   - **Zoom-Knöpfe (`−` / `+`) & Neu-laden-Knopf:** Zoomen zwischen Stufe 9 und 15 rein und raus.
   - **ISS-Live-Daten & 5 Satelliten-Karten:** Zeigen Geschwindigkeit, Flughöhe und Tag/Nacht-Status der ISS. Tippen auf eine der 5 Satelliten-Karten wechselt direkt die passende Kartenebene oben.

4. **Seismik & Gefahren:**
   - **Live-Erdbeben-Liste:** Holt echte Messdaten der letzten 24 Stunden vom US-Erdbebendienst (USGS) und zeigt die 12 nächsten Beben sortiert nach Entfernung (mit Stärke, Tiefe, Uhrzeit und ggf. Tsunami-Warnung).
   - **IT- & Infrastruktur-Warnungen:** Darunter stehen 4 fest hinterlegte Beispiel-Meldungen zu Sicherheitslücken.

5. **Zukunfts-Prognose (5–100J):**
   - Ausdrücklich als **rein fiktive Spielerei** gekennzeichnet.
   - Du wählst Ebene (`Stadt`, `Region`, `Global`) und Zeitraum (`5`, `15`, `30`, `50` oder `100 Jahre`).
   - Der Knopf **„Fiktive KI-Tiefenanalyse generieren“** erzeugt ein ausgedachtes Zukunftsszenario (mit Gemini-Schlüssel per KI, sonst als Offline-Text).

6. **OSINT-Arsenal:**
   - Eine Sammlung von 15 echten, frei zugänglichen Webseiten (u. a. *Sentinel Hub, ADS-B Exchange, MarineTraffic, Shodan, WebSDR, Bellingcat, NASA FIRMS, SunCalc, Liveuamap, OpenInfraMap, OpenRailwayMap, RadioReference, CIA World Factbook, Hallunox auf GitHub, Google Übersetzer*).
   - Oben filterst du nach 8 Kategorien; ein Tipp auf eine Karte öffnet die Seite direkt in deinem Handy-Browser.

---

### B. Lokales Web-Dashboard „System Echse“ (Ordner `system_echse/`)

- **Ortssuche & automatische Dorf-/Stadt-Umschaltung:** Gib oben einen Ort ein (Standard: *Obernzell*) und klicke auf **Erfassen**. Hat der Ort weniger als 15.000 Einwohner, wechselt die Oberfläche auf ein rundes Radar-Bild und blendet Stadt-Kacheln (ÖPNV, News) komplett aus. Ab 15.000 Einwohnern erscheinen automatisch alle Kacheln im Raster.
- **Detail-Schalter (`MAKRO`, `MESO`, `MIKRO`):** Schalten zwischen großräumiger Region, Bezirk und Nahbereich um.
- **Eingebauter Datenmüll-Filter („Silent Parser“):** Sortiert Meldungen ohne gültige Uhrzeit, ohne gültige Koordinaten, außerhalb des Suchradius oder mit unmöglichen Messwerten (z. B. -100 °C) automatisch aus.
- **Kacheln blenden sich selbst aus:** Liefert eine Quelle keine Daten, verschwindet die Kachel komplett statt leer herumzustehen.
- *Hinweis:* Ortssuche und Wetter kommen live von Open-Meteo; die übrigen Kacheln (Feuerwehr/Polizei, Strom/Wasser, Verkehr, Presse, Flur/Pegel) sind in dieser Basisversion lokale Demo-Einträge.

---

## 3. Download, Voraussetzungen & Schnellstart

### Variante 1: Android-App „Rumpelstilzchen“ herunterladen, bauen und starten

**Das brauchst du vorher:**
- Ein Computer mit Windows, macOS oder Linux (keine Admin-Rechte nötig).
- **Android Studio** oder **Java 11+** (für den Bau über die Eingabeaufforderung).
- Ein Android-Handy (ab **Android 7.0**) oder den Android-Emulator.
- Internetverbindung auf dem Handy für Live-Wetter, Satellitenkarten, ISS und Erdbeben.
- *Optional (nur für echte KI-Antworten):* Ein kostenloser Google-Gemini-**API-Key**.

**Schritt 1 – Optional KI-Schlüssel eintragen:**
Kopiere die Datei `.env.example` zu `.env` und trage dort deinen echten Schlüssel ein (falls du KI nutzen willst):
```env
GEMINI_API_KEY=DEIN_ECHTER_SCHLUESSEL
```
*(Wenn du diesen Schritt überspringst, funktioniert die App trotzdem komplett – nur der KI-Chat und die KI-Berichte laufen dann im Offline-Vorlagen-Modus.)*

**Schritt 2 – App bauen:**
Öffne den Projektordner im Terminal und starte **Gradle** *(das eingebaute Bau-Werkzeug für Android-Apps, wie eine automatische Werkstatt)*:
```bash
./gradlew assembleDebug
```
*(Unter Windows: `gradlew.bat assembleDebug`)*

**Schritt 3 – Auf dem Handy starten:**
- Entweder das Projekt direkt in **Android Studio** öffnen und oben auf **Run (grüner Pfeil)** klicken.
- Oder die fertige **APK** *(Installationsdatei für Android, vergleichbar mit einer `.exe` unter Windows)* aus `app/build/outputs/apk/debug/` auf dein Handy kopieren und installieren.

---

### Variante 2: Python-Web-Dashboard „System Echse“ am PC starten

**Das brauchst du vorher:**
- **Python 3.11 oder neuer** (keine Admin-Rechte und **keine** extra `pip install`-Pakete nötig – es nutzt nur die eingebaute Standard-Ausstattung von Python).
- Einen normalen Webbrowser (Chrome, Firefox, Edge, Safari).

**Schritt 1 – Terminal im Projektordner öffnen.**

**Schritt 2 – Programm starten:**
```bash
python3 system_echse/main.py
```
Beim Start führt das Programm automatisch einen kurzen Selbsttest für ein Dorf (*Obernzell*) und eine Stadt (*Passau*) aus und startet danach den lokalen Webserver.

**Schritt 3 – Im Browser öffnen:**
Gib in die Adresszeile deines Browsers ein:
```text
http://localhost:8080
```
*(Die `8080` ist der **Port** – wie eine Wohnungsnummer an deinem eigenen Computer, unter der das Dashboard erreichbar ist.)* Zum Beenden drückst du im Terminal einfach `Strg + C`.

---

## 4. Alltags-Tipps & „Wenn mal was klemmt“

- **KI-Terminal meldet „Kein aktiver Gemini-API-Schlüssel konfiguriert“:** Das ist kein Absturz. Trage deinen Schlüssel in der `.env`-Datei (bzw. im Secrets-Panel deines Studios) ein und baue die App einmal neu.
- **Satellitenbilder oder Wetter laden nicht:** Die App braucht eine aktive Internetverbindung (`INTERNET`-Berechtigung ist bereits eingetragen). Tippe oben rechts auf den Kreispfeil zum Neuladen oder im Reiter *Orbital-Tracking* auf das kleine Aktualisieren-Symbol direkt am Bild. Bei komplettem Netzverlust fällt die App auf lokale Notfall-Werte zurück, damit sie nicht abstürzt.
- **Ein gespeicherter Ort taucht nach einem Update nicht mehr auf:** Die lokale Datenbank auf dem Handy (`osint_nexus.db`) setzt sich bei Strukturänderungen bewusst sauber zurück (`fallbackToDestructiveMigration`), damit die App nicht hängenbleibt. Suche den Ort einfach kurz neu und tippe wieder auf das Lesezeichen.
- **`http://localhost:8080` startet nicht („Address already in use“):** Dann läuft bereits ein anderes Programm auf Port `8080` oder ein altes `main.py` ist noch offen. Schließe das alte Terminal-Fenster (oder passe `port = 8080` in `system_echse/main.py` an).

---

## 5. Lizenz, Copyright & rechtlicher Hinweis

**Copyright © 2026 Tiktakticus**

Dieses Projekt ist unter der **MIT-Lizenz** veröffentlicht – den vollständigen Lizenztext findest du in der Datei [LICENSE](./LICENSE).

Du darfst dieses Programm kostenlos nutzen, kopieren und anpassen – solange der Copyright-Hinweis (`Tiktakticus`) erhalten bleibt.

**Haftung & Drittanbieter:**
- Nutzung auf eigene Gefahr, ohne Gewährleistung.
- Eingebundene Datenquellen, Karten, Dienste oder Marken Dritter gehören ihren jeweiligen Eigentümern; es besteht keine offizielle Verbindung zu diesen Anbietern.
- **Genutzte Live-Quellen im Code:** Open-Meteo (Ortssuche & Wetter), WhereTheISS (Position der Raumstation ISS), USGS (weltweite Erdbeben), ArcGIS World Imagery, CartoDB Dark Matter und OpenTopoMap (Kartenkacheln) sowie optional die Google Gemini API (nur mit eigenem Schlüssel).
- **Hinweis zu Übungs- und Demo-Bereichen:** Alle taktischen Dossiers, Funk-Anzeigen, Einsatz-Beispiele und 5–100-Jahres-Prognosen werden lokal im Programm erzeugt und stellen keine echten Behörden-, Polizei- oder Nachrichtendienst-Daten dar.

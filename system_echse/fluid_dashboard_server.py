"""
SYSTEM ECHSE: OSINT NEXUS
Modul: fluid_dashboard_server.py
Lead Architect: Militärische OSINT-Systeme & Asynchrone Architekturen

Dynamische & Adaptive UI (Fluid Interface Server):
Stellt das reaktive Cyber-Ops Web-Dashboard via integriertem Python-HTTP/API-Server bereit.
Restrukturiert sich flüssig:
- Bei DORF-Kontext: 360° Perimeter-Radar mit Sweep-Scanner & singulären Anomalie-Pins.
- Bei STADT-Kontext: Multi-Grid-Dashboard mit Ticker-Streams & dichter Telemetrie.
- Modulare Kacheln mit Auto-Collapse: Fehlende/inaktive APIs blenden sich lautlos aus.
"""

from __future__ import annotations
import json
import logging
import urllib.parse
from http.server import HTTPServer, BaseHTTPRequestHandler
from socketserver import ThreadingMixIn
from datetime import datetime, timezone
from typing import Dict, Any, Optional

from models import DemographicContext, DrillDownLevel
from api_mesh import AsyncApiMeshAggregator
from time_sync_cache import TimeSyncCache
from silent_parser import SilentParser
from demographic_router import DemographicRouter

logger = logging.getLogger("SystemEchse.DashboardServer")


HTML_FLUID_DASHBOARD = """<!DOCTYPE html>
<html lang="de">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>SYSTEM ECHSE // OSINT NEXUS</title>
    <style>
        :root {
            --bg-base: #06090e;
            --bg-card: rgba(13, 20, 31, 0.85);
            --border-card: #1b2a41;
            --accent-cyan: #00e5ff;
            --accent-emerald: #00e676;
            --accent-amber: #ffab00;
            --accent-red: #ff1744;
            --text-main: #e0f2fe;
            --text-dim: #64748b;
            --font-mono: 'Consolas', 'Courier New', monospace;
        }

        * {
            box-sizing: border-box;
            margin: 0;
            padding: 0;
            font-family: var(--font-mono);
        }

        body {
            background-color: var(--bg-base);
            color: var(--text-main);
            min-height: 100vh;
            display: flex;
            flex-direction: column;
            overflow-x: hidden;
            background-image: 
                radial-gradient(circle at 50% 10%, rgba(0, 229, 255, 0.05), transparent 40%),
                linear-gradient(rgba(0, 229, 255, 0.02) 1px, transparent 1px),
                linear-gradient(90deg, rgba(0, 229, 255, 0.02) 1px, transparent 1px);
            background-size: 100% 100%, 32px 32px, 32px 32px;
        }

        /* HEADER HUD */
        header {
            padding: 14px 24px;
            background: rgba(6, 9, 14, 0.95);
            border-bottom: 1px solid var(--border-card);
            display: flex;
            justify-content: space-between;
            align-items: center;
            position: sticky;
            top: 0;
            z-index: 100;
            backdrop-filter: blur(8px);
        }

        .hud-title-wrap {
            display: flex;
            align-items: center;
            gap: 12px;
        }

        .pulse-indicator {
            width: 10px;
            height: 10px;
            border-radius: 50%;
            background: var(--accent-cyan);
            box-shadow: 0 0 10px var(--accent-cyan);
            animation: pulse 1.8s infinite;
        }

        @keyframes pulse {
            0% { transform: scale(0.95); opacity: 0.7; }
            50% { transform: scale(1.3); opacity: 1; }
            100% { transform: scale(0.95); opacity: 0.7; }
        }

        .hud-title {
            font-size: 14px;
            font-weight: 900;
            letter-spacing: 2px;
            color: var(--accent-cyan);
            text-transform: uppercase;
        }

        .hud-subtitle {
            font-size: 10px;
            color: var(--text-dim);
            letter-spacing: 1px;
        }

        /* SEARCH & TARGET BAR */
        .controls-bar {
            display: flex;
            gap: 12px;
            align-items: center;
        }

        .search-input {
            background: #090e17;
            border: 1px solid var(--border-card);
            color: var(--text-main);
            padding: 6px 14px;
            font-size: 11px;
            border-radius: 4px;
            outline: none;
            width: 200px;
            transition: all 0.2s ease;
        }

        .search-input:focus {
            border-color: var(--accent-cyan);
            box-shadow: 0 0 8px rgba(0, 229, 255, 0.3);
            width: 250px;
        }

        .btn-action {
            background: rgba(0, 229, 255, 0.1);
            border: 1px solid var(--accent-cyan);
            color: var(--accent-cyan);
            padding: 6px 14px;
            font-size: 10px;
            font-weight: bold;
            border-radius: 4px;
            cursor: pointer;
            text-transform: uppercase;
            letter-spacing: 1px;
            transition: all 0.2s ease;
        }

        .btn-action:hover {
            background: var(--accent-cyan);
            color: #000;
        }

        /* DRILL-DOWN LEVEL TABS */
        .drill-tabs {
            display: flex;
            background: rgba(13, 20, 31, 0.6);
            border: 1px solid var(--border-card);
            border-radius: 4px;
            overflow: hidden;
        }

        .drill-btn {
            background: transparent;
            border: none;
            color: var(--text-dim);
            padding: 5px 12px;
            font-size: 9px;
            cursor: pointer;
            letter-spacing: 1px;
            font-weight: bold;
        }

        .drill-btn.active {
            background: rgba(0, 229, 255, 0.2);
            color: var(--accent-cyan);
        }

        /* CONTEXT BANNER (STATUS & INTEGRITY) */
        .status-strip {
            display: flex;
            justify-content: space-between;
            align-items: center;
            padding: 8px 24px;
            background: rgba(9, 14, 23, 0.7);
            border-bottom: 1px solid rgba(27, 42, 65, 0.5);
            font-size: 10px;
        }

        .status-badge {
            display: inline-flex;
            align-items: center;
            gap: 6px;
            padding: 2px 8px;
            border-radius: 3px;
            font-weight: bold;
            letter-spacing: 0.5px;
        }

        .badge-rural {
            background: rgba(0, 230, 118, 0.15);
            color: var(--accent-emerald);
            border: 1px solid var(--accent-emerald);
        }

        .badge-urban {
            background: rgba(0, 229, 255, 0.15);
            color: var(--accent-cyan);
            border: 1px solid var(--accent-cyan);
        }

        /* MAIN CONTENT AREA */
        main {
            padding: 20px 24px;
            flex: 1;
            display: flex;
            flex-direction: column;
            gap: 20px;
        }

        /* ADAPTIVE CONTAINER */
        #viewport-container {
            width: 100%;
            transition: all 0.4s ease;
        }

        /* ============================================================
           DORF-MODUS: 360° PERIMETER-RADAR DESIGN
           ============================================================ */
        .mode-village-radar {
            display: grid;
            grid-template-columns: 480px 1fr;
            gap: 24px;
            align-items: start;
        }

        .radar-box {
            background: var(--bg-card);
            border: 1px solid rgba(0, 230, 118, 0.3);
            border-radius: 8px;
            padding: 18px;
            display: flex;
            flex-direction: column;
            align-items: center;
            position: relative;
            box-shadow: 0 0 20px rgba(0, 230, 118, 0.08);
        }

        .radar-header {
            width: 100%;
            display: flex;
            justify-content: space-between;
            margin-bottom: 12px;
            font-size: 10px;
            color: var(--accent-emerald);
            font-weight: bold;
            letter-spacing: 1px;
        }

        .radar-canvas-wrap {
            position: relative;
            width: 420px;
            height: 420px;
            border-radius: 50%;
            background: radial-gradient(circle, rgba(0, 230, 118, 0.05) 0%, rgba(6, 9, 14, 0.95) 75%);
            border: 1px solid rgba(0, 230, 118, 0.4);
            box-shadow: inset 0 0 30px rgba(0, 230, 118, 0.1);
            overflow: hidden;
        }

        .radar-ring {
            position: absolute;
            top: 50%;
            left: 50%;
            transform: translate(-50%, -50%);
            border-radius: 50%;
            border: 1px dashed rgba(0, 230, 118, 0.25);
            pointer-events: none;
        }

        .ring-1 { width: 100px; height: 100px; }
        .ring-2 { width: 200px; height: 200px; }
        .ring-3 { width: 300px; height: 300px; }
        .ring-4 { width: 400px; height: 400px; }

        .radar-axis-h {
            position: absolute;
            top: 50%;
            left: 0;
            width: 100%;
            height: 1px;
            background: rgba(0, 230, 118, 0.2);
        }

        .radar-axis-v {
            position: absolute;
            top: 0;
            left: 50%;
            width: 1px;
            height: 100%;
            background: rgba(0, 230, 118, 0.2);
        }

        .radar-sweep {
            position: absolute;
            top: 50%;
            left: 50%;
            width: 210px;
            height: 210px;
            transform-origin: top left;
            background: linear-gradient(45deg, rgba(0, 230, 118, 0.35) 0%, transparent 60%);
            border-right: 2px solid var(--accent-emerald);
            animation: sweep 4s linear infinite;
            pointer-events: none;
        }

        @keyframes sweep {
            0% { transform: rotate(0deg); }
            100% { transform: rotate(360deg); }
        }

        .radar-pin {
            position: absolute;
            width: 10px;
            height: 10px;
            border-radius: 50%;
            transform: translate(-50%, -50%);
            cursor: pointer;
            transition: all 0.2s ease;
        }

        .pin-anomaly {
            background: var(--accent-red);
            box-shadow: 0 0 12px var(--accent-red);
            animation: pulse-pin 1.2s infinite;
        }

        .pin-routine {
            background: var(--accent-emerald);
            box-shadow: 0 0 8px var(--accent-emerald);
        }

        @keyframes pulse-pin {
            0% { transform: translate(-50%, -50%) scale(1); }
            50% { transform: translate(-50%, -50%) scale(1.6); }
            100% { transform: translate(-50%, -50%) scale(1); }
        }

        /* ============================================================
           STADT-MODUS: HIGH-DENSITY MULTI-GRID DASHBOARD
           ============================================================ */
        .mode-city-multigrid {
            display: grid;
            grid-template-columns: repeat(auto-fit, minmax(340px, 1fr));
            gap: 16px;
        }

        /* MODULARE KACHELN MIT AUTO-COLLAPSE */
        .widget-card {
            background: var(--bg-card);
            border: 1px solid var(--border-card);
            border-radius: 6px;
            padding: 14px;
            display: flex;
            flex-direction: column;
            gap: 10px;
            transition: opacity 0.3s ease, max-height 0.3s ease, padding 0.3s ease, margin 0.3s ease;
            max-height: 800px;
            opacity: 1;
            overflow: hidden;
        }

        /* AUTO-COLLAPSE: WENN KEINE DATEN VORHANDEN SIND -> VOLLSTÄNDIGES AUSBLENDEN */
        .widget-card.collapsed {
            display: none !important;
            max-height: 0 !important;
            opacity: 0 !important;
            padding: 0 !important;
            margin: 0 !important;
            border: none !important;
        }

        .widget-header {
            display: flex;
            justify-content: space-between;
            align-items: center;
            border-bottom: 1px solid rgba(27, 42, 65, 0.8);
            padding-bottom: 8px;
        }

        .widget-title {
            font-size: 11px;
            font-weight: bold;
            color: var(--accent-cyan);
            letter-spacing: 1px;
        }

        .widget-badge {
            font-size: 9px;
            padding: 2px 6px;
            border-radius: 3px;
            background: rgba(0, 229, 255, 0.1);
            color: var(--accent-cyan);
        }

        .feed-list {
            display: flex;
            flex-direction: column;
            gap: 8px;
            max-height: 280px;
            overflow-y: auto;
        }

        .feed-item {
            background: rgba(6, 9, 14, 0.6);
            border-left: 3px solid var(--accent-cyan);
            padding: 8px 10px;
            border-radius: 0 4px 4px 0;
            display: flex;
            flex-direction: column;
            gap: 4px;
        }

        .feed-item.sev-CRITICAL {
            border-left-color: var(--accent-red);
            background: rgba(255, 23, 68, 0.08);
        }

        .feed-item.sev-ADVISORY {
            border-left-color: var(--accent-amber);
            background: rgba(255, 171, 0, 0.05);
        }

        .feed-title {
            font-size: 11px;
            font-weight: bold;
            color: var(--text-main);
        }

        .feed-meta {
            font-size: 9px;
            color: var(--text-dim);
            display: flex;
            justify-content: space-between;
        }

        .feed-desc {
            font-size: 10px;
            color: #94a3b8;
            line-height: 1.3;
        }

        /* METRIK-PILLS */
        .metrics-grid {
            display: grid;
            grid-template-columns: repeat(2, 1fr);
            gap: 8px;
        }

        .metric-pill {
            background: rgba(6, 9, 14, 0.7);
            border: 1px solid var(--border-card);
            border-radius: 4px;
            padding: 8px;
            display: flex;
            flex-direction: column;
        }

        .metric-val {
            font-size: 16px;
            font-weight: 900;
            color: var(--accent-cyan);
        }

        .metric-lbl {
            font-size: 9px;
            color: var(--text-dim);
            text-transform: uppercase;
        }

        /* FOOTER */
        footer {
            padding: 10px 24px;
            background: rgba(6, 9, 14, 0.95);
            border-top: 1px solid var(--border-card);
            display: flex;
            justify-content: space-between;
            font-size: 9px;
            color: var(--text-dim);
        }
    </style>
</head>
<body>

    <header>
        <div class="hud-title-wrap">
            <div class="pulse-indicator"></div>
            <div>
                <div class="hud-title">SYSTEM ECHSE // OSINT NEXUS v2.4</div>
                <div class="hud-subtitle">Militärisches Lagezentrum & Asynchroner Telemetrie-Mesh</div>
            </div>
        </div>

        <div class="controls-bar">
            <input type="text" id="target-search-input" class="search-input" placeholder="Zielort (z.B. Obernzell / Berlin)..." value="Obernzell">
            <button class="btn-action" onclick="executeTargetSearch()">Erfassen</button>
            <div class="drill-tabs">
                <button class="drill-btn" onclick="setDrillDown('MACRO_REGION', this)">MAKRO</button>
                <button class="drill-btn" onclick="setDrillDown('MESO_DISTRICT', this)">MESO</button>
                <button class="drill-btn active" onclick="setDrillDown('MICRO_LOCAL', this)">MIKRO</button>
            </div>
        </div>
    </header>

    <div class="status-strip">
        <div style="display: flex; gap: 16px; align-items: center;">
            <span id="target-display-name" style="font-weight: bold; color: var(--text-main);">OBERBURGDORF // D-94130</span>
            <span id="demographic-badge" class="status-badge badge-rural">DORF-KONTEXT (MIKRO-RADAR)</span>
            <span id="coord-display" style="color: var(--text-dim);">48.5550° N, 13.6420° E | UTC-SYNC: AKTIV</span>
        </div>
        <div style="display: flex; gap: 16px; align-items: center;">
            <span>ANTI-HALLUZINATIONS-FILTER: <strong style="color: var(--accent-emerald);">100% VERIFIZIERT</strong></span>
            <span id="snr-metric">SNR: 98.4% (0 REJECTED)</span>
            <span id="utc-clock">00:00:00 UTC</span>
        </div>
    </div>

    <main>
        <div id="viewport-container" class="mode-village-radar">
            
            <!-- RADAR SECTION (DORF-KONTEXT) -->
            <div id="radar-container" class="radar-box">
                <div class="radar-header">
                    <span>360° MIKRO-ANOMALIE-RADAR (RURAL PERIMETER)</span>
                    <span id="radar-radius-label">RADIUS: 10 KM</span>
                </div>
                <div class="radar-canvas-wrap">
                    <div class="radar-ring ring-1"></div>
                    <div class="radar-ring ring-2"></div>
                    <div class="radar-ring ring-3"></div>
                    <div class="radar-ring ring-4"></div>
                    <div class="radar-axis-h"></div>
                    <div class="radar-axis-v"></div>
                    <div class="radar-sweep"></div>
                    <div id="radar-pins-layer">
                        <!-- Dynamische Pins werden per JS geplottet -->
                    </div>
                </div>
                <div style="margin-top: 12px; font-size: 9px; color: var(--text-dim); display: flex; gap: 14px;">
                    <span><span style="color: var(--accent-red);">●</span> KRITISCHE ANOMALIE</span>
                    <span><span style="color: var(--accent-emerald);">●</span> ROUTINE-SENSORIK</span>
                    <span><span style="color: var(--accent-cyan);">●</span> BUNDESSTRASSE / PEcoordinates</span>
                </div>
            </div>

            <!-- MODULARE WIDGETS (AUTO-COLLAPSING GRID) -->
            <div id="widgets-stream-container" style="display: flex; flex-direction: column; gap: 16px;">
                
                <!-- WIDGET 1: ATMOSPHÄRISCHE TELEMETRIE (OPEN-METEO) -->
                <div id="widget-meteo" class="widget-card">
                    <div class="widget-header">
                        <span class="widget-title">ATMOSPHÄRISCHE TELEMETRIE & SENSORIK</span>
                        <span class="widget-badge" style="color: var(--accent-cyan);">OPEN-METEO UTC</span>
                    </div>
                    <div class="metrics-grid">
                        <div class="metric-pill">
                            <span id="m-temp" class="metric-val">--</span>
                            <span class="metric-lbl">Temperatur (2m)</span>
                        </div>
                        <div class="metric-pill">
                            <span id="m-wind" class="metric-val">--</span>
                            <span class="metric-lbl">Wind / Spitzenböen</span>
                        </div>
                        <div class="metric-pill">
                            <span id="m-precip" class="metric-val">--</span>
                            <span class="metric-lbl">Niederschlag</span>
                        </div>
                        <div class="metric-pill">
                            <span id="m-press" class="metric-val">--</span>
                            <span class="metric-lbl">Bodendruck (QNH)</span>
                        </div>
                    </div>
                    <div id="meteo-summary" class="feed-desc" style="margin-top: 4px;">Sensoren werden synchronisiert...</div>
                </div>

                <!-- WIDGET 2: POLIZEI & EINSATZKRÄFTE (BOS) -->
                <div id="widget-police" class="widget-card">
                    <div class="widget-header">
                        <span class="widget-title">BOS / POLIZEI- & RETTUNGSLEITSTELLE</span>
                        <span class="widget-badge" style="color: var(--accent-emerald);">LOKALE SICHERHEIT</span>
                    </div>
                    <div id="police-feed-list" class="feed-list">
                        <!-- Dynamische Einträge -->
                    </div>
                </div>

                <!-- WIDGET 3: KRITIS INFRASTRUKTUR (ENERGIE & WASSER) -->
                <div id="widget-kritis" class="widget-card">
                    <div class="widget-header">
                        <span class="widget-title">KRITIS ENERGIE- & VERSORGUNGSNETZ</span>
                        <span class="widget-badge" style="color: var(--accent-amber);">SENSORTELEMETRIE</span>
                    </div>
                    <div id="kritis-feed-list" class="feed-list">
                        <!-- Dynamische Einträge -->
                    </div>
                </div>

                <!-- WIDGET 4: ÖPNV & VERKEHR (NUR STADT // IM DORF AUTO-COLLAPSED) -->
                <div id="widget-transit" class="widget-card collapsed">
                    <div class="widget-header">
                        <span class="widget-title">URBAN TRANSIT & VERKEHRSFLUSS</span>
                        <span class="widget-badge" style="color: var(--accent-cyan);">ECHTZEIT-STAUACHSEN</span>
                    </div>
                    <div id="transit-feed-list" class="feed-list">
                        <!-- Dynamische Einträge -->
                    </div>
                </div>

                <!-- WIDGET 5: REGIONALE NEWS & SOCIAL FEEDS (NUR STADT // IM DORF AUTO-COLLAPSED) -->
                <div id="widget-news" class="widget-card collapsed">
                    <div class="widget-header">
                        <span class="widget-title">VERIFIZIERTE PRESSE- & LAGEBERICHTE</span>
                        <span class="widget-badge" style="color: var(--accent-amber);">MULTI-SOURCE RSS</span>
                    </div>
                    <div id="news-feed-list" class="feed-list">
                        <!-- Dynamische Einträge -->
                    </div>
                </div>

                <!-- WIDGET 6: MIKROLOKALE AGRAR- & FORST-TELEMETRIE (NUR DORF // IN STADT AUTO-COLLAPSED) -->
                <div id="widget-rural-sigint" class="widget-card">
                    <div class="widget-header">
                        <span class="widget-title">MIKROLOKALES AGRAR- & PEGEL-MONITORING</span>
                        <span class="widget-badge" style="color: var(--accent-emerald);">FLUR-TELEMETRIE</span>
                    </div>
                    <div id="rural-feed-list" class="feed-list">
                        <!-- Dynamische Einträge -->
                    </div>
                </div>

            </div>

        </div>
    </main>

    <footer>
        <span>SYSTEM ECHSE // OSINT NEXUS KERN-ENGINE</span>
        <span>STRIKTER ANTI-HALLUZINATIONS-SILENT-PARSER: AKTIV</span>
        <span>ZEITBASIS: UTC NORM (ISO 8601)</span>
    </footer>

    <script>
        let currentTarget = "Obernzell";
        let currentDrillLevel = "MICRO_LOCAL";

        // UTC Live-Uhr
        setInterval(() => {
            const now = new Date();
            const utcString = now.toISOString().substring(11, 19) + " UTC";
            document.getElementById("utc-clock").textContent = utcString;
        }, 1000);

        function setDrillDown(level, btn) {
            currentDrillLevel = level;
            document.querySelectorAll(".drill-btn").forEach(b => b.classList.remove("active"));
            btn.classList.add("active");
            fetchTelemetry();
        }

        function executeTargetSearch() {
            const input = document.getElementById("target-search-input").value.trim();
            if (input) {
                currentTarget = input;
                fetchTelemetry();
            }
        }

        document.getElementById("target-search-input").addEventListener("keypress", (e) => {
            if (e.key === "Enter") executeTargetSearch();
        });

        async function fetchTelemetry() {
            try {
                const resp = await fetch(`/api/telemetry?target=${encodeURIComponent(currentTarget)}&drill=${currentDrillLevel}`);
                if (!resp.ok) return;
                const data = await resp.json();
                renderTelemetry(data);
            } catch (err) {
                console.error("Telemetrie-Abruffehler:", err);
            }
        }

        function renderTelemetry(data) {
            const target = data.target;
            const profile = data.profile;
            const points = data.points || [];
            const anomalies = data.anomalies || [];
            const integrity = data.integrity_stats || {};

            // 1. Header-Aktualisierung
            document.getElementById("target-display-name").textContent = 
                `${target.name.toUpperCase()} // ${target.state.toUpperCase()} (${target.country})`;
            document.getElementById("coord-display").textContent = 
                `${target.coordinates.lat.toFixed(4)}° N, ${target.coordinates.lon.toFixed(4)}° E | POP: ${target.population.toLocaleString()}`;

            // 2. Demografischer Kontext & Fluid Layout Switch
            const isRural = target.context === "VILLAGE_RURAL";
            const badge = document.getElementById("demographic-badge");
            const viewport = document.getElementById("viewport-container");
            const radarContainer = document.getElementById("radar-container");

            if (isRural) {
                badge.className = "status-badge badge-rural";
                badge.textContent = "DORF-KONTEXT (MIKRO-RADAR)";
                viewport.className = "mode-village-radar";
                radarContainer.style.display = "flex";
                renderRadarPins(target.coordinates, points, anomalies);
            } else {
                badge.className = "status-badge badge-urban";
                badge.textContent = "STADT-KONTEXT (MULTI-GRID)";
                viewport.className = "mode-city-multigrid";
                radarContainer.style.display = "none";
            }

            // 3. Anti-Halluzinations-Audit-Anzeige
            document.getElementById("snr-metric").textContent = 
                `SNR: ${integrity.signal_to_noise_ratio_pct || 100}% (${integrity.silently_rejected || 0} REJECTED)`;

            // 4. Modulare Kacheln mit AUTO-COLLAPSE
            renderMeteoWidget(points.filter(p => p.source_api === "METEO_ATMOSPHERIC"));
            renderFeedWidget("widget-police", "police-feed-list", points.filter(p => p.source_api === "POLICE_EMERGENCY"));
            renderFeedWidget("widget-kritis", "kritis-feed-list", points.filter(p => p.source_api === "INFRASTRUCTURE_KRITIS"));
            renderFeedWidget("widget-transit", "transit-feed-list", points.filter(p => p.source_api === "TRAFFIC_TRANSIT"));
            renderFeedWidget("widget-news", "news-feed-list", points.filter(p => p.source_api === "REGIONAL_NEWS"));
            renderFeedWidget("widget-rural-sigint", "rural-feed-list", points.filter(p => p.source_api === "SIGINT_WEBHOOK"));
        }

        function renderMeteoWidget(meteoPoints) {
            const card = document.getElementById("widget-meteo");
            if (!meteoPoints || meteoPoints.length === 0) {
                card.classList.add("collapsed");
                return;
            }
            card.classList.remove("collapsed");

            const pt = meteoPoints[0];
            const m = pt.metrics || {};
            document.getElementById("m-temp").textContent = `${m.temperature_c?.toFixed(1) || '--'} °C`;
            document.getElementById("m-wind").textContent = `${m.wind_speed_kmh?.toFixed(0) || '--'} / ${m.wind_gusts_kmh?.toFixed(0) || '--'} km/h`;
            document.getElementById("m-precip").textContent = `${m.precipitation_mm?.toFixed(1) || '0.0'} mm`;
            document.getElementById("m-press").textContent = `${m.surface_pressure_hpa?.toFixed(0) || '--'} hPa`;
            document.getElementById("meteo-summary").textContent = pt.summary || "";
        }

        function renderFeedWidget(widgetCardId, listId, dataPoints) {
            const card = document.getElementById(widgetCardId);
            const container = document.getElementById(listId);

            // AUTO-COLLAPSE WENN KEINE DATEN VORHANDEN
            if (!dataPoints || dataPoints.length === 0) {
                card.classList.add("collapsed");
                container.innerHTML = "";
                return;
            }

            // Kachel expandieren
            card.classList.remove("collapsed");
            container.innerHTML = "";

            dataPoints.forEach(p => {
                const item = document.createElement("div");
                item.className = `feed-item sev-${p.severity}`;
                item.innerHTML = `
                    <div class="feed-title">${p.title}</div>
                    <div class="feed-desc">${p.summary}</div>
                    <div class="feed-meta">
                        <span>KAT: ${p.category} | ${p.drill_down_level}</span>
                        <span>${p.timestamp_utc.substring(11, 19)} UTC</span>
                    </div>
                `;
                container.appendChild(item);
            });
        }

        function renderRadarPins(centerCoords, points, anomalies) {
            const layer = document.getElementById("radar-pins-layer");
            layer.innerHTML = "";

            const canvasRadiusPx = 210; // Halber Durchmesser 420px
            const maxRadiusKm = 15.0;

            // Anomalien rendern
            anomalies.forEach(a => {
                const pin = createPin(centerCoords, a.coordinates, canvasRadiusPx, maxRadiusKm, "pin-anomaly", a.title);
                if (pin) layer.appendChild(pin);
            });

            // Routinedatenpunkte rendern
            points.forEach(p => {
                const pin = createPin(centerCoords, p.coordinates, canvasRadiusPx, maxRadiusKm, "pin-routine", p.title);
                if (pin) layer.appendChild(pin);
            });
        }

        function createPin(center, target, canvasRadiusPx, maxRadiusKm, cssClass, title) {
            const dLat = (target.lat - center.lat) * 111.0;
            const dLon = (target.lon - center.lon) * 111.0 * Math.cos(center.lat * Math.PI / 180.0);
            const distKm = Math.sqrt(dLat * dLat + dLon * dLon);

            if (distKm > maxRadiusKm) return null;

            const scale = canvasRadiusPx / maxRadiusKm;
            const xPx = canvasRadiusPx + (dLon * scale);
            const yPx = canvasRadiusPx - (dLat * scale);

            const div = document.createElement("div");
            div.className = `radar-pin ${cssClass}`;
            div.style.left = `${xPx}px`;
            div.style.top = `${yPx}px`;
            div.title = title;
            return div;
        }

        // Initiale Abfrage starten
        fetchTelemetry();
        // Regelmäßiges 10s Polling für Zeitsynchronität
        setInterval(fetchTelemetry, 10000);
    </script>
</body>
</html>
"""


class ThreadedHTTPServer(ThreadingMixIn, HTTPServer):
    """
    Multithreaded HTTP Server für gleichzeitige Anfragen.
    """
    daemon_threads = True


class EchseRequestHandler(BaseHTTPRequestHandler):
    """
    Verarbeitet Web-Dashboard- und API-Anfragen für SYSTEM ECHSE.
    """

    aggregator: Optional[AsyncApiMeshAggregator] = None
    cache: Optional[TimeSyncCache] = None
    parser: Optional[SilentParser] = None
    router: Optional[DemographicRouter] = None

    def log_message(self, format, *args):
        # Ruhiges Logging zur Vermeidung von Konsolen-Rauschen
        return

    def do_GET(self):
        parsed = urllib.parse.urlparse(self.path)
        path = parsed.path
        query = urllib.parse.parse_qs(parsed.query)

        if path == "/" or path == "/index.html":
            self._respond_html(HTML_FLUID_DASHBOARD)
            return

        elif path == "/api/telemetry":
            target_name = query.get("target", ["Obernzell"])[0]
            drill_str = query.get("drill", ["MICRO_LOCAL"])[0]
            try:
                drill_level = DrillDownLevel(drill_str)
            except ValueError:
                drill_level = DrillDownLevel.MICRO_LOCAL

            # Asynchron im Event-Loop ausführen
            loop = asyncio.new_event_loop()
            asyncio.set_event_loop(loop)
            try:
                payload = loop.run_until_complete(self._handle_telemetry_request(target_name, drill_level))
                self._respond_json(payload)
            finally:
                loop.close()
            return

        elif path == "/api/integrity":
            metrics = self.parser.get_integrity_metrics() if self.parser else {}
            self._respond_json(metrics)
            return

        else:
            self.send_response(404)
            self.end_headers()

    async def _handle_telemetry_request(self, target_name: str, drill_level: DrillDownLevel) -> Dict[str, Any]:
        """
        Löst den Ort auf, stößt das asynchrone API-Mesh an und filtert die Punkte.
        """
        assert self.aggregator is not None
        assert self.cache is not None
        assert self.parser is not None

        # 1. Zielort über Geocoding und Demografie-Klassifikation auflösen
        target = await self.aggregator.resolve_target_location(target_name)
        if not target:
            target = self.router.classify_location(target_name, 2500)

        # 2. Asynchrones API-Mesh pollen
        mesh_summary = await self.aggregator.poll_full_mesh(target)

        # 3. Synchronisierte Datenpunkte aus dem Cache abrufen
        verified_pts = await self.cache.get_points(drill_level=drill_level)
        # Wenn im Micro-Level zu wenige Punkte vorhanden sind, alle aktuellen Punkte einbeziehen
        if len(verified_pts) < 2:
            verified_pts = await self.cache.get_points()

        anomalies = await self.cache.get_active_anomalies()

        return {
            "target": target.to_dict(),
            "profile": mesh_summary["profile"],
            "points": [p.to_dict() for p in verified_pts],
            "anomalies": [a.to_dict() for a in anomalies],
            "integrity_stats": self.parser.get_integrity_metrics(),
            "timestamp_utc": datetime.now(timezone.utc).isoformat()
        }

    def _respond_html(self, html_content: str):
        encoded = html_content.encode("utf-8")
        self.send_response(200)
        self.send_header("Content-Type", "text/html; charset=utf-8")
        self.send_header("Content-Length", str(len(encoded)))
        self.end_headers()
        self.wfile.write(encoded)

    def _respond_json(self, data: Dict[str, Any]):
        encoded = json.dumps(data, indent=2, ensure_ascii=False).encode("utf-8")
        self.send_response(200)
        self.send_header("Content-Type", "application/json; charset=utf-8")
        self.send_header("Access-Control-Allow-Origin", "*")
        self.send_header("Content-Length", str(len(encoded)))
        self.end_headers()
        self.wfile.write(encoded)


def start_dashboard_server(
    aggregator: AsyncApiMeshAggregator,
    cache: TimeSyncCache,
    parser: SilentParser,
    router: DemographicRouter,
    host: str = "127.0.0.1",
    port: int = 8080
) -> HTTPServer:
    """
    Initialisiert und startet den Dashboard-Server.
    """
    EchseRequestHandler.aggregator = aggregator
    EchseRequestHandler.cache = cache
    EchseRequestHandler.parser = parser
    EchseRequestHandler.router = router

    server = ThreadedHTTPServer((host, port), EchseRequestHandler)
    logger.info(f"SYSTEM ECHSE Dashboard gestartet unter http://{host}:{port}")
    return server

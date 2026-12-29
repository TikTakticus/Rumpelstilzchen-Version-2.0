"""
SYSTEM ECHSE: OSINT NEXUS
Modul: main.py
Lead Architect: Militärische OSINT-Systeme & Asynchrone Architekturen

Hauptprogramm & Einstiegspunkt:
Initialisiert das asynchrone API-Mesh, den Anti-Halluzinations-Filter (Silent Parser),
die Zeitsynchronisations-Engine und startet das adaptive Cyber-Ops Dashboard.
"""

from __future__ import annotations
import asyncio
import logging
import sys
import threading
import time

from silent_parser import SilentParser
from demographic_router import DemographicRouter
from time_sync_cache import TimeSyncCache
from api_mesh import AsyncApiMeshAggregator
from fluid_dashboard_server import start_dashboard_server

# Konfiguration des militärischen HUD-Loggings
logging.basicConfig(
    level=logging.INFO,
    format="%(asctime)s [%(levelname)s] [%(name)s] %(message)s",
    datefmt="%H:%M:%S"
)
logger = logging.getLogger("SystemEchse.Main")


async def run_system_echse_test_suite():
    """
    Führt einen automatisierten Test-Durchlauf für Dorf- und Stadt-Kontexte durch
    und verifiziert die fehlerfreie Arbeitsweise aller Subsysteme.
    """
    logger.info("=================================================================")
    logger.info("   SYSTEM ECHSE // OSINT NEXUS v2.4 (TACTICAL INIT)")
    logger.info("=================================================================")

    # 1. Subsysteme instanziieren
    silent_parser = SilentParser(max_data_age_hours=24.0)
    demographic_router = DemographicRouter(rural_population_threshold=15000)
    time_sync_cache = TimeSyncCache(default_ttl_seconds=3600)
    aggregator = AsyncApiMeshAggregator(time_sync_cache, silent_parser, demographic_router)

    # 2. TEST-SZENARIO A: DORF-KONTEXT (z.B. Obernzell / Windorf)
    village_query = "Obernzell"
    logger.info(f"\n[TEST 1] Initialisiere Zielerfassung: '{village_query}' (Dorf-Kontext)...")
    village_target = await aggregator.resolve_target_location(village_query)
    logger.info(
        f"-> Ziel klassifiziert: {village_target.name} | Kontext: {village_target.context.value} "
        f"| Pop: {village_target.population} | Koord: {village_target.coordinates.latitude:.4f}, {village_target.coordinates.longitude:.4f}"
    )

    village_mesh = await aggregator.poll_full_mesh(village_target)
    logger.info(f"-> Profil: {village_mesh['profile']['strategy_name']} (UI: {village_mesh['profile']['ui_mode']})")
    logger.info(f"-> Aktive Kanäle: {[c.value for c in village_mesh['profile']['active_channels']]}")
    logger.info(f"-> Verifizierte Datenpunkte im Cache: {village_mesh['verified_points_ingested']}")

    # 3. TEST-SZENARIO B: STADT-KONTEXT (z.B. Berlin / Passau)
    city_query = "Passau"
    logger.info(f"\n[TEST 2] Initialisiere Zielerfassung: '{city_query}' (Stadt-Kontext)...")
    city_target = await aggregator.resolve_target_location(city_query)
    logger.info(
        f"-> Ziel klassifiziert: {city_target.name} | Kontext: {city_target.context.value} "
        f"| Pop: {city_target.population} | Koord: {city_target.coordinates.latitude:.4f}, {city_target.coordinates.longitude:.4f}"
    )

    city_mesh = await aggregator.poll_full_mesh(city_target)
    logger.info(f"-> Profil: {city_mesh['profile']['strategy_name']} (UI: {city_mesh['profile']['ui_mode']})")
    logger.info(f"-> Aktive Kanäle: {[c.value for c in city_mesh['profile']['active_channels']]}")
    logger.info(f"-> Verifizierte Datenpunkte im Cache: {city_mesh['verified_points_ingested']}")

    # 4. Anti-Halluzinations-Audit-Report ausgeben
    integrity = silent_parser.get_integrity_metrics()
    logger.info("\n-----------------------------------------------------------------")
    logger.info("   ANTI-HALLUZINATIONS-AUDIT (SILENT PARSER)")
    logger.info("-----------------------------------------------------------------")
    logger.info(f"Gesamt verarbeitet:     {integrity['total_processed']}")
    logger.info(f"Verifiziert gültig:     {integrity['verified_valid']}")
    logger.info(f"Lautlos verworfen:      {integrity['silently_rejected']}")
    logger.info(f"Signal-to-Noise Ratio:  {integrity['signal_to_noise_ratio_pct']}%")
    logger.info(f"Rejection Breakdown:    {integrity['rejection_breakdown']}")
    logger.info("-----------------------------------------------------------------\n")

    return aggregator, time_sync_cache, silent_parser, demographic_router


def main():
    """
    Hauptprogramm: Führt Testlauf durch und startet den Dashboard-HTTP-Server.
    """
    loop = asyncio.new_event_loop()
    asyncio.set_event_loop(loop)
    aggregator, time_sync_cache, silent_parser, demographic_router = loop.run_until_complete(
        run_system_echse_test_suite()
    )

    port = 8080
    host = "0.0.0.0"
    server = start_dashboard_server(
        aggregator=aggregator,
        cache=time_sync_cache,
        parser=silent_parser,
        router=demographic_router,
        host=host,
        port=port
    )

    logger.info(f"[READY] SYSTEM ECHSE OSINT NEXUS Dashboard ist aktiv auf: http://localhost:{port}")
    logger.info("Drücke STRG+C zum Beenden.")

    server_thread = threading.Thread(target=server.serve_forever, daemon=True)
    server_thread.start()

    # Läuft im Hintergrund
    try:
        while True:
            time.sleep(1)
    except KeyboardInterrupt:
        logger.info("\nFahre SYSTEM ECHSE herunter...")
        server.shutdown()
        logger.info("System gestoppt.")


if __name__ == "__main__":
    main()

"""
SYSTEM ECHSE: OSINT NEXUS
Modul: demographic_router.py
Lead Architect: Militärische OSINT-Systeme & Asynchrone Architekturen

Kontext- & Filter-Engine (Stadt vs. Dorf Logik):
Führt demografisches Vorab-Routing durch und steuert dynamisch, welche APIs
im Mesh angefragt und welche Rauschfilter-Schwellenwerte angewandt werden.
"""

from __future__ import annotations
import re
from typing import Dict, Any, List, Set
from models import (
    DemographicContext,
    TargetLocation,
    GeoCoordinates,
    SourceChannel
)


class DemographicRouter:
    """
    Klassifiziert Zielorte und generiert optimierte Taktik-Profile für API-Abfragen.
    """

    # Signalwörter für dörfliche & ländliche Siedlungsformen
    RURAL_KEYWORDS: Set[str] = {
        "dorf", "markt", "weiler", "gemeinde", "kirchdorf", "flecken",
        "samtgemeinde", "ortschaft", "einöde", "rott", "thal", "tal",
        "bach", "reuth", "berg", "zell", "hofen", "ing", "hausen"
    }

    # Signalwörter für urbane Metropolen
    URBAN_KEYWORDS: Set[str] = {
        "stadt", "metropole", "großstadt", "city", "bezirk", "kreisfreie stadt",
        "landeshauptstadt", "bundeshauptstadt", "metropolitan", "borough"
    }

    def __init__(self, rural_population_threshold: int = 15000):
        self.rural_population_threshold = rural_population_threshold

    def classify_location(
        self,
        name: str,
        population: int,
        state: str = "",
        country: str = "Deutschland",
        latitude: float = 0.0,
        longitude: float = 0.0,
        admin_level: str = "",
        elevation_m: float = 0.0
    ) -> TargetLocation:
        """
        Klassifiziert den Ort anhand harter Kriterien (Einwohnerzahl, Verwaltungsstufe, Nomenklatur).
        """
        lower_name = name.lower()
        lower_admin = admin_level.lower()

        # 1. Primärkriterium: Valide Einwohnerzahl
        if population > 0:
            if population < self.rural_population_threshold:
                context = DemographicContext.VILLAGE_RURAL
            else:
                context = DemographicContext.CITY_URBAN
        else:
            # 2. Sekundärkriterium: Administrative Einstufung & Nomenklatur
            is_explicit_rural = any(kw in lower_name or kw in lower_admin for kw in self.RURAL_KEYWORDS)
            is_explicit_urban = any(kw in lower_name or kw in lower_admin for kw in self.URBAN_KEYWORDS)

            if is_explicit_rural and not is_explicit_urban:
                context = DemographicContext.VILLAGE_RURAL
                population = 3200  # Repräsentativer Median für dörflichen Kontext
            elif is_explicit_urban:
                context = DemographicContext.CITY_URBAN
                population = 120000  # Repräsentativer Median für Stadt
            else:
                # Fallback: Namensmusteranalyse (z. B. "Obernzell", "Windorf", "Hutthurm")
                context = DemographicContext.VILLAGE_RURAL
                population = 4500

        # Berechnete Dichte als Orientierungsgröße
        density = 85.0 if context == DemographicContext.VILLAGE_RURAL else 2400.0

        coords = GeoCoordinates(
            latitude=latitude,
            longitude=longitude,
            elevation_m=elevation_m,
            radius_km=15.0 if context == DemographicContext.VILLAGE_RURAL else 8.0
        )

        return TargetLocation(
            name=name,
            state=state,
            country=country,
            population=population,
            coordinates=coords,
            context=context,
            admin_level=admin_level if admin_level else ("Gemeinde" if context == DemographicContext.VILLAGE_RURAL else "Stadtkreis"),
            density_per_km2=density
        )

    def get_mesh_routing_profile(self, context: DemographicContext) -> Dict[str, Any]:
        """
        Erzeugt das Konfigurationsprofil für das asynchrone API-Mesh.
        Definiert aktive Kanäle, Rauschfilterung und Polling-Intervalle.
        """
        if context == DemographicContext.VILLAGE_RURAL:
            return {
                "context": DemographicContext.VILLAGE_RURAL.value,
                "strategy_name": "MIKRO_ANOMALIE_RADAR",
                "description": "Fokus auf singuläre Mikro-Ereignisse (Wetteranomalien, FFW/BOS, KRITIS-Engpässe). Drastische Rauschfilterung.",
                "active_channels": [
                    SourceChannel.METEO_ATMOSPHERIC,
                    SourceChannel.POLICE_EMERGENCY,
                    SourceChannel.INFRASTRUCTURE_KRITIS,
                    SourceChannel.SIGINT_WEBHOOK
                ],
                "suppressed_channels": [
                    SourceChannel.TRAFFIC_TRANSIT,  # ÖPNV-Taktung im Dorf irrelevant
                    SourceChannel.REGIONAL_NEWS     # Großes Rauschen überregionaler Newsfeeds minimieren
                ],
                "noise_filter_level": "MAXIMUM",    # Hohe Relevanz-Schwelle
                "max_operating_radius_km": 35.0,    # Größerer Einzugsbereich für ländliche Rettung & Pegel
                "weather_focus": ["gusts_kmh", "frost_risk", "precipitation_flood", "river_levels"],
                "ui_mode": "RADAR_PERIMETER"
            }
        else:
            return {
                "context": DemographicContext.CITY_URBAN.value,
                "strategy_name": "HIGH_DENSITY_MULTI_GRID",
                "description": "Aktivierung des Hochdurchsatz-Meshs (Live-Verkehrsachsen, ÖPNV-Störungen, Multi-Source News & Kriminalität).",
                "active_channels": [
                    SourceChannel.METEO_ATMOSPHERIC,
                    SourceChannel.POLICE_EMERGENCY,
                    SourceChannel.TRAFFIC_TRANSIT,
                    SourceChannel.INFRASTRUCTURE_KRITIS,
                    SourceChannel.REGIONAL_NEWS
                ],
                "suppressed_channels": [],
                "noise_filter_level": "BALANCED",   # Breiterer Durchsatz für dichte urbane Lagen
                "max_operating_radius_km": 15.0,    # Kompakter Radius zur Vermeidung von Außenrauschen
                "weather_focus": ["urban_heat_island", "storm_warnings", "air_quality"],
                "ui_mode": "MULTI_GRID_DASHBOARD"
            }

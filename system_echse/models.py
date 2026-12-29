"""
SYSTEM ECHSE: OSINT NEXUS
Modul: models.py
Lead Architect: Militärische OSINT-Systeme & Asynchrone Architekturen

Definiert sämtliche Datenstrukturen, Enums und Validierungsmodelle für
strenge Typensicherheit, UTC-Zeitsynchronisation und demografische Klassifikation.
"""

from __future__ import annotations
import enum
from dataclasses import dataclass, field
from datetime import datetime, timezone
from typing import Dict, Any, List, Optional


class DemographicContext(str, enum.Enum):
    """
    Klassifikation des Zielgebiets zur Steuerung des API-Meshes und der Filter-Schwellen.
    """
    VILLAGE_RURAL = "VILLAGE_RURAL"  # Dorf / Markt / Weiler (< 15.000 Einw., geringe Siedlungsdichte)
    CITY_URBAN = "CITY_URBAN"        # Stadt / Metropole (>= 15.000 Einw., High-Density)


class DrillDownLevel(str, enum.Enum):
    """
    Räumliche Auflösungsebene für hierarchische Analysen.
    """
    MACRO_REGION = "MACRO_REGION"    # Landkreis / Bundesland / Region
    MESO_DISTRICT = "MESO_DISTRICT"  # Stadtbezirk / Gemeindegebiet
    MICRO_LOCAL = "MICRO_LOCAL"      # Quartier / Straßenzug / GPS-Radius (500m - 2000m)


class SeverityLevel(str, enum.Enum):
    """
    Taktische Einstufung der Dringlichkeit eines Datenpunktes.
    """
    INFO = "INFO"                    # Routine-Telemetrie (z. B. Normalpegel, regulärer Verkehr)
    ADVISORY = "ADVISORY"            # Erhöhte Wachsamkeit (Wetterwarnung, Baustelle)
    ELEVATED = "ELEVATED"            # Relevante Störung (Feuerwehreinsatz, Straßenblockade)
    CRITICAL = "CRITICAL"            # Akute Gefahrenlage (Großbrand, SEK-Lage, Evakuierung)
    EXTREME = "EXTREME"              # Katastrophenfall (Jahrhunderthochwasser, Stromausfall KRITIS)


class SourceChannel(str, enum.Enum):
    """
    Kanal-Kennung der angebundenen Primär-APIs.
    """
    METEO_ATMOSPHERIC = "METEO_ATMOSPHERIC"        # Open-Meteo Telemetrie & Unwetter
    POLICE_EMERGENCY = "POLICE_EMERGENCY"          # BOS / Polizei / Rettungsleitstellen-Feeds
    TRAFFIC_TRANSIT = "TRAFFIC_TRANSIT"            # ÖPNV / Straßennetz-Sensorik
    INFRASTRUCTURE_KRITIS = "INFRASTRUCTURE_KRITIS" # Strom, Wasser, Telekommunikation
    SIGINT_WEBHOOK = "SIGINT_WEBHOOK"              # Regionale Webhooks / Frequenzbänder
    REGIONAL_NEWS = "REGIONAL_NEWS"                # Lokale Presse & geprüfte Behörden-RSS


@dataclass(frozen=True)
class GeoCoordinates:
    """
    Präzise Koordinaten mit Validierung.
    """
    latitude: float
    longitude: float
    elevation_m: Optional[float] = None
    radius_km: float = 1.0

    def is_valid(self) -> bool:
        return -90.0 <= self.latitude <= 90.0 and -180.0 <= self.longitude <= 180.0

    def to_dict(self) -> Dict[str, Any]:
        return {
            "lat": round(self.latitude, 6),
            "lon": round(self.longitude, 6),
            "elevation_m": self.elevation_m,
            "radius_km": self.radius_km
        }


@dataclass
class TargetLocation:
    """
    Zielgebiet-Profil mit demografischem Kontext.
    """
    name: str
    state: str
    country: str
    population: int
    coordinates: GeoCoordinates
    context: DemographicContext
    admin_level: str
    density_per_km2: float = 0.0

    def to_dict(self) -> Dict[str, Any]:
        return {
            "name": self.name,
            "state": self.state,
            "country": self.country,
            "population": self.population,
            "coordinates": self.coordinates.to_dict(),
            "context": self.context.value,
            "admin_level": self.admin_level,
            "density_per_km2": self.density_per_km2
        }


@dataclass(frozen=True)
class VerifiedDataPoint:
    """
    Vom Silent Parser zertifizierter Datenpunkt.
    Garantiert UTC-Zeitsynchronität, Georeferenz und Unveränderlichkeit.
    """
    id: str
    source_api: SourceChannel
    timestamp_utc: datetime
    coordinates: GeoCoordinates
    context: DemographicContext
    severity: SeverityLevel
    category: str
    title: str
    summary: str
    metrics: Dict[str, Any]
    drill_down_level: DrillDownLevel
    sha256_hash: str
    ttl_seconds: int = 3600
    expires_at_utc: datetime = field(default_factory=lambda: datetime.now(timezone.utc))

    def is_expired(self, current_time_utc: datetime) -> bool:
        return current_time_utc > self.expires_at_utc

    def to_dict(self) -> Dict[str, Any]:
        return {
            "id": self.id,
            "source_api": self.source_api.value,
            "timestamp_utc": self.timestamp_utc.isoformat(),
            "coordinates": self.coordinates.to_dict(),
            "context": self.context.value,
            "severity": self.severity.value,
            "category": self.category,
            "title": self.title,
            "summary": self.summary,
            "metrics": self.metrics,
            "drill_down_level": self.drill_down_level.value,
            "sha256_hash": self.sha256_hash,
            "ttl_seconds": self.ttl_seconds,
            "expires_at_utc": self.expires_at_utc.isoformat()
        }


@dataclass
class AnomalyAlert:
    """
    Statistisch oder sensorisch erkannte Anomalie für das Radar/Dashboard.
    """
    anomaly_id: str
    title: str
    description: str
    severity: SeverityLevel
    deviation_score: float  # z. B. 3.2 Sigma über dem Normalwert
    coordinates: GeoCoordinates
    affected_radius_km: float
    detected_at_utc: datetime
    active: bool = True

    def to_dict(self) -> Dict[str, Any]:
        return {
            "anomaly_id": self.anomaly_id,
            "title": self.title,
            "description": self.description,
            "severity": self.severity.value,
            "deviation_score": round(self.deviation_score, 2),
            "coordinates": self.coordinates.to_dict(),
            "affected_radius_km": self.affected_radius_km,
            "detected_at_utc": self.detected_at_utc.isoformat(),
            "active": self.active
        }

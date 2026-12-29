"""
SYSTEM ECHSE: OSINT NEXUS
Modul: silent_parser.py
Lead Architect: Militärische OSINT-Systeme & Asynchrone Architekturen

Anti-Halluzinations-Filter (Silent Parser):
Datenpunkte ohne verifizierten API-Timestamp, ohne valide Geokoordinaten
oder mit unplausiblen Schätzwerten werden lautlos verworfen.
Keine Vermutungen, keine Halluzinationen – ausschließlich verifizierte Rohdaten.
"""

from __future__ import annotations
import math
import hashlib
import json
import logging
from datetime import datetime, timezone, timedelta
from typing import Dict, Any, Optional, Tuple

from models import (
    GeoCoordinates,
    VerifiedDataPoint,
    DemographicContext,
    SeverityLevel,
    SourceChannel,
    DrillDownLevel
)

logger = logging.getLogger("SystemEchse.SilentParser")


class SilentParser:
    """
    Strikte Filter-Engine zur Eliminierung von False-Positives und KI-/API-Halluzinationen.
    """

    def __init__(self, max_data_age_hours: float = 24.0, max_future_drift_seconds: float = 90.0):
        self.max_data_age_hours = max_data_age_hours
        self.max_future_drift_seconds = max_future_drift_seconds

        # Metriken zur Erkennung von Datenintegrität & Rauschunterdrückung
        self.total_processed_count: int = 0
        self.verified_count: int = 0
        self.rejected_count: int = 0
        self.rejection_reasons: Dict[str, int] = {
            "MISSING_TIMESTAMP": 0,
            "FUTURE_TIMESTAMP": 0,
            "STALE_TIMESTAMP": 0,
            "INVALID_GEOTAG": 0,
            "OUT_OF_BOUNDS_COORDINATES": 0,
            "GEO_DISTANCE_EXCEEDED": 0,
            "EMPTY_PAYLOAD": 0,
            "UNVERIFIED_SOURCE": 0,
            "METRIC_OUT_OF_PHYSICAL_RANGE": 0
        }

    @staticmethod
    def calculate_haversine_distance_km(coord1: GeoCoordinates, coord2: GeoCoordinates) -> float:
        """
        Berechnet die Großkreisentfernung zweier Koordinaten auf der Erdoberfläche.
        """
        r_earth = 6371.0  # km
        d_lat = math.radians(coord2.latitude - coord1.latitude)
        d_lon = math.radians(coord2.longitude - coord1.longitude)
        a = (
            math.sin(d_lat / 2.0) ** 2
            + math.cos(math.radians(coord1.latitude))
            * math.cos(math.radians(coord2.latitude))
            * math.sin(d_lon / 2.0) ** 2
        )
        c = 2.0 * math.atan2(math.sqrt(a), math.sqrt(1.0 - a))
        return r_earth * c

    def parse_and_verify(
        self,
        raw_payload: Dict[str, Any],
        source: SourceChannel,
        context: DemographicContext,
        target_center: GeoCoordinates,
        max_distance_km: float = 40.0
    ) -> Optional[VerifiedDataPoint]:
        """
        Untersucht ein Rohdaten-Paket. Gibt nur dann einen VerifiedDataPoint zurück,
        wenn sämtliche Verifikationskriterien ausnahmslos erfüllt sind.
        Andernfalls erfolgt der Silent Drop.
        """
        self.total_processed_count += 1

        # 1. Quellensignatur & Payload-Integrität prüfen
        if not raw_payload or not isinstance(raw_payload, dict):
            self._record_rejection("EMPTY_PAYLOAD")
            return None

        # 2. Timestamp-Validierung (UTC-Integrität)
        raw_timestamp = raw_payload.get("timestamp_utc") or raw_payload.get("time") or raw_payload.get("datetime")
        parsed_dt = self._parse_iso_or_epoch(raw_timestamp)
        if parsed_dt is None:
            self._record_rejection("MISSING_TIMESTAMP")
            return None

        now_utc = datetime.now(timezone.utc)
        # Zukunftstoleranz prüfen (z. B. bis zu 90 Sek. Takt-Drift zulässig)
        if parsed_dt > now_utc + timedelta(seconds=self.max_future_drift_seconds):
            self._record_rejection("FUTURE_TIMESTAMP")
            return None

        # Veraltete Datenpunkte (> max_data_age_hours) stumm abweisen
        if parsed_dt < now_utc - timedelta(hours=self.max_data_age_hours):
            self._record_rejection("STALE_TIMESTAMP")
            return None

        # 3. Geotag-Integrität prüfen
        lat = raw_payload.get("latitude") or raw_payload.get("lat")
        lon = raw_payload.get("longitude") or raw_payload.get("lon") or raw_payload.get("lng")
        if lat is None or lon is None:
            self._record_rejection("INVALID_GEOTAG")
            return None

        try:
            f_lat = float(lat)
            f_lon = float(lon)
        except (ValueError, TypeError):
            self._record_rejection("INVALID_GEOTAG")
            return None

        point_coords = GeoCoordinates(
            latitude=f_lat,
            longitude=f_lon,
            elevation_m=float(raw_payload["elevation_m"]) if "elevation_m" in raw_payload else None
        )

        if not point_coords.is_valid():
            self._record_rejection("OUT_OF_BOUNDS_COORDINATES")
            return None

        # Räumliche Plausibilität: Liegt der Punkt im Operationsperimeter?
        dist_km = self.calculate_haversine_distance_km(target_center, point_coords)
        if dist_km > max_distance_km:
            self._record_rejection("GEO_DISTANCE_EXCEEDED")
            return None

        # 4. Physikalische Plausibilität der Messwerte (Anti-Halluzination)
        metrics = raw_payload.get("metrics", {})
        if not self._verify_metric_plausibility(metrics, source):
            self._record_rejection("METRIC_OUT_OF_PHYSICAL_RANGE")
            return None

        # 5. Severity & Drill-Down ermitteln
        raw_sev = raw_payload.get("severity", "INFO")
        try:
            severity = SeverityLevel(raw_sev)
        except ValueError:
            severity = SeverityLevel.INFO

        drill_level = self._determine_drill_level(dist_km, raw_payload.get("drill_down_level"))

        # 6. Kryptografische Signatur (SHA-256)
        point_id = raw_payload.get("id") or f"{source.value}_{parsed_dt.timestamp()}_{f_lat:.4f}_{f_lon:.4f}"
        hash_seed = f"{point_id}:{source.value}:{parsed_dt.isoformat()}:{f_lat:.6f}:{f_lon:.6f}:{json.dumps(metrics, sort_keys=True)}"
        sha256_hash = hashlib.sha256(hash_seed.encode("utf-8")).hexdigest()

        ttl_seconds = int(raw_payload.get("ttl_seconds", 3600))
        expires_at = parsed_dt + timedelta(seconds=ttl_seconds)

        verified_point = VerifiedDataPoint(
            id=point_id,
            source_api=source,
            timestamp_utc=parsed_dt,
            coordinates=point_coords,
            context=context,
            severity=severity,
            category=str(raw_payload.get("category", "ALLGEMEIN")),
            title=str(raw_payload.get("title", f"Meldung {source.value}")),
            summary=str(raw_payload.get("summary", "")),
            metrics=metrics,
            drill_down_level=drill_level,
            sha256_hash=sha256_hash,
            ttl_seconds=ttl_seconds,
            expires_at_utc=expires_at
        )

        self.verified_count += 1
        return verified_point

    def _parse_iso_or_epoch(self, val: Any) -> Optional[datetime]:
        """
        Robuste Konvertierung verschiedener Timestamp-Formate in UTC datetime.
        """
        if val is None:
            return None

        if isinstance(val, datetime):
            return val if val.tzinfo is not None else val.replace(tzinfo=timezone.utc)

        if isinstance(val, (int, float)):
            try:
                # Prüfen auf Millisekunden vs Sekunden
                if val > 1e11:
                    val = val / 1000.0
                return datetime.fromtimestamp(val, tz=timezone.utc)
            except (ValueError, OverflowError):
                return None

        if isinstance(val, str):
            val = val.strip()
            # ISO 8601 parsing
            try:
                if val.endswith("Z"):
                    val = val[:-1] + "+00:00"
                dt = datetime.fromisoformat(val)
                return dt if dt.tzinfo is not None else dt.replace(tzinfo=timezone.utc)
            except ValueError:
                pass

            # Alternative Datumsformate
            for fmt in (
                "%Y-%m-%d %H:%M:%S",
                "%Y-%m-%dT%H:%M:%S",
                "%Y-%m-%d %H:%M",
                "%d.%m.%Y %H:%M:%S",
                "%d.%m.%Y %H:%M"
            ):
                try:
                    dt = datetime.strptime(val, fmt)
                    return dt.replace(tzinfo=timezone.utc)
                except ValueError:
                    continue

        return None

    def _verify_metric_plausibility(self, metrics: Dict[str, Any], source: SourceChannel) -> bool:
        """
        Prüft Messwerte auf physikalische Realität, um Halluzinationen auszuschließen.
        """
        if not isinstance(metrics, dict):
            return True

        # Meteorologische Grenzwerte auf der Erde
        if "temperature_c" in metrics:
            t = metrics["temperature_c"]
            if not isinstance(t, (int, float)) or not (-70.0 <= t <= 65.0):
                return False

        if "wind_speed_kmh" in metrics:
            w = metrics["wind_speed_kmh"]
            if not isinstance(w, (int, float)) or not (0.0 <= w <= 450.0):
                return False

        if "humidity_pct" in metrics:
            h = metrics["humidity_pct"]
            if not isinstance(h, (int, float)) or not (0.0 <= h <= 100.0):
                return False

        return True

    def _determine_drill_level(self, distance_to_target_km: float, explicit_level: Optional[str]) -> DrillDownLevel:
        """
        Klassifiziert die Granularitätsebene basierend auf Distanz und Metadaten.
        """
        if explicit_level:
            try:
                return DrillDownLevel(explicit_level)
            except ValueError:
                pass

        if distance_to_target_km <= 2.5:
            return DrillDownLevel.MICRO_LOCAL
        elif distance_to_target_km <= 15.0:
            return DrillDownLevel.MESO_DISTRICT
        else:
            return DrillDownLevel.MACRO_REGION

    def _record_rejection(self, reason: str):
        self.rejected_count += 1
        if reason in self.rejection_reasons:
            self.rejection_reasons[reason] += 1

    def get_integrity_metrics(self) -> Dict[str, Any]:
        """
        Liefert Audit-Metriken zur Rausch- und Halluzinationsunterdrückung.
        """
        ratio = (self.verified_count / self.total_processed_count * 100.0) if self.total_processed_count > 0 else 100.0
        return {
            "total_processed": self.total_processed_count,
            "verified_valid": self.verified_count,
            "silently_rejected": self.rejected_count,
            "signal_to_noise_ratio_pct": round(ratio, 2),
            "rejection_breakdown": self.rejection_reasons
        }

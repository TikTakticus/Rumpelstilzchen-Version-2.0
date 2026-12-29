"""
SYSTEM ECHSE: OSINT NEXUS
Modul: time_sync_cache.py
Lead Architect: Militärische OSINT-Systeme & Asynchrone Architekturen

Zentrale Zeitsynchronisation & High-Performance-Cache:
Normiert alle eingehenden Datenpunkte auf striktes UTC (ISO 8601 & Unix-Epoch),
verwaltet die räumlich-zeitliche Indizierung (Drill-Down Macro/Meso/Micro)
und bereinigt veraltete Einträge automatisch (TTL-Eviction).
"""

from __future__ import annotations
import asyncio
import logging
from datetime import datetime, timezone, timedelta
from typing import Dict, List, Optional, Callable, Set, Any

from models import (
    VerifiedDataPoint,
    DrillDownLevel,
    SourceChannel,
    SeverityLevel,
    AnomalyAlert,
    GeoCoordinates
)

logger = logging.getLogger("SystemEchse.TimeSyncCache")


class TimeSyncCache:
    """
    Zentraler, thread- und asynchron-sicherer In-Memory-Speicher mit UTC-Synchronisation.
    """

    def __init__(self, default_ttl_seconds: int = 3600):
        self.default_ttl_seconds = default_ttl_seconds
        self._lock = asyncio.Lock()

        # Primärer Store: ID -> VerifiedDataPoint
        self._store: Dict[str, VerifiedDataPoint] = {}

        # Zeit-Index: Sortierte Liste von (timestamp_utc, point_id)
        self._time_index: List[tuple[datetime, str]] = []

        # Räumlicher Drill-Down Index: Level -> Set[point_id]
        self._drill_down_index: Dict[DrillDownLevel, Set[str]] = {
            level: set() for level in DrillDownLevel
        }

        # Kanal-Index: SourceChannel -> Set[point_id]
        self._channel_index: Dict[SourceChannel, Set[str]] = {
            channel: set() for channel in SourceChannel
        }

        # Aktive Anomalien
        self._anomalies: Dict[str, AnomalyAlert] = {}

        # Abonnenten für Live-Updates (Event-Bus)
        self._subscribers: List[Callable[[VerifiedDataPoint], Any]] = []

    async def ingest_point(self, point: VerifiedDataPoint) -> bool:
        """
        Nimmt einen verifizierten Datenpunkt auf, aktualisiert Zeit- & Raum-Indizes
        und prüft auf statistische/taktische Anomalien.
        """
        async with self._lock:
            # Idempotenz: Bereits vorhandene Prüfsumme aktualisieren oder ignorieren
            self._store[point.id] = point

            # Kanal- & Drill-Down-Indizes pflegen
            self._drill_down_index[point.drill_down_level].add(point.id)
            self._channel_index[point.source_api].add(point.id)

            # Zeit-Index aktualisieren
            self._time_index.append((point.timestamp_utc, point.id))
            self._time_index.sort(key=lambda x: x[0])

            # Anomalie-Prüfung durchführen
            self._evaluate_anomalies(point)

        # Abonnenten asynchron benachrichtigen
        for sub in self._subscribers:
            try:
                res = sub(point)
                if asyncio.iscoroutine(res):
                    asyncio.create_task(res)
            except Exception as e:
                logger.error(f"Fehler bei Subscriber-Notification: {e}")

        return True

    def _evaluate_anomalies(self, point: VerifiedDataPoint):
        """
        Untersucht Metriken auf signifikante Abweichungen vom Normalzustand.
        """
        metrics = point.metrics
        now_utc = datetime.now(timezone.utc)

        # 1. Unwetter- / Wind-Anomalie (z. B. Böen > 60 km/h)
        if "wind_gusts_kmh" in metrics:
            gusts = float(metrics["wind_gusts_kmh"])
            if gusts >= 60.0:
                anomaly_id = f"ANOM_WIND_{point.coordinates.latitude:.3f}_{point.coordinates.longitude:.3f}"
                self._anomalies[anomaly_id] = AnomalyAlert(
                    anomaly_id=anomaly_id,
                    title=f"Sturmböen-Anomalie ({gusts:.1f} km/h)",
                    description=f"Sensor erfasste orkanartige Spitzenböen im Perimeter.",
                    severity=SeverityLevel.CRITICAL if gusts >= 85.0 else SeverityLevel.ELEVATED,
                    deviation_score=round(gusts / 20.0, 2),
                    coordinates=point.coordinates,
                    affected_radius_km=point.coordinates.radius_km * 1.5,
                    detected_at_utc=now_utc
                )

        # 2. Starkregen- / Flutanomalie (z. B. Niederschlag > 12 mm/h)
        if "precipitation_mm" in metrics:
            rain = float(metrics["precipitation_mm"])
            if rain >= 10.0:
                anomaly_id = f"ANOM_RAIN_{point.coordinates.latitude:.3f}_{point.coordinates.longitude:.3f}"
                self._anomalies[anomaly_id] = AnomalyAlert(
                    anomaly_id=anomaly_id,
                    title=f"Starkregen-Gefahr ({rain:.1f} mm/h)",
                    description=f"Massiver Niederschlag mit Überflutungsgefahr für Senken und Keller.",
                    severity=SeverityLevel.CRITICAL if rain >= 25.0 else SeverityLevel.ELEVATED,
                    deviation_score=round(rain / 3.0, 2),
                    coordinates=point.coordinates,
                    affected_radius_km=point.coordinates.radius_km * 2.0,
                    detected_at_utc=now_utc
                )

        # 3. Einsatzlagen-Anomalie (Feuerwehr/Polizei mit hoher Dringlichkeit)
        if point.severity in (SeverityLevel.CRITICAL, SeverityLevel.EXTREME):
            anomaly_id = f"ANOM_EMERGENCY_{point.id}"
            self._anomalies[anomaly_id] = AnomalyAlert(
                anomaly_id=anomaly_id,
                title=f"Akute Sonderlage: {point.title}",
                description=point.summary,
                severity=point.severity,
                deviation_score=4.5,
                coordinates=point.coordinates,
                affected_radius_km=point.coordinates.radius_km,
                detected_at_utc=now_utc
            )

    async def get_points(
        self,
        channel: Optional[SourceChannel] = None,
        drill_level: Optional[DrillDownLevel] = None,
        min_severity: Optional[SeverityLevel] = None,
        time_window_minutes: Optional[int] = None
    ) -> List[VerifiedDataPoint]:
        """
        Gefilterte Abfrage von synchronisierten Datenpunkten.
        """
        async with self._lock:
            now_utc = datetime.now(timezone.utc)
            eligible_ids: Set[str] = set(self._store.keys())

            if channel is not None:
                eligible_ids &= self._channel_index.get(channel, set())

            if drill_level is not None:
                eligible_ids &= self._drill_down_index.get(drill_level, set())

            results: List[VerifiedDataPoint] = []
            for pid in eligible_ids:
                p = self._store.get(pid)
                if not p or p.is_expired(now_utc):
                    continue

                if time_window_minutes is not None:
                    cutoff = now_utc - timedelta(minutes=time_window_minutes)
                    if p.timestamp_utc < cutoff:
                        continue

                results.append(p)

            # Neueste Datenpunkte zuerst
            results.sort(key=lambda x: x.timestamp_utc, reverse=True)
            return results

    async def get_active_anomalies(self) -> List[AnomalyAlert]:
        """
        Liefert alle aktiven Anomalien für das Radar.
        """
        async with self._lock:
            return list(self._anomalies.values())

    async def purge_expired_entries(self) -> int:
        """
        Entfernt veraltete Datenpunkte (TTL-Ablauf) aus Speicher und Indizes.
        """
        now_utc = datetime.now(timezone.utc)
        purged_count = 0

        async with self._lock:
            expired_ids = [pid for pid, pt in self._store.items() if pt.is_expired(now_utc)]
            for pid in expired_ids:
                pt = self._store.pop(pid, None)
                if pt:
                    self._drill_down_index[pt.drill_down_level].discard(pid)
                    self._channel_index[pt.source_api].discard(pid)
                    purged_count += 1

            # Zeit-Index säubern
            if purged_count > 0:
                self._time_index = [(t, pid) for t, pid in self._time_index if pid in self._store]

        return purged_count

    def subscribe(self, callback: Callable[[VerifiedDataPoint], Any]):
        """
        Registriert einen Callback für Realtime-Event-Streams.
        """
        self._subscribers.append(callback)

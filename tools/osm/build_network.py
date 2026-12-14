#!/usr/bin/env python3
import json
import math
import re
import unicodedata
from pathlib import Path

ROOT = Path(__file__).resolve().parents[2]
RAW = ROOT / "tools/osm/tirana_osm_raw.json"
OUT = ROOT / "app/src/main/assets/tirana_network.json"

CITY_BUS_FARE = 40
METRO_FARE = 50
TRAIN_FARE = 150
AIRPORT_BUS_FARE = 400

BUS_LINES = [
    (7877097, "bus-l1a", "L1A Allias – Selitë"),
    (7890488, "bus-l4", "L4 Qendër – Vorë"),
    (8324455, "bus-l5b", "L5B Qendër – Institut"),
    (7906340, "bus-l6", "L6 Laprakë – Qendër"),
    (7915985, "bus-l8a", "L8A TEG – Qendër"),
    (9396293, "bus-l10b", "L10B Qendër – Çollakët"),
    (7516807, "bus-l11", "L11 Qendër – Porcelan"),
    (7842960, "bus-l12a", "L12A Karburanti – Uzina Dinamo"),
    (7829084, "bus-l13a", "L13A Tirana e Re (circular)"),
    (7826235, "bus-l15a", "L15A Kinostudio – Kombinat"),
    (14759853, "bus-l15b", "L15B Tufinë – Kombinat"),
    (7841014, "bus-l16a", "L16A Linja e Gjelbër (circular)"),
]

MAX_STOP_DISTANCE_M = 80
MERGE_SAME_NAME_M = 400
SIMPLIFY_TOLERANCE_M = 6


def dist_m(a, b):
    lat = math.radians((a[0] + b[0]) / 2)
    dx = math.radians(b[1] - a[1]) * math.cos(lat)
    dy = math.radians(b[0] - a[0])
    return 6371000 * math.hypot(dx, dy)


def simplify(points, tol):
    if len(points) < 3:
        return points

    def perp(p, a, b):
        if a == b:
            return dist_m(p, a)
        lat = math.radians(a[0])
        ax, ay = a[1] * math.cos(lat), a[0]
        bx, by = b[1] * math.cos(lat), b[0]
        px, py = p[1] * math.cos(lat), p[0]
        t = max(0, min(1, ((px - ax) * (bx - ax) + (py - ay) * (by - ay)) / ((bx - ax) ** 2 + (by - ay) ** 2)))
        proj = (ay + t * (by - ay), (ax + t * (bx - ax)) / math.cos(lat))
        return dist_m(p, proj)

    i_max, d_max = 0, 0.0
    for i in range(1, len(points) - 1):
        d = perp(points[i], points[0], points[-1])
        if d > d_max:
            i_max, d_max = i, d
    if d_max <= tol:
        return [points[0], points[-1]]
    return simplify(points[: i_max + 1], tol)[:-1] + simplify(points[i_max:], tol)


def chain_ways(ways):
    remaining = [list(w) for w in ways if len(w) >= 2]
    if not remaining:
        return [], []
    path = remaining.pop(0)
    if remaining:
        def nearest(p):
            return min(min(dist_m(p, w[0]), dist_m(p, w[-1])) for w in remaining)
        if nearest(path[0]) < nearest(path[-1]):
            path.reverse()
    gaps = []
    while remaining:
        best_i, best_flip, best_d = 0, False, float("inf")
        for i, w in enumerate(remaining):
            for flip, end_point in ((False, w[0]), (True, w[-1])):
                d = dist_m(path[-1], end_point)
                if d < best_d:
                    best_i, best_flip, best_d = i, flip, d
        w = remaining.pop(best_i)
        if best_flip:
            w.reverse()
        if best_d > 30:
            gaps.append(round(best_d))
        path.extend(w[1:] if best_d < 1 else w)
    return path, gaps


def position_along(path, p):
    best_i, best_d = 0, float("inf")
    for i, q in enumerate(path):
        d = dist_m(p, q)
        if d < best_d:
            best_i, best_d = i, d
    along = sum(dist_m(path[i], path[i + 1]) for i in range(best_i))
    return along, best_d


def slug(text):
    text = unicodedata.normalize("NFKD", text).encode("ascii", "ignore").decode()
    return re.sub(r"[^a-z0-9]+", "-", text.lower()).strip("-")


class StationRegistry:

    def __init__(self):
        self.stations = []

    def get(self, name, lat, lon):
        for s in self.stations:
            if s["name"] == name and dist_m((s["lat"], s["lon"]), (lat, lon)) <= MERGE_SAME_NAME_M:
                return s["id"]
        base = slug(name) or "stop"
        sid, n = base, 2
        while any(s["id"] == sid for s in self.stations):
            sid, n = f"{base}-{n}", n + 1
        self.stations.append({"id": sid, "name": name, "lat": round(lat, 6), "lon": round(lon, 6)})
        return sid


def main():
    raw = json.loads(RAW.read_text())
    nodes = {e["id"]: e for e in raw["elements"] if e["type"] == "node"}
    rels = {e["id"]: e for e in raw["elements"] if e["type"] == "relation"}
    registry = StationRegistry()
    lines = []

    for rel_id, line_id, name in BUS_LINES:
        rel = rels[rel_id]
        ways = [
            [(g["lat"], g["lon"]) for g in m.get("geometry", [])]
            for m in rel["members"]
            if m["type"] == "way" and m["role"] in ("", "forward", "backward")
        ]
        path, gaps = chain_ways(ways)

        stops = []
        for m in rel["members"]:
            if m["type"] != "node" or not m["role"].startswith(("platform", "stop")):
                continue
            n = nodes.get(m["ref"])
            stop_name = (n or {}).get("tags", {}).get("name")
            if not stop_name:
                continue
            along, off = position_along(path, (n["lat"], n["lon"]))
            if off <= MAX_STOP_DISTANCE_M:
                stops.append((along, stop_name, n["lat"], n["lon"]))
        stops.sort()

        station_ids = []
        for _, stop_name, lat, lon in stops:
            sid = registry.get(stop_name, lat, lon)
            if not station_ids or station_ids[-1] != sid:
                station_ids.append(sid)

        lines.append({
            "id": line_id,
            "name": name,
            "transportType": "BUS",
            "fareLek": CITY_BUS_FARE,
            "stationIds": station_ids,
            "path": [[round(lat, 5), round(lon, 5)] for lat, lon in simplify(path, SIMPLIFY_TOLERANCE_M)],
        })
        print(f"{line_id:10s} {len(station_ids):3d} stations, {len(lines[-1]['path']):4d} shape points, gaps between ways: {gaps}")

    def manual_line(line_id, name, ttype, fare, stations):
        ids = [registry.get(n, lat, lon) for n, lat, lon in stations]
        lines.append({
            "id": line_id, "name": name, "transportType": ttype, "fareLek": fare,
            "stationIds": ids, "path": [[round(lat, 5), round(lon, 5)] for _, lat, lon in stations],
        })
        print(f"{line_id:10s} {len(ids):3d} stations (manual)")

    manual_line("train-durres", "Tiranë – Rinas – Durrës", "TRAIN", TRAIN_FARE, [
        ("Terminali i Transportit Publik Tiranë", 41.3472595, 19.7770248),
        ("Kashar", 41.3585948, 19.7403055),
        ("Aeroporti Rinas", 41.4146, 19.7206),
        ("Vorë", 41.400861, 19.6480802),
        ("Sukth", 41.3710226, 19.5587376),
        ("Shkozet", 41.3164313, 19.477458),
        ("Durrës", 41.3177754, 19.4565576),
    ])
    manual_line("bus-rinas-express", "Rinas Airport Express", "BUS", AIRPORT_BUS_FARE, [
        ("Sheshi Skënderbej", 41.3275, 19.8187),
        ("Terminali i Transportit Publik Tiranë", 41.3472595, 19.7770248),
        ("Aeroporti Rinas", 41.4146, 19.7206),
    ])
    manual_line("metro-m1", "M1 Kombinat – Skanderbeg", "METRO", METRO_FARE, [
        ("Kombinat", 41.3142646, 19.7680435),
        ("UKT", 41.3178034, 19.7777968),
        ("Ura Teknologjike", 41.3227113, 19.7933871),
        ("Poliklinika 9", 41.3259074, 19.8042719),
        ("Kisha Katolike", 41.3275496, 19.8096563),
        ("Sheshi Skënderbej", 41.3275, 19.8187),
    ])
    manual_line("metro-m2", "M2 Skanderbeg – TEG", "METRO", METRO_FARE, [
        ("Sheshi Skënderbej", 41.3275, 19.8187),
        ("Liqeni Thatë", 41.3053, 19.8158),
        ("Selim Brahja", 41.3037, 19.8359),
        ("TEG (Tirana East Gate)", 41.283, 19.8584),
    ])

    used = {sid for line in lines for sid in line["stationIds"]}
    stations = [s for s in registry.stations if s["id"] in used]
    OUT.write_text(json.dumps({"stations": stations, "lines": lines}, ensure_ascii=False, separators=(",", ":")))
    print(f"\n{len(stations)} stations, {len(lines)} lines -> {OUT.relative_to(ROOT)} ({OUT.stat().st_size // 1024} KB)")


if __name__ == "__main__":
    main()

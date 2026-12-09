#!/usr/bin/env python3

from __future__ import annotations

import argparse
import hashlib
import json
import random
import sys
from datetime import date, datetime, timedelta, timezone
from pathlib import Path
from zoneinfo import ZoneInfo, ZoneInfoNotFoundError

SEED = 20261027
BASE_DATE = date(2026, 11, 1)
WINDOW_DAYS = 120
NUM_PAIRS = 20
TOTAL_OFFERS = 90

REPO_ROOT = Path(__file__).resolve().parent.parent
DEFAULT_OUTPUT = REPO_ROOT / "backend/src/main/resources/data/flight-data.json"

NO_OFFER_FLIGHTS = ("FL-0007", "FL-0018")
ALL_UNAVAILABLE_FLIGHT = "FL-0009"
CANCELLED_FLIGHT = "FL-0005"
OVERNIGHT_FLIGHT = "FL-0001"
TIE_OFFERS_PER_FLIGHT = {"FL-0001": 2, "FL-0017": 1}
TIE_ADULT, TIE_CHILD = 2400, 1500
TIE_TOTAL = 2 * TIE_ADULT + TIE_CHILD

AIRPORTS = [
    {"code": "GRU", "name": "São Paulo Guarulhos", "city": "São Paulo", "country": "BR", "timeZone": "America/Sao_Paulo"},
    {"code": "GIG", "name": "Rio de Janeiro Galeão", "city": "Rio de Janeiro", "country": "BR", "timeZone": "America/Sao_Paulo"},
    {"code": "BSB", "name": "Brasília International", "city": "Brasília", "country": "BR", "timeZone": "America/Sao_Paulo"},
    {"code": "LIS", "name": "Lisbon Humberto Delgado", "city": "Lisbon", "country": "PT", "timeZone": "Europe/Lisbon"},
    {"code": "MAD", "name": "Madrid Barajas", "city": "Madrid", "country": "ES", "timeZone": "Europe/Madrid"},
    {"code": "MIA", "name": "Miami International", "city": "Miami", "country": "US", "timeZone": "America/New_York"},
    {"code": "CDG", "name": "Paris Charles de Gaulle", "city": "Paris", "country": "FR", "timeZone": "Europe/Paris"},
    {"code": "REC", "name": "Recife Guararapes", "city": "Recife", "country": "BR", "timeZone": "America/Recife"},
]
TIMEZONES = {a["code"]: a["timeZone"] for a in AIRPORTS}

AIRLINES = [
    {"name": "Aurora Air", "prefix": "AU"},
    {"name": "Blue Horizon", "prefix": "BH"},
    {"name": "Cedar Wings", "prefix": "CW"},
    {"name": "Nimbus Atlantic", "prefix": "NA"},
]
PARTNERS = ["Demo Viagens", "Ponte Travel", "Nuvem Tours", "Rota Clara", "Vento Sul Travel"]

ROUTES = [
    ("GRU", "LIS", 615, 665, 2200, 5200),
    ("GRU", "MAD", 615, 675, 2300, 5400),
    ("GIG", "MIA", 510, 525, 2000, 4800),
    ("BSB", "REC", 150, 155, 350, 1200),
    ("GRU", "CDG", 690, 735, 2500, 5600),
    ("GIG", "LIS", 585, 630, 2300, 5300),
    ("GRU", "MIA", 525, 540, 2100, 4900),
    ("BSB", "LIS", 525, 570, 2400, 5500),
]
EXTRA_MINUTES_BY_STOPS = {0: 0, 1: 150, 2: 330}
DEPARTURE_SLOTS = [(5, 30), (7, 45), (9, 15), (12, 0), (16, 30), (19, 10), (22, 30)]
CHILD_PERCENTS = [100, 90, 75, 75, 60, 50]


def money(amount: int) -> dict:
    return {"amount": f"{amount:.2f}", "currency": "BRL"}


def make_flight(rng: random.Random, number: int, origin: str, destination: str,
                base_minutes: int, day: date) -> dict:
    hour, minute = rng.choice(DEPARTURE_SLOTS)
    jitter = rng.randrange(0, 31, 5)
    stops = (number - 1) % 3

    if number == int(OVERNIGHT_FLIGHT[3:]):
        hour, minute, jitter = 22, 30, 0

    duration = base_minutes + jitter + EXTRA_MINUTES_BY_STOPS[stops]
    dep = datetime(day.year, day.month, day.day, hour, minute, tzinfo=ZoneInfo(TIMEZONES[origin]))
    arr = (dep.astimezone(timezone.utc) + timedelta(minutes=duration)).astimezone(
        ZoneInfo(TIMEZONES[destination]))

    flight_id = f"FL-{number:04d}"
    airline = AIRLINES[(number - 1) % len(AIRLINES)]
    return {
        "id": flight_id,
        "airline": airline["name"],
        "flightNumber": f'{airline["prefix"]}{300 + number}',
        "origin": origin,
        "destination": destination,
        "departureTime": dep.isoformat(),
        "arrivalTime": arr.isoformat(),
        "stops": stops,
        "status": "CANCELLED" if flight_id == CANCELLED_FLIGHT else "SCHEDULED",
    }


def build_flights(rng: random.Random, base_date: date) -> list[dict]:
    flights = []
    for pair in range(NUM_PAIRS):
        origin, destination, out_min, back_min, _, _ = ROUTES[pair % len(ROUTES)]
        out_day = 1 + pair * 6 + rng.randint(0, 2)
        back_day = out_day + rng.randint(2, 3)
        legs = [
            (origin, destination, out_min, out_day),
            (destination, origin, back_min, back_day),
        ]
        for leg, (o, d, minutes, day) in enumerate(legs):
            number = pair * 2 + leg + 1
            flights.append(make_flight(rng, number, o, d, minutes, base_date + timedelta(days=day)))
    return flights


def draw_prices(rng: random.Random, low: int, high: int, used: set[int],
                min_total: int = 0) -> tuple[int, int, int]:
    while True:
        adult = rng.randrange(low, high + 1, 10)
        child = adult * rng.choice(CHILD_PERCENTS) // 100 // 10 * 10
        total = 2 * adult + child
        if total in used or total <= min_total:
            continue
        used.add(total)
        return adult, child, total


def build_offers(rng: random.Random, flights: list[dict]) -> list[dict]:
    price_range = {}
    for o, d, _, _, low, high in ROUTES:
        price_range[(o, d)] = price_range[(d, o)] = (low, high)

    skip = set(NO_OFFER_FLIGHTS)
    three = {ALL_UNAVAILABLE_FLIGHT, *TIE_OFFERS_PER_FLIGHT}
    others = [f["id"] for f in flights if f["id"] not in skip | three]
    extra = TOTAL_OFFERS - 3 * len(three) - 2 * len(others)
    if not 0 <= extra <= len(others):
        raise ValueError("Cannot reach the target offer count with this layout.")
    extra_ids = set(rng.sample(others, extra))

    used = {TIE_TOTAL}
    offers: list[dict] = []
    for flight in flights:
        fid = flight["id"]
        if fid in skip:
            continue
        count = 3 if fid in three else 2 + (fid in extra_ids)
        low, high = price_range[(flight["origin"], flight["destination"])]
        partners = rng.sample(PARTNERS, count)

        flight_offers = []
        for j, partner in enumerate(partners):
            is_tie = j < TIE_OFFERS_PER_FLIGHT.get(fid, 0)
            if is_tie:
                adult, child, total = TIE_ADULT, TIE_CHILD, TIE_TOTAL
                available = True
            else:
                min_total = TIE_TOTAL if fid in TIE_OFFERS_PER_FLIGHT else 0
                adult, child, total = draw_prices(rng, low, high, used, min_total)
                available = fid != ALL_UNAVAILABLE_FLIGHT and rng.random() >= 0.12
            flight_offers.append({
                "id": f"OF-{len(offers) + len(flight_offers) + 1:04d}",
                "flightId": fid,
                "partner": partner,
                "available": available,
                "adultPrice": money(adult),
                "childPrice": money(child),
                "totalPrice": money(total),
            })

        if fid != ALL_UNAVAILABLE_FLIGHT and not any(o["available"] for o in flight_offers):
            flight_offers[0]["available"] = True
        offers.extend(flight_offers)
    return offers


def generate(seed: int, base_date: date) -> dict:
    rng = random.Random(seed)
    flights = build_flights(rng, base_date)
    offers = build_offers(rng, flights)
    return {"airports": AIRPORTS, "flights": flights, "offers": offers}


def find_edge_cases(data: dict) -> dict:
    flights, offers = data["flights"], data["offers"]
    by_flight: dict[str, list[dict]] = {}
    for o in offers:
        by_flight.setdefault(o["flightId"], []).append(o)

    def total(o): return o["totalPrice"]["amount"]

    tie_same_flight = {}
    for fid, group in by_flight.items():
        groups: dict[str, list[str]] = {}
        for o in group:
            groups.setdefault(total(o), []).append(o["id"])
        for price, ids in groups.items():
            if len(ids) > 1:
                tie_same_flight[fid] = (price, ids)

    flights_by_price: dict[str, set[str]] = {}
    for o in offers:
        flights_by_price.setdefault(total(o), set()).add(o["flightId"])
    tie_across = {p: sorted(f) for p, f in flights_by_price.items() if len(f) > 1}

    overnight = []
    for f in flights:
        dep, arr = datetime.fromisoformat(f["departureTime"]), datetime.fromisoformat(f["arrivalTime"])
        if arr.date() > dep.date():
            overnight.append(f["id"])

    round_trips = []
    for a in flights:
        for b in flights:
            if (a["origin"] == b["destination"] and a["destination"] == b["origin"]
                    and datetime.fromisoformat(b["departureTime"]) > datetime.fromisoformat(a["arrivalTime"])
                    and a["id"] < b["id"] and int(b["id"][3:]) == int(a["id"][3:]) + 1):
                round_trips.append((a["id"], b["id"]))

    return {
        "no_offers": [f["id"] for f in flights if f["id"] not in by_flight],
        "all_unavailable": [fid for fid, g in by_flight.items() if not any(o["available"] for o in g)],
        "tie_same_flight": tie_same_flight,
        "tie_across_flights": tie_across,
        "cancelled": [f["id"] for f in flights if f["status"] == "CANCELLED"],
        "overnight": overnight,
        "stops": {s: [f["id"] for f in flights if f["stops"] == s] for s in (0, 1, 2)},
        "round_trips": round_trips,
        "child_differs": [o["id"] for o in offers if o["childPrice"]["amount"] != o["adultPrice"]["amount"]],
    }


def validate(data: dict, base_date: date) -> dict:
    errors: list[str] = []

    def check(condition: bool, message: str) -> None:
        if not condition:
            errors.append(message)

    check(list(data) == ["airports", "flights", "offers"], "Root must have exactly: airports, flights, offers")
    airports, flights, offers = data["airports"], data["flights"], data["offers"]
    check(len(airports) == 8, f"Expected 8 airports, got {len(airports)}")
    check(len(flights) == 40, f"Expected 40 flights, got {len(flights)}")
    check(len(offers) == TOTAL_OFFERS, f"Expected {TOTAL_OFFERS} offers, got {len(offers)}")

    for name, items, key in (("airports", airports, "code"), ("flights", flights, "id"), ("offers", offers, "id")):
        keys = [i[key] for i in items]
        check(len(keys) == len(set(keys)), f"Duplicate {key} in {name}")

    flight_ids = {f["id"] for f in flights}
    codes = {a["code"] for a in airports}
    for o in offers:
        check(o["flightId"] in flight_ids, f"{o['id']} points to unknown flight {o['flightId']}")
        a, c, t = (int(o[k]["amount"].split(".")[0]) for k in ("adultPrice", "childPrice", "totalPrice"))
        check(t == 2 * a + c, f"{o['id']} total is not 2 adults + 1 child")
    for f in flights:
        check(f["origin"] in codes and f["destination"] in codes, f"{f['id']} has an unknown airport")
        check(f["stops"] in (0, 1, 2), f"{f['id']} has invalid stops")
        check(datetime.fromisoformat(f["arrivalTime"]) > datetime.fromisoformat(f["departureTime"]),
              f"{f['id']} arrives before it departs")

    start = datetime.combine(base_date, datetime.min.time(), tzinfo=timezone.utc) - timedelta(days=1)
    end = start + timedelta(days=WINDOW_DAYS + 2)
    deps = [datetime.fromisoformat(f["departureTime"]) for f in flights]
    check(all(start <= d <= end for d in deps), f"Departures must be inside {WINDOW_DAYS} days from {base_date}")
    check((max(deps) - min(deps)).days >= WINDOW_DAYS - 20, "Flights do not cover the 120-day window")

    edge = find_edge_cases(data)
    check(bool(edge["no_offers"]), "Edge case missing: flight without offers")
    check(bool(edge["all_unavailable"]), "Edge case missing: all offers unavailable")
    check(bool(edge["tie_same_flight"]), "Edge case missing: price tie inside one flight")
    check(bool(edge["tie_across_flights"]), "Edge case missing: price tie across flights")
    check(bool(edge["cancelled"]), "Edge case missing: CANCELLED flight")
    check(bool(edge["overnight"]), "Edge case missing: arrival on the next day")
    check(all(edge["stops"].values()), "Edge case missing: 0, 1 and 2 stops")
    check(bool(edge["round_trips"]), "Edge case missing: round trip")
    check(bool(edge["child_differs"]), "Edge case missing: childPrice different from adultPrice")

    if errors:
        raise SystemExit("VALIDATION FAILED:\n- " + "\n- ".join(errors))
    return edge


def print_summary(data: dict, edge: dict, out: Path, digest: str) -> None:
    print(f"Wrote {out}")
    print(f"  {len(data['airports'])} airports, {len(data['flights'])} flights, {len(data['offers'])} offers")
    print(f"  sha256: {digest}")
    print("Edge cases (copy these IDs into docs/data-dictionary.md):")
    print(f"  no offers            : {', '.join(edge['no_offers'])}")
    print(f"  all unavailable      : {', '.join(edge['all_unavailable'])}")
    for fid, (price, ids) in edge["tie_same_flight"].items():
        print(f"  tie in same flight   : {fid} -> {', '.join(ids)} (total {price})")
    for price, fids in edge["tie_across_flights"].items():
        print(f"  tie across flights   : total {price} -> {', '.join(fids)}")
    print(f"  cancelled            : {', '.join(edge['cancelled'])}")
    print(f"  next-day arrival     : {len(edge['overnight'])} flights, e.g. {', '.join(edge['overnight'][:5])}")
    for s, ids in edge["stops"].items():
        print(f"  {s} stop(s)          : {len(ids)} flights, e.g. {', '.join(ids[:3])}")
    print(f"  round trips          : {', '.join(f'{a}/{b}' for a, b in edge['round_trips'][:5])} ...")
    print(f"  child != adult       : {len(edge['child_differs'])} offers, e.g. {', '.join(edge['child_differs'][:3])}")


def main(argv=None) -> int:
    parser = argparse.ArgumentParser(description="Generate deterministic flight-data.json")
    parser.add_argument("--seed", type=int, default=SEED, help=f"random seed (default {SEED})")
    parser.add_argument("--base-date", type=date.fromisoformat, default=BASE_DATE,
                        help=f"base date YYYY-MM-DD (default {BASE_DATE})")
    parser.add_argument("--output", type=Path, default=DEFAULT_OUTPUT, help="output JSON path")
    args = parser.parse_args(argv)

    try:
        data = generate(args.seed, args.base_date)
    except ZoneInfoNotFoundError:
        print("Time zone data not found. Run: pip install tzdata", file=sys.stderr)
        return 1

    edge = validate(data, args.base_date)

    payload = json.dumps(data, ensure_ascii=False, indent=2) + "\n"
    args.output.parent.mkdir(parents=True, exist_ok=True)
    with args.output.open("w", encoding="utf-8", newline="\n") as fh:
        fh.write(payload)

    print_summary(data, edge, args.output, hashlib.sha256(payload.encode("utf-8")).hexdigest())
    return 0


if __name__ == "__main__":
    sys.exit(main())
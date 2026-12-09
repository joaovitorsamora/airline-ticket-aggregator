# Flight Demo Data Dictionary

All names, airline brands, partner names, flight numbers, schedules, and prices in this file are fictional. This dataset is for local development and tests only; it does not represent live inventory.

## File

`backend/src/main/resources/data/flight-data.json`

The file is a JSON object with `airports`, `airlines`, `partners`, `flights`, `offers`, and `dataset` collections/metadata.

## Top-level fields

- `airports`: airport reference data. Each item has `code` (IATA-style 3-letter code), `name`, `city`, `country` (2-letter code), and `timeZone` (IANA time-zone name).
- `airlines`: fictional airline catalog. `name` is the display name and `prefix` is a fictional flight-number prefix.
- `partners`: fictional reseller catalog. Each item has `name`.
- `flights`: flight records.
- `offers`: partner offers, linked to flights by `flightId`.
- `dataset`: provenance and deterministic generation metadata.

## Flight fields

| Field | Type | Meaning / test notes |
|---|---|---|
| `id` | string | Stable unique ID such as `FL-0001`. |
| `airline` | string | Must match an item in `airlines`. |
| `flightNumber` | string | Fictional flight number. |
| `origin` | string | Airport code; must exist in `airports`. |
| `destination` | string | Airport code; must exist in `airports` and differ from origin. |
| `departureTime` | ISO-8601 string | Local departure timestamp with explicit UTC offset. |
| `arrivalTime` | ISO-8601 string | Arrival timestamp with explicit UTC offset. Compare instants/time zones, not just the displayed clock time. |
| `stops` | integer | Number of stops; expected values in this demo are 0, 1, and 2. |
| `status` | enum string | `SCHEDULED` or `CANCELLED`. A cancelled flight must not be treated as bookable. |

## Offer fields

| Field | Type | Meaning / test notes |
|---|---|---|
| `id` | string | Stable unique ID such as `OF-0001`. |
| `flightId` | string | Foreign key to `flights[].id`. |
| `partner` | string | Must match a name in `partners`. |
| `available` | boolean | Whether the offer can be selected. `false` offers remain in the raw dataset for negative tests. |
| `adultPrice` | object | `{ "amount": "500.00", "currency": "BRL" }`. Amount is a decimal string to avoid binary floating-point money errors. |
| `childPrice` | object | Per-child price; may differ from adult price. |
| `totalPrice` | object | Precomputed sample total for 2 adults and 1 child: `adultPrice × 2 + childPrice`. The API should recalculate based on requested passenger counts. |

## API contract guidance

The API example uses a search object plus results where each result contains `flight`, `offers`, and `lowestOffer`. The JSON file is normalized (offers refer to a flight through `flightId`) so the backend can filter and join records. `lowestOffer` should be the cheapest **available** offer for the selected passenger mix; use a consistent currency and numeric decimal comparison. When no available offers exist, return `lowestOffer: null` (or document a different API decision) and do not invent a price. Tie handling should be deterministic, for example by sorting on `totalPrice` and then `offer.id`.

The initial example's `totalPrice` depends on the request's passenger counts. It must not be blindly trusted as a universal total because searches can request different numbers of adults and children. `ROUND_TRIP` response structure is not defined in this initial dataset; do not assume one until FLT-22 is agreed.

## Required edge cases

| Case | Fixture |
|---|---|
| Flight with no offers | `FL-0007`, `FL-0018` |
| Flight whose offers are all unavailable | `FL-0009` |
| Equal price between offers | `FL-0001` (`OF-0001`, `OF-0002` total `6300.00`) |
| Equal price across flights | `FL-0001` and `FL-0017` (total `6300.00`) |
| Cancelled flight | `FL-0005` |
| Arrives on the next calendar day | 23 flights, e.g., `FL-0001`, `FL-0003`, `FL-0006`, `FL-0009`, `FL-0010` |
| 0, 1, and 2 stops | 0 stop(s): 14 flights, e.g., `FL-0001`, `FL-0004`, `FL-0007`<br>1 stop(s): 13 flights, e.g., `FL-0002`, `FL-0005`, `FL-0008`<br>2 stop(s): 13 flights, e.g., `FL-0003`, `FL-0006`, `FL-0009` |
| Round trips | `FL-0001`/`FL-0002`, `FL-0003`/`FL-0004`, `FL-0005`/`FL-0006`, `FL-0007`/`FL-0008`, `FL-0009`/`FL-0010` ... |
| Child price differs from adult price | 74 offers, e.g., `OF-0001`, `OF-0002`, `OF-0003` |

## Regeneration

From the repository root, run:

```bash
python tools/generate_flight_data.py
```

The script uses the fixed seed `20261027` and writes the JSON file to the path above. The explicit edge-case overrides are intentionally kept in code after the seeded baseline so tests stay reproducible.

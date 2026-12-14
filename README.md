# Expresso

Expresso is an Android app for public transport passes in Tirana. You buy bus, metro and train passes, keep them in a wallet, and scan them at a station gate. It can also plan a trip across the city, and if it can't find a route it suggests a taxi instead.

OOP Programming class project. Team: Biorni Ismalaja, Florjan Shahini, Fleanc Teqja.

All data is mock data: prices, pass codes, taxi companies and phone numbers are made up. Bus stops and route shapes come from OpenStreetMap. The metro lines and the airport train station don't exist in real life.

## Running it

1. Open the folder in Android Studio and let Gradle sync.
2. Pick the `app` run configuration and press Run.

Needs Android 8.0 (API 26) or newer. The map needs internet. Everything else works offline.

To get some passes to test with, go to **Settings → Load demo wallet**. It adds one pass of every status (ready, active, used, expired).

## Project structure

The project has two modules. All the classes we designed are in `core`, which is plain Kotlin with no Android code. `app` is only the user interface on top of it.

```text
+---------------------------------------------------+
|  app   (Android, Jetpack Compose)                 |
|                                                   |
|    Screens --> ViewModels --> AppContainer        |
+-------------------------+-------------------------+
                          |
                          | uses
                          v
+---------------------------------------------------+
|  core  (plain Kotlin, no Android)                 |
|                                                   |
|    model     Pass, SingleRidePass, DayPass,       |
|              MonthlyPass, TransportType,          |
|              PassKind, ValidationResult           |
|    wallet    Wallet, WalletStorage, WalletJson    |
|    shop      PassShop, FareCalculator             |
|    gate      Gate, GateCatalog                    |
|    transit   TransitNetwork, RoutePlanner,        |
|              TripPlanner, Route, Line, Station    |
|    taxi      TaxiFallbackPolicy, TaxiCompany      |
+---------------------------------------------------+
```

We split it this way so the classes can be read and explained without knowing anything about Android, and so the UI could be swapped out (for example for a console menu) without touching the logic.

```
core/src/main/kotlin/al/expresso/core/
  model/      the passes and the enums
  wallet/     storing, importing and exporting passes
  shop/       buying passes
  gate/       scanning passes
  transit/    stations, lines and route finding
  taxi/       taxi fallback
  demo/       the demo wallet
app/src/main/java/al/expresso/app/
  AppContainer.kt   creates all core objects once
  ui/               one folder per screen
tools/osm/    the script that turned OpenStreetMap data into app/src/main/assets/tirana_network.json
```

## The pass hierarchy

This is the main part of the project.

```text
                  +----------------------------------+
                  |   Pass   <<abstract, sealed>>    |
                  +----------------------------------+
                  |  code           "EXP-B-7K3Q"     |
                  |  lineId, lineName                |
                  |  transportType  TransportType    |
                  |  kind           PassKind         |
                  |  priceLek                        |
                  |  purchasedAt                     |
                  |  firstScanAt    null = unused    |
                  +----------------------------------+
                  |  validate(now)      <<abstract>> |
                  |  validUntil()       <<abstract>> |
                  |  onScanned(now)                  |
                  |  isExpired(now)                  |
                  +----------------+-----------------+
                                   ^
                                   | extends
          +------------------------+------------------------+
          |                        |                        |
+---------+---------+    +---------+---------+    +---------+---------+
|  SingleRidePass   |    |      DayPass      |    |    MonthlyPass    |
+-------------------+    +-------------------+    +-------------------+
| valid until it is |    | valid for 24 h    |    | valid until the   |
| scanned once      |    | from first scan   |    | end of the month  |
+-------------------+    +-------------------+    +-------------------+


validate(now) returns            TransportType <<enum>>      PassKind <<enum>>

  ValidationResult <<sealed>>      BUS     40 L   'B'          SINGLE_RIDE   x1
   |-- Accepted(message)           METRO   50 L   'M'          DAY           x4
   +-- Rejected(message)           TRAIN  150 L   'T'          MONTHLY       x60
```

`Pass` is an abstract class (a `sealed` one, which is abstract and also lists all its subclasses, so the JSON library knows every type when it loads the wallet). It holds what every pass has in common: a code, a line, a price and the times it was bought and first scanned.

Each subclass answers `validate(now)` in its own way:

| Class | Rule |
|---|---|
| `SingleRidePass` | Valid until it is scanned once. After that it is used. |
| `DayPass` | Valid for 24 hours counted from the **first scan**, not from the purchase. |
| `MonthlyPass` | Valid until 23:59:59 on the last day of the month it was bought in. |

`validate` doesn't return a plain `Boolean`. It returns a `ValidationResult`, which is either `Accepted` or `Rejected`, and both carry a message. That way the gate can always say *why* a pass was rejected ("already used on 12 Dec at 14:03", "expired on ...").

`isExpired(now)` is written once in `Pass` and just calls `validate`, so it works for every subclass without being overridden.

`TransportType` and `PassKind` are enums that carry data. `TransportType` has a display name, a base fare in lek and a letter used in pass codes. `PassKind` has a price multiplier: single ×1, day ×4, monthly ×60.

## How the classes connect

```text
                    +----------------------+     priceOf()     +------------------+
                    |       PassShop       | ----------------> |  FareCalculator  |
                    +----------------------+                   |     <<open>>     |
                       |               |                       +------------------+
     +-----------------+               | add(pass)
     |  creates                        |
     v                                 v
 +------+    holds   +----------------------+   load() / save()   +-----------------+
 | Pass | <--------- |        Wallet        | ------------------> |  WalletStorage  |
 +------+    0..*    |  - passes (private)  |                     |  <<interface>>  |
     ^               +----------------------+                     +-----------------+
     |                   ^            ^                              ^           ^
     |       find(code)  |            |  recordScan(pass)            |           |
     |                   |            |                        JsonFile      InMemory
     |               +----------------------+                  WalletStorage WalletStorage
     +-------------- |         Gate         |
      validate(now)  |   scan(code, now)    |
                     +----------------------+
                                ^
                                | creates one per line
                     +----------------------+
                     |     GateCatalog      |
                     |    <<interface>>     |
                     +----------------------+
```

**Wallet** owns the list of passes. The list is `private`, and `all` only hands out a copy, so no other class can add or remove passes behind the wallet's back. Every change goes through a wallet method, and every method saves afterwards. Export writes the passes as JSON. Import reads a file and adds the passes that aren't already in the wallet. If the file is broken, not JSON, from another app or has invalid passes, `WalletJson.decode` throws `WalletImportException`, the wallet stays unchanged, and the app shows the error instead of crashing.

**WalletStorage** is an interface for "where do the passes get saved". The app uses `JsonFileWalletStorage`, which writes a JSON file in the app's private storage. `InMemoryWalletStorage` saves nothing, which is useful for testing. `Wallet` doesn't know which one it got.

**PassShop** asks `FareCalculator` for the price (line fare × pass kind multiplier), generates a unique code like `EXP-B-7K3Q`, creates the right `Pass` subclass and adds it to the wallet. `FareCalculator` is `open`, so a different pricing rule (a student discount, for example) can be added by subclassing it and overriding `priceOf`.

**Gate** is a gate for one line. `scan(code)` runs its checks in this order:

```text
scan(code)
    |
    v
pass found in wallet?  ---- no ----->  Rejected: unknown code
    | yes
    v
same transport type?   ---- no ----->  Rejected: wrong type ("This is a train gate...")
    | yes
    v
same line as gate?     ---- no ----->  Rejected: wrong line ("This pass is for L15A, not L8A")
    | yes
    v
pass.validate(now)     -- Rejected ->  Rejected: the reason the pass gave
    | Accepted
    v
wallet.recordScan(pass, now)  ----->  Accepted
```

The gate never checks *what kind* of pass it has. It just calls `pass.validate(now)`, and the right subclass answers. Adding a new pass type (a week pass, for example) needs no change in `Gate`.

## Buying and scanning, step by step

```text
Buying a day pass for L15A

  User --> PassShop.buy(L15A, DAY)
             |-- FareCalculator.priceOf(L15A, DAY)      40 L x 4 = 160 L
             |-- new DayPass("EXP-B-7K3Q", ...)
             +-- Wallet.add(pass)
                   +-- WalletStorage.save(passes)

Scanning it at the L15A gate

  User --> Gate.scan("EXP-B-7K3Q")
             |-- Wallet.find("EXP-B-7K3Q")              --> the DayPass
             |-- pass.validate(now)                     --> Accepted("Day pass activated...")
             +-- Wallet.recordScan(pass, now)
                   |-- pass.onScanned(now)              firstScanAt = now, the 24 h start
                   +-- WalletStorage.save(passes)
```

## Trip planning and the taxi fallback

```text
                              +-----------------------+
                              |      TripPlanner      |
                              |    plan(from, to)     |
                              +-----------------------+
                 1. asks first   |        |        |   3. no route? ask for offers
             +-------------------+        |        +-------------------+
             v                            v                            v
+-------------------------+   +-----------------------+   +-----------------------+
|   TaxiFallbackPolicy    |   |     RoutePlanner      |   |      TaxiCompany      |
|      <<interface>>      |   |      (Dijkstra)       |   |   offerFor(from, to)  |
|   taxiReason()          |   |   findRoute(from, to) |   +-----------------------+
+-------------------------+   +-----------------------+
   ^         ^         ^       2. then asks  |
   |         |         |                     | searches
   |         |         |                     v
 Forced   Random   Combined       +-----------------------+
 NextTrip Chance   TaxiPolicy     |    TransitNetwork     |
 Policy   Policy   (holds the     |  implements           |
                   other two)     |  LineCatalog          |
                                  +-----------------------+

plan() returns RouteResult <<sealed>>
  |-- Found(route)                      route = list of RouteLeg:
  |                                       |-- Ride(line, stops, minutes)
  |                                       +-- Walk(from, to, meters)
  +-- TaxiSuggested(reason, offers)
```

**TransitNetwork** holds every station and line, loaded from `tirana_network.json`. That file has 182 stations and 16 lines: 12 bus lines from OpenStreetMap, plus an airport express bus, two metro lines and the Tiranë – Rinas – Durrës train, which we added by hand. It also implements `LineCatalog`, the interface the shop uses to get the list of lines it can sell.

**RoutePlanner** uses Dijkstra's algorithm. A state is "which station am I at, and which line am I on". From a state you can ride to the next or previous stop of a line, change to another line (costs 5 minutes of waiting) or walk to a station up to 400 m away. All costs are in minutes, so the result is the fastest trip, not the shortest. The answer is a `Route` made of `Ride` and `Walk` legs. Each ride needs its own single-ride pass, so the price is the sum of the ride fares.

**TripPlanner** first asks a `TaxiFallbackPolicy` whether this search should give a taxi suggestion. If not, it asks the `RoutePlanner`. If there is no route, it suggests a taxi anyway. The result is a sealed `RouteResult`, either `Found(route)` or `TaxiSuggested(...)`, so the screen has to handle both cases.

**TaxiFallbackPolicy** is the Strategy pattern. Each policy is a separate class with the same method:

- `ForcedNextTripPolicy`: the "next trip is a taxi" switch in Settings. It turns itself off after one use.
- `RandomChancePolicy`: suggests a taxi at random (10% by default, changeable in Settings).
- `CombinedTaxiPolicy`: holds several policies and asks them in order.

`TripPlanner` only knows the interface. A new rule (for example "always a taxi after midnight") is one new class, added in `AppContainer`.

**TaxiCompany** estimates the price and time: straight-line distance × 1.3 (because roads aren't straight), a base fare plus a price per km, and 5 minutes for pickup.

## OOP concepts and where to find them

| Concept | Where |
|---|---|
| **Abstract class** | `Pass` declares `validate()` and `validUntil()` without a body. |
| **Inheritance** | `SingleRidePass`, `DayPass`, `MonthlyPass` extend `Pass`. `Accepted` / `Rejected` extend `ValidationResult`. `Ride` / `Walk` extend `RouteLeg`. |
| **Polymorphism (overriding)** | `Gate.scan` calls `pass.validate(now)` and the subclass decides. `Pass.isExpired` works for every subclass the same way. |
| **Encapsulation** | `Wallet` keeps its list `private` and only gives out copies. A pass is only marked as scanned through `Wallet.recordScan`, which also saves it. |
| **Interfaces** | `WalletStorage`, `GateCatalog`, `LineCatalog`, `TaxiFallbackPolicy`. Each one has more than one implementation or could easily get one. |
| **Composition** | `Wallet` has a `WalletStorage`. `PassShop` has a `Wallet` and a `FareCalculator`. `TripPlanner` has a `RoutePlanner`, a policy and a list of taxi companies. |
| **Enums with data** | `TransportType` (fare, letter), `PassKind` (multiplier), `TaxiReason`. |
| **Sealed classes** | `Pass`, `ValidationResult`, `RouteResult`, `RouteLeg`. `when` over them must cover every case, or the code doesn't compile. |
| **Custom exception** | `WalletImportException`, thrown on a bad import file and caught in the UI. |
| **Open class / overriding** | `FareCalculator` is `open` so pricing can be changed by a subclass. |
| **Strategy pattern** | `TaxiFallbackPolicy` and its three implementations. |
| **Composite pattern** | `CombinedTaxiPolicy` is a policy made of other policies. |
| **Dependency injection (by hand)** | `AppContainer` creates every object once and passes them in through constructors. No class creates its own dependencies. |

## The app layer

```text
+---------+     +------------+     +-------------+     +--------+
| Screens | --> | ViewModels | --> | WalletStore | --> | Wallet |
+---------+     +------------+     +-------------+     +--------+
                      |
                      |----> PassShop
                      |----> GateCatalog
                      +----> TripPlanner

AppContainer creates all of these once, when the app starts.
```

- **AppContainer** builds everything once when the app starts. To swap an implementation, for example the storage, you change one line here.
- **WalletStore** wraps the `Wallet` so the screens know when to redraw. After every change it publishes a new snapshot of the passes.
- **ViewModels** hold what the user picked on a screen and call the core classes. There's one per tab: Wallet, Shop, Gate, Plan trip, Settings.
- **Screens** are Jetpack Compose. They only draw what the ViewModel gives them. All colours and sizes are in `ui/theme/Theme.kt`, and all text is in `res/values/strings.xml`.

The gate and the NFC tap are simulated inside the app. The Gate tab lets you pick a gate and a pass, then "hold the phone to the reader".

## Menu (from the project card)

| Action | Where in the app | Class doing the work |
|---|---|---|
| Buy a pass | Wallet → Buy, or Plan trip → Buy | `PassShop.buy` |
| Show my wallet | Wallet tab | `Wallet.all` |
| Scan a pass at a gate | Gate tab | `Gate.scan` |
| Export the wallet | Settings → Export | `Wallet.exportTo` |
| Import passes from a file | Settings → Import | `Wallet.importFrom` |
| Remove expired passes | Settings → Remove expired | `Wallet.removeExpired` |

Extra: plan a trip on the map, taxi suggestions, demo wallet.

## Data

- `app/src/main/assets/tirana_network.json` is generated by `tools/osm/build_network.py` from an Overpass export of Tirana's bus routes (`tools/osm/tirana_routes.overpassql` → `tirana_osm_raw.json`). The script joins each route's road pieces into one shape, puts the stops in order, and merges stops that have the same name and are close together.
- Map tiles © OpenStreetMap contributors.

## Built with

Kotlin, Jetpack Compose, Navigation Compose, kotlinx.serialization, osmdroid (map), ZXing (QR code drawing).

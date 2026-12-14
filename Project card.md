# Project card

## Team

Team name: Expresso

| Name |
|------|
| [Biorni Ismalaja]
| [Florjan Shahini]
| [Fleanc Teqja] 

Repository: https://github.com/bismalaja/expresso

## The idea

What the program does, in two sentences:
Expresso is a wallet for public transport passes: users buy bus, metro and train passes and keep them all in one place. Each pass gets a code that a station gate scans to check whether the pass is still valid.

Who uses it, and what they want to get done:
Commuters and travellers who want to buy a pass quickly, show it at the gate without carrying paper tickets, and move their passes in or out of other wallet apps.

## Classes

Four to eight classes. 

| Class | What it is responsible for, in one sentence |
|-------|---------------------------------------------|
| `Pass` | Abstract base for every pass: code, transport type, price, purchase time, and the rule for whether it can be used. |
| `SingleRidePass` | A pass that works for one scan and is used up after it. |
| `DayPass` | A pass that works for 24 hours, counted from its first scan. |
| `MonthlyPass` | A pass that works until the last day of the month it was bought in. |
| `TransportType` | Enum of the transport types and the base fare of each. |
| `Wallet` | Holds a user's passes and imports or exports them from or to a file. |
| `PassShop` | Works out the price of a pass, creates it and adds it to the wallet. |
| `Gate` | Represents a station gate: it takes a scanned code, finds the pass and accepts or rejects it. |

## Relationships

- Hierarchy: abstract class `Pass` with subclasses `SingleRidePass`, `DayPass` and `MonthlyPass`.
  The method each subclass does differently: `boolean validate(LocalDateTime now)`. A single ride is used up after the first scan, a day pass starts its 24 hours at the first scan, and a monthly pass checks the calendar month.
- Owns a list: `Wallet` holds a list of `Pass` and is the only class that changes it (add, remove expired, import, export).
- Enum: `TransportType` with the constants `BUS`, `METRO`, `TRAIN`, each carrying a display name and a base fare in lek.

## Menu

At least four actions:

1. Buy a pass (choose transport type and pass kind; the shop shows the price and adds the pass to the wallet).
2. Show my wallet (every pass, with its code and whether it is still valid).
3. Scan a pass at a gate (enter a pass code; the gate accepts or rejects it and says why).
4. Export the wallet to a file.
5. Import passes from a file (a bad or broken file is rejected with an error message, and the program keeps running).
6. Remove expired passes.

## Sprint 2

What the finished program will do that this version will not, in one sentence:
It will add user accounts with login, a timetable of lines that shows the next arrivals at a station, and a busyness count for each station built from gate scans.

## Who builds what first

| Member | The part they build first |
|--------|---------------------------|
| [Biorni Ismalaja] | `Pass` and its three subclasses, with the `validate` rules |
| [Florjan Shahini] | `TransportType` and `PassShop` (pricing and buying) |
| [Biorni Ismalaja] | `Wallet`, including import and export to a file and the exceptions for bad files |
| [Fleanc Teqja] | `Gate` and the console menu that connects everything |

# LedgerPOS

An offline-first point of sale for small shops, written in Kotlin with Jetpack Compose.

## Why this exists

Most small shops run the till on a phone or a cheap tablet, often on a connection that drops for
minutes at a time. The usual options are either a spreadsheet (no VAT handling, no stock, no
receipts) or a subscription cloud POS that stops working the moment the network does. LedgerPOS
is the small version of that: it sells, it produces a receipt, it keeps VAT straight, and it does
all of that with the network unplugged.

The catalogue is pulled from an HTTP API once and stored locally. Every sale is written to the
local database first. Nothing on the selling path waits for the network.

## What it does

- **Catalogue** with search, stock counts, and a manual sync from the upstream service
  (`https://dummyjson.com` stands in for the shop's catalogue API).
- **Till**: add items, change quantities, void the sale.
- **Cash or card checkout** with a live VAT breakdown (14%, injected rather than hardcoded in the
  UI). A cash payment that does not cover the total is refused, and the change is shown before
  the sale is committed.
- **Receipt** for the completed sale, with line items, VAT, total and change.
- **Sales history** with revenue and VAT collected totals, read straight from the database.
- **Stock decrement** on checkout, done with a guarded SQL update so two quick sales cannot take
  the same last unit.

## Screenshots

These are rendered from the real Compose screens by Paparazzi (layoutlib on the JVM), not mockups:

| Catalogue | Till |
| --- | --- |
| ![Catalogue screen](screenshots/catalog.png) | ![Till screen](screenshots/till.png) |

```bash
./gradlew :app:recordPaparazziDebug
# images land in app/src/test/snapshots/images/
```

Paparazzi 2.0 needs a JDK 21 to run the render task (the app itself still builds with JDK 17).

## Architecture

MVVM with a clean split, and one deliberate line through the middle:

```
app/                                  Android app (Compose UI, Room, Retrofit, Hilt)
  ui/                                 Screens + ViewModels, one ViewModel per screen
    catalog/ cart/ history/ receipt/
  data/
    local/                            Room entities, DAOs, database
    remote/                           Retrofit API + DTOs
    repository/                       Repository interfaces and their implementations
  di/AppModule.kt                     Hilt wiring
domain/                               Pure Kotlin JVM module, no Android dependencies
  core/Money.kt                       Money as minor units, VAT rounding, parsing
  domain/CartSession.kt               The cart as an immutable value
  domain/CheckoutUseCase.kt           Sale rules: validation, VAT, change
  domain/model/                       Product, CartLine, Sale
```

`domain` is a plain Kotlin library, so the money maths, the cart rules and the checkout rules are
unit tested without an emulator, and the same rules could move to another client unchanged.

The cart is a `CartSession` value: every tap produces a new session and the ViewModel only holds
the current one. Exactly one place decides what "add the same product again" means, and it is
covered by a test.

## Libraries

| Purpose | Library |
| --- | --- |
| UI | Jetpack Compose, Material 3, Compose BOM 2026.02.00 |
| State | Kotlin coroutines + `StateFlow`, `collectAsStateWithLifecycle` |
| DI | Hilt 2.57.2 (kapt) |
| Local storage | Room 2.8.5 (entities, DAOs, Flow queries) |
| Network | Retrofit 2.12 + kotlinx.serialization converter, OkHttp 4.12 |
| Tests | JUnit 4 |

## How to run

Requirements: JDK 17 and an Android SDK with platform 36.

```bash
# unit tests for the domain module (fast, no emulator needed)
./gradlew :domain:test

# debug APK
./gradlew :app:assembleDebug
# output: app/build/outputs/apk/debug/app-debug.apk
```

The app needs the internet once to fill the catalogue: open it, tap **Sync** on the Catalogue tab,
and the products land in Room. After that it runs with the network off.

## Tests

```bash
./gradlew :domain:test
```

17 unit tests in the domain module cover:

- money formatting and parsing, and VAT rounding at the piastre boundary;
- cart behaviour: merging the same product, removing the last unit, unknown product ids;
- checkout: VAT on the subtotal, cash change, card sales, refusing cash that does not cover the
  total, refusing an empty cart, refusing a zero quantity line.

## Build status

Verified on the machine this was written on (JDK 17, Android SDK platform 36):

- `./gradlew :domain:test` -> **17 tests, 0 failures**.
- `./gradlew :app:assembleDebug` -> **BUILD SUCCESSFUL**, debug APK produced
  (`app/build/outputs/apk/debug/app-debug.apk`, 13.5 MB).
- `./gradlew :app:recordPaparazziDebug` (JDK 21) -> the two screenshots above.

Toolchain notes that cost time and are worth knowing:

- Hilt 2.58+ requires AGP 9; this project stays on AGP 8.13.2 and Hilt 2.57.2.
- `androidx.lifecycle` 2.11+ requires compileSdk 37, so lifecycle is pinned to 2.10.0.
- Room 2.8.x reads Kotlin metadata through `kotlin-metadata-jvm`; with Kotlin 2.4 the compiler
  emits metadata 2.4.0, so `kotlin-metadata-jvm` is added to the kapt configuration. Without it
  kapt fails with "Provided Metadata instance has version 2.4.0, while maximum supported version
  is 2.3.0".
- KSP has no release for Kotlin 2.4 yet, so Room and Hilt use kapt here.

## What is not here

- No card terminal integration. "Card" records the payment method; a real terminal integration is
  separate work.
- No user accounts and no cloud sync of sales. Sales live on the device.
- No emulator run. The app builds and the screens render, but nobody has driven the real UI on
  a device yet; the interaction flow is covered by the domain tests, not by instrumentation tests.

# Scan-Pay-Kotlin (ScanPay)

A compact self-checkout scan-and-pay Android app built around the MishiPay Android Developer job description:
self-checkout barcode scanning, payment handling for high transaction volume, offline-first reliability, and a modern portrait-mode Material 3 UI.

## What's included
- **Adaptive App Icon**: teal-emerald gradient background with viewfinder/barcode foreground and Android 13+ monochrome support (`res/mipmap-anydpi-v26/`).
- **Portrait Mode**: `MainActivity` and ZXing's `CaptureActivity` locked to portrait orientation.
- **Redesigned UI**: custom `ScanPayTheme` (`ui/Theme.kt`), edge-to-edge light system bars, branded *ScanPay* basket screen with pill quantity steppers and pinned checkout footer, and a *Transactions* screen with summary stats and color-coded status/sync pills.

## Stack
Kotlin, Jetpack Compose (Material 3), MVVM + Clean-ish layering, Hilt, Room, Kotlin Coroutines/Flow,
WorkManager, ZXing (barcode/QR scanning), JUnit.

## How it maps to the job description
| Requirement | Where |
|---|---|
| Payments / payment SDKs | `payment/PaymentGateway.kt` (interface + simulated gateway, swap for Stripe/Paytm/POS SDK) |
| High-volume transactions | `domain/CheckoutUseCase.kt`: persist PENDING first, idempotency key, status reconciliation |
| Async programming | Coroutines + Flow + StateFlow throughout |
| Third-party platforms / APIs | `sync/Sync.kt` (`BackendApi`, replace fake with Retrofit) |
| Unit testing | `app/src/test` |
| Barcode scanning / retail | ZXing scan flow in `ui/Screens.kt` |
| Reliability / bug-free edge cases | transactional cart updates, double-tap guard, UNKNOWN payment state |

## Run it
1. Open the folder in Android Studio (Ladybug or newer). It will create the Gradle wrapper and sync.
2. If sync complains about versions, update the plugin/library versions in `build.gradle.kts` and `app/build.gradle.kts`.
3. Run on a device (camera needed for scanning).

## Test barcodes
Generate any QR code or EAN barcode containing one of these numbers and scan it:

| Barcode | Product | Price |
|---|---|---|
| 8901000000011 | Milk 1L | 62.00 |
| 8901000000028 | Brown Bread | 45.00 |
| 8901000000035 | Eggs (12 pack) | 90.00 |
| 8901000000042 | Basmati Rice 5kg | 380.00 |
| 8901000000059 | Masala Tea 250g | 145.00 |
| 8901000000066 | Dark Chocolate | 120.00 |

The simulated gateway declines totals above Rs 50,000 so you can see the failure path.

## Ideas to extend (good interview talking points)
- Replace `SimulatedGateway` with a real payment SDK and a POS terminal integration
- Kiosk mode (lock task mode) and MDM-friendly configuration for in-store devices
- Retrofit + OkHttp backend with certificate pinning
- Instrumented tests with Compose UI Testing, Baseline Profiles for startup

# Sari-Sari POS

Android POS + inventory app for sari-sari store owners, with AI receipt scanning (planned).

- Kotlin, Jetpack Compose, Room (offline-first), Hilt
- Open the folder in Android Studio (JDK 17), let Gradle sync, run `app`.

## Workflow
Changes arrive as Pull Requests (branch `feature/...`). CI builds and runs unit tests on every PR.
Review, test on a device/emulator, then merge.

## Roadmap
1. Setup, Room, inventory CRUD  <- PR #1
2. POS screen and sales saving  <- PR #2
3. Dashboard and reports  <- PR #3
4. Barcode scanning
5. Receipt scanner (AI via backend proxy, never an API key in the app)
6. Utang ledger, tingi selling
7. Polish, closed test, release
8. Subscriptions (Play Billing)

## Before Play Store release
- Pick the final `applicationId` (permanent once published) and bump `targetSdk` to the current Play requirement.
- Add launcher icon (Image Asset Studio), privacy policy, Data safety form, release signing (keep keystore out of git).

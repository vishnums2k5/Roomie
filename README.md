# Roomie — Compatibility-First Flatmate & Shared-Living Android App

**Roomie** is a native Android application (**Kotlin + Jetpack Compose + Material 3 Expressive**) built for students and young professionals relocating across Indian cities (**Kochi, Bengaluru, Chennai, Hyderabad**). It pairs transparent lifestyle compatibility matching with vacant room discovery, safe mutual-match chat, and a post-move-in **Flat OS** dashboard.

---

## Core Features Implemented & Emulator-Verified

1. **Auth, 5-Step 3-Intent Onboarding & Profile**
   - Sign In / Sign Up (with 18+ age validation & persistent SQLite session) + one-tap OJT Demo Accounts.
   - 3 switchable renter intents: **Looking for a Room**, **Have a Room**, and **Team Up**.
   - India-calibrated lifestyle attributes (Pure Veg / Jain / Eggetarian / Non-Veg + Non-Veg-at-Home kitchen boundary, Smoking/Drinking, Sleep Schedule, Cleanliness 1–5, WFH/College/Office routine, Guests, Pets, Gender Preference, Strict Dealbreakers) + living prompts & Profile Pause mode.
2. **Transparent Compatibility Engine (`CompatibilityCalculator` — 100% Unit Tested)**
   - Hard dealbreaker gate (Women-Only bidirectional safety, budget overlap, strict smoking/veg/pets).
   - Deterministic 5-pillar weighted scoring (`Sleep & Routine 25%`, `Cleanliness & Kitchen 25%`, `Social & Guests 20%`, `Food/Smoking/Drinking 15%`, `Budget/Locality/Interests 15%`).
   - Explainable breakdown card (**Great Matches**, **Good to Discuss**, **Heads Up**) + tailored icebreakers.
3. **Discover Tab**
   - 60fps `Animatable` + `graphicsLayer` swipe deck with `INTERESTED` / `SKIP` overlays, **Undo Last Skip**, accessible circular action buttons, **Swipe ↔ List** toggle, multi-criteria filters, **Saved Wishlist**, and celebratory **"It's a Roomie Match!"** popup.
4. **Explore Flats Marketplace**
   - Vacant room listings showing **₹0 Brokerage**, transparent Rent/Deposit/Maintenance breakdown, amenities, society rules, and **live Host Compatibility %**.
   - **Post a Vacant Room** wizard, **Mark Room Filled**, **Request to Match**, and **Host Applicants Inbox** ranked by Compatibility % with 1-tap **Accept & Chat**.
5. **Matches & Safe 1:1 Chat**
   - Mutual-match-only messaging (phone numbers hidden), **Smart Compatibility Icebreakers**, photo sharing, real-time **Anti-Scam Safety Alert** banner (`ScamKeywordDetector` for token/advance/UPI triggers), and interactive **Meetup / Flat-Visit Cards** with Accept/Decline & **Share Visit Safely** via Android Share Sheet.
6. **Trust, Verification & Safety Center**
   - Campus/Work email domain verification badge, masked ID upload + demo admin approval flow, **Women-Only Safety Mode**, Emergency Contact setup, quick-dial Indian helplines (**112**, **181**, **1930**), Report/Block workflows, and Android notification channels.
7. **Flat OS — Shared-Living Dashboard**
   - Create or Join a Flat Workspace via 6-character code (Demo code: `RM4K9A`).
   - **Expense Splitter** (`ExpenseSplitCalculator` — unit tested) with equal/custom splits, minimum-cash-flow debt simplification, **1-tap `upi://pay` intent** + graceful emulator fallback dialog.
   - **Digital House Rules** agreement checklist and India **Move-In Checklist** (condition photos + official state Tenant Police Verification portal links).

---

## Project Structure

- `android/` — Native Kotlin + Jetpack Compose Android project (`com.roomie.app`, `minSdk 26`, `compileSdk 36`, `targetSdk 36`)
- `backend/supabase/` — Ready-to-deploy PostgreSQL migrations (`001_initial_schema.sql`, `002_triggers_and_functions.sql`, `003_rls_and_storage.sql`, `seed.sql`)
- `docs/` — [MARKET_RESEARCH.md](docs/MARKET_RESEARCH.md), [FEATURES.md](docs/FEATURES.md), [IMPLEMENTATION_PLAN.md](docs/IMPLEMENTATION_PLAN.md)
- `design-system/roomie/` — [MASTER.md](design-system/roomie/MASTER.md) (Material 3 Expressive Light & Dark tokens)
- `.agents/skills/` — Installed project Android UI/UX & Compose skills (`mobile-android-design`, `android-design-guidelines`, `material-3-expressive`, `edge-to-edge`, `compose-animations`, `compose-component-design`, `jetpack-compose-performance`)

---

## Build & Run (Local Android Setup)

1. Ensure **OpenJDK 17** and Android SDK (`compileSdk 36`) are installed.
2. Copy `android/local.properties.example` to `android/local.properties` and set `sdk.dir`.
3. Build, run unit tests, and launch on an emulator or device:

```bash
export JAVA_HOME=/opt/homebrew/Cellar/openjdk@17/17.0.20.1/libexec/openjdk.jdk/Contents/Home
cd android
./gradlew testDebugUnitTest assembleDebug assembleRelease
adb install -r app/build/outputs/apk/debug/app-debug.apk
adb shell am start -n com.roomie.app/.MainActivity
```

## OJT Demo Accounts (Pre-Seeded in Local SQLite)

All 25 Indian profiles and 12 vacant rooms across Kochi, Bengaluru, Chennai, and Hyderabad are seeded automatically on first launch (`password: roomie123`):
- **`ananya.demo@roomie.app`** — *Looking for a Room* (Kochi, Verified, active Sneha match, Skyline 4B Flat OS workspace)
- **`arjun.demo@roomie.app`** — *Have a Room* (Kakkanad 3BHK Host with 2 ranked pending applicants)
- **`meera.demo@roomie.app`** — *Have a Room* (Women-Only Safety Mode enabled)

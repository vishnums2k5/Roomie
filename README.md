# Roomie — Compatibility-First Flatmate & Shared-Living Android App

**Roomie** is a native Android application (**Kotlin + Jetpack Compose + Material 3 Expressive**) built for students and young professionals relocating across Indian cities (**Kochi, Bengaluru, Chennai, Hyderabad**). It pairs transparent lifestyle compatibility matching with vacant room discovery, safe mutual-match chat, and a post-move-in **Flat OS** dashboard.

---

## Core Features Implemented & Emulator-Verified

1. **Cinematic Welcome, Auth & 5-Step Onboarding**
   - Full-bleed sunlit apartment photography hero (`Instrument Serif Italic` + `Plus Jakarta Sans ExtraBold`), floating Double-Bezel Auth Sheet, 1-tap Demo Avatar Strip (`Ananya`, `Arjun`, `Meera`), and 5-segment spring-animated Onboarding.
   - 3 switchable renter intents (**Looking for a Room**, **Have a Room**, **Team Up**) and India-calibrated lifestyle attributes + strict dealbreakers.
2. **Transparent 5-Pillar Compatibility Engine (`CompatibilityCalculator` — 100% Unit Tested)**
   - Hard dealbreaker gate (Women-Only bidirectional safety, budget overlap, strict smoking/veg/pets).
   - Deterministic 5-pillar weighted scoring with visual **5 Horizontal Pillar Bars**, radial `CompatibilityRingGauge`, explainable **Great Matches / Good to Discuss / Heads Up** cards, and tailored icebreakers.
3. **Discover Tab (Hinge / Bumble Grade)**
   - Single compact editorial header (`Kochi ▾` city picker sheet + List/Filter/Saved controls), 3-slide multi-photo story swipe deck with living prompt spotlight, animated radial Compatibility Ring, drag-reactive floating action dock (`Animatable` + `graphicsLayer`), Undo Skip, and full-screen **"It's a Match!"** celebration overlay with inline quick-reply.
4. **Explore Flats Marketplace (Airbnb Grade)**
   - Swipeable `HorizontalPager` room carousels with morphing pill dots, **₹0 Brokerage** glass badges, overlapping **Host Passport** portrait badges, 2×2 Bento Cost Breakdown grid, **Post Room** wizard, and compatibility-ranked **Host Applicants Inbox**.
5. **Matches & Safe 1:1 Chat (iMessage + Apple Wallet Grade)**
   - Glowing compatibility-ring new matches carousel, grouped rounded message bubbles, live **Anti-Scam Safety Shield** (`ScamKeywordDetector`), and perforated **Ticket-Stub Flat Visit Pass** (`drawWithCache`) with Accept/Decline & **Share Visit Safely**.
6. **Trust, Verification & Safety Center**
   - 3-Step Trust Tier progress ring, Campus/Work email verification, masked ID demo approval flow, **Women-Only Safety Mode**, Emergency Contact, quick-dial Indian helplines (**112**, **181**, **1930**), Report/Block, and Android notification channels.
7. **Flat OS Dashboard & Bento Profile (CRED / Monzo Grade)**
   - Metallic **Obsidian Hero Flat Card** with net balance, member portrait stack, and 1-tap copyable join code (`RM4K9A`).
   - Interactive `drawWithCache` **Monthly Spending Donut Chart**, `ExpenseSplitCalculator` debt simplification + **1-tap `upi://pay`** intent (with emulator fallback dialog), **Flatmate House Pact** with member sign-off stamps, and **Move-In Protection Vault**.
   - 2×2 Bento Profile metrics + 3-way **System / Light (Editorial Porcelain) / Dark (Obsidian Club)** theme selector + Floating Dark Obsidian Island Bottom Nav Bar.

---

## Project Structure

- `android/` — Native Kotlin + Jetpack Compose Android project (`com.roomie.app`, `minSdk 26`, `compileSdk 36`, `targetSdk 36`)
- `backend/supabase/` — Ready-to-deploy PostgreSQL migrations (`001_initial_schema.sql`, `002_triggers_and_functions.sql`, `003_rls_and_storage.sql`, `seed.sql`)
- `docs/` — [MARKET_RESEARCH.md](docs/MARKET_RESEARCH.md), [FEATURES.md](docs/FEATURES.md), [IMPLEMENTATION_PLAN.md](docs/IMPLEMENTATION_PLAN.md), [UI_REDESIGN_PLAN.md](docs/UI_REDESIGN_PLAN.md)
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

# Roomie — Compatibility-First Flatmate & Shared-Living Android App

**Roomie** is a native Android application (Kotlin + Jetpack Compose + Material 3) designed to help students and young professionals find compatible flatmates, explore vacant rooms with host compatibility scores, chat safely before moving in, and manage shared living expenses, house rules, and move-in checklists.

## Key Capabilities
- **3-Intent Matching:** *Looking for a Room*, *Have a Room*, and *Team Up*
- **Transparent Compatibility Engine:** Hard dealbreakers + deterministic 5-pillar weighted score (0–100%) with explainable trait breakdowns (Great Match / Discuss / Heads Up)
- **Discover:** Smooth swipe card deck with Undo, Swipe ↔ List toggle, multi-criteria filters, and Wishlist
- **Explore Flats:** Vacant room listings displaying live Host Compatibility %, Post a Room wizard, and Applicant Accept flow
- **Safe Mutual-Match Chat:** Real-time messaging, smart compatibility icebreakers, automatic anti-scam token/advance warning banner, and interactive Meetup/Flat-Visit cards
- **Trust & Safety:** Campus/Work email verification, ID upload verification, Women-Only safety mode, Report/Block, Emergency Contact + Safe Flat-Visit Share, and quick-dial Indian helplines (`112`, `181`)
- **Flat Dashboard (Shared-Living Mini-OS):** Flat workspace with Join Code, Expense Splitter with debt simplification + 1-tap `upi://pay` intent, House Rules agreement checklist, and India Move-in Checklist

## Documentation
- [Market Research](docs/MARKET_RESEARCH.md)
- [Detailed Features List](docs/FEATURES.md)
- [Implementation Plan](docs/IMPLEMENTATION_PLAN.md)
- [Design System Master](design-system/roomie/MASTER.md)

## Tech Stack
- **Android:** Kotlin, Jetpack Compose, Material 3 Expressive, Navigation Compose, Room SQLite, DataStore, Coroutines/StateFlow, Coil
- **Backend Ready:** Local offline-first Room persistence with seeded demo data across Kochi, Bengaluru, Chennai, and Hyderabad + ready-to-deploy Supabase PostgreSQL migrations in `backend/supabase/`

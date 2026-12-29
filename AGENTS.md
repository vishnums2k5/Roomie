# Project Roomie — Workspace Agent & Engineering Rules

## Project Context
- **App:** Roomie — Compatibility-first flatmate & vacant room matching Android app with Shared-Living Dashboard (Android-Only OJT project).
- **Primary Docs:**
  - [docs/MARKET_RESEARCH.md](docs/MARKET_RESEARCH.md)
  - [docs/FEATURES.md](docs/FEATURES.md)
  - [docs/IMPLEMENTATION_PLAN.md](docs/IMPLEMENTATION_PLAN.md)
  - [design-system/roomie/MASTER.md](design-system/roomie/MASTER.md)

## Installed Project UI/UX & Android Skills (`.agents/skills/`)
Always follow the installed project skills when designing, building, or reviewing Android Compose UI:
- `mobile-android-design` — Material 3 & Jetpack Compose architecture/state hoisting
- `android-design-guidelines` — Navigation bars, accessibility, 48dp touch targets, semantic roles
- `material-3-expressive` — Expressive shape contrast, hierarchy, and color tokens
- `edge-to-edge` — `enableEdgeToEdge()`, `adjustResize`, proper `Scaffold` + IME insets without double padding
- `compose-animations` — `Animatable`, `graphicsLayer` deferred draw reads, `AnimatedVisibility`
- `compose-component-design` — Slot APIs and caller-placeable `Modifier` discipline
- `jetpack-compose-performance` — Stable models, lazy keys, recomposition hygiene

## Build & Verification Rules
1. **JDK 17 Required:** Always build Gradle with OpenJDK 17 (`/opt/homebrew/Cellar/openjdk@17/17.0.20.1/libexec/openjdk.jdk/Contents/Home`) via `JAVA_HOME` or `org.gradle.java.home`.
2. **Emulator Verification:** Every phase must be built, installed, launched, visually inspected (`android screen capture`), and functionally tested on the running Android emulator before committing.
3. **Unit Tests:** Pure domain engines (`CompatibilityCalculator`, `ExpenseSplitCalculator`, `ScamKeywordDetector`) must maintain 100% passing unit tests via `./gradlew testDebugUnitTest`.
4. **Git Discipline:** Commit cleanly at the end of every verified phase with Conventional Commits (`feat:`, `fix:`, `chore:`, `test:`) and never commit secrets or `local.properties`.

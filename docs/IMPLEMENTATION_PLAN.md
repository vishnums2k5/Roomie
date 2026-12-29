# Project Roomie — Step-by-Step Phased Implementation Plan (Android OJT)

**Platform:** Native Android (Kotlin + Jetpack Compose + Material 3)  
**Scope Reference:** [FEATURES.md](./FEATURES.md) (28 Core OJT Features + 9 Optional Stretch Goals)  
**Research Reference:** [MARKET_RESEARCH.md](./MARKET_RESEARCH.md)  
**Estimated OJT Duration:** **6 Weeks Core Build** (Phases 0–8) + **1–2 Weeks Polish & Stretch Goals** (Phase 9)

---

## 1. Recommended Tech Stack & Architecture

Tailored specifically for an **Android-only OJT project** and verified against the tools already available on this machine (Android SDK `34–37`, `android` CLI, OpenJDK 17, Gradle).

### 1.1 Tech Stack

| Layer | Recommended Choice | Why It Fits an Android OJT Project |
| :--- | :--- | :--- |
| **Language & UI** | **Kotlin + Jetpack Compose + Material 3** | Modern official Android standard; fast UI iteration; supports Compose Previews; zero extra SDK installs needed (Android SDK already present). |
| **Architecture** | **MVVM + Clean Domain Layer** (`ui` → `domain` → `data`) | Clean separation of concerns; lets you unit-test Compatibility Scoring & Expense Splitting cleanly without mocking Android UI; strong talking point for OJT viva. |
| **Dependency Injection** | **Hilt** (`dagger-hilt-android`) | Industry-standard Android DI with clean `ViewModel` injection and easy swapping of `Supabase` vs `Demo/Mock` repositories. |
| **Navigation** | **Navigation Compose** (type-safe `@Serializable` routes) | Clean bottom-bar navigation + nested graphs (Auth/Onboarding vs Main App). |
| **Async & State** | **Kotlin Coroutines + `StateFlow` / `SharedFlow`** | Reactive UI state updates for swipe deck, real-time chat, and expense balances. |
| **Backend & DB** | **Supabase (Free Tier)** — PostgreSQL + Auth + Realtime + Storage | **No credit card required** (unlike Firebase Storage); real relational PostgreSQL schema (great for ER diagrams in OJT report); built-in Realtime WebSockets for live chat; built-in Storage for profile/room photos; official `supabase-kt` Kotlin SDK. |
| **Local Cache** | **Room + DataStore Preferences** | Offline caching for active profile/chats/dashboard + lightweight session/filter preferences. |
| **Images** | **Coil 3** (`coil-compose`) | Fast async image loading with caching, placeholders, and crossfade. |
| **Push Notifications** | **Firebase Cloud Messaging (FCM — Free Spark Plan)** | Native Android push notifications for Matches, Chat Messages, Visit Requests, and Expenses. |
| **Testing** | **JUnit 4/5 + Coroutines Test + Turbine + Compose UI Test** | Proves Compatibility Engine & Debt Simplification math are bug-free. |

> **Backend Portability Note:** Because all backend access sits behind Kotlin repository interfaces in `domain/repository/`, you can switch from Supabase to Firebase Firestore or a local Go/Node+PostgreSQL API later without rewriting UI or business logic.

### 1.2 High-Level Architecture

```mermaid
flowchart TB
    subgraph Android["Android App (Kotlin + Jetpack Compose)"]
        UI["UI Layer (Compose Screens + ViewModels + StateFlow)"]
        DOM["Domain Layer (Models, CompatibilityCalculator, ExpenseSplitCalculator, Repository Interfaces)"]
        DATA["Data Layer (Repository Impls, Room Cache, DataStore, Image Compressor)"]
    end

    subgraph Cloud["Backend Services (Free Tier)"]
        SB_AUTH["Supabase Auth (Email/Pass + Google)"]
        SB_DB["Supabase PostgreSQL + RLS + Triggers"]
        SB_RT["Supabase Realtime (WebSockets)"]
        SB_ST["Supabase Storage (Photos / IDs)"]
        FCM["Firebase Cloud Messaging (Android Push)"]
    end

    UI --> DOM
    DOM --> DATA
    DATA --> SB_AUTH
    DATA --> SB_DB
    DATA --> SB_RT
    DATA --> SB_ST
    DATA --> FCM
```

### 1.3 Proposed Android Package Structure

```text
Roomie/
├── docs/
│   ├── MARKET_RESEARCH.md
│   ├── FEATURES.md
│   └── IMPLEMENTATION_PLAN.md
├── backend/
│   └── supabase/
│       ├── migrations/
│       │   ├── 001_initial_schema.sql
│       │   ├── 002_triggers_and_functions.sql
│       │   └── 003_rls_and_storage.sql
│       ├── functions/
│       │   └── send-push-notification/        # Optional Edge Function for FCM
│       └── seed.sql                           # 25 profiles + 12 vacant rooms
└── android/                                   # Gradle Android Project
    ├── gradle/libs.versions.toml
    ├── app/src/main/java/com/roomie/app/
    │   ├── RoomieApplication.kt
    │   ├── MainActivity.kt
    │   ├── core/
    │   │   ├── theme/                         # Material 3 Color, Type, Theme
    │   │   ├── components/                    # Reusable chips, cards, badges, dialogs
    │   │   ├── network/                       # SupabaseClient, connectivity monitor
    │   │   ├── media/                         # Image picker + JPEG/WebP compression
    │   │   └── util/                          # Date, currency (₹), UPI intent helper
    │   ├── navigation/                        # AppNavHost, Routes, BottomBar
    │   ├── domain/
    │   │   ├── model/                         # UserProfile, Lifestyle, Room, Match, Message, Expense...
    │   │   ├── engine/
    │   │   │   ├── CompatibilityCalculator.kt # Deterministic 5-pillar score + breakdown
    │   │   │   ├── ScamKeywordDetector.kt     # In-chat token/advance warning detector
    │   │   │   └── ExpenseSplitCalculator.kt  # Equal/custom splits + debt simplification
    │   │   └── repository/                    # Clean interfaces
    │   ├── data/
    │   │   ├── remote/                        # Supabase DTOs & data sources
    │   │   ├── local/                         # Room DB, DAOs, DataStore
    │   │   └── repository/                    # Concrete repository implementations
    │   └── feature/
    │       ├── auth/                          # Welcome, Login, SignUp, Onboarding Wizard
    │       ├── discover/                      # Swipe Deck, List View, Filters, Profile Detail
    │       ├── rooms/                         # Explore Flats, Room Detail, Post Room, Applicants
    │       ├── matches/                       # Matches List, Realtime Chat, Meetup Card
    │       ├── dashboard/                     # Flat Workspace, Expense Splitter, Rules, Move-in
    │       ├── profile/                       # Self Profile, Edit, Verification, Safety Center
    │       └── wishlist/                      # Saved Profiles & Saved Rooms
    └── app/src/test/java/com/roomie/app/
        └── domain/engine/                     # Unit tests for scoring, splits, scam detector
```

### 1.4 Visual Design Direction (Material 3)

- **Palette:** Warm Terracotta primary (`#D95D39`) + Deep Forest Teal secondary (`#0F6B5B`) on Warm Alabaster surface (`#FAF8F5`) for Light Mode; Slate Charcoal (`#141619`) for Dark Mode.
- **Semantic Compatibility Badges:**
  - High Match (`>= 80%`) / Great Match pill: Emerald (`#15803D` on `#DCFCE7`)
  - Moderate (`60–79%`) / Good to Discuss pill: Amber (`#B45309` on `#FEF3C7`)
  - Heads Up (`< 60%`) / Friction pill: Rose (`#B91C1C` on `#FEE2E2`)
- **Typography:** `Plus Jakarta Sans` (headings/numbers) + `Inter` (body/chips) bundled in `res/font/`.

---

## 2. Relational Database Schema Overview (Supabase PostgreSQL)

```mermaid
erDiagram
    users_profiles ||--|| lifestyle_preferences : has
    users_profiles ||--o{ swipes : performs
    users_profiles ||--o{ matches : participates
    users_profiles ||--o{ rooms : hosts
    rooms ||--o{ room_requests : receives
    matches ||--o{ messages : contains
    users_profiles ||--o{ wishlists : saves
    users_profiles ||--o{ blocks : creates
    users_profiles ||--o{ reports : files
    flat_groups ||--o{ flat_members : has
    flat_groups ||--o{ expenses : tracks
    expenses ||--o{ expense_splits : divides
    flat_groups ||--o{ house_rules_items : defines
    flat_groups ||--o{ move_in_items : tracks
```

### Core Tables Summary
1. **`users_profiles`**: `id (UUID PK -> auth.users)`, `full_name`, `dob`, `gender`, `bio`, `occupation_type (STUDENT|WORKING)`, `organization_name`, `intent (LOOKING_FOR_ROOM|HAVE_A_ROOM|TEAM_UP)`, `city`, `preferred_localities (text[])`, `budget_min`, `budget_max`, `move_in_timeline`, `languages (text[])`, `photo_urls (text[])`, `upi_id`, `is_paused`, `women_only_mode`, `email_verified_badge`, `id_verification_status (NONE|PENDING|VERIFIED|REJECTED)`, `emergency_contact_name`, `emergency_contact_phone`, `fcm_token`, `last_active_at`, `created_at`.
2. **`lifestyle_preferences`**: `user_id (PK/FK)`, `food_pref`, `non_veg_at_home_allowed`, `smoking`, `drinking`, `sleep_schedule`, `cleanliness_level (1..5)`, `work_routine`, `social_energy`, `guest_policy`, `pet_pref`, `preferred_roommate_gender`, `interests (text[])`, `prompts (jsonb)`, `dealbreakers (jsonb)`.
3. **`swipes`**: `id`, `swiper_id`, `target_id`, `direction (LIKE|PASS)`, `created_at` — `UNIQUE(swiper_id, target_id)`.
4. **`matches`**: `id`, `user_a_id`, `user_b_id` (canonical order `user_a_id < user_b_id`), `source (SWIPE|ROOM_REQUEST)`, `room_id (nullable)`, `compatibility_score`, `status (ACTIVE|UNMATCHED)`, `created_at`, `last_message_at`.
5. **`rooms`**: `id`, `host_id`, `title`, `description`, `city`, `locality`, `monthly_rent`, `security_deposit`, `maintenance_monthly`, `brokerage (default 0)`, `property_type`, `room_type`, `furnishing`, `available_from`, `amenities (text[])`, `house_rules (jsonb)`, `photo_urls (text[])`, `gender_preference`, `status (AVAILABLE|FILLED)`, `created_at`.
6. **`room_requests`**: `id`, `room_id`, `seeker_id`, `intro_note`, `status (PENDING|ACCEPTED|DECLINED)`, `created_at`.
7. **`messages`**: `id`, `match_id`, `sender_id`, `message_type (TEXT|IMAGE|MEETUP_CARD)`, `body`, `media_url`, `meetup_payload (jsonb)`, `is_read`, `created_at`.
8. **`wishlists`**: `id`, `user_id`, `target_type (PROFILE|ROOM)`, `target_id`, `created_at` — `UNIQUE(user_id, target_type, target_id)`.
9. **`blocks` & `reports` & `verification_requests`**: Safety, moderation, and ID upload review metadata.
10. **`flat_groups`, `flat_members`, `expenses`, `expense_splits`, `house_rules_items`, `move_in_items`**: Shared-Living Dashboard data.

---

## 3. Step-by-Step Phase-by-Phase Execution Plan

---

### Phase 0: Environment Setup, Project Scaffolding & Design System
**Target Effort:** Days 1–3 (Week 1)  
**Goal:** A clean, compiling Android Compose project with DI, navigation shell, Material 3 design system, and working emulator run loop.

#### Steps
1. **Configure Local JDK & Android Environment (Machine-Specific Check):**
   - Note: This machine defaults to JDK 26, while Android Gradle Plugin requires **JDK 17** (already installed at `/opt/homebrew/Cellar/openjdk@17/17.0.20.1/libexec/openjdk.jdk/Contents/Home`).
   - Export `ANDROID_HOME=~/Library/Android/sdk` and configure Gradle's `org.gradle.java.home` (or `jvmToolchain(17)`) so builds always use OpenJDK 17 cleanly.
   - Verify an Android Virtual Device (API 34 or 35) via `android emulator list` (or create one with `android emulator create`).
2. **Scaffold Android Project:**
   - Create project under `/Users/vishnu/Desktop/Desktop/Workspace/FreeLancing/Roomie/android` using `android create` (or clean Gradle Kotlin DSL setup) with `applicationId = "com.roomie.app"`, `minSdk = 26`, `compileSdk = 35`, `targetSdk = 35`.
3. **Configure Version Catalog (`gradle/libs.versions.toml`):**
   - Add Jetpack Compose BOM + Material 3 + Material Icons Extended, Navigation Compose, Lifecycle/ViewModel Compose, Hilt + KSP, Room, DataStore, Coil 3, Kotlinx Serialization, Supabase-KT (`auth-kt`, `postgrest-kt`, `realtime-kt`, `storage-kt`) + Ktor OkHttp engine, Firebase BOM + Messaging, JUnit + Coroutines Test + Turbine.
4. **Secrets & BuildConfig Hygiene:**
   - Read `SUPABASE_URL`, `SUPABASE_ANON_KEY`, and `GOOGLE_WEB_CLIENT_ID` from `local.properties` into `BuildConfig`.
   - Create `local.properties.example` and update `.gitignore` so keys and `google-services.json` are never committed accidentally.
5. **Build Material 3 Design System & Core UI Kit (`core/theme/`, `core/components/`):**
   - Define Light/Dark palettes, bundled fonts, spacing tokens, and reusable composables: `RoomieTopBar`, `RoomiePrimaryButton`, `CompatibilityPill`, `LifestyleChip`, `VerificationBadge`, `RoomieEmptyState`, `RoomieLoadingShimmer`, `RoomieErrorBanner`.
6. **Build Navigation Shell (`navigation/`):**
   - Wire type-safe routes for `AuthGraph` (`Welcome`, `Login`, `SignUp`, `Onboarding`) and `MainGraph` with bottom navigation tabs (`Discover`, `Flats`, `Matches`, `Dashboard`, `Profile`).

#### Phase 0 Exit Gate (Definition of Done)
- `./gradlew assembleDebug` succeeds with JDK 17.
- `android run` launches the app on the emulator.
- All 5 bottom navigation tabs render placeholder screens cleanly in both Light and Dark mode.

---

### Phase 1: Backend Schema, RLS Policies, Seed Data & Domain Contracts
**Target Effort:** Days 4–6 (Week 1)  
**Goal:** Live Supabase backend with relational tables, automatic mutual-match trigger, storage buckets, realistic Indian seed dataset, and Android repository contracts.

#### Steps
1. **Create Supabase Project & Storage Buckets:**
   - Provision free-tier Supabase project (Mumbai `ap-south-1` region for low latency in India).
   - Create buckets: `profile-photos` (public read, owner write), `room-photos` (public read, owner write), `chat-media` (signed/authenticated access), `verification-ids` (private bucket).
2. **Write & Apply SQL Migrations (`backend/supabase/migrations/`):**
   - `001_initial_schema.sql`: Create all tables, enums/check constraints, foreign keys, and indexes (e.g., index on `(city, is_paused)` for fast discovery queries, `(match_id, created_at)` for chat pagination).
   - `002_triggers_and_functions.sql`:
     - **Reciprocal Swipe Trigger (`on_swipe_insert`):** When User A inserts `LIKE` on User B, automatically check if User B already `LIKE`d User A; if yes, insert canonical row into `matches` (`LEAST(a,b), GREATEST(a,b)`) with `ON CONFLICT DO NOTHING`.
     - **Accept Room Request RPC (`accept_room_request(request_id)`):** Atomically marks `room_requests.status = 'ACCEPTED'` and creates/returns the `matches` record.
     - **Update `last_message_at` Trigger:** Updates parent `matches.last_message_at` on each new message so Matches list always sorts by latest activity.
   - `003_rls_and_storage.sql`: Row-Level Security policies ensuring users can only edit their own profile/rooms, read messages only in their own matches, enforce Women-Only visibility rules, and exclude blocked users.
3. **Create Seed Dataset (`backend/supabase/seed.sql`):**
   - Seed **25 realistic student & young-professional profiles** across **Kochi (8), Bengaluru (8), Chennai (5), Hyderabad (4)** spanning all 3 intents (*Looking for Room*, *Have a Room*, *Team Up*), diverse lifestyle combos, and realistic avatars.
   - Seed **12 vacant rooms** linked to seeded `HAVE_A_ROOM` hosts with realistic Indian rents (₹6,500–₹18,000), deposits, amenities, and rules.
   - Include 2 pre-configured demo login accounts (e.g., `ananya.demo@roomie.app` and `arjun.demo@roomie.app`) for instant OJT presentations.
4. **Define Android Domain Models & Repository Interfaces:**
   - Implement clean Kotlin data classes in `domain/model/` and interfaces in `domain/repository/` (`AuthRepository`, `ProfileRepository`, `DiscoveryRepository`, `RoomRepository`, `ChatRepository`, `DashboardRepository`, `SafetyRepository`).
   - Wire Hilt `@Module` bindings + `SupabaseClientProvider`.

#### Phase 1 Exit Gate
- SQL migrations and `seed.sql` execute cleanly on Supabase with zero errors.
- Smoke test in Android verifies fetching seeded profiles and rooms from Supabase into `Logcat` / debug preview.

---

### Phase 2: Authentication, 3-Intent Onboarding & Profile Management
**Target Effort:** Days 7–11 (Week 2)  
**Features Covered:** `F1.1`, `F1.2`, `F1.3`, `F2.1`, `F2.2`, `F2.3`  
**Goal:** Complete user signup/login, guided 5-step onboarding wizard, photo upload, and self-profile management.

#### Steps
1. **Authentication Flow (`feature/auth/`):**
   - Build `WelcomeScreen` (value proposition carousel + Get Started / Login CTAs).
   - Build `LoginScreen` and `SignUpScreen` (Email + Password validation, Forgot Password dialog, Google Sign-In via Android `CredentialManager` API).
   - Implement session gate in `MainActivity` / `RootViewModel`: Unauthenticated → `Welcome`; Authenticated without completed profile → `Onboarding`; Completed → `MainGraph`.
2. **Image Picker & Compression Utility (`core/media/ImageCompressor.kt`):**
   - Use Android Photo Picker (`PickVisualMedia` / `PickMultipleVisualMedia`, no scary storage permissions required on Android 13+).
   - Resize images to max 1080px edge, compress JPEG/WebP (`quality = 80`, target `< 300 KB`), strip EXIF metadata, upload to Supabase Storage, return public URL.
3. **5-Step Guided Onboarding Wizard (`OnboardingScreen.kt` + `OnboardingViewModel.kt`):**
   - Progress stepper with Back/Next navigation and state preserved across rotation:
     - **Step 1 (Identity):** Full Name, Date of Birth picker (enforces `age >= 18`), Gender, 1–5 Profile Photos.
     - **Step 2 (Intent):** Visual cards for *Looking for a Room*, *Have a Room*, or *Team Up*.
     - **Step 3 (Location & Budget):** City dropdown (Kochi, Bengaluru, Chennai, Hyderabad), Locality multi-select chips, Monthly Budget range slider (`₹3,000 – ₹40,000`), Move-in Timeline, Occupation (College/Workplace name).
     - **Step 4 (Lifestyle & Dealbreakers):** Interactive chips for Food + Non-Veg at Home, Smoking, Drinking, Sleep Schedule, Cleanliness (1–5 slider with labels), Work/College Routine, Social Energy, Guests, Pets, Gender Preference + toggle switches for strict **Dealbreakers**.
     - **Step 5 (Personality & Bio):** Hobby/Interest tag chips + select & answer 2 Living Prompts + short Bio → Save atomically to `users_profiles` and `lifestyle_preferences`.
4. **Profile Tab (`feature/profile/`):**
   - Build `ProfileScreen`: User header with photo, verification badges, intent chip, Profile Completeness bar, "Preview My Card" modal, Edit Profile / Edit Lifestyle screens, **"Pause Profile / Found a Flatmate"** toggle (`is_paused`), and Sign Out button.

#### Phase 2 Exit Gate
- Full flow tested on emulator: Sign Up → 18+ age validation works → complete all 5 steps → upload photo → land on Main Tabs → force-close & relaunch app restores session cleanly → Edit Profile & Pause toggle persist in Supabase.

---

### Phase 3: Transparent Compatibility Engine & Unit Test Suite
**Target Effort:** Days 12–14 (Week 2–3)  
**Features Covered:** `F3.1`, `F3.2`, `F3.3`  
**Goal:** Deterministic, explainable matching algorithm verified by comprehensive automated unit tests.

#### Steps
1. **Implement `CompatibilityCalculator.kt` (`domain/engine/`):**
   - **Stage 1 — Mutual Hard Dealbreaker Evaluation:**
     - City mismatch → disqualified.
     - Zero budget overlap (`max(a.min, b.min) > min(a.max, b.max)`) → disqualified (with optional ₹2,000 soft buffer if user relaxes filters).
     - Mutual Gender / Women-Only preference conflict → disqualified.
     - Explicit user-toggled dealbreakers (e.g., *Strict Non-Smoker*, *Strict Pure Veg Kitchen*, *No Pets*) → disqualified.
   - **Stage 2 — 5-Pillar Weighted Score (`0–100`):**
     - **Sleep & Work Routine (25%):** Similarity distance between sleep chronotypes (`EARLY_BIRD`, `FLEXIBLE`, `NIGHT_OWL`, `SHIFT`) + WFH/office quiet-hour alignment.
     - **Cleanliness & Kitchen (25%):** `1 - abs(a.cleanliness - b.cleanliness) / 4.0` combined with kitchen/non-veg-at-home alignment.
     - **Social Energy & Guests (20%):** Introvert/Ambivert/Extrovert distance + guest policy compatibility.
     - **Food, Smoking & Drinking (15%):** Categorical affinity matrix for dietary and smoking/drinking habits.
     - **Budget, Locality & Shared Interests (15%):** Overlapping preferred localities + budget overlap ratio + Jaccard overlap of hobby tags.
   - **Stage 3 — Explainable Breakdown & Icebreakers:**
     - Return `CompatibilityResult(score: Int, passedDealbreakers: Boolean, greatMatches: List<String>, discussPoints: List<String>, headsUpPoints: List<String>, suggestedIcebreakers: List<String>)`.
2. **Build `CompatibilityBreakdownCard` UI Component:**
   - Displays circular/pill score badge (`92% Compatible`) + expandable grouped list of 🟢 Great Matches, 🟡 Good to Discuss, and 🔴 Heads Up traits.
   - Add Compose `@Preview` variants (`HighMatchPreview`, `MediumMatchPreview`, `LowMatchPreview`) and inspect visually using Compose Preview / emulator.
3. **Write Unit Test Suite (`CompatibilityCalculatorTest.kt`):**
   - Test identical profiles (`>= 95–100%`), opposite lifestyles (`< 45%`), strict smoking/veg/Women-Only dealbreaker rejection, non-overlapping budget rejection, partial locality overlap, and icebreaker generation.

#### Phase 3 Exit Gate
- `./gradlew testDebugUnitTest` passes 100% of compatibility test cases.
- Breakdown card renders cleanly with zero layout truncation on small and large Android screen widths.

---

### Phase 4: Discover Tab — Swipe Deck, List View, Filters & Wishlist
**Target Effort:** Days 15–20 (Week 3)  
**Features Covered:** `F4.1`, `F4.2`, `F4.3`, `F4.4`  
**Goal:** Engaging, bug-free roommate discovery with swipe gestures, list toggle, filters, wishlist, and live match detection.

#### Steps
1. **Discovery Query & Ranking Pipeline (`DiscoveryRepositoryImpl`):**
   - Fetch active (`is_paused = false`), non-blocked, non-swiped candidates in selected city matching complementary intents:
     - `LOOKING_FOR_ROOM` → sees `HAVE_A_ROOM` + `TEAM_UP`.
     - `HAVE_A_ROOM` → sees `LOOKING_FOR_ROOM`.
     - `TEAM_UP` → sees `TEAM_UP` + `LOOKING_FOR_ROOM`.
   - Run `CompatibilityCalculator` on candidate list, filter out failed dealbreakers, sort by `score DESC` (or user-selected sort).
2. **Custom Compose Swipe Deck (`SwipeableProfileCard.kt`):**
   - Use `pointerInput` / `detectDragGestures` + `Animatable` for smooth horizontal drag, tilt rotation (`±12°`), progressive `INTERESTED` (green) / `SKIP` (red) corner stamps, threshold release physics, and spring snap-back.
   - Card layout: Full-bleed photo pager (tap left/right to cycle photos), gradient scrim, Name + Age + Verification badge, Compatibility % pill, Occupation/College, Locality + Budget, top 3 lifestyle chips.
   - Bottom action row: **Undo** (pops last `PASS` from local session stack and deletes recent `PASS` row), **Pass (X)**, **Bookmark (Save)**, **Like (Heart)**.
3. **Swipe ↔ List View Switcher & Full Profile Detail Screen:**
   - Top toggle switches between Swipe Deck and `LazyColumn` List View with sort chip (*Best Match*, *Lowest Budget*, *Newest*).
   - Tapping any card opens `CandidateDetailScreen` showing full photo gallery, Bio, 2 Living Prompts, all Lifestyle chips, Interests, full `CompatibilityBreakdownCard`, and Report/Block overflow menu.
4. **Filter Modal Bottom Sheet (`DiscoverFilterSheet.kt`):**
   - Filter by City, Localities, Budget range slider, Intent, Gender preference, Food, Smoking, Verified Only toggle, and Minimum Compatibility % slider.
   - Graceful empty state with 1-tap **"Reset / Broaden Filters"** CTA if zero matches remain.
5. **Wishlist / Saved Screen (`feature/wishlist/`):**
   - Segmented tabs: **Saved Profiles** and **Saved Rooms** backed by `wishlists` table with instant bookmark toggle synced across Discover & Explore Flats.
6. **Reciprocal Match Dialog (`MatchCelebrationDialog.kt`):**
   - After inserting `LIKE`, query/receive match result; if mutual match occurred, display celebratory modal with both avatars, Compatibility %, and **"Send a Message"** / **"Keep Swiping"** actions.

#### Phase 4 Exit Gate
- Smooth 60fps swiping verified on emulator; Undo restores skipped card; switching Swipe ↔ List preserves filters; mutual swipe between Demo User A and Demo User B displays the Match modal immediately.

---

### Phase 5: Explore Flats — Vacant Room Listings & Applicant Flow
**Target Effort:** Days 21–25 (Week 4)  
**Features Covered:** `F5.1`, `F5.2`, `F5.3`, `F5.4`  
**Goal:** Complete room marketplace tightly linked to flatmate compatibility.

#### Steps
1. **Explore Flats Feed (`ExploreFlatsScreen.kt`):**
   - `LazyColumn` of available rooms (`status = 'AVAILABLE'`) filtered by City, Locality, Rent range, Room Type, Furnishing, Gender Preference, and Amenities.
   - Every room card computes and displays **Host Compatibility %** (`"89% match with Arjun"`) alongside cover photo, rent (`₹9,500/mo`), `₹0 Brokerage` badge, room type, and bookmark icon.
   - Floating Action Button (`+ Post a Room`) opens the Listing Wizard.
2. **Room Detail Screen (`RoomDetailScreen.kt`):**
   - Horizontal image pager with dot indicator, rent/deposit/maintenance breakdown card, amenities chip grid, society & house rules section, embedded **Meet Your Future Flatmate** card (host photo, bio, compatibility breakdown, tap to view full host profile).
   - Bottom CTA bar: Save button + **"Request to Match"** button (opens quick bottom sheet to add an optional 1-line intro note → inserts into `room_requests`).
3. **Post / Edit Vacant Room Wizard (`PostRoomScreen.kt`):**
   - Multi-photo picker (2–6 compressed photos uploaded to `room-photos`), Title, City & Locality, Monthly Rent, Security Deposit, Monthly Maintenance, Room Type, Property Type, Furnishing, Available From date, Amenities multi-select, House Rules toggles, Gender Preference.
   - Manage My Listings view: Edit room details or tap **"Mark Room Filled"** (`status = 'FILLED'`), hiding it from Explore Flats.
4. **Host Applicants Inbox (`RoomApplicantsScreen.kt`):**
   - Shows all seekers who requested the host's room, sorted by **Compatibility % DESC**, displaying seeker's intro note and profile link.
   - Host taps **Accept** (calls `accept_room_request` RPC → creates Match → unlocks Chat) or **Decline**.

#### Phase 5 Exit Gate
- Host posts a new room with 3 photos → Seeker sees it in Explore Flats with accurate Compatibility % → Seeker sends request with note → Host accepts → Match is created and both appear in Matches tab.

---

### Phase 6: Matches, Real-Time Chat, Anti-Scam Banner & Meetup Scheduler
**Target Effort:** Days 26–30 (Week 4–5)  
**Features Covered:** `F6.1`, `F6.2`, `F6.3`, `F6.4`, `F6.5`  
**Goal:** Real-time 1:1 chat with roommate-specific safety and scheduling tools.

#### Steps
1. **Matches Inbox (`MatchesScreen.kt`):**
   - Top horizontal row: **New Matches** (avatar + green compatibility pill + first name) with no messages yet.
   - Main list: Active conversations sorted by `last_message_at DESC`, showing avatar, name, room tag (if matched via listing), message preview, relative timestamp, and unread indicator.
2. **Real-Time 1:1 Chat (`ChatScreen.kt` + `ChatViewModel.kt`):**
   - Load message history (paginated `LIMIT 50` ordered by `created_at`) + subscribe to Supabase Realtime `postgresChangeFlow<PostgresAction.Insert>` filtered by `match_id`.
   - Support optimistic message display (sending state → confirmed), auto-scroll to newest message, proper keyboard `imePadding()` handling, and mark-as-read on open.
   - **Image Messages:** Pick & compress image → upload to `chat-media` → render tappable full-screen image bubble.
   - **Smart Icebreakers:** When `messages.isEmpty()`, render 3 tappable prompt chips generated by `CompatibilityCalculator` (e.g., *"Hey! Saw we're both night owls — what's your WFH routine like?"*); tapping populates or sends immediately.
3. **In-Chat Anti-Scam Safety Banner (`ScamKeywordDetector.kt` + Unit Tests):**
   - Pure Kotlin regex detector checking incoming/outgoing messages for scam risk phrases (`token`, `advance`, `upi`, `gpay`, `phonepe`, `paytm`, `booking amount`, `transfer deposit`, `send money`).
   - When triggered in a conversation, pin a non-intrusive amber warning card at the top of the chat: *"Safety Tip: Never pay token money or deposits before visiting the flat in person."*
4. **Structured Flat-Visit / Meetup Card (`MeetupCardBubble.kt`):**
   - Calendar icon next to chat input opens **Propose Meetup** bottom sheet: Type (*Public Coffee Meet* or *In-Person Flat Visit*), Date picker, Time picker, Place/Landmark text.
   - Sends `message_type = 'MEETUP_CARD'` with JSON payload `{type, date, time, location, status: 'PROPOSED'}`.
   - Recipient sees **Accept / Decline** buttons directly on the chat bubble; updating status syncs live. Once `ACCEPTED`, card displays a **"Share Visit Safely"** button (wired in Phase 7).
5. **Unmatch Option:**
   - Top-bar overflow menu allows Unmatching (sets `matches.status = 'UNMATCHED'` and removes from inbox).

#### Phase 6 Exit Gate
- Live chat verified between 2 test sessions: messages arrive in real time, image upload renders cleanly, typing `"pay token advance"` displays the safety banner, meetup card Accept/Decline syncs across devices.

---

### Phase 7: Lightweight Trust & Safety + Push Notifications
**Target Effort:** Days 31–34 (Week 5)  
**Features Covered:** `F7.1`, `F7.2`, `F7.3`, `F7.4`, `F9.2`  
**Goal:** Practical safety layer tailored for Indian renters + background Android notifications.

#### Steps
1. **Lightweight Verification Badges (`VerificationScreen.kt`):**
   - **Campus / Work Email Badge:** User enters `.edu` / `.ac.in` or corporate email (rejects generic `@gmail.com`/`@yahoo.com` for work badge); sends 6-digit OTP (via Supabase email/Edge Function or demo OTP flow) → sets `email_verified_badge = true` and displays verified institution domain.
   - **ID Verification Upload:** User uploads masked Student ID / College Card / Govt ID photo to private `verification-ids` bucket → creates row in `verification_requests` (`status = 'PENDING'`). Badge displays *Pending Review* until approved (supports simple Admin toggle in Phase 9 / Supabase Studio).
2. **Women-Only Safety Mode:**
   - Toggle visible in Profile/Safety Settings for female users (`women_only_mode = true`).
   - Enforced in both `DiscoveryRepository` queries and `CompatibilityCalculator` so profiles/rooms remain strictly female-to-female.
3. **Report & Block Workflows (`SafetyDialogs.kt`):**
   - Reusable **Report Bottom Sheet** triggered from Candidate Profile, Room Detail, and Chat overflow menu: Reasons (*Suspected Broker*, *Scam / Asked for Advance*, *Fake Profile*, *Harassment*, *Other*) + optional details → inserts into `reports`.
   - **Block User** confirmation dialog → inserts into `blocks`, immediately closes active chat, and excludes user from all queries. Include a **Blocked Users** list in Settings allowing unblock.
4. **Emergency Contact & Safe Flat-Visit Share (`SafetyCenterScreen.kt`):**
   - Form to save 1 Trusted Emergency Contact (Name + Phone).
   - Tapping **"Share Visit Safely"** on any accepted Meetup Card formats a structured message (*"Roomie Safe Visit Check-In: Meeting [Name] for [Flat Visit] at [Location] on [Date] at [Time]"*) and launches Android native `Intent.ACTION_SEND` (WhatsApp/SMS).
   - Safety Center includes 1-tap `Intent.ACTION_DIAL` buttons for **112 (National Emergency)** and **181 (Women's Helpline)** plus concise rental-safety tips.
5. **Firebase Cloud Messaging (FCM) Push Notifications:**
   - Add `google-services.json`, implement `RoomieFirebaseMessagingService`, request `POST_NOTIFICATIONS` runtime permission on Android 13+ (API 33+), store device token in `users_profiles.fcm_token`.
   - Create notification channels (`matches`, `chat`, `flat_dashboard`) and deep-link taps directly to the relevant Match Chat or Dashboard screen.
   - Wire lightweight trigger (Supabase Database Webhook → Edge Function calling FCM HTTP v1 API) for New Match, New Message, Visit Request, and New Flat Expense.

#### Phase 7 Exit Gate
- Blocked user disappears immediately from Discover, Explore Flats, and Matches.
- Women-Only mode hides male profiles and hides user from male test account.
- Safe Visit Share opens Android Share Sheet with full visit details; `112`/`181` dialer intents open cleanly.
- Push notification arrives on backgrounded emulator when another account sends a chat message.

---

### Phase 8: Flat Dashboard — Shared-Living Mini-OS
**Target Effort:** Days 35–40 (Week 6)  
**Features Covered:** `F8.1`, `F8.2`, `F8.3`, `F8.4`  
**Goal:** Post-match retention hub turning matched roommates into an active household workspace.

#### Steps
1. **Flat Workspace Setup (`DashboardScreen.kt`):**
   - Empty state offers two cards: **"Create My Flat"** (enter Flat Name, Locality, Monthly Rent → auto-generates 6-char Join Code like `RM-4K9A`) or **"Join Existing Flat"** (enter Join Code or accept invite from a matched roommate).
   - Active state displays Flat Header (Name, Member Avatars, Copy Join Code) + 3 clean sub-tabs: **Expenses**, **House Rules**, **Move-In**.
2. **Smart Expense Splitter + UPI Settle (`ExpenseSplitCalculator.kt` + `ExpensesTab.kt`):**
   - Implement pure Kotlin **Minimum-Cash-Flow Debt Simplification** algorithm + unit tests (`ExpenseSplitCalculatorTest.kt`):
     - Input: List of expenses (`paidBy`, `amount`, `splits`) + settled payments.
     - Output: Net balance per member + minimal list of `SettlementTransfer(fromUser, toUser, amount)`.
   - UI: Summary banner (*"You are owed ₹1,800"* or *"You owe Arjun ₹1,250"*), **"Settle Up"** list, category-badged expense history, and **+ Add Expense** modal (Title, Amount ₹, Category chips: *Rent / Electricity / Wi-Fi / Groceries / Maid / Cook / Water*, Paid By, Equal vs Custom exact split with live validation that custom splits sum to total).
   - **1-Tap UPI Deep-Link (`UpiIntentHelper.kt`):**
     - Construct `upi://pay?pa=<receiverUpi>&pn=<name>&am=<amount>&cu=INR&tn=Roomie+Flat+Expense`.
     - Launch via `Intent.ACTION_VIEW`; if no UPI app is installed (common on Android emulators), catch `ActivityNotFoundException` and display a polished fallback dialog showing receiver UPI ID with **Copy UPI ID** + **"Mark as Settled"** button.
3. **House Rules Agreement Checklist (`HouseRulesTab.kt`):**
   - Automatically seeded with 8 practical Indian flatmate rules when a flat is created (Quiet hours after 11 PM, Overnight guest notice, Kitchen cleaning within 2 hrs, Rent/utility split by 5th of month, Non-veg/kitchen agreement, Smoking policy, Shared supplies tracking, 30-day move-out notice).
   - Members can add/edit rules and tap **Agree**; each rule shows agreed member avatars and an **"All Agreed"** green check when unanimous.
4. **Move-In Checklist (`MoveInTab.kt`):**
   - Pre-seeded checklist with progress bar (`0/7 completed`):
     1. Rental Agreement signed & reviewed
     2. Security Deposit receipt recorded
     3. Move-in Furniture & Room Condition photos uploaded (supports attaching photos per item!)
     4. Wi-Fi & Electricity meter reading noted
     5. Tenant Police Verification submitted *(includes external browser links to official Kerala, Karnataka, Tamil Nadu, and Telangana police citizen portals)*
     6. Maid / Cook schedule & cost confirmed
     7. Society / Gate app (e.g., MyGate) registration done

#### Phase 8 Exit Gate
- `./gradlew testDebugUnitTest` passes 100% of `ExpenseSplitCalculatorTest` cases (equal, custom uneven splits, 3-way debt simplification, partial settlements).
- Two users in the same Flat Workspace see expenses, house rule agreements, and move-in checkoffs sync cleanly; UPI intent + emulator fallback both work without crashing.

---

### Phase 9: QA Polish, OJT Demo Readiness & Optional Stretch Goals
**Target Effort:** Days 41–50 (Weeks 7–8, depending on OJT timeline)  
**Features Covered:** `F9.1` (Demo Polish) + Optional Tier B Stretch Goals (`F2.4`, `F3.4`, `F4.5`, `F5.5`, `F6.6`, `F6.7`, `F8.5`, `F8.6`, `F9.3`)

#### 9.1 Mandatory Pre-Demo Hardening Checklist (Do Before Any Stretch Goal)
1. **UI/UX Polish:** Verify Dark Mode contrast, empty/loading/error states on every screen, smooth Compose transitions, no text clipping on small screens (360dp width), and clean keyboard avoidance.
2. **Reliability & Edge Cases:** Airplane-mode / offline banner test, rotation/process-death state check, image upload error retry, token expiry refresh check.
3. **Build Verification:** Generate signed release/demo APK (`./gradlew assembleRelease` with R8/ProGuard keep rules for Kotlinx Serialization & Supabase DTOs) and install on a real Android phone to verify smooth real-world performance.
4. **5-Minute OJT Viva Demo Script:**
   - Minute 1: Onboarding & 3-Intent selection → Show Compatibility Engine formula & live breakdown card.
   - Minute 2: Discover Swipe Deck + List Toggle + Filters → Mutual Match celebration dialog.
   - Minute 3: Explore Flats → Host Compatibility % on room card → Post Room / Request flow.
   - Minute 4: Real-Time Chat on 2 devices → Trigger Anti-Scam Banner + Propose/Accept Flat Visit + Safe Visit Share.
   - Minute 5: Flat Dashboard → Add Rent/Electricity split → Simplified Balance + UPI Settle + House Rules + Move-In Checklist.

#### 9.2 Modular Stretch Goals (Pick Only What Fits Remaining OJT Time)

| Order | Stretch Feature | Est. Effort | Implementation Notes |
| :---: | :--- | :---: | :--- |
| **1** | **Roommate Personality Quiz (`F2.4`) + Custom Score Weights (`F3.4`)** | 1–2 days | Add 8-question Compose quiz screen → compute Persona badge; add 3 priority sliders feeding dynamic weights into `CompatibilityCalculator`. |
| **2** | **Chore Rotation & Shared Shopping List (`F8.5`) + Share Room (`F5.5`)** | 2 days | Add 4th tab in Flat Dashboard backed by `flat_chores` and `flat_shopping_items` tables + Android `ACTION_SEND` on Room Detail. |
| **3** | **Minimal In-App Admin / Moderation Screen (`F9.3`)** | 2 days | Role flag `is_admin` on `users_profiles`; hidden Admin entry in Profile tab to approve pending ID verifications and review/ban reported accounts. |
| **4** | **Interactive Map Discovery (`F4.5`)** | 2–3 days | Add `osmdroid` (100% free OpenStreetMap, no billing card!) or Maps Compose showing room pins by locality coordinates (`lat`/`lng` on `rooms`). |
| **5** | **Roommate Groups / Squads (`F6.6`)** | 3–4 days | `squads` + `squad_members` tables (2–4 users), combined budget banner, group chat reusing `messages`, and shared room shortlist voting. |
| **6** | **Virtual Roommate Meet Video Call (`F6.7`)** | 2–3 days | Embed Jitsi Meet Android SDK or ZegoCloud/Agora free tier launched directly from Chat top bar with room ID `roomie-match-<matchId>`. |

---

## 4. Week-by-Week OJT Milestone Tracker

| Week | Phases | Key Milestone Delivered |
| :---: | :--- | :--- |
| **Week 1** | Phases 0 & 1 | Project compiles on emulator, Material 3 theme & 5 tabs live, Supabase DB + triggers + RLS + 25 seeded profiles/12 rooms live. |
| **Week 2** | Phases 2 & 3 | Full Auth + 5-step Onboarding + Profile management working; Compatibility Engine & unit tests passing 100%. |
| **Week 3** | Phase 4 | Swipe Deck, List View toggle, Filters, Wishlist, and live Mutual Match dialog working end-to-end. |
| **Week 4** | Phases 5 & 6 (start) | Explore Flats, Room Detail with Host Compatibility %, Post Room wizard, and Applicant Accept flow working. |
| **Week 5** | Phases 6 (finish) & 7 | Real-time 1:1 Chat, Icebreakers, Anti-Scam Banner, Meetup Card, Verification Badges, Women-Only Mode, Report/Block, Safe Visit Share, FCM Push. |
| **Week 6** | Phase 8 | Flat Dashboard live: Workspace join code, Expense Splitter + Debt Simplification + UPI Settle intent, House Rules, Move-in Checklist. |
| **Weeks 7–8** | Phase 9 | Full QA, Release APK on physical Android phone, Viva Demo Script + selected Stretch Goals. |

---

## 5. Immediate Next Step to Start Building

To kick off **Phase 0**, confirm:
1. Are you happy with **Kotlin + Jetpack Compose + Supabase (Free Tier) + FCM**, or would you rather swap the backend (for example, to Firebase Firestore or a local Go/Node backend)?
2. Should we begin **Phase 0** right now (scaffolding the Android project, pinning JDK 17, setting up Material 3 theme and the 5-tab app shell)?

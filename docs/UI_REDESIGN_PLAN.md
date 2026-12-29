# Project Roomie — Flagship UI/UX Redesign & 120fps Performance Implementation Plan

**Objective:** Transform Roomie from a basic Material template UI into a **flagship, agency-grade consumer mobile experience** inspired by the world's highest-craft apps (**Airbnb, Hinge, Bumble, Badi, CRED, Monzo, Apple Wallet**) — combining real warm editorial photography, bespoke typography, tactile spring motion, Double-Bezel surface depth, and **locked 60/120fps zero-delay Compose performance**.

**Platform:** Native Android (Kotlin 2.3 + Jetpack Compose + Material 3 Expressive)  
**Target Verification:** Every phase visually captured, interacted with, and frame-tested on `emulator-5554` before committing to `vishnums2k5/Roomie`.

---

## 1. Brutal Audit of Current UI (Why It Felt Basic)

Auditing the live emulator build against top consumer apps pinpoints **7 exact root causes**:

| # | Current Basic Pattern | Why It Looks Cheap / Dated | Flagship Replacement |
| :-: | :--- | :--- | :--- |
| **1** | Flat green/purple gradient cards with `"RP"` monogram & tiny bed icons | 65% of the screen is empty placeholder color; immediately screams student wireframe. | **Real warm editorial photography** (AI-generated photorealistic Indian portraits + sunlit modern apartments) bundled as pre-scaled `WebP` drawables loaded via Coil 3 `AsyncImage` (**0ms network latency, offline-proof**). |
| **2** | Default Android `FontFamily.SansSerif` (stock Roboto) everywhere | Generic OS feel; weak visual hierarchy between headings, prices, and metadata. | Bundled **`Plus Jakarta Sans`** (ExtraBold/Bold/SemiBold tight-tracked display & tabular numbers) + **`DM Sans`** (clean body/UI) + **`Instrument Serif`** (editorial hero moments) in `res/font/`. |
| **3** | Stock `TopAppBar` + clunky row of `FilterChip` rectangles + boxy `NavigationBar` | Wastes ~140dp vertically with generic 2022 Google Contacts chrome; crowds the swipe card. | **Integrated Editorial Header** (`Roomie` mark + live tappable `Kochi ▾` selector pill + circular utility buttons) + **Floating Translucent Island Bottom Nav** with spring-sliding active pill & haptic feedback. |
| **4** | Single-photo static swipe card with cramped truncated bottom text | No photo exploration, awkward `"Tap card for ..."` ellipsis, flat disconnected action buttons. | **Hinge/Bumble Story Swipe Card**: Multi-photo progress bars (tap left/right to browse Portrait + Room/Vibe), **Animated Radial Compatibility Gauge (`99%`)**, crisp non-truncating Bento highlight pill, and drag-reactive floating action buttons. |
| **5** | Uniform `1dp` bordered white cards on every screen | Flat monotonous boxes with no lighting depth or focal hierarchy. | **Double-Bezel (Doppelrand) Nested Surfaces** (outer tinted bezel + concentric inner core), tonal elevation separation, soft warm-tinted ambient shadows, and zero cluttered borders. |
| **6** | Basic text-list Flat OS & generic Chat bubbles | Flat OS looks like a plain form; Flat Visit card looks like a regular bordered box. | **CRED/Monzo Metallic Obsidian Flat Card**, **Canvas Category Spending Donut Chart**, **Apple Wallet-style Perforated Flat-Visit Ticket Pass**, and grouped chat bubbles with spring entrances. |
| **7** | Subcomposition & list-recycling bottlenecks (`BoxWithConstraints`, missing `contentType`, sync layout work) | Micro-stutters on fast scroll/tab switch; taps feel static without spring/haptic response. | **Google Compose 120fps Checklist**: Remove `BoxWithConstraints`, add `contentType` + `key` to all lazy lists, Coil 3 hardware-accelerated WebP decoding + memory pre-warming, `drawWithCache`, `graphicsLayer`-only animations, `Modifier.bouncyClick` spring + haptics, and persistent tab state. |

---

## 2. Flagship Visual Design System v2 ("Warm Modern Editorial")

### 2.1 Inspiration Matrix (Best-in-Class Reference per Surface)

| Roomie Surface | Primary Inspirations | Signature Patterns Adopted |
| :--- | :--- | :--- |
| **Welcome & Onboarding** | **Airbnb, Bumble, Arc** | Full-bleed atmospheric apartment photography hero, dark cinema gradient scrim, serif/grotesk editorial headline, sleek floating bottom auth sheet, tactile visual intent tiles. |
| **Discover (Swipe & List)** | **Hinge, Bumble, Badi** | Multi-photo story progress bars, drag-reactive floating action buttons, animated circular Compatibility Ring, Hinge-style warm living prompt cards, zero-truncation highlight strip. |
| **Explore Flats & Detail** | **Airbnb 2026, Badi** | Full-bleed `HorizontalPager` room photo carousels with morphing pill dots, overlapping circular Host Passport avatar + compatibility badge, Bento 4-tile transparent cost block, icon-paired amenity grid. |
| **Matches & Chat** | **Hinge, iMessage, Apple Wallet** | Match-ring horizontal carousel, grouped rounded message bubbles, live spring-animated Anti-Scam Shield, **Perforated Ticket-Stub Flat Visit Pass** with dashed divider & Safe Check-In CTA. |
| **Flat OS (Dashboard)** | **CRED, Monzo, Splitwise Pro** | Deep Obsidian-Emerald metallic hero flat card, interactive `drawWithCache` Spending Donut/Bar chart, crisp tabular-figure UPI settle cards, Flatmate Pact contract card, thumbnail Move-In Vault. |
| **Profile & Safety** | **Nothing OS, Apple Settings, Monzo** | Bento 2×2 stat tiles (Completeness Ring, Matches, Saved, Trust Tier), inset grouped settings surfaces, clean verification progress ladder, crisp emergency quick-dial strip. |

### 2.2 Upgraded Color Palette (Strict 2-Tone Editorial Restraint)

- **Light Mode — Editorial Porcelain:**
  - App Canvas: `#F6F3EE` (Warm Limestone Porcelain)
  - Outer Bezel / Grouped Trough: `#ECE7DF`
  - Primary Elevated Card Core: `#FFFFFF` (with subtle warm ambient shadow `#1C1917` @ 6%)
  - Primary Ink: `#141210` (>15:1 contrast) · Secondary Ink: `#635D56` (>5.5:1 contrast)
  - **Signature Brand Accent (Focal CTA / Heart / Highlights):** Sunset Coral-Terracotta `#E04A2B` (gradient partner `#F06A42`)
  - **Trust & Harmony Semantic Accent:** Deep Forest Emerald `#0B6E5B` (Soft Mint tint `#D7F5EB` / Dark ink `#064E3B`)
  - **Floating Nav Island (Light):** Deep Charcoal Obsidian `#181716` (translucent 94%) with Crisp White/Coral active capsule — high-contrast editorial floating dock!
- **Dark Mode — Obsidian Club (CRED-Inspired, Never Flat `#000000`):**
  - App Canvas: `#0D0E11`
  - Outer Bezel: `#15171C`
  - Card Core: `#1B1E24` with `1dp` `White @ 8%` glass edge refraction
  - Primary Ink: `#F5F2EC` · Secondary Ink: `#9E9990`
  - Luminous Coral `#FF6A4A` · Luminous Emerald `#34D399` · Warm Amber `#FBBF24`

### 2.3 Bundled Custom Typography (`res/font/` — 0ms Offline Load)

- **Display & Headings:** `Plus Jakarta Sans` (`ExtraBold 800`, `Bold 700`, `SemiBold 600`) — tight negative letter-spacing (`-0.6sp` on headlines, `-0.3sp` on titles) + `fontFeatureSettings = "tnum"` on all prices, scores, and ledger numbers.
- **Editorial Hero Accent:** `Instrument Serif` (Regular/Italic) — used selectively for 2 hero moments only: Welcome Screen headline & `"It's a Match"` celebration title.
- **UI Body & Micro-Labels:** `DM Sans` (`Regular 400`, `Medium 500`, `Bold 700`) — generous 1.4× line-height for effortless mobile scanning.

### 2.4 Tactile Motion & Haptics System (`RoomieMotion.kt`)

Following Google's **Material 3 Expressive Spring Physics** (`m3-motion-physics.md`):
- **`SpatialFast`:** `spring(dampingRatio = 0.72f, stiffness = 700f)` — button bounce, chip morph, heart pop, tab pill slide.
- **`SpatialDefault`:** `spring(dampingRatio = 0.78f, stiffness = 420f)` — swipe card snap-back, bottom sheet reveal, card expand.
- **`EffectsFast`:** `spring(dampingRatio = 1.0f, stiffness = 1200f)` — color & alpha shifts (zero overshoot).
- **`Modifier.bouncyClick`:** Deferred `graphicsLayer { scaleX = s; scaleY = s }` spring compression (`0.95f` on press) + `LocalHapticFeedback.current.performHapticFeedback(...)` so every single tap feels physically machined.

---

## 3. Zero-Delay 120fps Performance Architecture

Every single redesign commit must enforce these non-negotiable Compose performance standards:

1. **Instant Offline Photography (0ms Network Wait):**
   - Generate a curated pack of **photorealistic Indian lifestyle portraits (12 distinct portraits)** + **sunlit modern Indian apartment interiors (10 distinct rooms: bedrooms, balconies, kitchens, gated society lounges)** via Nano Banana (`image-generator`), downscale & compress to `WebP` (`~35–65 KB` each, `720×960` portrait / `840×560` room) inside `res/drawable-nodpi/`.
   - Render exclusively via **Coil 3 `AsyncImage(model = resId)`** with a singleton `ImageLoader` configured with 25% memory cache, RGB_565/hardware bitmaps, and background cache pre-warming in `RoomieApplication.onCreate()` → **instantaneous render, zero main-thread bitmap decoding, zero jank during fast flings**.
2. **Eliminate Subcomposition & Draw Allocations:**
   - Delete `BoxWithConstraints` from `RoomiePhoto`.
   - Replace all decorative `Canvas` composables with `Modifier.drawWithCache` (caches `Brush`, `Path`, `Shader` across frames).
3. **Zero-Recomposition Animations:**
   - Read ALL animated values (`offsetX`, `pressScale`, `arcProgress`, `navIndicatorOffset`) exclusively inside `graphicsLayer { ... }`, `offset { ... }`, or `drawWithCache` lambdas — never in composition scope.
4. **Virtualized List Recycling:**
   - Enforce primitive `key` + explicit `contentType` on EVERY `LazyColumn`, `LazyRow`, and `HorizontalPager`.
   - Replace small bounded chip rows (`<= 6` items like Cities) with plain `Row` + `horizontalScroll` instead of `LazyRow`.
   - Remove `@Immutable` from collection-holding feed models (`RoomieAppState`, `UserProfile`, `RoomListing`) so Kotlin 2.3 Strong Skipping Mode uses `O(1)` `===` checks instead of `O(N)` collection `.equals()`.
5. **Instant Tab Switching:**
   - Use `SaveableStateHolder` / `Crossfade` with preserved scroll states per tab + hoisted `StateFlow` collection at root so jumping between Discover, Flats, Matches, Flat OS, and Profile happens in **<16ms** without reloading or resetting scroll position!

---

## 4. Step-by-Step Phased Redesign Plan (7 Verified Phases)

---

### Redesign Phase R1: Editorial Asset Pack, Custom Google Fonts & Design System v2
**Goal:** Establish the premium typography, real photographic assets, Double-Bezel surface kit, Floating Island Nav Bar, and tactile motion/haptics primitives.

#### Steps
1. **Download & Bundle Fonts (`res/font/`):**
   - Bundle `plus_jakarta_sans_{regular,medium,semibold,bold,extrabold}.ttf`, `dm_sans_{regular,medium,bold}.ttf`, and `instrument_serif_regular.ttf` locally so typography loads in 0ms offline.
2. **Generate & Compress Curated Photography Pack (`res/drawable-nodpi/`):**
   - Generate warm, candid, natural-light Indian flatmate portraits (`avatar_f1..f6.webp`, `avatar_m1..m6.webp`) + modern Indian apartment/bedroom/balcony photos (`room_1..10.webp`) + cinematic Welcome Hero photo (`hero_living.webp`) using `image-generator`, compressed to compact `WebP` (`cwebp` / `sips` + Python Pillow).
   - Map all 25 seeded profiles and 12 seeded rooms in `RoomieSeedData.kt` to multi-photo arrays (e.g., 2–3 distinct photos per card!) using `roomie://res/<drawable_name>`.
3. **Upgrade Theme & Performance Primitives:**
   - Upgrade `Color.kt`, `Type.kt`, `Theme.kt` to the **Editorial Porcelain / Obsidian Club** palette + custom `RoomieFontFamily`.
   - Create `core/motion/RoomieMotion.kt`: `Modifier.bouncyClick`, M3 Expressive spring tokens, `HapticHelper`.
   - Rewrite `RoomiePhoto` (zero `BoxWithConstraints`!) backed by Coil 3 `AsyncImage` + hardware-accelerated `RoomieImageLoader` with startup pre-warming.
   - Build reusable flagship components: `DoubleBezelCard`, `CompatibilityRingGauge` (animated `drawWithCache` radial arc), `GlassPillBadge`, `RoomieFloatingNavBar` (floating dark obsidian island with spring-sliding indicator & unread badge), `RoomieEditorialHeader`.
   - Clean up `@Immutable` on collection-bearing feed models for Kotlin 2.3 Strong Skipping performance.

#### Exit Gate
- Build compiles with 0 warnings, `testDebugUnitTest` passes 100%.
- Emulator captures confirm crisp bundled fonts, floating dark island nav bar with spring animation, and instant zero-flicker photo loading.
- Commit & push `feat(ui-r1): upgrade typography, photorealistic WebP asset pack, Double-Bezel kit, and floating island nav`.

---

### Redesign Phase R2: Cinematic Welcome, Auth Sheet & Tactile Onboarding
**Goal:** Replace the crowded beige login screen with an unforgettable Airbnb/Bumble-grade first impression.

#### Steps
1. **Cinematic Welcome & Auth (`AuthScreens.kt`):**
   - Full-bleed sunlit apartment hero photography (`hero_living.webp`) with smooth atmospheric gradient fade into a sleek elevated **Bottom Auth Sheet Card** (rounded `32dp` top corners).
   - Editorial `Instrument Serif` + `Plus Jakarta Sans` headline (*"Find a flatmate you actually vibe with."*).
   - Compact **Quick Demo Strip** featuring real portrait avatars (`Ananya`, `Arjun`, `Meera`) as tappable circular pills instead of 3 bulky vertical rows!
   - Smooth `AnimatedContent` transition between Sign In and Create Account with bouncy CTA & inline validation.
2. **Upgraded 5-Step Onboarding (`OnboardingScreen.kt`):**
   - Segmented pill progress bar at top with spring fill animation.
   - Expressive large **Double-Bezel Intent Cards** with vibrant visual icons, tactile bounce on select, and smooth horizontal slide transitions (`AnimatedContent`) between steps.
   - Visual Cleanliness & Budget cards with big tabular numbers (`₹7,500 – ₹13,000`) and live compatibility preview on Step 5.

#### Exit Gate
- Visually verify Welcome Hero + Sign Up + Onboarding Steps 1–5 on `emulator-5554` in both Light & Dark mode; commit & push `feat(ui-r2): redesign cinematic Welcome, Auth sheet, and animated Onboarding`.

---

### Redesign Phase R3: Hinge/Bumble-Grade Discover Swipe Deck, List View & Match Celebration
**Goal:** Make the primary screen look like a Dribbble #1 featured mobile product — zero wasted chrome, full-bleed real photography, smooth 120fps physics.

#### Steps
1. **Integrated Editorial Top Header:**
   - Replace double-row top bar + raw `FilterChip` bar with a single sleek compact header: Custom Roomie logomark + tappable **`Kochi ▾`** city selector pill (opens polished City Picker sheet) + circular **List/Deck**, **Filter** (with active dot), and **Saved** glass/tinted buttons → frees **+85dp** so the hero swipe card dominates the viewport!
2. **Multi-Photo Story Swipe Card (`DiscoverScreen.kt`):**
   - Top **Story Progress Indicator Bars** (tap left/right edges to cycle smoothly between Portrait photo, Room/Lifestyle photo, and Living Prompt spotlight!).
   - Floating **Animated Radial Compatibility Gauge (`99%`)** at top-right + frosted glass Intent pill at top-left.
   - Multi-stop cinema scrim at bottom with crisp `Plus Jakarta Sans` typography, Verified blue/teal badge, clean non-truncating **Lifestyle Pill Strip**, and concise **1-line Top Match Insight** with chevron cue (*"View full breakdown"*).
   - **Drag-Reactive Floating Action Dock:** While dragging the card right/left, the Heart / Skip buttons dynamically scale and glow in real time via deferred `graphicsLayer` lambdas!
   - **Full-Screen Match Celebration Overlay:** Frosted dark backdrop + tilted colliding portrait cards + animated Compatibility Ring + **direct inline quick-reply input** ("Say hi to Sneha...") right inside the match screen!
3. **Upgraded List View & Breakdown Sheet:**
   - Rich horizontal-thumbnail Bento cards in List Mode (`key` + `contentType` everywhere).
   - Upgraded `CompatibilityBreakdownCard`: Adds **5 Visual Horizontal Pillar Bars** (*Sleep & Routine*, *Cleanliness*, *Social & Guests*, *Habits*, *Budget & Area*) above the Great Matches / Discuss / Heads Up lists!

#### Exit Gate
- Verify Discover Swipe Deck (photo story tap + drag physics + breakdown pillar bars + Match overlay + List view) on `emulator-5554`; commit & push `feat(ui-r3): redesign Discover with real photography, story swipe deck, radial gauge, and pillar bars`.

---

### Redesign Phase R4: Airbnb-Grade Explore Flats Marketplace & Room Detail
**Goal:** Elevate Explore Flats into an authentic Airbnb/Badi-quality apartment discovery flow.

#### Steps
1. **Airbnb-Style Multi-Photo Room Cards (`ExploreFlatsScreen.kt`):**
   - Full-bleed **`HorizontalPager`** photo gallery inside every room card (2–3 room photos: bedroom, balcony, living area) with animated morphing pill dots!
   - Floating top-left frosted **`₹0 Brokerage`** tag + top-right **spring-animated Heart/Bookmark** button.
   - Signature **Overlapping Host Passport Badge** anchored at bottom-left of the photo (host's real portrait avatar + `99%` emerald pill straddling the card seam!).
   - Clean crisp metadata below photo: Bold title, locality, icon-paired amenity strip, and bold tabular rent (`₹10,500` `/mo`) + deposit pill.
2. **Hero Room Detail Sheet & Polished Host Applicants:**
   - Full-bleed swipeable photo hero, 2×2 **Double-Bezel Cost Breakdown Grid**, icon-paired **Amenities Grid**, **Meet Your Future Flatmate** card with 5-pillar Compatibility Breakdown, and sticky frosted bottom CTA bar (*"₹10,500/mo · Request to Match"*).
   - Upgraded **My Flats & Applicants** cards with ranked Compatibility Rings and instant bouncy Accept/Decline actions.

#### Exit Gate
- Visually verify Explore Flats carousel cards, Room Detail sheet, Post Room wizard, and Host Applicants inbox on `emulator-5554`; commit & push `feat(ui-r4): redesign Explore Flats with Airbnb-style photo carousels and Host Passport cards`.

---

### Redesign Phase R5: Apple Messages + Wallet-Grade Matches & Chat
**Goal:** Make Matches & Chat feel deeply personal, safe, and tactile.

#### Steps
1. **Matches Inbox (`MatchesAndChatScreen.kt`):**
   - Horizontal **New Matches** strip with glowing Compatibility Ring borders around real portrait avatars + unread indicator pills.
   - Sleek hairline-separated conversation list with room context chips, bold unread preview, and crisp timestamps (`contentType` + `key`).
2. **Flagship Chat & Ticket-Stub Meetup Pass:**
   - Grouped rounded message bubbles (consecutive messages tighten inner corners like iMessage/WhatsApp 2026), warm subtle coral gradient on outgoing bubbles, smooth animated message insertion.
   - **Perforated Ticket-Stub Flat Visit Card (`drawWithCache`):** Styled like an **Apple Wallet / Airbnb Boarding Pass** with semicircular side notches, dashed tear line, bold Date/Time calendar badge, status chip, and prominent **"Share Visit Safely"** action!
   - Refined **Anti-Scam Safety Shield** card with crisp shield badge and smooth slide-in animation.
   - Floating pill composer bar with smooth IME motion.

#### Exit Gate
- Verify Matches Inbox, Chat bubbles, Ticket-Stub Meetup Pass, Smart Icebreakers, and Anti-Scam Shield on `emulator-5554`; commit & push `feat(ui-r5): redesign Matches inbox, grouped Chat bubbles, and Wallet-style Flat Visit Pass`.

---

### Redesign Phase R6: CRED + Monzo-Grade Flat OS Dashboard & Bento Profile / Safety
**Goal:** Give the Shared-Living Dashboard fintech polish and elevate Profile & Safety Center to iOS/Nothing-grade clarity.

#### Steps
1. **CRED/Monzo Flat OS (`FlatDashboardScreen.kt`):**
   - **Metallic Obsidian Hero Flat Card** (`drawWithCache` subtle radial emerald/coral ambient sheen + hairline glass border): Flat Name, Locality, big tabular **Your Net Balance** (`You owe ₹8,200` or `All Settled`), overlapping member portrait stack, and 1-tap Copy Join Code pill.
   - **Animated Category Spending Donut + Legend Bar (`drawWithCache`):** Visualizes Rent, Wi-Fi, Cook/Maid, Electricity proportions cleanly!
   - Crisp tabular-figure **Settlement Cards** with bold Coral **`Pay via UPI`** button + animated spring checkmark on settle.
   - **Flatmate Pact Card** (House Rules styled as a signed household pact with member portrait stamps & circular unanimity gauge) + **Visual Move-In Vault** with progress ring, attached photo previews, and one-tap state police verification links.
2. **Bento Profile & Safety Center (`ProfileScreen.kt`, `SafetyCenterScreen.kt`):**
   - Clean portrait hero header + **2×2 Bento Metric Tiles** (Profile Completeness Ring, Active Matches, Saved Wishlist, Trust Tier).
   - **3-Option Segmented Theme Control** (`System` / `Light` / `Dark`) + clean inset grouped settings rows.
   - Elevated Safety Center with visual Trust Ladder steps (Step 1 Campus/Work Email → Step 2 Masked ID → Step 3 Women-Only / Emergency Contact) and bold tactile Helpline cards (`112`, `181`, `1930`).

#### Exit Gate
- Verify Flat OS (Hero Card, Spending Donut, UPI Dialog, House Rules Pact, Move-In Vault), Profile Bento, and Safety Center in both Light & Dark Mode on `emulator-5554`; commit & push `feat(ui-r6): redesign Flat OS with CRED-style hero card, spending donut chart, and Bento Profile`.

---

### Redesign Phase R7: 120fps Performance Audit, Dark Mode Sweep & Final E2E Verification
**Goal:** Prove zero delay, zero visual defects, zero crashes, and 100% test pass across Light & Dark modes.

#### Steps
1. **Compose Performance Pass:**
   - Verify every `LazyColumn`/`LazyRow`/`HorizontalPager` has `key` + `contentType`, zero `BoxWithConstraints` in lists, deferred `graphicsLayer` animations, Coil pre-warming active, and tab state preserved across switches.
2. **Full Visual & Functional QA on `emulator-5554`:**
   - Capture & visually inspect **all 8 core screens** in **Light Mode AND Dark Mode** (Welcome, Onboarding, Discover Deck, Discover Breakdown, Explore Flats, Room Detail, Chat + Ticket Pass, Flat OS Expenses/Donut, Profile Bento, Safety Center).
   - Run `./gradlew testDebugUnitTest assembleDebug assembleRelease` (0 errors, 0 warnings, 100% unit tests passing) + verify `ZERO_CRASHES` in Logcat.
3. **Final Polish & Push:**
   - Update `design-system/roomie/MASTER.md` & `README.md` and push final verified commit to `vishnums2k5/Roomie`.

---

## 5. Expected Visual Transformation Summary

- **Before:** Generic stock Material template, muddy green `"RP"` placeholder gradients, stock Roboto font, boxy beige nav bar, flat bordered cards.
- **After:** Real warm Indian editorial photography (0ms offline WebP), bundled `Plus Jakarta Sans` + `DM Sans` + `Instrument Serif`, Floating Obsidian Island Nav Bar with spring physics & haptics, Multi-Photo Hinge Story Swipe Deck with animated Compatibility Ring & 5 Pillar Bars, Airbnb Photo-Carousel Flats with Host Passport badges, Apple Wallet-style Flat Visit Pass, and CRED/Monzo Flat OS Dashboard with interactive Spending Donut — all locked at **60/120fps with zero delay**.

# Roomie — Design System v2 ("Warm Modern Editorial" & "Obsidian Club")

**Project:** Roomie (Android-Only Kotlin + Jetpack Compose + Material 3 Expressive)  
**Design Personality:** Flagship consumer co-living experience inspired by Airbnb, Hinge, Bumble, CRED, Monzo, and Apple Wallet — combining real sunlit editorial photography, bundled custom typography, Double-Bezel surface depth, floating dark obsidian navigation, and locked 60/120fps Compose motion.  
**Active Project Skills:** `.agents/skills/{mobile-android-design, android-design-guidelines, material-3-expressive, edge-to-edge, compose-animations, compose-component-design, jetpack-compose-performance}`

---

## 1. Color System (Material 3 + `RoomieExtendedColors`)

Always reference `MaterialTheme.colorScheme.*` or `RoomieTheme.extendedColors.*` inside feature screens.

### Light Theme — Editorial Porcelain

| Role | Hex | Usage |
| :--- | :--- | :--- |
| `primary` / `coralAccent` | `#D94426` | Focal CTAs, Like heart, active icons, brand emblem (WCAG AA >= 4.6:1 with `#FFFFFF`) |
| `coralAccentBright` | `#F26A46` | Outgoing chat bubble gradient partner, nav active icon glow |
| `secondary` / `emeraldAccent` | `#0B6E5B` | Compatibility ring arcs, Trust badges, ₹0 Brokerage pills, settled states |
| `background` / `surface` | `#F6F3EE` | Warm Limestone Porcelain app canvas |
| `bezelOuter` | `#ECE6DD` | Double-Bezel outer trough & segmented pill rails |
| `cardCore` | `#FFFFFF` | Elevated inner card core with `hairlineBorder` (`#14141210`) |
| `onSurface` | `#141210` | Primary ink (>15:1 contrast) |
| `onSurfaceVariant` | `#615B54` | Secondary labels & metadata (>5.5:1 contrast) |
| `navIslandBg` | `#161514` | Floating dark obsidian bottom island dock |
| `obsidianSurface` | `#15171C` | Metallic hero cards (Flat OS hero card, Ticket-Stub Visit Pass header) |

### Dark Theme — Obsidian Club (Never Pure `#000000`)

| Role | Hex | Usage |
| :--- | :--- | :--- |
| `primary` / `coralAccent` | `#FF7A5C` | Luminous coral CTA with `#2C0800` high-contrast ink |
| `secondary` / `emeraldAccent` | `#34D399` | Luminous emerald rings, Verified badges, Unanimous pact borders |
| `background` / `surface` | `#0D0E12` | Deep layered obsidian canvas |
| `bezelOuter` | `#13151B` | Double-Bezel dark outer container |
| `cardCore` | `#1B1F27` | Elevated inner card core with `White @ 10%` glass hairline refraction |
| `navIslandBg` | `#181C26` | Floating obsidian island dock with `White @ 13%` rim |

---

## 2. Bundled Typography (`res/font/` — 0ms Offline Load)

- **Display & Headings (`RoomieFonts.Display`):** `Plus Jakarta Sans` (Regular 400 to ExtraBold 800) with tight display tracking (`-0.5sp` to `-1.1sp`) and `fontFeatureSettings = "tnum"` on all prices, scores, and balances.
- **UI Body (`RoomieFonts.Body`):** `DM Sans` (Regular 400 to Bold 700) for high-legibility mobile prose.
- **Editorial Hero Accent (`RoomieFonts.EditorialSerif`):** `Instrument Serif` (Regular & Italic), reserved exclusively for 2 hero moments (Welcome Screen tagline & full-screen `"It's a Match!"` celebration) plus Hinge-style living prompt quotes.

---

## 3. Core Component Kit (`core/components/`, `core/motion/`, `core/media/`)

- **`DoubleBezelCard`:** Concentric outer bezel (`26dp` outer, `4dp` inset) wrapping an elevated inner core (`22dp`, `0.75dp` hairline border).
- **`CompatibilityRingGauge`:** Animated radial arc drawn via `Modifier.drawWithCache` (zero nested `Canvas` nodes, animated sweep read strictly in draw phase).
- **`CompatibilityBreakdownCard`:** 5 animated horizontal Pillar Bars (`Sleep & Routine`, `Cleanliness & Kitchen`, `Social & Guests`, `Food & Habits`, `Budget & Area`) + Great Matches / Discuss / Heads Up pills.
- **`RoomieFloatingNavBar`:** Floating dark obsidian island bar above gesture insets with spring-animated active pill, crisp labels, unread counter dot, and tactile haptics.
- **`RoomiePhoto` + `RoomiePhotoCatalog`:** 21 pre-scaled offline WebP assets (`1.27 MB` total) in `res/drawable-nodpi/` decoded off-main-thread via Coil 3 `AsyncImage` with startup memory cache pre-warming.
- **`Modifier.roomieBouncyClick` (`RoomieMotion.kt`):** Material 3 Expressive spring press compression (`SpatialFast`, `dampingRatio = 0.72f`, `stiffness = 700f`) read exclusively inside `graphicsLayer` + haptic feedback.

---

## 4. 120fps Compose Performance & Navigation Rules

1. **Zero Subcomposition in Hot Paths:** No `BoxWithConstraints` or `Modifier.composed` in feeds or cards.
2. **Deferred Animated Reads:** All drag offsets, scales, rotations, and sweep angles read exclusively in `graphicsLayer`, `offset { ... }`, or `drawWithCache`.
3. **Strict Lazy Hygiene:** Every `LazyColumn`, `LazyRow`, and `HorizontalPager` declares explicit primitive `key` and `contentType`; bounded chip strips use standard `Row`.
4. **Kotlin 2.3 Strong Skipping:** Large collection-holding feed models (`RoomieAppState`, `UserProfile`, `RoomListing`, `FlatGroup`, `FlatExpense`) omit `@Immutable` to skip in `O(1)` via reference equality (`===`).
5. **Native Edge-to-Edge & Back Handling:** `enableEdgeToEdge()`, `adjustResize`, dynamic status/nav bar icon polarity, `SaveableStateHolder` tab persistence, and native `BackHandler` stack popping.

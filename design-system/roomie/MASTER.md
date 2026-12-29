# Roomie — Material 3 Expressive Android Design System (MASTER)

**Project:** Roomie (Android-Only Kotlin + Jetpack Compose)  
**Design Personality:** Warm, trustworthy, modern Indian urban co-living — tactile cards, crisp typographic hierarchy, explainable semantic compatibility pills, zero visual clutter.  
**Active Project Skills:** `.agents/skills/{mobile-android-design, android-design-guidelines, material-3-expressive, edge-to-edge, compose-animations, compose-component-design, jetpack-compose-performance}`

---

## 1. Color System (Material 3 Semantic Roles)

Never hardcode ad-hoc hex colors inside feature screens. Always reference `MaterialTheme.colorScheme.*` or `RoomieExtendedColors.*`.

### Light Theme (Warm Alabaster + Terracotta + Deep Forest Teal)

| Role | Hex | Usage |
| :--- | :--- | :--- |
| `primary` | `#D14D34` | Primary CTAs, Like action, active highlights, brand focal points |
| `onPrimary` | `#FFFFFF` | Text/icons on primary |
| `primaryContainer` | `#FFDAD2` | Soft hero highlights, selected intent card tint, FAB container |
| `onPrimaryContainer` | `#3D0900` | Text/icons on primaryContainer |
| `secondary` | `#0F6B5B` | Verified badges, Flat Dashboard accents, positive confirmations |
| `onSecondary` | `#FFFFFF` | Text/icons on secondary |
| `secondaryContainer` | `#C7F2E8` | Bottom nav active pill, filter chip active fill, subtle tags |
| `onSecondaryContainer` | `#00201A` | Text/icons on secondaryContainer |
| `tertiary` | `#6E5676` | Soft accents (prompts, squad/community highlights) |
| `onTertiary` | `#FFFFFF` | Text/icons on tertiary |
| `tertiaryContainer` | `#F7D8FF` | Secondary prompt cards |
| `onTertiaryContainer` | `#271430` | Text/icons on tertiaryContainer |
| `background` / `surface` | `#FAF8F5` | Warm alabaster app canvas (never stark clinical white) |
| `surfaceContainerLowest` | `#FFFFFF` | Elevated content cards (Profile cards, Room cards, Chat input) |
| `surfaceContainerLow` | `#F4F0EA` | Subtle grouped sections & chips |
| `surfaceContainer` | `#EEE9E1` | Navigation bar & bottom sheets |
| `onSurface` | `#1C1B1A` | High-contrast ink primary text (>12:1 contrast) |
| `onSurfaceVariant` | `#57534E` | Secondary metadata, timestamps, subtitles (>6.5:1 contrast) |
| `outline` | `#857E77` | Input outlines |
| `outlineVariant` | `#DFD8CE` | Hairline card borders & dividers |
| `error` | `#BA1A1A` | Pass/Reject, Report, Scam/Destructive actions |
| `errorContainer` | `#FFDAD6` | Scam warning banner tint / destructive container |

### Dark Theme (Tonal Slate Charcoal — Never Pure `#000000`)

| Role | Hex | Usage |
| :--- | :--- | :--- |
| `primary` | `#FFB4A4` | Luminous terracotta primary on dark |
| `onPrimary` | `#651506` | Text on dark primary |
| `primaryContainer` | `#912A17` | Primary container on dark |
| `onPrimaryContainer` | `#FFDAD2` | Text on dark primaryContainer |
| `secondary` | `#84D6C5` | Forest teal highlight on dark |
| `onSecondary` | `#00382F` | Text on dark secondary |
| `secondaryContainer` | `#005144` | Nav active indicator & active chips on dark |
| `onSecondaryContainer` | `#C7F2E8` | Text on dark secondaryContainer |
| `background` / `surface` | `#131416` | Deep warm charcoal canvas |
| `surfaceContainerLow` | `#1B1D20` | Section cards |
| `surfaceContainer` | `#212428` | Elevated cards, bottom nav, sheets |
| `surfaceContainerHigh` | `#2B2E33` | Modals & elevated overlays |
| `onSurface` | `#F2EFEA` | Primary text (>13:1 contrast) |
| `onSurfaceVariant` | `#B7B1A8` | Secondary text (>7:1 contrast) |
| `outlineVariant` | `#3A3D42` | Crisp subtle borders |

### Semantic Compatibility & Safety Tokens (`RoomieExtendedColors`)

| Semantic State | Light Fill / Text | Dark Fill / Text | Usage |
| :--- | :--- | :--- | :--- |
| **High Match (`>= 80%`)** | `#DCFCE7` / `#166534` | `#123624` / `#86EFAC` | Compatibility score pill & Great Match traits |
| **Moderate (`60–79%`)** | `#FEF3C7` / `#92400E` | `#3A2B0E` / `#FCD34D` | Good-to-Discuss traits & Scam Warning banner |
| **Low / Friction (`< 60%`)** | `#FEE2E2` / `#991B1B` | `#3B1818` / `#FCA5A5` | Heads-Up conflict traits |
| **Verified Badge** | `#E0F2FE` / `#075985` | `#122E44` / `#7DD3FC` | Campus/Work & ID verification pills |

---

## 2. Typography Scale

- **Hierarchy:** Bold geometric sans-serif headings with crisp tabular figures (`fontFeatureSettings = "tnum"`) for rents (`₹12,500`), compatibility percentages (`92%`), and expense splits.
- **Floor:** Never below `12sp` for body content; `11sp` minimum for compact badges/timestamps. Always use `sp` for accessibility scaling.

---

## 3. Shape, Elevation & Spacing Rhythm

- **Spacing Grid:** Strict `4dp / 8dp` increments — screen horizontal margin `16dp`, section gap `20dp–24dp`, card internal padding `16dp`, chip gap `8dp`.
- **Material 3 Expressive Shapes:**
  - Hero Swipe Cards & Room Cards: `24dp` rounded corners
  - Standard Cards & Dialogs: `16dp–20dp`
  - Input Fields & Primary Buttons: `14dp` (Pill `50%` for compact chips & action buttons)
  - Bottom Sheets: `28dp` top corners with visible drag handle
- **Touch Targets:** Minimum `48dp × 48dp` on every interactive button, icon button, and chip.

---

## 4. Interaction, Motion & Edge-to-Edge Rules

1. **No Emojis as Structural UI Icons:** Always use Material Rounded/Outlined Vector Icons (`Icons.Rounded.*` for selected/primary, `Icons.Outlined.*` for unselected).
2. **Edge-to-Edge Mandatory:** Call `enableEdgeToEdge()` in `MainActivity`, set `android:windowSoftInputMode="adjustResize"`, pass `Scaffold` `innerPadding` into scrollable `contentPadding`, and avoid double IME padding.
3. **60fps Swipe Physics:** Drive swipe card drag with `Animatable` and apply translation/rotation inside `graphicsLayer { ... }` to defer state reads to the draw phase without triggering recomposition. Always provide accessible button alternatives (`Undo`, `Pass`, `Save`, `Like`).
4. **Navigation Bar Discipline:** 5 labeled tabs (`Discover`, `Flats`, `Matches`, `Dashboard`, `Profile`), filled icon when selected, outlined icon when unselected.
5. **Hero Restraint:** Maximum 1–2 focal accents per screen (e.g., Compatibility Pill + Primary CTA).

# Project Roomie — Market Research & Competitive Analysis

**Prepared for:** Project Roomie (**Android-Only OJT Project**, scoped cleanly from production market insights)  
**Source Brief:** [Shared ChatGPT Concept — Elaborate Roommate App Concept](https://chatgpt.com/s/t_6b3392607f3881919ab2f91f1b496e20?ogimg=mncp1)  
**Target Market Context:** India (Seed/Demo Hubs: Kochi, Bengaluru, Chennai, Hyderabad). Note: Section 5 documents full production regulatory/store rules for reference and OJT "Future Scope" slides; active OJT build scope is defined in [FEATURES.md](./FEATURES.md).

---

## 1. Summary of the Source Product Brief

A complete DOM-level review of the shared ChatGPT conversation confirms a single detailed concept brief defining **Roomie ("Find Your Perfect Flatmate")**:

- **Core Value Proposition:** "Tinder for flatmates" — match roommates on lifestyle compatibility, habits, budget, and personality rather than random property classifieds.
- **Core Journey:** Profile creation (demographics, college/workplace, city/locality, budget, hobbies, food, smoking, sleep, cleanliness, introvert/extrovert, gender preference) → Compatibility-ranked swipe discovery → Mutual match → In-app chat, video calls, and safe public meetup.
- **Core Screens Envisioned:** Welcome, Discover, Profile, Matches, Explore Flats, and Dashboard (rent & shared expenses).
- **Standout Concepts:** Transparent Compatibility Score (explicitly preferring explainable preference matching over black-box AI), Find a Flat Together (Squads), Expense Splitter, Verified Profiles, Room Available Listings, Virtual Roommate Meet (video), Personality Quiz, Roommate Groups (2–4), Map Discovery, Wishlist, House Rules, Emergency Contact, Move-in Checklist, Reviews, and City Community.
- **Strategic Direction:** Long-term vision as an **All-in-One Flatmate Platform** (Matching + Listings + Shared-Living OS), starting with a focused MVP centered on **Roommate Matching + Core Room Listings + Trust/Safety**.

---

## 2. Competitive Landscape Analysis

To design a production-grade app that outperforms existing solutions, we analyzed **12 benchmark platforms** across three categories: Global Roommate Apps, Indian Flatmate Platforms, and Post-Move-In Shared-Living Apps.

### 2.1 Global Roommate & Co-Living Apps

| App | Primary Markets | Matching Model | Key Strengths | Known Weaknesses / User Complaints |
| :--- | :--- | :--- | :--- | :--- |
| **Roomi** | US, Global | Profile + room listings with swipe/lifestyle filters | Strong safety positioning, ID/background checks, social profile linking, manual listing moderation, in-app bookings. | Background checks, boosts, and messaging limits gated behind paywalls; complaints of inactive profiles behind paid tiers. |
| **SpareRoom** | UK, US | Searchable classifieds + **"Buddy Up"** squad mode | Market-leading listing volume; strong filters; pioneering "Buddy Up" flow for roomless seekers to team up; video tours. | Notorious **7-day "Early Bird" paywall** preventing free users from contacting newly listed rooms; traditional classifieds UX feels dated. |
| **Diggz** | US, Canada | Algorithmic lifestyle compatibility matching | Clean modern UX; structured compatibility scoring (sleep, cleanliness, social habits); strong urban millennial focus; built-in verification. | Smaller inventory outside major Tier-1 metros; advanced filters/messaging require upgrades. |
| **Badi** | Europe (Spain, UK) | Room + flatmate profile matching with map discovery | Person-first room listings (shows who already lives in the flat); strong map UI; streamlined booking flow. | Free tier bottlenecks heavy searchers; concentrated in European capitals. |
| **Bunky** | US (800+ campuses, NYC) | Mobile-first mutual-match swipe + Hinge-style prompts | Built specifically for students and young relocators; strict mutual-match gating eliminates unsolicited spam; dealbreaker filters; clear safety prompts. | Narrower property/listing marketplace depth; primarily roommate matching without shared-living tools. |
| **Roomies.com** | Global (US, UK, AU, CA) | Searchable directory (rooms + seekers) | Free basic phone/email verification; optional third-party criminal/background checks (Certn); transparent free browsing. | Directory-heavy UX lacks structured compatibility breakdown; variable moderation outside core markets. |
| **Roomster** | Global | High-volume classifieds | Wide geographic catalog. | **Cautionary anti-pattern:** Strict paywall required even to read/send messages; historic FTC enforcement over fake reviews and misleading verification badges; heavy Reddit backlash over stale/bot listings. |

### 2.2 Indian Flatmate & Shared-Housing Platforms

| Platform | Coverage (Launch Cities) | Model | Key Strengths | Known Weaknesses / User Complaints |
| :--- | :--- | :--- | :--- | :--- |
| **FlatMate.in** | Bengaluru, Hyderabad, Chennai (40+ cities; lighter in Kochi) | Compatibility % + room/PG/flatmate directory | Zero-brokerage positioning; compatibility percentage; add-on services (digital rent agreements, tenant verification, furniture rental, packers & movers). | **Contact-number paywalls** (₹500–₹1,500) frequently criticized on Quora/Play Store when unlocked numbers belong to stale/already-taken rooms or unresponsive posters. |
| **Bunkd (`getbunkd.in`)** | Bengaluru, Hyderabad, Delhi NCR, Pune | Swipe-to-match PWA/Android + **"Squad Mode"** | Free swipe discovery, phone-OTP verification, mutual-like chat gating (hides phone numbers), Squad Mode for teaming up on 2BHK/3BHKs. | Newer/smaller inventory in cities like Kochi & Chennai; limited post-match shared-living tools; relies on users exiting the app after matching. |
| **FlatX** | Bengaluru (expanding) | AI-filtered roommate & flat matching | Modern Gen-Z UI; strong focus on Indian lifestyle tags (food, WFH, sleep, smoking/drinking). | Narrow geographic liquidity outside Bengaluru tech corridors. |
| **NoBroker** | Bengaluru, Hyderabad, Chennai (limited Kochi) | General zero-brokerage real estate portal | Massive property inventory; e-rental agreements and moving ecosystem. | **Treats flat hunting like real estate, not roommate matching** — poor lifestyle screening; tenant plans paywall contacts; brokers still sneak in as "owners". |
| **Facebook / WhatsApp ("Flat and Flatmates")** | All 4 launch cities (especially dominant in **Kochi** & **Chennai**) | Unstructured social feed & group chats | Free, fast, hyper-local (e.g., Kakkanad/Infopark, OMR, HSR Layout, Gachibowli). | Rampant **token-advance scams**, fake stolen photos, brokers posing as tenants, zero privacy (public phone numbers/profiles), unsearchable chaos, harassment risk for women. |

### 2.3 Post-Move-In Shared-Living Benchmark Apps

| App | Core Focus | Best-in-Class Features to Adopt |
| :--- | :--- | :--- |
| **Splitwise** | Shared Expense Splitting | Equal/unequal/percentage/exact splits, recurring bills (rent, Wi-Fi, maid, electricity), debt simplification ("who owes whom"), settle-up tracking. |
| **Flatastic** | All-in-One Flat OS | Rotating chore schedules with fairness history, shared grocery/supplies list, household pinboard/notices, basic bill tracker. |
| **OurHome** | Gamified Household Tasks | Point-based task accountability, shared calendar for move-in/utility due dates and guest notices. |

---

## 3. Deep Dive: Critical Pain Points & Market Gaps to Solve

Research across Reddit (`r/roommates`, `r/Scams`, Indian city subreddits), Quora, and App Store/Play Store reviews reveals **seven structural failures** across existing apps. Solving these is Roomie's primary competitive moat:

1. **The Paywall Trust Trap:** Users despise paying to unlock messages or phone numbers (Roomster, SpareRoom Early Bird, FlatMate.in) only to discover the room was rented two weeks ago. **Product decision:** Keep mutual-match messaging 100% free; monetize via genuine power-user features, boosts, and real-world partner services.
2. **Stale Listings & Ghosting:** Most apps leave filled rooms and already-settled seekers live for months. **Product decision:** Enforce automatic freshness heartbeats (14-day auto-expiry with 1-tap renew), last-active indicators, response-rate signals, and a 1-tap "Found a Flatmate" pause flow.
3. **Broker Disguises & Token-Advance Scams:** Brokers flood "broker-free" apps by registering as individuals; scammers steal photos and demand ₹2,000–₹10,000 "visiting/token advance" over UPI before a viewing. **Product decision:** Automated broker heuristics (listing caps, duplicate-photo perceptual hashing, phone/device velocity limits), verified zero-brokerage badges, and contextual anti-scam warnings triggered in chat when payment keywords appear.
4. **The Single-Mode Swipe Flaw:** Pure Tinder-style swiping fails in housing because users have **three distinct intents**: *Have a Room*, *Need a Room*, and *Team Up (Squad)*. Showing two hosts to each other wastes swipes. **Product decision:** Build intent-aware 3-sided matching from Day 1, paired with a Swipe / Grid / Map view switcher to prevent swipe fatigue.
5. **Indian Lifestyle & Society Realities Ignored by Western Clones:** Western roommate apps miss high-friction Indian realities: vegetarian/Jain kitchen boundaries (whether non-veg is cooked inside vs. ordered), IT night-shift vs. WFH schedules, shared cook/maid costs, bachelor-friendly societies, society gate apps (MyGate), visitor/curfew policies, deposit multiples (often 2–10 months in Bengaluru/Chennai), and mandatory tenant police verification.
6. **Women's Safety Gaps:** Women relocating to Kochi, Bengaluru, Chennai, or Hyderabad face harassment on public Facebook/WhatsApp groups and unsolicited messages on open directories. **Product decision:** Mutual-match-only chat, masked phone numbers and approximate locality pins until visit confirmation, optional **Verified Women-Only Mode**, and a **Safe Flat-Visit Check-in** wired to emergency contacts and Indian helplines (112, 181, 1930).
7. **Post-Match Churn ("Download → Match → Delete"):** Matching apps normally suffer 100% churn the day a user finds a roommate. **Product decision:** Transition matched roommates into an in-app **Flat Dashboard** (move-in deposit photo vault, house rules sign-off, UPI-linked expense splitter, chore rotation, and replacement-roommate one-tap relisting when someone moves out) to drive year-round retention and organic referrals.

---

## 4. Launch City Nuances (South India Initial Rollout)

- **Bengaluru** (Koramangala, HSR Layout, Indiranagar, Whitefield, Bellandur, Electronic City): Highest demand and willingness to pay; high security deposits (5–10 months); intense broker spam; heavy IT/startup WFH & hybrid workforce.
- **Hyderabad** (Gachibowli, Madhapur, Kondapur, HITEC City, Jubilee Hills): Rapidly growing tech corridor; strong gated-community 3BHK/4BHK flat-sharing culture (high demand for Squads of 3–4); metro-corridor proximity matters.
- **Chennai** (OMR, Velachery, Guindy, Adyar, Anna Nagar): More conservative landlord/society norms; strong dietary (veg/non-veg) and gender-specific preferences; heavy reliance on referrals and corporate networks (workplace/college verification is a major trust driver).
- **Kochi** (Kakkanad / Infopark, Edappally, Kaloor, Aluva, MG Road): Underserved by existing flatmate apps (currently dominated by Facebook/WhatsApp groups) — **highest opportunity for early local monopoly** via college + Infopark campus/corporate onboarding.

---

## 5. Production Compliance & App Store Policy Requirements (India + Mobile Stores)

A production-ready app cannot treat legal and platform policies as an afterthought. The following rules directly shape feature design:

1. **India DPDP Act (2023) & IT Rules:**
   - Unbundled, granular consent at signup and before sensitive data/KYC collection, stored in an immutable **Consent Ledger**.
   - Easy consent withdrawal, data access/correction/erasure workflows (fulfillment within 90 days), 18+ age gate (avoiding minors' data restrictions), mandatory 1-year security access log retention, 72-hour breach reporting readiness, and published **Grievance Officer** details inside the app.
   - **KYC Data Minimization:** Integrate DigiLocker / approved Indian KYC APIs (e.g., Setu, Digio, HyperVerge) so verification stores only verified status tokens and masked identifiers — never raw unencrypted Aadhaar numbers or ID scans in app databases.
2. **Tenant Police Verification Awareness:**
   - Mandatory across Indian metro police jurisdictions (enforceable under BNS Section 223). While Roomie does not replace government portals, the Move-in Checklist should link directly to official state citizen portals (Karnataka, Kerala, Tamil Nadu, Telangana) and allow storing the acknowledgement receipt.
3. **Google Play Store & Apple App Store UGC Rules:**
   - Mandatory **in-app Report User/Listing/Message**, **Block User**, automated + human UGC moderation SLA, and **self-serve In-App Account Deletion** (required by both Apple and Google).
   - Accurate Play Console Data Safety & Apple App Privacy declarations matching every SDK.
4. **App Store Billing Split (Critical for Monetization Architecture):**
   - **Digital subscriptions & in-app boosts** (Roomie Plus, Super-Likes, Profile Boosts, Advanced Filters):
     - **iOS:** Must use **Apple In-App Purchase (StoreKit)** per Guideline 3.1.1.
     - **Android (India):** Must use **Google Play Billing** or Google's **India User Choice Alternative Billing** API (which allows Razorpay/UPI alongside Play Billing with a 4% service-fee reduction).
   - **Real-world services** (e-stamped rental agreements, packers & movers, furniture rentals, offline tenant verification, property bookings):
     - **Exempt (0% store commission)** on both iOS and Android — must use external payment gateways (**Razorpay / Cashfree / UPI**), NOT IAP/Play Billing.

---

## 6. Sources Referenced

- Shared Project Concept: [ChatGPT Shared Concept — Roomie](https://chatgpt.com/s/t_6b3392607f3881919ab2f91f1b496e20?ogimg=mncp1)
- Global Roommate Benchmarks: Roomi (`roomiapp.com`, TechCrunch, Republic), SpareRoom (`spareroom.com`, `spareroom.co.uk`), Diggz (`diggz.co`), Badi (Google Play), Bunky (`bunkyapp.co`), Roomies (`roomies.com`), consumer reviews & FTC findings via Reddit (`r/roommates`, `r/Scams`, `r/NYCapartments`) and market comparisons (`twolett.com`, `cohabby.com`).
- Indian Flatmate Ecosystem: FlatMate.in (`flatmate.in`), Bunkd (`getbunkd.in`), FlatX (`flatx.co`), Neighbourhood (`neighbourhoodapp.in`), NoBroker & Flat and Flatmates user reviews (Reddit, Quora, `bedrindia.com`, `padosxo.com`, `dgate.in`, `housewise.in`).
- Shared Living Benchmarks: Flatastic (`flatastic-app.com`), Splitwise, OurHome.
- Regulatory & Platform Policies: India Digital Personal Data Protection (DPDP) Act 2023 guidelines, BNS Section 223 tenant police verification portals, Google Play UGC & India Alternative Billing policies (`support.google.com`), Apple App Store Review Guideline 3.1.1.

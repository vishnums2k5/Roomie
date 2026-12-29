# Project Roomie — Android OJT Detailed Features List

**Project Type:** Android-Only OJT (On-the-Job Training) Application  
**Product Concept:** *Compatibility-first flatmate & room matching app with a lightweight Shared-Living Dashboard* (derived from the [Roomie Concept Brief](https://chatgpt.com/s/t_6b3392607f3881919ab2f91f1b496e20?ogimg=mncp1) and refined via [MARKET_RESEARCH.md](./MARKET_RESEARCH.md)).  
**Target Platform:** Android only (Phone UI; no iOS or public web app).  
**Seed / Demo Cities:** Kochi (Kakkanad/Infopark, Edappally, Kaloor), Bengaluru (Koramangala, HSR Layout, Whitefield), Chennai (OMR, Velachery), Hyderabad (Gachibowli, Madhapur).

---

## 1. OJT Scope Strategy & Priority Legend

Because this is an **OJT project** (not an enterprise production launch), the feature set is intentionally calibrated for **high demo impact, clean architecture, and realistic build effort** — stripping out heavy paid third-party contracts, legal bureaucracy, and multi-platform overhead while keeping every standout product idea alive and working end-to-end.

- **Tier A — Core OJT Scope (Must-Build):** Complete, working, demo-ready Android app covering all 6 core screens end-to-end.
- **Tier B — OJT Stretch Goals (Build if Time Permits):** High-impact extras that elevate the final review/viva without blocking core completion.
- **Tier C — Out of Scope (Future Production Only):** Explicitly deferred so scope stays controlled (documented below so you can mention them in "Future Scope" during your OJT presentation).

---

## 2. User Intents & Navigation Structure

### 2.1 Three Renter Intents (Switchable in Profile)
1. **Looking for a Room:** Wants to browse vacant rooms or match with flat hosts.
2. **Have a Room:** Already has a flat and wants to post a vacant room & match with compatible seekers.
3. **Team Up:** Doesn't have a flat yet; wants to match with compatible people to search for a 2BHK/3BHK together.

### 2.2 Android Bottom Navigation (5 Main Tabs + Onboarding)
Aligned directly with the 6 screens from the Roomie brief:
1. **Welcome & Onboarding** (Auth + Profile + Lifestyle Setup)
2. **Discover** (Swipe Cards + List Toggle + Filters)
3. **Explore Flats** (Vacant Room Listings + Wishlist + Post a Room)
4. **Matches** (Mutual Matches + Real-Time Chat + Visit Scheduler)
5. **Dashboard** (Flat OS: Expense Splitter + House Rules + Move-in Checklist)
6. **Profile** (Accessible from top bar / tab: Lifestyle Card, Compatibility Preview, Verification, Safety, Settings)

---

## 3. Detailed Features List by Module

---

### Module 1: Authentication & Guided Onboarding
*Screen 01 — Welcome*

| ID | Feature | Tier | Details |
| :--- | :--- | :---: | :--- |
| **F1.1** | **Sign Up / Login** | **Core** | Email + Password and Google Sign-In (Android native). Password reset flow and persistent session handling. |
| **F1.2** | **3-Intent Guided Onboarding Wizard** | **Core** | Multi-step onboarding flow with progress bar: (1) Basic Info (Name, Age 18+, Gender, Photo); (2) Choose Intent (*Looking for Room*, *Have a Room*, *Team Up*); (3) City, Preferred Localities, Monthly Budget Range & Move-in Timeline; (4) Lifestyle & Habit Questionnaire. |
| **F1.3** | **Profile Visibility Toggle ("Pause / Found a Flatmate")** | **Core** | Simple switch in Profile settings to hide your profile from Discover once matched or settled, without deleting chats or Dashboard data. |

---

### Module 2: Flatmate Profile & Lifestyle Preferences
*Screen 03 — Profile*

| ID | Feature | Tier | Details |
| :--- | :--- | :---: | :--- |
| **F2.1** | **Rich User Profile** | **Core** | Name, age, 1–5 profile photos, short bio, College/University or Workplace/Role, spoken languages, city & preferred localities, monthly budget range (₹ min–max), and target move-in date. |
| **F2.2** | **India-Focused Lifestyle Attributes** | **Core** | Structured chips powering compatibility: <br>• **Food:** Pure Veg / Jain / Eggetarian / Non-Veg + *Non-veg cooked at home allowed?* <br>• **Smoking & Drinking:** Non-smoker / Outdoor only / Smoker; Non-drinker / Social / Regular. <br>• **Sleep Schedule:** Early Bird / Flexible / Night Owl. <br>• **Cleanliness:** 1–5 rating (*Chill* to *Very Tidy*). <br>• **Routine:** College / Office / Hybrid / WFH / Night Shift. <br>• **Social Style & Guests:** Introvert / Ambivert / Extrovert; Guest policy (*Rare / Weekends / Anytime*). <br>• **Pets:** Have pets / Pet-friendly / No pets. <br>• **Preferred Roommate Gender:** Same-gender only / Women-only / Men-only / Any. |
| **F2.3** | **Interests & Personality Prompts** | **Core** | Selectable hobby tags (Gaming, Gym, Cooking, Music, Tech, Cricket, Travel, Reading) + 2 short living prompts (e.g., *"My #1 house rule is..."*, *"Ideal weekend at home..."*) to make cards personal and easy to start chats from. |
| **F2.4** | **Roommate Personality Quiz** | **Stretch** | Fun 8–10 question scenario quiz (e.g., *"Dishes left overnight in the sink?"*) that assigns a **Living Persona Tag** (e.g., *Quiet Minimalist*, *Night-Owl Techie*, *Weekend Host*) displayed on the profile card. |

---

### Module 3: Transparent Compatibility Engine (Core Selling Point)
*Directly implements the brief's key insight: transparent preference matching, not black-box AI.*

| ID | Feature | Tier | Details |
| :--- | :--- | :---: | :--- |
| **F3.1** | **Dealbreaker Filtering** | **Core** | Users can toggle hard dealbreakers (e.g., *Women-Only*, *No Smoking*, *Pure Veg only*, *Budget overlap*, *Same city*). Non-matching profiles are filtered out before scoring. |
| **F3.2** | **Weighted Compatibility Score (0–100%)** | **Core** | Clean, deterministic formula computed across 5 weighted dimensions: **Sleep & Work Routine (25%)**, **Cleanliness (25%)**, **Social & Guests (20%)**, **Food & Smoking/Drinking (15%)**, **Budget/Locality & Shared Interests (15%)**. Easy to explain and defend in an OJT viva. |
| **F3.3** | **Visual Compatibility Breakdown Card** | **Core** | Shown on every profile detail and room listing: <br>• 🟢 **Great Match** (exact/high trait matches, e.g., *"Both Night Owls"*, *"Both Tidy"*) <br>• 🟡 **Good to Discuss** (moderate differences, e.g., *"Different guest frequency"*) <br>• 🔴 **Heads Up** (soft mismatches surfaced clearly before matching). |
| **F3.4** | **Custom Priority Weights** | **Stretch** | Let users pick their Top 2–3 priorities (e.g., *Cleanliness* + *Sleep*) to dynamically boost those weights in their personal feed ranking. |

---

### Module 4: Discovery, Swipe & Filtering
*Screen 02 — Discover*

| ID | Feature | Tier | Details |
| :--- | :--- | :---: | :--- |
| **F4.1** | **Swipe Card Deck** | **Core** | Smooth Tinder-style swipe cards tailored to the user's intent (Seekers see Hosts & Team-Up peers; Hosts see Seekers). Shows photo, name/age, occupation/college, budget, locality, top lifestyle badges, and Compatibility %. <br>• **Swipe Right / Tap Heart:** Like (Interested) <br>• **Swipe Left / Tap X:** Skip <br>• **Tap Card:** Expand full profile + compatibility breakdown <br>• **Undo Last Pass:** Single-step rewind button. |
| **F4.2** | **Swipe ↔ List View Toggle** | **Core** | Toggle between Swipe Deck and a scrollable List/Grid sorted by *Highest Match %*, *Budget*, or *Newest* — avoids swipe fatigue and improves demo browsability. |
| **F4.3** | **Smart Discovery Filters** | **Core** | Filter sheet for City, Locality, Budget slider, Intent (*Need Room / Have Room / Team Up*), Gender preference, Food, Smoking, Verified badge only, and Minimum Compatibility %. |
| **F4.4** | **Wishlist / Saved Profiles & Rooms** | **Core** | Bookmark icon to save interesting profiles and room listings into a dedicated **Saved** tab so users can compare options before swiping or messaging. |
| **F4.5** | **Interactive Map Discovery** | **Stretch** | Map view (Google Maps / OpenStreetMap) showing room pins in approximate locality clusters around tech parks and colleges (e.g., Infopark Kochi, Koramangala, OMR, Gachibowli). |

---

### Module 5: Explore Flats — Room Available Listings
*Screen 05 — Explore Flats*

| ID | Feature | Tier | Details |
| :--- | :--- | :---: | :--- |
| **F5.1** | **Browse Vacant Rooms & Flats** | **Core** | Filterable feed of rooms posted by existing tenants ("Have a Room"): room photos, monthly rent, security deposit, room type (*Private Attached / Private Shared Bath / Shared*), locality, amenities (Wi-Fi, AC, Washing Machine, Fridge, Power Backup, Maid/Cook, Furnishing), and house rules. |
| **F5.2** | **Host Compatibility Badge on Listings** | **Core** | Every room card shows the current resident's mini-profile and your **Compatibility % with the host** (e.g., *"91% match with Arjun · 2BHK in Kakkanad"*), differentiating Roomie from plain real-estate portals. |
| **F5.3** | **Post a Vacant Room Wizard** | **Core** | Clean form for "Have a Room" users to upload 2–6 room photos, enter rent/deposit/brokerage (₹0 peer listing), pick amenities & house rules, and publish/edit/mark-as-filled. |
| **F5.4** | **Express Interest & Applicant Review** | **Core** | Seekers tap **Request to Match** on a room with an optional short note. Host views applicants sorted by Compatibility % and accepts to open Chat. |
| **F5.5** | **Share Room Card via Android Share Sheet** | **Stretch** | One-tap share button to send a room summary into WhatsApp or college groups. |

---

### Module 6: Matching, Real-Time Chat & Meetups
*Screen 04 — Matches*

| ID | Feature | Tier | Details |
| :--- | :--- | :---: | :--- |
| **F6.1** | **Mutual Match Popup & Matches List** | **Core** | Mutual right-swipe (or Host accepting a room request) triggers a celebratory **"It's a Roomie Match!"** dialog with Compatibility % and unlocks Chat. Unmatched users cannot message each other (zero spam). |
| **F6.2** | **Real-Time In-App Chat** | **Core** | Live 1:1 messaging with timestamps, unread badges, photo sharing (e.g., extra room photos), and unmatch/clear options. Personal phone numbers remain hidden by default. |
| **F6.3** | **Smart Icebreaker Chips** | **Core** | Above an empty chat, suggest 3 auto-generated conversation starters based on the pair's compatibility breakdown (e.g., *"Ask about rent & electricity split"*, *"Check WFH quiet-hours expectations"*). |
| **F6.4** | **In-Chat Anti-Scam Safety Banner** | **Core** | Lightweight keyword detection in chat (`token`, `advance`, `UPI`, `booking amount`, `deposit`) displays a subtle warning banner: *"Safety tip: Never pay token money or deposits before visiting the flat in person."* (Simple to implement, strong real-world safety polish.) |
| **F6.5** | **Flat Visit / Public Meetup Card** | **Core** | Send a structured meetup invite card inside chat (Date, Time, Location, Type: *Public Coffee Meet* or *Flat Visit*) that the other user can Accept/Decline. |
| **F6.6** | **Roommate Groups / Squads (2–4 People)** | **Stretch** | Allow "Team Up" matches to form a 2–4 person Squad group chat with a combined budget calculator and shared room shortlist voting. |
| **F6.7** | **Virtual Roommate Meet (Video Call)** | **Stretch** | Built-in video call inside chat (using Agora/ZegoCloud free tier or Jitsi Meet SDK) for virtual room tours without sharing phone numbers. |

---

### Module 7: Lightweight Trust & Safety (OJT-Practical)
*Realistic safety features without expensive enterprise KYC contracts.*

| ID | Feature | Tier | Details |
| :--- | :--- | :---: | :--- |
| **F7.1** | **Verification Badges (Lightweight)** | **Core** | • **Verified Email / Campus-Work Badge:** Automatic badge when user verifies a college (`.edu`/`.ac.in`) or corporate email via OTP. <br>• **ID Verified Badge (Demo/Admin Approved):** User uploads a Student ID / masked Govt ID image; flagged as *Pending* until approved in a simple Admin view. |
| **F7.2** | **Women-Only Safety Filter** | **Core** | Female users can toggle **Women-Only Mode** so only female profiles/rooms appear in their feed and their profile is visible only to female users. |
| **F7.3** | **Report & Block Controls** | **Core** | One-tap **Block User** (immediately hides profile and disables chat) and **Report User / Listing** with reason picker (*Suspected Broker*, *Scam / Advance Money*, *Fake Profile*, *Harassment*). |
| **F7.4** | **Emergency Contact & Safe Visit Share** | **Core** | Save 1 trusted Emergency Contact in Profile. On any accepted Flat Visit card, tap **"Share Visit Details"** to send time, place, and host name via Android Share/WhatsApp/SMS + quick-dial buttons for **112** (Emergency) and **181** (Women's Helpline). |

---

### Module 8: Flat Dashboard — Shared-Living Mini-OS
*Screen 06 — Dashboard (Great OJT Differentiator)*

| ID | Feature | Tier | Details |
| :--- | :--- | :---: | :--- |
| **F8.1** | **Create / Join My Flat Group** | **Core** | Users can create a Flat Workspace (by inviting a matched roommate or entering a 6-character join code) to unlock shared living tools. |
| **F8.2** | **Expense Splitter + UPI Settle Link** | **Core** | Add shared flat expenses (Rent, Electricity, Wi-Fi, Groceries, Maid/Cook, Water) with equal or custom splits. Automatically calculates simplified balances (*"You owe Rahul ₹1,250"*) and provides a **1-tap Pay via UPI** Android intent (`upi://pay?...`) plus "Mark as Settled" toggle. |
| **F8.3** | **House Rules Agreement Checklist** | **Core** | Editable shared flat rules (Quiet Hours, Guests, Cleaning, Kitchen/Food, Smoking, Utility Due Dates) where each flatmate taps **Agree** to mark alignment. |
| **F8.4** | **Move-in Checklist** | **Core** | Trackable checklist for moving in: Rental Agreement signed, Security Deposit paid, Furniture/Room condition photos saved, Wi-Fi & Electricity setup, Police Verification done, Maid/Cook arranged. |
| **F8.5** | **Chore Rotation & Shared Shopping List** | **Stretch** | Simple weekly chore assignment list (Garbage, Kitchen, Water Can) and live synced flat groceries list. |
| **F8.6** | **Past Flatmate Reviews & City Community Feed** | **Stretch** | Optional flatmate reference tags (for completed flat workspaces) and a lightweight city Q&A / moving tips board for Kochi, Bengaluru, Chennai, and Hyderabad. |

---

### Module 9: Demo Readiness & Minimal Admin Support
*Ensures smooth OJT demos and viva evaluation.*

| ID | Feature | Tier | Details |
| :--- | :--- | :---: | :--- |
| **F9.1** | **Seeded Realistic Demo Dataset** | **Core** | Pre-populated seed script with 20–30 realistic Indian student/professional profiles and 10–15 vacant rooms across Kochi, Bengaluru, Chennai, and Hyderabad so swipe, filters, compatibility scores, and listings work immediately during review. |
| **F9.2** | **Push Notifications** | **Core** | Android push alerts (FCM) for New Match, New Chat Message, Visit Request, and New Shared Expense added. |
| **F9.3** | **Minimal Admin / Moderation Screen** | **Stretch** | Simple in-app Admin role view (or lightweight web dashboard) to inspect reported users/listings, approve pending ID verifications, and disable fake/broker accounts. |

---

## 4. Explicitly Out of Scope for OJT (Present as "Future Production Roadmap")

Keep these **out** of the OJT codebase to avoid bloat, delays, and paid third-party blockers — include them in your final presentation's *Future Enhancements* slide:

- iOS app and standalone public SEO web app
- Paid government KYC integrations (DigiLocker / Aadhaar XML vendor APIs) & automated selfie liveness SDKs
- Real-money monetization, Google Play Billing / subscriptions, and Razorpay merchant payment gateway
- Automated perceptual image hashing (`pHash`) and ML broker-detection pipelines
- Legal DPDP Act 2023 enterprise consent ledger & 90-day compliance automation
- Commercial property partner portals & moving/furniture affiliate integrations

---

## 5. Summary Count for OJT Planning

- **Core OJT Features (Must-Build):** **28 features** across 6 cohesive screens — completely achievable cleanly within an OJT timeline while covering every key concept from the original brief (Swipe Discovery, Transparent Compatibility Engine, Explore Flats, Mutual-Match Chat, Safety/Verification, and Flat Dashboard with Expense Splitter).
- **Stretch Goals (Optional Polish):** **9 features** (Personality Quiz, Custom Weights, Map View, Squads, Video Calls, Share Sheet, Chores/Shopping, Reviews/Community, Minimal Admin Panel).

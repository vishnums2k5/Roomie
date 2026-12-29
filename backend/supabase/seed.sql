-- Project Roomie — Reference Seed Script for Supabase Cloud Deployment
-- Run after applying migrations 001, 002, and 003.
-- Note: In Supabase Auth, create demo auth users first via Supabase Dashboard or Auth Admin API,
-- then map their UUIDs below. The Android app ships with identical offline-first seed data
-- in RoomieSeedData.kt for zero-friction OJT emulator demos.

-- Example locality reference comment:
-- Launch cities seeded in Android client:
--   Kochi:     Kakkanad (Infopark), Edappally, Kaloor, Palarivattom, Aluva, Vyttila
--   Bengaluru: Koramangala, HSR Layout, Indiranagar, Whitefield, Bellandur, Electronic City
--   Chennai:   OMR (Thoraipakkam), Velachery, Guindy, Adyar, Perungudi, Anna Nagar
--   Hyderabad: Gachibowli, Madhapur, Kondapur, HITEC City, Jubilee Hills, Kukatpally

-- Sample verification check query after seeding:
-- select city, count(*) as profiles from public.users_profiles group by city order by profiles desc;
-- select city, count(*) as available_rooms from public.rooms where status = 'AVAILABLE' group by city;

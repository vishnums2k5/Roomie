-- Project Roomie — Initial Relational Schema (PostgreSQL / Supabase)
-- Target: India-first flatmate & shared-living Android OJT platform

create extension if not exists "pgcrypto";

create table if not exists public.users_profiles (
  id uuid primary key references auth.users(id) on delete cascade,
  email text not null unique,
  full_name text not null,
  age int not null check (age >= 18 and age <= 99),
  gender text not null check (gender in ('FEMALE', 'MALE', 'NON_BINARY', 'PREFER_NOT_TO_SAY')),
  bio text not null default '',
  occupation_type text not null check (occupation_type in ('STUDENT', 'WORKING')),
  organization_name text not null default '',
  intent text not null check (intent in ('LOOKING_FOR_ROOM', 'HAVE_A_ROOM', 'TEAM_UP')),
  city text not null,
  preferred_localities text[] not null default '{}',
  budget_min int not null check (budget_min >= 0),
  budget_max int not null check (budget_max >= budget_min),
  move_in_timeline text not null default 'Within 30 days',
  languages text[] not null default '{English}',
  photo_urls text[] not null default '{}',
  upi_id text not null default '',
  is_paused boolean not null default false,
  women_only_mode boolean not null default false,
  email_verified_badge boolean not null default false,
  verified_domain text,
  id_verification_status text not null default 'NONE'
    check (id_verification_status in ('NONE', 'PENDING', 'VERIFIED', 'REJECTED')),
  emergency_contact_name text not null default '',
  emergency_contact_phone text not null default '',
  fcm_token text,
  last_active_at timestamptz not null default now(),
  created_at timestamptz not null default now()
);

create index if not exists idx_users_city_active
  on public.users_profiles (city, is_paused, intent);

create table if not exists public.lifestyle_preferences (
  user_id uuid primary key references public.users_profiles(id) on delete cascade,
  food_pref text not null check (food_pref in ('PURE_VEG', 'JAIN', 'EGGETARIAN', 'NON_VEG')),
  non_veg_at_home_allowed boolean not null default true,
  smoking text not null check (smoking in ('NON_SMOKER', 'OUTDOOR_ONLY', 'SMOKER')),
  drinking text not null check (drinking in ('NON_DRINKER', 'SOCIAL', 'REGULAR')),
  sleep_schedule text not null check (sleep_schedule in ('EARLY_BIRD', 'FLEXIBLE', 'NIGHT_OWL', 'SHIFT_WORKER')),
  cleanliness_level int not null check (cleanliness_level between 1 and 5),
  work_routine text not null check (work_routine in ('COLLEGE', 'OFFICE', 'HYBRID', 'WFH', 'NIGHT_SHIFT')),
  social_energy text not null check (social_energy in ('INTROVERT', 'AMBIVERT', 'EXTROVERT')),
  guest_policy text not null check (guest_policy in ('RARE', 'WEEKENDS', 'ANYTIME')),
  pet_pref text not null check (pet_pref in ('HAVE_PETS', 'PET_FRIENDLY', 'NO_PETS')),
  preferred_roommate_gender text not null check (preferred_roommate_gender in ('SAME_GENDER', 'WOMEN_ONLY', 'MEN_ONLY', 'ANY')),
  interests text[] not null default '{}',
  prompts jsonb not null default '[]'::jsonb,
  dealbreakers jsonb not null default '{}'::jsonb
);

create table if not exists public.swipes (
  id uuid primary key default gen_random_uuid(),
  swiper_id uuid not null references public.users_profiles(id) on delete cascade,
  target_id uuid not null references public.users_profiles(id) on delete cascade,
  direction text not null check (direction in ('LIKE', 'PASS')),
  created_at timestamptz not null default now(),
  unique (swiper_id, target_id),
  check (swiper_id <> target_id)
);

create table if not exists public.rooms (
  id uuid primary key default gen_random_uuid(),
  host_id uuid not null references public.users_profiles(id) on delete cascade,
  title text not null,
  description text not null default '',
  city text not null,
  locality text not null,
  monthly_rent int not null check (monthly_rent > 0),
  security_deposit int not null default 0,
  maintenance_monthly int not null default 0,
  brokerage int not null default 0,
  property_type text not null,
  room_type text not null,
  furnishing text not null,
  available_from text not null,
  amenities text[] not null default '{}',
  house_rules text[] not null default '{}',
  photo_urls text[] not null default '{}',
  gender_preference text not null default 'ANY',
  status text not null default 'AVAILABLE' check (status in ('AVAILABLE', 'FILLED')),
  created_at timestamptz not null default now()
);

create index if not exists idx_rooms_city_status
  on public.rooms (city, status, monthly_rent);

create table if not exists public.matches (
  id uuid primary key default gen_random_uuid(),
  user_a_id uuid not null references public.users_profiles(id) on delete cascade,
  user_b_id uuid not null references public.users_profiles(id) on delete cascade,
  source text not null check (source in ('SWIPE', 'ROOM_REQUEST')),
  room_id uuid references public.rooms(id) on delete set null,
  compatibility_score int not null default 0,
  status text not null default 'ACTIVE' check (status in ('ACTIVE', 'UNMATCHED')),
  created_at timestamptz not null default now(),
  last_message_at timestamptz not null default now(),
  unique (user_a_id, user_b_id),
  check (user_a_id < user_b_id)
);

create table if not exists public.room_requests (
  id uuid primary key default gen_random_uuid(),
  room_id uuid not null references public.rooms(id) on delete cascade,
  seeker_id uuid not null references public.users_profiles(id) on delete cascade,
  intro_note text not null default '',
  status text not null default 'PENDING' check (status in ('PENDING', 'ACCEPTED', 'DECLINED')),
  created_at timestamptz not null default now(),
  unique (room_id, seeker_id)
);

create table if not exists public.messages (
  id uuid primary key default gen_random_uuid(),
  match_id uuid not null references public.matches(id) on delete cascade,
  sender_id uuid not null references public.users_profiles(id) on delete cascade,
  message_type text not null default 'TEXT' check (message_type in ('TEXT', 'IMAGE', 'MEETUP_CARD')),
  body text not null default '',
  media_url text,
  meetup_payload jsonb,
  is_read boolean not null default false,
  created_at timestamptz not null default now()
);

create index if not exists idx_messages_match_created
  on public.messages (match_id, created_at);

create table if not exists public.wishlists (
  id uuid primary key default gen_random_uuid(),
  user_id uuid not null references public.users_profiles(id) on delete cascade,
  target_type text not null check (target_type in ('PROFILE', 'ROOM')),
  target_id uuid not null,
  created_at timestamptz not null default now(),
  unique (user_id, target_type, target_id)
);

create table if not exists public.blocks (
  blocker_id uuid not null references public.users_profiles(id) on delete cascade,
  blocked_id uuid not null references public.users_profiles(id) on delete cascade,
  created_at timestamptz not null default now(),
  primary key (blocker_id, blocked_id)
);

create table if not exists public.reports (
  id uuid primary key default gen_random_uuid(),
  reporter_id uuid not null references public.users_profiles(id) on delete cascade,
  target_type text not null check (target_type in ('PROFILE', 'ROOM', 'CHAT')),
  target_id text not null,
  reason text not null,
  details text not null default '',
  status text not null default 'OPEN' check (status in ('OPEN', 'REVIEWED', 'RESOLVED')),
  created_at timestamptz not null default now()
);

create table if not exists public.flat_groups (
  id uuid primary key default gen_random_uuid(),
  name text not null,
  city text not null,
  locality text not null,
  monthly_rent int not null default 0,
  join_code text not null unique,
  created_by uuid not null references public.users_profiles(id) on delete cascade,
  created_at timestamptz not null default now()
);

create table if not exists public.flat_members (
  flat_id uuid not null references public.flat_groups(id) on delete cascade,
  user_id uuid not null references public.users_profiles(id) on delete cascade,
  joined_at timestamptz not null default now(),
  primary key (flat_id, user_id)
);

create table if not exists public.expenses (
  id uuid primary key default gen_random_uuid(),
  flat_id uuid not null references public.flat_groups(id) on delete cascade,
  title text not null,
  category text not null,
  amount_inr numeric(10, 2) not null check (amount_inr > 0),
  paid_by uuid not null references public.users_profiles(id) on delete cascade,
  created_at timestamptz not null default now()
);

create table if not exists public.expense_splits (
  id uuid primary key default gen_random_uuid(),
  expense_id uuid not null references public.expenses(id) on delete cascade,
  user_id uuid not null references public.users_profiles(id) on delete cascade,
  share_inr numeric(10, 2) not null check (share_inr >= 0),
  is_settled boolean not null default false
);

create table if not exists public.house_rules_items (
  id uuid primary key default gen_random_uuid(),
  flat_id uuid not null references public.flat_groups(id) on delete cascade,
  title text not null,
  description text not null default '',
  agreed_user_ids uuid[] not null default '{}',
  created_at timestamptz not null default now()
);

create table if not exists public.move_in_items (
  id uuid primary key default gen_random_uuid(),
  flat_id uuid not null references public.flat_groups(id) on delete cascade,
  title text not null,
  subtitle text not null default '',
  is_completed boolean not null default false,
  photo_uri text,
  external_link text
);

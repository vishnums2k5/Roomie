-- Project Roomie — Row-Level Security (RLS) & Storage Buckets

alter table public.users_profiles enable row level security;
alter table public.lifestyle_preferences enable row level security;
alter table public.swipes enable row level security;
alter table public.matches enable row level security;
alter table public.rooms enable row level security;
alter table public.room_requests enable row level security;
alter table public.messages enable row level security;
alter table public.wishlists enable row level security;
alter table public.blocks enable row level security;
alter table public.reports enable row level security;
alter table public.flat_groups enable row level security;
alter table public.flat_members enable row level security;
alter table public.expenses enable row level security;
alter table public.expense_splits enable row level security;
alter table public.house_rules_items enable row level security;
alter table public.move_in_items enable row level security;

-- Users can read non-blocked profiles (respecting women_only_mode) and edit their own
create policy "profiles_select_visible" on public.users_profiles
for select using (
  id = auth.uid()
  or (
    not exists (
      select 1 from public.blocks b
      where (b.blocker_id = auth.uid() and b.blocked_id = users_profiles.id)
         or (b.blocker_id = users_profiles.id and b.blocked_id = auth.uid())
    )
    and (
      women_only_mode = false
      or exists (
        select 1 from public.users_profiles me
        where me.id = auth.uid() and me.gender = 'FEMALE'
      )
    )
  )
);

create policy "profiles_upsert_self" on public.users_profiles
for all using (id = auth.uid()) with check (id = auth.uid());

create policy "lifestyle_read_all_auth" on public.lifestyle_preferences
for select using (auth.role() = 'authenticated');

create policy "lifestyle_upsert_self" on public.lifestyle_preferences
for all using (user_id = auth.uid()) with check (user_id = auth.uid());

create policy "swipes_own" on public.swipes
for all using (swiper_id = auth.uid()) with check (swiper_id = auth.uid());

create policy "matches_participants" on public.matches
for all using (user_a_id = auth.uid() or user_b_id = auth.uid());

create policy "messages_match_participants" on public.messages
for all using (
  exists (
    select 1 from public.matches m
    where m.id = messages.match_id
      and (m.user_a_id = auth.uid() or m.user_b_id = auth.uid())
  )
);

create policy "rooms_read_auth" on public.rooms
for select using (auth.role() = 'authenticated');

create policy "rooms_manage_host" on public.rooms
for all using (host_id = auth.uid()) with check (host_id = auth.uid());

create policy "wishlists_own" on public.wishlists
for all using (user_id = auth.uid()) with check (user_id = auth.uid());

create policy "blocks_own" on public.blocks
for all using (blocker_id = auth.uid()) with check (blocker_id = auth.uid());

create policy "reports_insert_own" on public.reports
for insert with check (reporter_id = auth.uid());

-- Storage Buckets
insert into storage.buckets (id, name, public)
values
  ('profile-photos', 'profile-photos', true),
  ('room-photos', 'room-photos', true),
  ('chat-media', 'chat-media', false),
  ('verification-ids', 'verification-ids', false)
on conflict (id) do nothing;

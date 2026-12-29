-- Project Roomie — Triggers & Atomic RPC Functions

-- 1. Auto-create canonical Match when reciprocal LIKE occurs
create or replace function public.handle_reciprocal_swipe()
returns trigger
language plpgsql
security definer
as $$
declare
  v_user_a uuid;
  v_user_b uuid;
begin
  if new.direction = 'LIKE' then
    if exists (
      select 1 from public.swipes
      where swiper_id = new.target_id
        and target_id = new.swiper_id
        and direction = 'LIKE'
    ) then
      v_user_a := least(new.swiper_id, new.target_id);
      v_user_b := greatest(new.swiper_id, new.target_id);
      insert into public.matches (user_a_id, user_b_id, source, status)
      values (v_user_a, v_user_b, 'SWIPE', 'ACTIVE')
      on conflict (user_a_id, user_b_id) do update
        set status = 'ACTIVE';
    end if;
  end if;
  return new;
end;
$$;

drop trigger if exists trg_reciprocal_swipe on public.swipes;
create trigger trg_reciprocal_swipe
after insert on public.swipes
for each row execute function public.handle_reciprocal_swipe();

-- 2. Keep match.last_message_at updated on message insert
create or replace function public.handle_new_message_timestamp()
returns trigger
language plpgsql
security definer
as $$
begin
  update public.matches
  set last_message_at = new.created_at
  where id = new.match_id;
  return new;
end;
$$;

drop trigger if exists trg_message_timestamp on public.messages;
create trigger trg_message_timestamp
after insert on public.messages
for each row execute function public.handle_new_message_timestamp();

-- 3. Atomically accept a room request and create a Match
create or replace function public.accept_room_request(p_request_id uuid, p_score int default 85)
returns uuid
language plpgsql
security definer
as $$
declare
  v_room_id uuid;
  v_seeker_id uuid;
  v_host_id uuid;
  v_match_id uuid;
  v_user_a uuid;
  v_user_b uuid;
begin
  select rr.room_id, rr.seeker_id, r.host_id
  into v_room_id, v_seeker_id, v_host_id
  from public.room_requests rr
  join public.rooms r on r.id = rr.room_id
  where rr.id = p_request_id;

  if v_host_id is null or v_host_id <> auth.uid() then
    raise exception 'Unauthorized room request accept';
  end if;

  update public.room_requests set status = 'ACCEPTED' where id = p_request_id;

  v_user_a := least(v_host_id, v_seeker_id);
  v_user_b := greatest(v_host_id, v_seeker_id);

  insert into public.matches (user_a_id, user_b_id, source, room_id, compatibility_score, status)
  values (v_user_a, v_user_b, 'ROOM_REQUEST', v_room_id, p_score, 'ACTIVE')
  on conflict (user_a_id, user_b_id) do update
    set status = 'ACTIVE', room_id = excluded.room_id, compatibility_score = excluded.compatibility_score
  returning id into v_match_id;

  return v_match_id;
end;
$$;

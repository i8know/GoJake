-- ============================================================================
-- Supabase Auth User Profiles & New-User Wallet Bootstrap Migration
-- Enforces RLS using (select auth.uid()) + TO authenticated + USING/WITH CHECK
-- Keeps SECURITY DEFINER trigger function in non-exposed `private` schema
-- ============================================================================

create schema if not exists private;

create table if not exists public.profiles (
  id uuid primary key references auth.users(id) on delete cascade,
  full_name text not null default 'Pengguna Gojek',
  phone text null,
  avatar_initials text not null default 'PG',
  created_at timestamptz not null default now(),
  updated_at timestamptz not null default now()
);

alter table public.profiles enable row level security;

-- Authenticated users can only read, insert, and update their own profile row
create policy "profiles_select_own" on public.profiles
  for select to authenticated
  using ((select auth.uid()) = id);

create policy "profiles_insert_own" on public.profiles
  for insert to authenticated
  with check ((select auth.uid()) = id);

create policy "profiles_update_own" on public.profiles
  for update to authenticated
  using ((select auth.uid()) = id)
  with check ((select auth.uid()) = id);

-- Trigger function in private schema to bootstrap profile & eco_point_wallets on sign-up
-- Note: raw_user_meta_data is ONLY used as display text, NEVER for authorization decisions.
create or replace function private.handle_new_auth_user()
returns trigger
language plpgsql
security definer
set search_path = ''
as $$
declare
  v_display_name text;
  v_initials text;
begin
  v_display_name := coalesce(
    nullif(trim(new.raw_user_meta_data ->> 'full_name'), ''),
    split_part(coalesce(new.email, 'pengguna'), '@', 1)
  );

  v_initials := upper(left(regexp_replace(v_display_name, '[^a-zA-Z0-9]', '', 'g'), 2));
  if length(v_initials) = 0 then
    v_initials := 'GJ';
  end if;

  insert into public.profiles (id, full_name, phone, avatar_initials)
  values (new.id, v_display_name, new.phone, v_initials)
  on conflict (id) do nothing;

  insert into public.eco_point_wallets (user_id, point_balance, total_co2_kg, version)
  values (new.id, 0, 0, 1)
  on conflict (user_id) do nothing;

  return new;
end;
$$;

revoke execute on function private.handle_new_auth_user() from public, anon, authenticated;

drop trigger if exists on_auth_user_created on auth.users;
create trigger on_auth_user_created
after insert on auth.users
for each row execute function private.handle_new_auth_user();

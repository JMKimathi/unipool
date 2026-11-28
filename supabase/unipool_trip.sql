-- Run in Supabase → SQL Editor so fare/route columns exist.
-- Safe to re-run.

alter table if exists public."riderRequest" add column if not exists "destLatitude" double precision default 0;
alter table if exists public."riderRequest" add column if not exists "destLongitude" double precision default 0;
alter table if exists public."riderRequest" add column if not exists "estimatedFareKes" integer default 0;
alter table if exists public."riderRequest" add column if not exists "seatShareKes" integer default 0;
alter table if exists public."riderRequest" add column if not exists "distanceKm" double precision default 0;
alter table if exists public."riderRequest" add column if not exists "etaMinutes" integer default 0;
alter table if exists public."riderRequest" add column if not exists "detourKm" double precision default 0;
alter table if exists public."riderRequest" add column if not exists "seatsRequested" integer default 1;
alter table if exists public."riderRequest" add column if not exists "occupiedSeats" integer default 1;
alter table if exists public."riderRequest" add column if not exists "acceptedRide" boolean default false;
alter table if exists public."riderRequest" add column if not exists "status" text default 'PENDING';

alter table if exists public.driver_ride add column if not exists "maxSeats" integer default 4;
alter table if exists public.driver_ride add column if not exists "availableSeats" integer default 4;

update public.driver_ride
set "maxSeats" = coalesce("maxSeats", 4),
    "availableSeats" = coalesce("availableSeats", 4);

-- Live updates: let the app hear about changes to these tables.
do $$
begin
  if not exists (select 1 from pg_publication_tables
                 where pubname = 'supabase_realtime' and tablename = 'riderRequest') then
    alter publication supabase_realtime add table public."riderRequest";
  end if;
  if not exists (select 1 from pg_publication_tables
                 where pubname = 'supabase_realtime' and tablename = 'driver_ride') then
    alter publication supabase_realtime add table public.driver_ride;
  end if;
end $$;

-- Any email can sign up. Removes the old Strathmore-only check if it was added.
drop trigger if exists only_strathmore_emails on auth.users;
drop function if exists public.only_strathmore_emails();

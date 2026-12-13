-- Weekly availability windows used by the group scheduling assistant.
-- day_of_week: 0 = Monday ... 6 = Sunday. Minutes are counted from midnight (local time).
create table if not exists public.user_availability (
  id uuid primary key default gen_random_uuid(),
  user_id uuid not null references auth.users (id) on delete cascade default auth.uid(),
  day_of_week smallint not null check (day_of_week between 0 and 6),
  start_minute smallint not null check (start_minute between 0 and 1439),
  end_minute smallint not null check (end_minute between 1 and 1440),
  check (end_minute > start_minute)
);

create index if not exists user_availability_user_idx on public.user_availability (user_id);

alter table public.user_availability enable row level security;

drop policy if exists "Users manage their own availability" on public.user_availability;
create policy "Users manage their own availability"
  on public.user_availability for all to authenticated
  using (user_id = (select auth.uid()))
  with check (user_id = (select auth.uid()));

grant select, insert, delete on public.user_availability to authenticated;

-- Availability of everyone in a saved group (owner and members), for the group's owner or members only.
create or replace function duofinder_private.group_availability(p_group_id uuid)
returns table (user_id uuid, day_of_week smallint, start_minute smallint, end_minute smallint)
language plpgsql
security definer
set search_path = ''
as $$
declare
  v_me uuid := auth.uid();
begin
  if v_me is null then
    raise exception 'Sign in first.';
  end if;

  if not exists (select 1 from public.groups g where g.id = p_group_id and g.owner_id = v_me)
     and not exists (select 1 from public.group_members m where m.group_id = p_group_id and m.user_id = v_me) then
    raise exception 'You are not in this group.';
  end if;

  return query
  select a.user_id, a.day_of_week, a.start_minute, a.end_minute
  from public.user_availability a
  where a.user_id in (
    select g.owner_id from public.groups g where g.id = p_group_id
    union
    select m.user_id from public.group_members m where m.group_id = p_group_id
  );
end;
$$;

create or replace function public.group_availability(p_group_id uuid)
returns table (user_id uuid, day_of_week smallint, start_minute smallint, end_minute smallint)
language sql
security invoker
set search_path = ''
as $$
  select * from duofinder_private.group_availability(p_group_id);
$$;

revoke all on function duofinder_private.group_availability(uuid) from public;
revoke all on function public.group_availability(uuid) from public, anon;
grant execute on function duofinder_private.group_availability(uuid) to authenticated;
grant execute on function public.group_availability(uuid) to authenticated;

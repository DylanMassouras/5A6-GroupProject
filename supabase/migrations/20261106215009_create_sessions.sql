create table public.sessions (
    id uuid primary key default gen_random_uuid(),

    host_id uuid not null
        references public.profiles(id) on delete cascade,

    game_name text not null
        check (length(trim(game_name)) > 0),

    platform text not null
        check (length(trim(platform)) > 0),

    description text not null default '',
    image_url text,

    session_start_time timestamptz not null,

    capacity integer not null
        check (capacity >= 2),

    created_at timestamptz not null default now()
);

create index sessions_host_id_idx
    on public.sessions (host_id);

create index sessions_start_time_idx
    on public.sessions (session_start_time);

alter table public.sessions enable row level security;

revoke all on public.sessions from anon, authenticated;

grant select on public.sessions to authenticated;

grant insert (
    host_id,
    game_name,
    platform,
    description,
    image_url,
    session_start_time,
    capacity
) on public.sessions to authenticated;

create policy "Signed-in users can view sessions"
on public.sessions
for select to authenticated
using (true);

create policy "Users can create their own future sessions"
on public.sessions
for insert to authenticated
with check (
    (select auth.uid()) = host_id
    and session_start_time > now()
);

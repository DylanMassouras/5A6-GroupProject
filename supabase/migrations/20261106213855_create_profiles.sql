create table public.profiles (
    id uuid primary key references auth.users(id) on delete cascade,

    username text not null
        check (username ~ '^[A-Za-z0-9_]{3,30}$'),

    avatar_url text,
    favourite_games text[] not null default '{}',
    platforms text[] not null default '{}',
    skill_level text,
    play_preferences text,

    created_at timestamptz not null default now()
);

create unique index profiles_username_unique
    on public.profiles (lower(username));

alter table public.profiles enable row level security;

revoke all on public.profiles from anon, authenticated;

grant select on public.profiles to authenticated;

grant insert (
    id,
    username,
    avatar_url,
    favourite_games,
    platforms,
    skill_level,
    play_preferences
) on public.profiles to authenticated;

grant update (
    username,
    avatar_url,
    favourite_games,
    platforms,
    skill_level,
    play_preferences
) on public.profiles to authenticated;

create policy "Signed-in users can view profiles"
on public.profiles
for select to authenticated
using (true);

create policy "Users can create their own profile"
on public.profiles
for insert to authenticated
with check ((select auth.uid()) = id);

create policy "Users can update their own profile"
on public.profiles
for update to authenticated
using ((select auth.uid()) = id)
with check ((select auth.uid()) = id);

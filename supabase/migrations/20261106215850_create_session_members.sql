create table public.session_members (
    session_id uuid not null
        references public.sessions(id) on delete cascade,

    user_id uuid not null
        references public.profiles(id) on delete cascade,

    joined_at timestamptz not null default now(),

    primary key (session_id, user_id)
);

create index session_members_user_id_idx
    on public.session_members (user_id);

alter table public.session_members enable row level security;

revoke all on public.session_members from anon, authenticated;

grant select on public.session_members to authenticated;

create policy "Signed-in users can view session members"
on public.session_members
for select to authenticated
using (true);

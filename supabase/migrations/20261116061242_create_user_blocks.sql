create table public.user_blocks (
    blocker_id uuid not null
        references public.profiles(id) on delete cascade,

    blocked_id uuid not null
        references public.profiles(id) on delete cascade,

    created_at timestamptz not null default now(),

    primary key (blocker_id, blocked_id),

    constraint user_blocks_no_self_block
        check (blocker_id <> blocked_id)
);

create index user_blocks_blocked_id_idx
    on public.user_blocks (blocked_id);

alter table public.user_blocks enable row level security;

revoke all on public.user_blocks
from public, anon, authenticated;

grant select on public.user_blocks
to authenticated;

create policy "Users can view their own block list"
on public.user_blocks
for select
to authenticated
using ((select auth.uid()) = blocker_id);

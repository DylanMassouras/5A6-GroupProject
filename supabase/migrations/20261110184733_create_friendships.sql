create table public.friendships (
    id uuid primary key default gen_random_uuid(),

    requester_id uuid not null
        references public.profiles(id) on delete cascade,

    recipient_id uuid not null
        references public.profiles(id) on delete cascade,

    status text not null default 'pending'
        check (
            status in ('pending', 'accepted', 'declined', 'cancelled')
        ),

    created_at timestamptz not null default now(),

    check (requester_id <> recipient_id)
);

create unique index friendships_pair_unique
    on public.friendships (
        least(requester_id, recipient_id),
        greatest(requester_id, recipient_id)
    );

create index friendships_requester_id_idx
    on public.friendships (requester_id);

create index friendships_recipient_id_idx
    on public.friendships (recipient_id);

alter table public.friendships enable row level security;

revoke all on public.friendships from anon, authenticated;

grant select on public.friendships to authenticated;

grant insert (
    requester_id,
    recipient_id
) on public.friendships to authenticated;

create policy "Participants can view their friendships"
on public.friendships
for select to authenticated
using (
    requester_id = (select auth.uid())
    or recipient_id = (select auth.uid())
);

create policy "Users can send their own friend requests"
on public.friendships
for insert to authenticated
with check (
    requester_id = (select auth.uid())
    and recipient_id <> (select auth.uid())
);

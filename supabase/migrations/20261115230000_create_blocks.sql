create table public.blocks (
    blocker_id uuid not null
        references public.profiles(id) on delete cascade,

    blocked_id uuid not null
        references public.profiles(id) on delete cascade,

    created_at timestamptz not null default now(),

    primary key (blocker_id, blocked_id),
    check (blocker_id <> blocked_id)
);

create index blocks_blocked_id_idx
    on public.blocks (blocked_id);

alter table public.blocks enable row level security;

revoke all on public.blocks from anon, authenticated;

grant select, delete on public.blocks to authenticated;

grant insert (blocker_id, blocked_id) on public.blocks to authenticated;

create policy "Users can view their own blocks"
on public.blocks
for select to authenticated
using (blocker_id = (select auth.uid()));

create policy "Users can block other players"
on public.blocks
for insert to authenticated
with check (
    blocker_id = (select auth.uid())
    and blocked_id <> (select auth.uid())
);

create policy "Users can unblock players"
on public.blocks
for delete to authenticated
using (blocker_id = (select auth.uid()));

create or replace function duofinder_private.send_friend_request(
    p_recipient_id uuid
)
returns public.friendships
language plpgsql
security definer
set search_path = ''
as $$
declare
    current_user_id uuid := auth.uid();
    target_friendship public.friendships%rowtype;
begin
    if current_user_id is null then
        raise exception 'Sign in before sending friend requests.';
    end if;

    if p_recipient_id is null then
        raise exception 'Choose a recipient.';
    end if;

    if p_recipient_id = current_user_id then
        raise exception 'You cannot send yourself a friend request.';
    end if;

    if exists (
        select 1
        from public.blocks b
        where (b.blocker_id = current_user_id and b.blocked_id = p_recipient_id)
           or (b.blocker_id = p_recipient_id and b.blocked_id = current_user_id)
    ) then
        raise exception 'You cannot send a friend request to this player.';
    end if;

    insert into public.friendships as existing (
        requester_id,
        recipient_id
    )
    values (current_user_id, p_recipient_id)
    on conflict (
        (least(requester_id, recipient_id)),
        (greatest(requester_id, recipient_id))
    )
    do update
    set requester_id = excluded.requester_id,
        recipient_id = excluded.recipient_id,
        status = 'pending'
    where existing.status in ('declined', 'cancelled')
    returning * into target_friendship;

    if not found then
        raise exception
            'A pending request or accepted friendship already exists.';
    end if;

    return target_friendship;
end;
$$;

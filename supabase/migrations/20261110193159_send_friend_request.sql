create function duofinder_private.send_friend_request(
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

revoke all on function
    duofinder_private.send_friend_request(uuid)
from public, anon, authenticated;

grant execute on function
    duofinder_private.send_friend_request(uuid)
to authenticated;

create function public.send_friend_request(p_recipient_id uuid)
returns setof public.friendships
language sql
security invoker
set search_path = ''
as $$
    select *
    from duofinder_private.send_friend_request(p_recipient_id);
$$;

revoke all on function public.send_friend_request(uuid)
from public, anon, authenticated;

grant execute on function public.send_friend_request(uuid)
to authenticated;

revoke insert (requester_id, recipient_id)
on public.friendships
from authenticated;

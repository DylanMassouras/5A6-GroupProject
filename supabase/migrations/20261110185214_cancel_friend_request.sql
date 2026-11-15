create function duofinder_private.cancel_friend_request(
    p_friendship_id uuid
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
        raise exception 'Sign in before cancelling friend requests.';
    end if;

    update public.friendships f
    set status = 'cancelled'
    where f.id = p_friendship_id
      and f.requester_id = current_user_id
      and f.status = 'pending'
    returning f.* into target_friendship;

    if not found then
        raise exception 'Your pending friend request was not found.';
    end if;

    return target_friendship;
end;
$$;

revoke all on function
    duofinder_private.cancel_friend_request(uuid)
from public, anon, authenticated;

grant execute on function
    duofinder_private.cancel_friend_request(uuid)
to authenticated;

create function public.cancel_friend_request(
    p_friendship_id uuid
)
returns setof public.friendships
language sql
security invoker
set search_path = ''
as $$
    select *
    from duofinder_private.cancel_friend_request(p_friendship_id);
$$;

revoke all on function public.cancel_friend_request(uuid)
from public, anon, authenticated;

grant execute on function public.cancel_friend_request(uuid)
to authenticated;

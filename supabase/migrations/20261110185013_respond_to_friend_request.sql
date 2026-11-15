create function duofinder_private.respond_to_friend_request(
    p_friendship_id uuid,
    p_accept boolean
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
        raise exception 'Sign in before responding to friend requests.';
    end if;

    if p_accept is null then
        raise exception 'Choose whether to accept or decline.';
    end if;

    update public.friendships f
    set status = case
        when p_accept then 'accepted'
        else 'declined'
    end
    where f.id = p_friendship_id
      and f.recipient_id = current_user_id
      and f.status = 'pending'
    returning f.* into target_friendship;

    if not found then
        raise exception 'Your pending friend request was not found.';
    end if;

    return target_friendship;
end;
$$;

revoke all on function
    duofinder_private.respond_to_friend_request(uuid, boolean)
from public, anon, authenticated;

grant execute on function
    duofinder_private.respond_to_friend_request(uuid, boolean)
to authenticated;

create function public.respond_to_friend_request(
    p_friendship_id uuid,
    p_accept boolean
)
returns setof public.friendships
language sql
security invoker
set search_path = ''
as $$
    select *
    from duofinder_private.respond_to_friend_request(
        p_friendship_id,
        p_accept
    );
$$;

revoke all on function
    public.respond_to_friend_request(uuid, boolean)
from public, anon, authenticated;

grant execute on function
    public.respond_to_friend_request(uuid, boolean)
to authenticated;

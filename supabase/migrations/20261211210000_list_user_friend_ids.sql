create function duofinder_private.list_user_friend_ids(
    p_user_id uuid
)
returns table (friend_id uuid)
language plpgsql
stable
security definer
set search_path = ''
as $$
declare
    current_user_id uuid := auth.uid();
begin
    if current_user_id is null then
        raise exception 'Sign in before viewing friends.';
    end if;

    -- Hide the list when either user has blocked the other.
    if p_user_id <> current_user_id and exists (
        select 1
        from public.user_blocks b
        where (b.blocker_id = current_user_id and b.blocked_id = p_user_id)
           or (b.blocker_id = p_user_id and b.blocked_id = current_user_id)
    ) then
        return;
    end if;

    return query
    select case
        when f.requester_id = p_user_id then f.recipient_id
        else f.requester_id
    end
    from public.friendships f
    where f.status = 'accepted'
      and (f.requester_id = p_user_id or f.recipient_id = p_user_id);
end;
$$;

revoke all on function
    duofinder_private.list_user_friend_ids(uuid)
from public, anon, authenticated;

grant execute on function
    duofinder_private.list_user_friend_ids(uuid)
to authenticated;

create function public.list_user_friend_ids(
    p_user_id uuid
)
returns table (friend_id uuid)
language sql
stable
security invoker
set search_path = ''
as $$
    select *
    from duofinder_private.list_user_friend_ids(p_user_id);
$$;

revoke all on function public.list_user_friend_ids(uuid)
from public, anon, authenticated;

grant execute on function public.list_user_friend_ids(uuid)
to authenticated;

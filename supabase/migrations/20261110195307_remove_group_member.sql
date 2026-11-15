create function duofinder_private.remove_group_member(
    p_group_id uuid,
    p_user_id uuid
)
returns void
language plpgsql
security definer
set search_path = ''
as $$
declare
    current_user_id uuid := auth.uid();
    group_owner_id uuid;
begin
    if current_user_id is null then
        raise exception 'Sign in before removing group members.';
    end if;

    if p_user_id is null then
        raise exception 'Choose a member.';
    end if;

    select g.owner_id
    into group_owner_id
    from public.groups g
    where g.id = p_group_id
    for update;

    if not found then
        raise exception 'Group not found.';
    end if;

    if p_user_id = group_owner_id then
        raise exception 'The owner cannot be removed from their group.';
    end if;

    if current_user_id <> group_owner_id
       and current_user_id <> p_user_id then
        raise exception 'Only the owner can remove another member.';
    end if;

    delete from public.group_members
    where group_id = p_group_id
      and user_id = p_user_id;

    if not found then
        raise exception 'Group member not found.';
    end if;
end;
$$;

revoke all on function
    duofinder_private.remove_group_member(uuid, uuid)
from public, anon, authenticated;

grant execute on function
    duofinder_private.remove_group_member(uuid, uuid)
to authenticated;

create function public.remove_group_member(
    p_group_id uuid,
    p_user_id uuid
)
returns void
language sql
security invoker
set search_path = ''
as $$
    select duofinder_private.remove_group_member(
        p_group_id,
        p_user_id
    );
$$;

revoke all on function public.remove_group_member(uuid, uuid)
from public, anon, authenticated;

grant execute on function public.remove_group_member(uuid, uuid)
to authenticated;

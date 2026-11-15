create function duofinder_private.add_group_member(
    p_group_id uuid,
    p_user_id uuid
)
returns public.group_members
language plpgsql
security definer
set search_path = ''
as $$
declare
    current_user_id uuid := auth.uid();
    target_member public.group_members%rowtype;
begin
    if current_user_id is null then
        raise exception 'Sign in before adding group members.';
    end if;

    if p_user_id is null then
        raise exception 'Choose a friend to add.';
    end if;

    perform 1
    from public.groups g
    where g.id = p_group_id
      and g.owner_id = current_user_id
    for update;

    if not found then
        raise exception 'Group not found or you are not its owner.';
    end if;

    if p_user_id = current_user_id then
        raise exception 'The owner is already part of the group.';
    end if;

    perform 1
    from public.friendships f
    where f.status = 'accepted'
      and (
          (
              f.requester_id = current_user_id
              and f.recipient_id = p_user_id
          )
          or (
              f.recipient_id = current_user_id
              and f.requester_id = p_user_id
          )
      )
    for share;

    if not found then
        raise exception 'You can only add accepted friends.';
    end if;

    insert into public.group_members (group_id, user_id)
    values (p_group_id, p_user_id)
    on conflict (group_id, user_id) do nothing
    returning * into target_member;

    if not found then
        raise exception 'This player is already a group member.';
    end if;

    return target_member;
end;
$$;

revoke all on function
    duofinder_private.add_group_member(uuid, uuid)
from public, anon, authenticated;

grant execute on function
    duofinder_private.add_group_member(uuid, uuid)
to authenticated;

create function public.add_group_member(
    p_group_id uuid,
    p_user_id uuid
)
returns setof public.group_members
language sql
security invoker
set search_path = ''
as $$
    select *
    from duofinder_private.add_group_member(
        p_group_id,
        p_user_id
    );
$$;

revoke all on function public.add_group_member(uuid, uuid)
from public, anon, authenticated;

grant execute on function public.add_group_member(uuid, uuid)
to authenticated;

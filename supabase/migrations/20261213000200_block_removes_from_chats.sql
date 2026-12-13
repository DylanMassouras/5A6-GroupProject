-- Blocking also removes the blocked player from every group chat the blocker owns.
create or replace function duofinder_private.block_user(p_user_id uuid)
returns void
language plpgsql
security definer
set search_path = ''
as $$
declare
    current_user_id uuid := auth.uid();
begin
    if current_user_id is null then
        raise exception 'Sign in before blocking users.';
    end if;

    if p_user_id is null then
        raise exception 'Choose a user.';
    end if;

    if p_user_id = current_user_id then
        raise exception 'You cannot block yourself.';
    end if;

    perform pg_catalog.pg_advisory_xact_lock(
        pg_catalog.hashtextextended(
            least(current_user_id, p_user_id)::text || ':' ||
            greatest(current_user_id, p_user_id)::text,
            0
        )
    );

    insert into public.user_blocks (
        blocker_id,
        blocked_id
    )
    values (
        current_user_id,
        p_user_id
    )
    on conflict (blocker_id, blocked_id) do nothing;

    update public.friendships
    set status = 'cancelled'
    where status in ('pending', 'accepted')
      and (
          (requester_id = current_user_id and recipient_id = p_user_id)
          or
          (requester_id = p_user_id and recipient_id = current_user_id)
      );

    delete from public.group_members gm
    using public.groups g
    where gm.group_id = g.id
      and g.owner_id = current_user_id
      and gm.user_id = p_user_id;
end;
$$;

-- Players blocked before this migration are removed too.
delete from public.group_members gm
using public.groups g, public.user_blocks b
where gm.group_id = g.id
  and g.owner_id = b.blocker_id
  and gm.user_id = b.blocked_id;

create function duofinder_private.unblock_user(p_user_id uuid)
returns void
language plpgsql
security definer
set search_path = ''
as $$
declare
    current_user_id uuid := auth.uid();
begin
    if current_user_id is null then
        raise exception 'Sign in before unblocking users.';
    end if;

    if p_user_id is null then
        raise exception 'Choose a user.';
    end if;

    if p_user_id = current_user_id then
        raise exception 'You cannot unblock yourself.';
    end if;

    perform pg_catalog.pg_advisory_xact_lock(
        pg_catalog.hashtextextended(
            least(current_user_id, p_user_id)::text || ':' ||
            greatest(current_user_id, p_user_id)::text,
            0
        )
    );

    delete from public.user_blocks
    where blocker_id = current_user_id
      and blocked_id = p_user_id;
end;
$$;

revoke all on function duofinder_private.unblock_user(uuid)
from public, anon, authenticated;

grant execute on function duofinder_private.unblock_user(uuid)
to authenticated;

create function public.unblock_user(p_user_id uuid)
returns void
language sql
security invoker
set search_path = ''
as $$
    select duofinder_private.unblock_user(p_user_id);
$$;

revoke all on function public.unblock_user(uuid)
from public, anon, authenticated;

grant execute on function public.unblock_user(uuid)
to authenticated;

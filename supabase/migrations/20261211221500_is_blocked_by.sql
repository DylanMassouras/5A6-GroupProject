create function duofinder_private.is_blocked_by(
    p_user_id uuid
)
returns boolean
language sql
stable
security definer
set search_path = ''
as $$
    select exists (
        select 1
        from public.user_blocks b
        where b.blocker_id = p_user_id
          and b.blocked_id = auth.uid()
    );
$$;

revoke all on function duofinder_private.is_blocked_by(uuid)
from public, anon, authenticated;

grant execute on function duofinder_private.is_blocked_by(uuid)
to authenticated;

create function public.is_blocked_by(
    p_user_id uuid
)
returns boolean
language sql
stable
security invoker
set search_path = ''
as $$
    select duofinder_private.is_blocked_by(p_user_id);
$$;

revoke all on function public.is_blocked_by(uuid)
from public, anon, authenticated;

grant execute on function public.is_blocked_by(uuid)
to authenticated;

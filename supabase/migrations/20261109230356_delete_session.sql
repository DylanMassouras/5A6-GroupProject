create function duofinder_private.delete_session(
    p_session_id uuid
)
returns void
language plpgsql
security definer
set search_path = ''
as $$
declare
    current_user_id uuid := auth.uid();
begin
    if current_user_id is null then
        raise exception 'Sign in before deleting sessions.';
    end if;

    delete from public.sessions
    where id = p_session_id
      and host_id = current_user_id;

    if not found then
        raise exception 'Session not found or you are not its host.';
    end if;
end;
$$;

revoke all on function
    duofinder_private.delete_session(uuid)
from public, anon, authenticated;

grant execute on function
    duofinder_private.delete_session(uuid)
to authenticated;

create function public.delete_session(p_session_id uuid)
returns void
language sql
security invoker
set search_path = ''
as $$
    select duofinder_private.delete_session(p_session_id);
$$;

revoke all on function public.delete_session(uuid)
from public, anon, authenticated;

grant execute on function public.delete_session(uuid)
to authenticated;

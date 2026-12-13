-- Removes sessions whose start time has passed. Any signed-in client can trigger it, and the
-- resulting DELETE events reach every client through the sessions realtime publication.
-- Members, join requests and roster events are removed by their existing cascades.
create function duofinder_private.delete_expired_sessions()
returns void
language plpgsql
security definer
set search_path = ''
as $$
begin
    if auth.uid() is null then
        raise exception 'Sign in before cleaning up sessions.';
    end if;

    delete from public.sessions
    where session_start_time <= now();
end;
$$;

revoke all on function
    duofinder_private.delete_expired_sessions()
from public, anon, authenticated;

grant execute on function
    duofinder_private.delete_expired_sessions()
to authenticated;

create function public.delete_expired_sessions()
returns void
language sql
security invoker
set search_path = ''
as $$
    select duofinder_private.delete_expired_sessions();
$$;

revoke all on function public.delete_expired_sessions()
from public, anon, authenticated;

grant execute on function public.delete_expired_sessions()
to authenticated;

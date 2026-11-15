create function duofinder_private.leave_session(
    p_session_id uuid
)
returns void
language plpgsql
security definer
set search_path = ''
as $$
declare
    current_user_id uuid := auth.uid();
    target_session public.sessions%rowtype;
begin
    if current_user_id is null then
        raise exception 'Sign in before leaving a session.';
    end if;

    select s.*
    into target_session
    from public.sessions s
    where s.id = p_session_id
    for update;

    if not found then
        raise exception 'Session not found.';
    end if;

    if target_session.host_id = current_user_id then
        raise exception 'The host cannot leave their own session.';
    end if;

    delete from public.session_members
    where session_id = p_session_id
      and user_id = current_user_id;

    if not found then
        raise exception 'You are not a member of this session.';
    end if;

    update public.join_requests
    set status = 'cancelled'
    where session_id = p_session_id
      and requester_id = current_user_id
      and status = 'accepted';
end;
$$;

revoke all on function
    duofinder_private.leave_session(uuid)
from public, anon, authenticated;

grant execute on function
    duofinder_private.leave_session(uuid)
to authenticated;

create function public.leave_session(p_session_id uuid)
returns void
language sql
security invoker
set search_path = ''
as $$
    select duofinder_private.leave_session(p_session_id);
$$;

revoke all on function public.leave_session(uuid)
from public, anon, authenticated;

grant execute on function public.leave_session(uuid)
to authenticated;

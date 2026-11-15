create function duofinder_private.request_to_join(
    p_session_id uuid
)
returns public.join_requests
language plpgsql
security definer
set search_path = ''
as $$
declare
    current_user_id uuid := auth.uid();
    target_session public.sessions%rowtype;
    target_request public.join_requests%rowtype;
    member_count bigint;
begin
    if current_user_id is null then
        raise exception 'Sign in before requesting to join.';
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
        raise exception 'You already host this session.';
    end if;

    if target_session.session_start_time <= clock_timestamp() then
        raise exception 'This session has expired.';
    end if;

    if exists (
        select 1
        from public.session_members m
        where m.session_id = p_session_id
          and m.user_id = current_user_id
    ) then
        raise exception 'You are already a member.';
    end if;

    select count(*)
    into member_count
    from public.session_members m
    where m.session_id = p_session_id;

    if member_count + 1 >= target_session.capacity then
        raise exception 'This session is full.';
    end if;

    insert into public.join_requests as existing (
        session_id,
        requester_id
    )
    values (p_session_id, current_user_id)
    on conflict (session_id, requester_id)
    do update set status = 'pending'
    where existing.status in ('declined', 'cancelled')
    returning * into target_request;

    if not found then
        raise exception 'You already have a pending or accepted request.';
    end if;

    return target_request;
end;
$$;

revoke all on function
    duofinder_private.request_to_join(uuid)
from public, anon, authenticated;

grant execute on function
    duofinder_private.request_to_join(uuid)
to authenticated;

create function public.request_to_join(p_session_id uuid)
returns setof public.join_requests
language sql
security invoker
set search_path = ''
as $$
    select *
    from duofinder_private.request_to_join(p_session_id);
$$;

revoke all on function public.request_to_join(uuid)
from public, anon, authenticated;

grant execute on function public.request_to_join(uuid)
to authenticated;

revoke insert (session_id, requester_id)
on public.join_requests
from authenticated;

-- Players cannot see or join sessions hosted by someone who blocked them. A player who is
-- already in the lobby keeps seeing it so they can still leave.
drop policy "Signed-in users can view sessions" on public.sessions;

create policy "Signed-in users can view sessions"
on public.sessions
for select to authenticated
using (
    host_id = (select auth.uid())
    or not duofinder_private.is_blocked_by(host_id)
    or exists (
        select 1
        from public.session_members m
        where m.session_id = sessions.id
          and m.user_id = (select auth.uid())
    )
);

create or replace function duofinder_private.request_to_join(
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

    if duofinder_private.is_blocked_by(target_session.host_id) then
        raise exception 'Session not found.';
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

create schema duofinder_private;

revoke all on schema duofinder_private
from public, anon, authenticated;

grant usage on schema duofinder_private to authenticated;

create function duofinder_private.accept_join_request(
    p_request_id uuid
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
        raise exception 'Sign in before approving requests.';
    end if;

    select s.*
    into target_session
    from public.sessions s
    join public.join_requests r on r.session_id = s.id
    where r.id = p_request_id
      and s.host_id = current_user_id
    for update of s;

    if not found then
        raise exception 'Request not found or you are not its host.';
    end if;

    select r.*
    into target_request
    from public.join_requests r
    where r.id = p_request_id
      and r.session_id = target_session.id
    for update;

    if not found then
        raise exception 'Request not found.';
    end if;

    if target_request.status <> 'pending' then
        raise exception 'This request is no longer pending.';
    end if;

    if target_session.session_start_time <= clock_timestamp() then
        raise exception 'This session has expired.';
    end if;

    if target_request.requester_id = target_session.host_id then
        raise exception 'The host is already part of the session.';
    end if;

    if exists (
        select 1
        from public.session_members m
        where m.session_id = target_session.id
          and m.user_id = target_request.requester_id
    ) then
        raise exception 'This player is already a member.';
    end if;

    select count(*)
    into member_count
    from public.session_members m
    where m.session_id = target_session.id;

    if member_count + 1 >= target_session.capacity then
        raise exception 'This session is full.';
    end if;

    insert into public.session_members (session_id, user_id)
    values (target_session.id, target_request.requester_id);

    update public.join_requests
    set status = 'accepted'
    where id = target_request.id
    returning * into target_request;

    return target_request;
end;
$$;

revoke all on function
    duofinder_private.accept_join_request(uuid)
from public, anon, authenticated;

grant execute on function
    duofinder_private.accept_join_request(uuid)
to authenticated;

create function public.accept_join_request(p_request_id uuid)
returns setof public.join_requests
language sql
security invoker
set search_path = ''
as $$
    select *
    from duofinder_private.accept_join_request(p_request_id);
$$;

revoke all on function public.accept_join_request(uuid)
from public, anon, authenticated;

grant execute on function public.accept_join_request(uuid)
to authenticated;

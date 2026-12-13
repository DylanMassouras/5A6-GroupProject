-- Connections and groups gaps: microphone status, reports, saved teams, auto-declining
-- requests once a lobby fills, and game invites.

-- Microphone status shown to hosts reviewing a join request.
alter table public.profiles add column if not exists has_microphone boolean;

grant insert (has_microphone), update (has_microphone) on public.profiles to authenticated;

-- Reports -------------------------------------------------------------------------------
create table public.user_reports (
    id uuid primary key default gen_random_uuid(),

    reporter_id uuid not null
        references public.profiles(id) on delete cascade,

    reported_id uuid not null
        references public.profiles(id) on delete cascade,

    category text not null
        check (category in ('harassment_toxicity', 'cheating', 'inappropriate_content')),

    description text not null default ''
        check (length(description) <= 1000),

    created_at timestamptz not null default now(),

    check (reporter_id <> reported_id)
);

create index user_reports_reported_id_idx
    on public.user_reports (reported_id);

-- No policies and no grants: reports are written through report_user and read by admins only.
alter table public.user_reports enable row level security;

revoke all on public.user_reports from anon, authenticated;

create function duofinder_private.report_user(
    p_user_id uuid,
    p_category text,
    p_description text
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
        raise exception 'Sign in before reporting a user.';
    end if;

    if p_user_id = current_user_id then
        raise exception 'You cannot report yourself.';
    end if;

    insert into public.user_reports (reporter_id, reported_id, category, description)
    values (current_user_id, p_user_id, p_category, coalesce(trim(p_description), ''));
end;
$$;

revoke all on function duofinder_private.report_user(uuid, text, text)
from public, anon, authenticated;

grant execute on function duofinder_private.report_user(uuid, text, text)
to authenticated;

create function public.report_user(p_user_id uuid, p_category text, p_description text default '')
returns void
language sql
security invoker
set search_path = ''
as $$
    select duofinder_private.report_user(p_user_id, p_category, p_description);
$$;

revoke all on function public.report_user(uuid, text, text)
from public, anon, authenticated;

grant execute on function public.report_user(uuid, text, text)
to authenticated;

-- Session event kinds ---------------------------------------------------------------------
alter table public.session_events
    drop constraint session_events_kind_check;

alter table public.session_events
    add constraint session_events_kind_check
    check (kind in (
        'member_joined', 'member_left', 'session_expired', 'session_started', 'member_kicked',
        'session_unfilled', 'lobby_closed', 'session_invite'
    ));

-- Saved teams -----------------------------------------------------------------------------
-- Any participant saves the current roster as a group they own.
create function duofinder_private.save_session_team(
    p_session_id uuid,
    p_name text
)
returns uuid
language plpgsql
security definer
set search_path = ''
as $$
declare
    current_user_id uuid := auth.uid();
    target_session public.sessions%rowtype;
    new_group_id uuid;
begin
    if current_user_id is null then
        raise exception 'Sign in before saving a team.';
    end if;

    select s.*
    into target_session
    from public.sessions s
    where s.id = p_session_id;

    if not found then
        raise exception 'Session not found.';
    end if;

    if target_session.host_id <> current_user_id and not exists (
        select 1 from public.session_members m
        where m.session_id = p_session_id and m.user_id = current_user_id
    ) then
        raise exception 'Only players in the session can save its team.';
    end if;

    insert into public.groups (owner_id, name, description)
    values (
        current_user_id,
        left(trim(p_name), 100),
        target_session.game_name || ' (' || target_session.platform || ')'
    )
    returning id into new_group_id;

    insert into public.group_members (group_id, user_id)
    select new_group_id, r.user_id
    from (
        select target_session.host_id as user_id
        union
        select m.user_id from public.session_members m where m.session_id = p_session_id
    ) r
    where r.user_id <> current_user_id
      and not duofinder_private.is_blocked_by(r.user_id)
      and not exists (
          select 1 from public.blocks b
          where b.blocker_id = current_user_id and b.blocked_id = r.user_id
      );

    return new_group_id;
end;
$$;

revoke all on function duofinder_private.save_session_team(uuid, text)
from public, anon, authenticated;

grant execute on function duofinder_private.save_session_team(uuid, text)
to authenticated;

create function public.save_session_team(p_session_id uuid, p_name text)
returns uuid
language sql
security invoker
set search_path = ''
as $$
    select duofinder_private.save_session_team(p_session_id, p_name);
$$;

revoke all on function public.save_session_team(uuid, text)
from public, anon, authenticated;

grant execute on function public.save_session_team(uuid, text)
to authenticated;

-- Invites ---------------------------------------------------------------------------------
-- The host invites a friend, or every member of a saved group, to their session.
create function duofinder_private.invite_to_session(
    p_session_id uuid,
    p_user_ids uuid[]
)
returns integer
language plpgsql
security definer
set search_path = ''
as $$
declare
    current_user_id uuid := auth.uid();
    target_session public.sessions%rowtype;
    invited integer;
begin
    if current_user_id is null then
        raise exception 'Sign in before inviting players.';
    end if;

    select s.*
    into target_session
    from public.sessions s
    where s.id = p_session_id and s.host_id = current_user_id;

    if not found then
        raise exception 'Session not found or you are not its host.';
    end if;

    if target_session.session_start_time <= clock_timestamp() then
        raise exception 'This session has expired.';
    end if;

    with targets as (
        select distinct u as user_id
        from unnest(p_user_ids) u
        where u <> current_user_id
          and not exists (
              select 1 from public.session_members m
              where m.session_id = p_session_id and m.user_id = u
          )
          and not exists (
              select 1 from public.blocks b
              where (b.blocker_id = current_user_id and b.blocked_id = u)
                 or (b.blocker_id = u and b.blocked_id = current_user_id)
          )
          and exists (
              select 1 from public.friendships f
              where f.status = 'accepted'
                and ((f.requester_id = current_user_id and f.recipient_id = u)
                  or (f.recipient_id = current_user_id and f.requester_id = u))
          )
    ), inserted as (
        insert into public.session_events (recipient_id, actor_id, session_id, kind, session_title)
        select t.user_id, current_user_id, p_session_id, 'session_invite',
               target_session.game_name || ' (' || target_session.platform || ')'
        from targets t
        returning 1
    )
    select count(*) into invited from inserted;

    return invited;
end;
$$;

revoke all on function duofinder_private.invite_to_session(uuid, uuid[])
from public, anon, authenticated;

grant execute on function duofinder_private.invite_to_session(uuid, uuid[])
to authenticated;

create function public.invite_to_session(p_session_id uuid, p_user_ids uuid[])
returns integer
language sql
security invoker
set search_path = ''
as $$
    select duofinder_private.invite_to_session(p_session_id, p_user_ids);
$$;

revoke all on function public.invite_to_session(uuid, uuid[])
from public, anon, authenticated;

grant execute on function public.invite_to_session(uuid, uuid[])
to authenticated;

-- Filling the lobby declines the remaining pending requests ------------------------------------
create or replace function duofinder_private.accept_join_request(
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

    -- Host plus members, including the player just added.
    if member_count + 2 >= target_session.capacity then
        update public.join_requests
        set status = 'declined'
        where session_id = target_session.id
          and status = 'pending';
    end if;

    return target_request;
end;
$$;

-- Host lobby: kick players, go ahead with an unfilled lobby, and a group chat per session.
alter table public.sessions
    add column proceed_anyway boolean not null default false;

alter table public.sessions
    add column chat_group_id uuid references public.groups(id) on delete set null;

alter table public.session_events
    drop constraint session_events_kind_check;

alter table public.session_events
    add constraint session_events_kind_check
    check (kind in (
        'member_joined', 'member_left', 'session_expired', 'session_started', 'member_kicked'
    ));

-- Kicking cancels an accepted join request, so the player can request to join again.
create function duofinder_private.kick_session_member(
    p_session_id uuid,
    p_user_id uuid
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
        raise exception 'Sign in before removing players.';
    end if;

    select s.*
    into target_session
    from public.sessions s
    where s.id = p_session_id
    for update;

    if not found then
        raise exception 'Session not found.';
    end if;

    if target_session.host_id <> current_user_id then
        raise exception 'Only the host can remove players.';
    end if;

    if p_user_id = target_session.host_id then
        raise exception 'The host cannot be removed.';
    end if;

    delete from public.session_members
    where session_id = p_session_id
      and user_id = p_user_id;

    if not found then
        raise exception 'This player is not in the session.';
    end if;

    update public.join_requests
    set status = 'cancelled'
    where session_id = p_session_id
      and requester_id = p_user_id
      and status = 'accepted';

    insert into public.session_events (recipient_id, actor_id, session_id, kind, session_title)
    values (
        p_user_id,
        current_user_id,
        p_session_id,
        'member_kicked',
        target_session.game_name || ' (' || target_session.platform || ')'
    );
end;
$$;

revoke all on function duofinder_private.kick_session_member(uuid, uuid)
from public, anon, authenticated;

grant execute on function duofinder_private.kick_session_member(uuid, uuid)
to authenticated;

create function public.kick_session_member(p_session_id uuid, p_user_id uuid)
returns void
language sql
security invoker
set search_path = ''
as $$
    select duofinder_private.kick_session_member(p_session_id, p_user_id);
$$;

revoke all on function public.kick_session_member(uuid, uuid)
from public, anon, authenticated;

grant execute on function public.kick_session_member(uuid, uuid)
to authenticated;

-- Lets the host go ahead with a lobby that is not full, as long as more than 2 players
-- (including the host) are in it.
create function duofinder_private.set_session_proceed(
    p_session_id uuid,
    p_proceed boolean
)
returns void
language plpgsql
security definer
set search_path = ''
as $$
declare
    current_user_id uuid := auth.uid();
    target_session public.sessions%rowtype;
    occupied bigint;
begin
    if current_user_id is null then
        raise exception 'Sign in first.';
    end if;

    select s.*
    into target_session
    from public.sessions s
    where s.id = p_session_id
    for update;

    if not found then
        raise exception 'Session not found.';
    end if;

    if target_session.host_id <> current_user_id then
        raise exception 'Only the host can do this.';
    end if;

    if p_proceed then
        if target_session.session_start_time <= now() then
            raise exception 'This session has already started.';
        end if;

        select 1 + count(distinct m.user_id)
        into occupied
        from public.session_members m
        where m.session_id = p_session_id
          and m.user_id <> target_session.host_id;

        if occupied <= 2 then
            raise exception 'You need more than 2 players, including you, to go ahead.';
        end if;
    end if;

    update public.sessions
    set proceed_anyway = p_proceed
    where id = p_session_id;
end;
$$;

revoke all on function duofinder_private.set_session_proceed(uuid, boolean)
from public, anon, authenticated;

grant execute on function duofinder_private.set_session_proceed(uuid, boolean)
to authenticated;

create function public.set_session_proceed(p_session_id uuid, p_proceed boolean)
returns void
language sql
security invoker
set search_path = ''
as $$
    select duofinder_private.set_session_proceed(p_session_id, p_proceed);
$$;

revoke all on function public.set_session_proceed(uuid, boolean)
from public, anon, authenticated;

grant execute on function public.set_session_proceed(uuid, boolean)
to authenticated;

-- Creates the session's chat (a regular group owned by the host) on first use and syncs
-- the current roster into it.
create function duofinder_private.ensure_session_chat(p_session_id uuid)
returns uuid
language plpgsql
security definer
set search_path = ''
as $$
declare
    current_user_id uuid := auth.uid();
    target_session public.sessions%rowtype;
    chat_id uuid;
begin
    if current_user_id is null then
        raise exception 'Sign in first.';
    end if;

    select s.*
    into target_session
    from public.sessions s
    where s.id = p_session_id
    for update;

    if not found then
        raise exception 'Session not found.';
    end if;

    if target_session.host_id <> current_user_id then
        raise exception 'Only the host can open the lobby chat.';
    end if;

    chat_id := target_session.chat_group_id;

    if chat_id is null then
        insert into public.groups (owner_id, name, description)
        values (
            current_user_id,
            left(target_session.game_name || ' lobby', 100),
            'Chat for the ' || target_session.game_name || ' session.'
        )
        returning id into chat_id;

        update public.sessions
        set chat_group_id = chat_id
        where id = p_session_id;
    end if;

    insert into public.group_members (group_id, user_id)
    select chat_id, m.user_id
    from public.session_members m
    where m.session_id = p_session_id
      and m.user_id <> current_user_id
    on conflict (group_id, user_id) do nothing;

    delete from public.group_members gm
    where gm.group_id = chat_id
      and not exists (
          select 1
          from public.session_members m
          where m.session_id = p_session_id
            and m.user_id = gm.user_id
      );

    return chat_id;
end;
$$;

revoke all on function duofinder_private.ensure_session_chat(uuid)
from public, anon, authenticated;

grant execute on function duofinder_private.ensure_session_chat(uuid)
to authenticated;

create function public.ensure_session_chat(p_session_id uuid)
returns uuid
language sql
security invoker
set search_path = ''
as $$
    select duofinder_private.ensure_session_chat(p_session_id);
$$;

revoke all on function public.ensure_session_chat(uuid)
from public, anon, authenticated;

grant execute on function public.ensure_session_chat(uuid)
to authenticated;

-- Keeps the chat roster in step with the session roster once the chat exists.
create function duofinder_private.sync_session_chat_member()
returns trigger
language plpgsql
security definer
set search_path = ''
as $$
declare
    changed_session_id uuid;
    changed_user_id uuid;
    chat_id uuid;
    session_host_id uuid;
begin
    if tg_op = 'INSERT' then
        changed_session_id := new.session_id;
        changed_user_id := new.user_id;
    else
        changed_session_id := old.session_id;
        changed_user_id := old.user_id;
    end if;

    select s.chat_group_id, s.host_id
    into chat_id, session_host_id
    from public.sessions s
    where s.id = changed_session_id;

    if chat_id is null or changed_user_id = session_host_id then
        return null;
    end if;

    if tg_op = 'INSERT' then
        insert into public.group_members (group_id, user_id)
        values (chat_id, changed_user_id)
        on conflict (group_id, user_id) do nothing;
    else
        delete from public.group_members
        where group_id = chat_id
          and user_id = changed_user_id;
    end if;

    return null;
end;
$$;

revoke all on function duofinder_private.sync_session_chat_member()
from public, anon, authenticated;

create trigger session_members_sync_chat
after insert or delete on public.session_members
for each row execute function duofinder_private.sync_session_chat_member();

-- A chat for a session that never went ahead is not worth keeping.
create function duofinder_private.delete_unused_session_chat()
returns trigger
language plpgsql
security definer
set search_path = ''
as $$
begin
    if old.chat_group_id is not null and not old.proceed_anyway then
        delete from public.groups where id = old.chat_group_id;
    end if;

    return old;
end;
$$;

revoke all on function duofinder_private.delete_unused_session_chat()
from public, anon, authenticated;

create trigger sessions_delete_unused_chat
before delete on public.sessions
for each row execute function duofinder_private.delete_unused_session_chat();

create or replace function duofinder_private.delete_expired_sessions()
returns void
language plpgsql
security definer
set search_path = ''
as $$
begin
    if auth.uid() is null then
        raise exception 'Sign in before cleaning up sessions.';
    end if;

    -- Concurrent clients would otherwise each insert the same notices.
    perform pg_advisory_xact_lock(hashtext('delete_expired_sessions'));

    -- Full sessions need no notice. Unfilled ones either go ahead (the host chose to, with
    -- more than 2 players) or expire.
    with expired as (
        select s.id,
               s.host_id,
               s.capacity,
               s.game_name || ' (' || s.platform || ')' as title,
               1 + (
                   select count(distinct m.user_id)
                   from public.session_members m
                   where m.session_id = s.id
                     and m.user_id <> s.host_id
               ) as occupied,
               s.proceed_anyway as proceed
        from public.sessions s
        where s.session_start_time <= now()
    )
    insert into public.session_events (recipient_id, actor_id, session_id, kind, session_title)
    select recipient.user_id,
           e.host_id,
           e.id,
           case when e.proceed and e.occupied > 2 then 'session_started' else 'session_expired' end,
           e.title
    from expired e
    cross join lateral (
        select m.user_id
        from public.session_members m
        where m.session_id = e.id
          and m.user_id <> e.host_id
        union
        select e.host_id
        where not (e.proceed and e.occupied > 2)
    ) recipient
    where e.occupied < e.capacity;

    delete from public.sessions
    where session_start_time <= now();
end;
$$;

-- Notices that must outlive the session are kept; only roster changes are cleared.
create or replace function duofinder_private.delete_session_roster_events()
returns trigger
language plpgsql
security definer
set search_path = ''
as $$
begin
    delete from public.session_events
    where session_id = old.id
      and kind in ('member_joined', 'member_left');

    return old;
end;
$$;

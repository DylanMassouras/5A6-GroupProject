-- Lobbies outlive the session start: they stay until the host closes them (which removes every
-- player) or until they have been expired for a day.
alter table public.sessions
    add column expiry_notified boolean not null default false;

-- Sessions that expired before this migration already got their notices.
update public.sessions
set expiry_notified = true
where session_start_time <= now();

alter table public.session_events
    drop constraint session_events_kind_check;

alter table public.session_events
    add constraint session_events_kind_check
    check (kind in (
        'member_joined', 'member_left', 'session_expired', 'session_started', 'member_kicked',
        'session_unfilled', 'lobby_closed'
    ));

-- Host leaving: tell every other player, then delete the session. Members, join requests and
-- roster events go with it, and so does the lobby chat.
create function duofinder_private.close_session_lobby(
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
        raise exception 'Sign in before closing a lobby.';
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
        raise exception 'Only the host can close the lobby.';
    end if;

    insert into public.session_events (recipient_id, actor_id, session_id, kind, session_title)
    select distinct m.user_id,
           current_user_id,
           p_session_id,
           'lobby_closed',
           target_session.game_name || ' (' || target_session.platform || ')'
    from public.session_members m
    where m.session_id = p_session_id
      and m.user_id <> current_user_id;

    -- The chat is only kept for lobbies that went ahead; a closed lobby takes it with it.
    update public.sessions
    set proceed_anyway = false
    where id = p_session_id;

    delete from public.sessions
    where id = p_session_id;
end;
$$;

revoke all on function duofinder_private.close_session_lobby(uuid)
from public, anon, authenticated;

grant execute on function duofinder_private.close_session_lobby(uuid)
to authenticated;

create function public.close_session_lobby(p_session_id uuid)
returns void
language sql
security invoker
set search_path = ''
as $$
    select duofinder_private.close_session_lobby(p_session_id);
$$;

revoke all on function public.close_session_lobby(uuid)
from public, anon, authenticated;

grant execute on function public.close_session_lobby(uuid)
to authenticated;

-- Expiry now only sends the one-time notices; the lobby itself stays open.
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

    with due as (
        update public.sessions s
        set expiry_notified = true
        where s.session_start_time <= now()
          and not s.expiry_notified
        returning s.id, s.host_id, s.capacity, s.proceed_anyway,
                  s.game_name || ' (' || s.platform || ')' as title
    ),
    expired as (
        select d.*,
               1 + (
                   select count(distinct m.user_id)
                   from public.session_members m
                   where m.session_id = d.id
                     and m.user_id <> d.host_id
               ) as occupied
        from due d
    )
    insert into public.session_events (recipient_id, actor_id, session_id, kind, session_title)
    select recipient.user_id,
           e.host_id,
           e.id,
           case when e.proceed_anyway and e.occupied > 2 then 'session_started' else 'session_expired' end,
           e.title
    from expired e
    cross join lateral (
        select m.user_id
        from public.session_members m
        where m.session_id = e.id
          and m.user_id <> e.host_id
        union
        select e.host_id
        where not (e.proceed_anyway and e.occupied > 2)
    ) recipient
    where e.occupied < e.capacity;

    -- Abandoned lobbies are cleared a day after they expired.
    delete from public.sessions
    where session_start_time <= now() - interval '1 day';
end;
$$;

-- Lets a session_events row outlive its session so hosts and members can be told that a
-- session expired before it filled.
alter table public.session_events
    drop constraint session_events_session_id_fkey;

alter table public.session_events
    alter column session_id drop not null;

alter table public.session_events
    add constraint session_events_session_id_fkey
    foreign key (session_id) references public.sessions(id) on delete set null;

alter table public.session_events
    add column session_title text;

alter table public.session_events
    drop constraint session_events_kind_check;

alter table public.session_events
    add constraint session_events_kind_check
    check (kind in ('member_joined', 'member_left', 'session_expired'));

-- Roster events only make sense while their session exists; expiry notices are kept.
create function duofinder_private.delete_session_roster_events()
returns trigger
language plpgsql
security definer
set search_path = ''
as $$
begin
    delete from public.session_events
    where session_id = old.id
      and kind <> 'session_expired';

    return old;
end;
$$;

revoke all on function duofinder_private.delete_session_roster_events()
from public, anon, authenticated;

create trigger sessions_delete_roster_events
before delete on public.sessions
for each row execute function duofinder_private.delete_session_roster_events();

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

    -- Tell the host and joined players about sessions that expired without filling up.
    insert into public.session_events (recipient_id, actor_id, session_id, kind, session_title)
    select recipient.user_id, s.host_id, s.id, 'session_expired',
           s.game_name || ' (' || s.platform || ')'
    from public.sessions s
    cross join lateral (
        select s.host_id as user_id
        union
        select m.user_id
        from public.session_members m
        where m.session_id = s.id
    ) recipient
    where s.session_start_time <= now()
      and 1 + (
          select count(distinct m.user_id)
          from public.session_members m
          where m.session_id = s.id
            and m.user_id <> s.host_id
      ) < s.capacity;

    delete from public.sessions
    where session_start_time <= now();
end;
$$;

-- Warns a host shortly before an unfilled lobby expires so they can choose to go ahead.
alter table public.session_events
    drop constraint session_events_kind_check;

alter table public.session_events
    add constraint session_events_kind_check
    check (kind in (
        'member_joined', 'member_left', 'session_expired', 'session_started', 'member_kicked',
        'session_unfilled'
    ));

create function duofinder_private.notify_unfilled_sessions()
returns void
language plpgsql
security definer
set search_path = ''
as $$
begin
    if auth.uid() is null then
        raise exception 'Sign in before checking sessions.';
    end if;

    -- Concurrent clients would otherwise each insert the same notice.
    perform pg_advisory_xact_lock(hashtext('notify_unfilled_sessions'));

    insert into public.session_events (recipient_id, actor_id, session_id, kind, session_title)
    select s.host_id,
           s.host_id,
           s.id,
           'session_unfilled',
           s.game_name || ' (' || s.platform || ')'
    from public.sessions s
    cross join lateral (
        select 1 + count(distinct m.user_id) as occupied
        from public.session_members m
        where m.session_id = s.id
          and m.user_id <> s.host_id
    ) o
    where s.session_start_time > now()
      and s.session_start_time <= now() + interval '5 minutes'
      and not coalesce(s.proceed_anyway, false)
      and o.occupied < s.capacity
      and o.occupied > 2
      and not exists (
          select 1
          from public.session_events e
          where e.session_id = s.id
            and e.kind = 'session_unfilled'
      );
end;
$$;

revoke all on function duofinder_private.notify_unfilled_sessions()
from public, anon, authenticated;

grant execute on function duofinder_private.notify_unfilled_sessions()
to authenticated;

create function public.notify_unfilled_sessions()
returns void
language sql
security invoker
set search_path = ''
as $$
    select duofinder_private.notify_unfilled_sessions();
$$;

revoke all on function public.notify_unfilled_sessions()
from public, anon, authenticated;

grant execute on function public.notify_unfilled_sessions()
to authenticated;

-- Once the session is gone the heads-up is moot, so clear it with the roster notices.
create or replace function duofinder_private.delete_session_roster_events()
returns trigger
language plpgsql
security definer
set search_path = ''
as $$
begin
    delete from public.session_events
    where session_id = old.id
      and kind in ('member_joined', 'member_left', 'session_unfilled');

    return old;
end;
$$;

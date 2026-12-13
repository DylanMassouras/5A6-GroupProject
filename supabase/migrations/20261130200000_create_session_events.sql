create table public.session_events (
    id uuid primary key default gen_random_uuid(),

    recipient_id uuid not null
        references public.profiles(id) on delete cascade,

    actor_id uuid not null
        references public.profiles(id) on delete cascade,

    session_id uuid not null
        references public.sessions(id) on delete cascade,

    kind text not null
        check (kind in ('member_joined', 'member_left')),

    created_at timestamptz not null default now()
);

create index session_events_recipient_id_idx
    on public.session_events (recipient_id, created_at desc);

alter table public.session_events enable row level security;

revoke all on public.session_events from anon, authenticated;

grant select, delete on public.session_events to authenticated;

create policy "Recipients can view their session events"
on public.session_events
for select to authenticated
using (recipient_id = (select auth.uid()));

create policy "Recipients can dismiss their session events"
on public.session_events
for delete to authenticated
using (recipient_id = (select auth.uid()));

create function duofinder_private.record_roster_event()
returns trigger
language plpgsql
security definer
set search_path = ''
as $$
declare
    changed_member public.session_members%rowtype;
    event_kind text;
begin
    if tg_op = 'INSERT' then
        changed_member := new;
        event_kind := 'member_joined';
    else
        changed_member := old;
        event_kind := 'member_left';
    end if;

    -- A cascading session delete removes members too; nobody needs telling.
    if not exists (
        select 1 from public.sessions s where s.id = changed_member.session_id
    ) then
        return null;
    end if;

    insert into public.session_events (recipient_id, actor_id, session_id, kind)
    select recipient.user_id, changed_member.user_id, changed_member.session_id, event_kind
    from (
        select s.host_id as user_id
        from public.sessions s
        where s.id = changed_member.session_id
        union
        select m.user_id
        from public.session_members m
        where m.session_id = changed_member.session_id
    ) recipient
    where recipient.user_id <> changed_member.user_id;

    return null;
end;
$$;

revoke all on function duofinder_private.record_roster_event()
from public, anon, authenticated;

create trigger session_members_record_event
after insert or delete on public.session_members
for each row execute function duofinder_private.record_roster_event();

alter publication supabase_realtime add table public.session_events;

create table public.join_requests (
    id uuid primary key default gen_random_uuid(),

    session_id uuid not null
        references public.sessions(id) on delete cascade,

    requester_id uuid not null
        references public.profiles(id) on delete cascade,

    status text not null default 'pending'
        check (
            status in ('pending', 'accepted', 'declined', 'cancelled')
        ),

    created_at timestamptz not null default now(),

    unique (session_id, requester_id)
);

create index join_requests_requester_id_idx
    on public.join_requests (requester_id);

alter table public.join_requests enable row level security;

revoke all on public.join_requests from anon, authenticated;

grant select on public.join_requests to authenticated;

grant insert (
    session_id,
    requester_id
) on public.join_requests to authenticated;

create policy "Requesters and hosts can view join requests"
on public.join_requests
for select to authenticated
using (
    requester_id = (select auth.uid())
    or exists (
        select 1
        from public.sessions s
        where s.id = join_requests.session_id
          and s.host_id = (select auth.uid())
    )
);

create policy "Players can request eligible sessions"
on public.join_requests
for insert to authenticated
with check (
    requester_id = (select auth.uid())
    and exists (
        select 1
        from public.sessions s
        where s.id = join_requests.session_id
          and s.host_id <> (select auth.uid())
          and s.session_start_time > now()
          and (
              select count(*)
              from public.session_members m
              where m.session_id = s.id
          ) + 1 < s.capacity
    )
    and not exists (
        select 1
        from public.session_members m
        where m.session_id = join_requests.session_id
          and m.user_id = (select auth.uid())
    )
);

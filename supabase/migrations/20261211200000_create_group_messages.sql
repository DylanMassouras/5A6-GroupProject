create table public.group_messages (
    id uuid primary key default gen_random_uuid(),

    group_id uuid not null
        references public.groups(id) on delete cascade,

    sender_id uuid not null
        references public.profiles(id) on delete cascade,

    body text not null
        check (length(trim(body)) between 1 and 1000),

    created_at timestamptz not null default now()
);

create index group_messages_group_id_created_at_idx
    on public.group_messages (group_id, created_at);

alter table public.group_messages enable row level security;

revoke all on public.group_messages from anon, authenticated;

grant select on public.group_messages to authenticated;

grant insert (
    group_id,
    sender_id,
    body
) on public.group_messages to authenticated;

create policy "Owners and members can read group messages"
on public.group_messages
for select to authenticated
using (
    duofinder_private.can_access_group(group_id)
);

create policy "Owners and members can send group messages"
on public.group_messages
for insert to authenticated
with check (
    sender_id = (select auth.uid())
    and duofinder_private.can_access_group(group_id)
);

alter publication supabase_realtime add table public.group_messages;

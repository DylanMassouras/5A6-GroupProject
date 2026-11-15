create table public.groups (
    id uuid primary key default gen_random_uuid(),

    owner_id uuid not null
        references public.profiles(id) on delete cascade,

    name text not null
        check (length(trim(name)) between 1 and 100),

    description text not null default '',

    created_at timestamptz not null default now()
);

create index groups_owner_id_idx
    on public.groups (owner_id);

alter table public.groups enable row level security;

revoke all on public.groups from anon, authenticated;

grant select, delete on public.groups to authenticated;

grant insert (
    owner_id,
    name,
    description
) on public.groups to authenticated;

grant update (
    name,
    description
) on public.groups to authenticated;

create policy "Owners can view their groups"
on public.groups
for select to authenticated
using (owner_id = (select auth.uid()));

create policy "Users can create their own groups"
on public.groups
for insert to authenticated
with check (owner_id = (select auth.uid()));

create policy "Owners can edit their groups"
on public.groups
for update to authenticated
using (owner_id = (select auth.uid()))
with check (owner_id = (select auth.uid()));

create policy "Owners can delete their groups"
on public.groups
for delete to authenticated
using (owner_id = (select auth.uid()));

create table public.group_members (
    group_id uuid not null
        references public.groups(id) on delete cascade,

    user_id uuid not null
        references public.profiles(id) on delete cascade,

    joined_at timestamptz not null default now(),

    primary key (group_id, user_id)
);

create index group_members_user_id_idx
    on public.group_members (user_id);

alter table public.group_members enable row level security;

revoke all on public.group_members from anon, authenticated;

grant select on public.group_members to authenticated;

create function duofinder_private.can_access_group(
    p_group_id uuid
)
returns boolean
language sql
stable
security definer
set search_path = ''
as $$
    select (select auth.uid()) is not null
    and (
        exists (
            select 1
            from public.groups g
            where g.id = p_group_id
              and g.owner_id = (select auth.uid())
        )
        or exists (
            select 1
            from public.group_members m
            where m.group_id = p_group_id
              and m.user_id = (select auth.uid())
        )
    );
$$;

revoke all on function
    duofinder_private.can_access_group(uuid)
from public, anon, authenticated;

grant execute on function
    duofinder_private.can_access_group(uuid)
to authenticated;

create policy "Owners and members can view group members"
on public.group_members
for select to authenticated
using (duofinder_private.can_access_group(group_id));

alter policy "Owners can view their groups"
on public.groups
rename to "Owners and members can view groups";

alter policy "Owners and members can view groups"
on public.groups
using (duofinder_private.can_access_group(id));

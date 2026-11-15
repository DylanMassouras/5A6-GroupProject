alter policy "Owners and members can view groups"
on public.groups
using (
    owner_id = (select auth.uid())
    or duofinder_private.can_access_group(id)
);

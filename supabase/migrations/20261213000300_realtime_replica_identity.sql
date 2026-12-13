-- Lets realtime deliver DELETE/UPDATE events (e.g. cancelled friend requests) through RLS.
alter table public.join_requests replica identity full;
alter table public.friendships replica identity full;
alter table public.group_members replica identity full;
alter table public.session_members replica identity full;

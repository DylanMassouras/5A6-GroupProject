create function duofinder_private.check_friendship_blocks()
returns trigger
language plpgsql
security definer
set search_path = ''
as $$
begin
    if new.status in ('pending', 'accepted') then
        perform pg_catalog.pg_advisory_xact_lock(
            pg_catalog.hashtextextended(
                least(new.requester_id, new.recipient_id)::text || ':' ||
                greatest(new.requester_id, new.recipient_id)::text,
                0
            )
        );

        if exists (
            select 1
            from public.user_blocks
            where (
                blocker_id = new.requester_id
                and blocked_id = new.recipient_id
            ) or (
                blocker_id = new.recipient_id
                and blocked_id = new.requester_id
            )
        ) then
            raise exception
                'Friend requests are unavailable between these users.';
        end if;
    end if;

    return new;
end;
$$;

revoke all on function
    duofinder_private.check_friendship_blocks()
from public, anon, authenticated;

create trigger check_friendship_blocks
before insert or update
on public.friendships
for each row
execute function duofinder_private.check_friendship_blocks();

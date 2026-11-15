create function duofinder_private.cancel_join_request(
    p_request_id uuid
)
returns public.join_requests
language plpgsql
security definer
set search_path = ''
as $$
declare
    current_user_id uuid := auth.uid();
    target_request public.join_requests%rowtype;
begin
    if current_user_id is null then
        raise exception 'Sign in before cancelling requests.';
    end if;

    update public.join_requests r
    set status = 'cancelled'
    where r.id = p_request_id
      and r.requester_id = current_user_id
      and r.status = 'pending'
    returning r.* into target_request;

    if not found then
        raise exception
            'Your pending request was not found.';
    end if;

    return target_request;
end;
$$;

revoke all on function
    duofinder_private.cancel_join_request(uuid)
from public, anon, authenticated;

grant execute on function
    duofinder_private.cancel_join_request(uuid)
to authenticated;

create function public.cancel_join_request(p_request_id uuid)
returns setof public.join_requests
language sql
security invoker
set search_path = ''
as $$
    select *
    from duofinder_private.cancel_join_request(p_request_id);
$$;

revoke all on function public.cancel_join_request(uuid)
from public, anon, authenticated;

grant execute on function public.cancel_join_request(uuid)
to authenticated;

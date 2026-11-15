create function duofinder_private.update_session(
    p_session_id uuid,
    p_game_name text,
    p_platform text,
    p_session_start_time timestamptz,
    p_capacity integer,
    p_description text,
    p_image_url text
)
returns public.sessions
language plpgsql
security definer
set search_path = ''
as $$
declare
    current_user_id uuid := auth.uid();
    target_session public.sessions%rowtype;
    member_count bigint;
begin
    if current_user_id is null then
        raise exception 'Sign in before editing sessions.';
    end if;

    select s.*
    into target_session
    from public.sessions s
    where s.id = p_session_id
      and s.host_id = current_user_id
    for update;

    if not found then
        raise exception 'Session not found or you are not its host.';
    end if;

    if target_session.session_start_time <= clock_timestamp() then
        raise exception 'Expired sessions cannot be edited.';
    end if;

    if p_session_start_time is null
       or p_session_start_time <= clock_timestamp() then
        raise exception 'Choose a future start time.';
    end if;

    if p_capacity is null or p_capacity < 2 then
        raise exception
            'A groups capacity must be atleast 2 a host and one other.';
    end if;

    select count(*)
    into member_count
    from public.session_members m
    where m.session_id = p_session_id;

    if p_capacity < member_count + 1 then
        raise exception 'Capacity cannot be smaller than the current roster.';
    end if;

    update public.sessions
    set game_name = trim(p_game_name),
        platform = trim(p_platform),
        session_start_time = p_session_start_time,
        capacity = p_capacity,
        description = trim(coalesce(p_description, '')),
        image_url = p_image_url
    where id = p_session_id
    returning * into target_session;

    return target_session;
end;
$$;

revoke all on function duofinder_private.update_session(
    uuid, text, text, timestamptz, integer, text, text
) from public, anon, authenticated;

grant execute on function duofinder_private.update_session(
    uuid, text, text, timestamptz, integer, text, text
) to authenticated;

create function public.update_session(
    p_session_id uuid,
    p_game_name text,
    p_platform text,
    p_session_start_time timestamptz,
    p_capacity integer,
    p_description text,
    p_image_url text
)
returns setof public.sessions
language sql
security invoker
set search_path = ''
as $$
    select *
    from duofinder_private.update_session(
        p_session_id,
        p_game_name,
        p_platform,
        p_session_start_time,
        p_capacity,
        p_description,
        p_image_url
    );
$$;

revoke all on function public.update_session(
    uuid, text, text, timestamptz, integer, text, text
) from public, anon, authenticated;

grant execute on function public.update_session(
    uuid, text, text, timestamptz, integer, text, text
) to authenticated;

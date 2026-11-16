do $$
begin
    if not exists (
        select 1
        from pg_publication_tables
        where pubname = 'supabase_realtime'
          and schemaname = 'public'
          and tablename = 'sessions'
    ) then
        alter publication supabase_realtime
            add table public.sessions;
    end if;

    if not exists (
        select 1
        from pg_publication_tables
        where pubname = 'supabase_realtime'
          and schemaname = 'public'
          and tablename = 'session_members'
    ) then
        alter publication supabase_realtime
            add table public.session_members;
    end if;
end;
$$;

-- DuoFinder: repair stale lobby block checks in the installed functions.
-- Run this entire script in the Supabase SQL Editor for the app's project.
-- No rows or policies are changed. The DO block is atomic and safe to rerun.
DO $repair$
DECLARE
    signature text;
    target regprocedure;
    definition text;
BEGIN
    IF to_regclass('public.user_blocks') IS NULL THEN
        RAISE EXCEPTION 'Missing public.user_blocks. Check the project and apply the user_blocks migration first.';
    END IF;
    PERFORM b.blocker_id, b.blocked_id FROM public.user_blocks AS b LIMIT 0;
    IF to_regprocedure('duofinder_private.save_session_team(uuid,text)') IS NULL THEN
        RAISE EXCEPTION 'The expected private save_session_team function is missing. Check your project migrations.';
    END IF;
    FOREACH signature IN ARRAY ARRAY[
        'duofinder_private.save_session_team(uuid,text)',
        'duofinder_private.invite_to_session(uuid,uuid[])'
    ] LOOP
        target := to_regprocedure(signature);
        IF target IS NULL THEN
            RAISE NOTICE 'Skipping absent function %', signature;
            CONTINUE;
        END IF;
        definition := pg_get_functiondef(target);
        IF strpos(definition, 'from public.blocks b') > 0 THEN
            -- Change only the relation in the known queries. Keep the existing function and grants.
            EXECUTE replace(definition, 'from public.blocks b', 'from public.user_blocks b');
        END IF;
        definition := pg_get_functiondef(target);
        IF strpos(lower(definition), 'public.blocks') > 0
           OR strpos(lower(definition), 'public.user_blocks') = 0 THEN
            RAISE EXCEPTION 'Unexpected block query in %. Review the deployed function before changing it.', signature;
        END IF;
    END LOOP;
END;
$repair$;

SELECT p.proname AS action,
       strpos(lower(pg_get_functiondef(p.oid)), 'public.user_blocks') > 0 AS uses_user_blocks,
       strpos(lower(pg_get_functiondef(p.oid)), 'public.blocks') > 0 AS uses_old_table
FROM pg_proc AS p
WHERE p.oid IN (to_regprocedure('duofinder_private.save_session_team(uuid,text)'),
                to_regprocedure('duofinder_private.invite_to_session(uuid,uuid[])'))
ORDER BY p.proname;

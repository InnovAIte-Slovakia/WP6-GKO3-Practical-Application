--USAGE, delete records from public tables, exclude 'security.user'
--SELECT public.delete_from_all_public_tables(ARRAY['security.user']);
--
CREATE OR REPLACE FUNCTION public.delete_from_all_public_tables(
    excludeTables     text[] DEFAULT '{}'::text[],
    use_truncate      boolean DEFAULT false,
    restart_identity  boolean DEFAULT false
)
RETURNS void
LANGUAGE plpgsql
VOLATILE
SECURITY DEFINER
AS $$
DECLARE
    r   record;
    sql text;
    -- hardcoded safety list (schema-qualified)
    permanent_excludes text[] := ARRAY['security.user'];
BEGIN
    PERFORM set_config('session_replication_role', 'replica', true);

    FOR r IN
        SELECT c.relname
        FROM pg_class c
        JOIN pg_namespace n ON n.oid = c.relnamespace
        WHERE n.nspname = 'public'
          AND c.relkind IN ('r','p')
          AND NOT c.relispartition
          -- skip if excluded by name or by schema-qualified name
          AND c.relname <> ALL(COALESCE(excludeTables, '{}'::text[]))
          AND (n.nspname || '.' || c.relname) <> ALL(COALESCE(excludeTables, '{}'::text[]))
          -- hard exclude list (redundant for public-only, but future-proof)
          AND (n.nspname || '.' || c.relname) <> ALL(permanent_excludes)
        ORDER BY c.relname
    LOOP
        IF use_truncate THEN
            sql := format(
                'TRUNCATE TABLE %I.%I%s;',
                'public',
                r.relname,
                CASE WHEN restart_identity THEN ' RESTART IDENTITY' ELSE '' END
            );
        ELSE
            sql := format('DELETE FROM %I.%I;', 'public', r.relname);
        END IF;

        EXECUTE sql;
    END LOOP;

    PERFORM set_config('session_replication_role', 'origin', true);
END;

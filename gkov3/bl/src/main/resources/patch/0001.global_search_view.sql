-- Global Search View + Full-Text Search setup
-- Run once manually against the target database.
--
-- Supported entities:
--   gratex.pm.task    – searched by: code, name, note_textSearch, solution_textSearch
--   gratex.brq.absence – searched by: code (as name)
--   global.doc.comment – searched by: note_textSearch
--
-- Add new entities by appending another UNION ALL block to the view.


-- ============================================================
-- 1. GIN indexes on source tables (plain-text columns, no subquery)
-- ============================================================

-- gratex.pm.task: index covers the full search_vector expression in the view
DROP INDEX IF EXISTS public.idx_pm_task_fts;
CREATE INDEX idx_pm_task_fts
    ON public."gratex.pm.task"
        USING GIN (to_tsvector('simple',
                               coalesce("code", '')              || ' ' ||
                               coalesce("name", '')              || ' ' ||
                               coalesce("note_textSearch", '')   || ' ' ||
                               coalesce("solution_textSearch", '')
                   ));

-- global.doc.comment: index covers the full search_vector expression in the view
DROP INDEX IF EXISTS public.idx_comment_fts;
CREATE INDEX idx_comment_fts
    ON public."global.doc.comment"
        USING GIN (to_tsvector('simple',
                               coalesce("note_textSearch", '')
                   ));

-- gratex.brq.absence: index covers the full search_vector expression in the view
DROP INDEX IF EXISTS public.idx_brq_absence_fts_code;
CREATE INDEX idx_brq_absence_fts_code
    ON public."gratex.brq.absence"
        USING GIN (to_tsvector('simple', coalesce("code", '')));



-- ============================================================
-- 2. VIEW: global_search_view
-- ============================================================
DROP VIEW IF EXISTS public.global_search_view;

CREATE VIEW public.global_search_view AS

    -- gratex.pm.task
    -- search_vector built from plain-text columns: code, name, note_textSearch, solution_textSearch
    -- GIN index idx_pm_task_fts covers the same expression → used by optimizer
    SELECT
        "code"                                      AS code,
        'TSK'                                       AS classType,
        "name"                                      AS name,
        NULL::text                                  AS parentId,
        coalesce("code", '')         || ' ' ||
        coalesce("name", '')         || ' ' ||
        coalesce("note_textSearch", '')    || ' ' ||
        coalesce("solution_textSearch", '') AS search_text,
        to_tsvector('simple',
            coalesce("code", '')         || ' ' ||
            coalesce("name", '')         || ' ' ||
            coalesce("note_textSearch", '')    || ' ' ||
            coalesce("solution_textSearch", '')
        )                                           AS search_vector
    FROM public."gratex.pm.task"
    WHERE "_revision_valid" = TRUE

UNION ALL

    -- global.doc.comment
    -- search_vector built from plain-text column: note_textSearch
    -- GIN index idx_comment_fts covers the same expression → used by optimizer
    SELECT
        "commentId"::text                           AS code,
        'COMMENT'                                   AS classType,
        "note_type"                                 AS name,
        "entityId"                                  AS parentId,
        coalesce("note_textSearch", '')             AS search_text,
        to_tsvector('simple',
            coalesce("note_textSearch", '')
        )                                           AS search_vector
    FROM public."global.doc.comment"
    WHERE "_revision_valid" = TRUE

UNION ALL

    -- gratex.brq.absence
    -- No dedicated name column; code is used as name and search_text.
    SELECT
        "code"                                      AS code,
        'ABS'                                       AS classType,
        "code"                                      AS name,
        NULL::text                                  AS parentId,
        coalesce("code", '')                        AS search_text,
        to_tsvector('simple',
            coalesce("code", '')
        )                                           AS search_vector
    FROM public."gratex.brq.absence"
    WHERE "_revision_valid" = TRUE;


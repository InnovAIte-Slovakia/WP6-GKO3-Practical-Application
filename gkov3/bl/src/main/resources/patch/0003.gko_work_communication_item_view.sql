-- Generated/modified by AI Kilo Code 7.8.27-gratex-028, used model gti-litellm/deepseek-v4.1-flash
DROP VIEW IF EXISTS public."gko.work_communication_item_view";

CREATE VIEW public."gko.work_communication_item_view" AS
SELECT
    T."code"::text,
    'CMNT' AS "classType",
    T."parentId" as "entityId",
    T."classType" as "entityClassType",
    T1."note_noteId",
    T1."note_text",
    T1."note_type",
    T1."_revision_created_date",
    T1."_revision_created_user",
    T1."_revision_revisionId",
    T1."_revision_wsRevisionId",
    NULL::date as "workDate",
    NULL::int as "workHours",
    T1."parentId"::text as "parentId",
    T1."parentProject" as "parentProject",
    NULL::text as "user"
FROM public."project.item.path" T
    JOIN public."gratex.pm.communication" T1 ON (T1.code = T.code)
WHERE T."directParent" = true
UNION ALL
SELECT
    T."code"::text,
    'WIT' AS "classType",
    T."parentId" as "entityId",
    T."classType" as "entityClassType",
    T1."note_noteId",
    T1."note_text",
    T1."note_type",
    T1."_revision_created_date",
    T1."_revision_created_user",
    T1."_revision_revisionId",
    T1."_revision_wsRevisionId",
    T1."workDate",
    T1."workHours",
    T1."parentId"::text as "parentId",
    T1."parentProject" as "parentProject",
    T1."user" as "user"
FROM public."project.item.path" T
         JOIN public."gratex.pm.workItem" T1 ON (T1.code = T.code)
WHERE T."directParent" = true;

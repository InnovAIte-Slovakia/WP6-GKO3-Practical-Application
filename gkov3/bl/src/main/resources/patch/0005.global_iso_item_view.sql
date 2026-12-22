DROP VIEW IF EXISTS public."global.iso.item";
DROP TABLE IF EXISTS public."global.iso.item";


CREATE VIEW public."global.iso.item" AS

SELECT
    "_eventsBlocked",
    "_revision_created_date",
    "_revision_created_user",
    "_revision_modified_date",
    "_revision_modified_user",
    "_revision_transactionId",
    "_revision_revisionId",
    "_revision_wsRevisionId",
    "_revision_caller",
    "_revision_valid",
    "code",
    "workflow_workflowId" || '-' || "workflow_state" AS "workflow",
    "name",
    'ADT' AS "classType"
FROM public."gratex.iso.audit"
WHERE "_revision_valid" = TRUE

UNION ALL

SELECT
    "_eventsBlocked",
    "_revision_created_date",
    "_revision_created_user",
    "_revision_modified_date",
    "_revision_modified_user",
    "_revision_transactionId",
    "_revision_revisionId",
    "_revision_wsRevisionId",
    "_revision_caller",
    "_revision_valid",
    "code",
    "workflow_workflowId" || '-' || "workflow_state" AS "workflow",
    "name",
    'FIND' AS "classType"
FROM public."gratex.iso.finding"
WHERE "_revision_valid" = TRUE

UNION ALL

SELECT
    "_eventsBlocked",
    "_revision_created_date",
    "_revision_created_user",
    "_revision_modified_date",
    "_revision_modified_user",
    "_revision_transactionId",
    "_revision_revisionId",
    "_revision_wsRevisionId",
    "_revision_caller",
    "_revision_valid",
    "code",
    "workflow_workflowId" || '-' || "workflow_state" AS "workflow",
    "name",
    'INC' AS "classType"
FROM public."gratex.iso.incident"
WHERE "_revision_valid" = TRUE

UNION ALL

SELECT
    "_eventsBlocked",
    "_revision_created_date",
    "_revision_created_user",
    "_revision_modified_date",
    "_revision_modified_user",
    "_revision_transactionId",
    "_revision_revisionId",
    "_revision_wsRevisionId",
    "_revision_caller",
    "_revision_valid",
    "code",
    "workflow_workflowId" || '-' || "workflow_state" AS "workflow",
    "name",
    'ISMDOC' AS "classType"
FROM public."gratex.iso.ismDocument"
WHERE "_revision_valid" = TRUE

UNION ALL

SELECT
    "_eventsBlocked",
    "_revision_created_date",
    "_revision_created_user",
    "_revision_modified_date",
    "_revision_modified_user",
    "_revision_transactionId",
    "_revision_revisionId",
    "_revision_wsRevisionId",
    "_revision_caller",
    "_revision_valid",
    "code",
    "workflow_workflowId" || '-' || "workflow_state" AS "workflow",
    "name",
    'RACT' AS "classType"
FROM public."gratex.iso.resultingAction"
WHERE "_revision_valid" = TRUE

UNION ALL

SELECT
    "_eventsBlocked",
    "_revision_created_date",
    "_revision_created_user",
    "_revision_modified_date",
    "_revision_modified_user",
    "_revision_transactionId",
    "_revision_revisionId",
    "_revision_wsRevisionId",
    "_revision_caller",
    "_revision_valid",
    "code",
    "workflow_workflowId" || '-' || "workflow_state" AS "workflow",
    NULL AS "name",
    'EDU' AS "classType"
FROM public."gratex.iso.education"
WHERE "_revision_valid" = TRUE

UNION ALL

SELECT
    "_eventsBlocked",
    "_revision_created_date",
    "_revision_created_user",
    "_revision_modified_date",
    "_revision_modified_user",
    "_revision_transactionId",
    "_revision_revisionId",
    "_revision_wsRevisionId",
    "_revision_caller",
    "_revision_valid",
    "code",
    "workflow_workflowId" || '-' || "workflow_state" AS "workflow",
    "name",
    'RANA' AS "classType"
FROM public."gratex.iso.riskAnalysis"
WHERE "_revision_valid" = TRUE

UNION ALL

SELECT
    "_eventsBlocked",
    "_revision_created_date",
    "_revision_created_user",
    "_revision_modified_date",
    "_revision_modified_user",
    "_revision_transactionId",
    "_revision_revisionId",
    "_revision_wsRevisionId",
    "_revision_caller",
    "_revision_valid",
    "code",
    "workflow_workflowId" || '-' || "workflow_state" AS "workflow",
    "name",
    'OANA' AS "classType"
FROM public."gratex.iso.opportunityAnalysis"
WHERE "_revision_valid" = TRUE

UNION ALL

SELECT
    "_eventsBlocked",
    "_revision_created_date",
    "_revision_created_user",
    "_revision_modified_date",
    "_revision_modified_user",
    "_revision_transactionId",
    "_revision_revisionId",
    "_revision_wsRevisionId",
    "_revision_caller",
    "_revision_valid",
    "code",
    "workflow_workflowId" || '-' || "workflow_state" AS "workflow",
    "name",
    'SINC' AS "classType"
FROM public."gratex.iso.suspectedIncident"
WHERE "_revision_valid" = TRUE;

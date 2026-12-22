-- Generated/modified by AI Kilo Code 7.8.27, used model deepseek-v4.1-flash
DROP VIEW IF EXISTS public."gratex.pm.milestoneTaskCount";
DROP TABLE IF EXISTS public."gratex.pm.milestoneTaskCount";

CREATE VIEW public."gratex.pm.milestoneTaskCount" AS
SELECT
    m."code" AS "code",
    m."parentProject" AS "parentProject",
    m."name" AS "name",
    m."workflow_state" AS "state",
    m."parentMilestone" AS "parentMilestone",
    m."dueDate" as "dueDate",
    count(t."code") FILTER (WHERE t."workflow_state" = 'initial') AS "initial",
    count(t."code") FILTER (WHERE t."workflow_state" = 'inProgress') AS "inProgress",
    count(t."code") FILTER (WHERE t."workflow_state" = 'waiting') AS "waiting",
    count(t."code") FILTER (WHERE t."workflow_state" = 'completed') AS "completed",
    count(t."code") FILTER (WHERE t."workflow_state" = 'testing') AS "testing",
    count(t."code") FILTER (WHERE t."workflow_state" = 'approved') AS "approved",
    count(t."code") FILTER (WHERE t."workflow_state" = 'canceled') AS "canceled",
    count(t."code") AS "total"
FROM public."gratex.pm.milestone" m
         LEFT JOIN public."gratex.pm.task" t ON t."parentMilestone" = m."code" AND t."parentProject" = m."parentProject" AND t."_revision_valid" = true
WHERE m."_revision_valid" = true
GROUP BY
    m."code",
    m."parentProject",
    m."name",
    m."workflow_state",
    m."parentMilestone",
    m."dueDate"

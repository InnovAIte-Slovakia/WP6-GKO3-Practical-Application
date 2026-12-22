-- Generated/modified by AI Kilo Code 7.8.1-gratex-019, used model litellm/deepseek-v4.1-flash
--
-- The framework may create this collection as a regular table before patches run,
-- so drop both shapes. DROP VIEW errors harmlessly when the relation is a table
-- (the patch runner continues past statement errors), then DROP TABLE removes it.
DROP VIEW IF EXISTS public."security.all_users_view";
DROP TABLE IF EXISTS public."security.all_users_view";

CREATE OR REPLACE VIEW public."security.all_users_view"
 AS
SELECT "security.user"._revision_created_date,
       "security.user"._revision_created_user,
       "security.user"._revision_modified_date,
       "security.user"._revision_modified_user,
       "security.user"."_revision_transactionId",
       "security.user"."_revision_revisionId",
       "security.user"."_revision_wsRevisionId",
       "security.user"._revision_caller,
       "security.user"._revision_valid,
       "security.user".workflow_state,
       "security.user".code,
       "security.user".login,
       "security.user".name,
       "security.user"."firstName",
       "security.user"."lastName",
       null as "company",
       1 AS internal
FROM "security.user"
WHERE "security.user"._revision_valid = true
UNION ALL
SELECT "sla.security.user"._revision_created_date,
       "sla.security.user"._revision_created_user,
       "sla.security.user"._revision_modified_date,
       "sla.security.user"._revision_modified_user,
       "sla.security.user"."_revision_transactionId",
       "sla.security.user"."_revision_revisionId",
       "sla.security.user"."_revision_wsRevisionId",
       "sla.security.user"._revision_caller,
       "sla.security.user"._revision_valid,
       "sla.security.user".workflow_state,
       "sla.security.user".code,
       "sla.security.user".login,
       "sla.security.user".name,
       "sla.security.user"."firstName",
       "sla.security.user"."lastName",
       "sla.security.user"."company",
       0 AS internal
FROM "sla.security.user"
WHERE "sla.security.user"._revision_valid = true;

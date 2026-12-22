# Sla User Info

## Sla User Info UML Model

![Sla User Info Class Diagram](slaUserInfo-class.svg)





## Sla User Info Overview

**Base URL** : `security/sla-user`

**Database Table** : `security.sla.user`

### URL Permissions

Permissions required to call the REST endpoints of `security/sla-user`. They are independent of the workflow action permissions.

| Operation | Tokens                | Roles                 |
|:----------|:----------------------|:----------------------|
| read | user#read | ESB_SLA, ALL_MEMBER |
| write | sla#office | ESB_SLA, IS_SLADIRECTOR, IS_SLAMEMBER, IS_SLAHEAD |




## Sla User Info Model

**Description** :

Interface providing migration-related metadata fields for tracking data imported from legacy systems

| Field                 | Name              | Description     | Data type | Length        | Flags         |
|:----------------------|-------------------|-----------------|-----------|---------------|---------------|
| **lastName** | last name | last name | String | 512 | resolve |
| **_migrationFiltered** | Migration Filtered | Filtered subset of the migration payload after processing, retaining only fields relevant to the target entity structure | json |  |  |
| **code** | Entity Id | Unique entity identifier (primary key) | String | 512 | required, calculated, entityId |
| **workflow** | Workflow | Workflow data | Object |  | calculated |
| **roles** | Roles |  | Array<String<Ref<userRole>>> |  |  |
| **login** | Login |  | String | 512 | required, resolve |
| **_migrationSla** | Migration SLA | Raw JSON payload from the legacy SLA system import, stored internally and not exposed through the public API | json |  |  |
| **firstName** | first name | first name | String | 512 | resolve |
| **phone** | Phone |  | String | 512 |  |
| **_migration** | Migration | Raw JSON payload from the legacy system import, stored internally and not exposed through the public API | json |  |  |
| **name** | name | name | String | 512 | calculated, resolve |
| **company** | Company |  | Ref<company> | 512 |  |
| **email** | e-mail | E-mail address the user is notified at | String | 512 |  |
| **levels** | Levels |  | Array<Object> |  |  |




### Entity Rules

| Type                  | Rule Name         | Description            | Implemented In Class   |
|:----------------------|-------------------|------------------------|------------------------|
| init | Generate Id | Generates a unique entity code for the request by calling GkoUtils.generateEntityCode with the class type discriminator of the target entity (e.g. LE, BTR, DAR). The code is written to the entity map and serves as the human-readable identifier for the request. | com.gratex.bl.security.SlaAppUserInfo |
| save | Compute Name | Recomputes name as firstName followed by lastName (blank parts skipped) whenever firstName or lastName changes. Migrated from the legacy name split (first word -> firstName, rest -> lastName). | com.gratex.bl.security.AppUserInfo |




## Workflow Model

**Database Table** : `security.sla.user_workflow`

**Description** :

Workflow data

| Field                 | Name              | Description     | Data type | Length        | Flags         |
|:----------------------|-------------------|-----------------|-----------|---------------|---------------|
| **action** | Workflow action | Workflow action resolving | Ref<unknown> | 512 |  |
| **state** | Workflow state | Current workflow state | Ref<unknown> | 512 | required, calculated, resolve |
| **workflowId** | Workflow Id |  | String | 512 | required, calculated, framework |




## Level Model

**Database Table** : `security.sla.user_levels`

**Description** :



| Field                 | Name              | Description     | Data type | Length        | Flags         |
|:----------------------|-------------------|-----------------|-----------|---------------|---------------|
| **level** | Level |  | Ref<expertLevel> | 512 |  |
| **category** | Category |  | Ref<expertCategory> | 512 |  |

---

<!-- Generated/modified by AI Kilo Code 7.4.22-gratex-016, used model gti-litellm/deepseek-v4-flash -->

*Generated/modified by AI Kilo Code 7.4.22-gratex-016, used model gti-litellm/deepseek-v4-flash*

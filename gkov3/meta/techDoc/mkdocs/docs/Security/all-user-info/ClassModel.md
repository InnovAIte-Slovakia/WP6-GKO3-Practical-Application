# All User Info

## All User Info UML Model

![All User Info Class Diagram](allUserInfo-class.svg)





## All User Info Overview

**Base URL** : `security/all-user`

**Database Table** : `security.all.user`

### URL Permissions

Permissions required to call the REST endpoints of `security/all-user`. They are independent of the workflow action permissions.

| Operation | Tokens                | Roles                 |
|:----------|:----------------------|:----------------------|
| read | user#read | ESB_SLA, ALL_MEMBER |




## All User Info Model

**Description** :

Interface providing migration-related metadata fields for tracking data imported from legacy systems

| Field                 | Name              | Description     | Data type | Length        | Flags         |
|:----------------------|-------------------|-----------------|-----------|---------------|---------------|
| **lastName** | last name | last name | String | 512 | resolve |
| **internal** | Internal |  | Boolean |  | required |
| **_migrationFiltered** | Migration Filtered | Filtered subset of the migration payload after processing, retaining only fields relevant to the target entity structure | json |  |  |
| **code** | Entity Id | Unique entity identifier (primary key) | String | 512 | required, calculated, entityId |
| **workflow** | Workflow | Workflow data | Object |  | calculated |
| **roles** | Roles |  | Array<String<Ref<userRole>>> |  |  |
| **login** | Login |  | String | 512 | required, resolve |
| **_migrationSla** | Migration SLA | Raw JSON payload from the legacy SLA system import, stored internally and not exposed through the public API | json |  |  |
| **firstName** | first name | first name | String | 512 | resolve |
| **_migration** | Migration | Raw JSON payload from the legacy system import, stored internally and not exposed through the public API | json |  |  |
| **name** | name | name | String | 512 | calculated, resolve |
| **company** | Company |  | Ref<company> | 512 |  |
| **email** | e-mail | E-mail address the user is notified at | String | 512 |  |




### Entity Rules

| Type                  | Rule Name         | Description            | Implemented In Class   |
|:----------------------|-------------------|------------------------|------------------------|
| save | Compute Name | Recomputes name as firstName followed by lastName (blank parts skipped) whenever firstName or lastName changes. Migrated from the legacy name split (first word -> firstName, rest -> lastName). | com.gratex.bl.security.AppUserInfo |




## Workflow Model

**Database Table** : `security.all.user_workflow`

**Description** :

Workflow data

| Field                 | Name              | Description     | Data type | Length        | Flags         |
|:----------------------|-------------------|-----------------|-----------|---------------|---------------|
| **action** | Workflow action | Workflow action resolving | String | 512 |  |
| **state** | Workflow state | Current workflow state | String | 512 | required, calculated, resolve |
| **workflowId** | Workflow Id |  | String | 512 | required, calculated, framework |

---

<!-- Generated/modified by AI Kilo Code 7.4.22-gratex-016, used model gti-litellm/deepseek-v4-flash -->

*Generated/modified by AI Kilo Code 7.4.22-gratex-016, used model gti-litellm/deepseek-v4-flash*

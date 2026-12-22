# Project Role

## Project Role UML Model

![Project Role Class Diagram](projectRole-class.svg)





## Project Role Overview

**Base URL** : `pm/project-role`

**Database Table** : `pm.project.role`

### URL Permissions

Permissions required to call the REST endpoints of `pm/project-role`. They are independent of the workflow action permissions.

| Operation | Tokens                | Roles                 |
|:----------|:----------------------|:----------------------|
| read | pm#read | ESB_SLA, SS_PMO, IS_SLADIRECTOR, FIN_PPCGHEAD, FIN_PRJCONTROLLING, ALL_MEMBER, IS_SLAMEMBER, IS_SLAHEAD |
| write | pm#office, sla#office | SS_PMO, ESB_SLA, IS_SLADIRECTOR, IS_SLAMEMBER, IS_SLAHEAD |




## Project Role Model

**Description** :

Interface providing migration-related metadata fields for tracking data imported from legacy systems

| Field                 | Name              | Description     | Data type | Length        | Flags         |
|:----------------------|-------------------|-----------------|-----------|---------------|---------------|
| **_migrationFiltered** | Migration Filtered | Filtered subset of the migration payload after processing, retaining only fields relevant to the target entity structure | json |  |  |
| **code** | Entity Id | Unique entity identifier (primary key) | String | 512 | required, calculated, entityId |
| **level** | Expert Level | The seniority level (e.g. junior, senior) within the expert category | Ref<expertLevel> | 512 |  |
| **project** | Project | The project this role is scoped to | Ref<project> | 512 | required |
| **_migrationSla** | Migration SLA | Raw JSON payload from the legacy SLA system import, stored internally and not exposed through the public API | json |  |  |
| **price** | Price | The hourly or daily rate for this expert category and level combination | Decimal |  |  |
| **_migration** | Migration | Raw JSON payload from the legacy system import, stored internally and not exposed through the public API | json |  |  |
| **name** | Name | Display name of code table row | String | 512 | required, resolve, localized |
| **disabled** | Disabled | Indicates this enum/lookup entry is disabled and should not be offered for selection in the UI or API | Boolean |  |  |
| **currency** | Currency |  | Ref<currencyEnum> | 512 |  |
| **category** | Expert Category | The expert category (e.g. developer, analyst) for this pricing tier | Ref<expertCategory> | 512 |  |




### Entity Rules

| Type                  | Rule Name         | Description            | Implemented In Class   |
|:----------------------|-------------------|------------------------|------------------------|
| init | Generate Id | Generates a unique role code with prefix PRL using GkoUtils.generateEntityCode | com.gratex.bl.gko.ProjectRoleModel |

---

<!-- Generated/modified by AI Kilo Code 7.4.22-gratex-016, used model gti-litellm/deepseek-v4-flash -->

*Generated/modified by AI Kilo Code 7.4.22-gratex-016, used model gti-litellm/deepseek-v4-flash*

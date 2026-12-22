# Project Tag

## Project Tag UML Model

![Project Tag Class Diagram](projectTag-class.svg)





## Project Tag Overview

**Base URL** : `pm/project-tag`

**Database Table** : `pm.project.tag`

### URL Permissions

Permissions required to call the REST endpoints of `pm/project-tag`. They are independent of the workflow action permissions.

| Operation | Tokens                | Roles                 |
|:----------|:----------------------|:----------------------|
| read | pm#read | ESB_SLA, SS_PMO, IS_SLADIRECTOR, FIN_PPCGHEAD, FIN_PRJCONTROLLING, ALL_MEMBER, IS_SLAMEMBER, IS_SLAHEAD |
| write | pm#write | ESB_SLA, SS_PMO, IS_SLADIRECTOR, ALL_MEMBER, IS_SLAMEMBER, IS_SLAHEAD |




## Project Tag Model

**Description** :

Interface providing migration-related metadata fields for tracking data imported from legacy systems

| Field                 | Name              | Description     | Data type | Length        | Flags         |
|:----------------------|-------------------|-----------------|-----------|---------------|---------------|
| **_migrationFiltered** | Migration Filtered | Filtered subset of the migration payload after processing, retaining only fields relevant to the target entity structure | json |  |  |
| **code** | Entity Id | Unique entity identifier (primary key) | String | 512 | required, calculated, entityId |
| **_migration** | Migration | Raw JSON payload from the legacy system import, stored internally and not exposed through the public API | json |  |  |
| **name** | Name | Display name of code table row | String | 512 | required, resolve, localized |
| **project** | Project | The project this tag belongs to | Ref<project> | 512 | required |
| **disabled** | Disabled | Indicates this enum/lookup entry is disabled and should not be offered for selection in the UI or API | Boolean |  |  |
| **_migrationSla** | Migration SLA | Raw JSON payload from the legacy SLA system import, stored internally and not exposed through the public API | json |  |  |




### Entity Rules

| Type                  | Rule Name         | Description            | Implemented In Class   |
|:----------------------|-------------------|------------------------|------------------------|
| init | Generate Id | Generates a unique tag code with prefix PRJT using GkoUtils.generateEntityCode when no explicit code is provided | com.gratex.bl.gko.ProjectTagModel |

---

<!-- Generated/modified by AI Kilo Code 7.4.22-gratex-016, used model gti-litellm/deepseek-v4-flash -->

*Generated/modified by AI Kilo Code 7.4.22-gratex-016, used model gti-litellm/deepseek-v4-flash*

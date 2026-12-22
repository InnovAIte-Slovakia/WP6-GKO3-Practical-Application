# Project Lob

## Project Lob UML Model

![Project Lob Class Diagram](projectLob-class.svg)





## Project Lob Overview

**Base URL** : `pm/project-lob`

**Database Table** : `pm.project.lob`

### URL Permissions

Permissions required to call the REST endpoints of `pm/project-lob`. They are independent of the workflow action permissions.

| Operation | Tokens                | Roles                 |
|:----------|:----------------------|:----------------------|
| read | pm#read | ESB_SLA, SS_PMO, IS_SLADIRECTOR, FIN_PPCGHEAD, FIN_PRJCONTROLLING, ALL_MEMBER, IS_SLAMEMBER, IS_SLAHEAD |
| write | pm#office, sla#office | SS_PMO, ESB_SLA, IS_SLADIRECTOR, IS_SLAMEMBER, IS_SLAHEAD |




## Project Lob Model

**Description** :

Interface providing migration-related metadata fields for tracking data imported from legacy systems

| Field                 | Name              | Description     | Data type | Length        | Flags         |
|:----------------------|-------------------|-----------------|-----------|---------------|---------------|
| **_migrationFiltered** | Migration Filtered | Filtered subset of the migration payload after processing, retaining only fields relevant to the target entity structure | json |  |  |
| **code** | Entity Id | Unique entity identifier (primary key) | String | 512 | entityId |
| **domainExpert** | Domain Expert | User designated as the domain expert for this line of business | Ref<gkoUserInfo> | 512 |  |
| **_migration** | Migration | Raw JSON payload from the legacy system import, stored internally and not exposed through the public API | json |  |  |
| **name** | Name | Display name of code table row | String | 512 | required, resolve, localized |
| **project** | Projects | Projects this line of business is associated with | Ref<project> | 512 | required |
| **disabled** | Disabled | Indicates this enum/lookup entry is disabled and should not be offered for selection in the UI or API | Boolean |  |  |
| **_migrationSla** | Migration SLA | Raw JSON payload from the legacy SLA system import, stored internally and not exposed through the public API | json |  |  |




### Entity Rules

| Type                  | Rule Name         | Description            | Implemented In Class   |
|:----------------------|-------------------|------------------------|------------------------|
| init | Generate Id | Generates a unique LOB code with prefix PRJL using GkoUtils.generateEntityCode | com.gratex.bl.gko.ProjectLobModel |

---

<!-- Generated/modified by AI Kilo Code 7.4.22-gratex-016, used model gti-litellm/deepseek-v4-flash -->

*Generated/modified by AI Kilo Code 7.4.22-gratex-016, used model gti-litellm/deepseek-v4-flash*

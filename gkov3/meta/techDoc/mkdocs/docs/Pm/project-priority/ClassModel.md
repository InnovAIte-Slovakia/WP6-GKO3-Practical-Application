# Project Priority

## Project Priority UML Model

![Project Priority Class Diagram](projectPriority-class.svg)





## Project Priority Overview

**Base URL** : `pm/project-priority`

**Database Table** : `pm.project.priority`

### URL Permissions

Permissions required to call the REST endpoints of `pm/project-priority`. They are independent of the workflow action permissions.

| Operation | Tokens                | Roles                 |
|:----------|:----------------------|:----------------------|
| read | pm#read | ESB_SLA, SS_PMO, IS_SLADIRECTOR, FIN_PPCGHEAD, FIN_PRJCONTROLLING, ALL_MEMBER, IS_SLAMEMBER, IS_SLAHEAD |
| write | pm#office, sla#office | SS_PMO, ESB_SLA, IS_SLADIRECTOR, IS_SLAMEMBER, IS_SLAHEAD |




## Project Priority Model

**Description** :

Interface providing migration-related metadata fields for tracking data imported from legacy systems

| Field                 | Name              | Description     | Data type | Length        | Flags         |
|:----------------------|-------------------|-----------------|-----------|---------------|---------------|
| **_migrationFiltered** | Migration Filtered | Filtered subset of the migration payload after processing, retaining only fields relevant to the target entity structure | json |  |  |
| **code** | Entity Id | Unique entity identifier (primary key) | String | 512 | required, calculated, entityId |
| **taskPriority** | Task Priority | Internal task priority this customer priority maps to for scheduling purposes | Ref<taskPriority> | 512 | required, resolve |
| **project** | Project | Project this priority belongs to | Ref<project> | 512 | required |
| **_migrationSla** | Migration SLA | Raw JSON payload from the legacy SLA system import, stored internally and not exposed through the public API | json |  |  |
| **customerPriority** | Customer Priority | Priority label used by the customer to classify the urgency of SLA items | String | 512 | required |
| **sortValue** | Sort Value | Ordering value for displaying priorities in lists and selection dropdowns | String | 512 |  |
| **isDefault** | Is Default | Default priority when none is provided by the customer | Boolean |  |  |
| **_migration** | Migration | Raw JSON payload from the legacy system import, stored internally and not exposed through the public API | json |  |  |
| **name** | Name | Display name of code table row | String | 512 | required, resolve, localized |
| **disabled** | Disabled | Indicates this enum/lookup entry is disabled and should not be offered for selection in the UI or API | Boolean |  |  |




### Entity Rules

| Type                  | Rule Name         | Description            | Implemented In Class   |
|:----------------------|-------------------|------------------------|------------------------|
| init | Generate Id | Generates project priority code from project code and customer priority | com.gratex.bl.gko.ProjectPriorityModel |

---

<!-- Generated/modified by AI Kilo Code 7.4.22-gratex-016, used model gti-litellm/deepseek-v4-flash -->

*Generated/modified by AI Kilo Code 7.4.22-gratex-016, used model gti-litellm/deepseek-v4-flash*

# Project Member

## Project Member UML Model

![Project Member Class Diagram](projectMember-class.svg)





## Project Member Overview

**Base URL** : `pm/project-member`

**Database Table** : `pm.project.member`

### URL Permissions

Permissions required to call the REST endpoints of `pm/project-member`. They are independent of the workflow action permissions.

| Operation | Tokens                | Roles                 |
|:----------|:----------------------|:----------------------|
| read | pm#read | ESB_SLA, SS_PMO, IS_SLADIRECTOR, FIN_PPCGHEAD, FIN_PRJCONTROLLING, ALL_MEMBER, IS_SLAMEMBER, IS_SLAHEAD |
| write | pm#office, sla#office | SS_PMO, ESB_SLA, IS_SLADIRECTOR, IS_SLAMEMBER, IS_SLAHEAD |




## Project Member Model

**Description** :

Interface providing migration-related metadata fields for tracking data imported from legacy systems

| Field                 | Name              | Description     | Data type | Length        | Flags         |
|:----------------------|-------------------|-----------------|-----------|---------------|---------------|
| **approver** | Approver | Indicates this member can approve tasks on the project | Boolean |  | required |
| **_migrationFiltered** | Migration Filtered | Filtered subset of the migration payload after processing, retaining only fields relevant to the target entity structure | json |  |  |
| **code** | Entity Id | Unique entity identifier (primary key) | String | 512 | required, calculated, entityId |
| **role** | Role | The project role assigned to this member for work estimation and billing; must be defined on the current project or one of its ancestor projects | Ref<projectRole> | 512 |  |
| **tester** | Tester | Indicates this member performs testing activities on the project | Boolean |  | required |
| **project** | Project | The project this member belongs to; scoped per-project with a cache index for fast lookup | Ref<project> | 512 | required |
| **admin** | Admin | Indicates this member has administrative rights on the project including SLA items, should be appointed if SLA part is driven mainly by local project admin, not by SLA office | Boolean |  | required |
| **_migrationSla** | Migration SLA | Raw JSON payload from the legacy SLA system import, stored internally and not exposed through the public API | json |  |  |
| **salesUser** | Sales User | Indicates this member has a sales role on the project | Boolean |  | required |
| **_migration** | Migration | Raw JSON payload from the legacy system import, stored internally and not exposed through the public API | json |  |  |
| **analyst** | Analyst | Indicates this member performs analysis work on the project | Boolean |  | required |
| **disabled** | Disabled | Indicates this enum/lookup entry is disabled and should not be offered for selection in the UI or API | Boolean |  |  |
| **user** | User | The team member user assigned to this project | Ref<allUserInfo> | 512 | required |
| **supervisor** | Supervisor | Indicates this member acts as a supervisor for SLA items on the project | Boolean |  | required |
| **solver** | Solver | Indicates this member can be assigned as a solver for tasks and SLA items | Boolean |  | required |




### Entity Rules

| Type                  | Rule Name         | Description            | Implemented In Class   |
|:----------------------|-------------------|------------------------|------------------------|
| init | Generate Id | Generates a unique project member code with prefix PMB using GkoUtils.generateEntityCode | com.gratex.bl.gko.ProjectMemberModel |
| save | releaseUserProjectCache |  | com.gratex.bl.gko.ProjectMemberModel |

---

<!-- Generated/modified by AI Kilo Code 7.4.22-gratex-016, used model gti-litellm/deepseek-v4-flash -->

*Generated/modified by AI Kilo Code 7.4.22-gratex-016, used model gti-litellm/deepseek-v4-flash*

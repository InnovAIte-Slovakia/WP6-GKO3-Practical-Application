# Project Item

## Project Item UML Model

![Project Item Class Diagram](projectItem-class.svg)





## Project Item Overview

**Base URL** : `pm/project-item`

**Database Table** : `pm.project.item`

### URL Permissions

Permissions required to call the REST endpoints of `pm/project-item`. They are independent of the workflow action permissions.

| Operation | Tokens                | Roles                 |
|:----------|:----------------------|:----------------------|
| read | pm#read | ESB_SLA, SS_PMO, IS_SLADIRECTOR, FIN_PPCGHEAD, FIN_PRJCONTROLLING, ALL_MEMBER, IS_SLAMEMBER, IS_SLAHEAD |




## Project Item Model

**Description** :

Read-only cross-type model exposing common attributes of all project hierarchy items. Used for queries that span multiple project item types (projects, tasks, bugs, milestones). Init and save rules are cleared - this model is not used for write operations.

| Field                 | Name              | Description     | Data type | Length        | Flags         |
|:----------------------|-------------------|-----------------|-----------|---------------|---------------|
| **code** | Entity Id | Unique entity identifier (primary key) | String | 512 | required, calculated, entityId |
| **parentProject** | Parent Project |  | Ref<project> | 512 | calculated |
| **workflow** | Workflow | Current workflow identification and state of the project item | Object |  |  |
| **work** | Work | Work summary for this project item, including total hours and per-role split. Calculated automatically and propagated to ancestor items in the hierarchy. | Object |  | calculated |
| **dueDate** | Due Date | The planned due (deadline) date of the project item. | Date |  |  |
| **path** | Path |  | Array<Object> |  |  |
| **parentSlaRequest** | Parent Sla Request |  | Ref<projectItem> | 512 | calculated |
| **name** | Name | The display name of the project item (e.g. project, task, bug, milestone). Required for all item types. | String | 512 | resolve |
| **classType** | Class Type | The class type discriminator identifying the kind of project item (e.g. PRJ for project, TSK for task, BUG for bug, MIL for milestone). | String | 512 | required |
| **startDate** | Start Date | The planned start date of the project item. | Date |  |  |
| **parentMilestone** | Parent Milestone |  | Ref<milestone> | 512 |  |




## Workflow Model

**Database Table** : `pm.project.item_workflow`

**Description** :

Current workflow identification and state of the project item

| Field                 | Name              | Description     | Data type | Length        | Flags         |
|:----------------------|-------------------|-----------------|-----------|---------------|---------------|
| **context** | Workflow State Context | Stored <workflowId>-<state> code resolved against the AllEntitiesStates catalogue, providing the exact workflow state name and color | Ref<allEntitiesStates> | 512 |  |
| **state** | Workflow State | Current workflow state of the project item | String | 512 |  |
| **workflowId** | Workflow Id | Identifier of the workflow the project item is currently running in | String | 512 |  |




## Work Model

**Database Table** : `pm.project.item_work`

**Description** :

Work summary for this project item, including total hours and per-role split. Calculated automatically and propagated to ancestor items in the hierarchy.

| Field                 | Name              | Description     | Data type | Length        | Flags         |
|:----------------------|-------------------|-----------------|-----------|---------------|---------------|
| **totalWorkHours** | Total Work Hours | Total work duration allocated to this project item, aggregated across all role splits. | Duration |  | required |




## Path Model

**Database Table** : `project.item.path`

**Description** :



| Field                 | Name              | Description     | Data type | Length        | Flags         |
|:----------------------|-------------------|-----------------|-----------|---------------|---------------|
| **code** | Code | Code of the project item at this level of the hierarchy. References the project item repository. | Ref<projectItem> | 512 | required, calculated |
| **level** | Level |  | Int |  |  |
| **pathId** | Path Id | System-generated unique identifier for this path entry row. | Long |  | required, generated |
| **classType** | Class Type | Class type of the ancestor item at this path level (e.g. PRJ, TSK, BUG). | String | 512 | required |
| **parentId** | Parent Id | Entity code of the parent project item at this path level. | String | 512 | required |
| **directParent** | Direct Parent | Indicates whether this path entry represents the immediate (direct) parent of the current item. | Boolean |  | required |

---

<!-- Generated/modified by AI Kilo Code 7.4.22-gratex-016, used model gti-litellm/deepseek-v4-flash -->

*Generated/modified by AI Kilo Code 7.4.22-gratex-016, used model gti-litellm/deepseek-v4-flash*

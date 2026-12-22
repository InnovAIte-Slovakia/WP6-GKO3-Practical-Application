# Milestone Task Count

## Milestone Task Count UML Model

![Milestone Task Count Class Diagram](milestoneTaskCount-class.svg)





## Milestone Task Count Overview

**Base URL** : `pm/milestone-task-count`

**Database Table** : `pm.milestone.task.count`

### URL Permissions

Permissions required to call the REST endpoints of `pm/milestone-task-count`. They are independent of the workflow action permissions.

| Operation | Tokens                | Roles                 |
|:----------|:----------------------|:----------------------|
| read | pm#read | ESB_SLA, SS_PMO, IS_SLADIRECTOR, FIN_PPCGHEAD, FIN_PRJCONTROLLING, ALL_MEMBER, IS_SLAMEMBER, IS_SLAHEAD |




## Milestone Task Count Model

**Description** :



| Field                 | Name              | Description     | Data type | Length        | Flags         |
|:----------------------|-------------------|-----------------|-----------|---------------|---------------|
| **code** | Code |  | String | 512 | required, entityId |
| **parentProject** | Parent Project |  | Ref<project> | 512 |  |
| **inProgress** | In Progress |  | Long |  |  |
| **waiting** | Waiting |  | Long |  |  |
| **initial** | Initial |  | Long |  |  |
| **dueDate** | Due Date |  | Date |  |  |
| **testing** | Testing |  | Long |  |  |
| **completed** | Completed |  | Long |  |  |
| **canceled** | Canceled |  | Long |  |  |
| **approved** | Approved |  | Long |  |  |
| **total** | Total |  | Long |  |  |
| **name** | Name |  | String | 512 |  |
| **state** | State |  | Ref<milestoneState> | 512 |  |
| **parentMilestone** | Parent Milestone |  | Ref<milestone> | 512 |  |

---

<!-- Generated/modified by AI Kilo Code 7.4.22-gratex-016, used model gti-litellm/deepseek-v4-flash -->

*Generated/modified by AI Kilo Code 7.4.22-gratex-016, used model gti-litellm/deepseek-v4-flash*

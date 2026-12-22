# Sla Item

## Sla Item UML Model

![Sla Item Class Diagram](slaItem-class.svg)





## Sla Item Overview

**Base URL** : `pm/sla-item`

**Database Table** : `pm.sla.item`

### URL Permissions

Permissions required to call the REST endpoints of `pm/sla-item`. They are independent of the workflow action permissions.

| Operation | Tokens                | Roles                 |
|:----------|:----------------------|:----------------------|
| read | sla#read | FIN_DIRECTOR, SD_HEAD, SBD_HEAD, FIN_PRJCONTROLLING, SBD_MEMBER, SD_MEMBER, DIRECTOR_BOARD, SLS_DOMEMBER, SLS_DIRECTOR, SBD_BOARD, SBD_BDGMEMBER, FIN_HEAD, SD_SDSMEMBER, FIN_PEMGDIRECTOR, EXT_MEMBER, FIN_PPCGDIRECTOR, ESB_SLA, IS_ITSGMEMBER, SBD_SECRETARY, SLS_DOHEAD, FIN_PPCGHEAD, SD_DIRECTOR, IC_MEMBER, SBD_BDGDIRECTOR, SLS_DODIRECTOR, IS_SLAMEMBER, IS_SLAHEAD, SBD_DIRECTOR, SLS_BOARD, SS_PMO, IC_DIRECTOR, IS_SLADIRECTOR, SBD_BDGHEAD, SLS_HEAD, IC_HEAD |




## Sla Item Model

**Description** :

Read-only cross-type model exposing common attributes of all SLA items (change requests, bugs, support requests, issues). Used for queries that span multiple SLA item types. Init and save rules are cleared - this model is not used for write operations.

| Field                 | Name              | Description     | Data type | Length        | Flags         |
|:----------------------|-------------------|-----------------|-----------|---------------|---------------|
| **serviceType** | Service Type | Reference to the SLA service type applicable to this item. References the limit code table. | Ref<serviceType> | 512 |  |
| **code** | Entity Id | Unique entity identifier (primary key) | String | 512 | required, calculated, entityId |
| **parentProject** | Parent Project | Project owning this SLA item | Ref<unknown> | 512 | calculated |
| **customerInternalSlaId** | Customer Internal Sla Id | Internal SLA identifier used by the sla-bridge integration app (the id in the customer system, e.g. the Jira key). The bridge finds the SLA item by it. Copied from the concrete SLA type. | String | 512 |  |
| **workflow** | Workflow | Current workflow identification and state of the SLA item | Object |  |  |
| **dueDate** | Due Date | Planned due date of this SLA item | Date |  |  |
| **customerSlaId** | Customer Sla Id | External SLA identifier assigned by the customer for cross-referencing with the customer's own tracking system. | String | 512 |  |
| **activeCompany** | Active Company |  | Ref<company> | 512 |  |
| **businessPriority** | Business Priority | Reference to the SLA business priority applicable to this item. References the business priority code table. | Ref<businessPriority> | 512 |  |
| **parentSlaRequest** | Parent Sla Request | Parent SLA request of this SLA item | Ref<unknown> | 512 | calculated |
| **name** | Name | Name of the SLA item | String | 512 | required, resolve |
| **limit** | Limit | Reference to the SLA limit applicable to this item. References the limit code table. | Ref<limit> | 512 |  |
| **externalState** | External State | State of this SLA item as reported in an external system (e.g. customer's ticketing system), used for synchronisation purposes. Derived by the server from the workflow state and cannot be supplied by clients. | Ref<entitiesStates> | 512 | calculated |
| **nextStepDate** | Next Step Date | Planned date and time for the next action or follow-up step on this SLA item. | Datetime |  |  |
| **startDate** | Start Date | Planned start date of this SLA item | Date |  |  |
| **supervisor** | Supervisor | User assigned as supervisor for this SLA item. References the user info code table. | Ref<slaUserInfo> | 512 |  |
| **classType** | Class Type | Discriminator of the concrete SLA type (SCHR, SBUG, SSUP, ISU) | String | 512 | required |
| **lob** | Lob | Line of business this task is associated with. References the project line-of-business code table. | Ref<projectLob> | 512 |  |
| **parentMilestone** | Parent Milestone | Milestone owning this SLA item | Ref<unknown> | 512 | calculated |
| **solver** | Solver | User responsible for implementing this SLA request; references the user info code table. Responsible approver for Impl task | Ref<gkoUserInfo> | 512 |  |




## Workflow Model

**Database Table** : `pm.sla.item_workflow`

**Description** :

Current workflow identification and state of the SLA item

| Field                 | Name              | Description     | Data type | Length        | Flags         |
|:----------------------|-------------------|-----------------|-----------|---------------|---------------|
| **context** | Workflow State Context | Stored <workflowId>-<state> code resolved against the AllEntitiesStates catalogue, providing the exact workflow state name and color | Ref<allEntitiesStates> | 512 |  |
| **state** | Workflow State | Current workflow state of the SLA item | String | 512 |  |
| **workflowId** | Workflow Id | Identifier of the workflow the SLA item is currently running in | String | 512 |  |

---

<!-- Generated/modified by AI Kilo Code 7.4.22-gratex-016, used model gti-litellm/deepseek-v4-flash -->

*Generated/modified by AI Kilo Code 7.4.22-gratex-016, used model gti-litellm/deepseek-v4-flash*

# Request Item

## Request Item UML Model

![Request Item Class Diagram](requestItem-class.svg)





## Request Item Overview

**Base URL** : `brq/request-item`

**Database Table** : `brq.request.item`

### URL Permissions

Permissions required to call the REST endpoints of `brq/request-item`. They are independent of the workflow action permissions.

| Operation | Tokens                | Roles                 |
|:----------|:----------------------|:----------------------|
| read | request#read | ALL_MEMBER |




## Request Item Model

**Description** :

Interface providing migration-related metadata fields for tracking data imported from legacy systems

| Field                 | Name              | Description     | Data type | Length        | Flags         |
|:----------------------|-------------------|-----------------|-----------|---------------|---------------|
| **requester** | Requester | User who submitted the request; defaults to the currently logged-in user if not explicitly specified | Ref<gkoUserInfo> | 512 |  |
| **code** | Entity Id | Unique entity identifier (primary key) | String | 512 | required, calculated, entityId |
| **timeTo** | Time To |  | Datetime |  |  |
| **workflow** | Workflow | Current workflow identification and state of the request | Object |  |  |
| **dueDate** | Due Date | Target completion or resolution date for the request | Date |  |  |
| **approvers** | Approvers | List of users authorized to approve this request; populated automatically based on the requester's division or department | Array<String<Ref<gkoUserInfo>>> |  |  |
| **timeFrom** | Time From |  | Datetime |  |  |
| **division** | Division | Division of the requester, populated automatically from the current user's profile at creation time | Ref<division> | 512 | calculated |
| **name** | Name | Short descriptive name of the item or service to be purchased | String | 512 | resolve |
| **department** | Department | Department of the requester, populated automatically from the current user's profile at creation time | Ref<department> | 512 | calculated |
| **classType** | Class Type | Discriminator code identifying the concrete request type (e.g. LE for Leave, BTR for Business Trip, DAR for Data Access Request) | String | 512 | required |
| **startDate** | Start Date | Date when the request becomes effective or the associated activity begins | Date |  |  |




## Workflow Model

**Database Table** : `brq.request.item_workflow`

**Description** :

Current workflow identification and state of the request

| Field                 | Name              | Description     | Data type | Length        | Flags         |
|:----------------------|-------------------|-----------------|-----------|---------------|---------------|
| **context** | Workflow State Context | Stored <workflowId>-<state> code resolved against the AllEntitiesStates catalogue, providing the exact workflow state name and color | Ref<allEntitiesStates> | 512 | required |
| **state** | Workflow State | Current workflow state of the request (e.g. inProgress, rejected, canceled) | String | 512 | required |
| **workflowId** | Workflow Id | Identifier of the workflow the request is currently running in (e.g. businessTripWorkflow) | String | 512 | required |

---

<!-- Generated/modified by AI Kilo Code 7.4.22-gratex-016, used model gti-litellm/deepseek-v4-flash -->

*Generated/modified by AI Kilo Code 7.4.22-gratex-016, used model gti-litellm/deepseek-v4-flash*

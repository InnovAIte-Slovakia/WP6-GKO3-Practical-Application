# Notification Transitions

## Notification Transitions UML Model

![Notification Transitions Class Diagram](notificationTransitions-class.svg)





## Notification Transitions Overview

**Base URL** : `enum/notification-transitions`

**Database Table** : `enum.notification.transitions`

### URL Permissions

Permissions required to call the REST endpoints of `enum/notification-transitions`. They are independent of the workflow action permissions.

| Operation | Tokens                | Roles                 |
|:----------|:----------------------|:----------------------|
| read | enums#read | SS_PMO, ALL_MEMBER |




## Notification Transitions Model

**Description** :



| Field                 | Name              | Description     | Data type | Length        | Flags         |
|:----------------------|-------------------|-----------------|-----------|---------------|---------------|
| **code** | Entity Id | Unique entity identifier (primary key) | String | 512 | required, calculated, entityId |
| **targetState** | Target state | State the transition ends in; empty when it depends on the data. | String | 512 |  |
| **name** | Name | Display name of code table row | String | 512 | required, resolve, localized |
| **action** | Action | Name of the workflow action. | String | 512 |  |
| **sourceState** | Source state | State the transition starts in; "start" for the start transition. | String | 512 |  |
| **workflowId** | Workflow | Workflow bean the transition belongs to. | String | 512 |  |
| **classType** | Class type | Class type of the documents the workflow belongs to. | String | 512 |  |

---

<!-- Generated/modified by AI Kilo Code 7.4.22-gratex-016, used model gti-litellm/deepseek-v4-flash -->

*Generated/modified by AI Kilo Code 7.4.22-gratex-016, used model gti-litellm/deepseek-v4-flash*

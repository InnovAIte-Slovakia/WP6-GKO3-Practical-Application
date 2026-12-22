# Notification Fields

## Notification Fields UML Model

![Notification Fields Class Diagram](notificationFields-class.svg)





## Notification Fields Overview

**Base URL** : `enum/notification-fields`

**Database Table** : `enum.notification.fields`

### URL Permissions

Permissions required to call the REST endpoints of `enum/notification-fields`. They are independent of the workflow action permissions.

| Operation | Tokens                | Roles                 |
|:----------|:----------------------|:----------------------|
| read | enums#read | SS_PMO, ALL_MEMBER |




## Notification Fields Model

**Description** :



| Field                 | Name              | Description     | Data type | Length        | Flags         |
|:----------------------|-------------------|-----------------|-----------|---------------|---------------|
| **code** | Entity Id | Unique entity identifier (primary key) | String | 512 | required, calculated, entityId |
| **field** | Field | Name of the editable field. | String | 512 |  |
| **name** | Name | Display name of code table row | String | 512 | required, resolve, localized |
| **classType** | Class type | Class type of the documents the field belongs to. | String | 512 |  |

---

<!-- Generated/modified by AI Kilo Code 7.4.22-gratex-016, used model gti-litellm/deepseek-v4-flash -->

*Generated/modified by AI Kilo Code 7.4.22-gratex-016, used model gti-litellm/deepseek-v4-flash*

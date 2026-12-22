# User Role

## User Role UML Model

![User Role Class Diagram](userRole-class.svg)





## User Role Overview

**Base URL** : `security/user-role`

**Database Table** : `security.user.role`

### URL Permissions

Permissions required to call the REST endpoints of `security/user-role`. They are independent of the workflow action permissions.

| Operation | Tokens                | Roles                 |
|:----------|:----------------------|:----------------------|
| read | enums#read | SS_PMO, ALL_MEMBER |




## User Role Model

**Description** :



| Field                 | Name              | Description     | Data type | Length        | Flags         |
|:----------------------|-------------------|-----------------|-----------|---------------|---------------|
| **code** | Entity Id | Unique entity identifier (primary key) | String | 512 | required, calculated, entityId |
| **activities** | Activities |  | Array<string> |  |  |
| **name** | Name | Display name of code table row | String | 512 | required, resolve, localized |

---

<!-- Generated/modified by AI Kilo Code 7.4.22-gratex-016, used model gti-litellm/deepseek-v4-flash -->

*Generated/modified by AI Kilo Code 7.4.22-gratex-016, used model gti-litellm/deepseek-v4-flash*

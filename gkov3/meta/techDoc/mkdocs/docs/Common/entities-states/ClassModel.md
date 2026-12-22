# Entities States

## Entities States UML Model

![Entities States Class Diagram](entitiesStates-class.svg)





## Entities States Overview

**Base URL** : `enum/entities-states`

**Database Table** : `enum.entities.states`

### URL Permissions

Permissions required to call the REST endpoints of `enum/entities-states`. They are independent of the workflow action permissions.

| Operation | Tokens                | Roles                 |
|:----------|:----------------------|:----------------------|
| read | enums#read | SS_PMO, ALL_MEMBER |




## Entities States Model

**Description** :



| Field                 | Name              | Description     | Data type | Length        | Flags         |
|:----------------------|-------------------|-----------------|-----------|---------------|---------------|
| **code** | Entity Id | Unique entity identifier (primary key) | String | 512 | required, calculated, entityId |
| **entities** | Entities |  | Array<string> |  |  |
| **name** | Name | Display name of code table row | String | 512 | required, resolve, localized |

---

<!-- Generated/modified by AI Kilo Code 7.4.22-gratex-016, used model gti-litellm/deepseek-v4-flash -->

*Generated/modified by AI Kilo Code 7.4.22-gratex-016, used model gti-litellm/deepseek-v4-flash*

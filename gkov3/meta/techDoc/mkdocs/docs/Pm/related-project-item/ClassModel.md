# Related Project Item

## Related Project Item UML Model

![Related Project Item Class Diagram](relatedProjectItem-class.svg)





## Related Project Item Overview

**Base URL** : `pm/related-item`

**Database Table** : `pm.related.item`

### URL Permissions

Permissions required to call the REST endpoints of `pm/related-item`. They are independent of the workflow action permissions.

| Operation | Tokens                | Roles                 |
|:----------|:----------------------|:----------------------|
| read | pm#read | ESB_SLA, SS_PMO, IS_SLADIRECTOR, FIN_PPCGHEAD, FIN_PRJCONTROLLING, ALL_MEMBER, IS_SLAMEMBER, IS_SLAHEAD |
| write | pm#write | ESB_SLA, SS_PMO, IS_SLADIRECTOR, ALL_MEMBER, IS_SLAMEMBER, IS_SLAHEAD |




## Related Project Item Model

**Description** :

Represents a many-to-many relationship between two project items, allowing tasks and other items to be linked as related work

| Field                 | Name              | Description     | Data type | Length        | Flags         |
|:----------------------|-------------------|-----------------|-----------|---------------|---------------|
| **relatedItemId** | Related Item Id | System-generated unique identifier for this relationship entry | Long |  | required, entityId, generated |
| **name** | Name | The display name of relation, can serve as a short comment. | String | 512 | resolve |
| **projectItem2** | Task Item 2 | The second project item in the relationship link | Ref<projectItem> | 512 | required |
| **projectItem1** | Task Item 1 | The first project item in the relationship link | Ref<projectItem> | 512 | required |

---

<!-- Generated/modified by AI Kilo Code 7.4.22-gratex-016, used model gti-litellm/deepseek-v4-flash -->

*Generated/modified by AI Kilo Code 7.4.22-gratex-016, used model gti-litellm/deepseek-v4-flash*

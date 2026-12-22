# Department

## Department UML Model

![Department Class Diagram](department-class.svg)





## Department Overview

**Base URL** : `doc/department`

**Database Table** : `doc.department`

### URL Permissions

Permissions required to call the REST endpoints of `doc/department`. They are independent of the workflow action permissions.

| Operation | Tokens                | Roles                 |
|:----------|:----------------------|:----------------------|
| read | pm#read | ESB_SLA, SS_PMO, IS_SLADIRECTOR, FIN_PPCGHEAD, FIN_PRJCONTROLLING, ALL_MEMBER, IS_SLAMEMBER, IS_SLAHEAD |
| write | pm#office | SS_PMO |




## Department Model

**Description** :

Interface providing migration-related metadata fields for tracking data imported from legacy systems

| Field                 | Name              | Description     | Data type | Length        | Flags         |
|:----------------------|-------------------|-----------------|-----------|---------------|---------------|
| **division** | Division | The company division this department belongs to | Ref<division> | 512 |  |
| **_migrationFiltered** | Migration Filtered | Filtered subset of the migration payload after processing, retaining only fields relevant to the target entity structure | json |  |  |
| **code** | Code | Unique department code used as the primary identifier and entity ID | String | 512 | required, entityId |
| **_migration** | Migration | Raw JSON payload from the legacy system import, stored internally and not exposed through the public API | json |  |  |
| **name** | Name | Display name of code table row | String | 512 | required, resolve, localized |
| **approvers** | Approvers | List of users authorised to approve requests originating from this department | Array<String<Ref<gkoUserInfo>>> |  |  |
| **disabled** | Disabled | Indicates this enum/lookup entry is disabled and should not be offered for selection in the UI or API | Boolean |  |  |
| **_migrationSla** | Migration SLA | Raw JSON payload from the legacy SLA system import, stored internally and not exposed through the public API | json |  |  |

---

<!-- Generated/modified by AI Kilo Code 7.4.22-gratex-016, used model gti-litellm/deepseek-v4-flash -->

*Generated/modified by AI Kilo Code 7.4.22-gratex-016, used model gti-litellm/deepseek-v4-flash*

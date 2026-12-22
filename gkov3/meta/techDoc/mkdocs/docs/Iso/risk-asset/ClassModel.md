# Risk Asset

## Risk Asset UML Model

![Risk Asset Class Diagram](riskAsset-class.svg)





## Risk Asset Overview

**Base URL** : `iso/risk-asset`

**Database Table** : `iso.risk.asset`

### URL Permissions

Permissions required to call the REST endpoints of `iso/risk-asset`. They are independent of the workflow action permissions.

| Operation | Tokens                | Roles                 |
|:----------|:----------------------|:----------------------|
| read | iso#read | ISO_TEAM |




## Risk Asset Model

**Description** :

Interface providing migration-related metadata fields for tracking data imported from legacy systems

| Field                 | Name              | Description     | Data type | Length        | Flags         |
|:----------------------|-------------------|-----------------|-----------|---------------|---------------|
| **owner** | Owner |  | Ref<gkoUserInfo> | 512 |  |
| **_migrationFiltered** | Migration Filtered | Filtered subset of the migration payload after processing, retaining only fields relevant to the target entity structure | json |  |  |
| **code** | Entity Id | Unique entity identifier (primary key) | String | 512 | required, calculated, entityId |
| **criticality** | Criticality |  | Ref<riskAssetCriticality> | 512 |  |
| **description** | Description |  | String | 512 |  |
| **_migrationSla** | Migration SLA | Raw JSON payload from the legacy SLA system import, stored internally and not exposed through the public API | json |  |  |
| **_migration** | Migration | Raw JSON payload from the legacy system import, stored internally and not exposed through the public API | json |  |  |
| **name** | Name | Display name of code table row | String | 512 | required, resolve, localized |
| **disabled** | Disabled | Indicates this enum/lookup entry is disabled and should not be offered for selection in the UI or API | Boolean |  |  |
| **asset** | Asset |  | Array<string> |  |  |
| **category** | Category |  | Ref<riskAssetCategory> | 512 |  |

---

<!-- Generated/modified by AI Kilo Code 7.4.22-gratex-016, used model gti-litellm/deepseek-v4-flash -->

*Generated/modified by AI Kilo Code 7.4.22-gratex-016, used model gti-litellm/deepseek-v4-flash*

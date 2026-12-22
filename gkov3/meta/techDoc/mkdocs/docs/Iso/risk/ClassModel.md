# Risk

## Risk UML Model

![Risk Class Diagram](risk-class.svg)





## Risk Overview

**Base URL** : `iso/risk`

**Database Table** : `iso.risk`

### URL Permissions

Permissions required to call the REST endpoints of `iso/risk`. They are independent of the workflow action permissions.

| Operation | Tokens                | Roles                 |
|:----------|:----------------------|:----------------------|
| read | iso#read | ISO_TEAM |




## Risk Model

**Description** :

Interface providing migration-related metadata fields for tracking data imported from legacy systems

| Field                 | Name              | Description     | Data type | Length        | Flags         |
|:----------------------|-------------------|-----------------|-----------|---------------|---------------|
| **owner** | Owner |  | Ref<gkoUserInfo> | 512 |  |
| **_migrationFiltered** | Migration Filtered | Filtered subset of the migration payload after processing, retaining only fields relevant to the target entity structure | json |  |  |
| **code** | Entity Id | Unique entity identifier (primary key) | String | 512 | required, calculated, entityId |
| **impacts** | Impacts |  | Array<String<Ref<riskImpact>>> |  |  |
| **_migrationSla** | Migration SLA | Raw JSON payload from the legacy SLA system import, stored internally and not exposed through the public API | json |  |  |
| **measures** | Measures |  | Array<String<Ref<riskMeasure>>> |  |  |
| **assets** | Assets |  | Array<String<Ref<riskAsset>>> |  |  |
| **riskType** | Risk Type |  | Ref<riskType> | 512 |  |
| **_migration** | Migration | Raw JSON payload from the legacy system import, stored internally and not exposed through the public API | json |  |  |
| **name** | Name | Display name of code table row | String | 512 | required, resolve, localized |
| **threats** | Threats |  | Array<String<Ref<riskThreat>>> |  |  |
| **vulnerabilities** | Vulnerabilities |  | Array<String<Ref<riskVulnerability>>> |  |  |
| **disabled** | Disabled | Indicates this enum/lookup entry is disabled and should not be offered for selection in the UI or API | Boolean |  |  |

---

<!-- Generated/modified by AI Kilo Code 7.4.22-gratex-016, used model gti-litellm/deepseek-v4-flash -->

*Generated/modified by AI Kilo Code 7.4.22-gratex-016, used model gti-litellm/deepseek-v4-flash*

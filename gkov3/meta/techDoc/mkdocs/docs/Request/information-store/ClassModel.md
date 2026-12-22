# Information Store

## Information Store UML Model

![Information Store Class Diagram](informationStore-class.svg)





## Information Store Overview

**Base URL** : `brq/information-store`

**Database Table** : `brq.information.store`

### URL Permissions

Permissions required to call the REST endpoints of `brq/information-store`. They are independent of the workflow action permissions.

| Operation | Tokens                | Roles                 |
|:----------|:----------------------|:----------------------|
| read | request#read | ALL_MEMBER |
| write | request#write | ALL_MEMBER |




## Information Store Model

**Description** :

Interface providing migration-related metadata fields for tracking data imported from legacy systems

| Field                 | Name              | Description     | Data type | Length        | Flags         |
|:----------------------|-------------------|-----------------|-----------|---------------|---------------|
| **storeType** | Store Type | Category of this information store; determines who administers and approves access requests for it | Ref<informationStoreType> | 512 | required |
| **_migrationFiltered** | Migration Filtered | Filtered subset of the migration payload after processing, retaining only fields relevant to the target entity structure | json |  |  |
| **code** | Entity Id | Unique entity identifier (primary key) | String | 512 | required, calculated, entityId |
| **_migration** | Migration | Raw JSON payload from the legacy system import, stored internally and not exposed through the public API | json |  |  |
| **name** | Name | Display name of code table row | String | 512 | required, resolve, localized |
| **disabled** | Disabled | Indicates this enum/lookup entry is disabled and should not be offered for selection in the UI or API | Boolean |  |  |
| **_migrationSla** | Migration SLA | Raw JSON payload from the legacy SLA system import, stored internally and not exposed through the public API | json |  |  |




### Entity Rules

| Type                  | Rule Name         | Description            | Implemented In Class   |
|:----------------------|-------------------|------------------------|------------------------|
| init | Generate Id | Generates a unique limit code with the LIMI prefix using GkoUtils.generateEntityCode, ensuring every limit record has a distinct identifier | com.gratex.bl.gko.request.InformationStoreModel |

---

<!-- Generated/modified by AI Kilo Code 7.4.22-gratex-016, used model gti-litellm/deepseek-v4-flash -->

*Generated/modified by AI Kilo Code 7.4.22-gratex-016, used model gti-litellm/deepseek-v4-flash*

# All Entities States

## All Entities States UML Model

![All Entities States Class Diagram](allEntitiesStates-class.svg)





## All Entities States Overview

**Base URL** : `enum/all-entities-states`

**Database Table** : `enum.all.entities.states`

### URL Permissions

Permissions required to call the REST endpoints of `enum/all-entities-states`. They are independent of the workflow action permissions.

| Operation | Tokens                | Roles                 |
|:----------|:----------------------|:----------------------|
| read | enums#read | SS_PMO, ALL_MEMBER |




## All Entities States Model

**Description** :

Interface providing migration-related metadata fields for tracking data imported from legacy systems

| Field                 | Name              | Description     | Data type | Length        | Flags         |
|:----------------------|-------------------|-----------------|-----------|---------------|---------------|
| **code** | Entity Id | Unique entity identifier (primary key) | String | 512 | required, calculated, entityId |
| **_migrationFiltered** | Migration Filtered | Filtered subset of the migration payload after processing, retaining only fields relevant to the target entity structure | json |  |  |
| **colorId** | Color Id | Color logical id which is referenced in code tables | String | 512 | resolve |
| **_migrationSla** | Migration SLA | Raw JSON payload from the legacy SLA system import, stored internally and not exposed through the public API | json |  |  |
| **name** | Name | Display name of code table row | String | 512 | required, resolve, localized |
| **_migration** | Migration | Raw JSON payload from the legacy system import, stored internally and not exposed through the public API | json |  |  |
| **action** | Workflow action | Workflow action resolving | String | 512 |  |
| **colorCode** | Color Code |  | Ref<colorPalette> | 512 | resolve |
| **disabled** | Disabled | Indicates this enum/lookup entry is disabled and should not be offered for selection in the UI or API | Boolean |  |  |
| **state** | Workflow state | Current workflow state | Object |  | required, calculated, resolve |
| **colorPalette** | Color Palette | Palette reference used in code tables. Colors can be organized optionally to groups named palettes. | String | 512 | resolve |
| **workflowId** | Workflow Id |  | String | 512 | required, calculated, resolve |




### Entity Rules

| Type                  | Rule Name         | Description            | Implemented In Class   |
|:----------------------|-------------------|------------------------|------------------------|
| read | lookupColorCode |  | com.gratex.bl.model.ColorEnumEntity |




## State Model

**Database Table** : `enum.all.entities.states_state`

**Description** :

Current workflow state

| Field                 | Name              | Description     | Data type | Length        | Flags         |
|:----------------------|-------------------|-----------------|-----------|---------------|---------------|
| **code** | Code |  | String | 512 |  |
| **name** | Name |  | String | 512 |  |

---

<!-- Generated/modified by AI Kilo Code 7.4.22-gratex-016, used model gti-litellm/deepseek-v4-flash -->

*Generated/modified by AI Kilo Code 7.4.22-gratex-016, used model gti-litellm/deepseek-v4-flash*

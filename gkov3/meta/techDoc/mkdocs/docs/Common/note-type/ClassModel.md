# Note Type

## Note Type UML Model

![Note Type Class Diagram](noteType-class.svg)





## Note Type Overview

**Base URL** : `common/note-type`

**Database Table** : `common.note.type`

### URL Permissions

Permissions required to call the REST endpoints of `common/note-type`. They are independent of the workflow action permissions.

| Operation | Tokens                | Roles                 |
|:----------|:----------------------|:----------------------|
| read | enums#read | SS_PMO, ALL_MEMBER |




## Note Type Model

**Description** :

Interface providing migration-related metadata fields for tracking data imported from legacy systems

| Field                 | Name              | Description     | Data type | Length        | Flags         |
|:----------------------|-------------------|-----------------|-----------|---------------|---------------|
| **internal** | Internal | Indicates this note type is for internal use only, not visible to customers | Boolean |  |  |
| **code** | Entity Id | Unique entity identifier (primary key) | String | 512 | required, calculated, entityId |
| **_migrationFiltered** | Migration Filtered | Filtered subset of the migration payload after processing, retaining only fields relevant to the target entity structure | json |  |  |
| **colorId** | Color Id | Color logical id which is referenced in code tables | String | 512 | resolve |
| **_migrationSla** | Migration SLA | Raw JSON payload from the legacy SLA system import, stored internally and not exposed through the public API | json |  |  |
| **restricted** | Restricted | Indicates this note type is restricted to specific roles and not visible to all project members | Boolean |  |  |
| **name** | Name | Display name of code table row | String | 512 | required, resolve, localized |
| **_migration** | Migration | Raw JSON payload from the legacy system import, stored internally and not exposed through the public API | json |  |  |
| **colorCode** | Color Code |  | Ref<colorPalette> | 512 | resolve |
| **disabled** | Disabled | Indicates this enum/lookup entry is disabled and should not be offered for selection in the UI or API | Boolean |  |  |
| **colorPalette** | Color Palette | Palette reference used in code tables. Colors can be organized optionally to groups named palettes. | String | 512 | resolve |




### Entity Rules

| Type                  | Rule Name         | Description            | Implemented In Class   |
|:----------------------|-------------------|------------------------|------------------------|
| read | lookupColorCode |  | com.gratex.bl.model.ColorEnumEntity |

---

<!-- Generated/modified by AI Kilo Code 7.4.22-gratex-016, used model gti-litellm/deepseek-v4-flash -->

*Generated/modified by AI Kilo Code 7.4.22-gratex-016, used model gti-litellm/deepseek-v4-flash*

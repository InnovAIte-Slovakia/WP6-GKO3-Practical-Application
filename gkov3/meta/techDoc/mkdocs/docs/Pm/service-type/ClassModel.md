# Service Type

## Service Type UML Model

![Service Type Class Diagram](serviceType-class.svg)





## Service Type Overview

**Base URL** : `pm/service-type`

**Database Table** : `pm.service.type`

### URL Permissions

Permissions required to call the REST endpoints of `pm/service-type`. They are independent of the workflow action permissions.

| Operation | Tokens                | Roles                 |
|:----------|:----------------------|:----------------------|
| read | pm#read | ESB_SLA, SS_PMO, IS_SLADIRECTOR, FIN_PPCGHEAD, FIN_PRJCONTROLLING, ALL_MEMBER, IS_SLAMEMBER, IS_SLAHEAD |
| write | sla#office | ESB_SLA, IS_SLADIRECTOR, IS_SLAMEMBER, IS_SLAHEAD |




## Service Type Model

**Description** :

Interface providing migration-related metadata fields for tracking data imported from legacy systems

| Field                 | Name              | Description     | Data type | Length        | Flags         |
|:----------------------|-------------------|-----------------|-----------|---------------|---------------|
| **_migrationFiltered** | Migration Filtered | Filtered subset of the migration payload after processing, retaining only fields relevant to the target entity structure | json |  |  |
| **code** | Entity Id | Unique entity identifier (primary key) | String | 512 | entityId |
| **project** | Projects | List of projects for which this service type is configured | Ref<project> | 512 | required |
| **_migrationSla** | Migration SLA | Raw JSON payload from the legacy SLA system import, stored internally and not exposed through the public API | json |  |  |
| **taskType** | Task Type | The default task type to use when automatically creating tasks for SLA items of this service type | Ref<taskType> | 512 |  |
| **_migration** | Migration | Raw JSON payload from the legacy system import, stored internally and not exposed through the public API | json |  |  |
| **name** | Name | Display name of code table row | String | 512 | required, resolve, localized |
| **disabled** | Disabled | Indicates this enum/lookup entry is disabled and should not be offered for selection in the UI or API | Boolean |  |  |
| **category** | Service Category | The service category this type belongs to (e.g. BUG, CHR, ENH, SUP) | Ref<serviceCategory> | 512 |  |




### Entity Rules

| Type                  | Rule Name         | Description            | Implemented In Class   |
|:----------------------|-------------------|------------------------|------------------------|
| init | Generate Id | Generates a unique service type code with prefix SERT using GkoUtils.generateEntityCode, assigning the result to the code field on the entity map | com.gratex.bl.gko.ServiceTypeModel |

---

<!-- Generated/modified by AI Kilo Code 7.4.22-gratex-016, used model gti-litellm/deepseek-v4-flash -->

*Generated/modified by AI Kilo Code 7.4.22-gratex-016, used model gti-litellm/deepseek-v4-flash*

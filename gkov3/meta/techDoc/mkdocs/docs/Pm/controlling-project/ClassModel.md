# Controlling Project

## Controlling Project UML Model

![Controlling Project Class Diagram](controllingProject-class.svg)





## Controlling Project Overview

**Base URL** : `pm/controlling-project`

**Database Table** : `pm.controlling.project`

### URL Permissions

Permissions required to call the REST endpoints of `pm/controlling-project`. They are independent of the workflow action permissions.

| Operation | Tokens                | Roles                 |
|:----------|:----------------------|:----------------------|
| read | enums#read | SS_PMO, ALL_MEMBER |
| write | pm#controlling | SS_PMO, FIN_PPCGHEAD, FIN_PRJCONTROLLING |




## Controlling Project Model

**Description** :

Interface providing migration-related metadata fields for tracking data imported from legacy systems

| Field                 | Name              | Description     | Data type | Length        | Flags         |
|:----------------------|-------------------|-----------------|-----------|---------------|---------------|
| **_migrationFiltered** | Migration Filtered | Filtered subset of the migration payload after processing, retaining only fields relevant to the target entity structure | json |  |  |
| **code** | Entity Id | Unique entity identifier (primary key) | String | 512 | required, calculated, entityId |
| **projects** | Projects | Projects for which this controlling project is used for cost allocation | Array<String<Ref<project>>> |  |  |
| **projectParts** | Project Parts | Project-part-specific exceptions for cost allocation by this controlling project | Array<Object> |  |  |
| **_migration** | Migration | Raw JSON payload from the legacy system import, stored internally and not exposed through the public API | json |  |  |
| **name** | Name | Display name of code table row | String | 512 | required, resolve, localized |
| **disabled** | Disabled | Indicates this enum/lookup entry is disabled and should not be offered for selection in the UI or API | Boolean |  |  |
| **_migrationSla** | Migration SLA | Raw JSON payload from the legacy SLA system import, stored internally and not exposed through the public API | json |  |  |




### Entity Rules

| Type                  | Rule Name         | Description            | Implemented In Class   |
|:----------------------|-------------------|------------------------|------------------------|
| init | Generate Id | Generates a sequential entity code with the CPRJ class type prefix for new controlling projects | com.gratex.bl.gko.ControllingProjectModel |




## Project Part Model

**Database Table** : `pm.controlling.project_projectParts`

**Description** :



| Field                 | Name              | Description     | Data type | Length        | Flags         |
|:----------------------|-------------------|-----------------|-----------|---------------|---------------|
| **part** | Project Part | Project part (PRJPART) to which this exception applies | Ref<projectParts> | 512 |  |
| **project** | Project | Project to which this project-part exception applies | Ref<project> | 512 |  |

---

<!-- Generated/modified by AI Kilo Code 7.4.22-gratex-016, used model gti-litellm/deepseek-v4-flash -->

*Generated/modified by AI Kilo Code 7.4.22-gratex-016, used model gti-litellm/deepseek-v4-flash*

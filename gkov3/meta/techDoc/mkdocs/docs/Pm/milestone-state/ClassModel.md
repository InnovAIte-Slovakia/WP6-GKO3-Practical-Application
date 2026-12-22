# Milestone State

## Milestone State UML Model

![Milestone State Class Diagram](milestoneState-class.svg)





## Milestone State Overview

**Base URL** : `enum/milestone-state`

**Database Table** : `enum.milestone.state`

### URL Permissions

Permissions required to call the REST endpoints of `enum/milestone-state`. They are independent of the workflow action permissions.

| Operation | Tokens                | Roles                 |
|:----------|:----------------------|:----------------------|
| read | pm#read | ESB_SLA, SS_PMO, IS_SLADIRECTOR, FIN_PPCGHEAD, FIN_PRJCONTROLLING, ALL_MEMBER, IS_SLAMEMBER, IS_SLAHEAD |




## Milestone State Model

**Description** :

Represents a key project milestone grouping tasks and SLA items for delivery in a defined timeframe

| Field                 | Name              | Description     | Data type | Length        | Flags         |
|:----------------------|-------------------|-----------------|-----------|---------------|---------------|
| **code** | Entity Id | Unique entity identifier (primary key) | String | 512 | required, calculated, entityId |
| **parentProject** | Parent Project |  | Ref<project> | 512 | calculated |
| **_migrationFiltered** | Migration Filtered | Filtered subset of the migration payload after processing, retaining only fields relevant to the target entity structure | json |  |  |
| **workflow** | Workflow | Workflow data | Object |  | calculated |
| **work** | Work | Work summary for this project item, including total hours and per-role split. Calculated automatically and propagated to ancestor items in the hierarchy. | Object |  | calculated |
| **dueDate** | Due Date | Planned due date by which the project entity should be completed | Date |  |  |
| **environmentDeployment** | Environment Deployment | The current environment where the milestone is deployed (e.g. DEV, TEST, PROD). References the project environment code table. | Ref<projectEnvironment> | 512 |  |
| **descriptionNote** | Description | The note content for this communication event | Object |  |  |
| **commentNote** | Comment | Free-text note attached to this project entity | Object |  |  |
| **path** | Path | Ordered list of ancestor project items forming the full hierarchy path from the root project down to the direct parent. Calculated automatically when parentItem changes. | Array<Object> |  | calculated |
| **parentSlaRequest** | Parent Sla Request |  | Ref<projectItem> | 512 | calculated |
| **name** | Name | The display name of the project item (e.g. project, task, bug, milestone). Required for all item types. | String | 512 | required, resolve |
| **parentItem** | Parent Item | Reference to the parent project item in the hierarchy. Not persisted directly — used to compute the path. References the project item repository. | String | 512 | required |
| **_migration** | Migration | Raw JSON payload from the legacy system import, stored internally and not exposed through the public API | json |  |  |
| **estimate** | Estimate | Estimate data for this project item, capturing total estimated hours, expected due date, and per-role hour breakdown. | Object |  |  |
| **startDate** | Start Date | Planned start date of the project entity | Date |  |  |
| **parentMilestone** | Parent Milestone |  | Ref<milestone> | 512 | calculated |




### Entity Rules

| Type                  | Rule Name         | Description            | Implemented In Class   |
|:----------------------|-------------------|------------------------|------------------------|
| init | generateId | Generates a unique entity code for the project item on creation. Validates that non-project items (classType != 'PRJ') have a parentItem assigned. Sets the 'code' field using GkoUtils.generateEntityCode. | com.gratex.bl.gko.ProjectItemInterface |
| init | copyProjectItem | Synchronises the project item data to the shared project item service after each save. On creation, calls projectItemService.create with the item's code, name, text, dates, classType, and workflow state. On update, calls projectItemService.update with the changed name, text, dates, and workflow state. | com.gratex.bl.gko.ProjectItemInterface |
| input | updatePath |  | com.gratex.bl.gko.ProjectItemInterface |
| input | validateDateRange | Validates that date fields are within reasonable range (not too far in future or past) | com.gratex.bl.gko.ProjectEntityInterface |
| input | validateDueDateAfterStartDate | Validates that dueDate is not before startDate | com.gratex.bl.gko.ProjectEntityInterface |
| read | readAllHistoryCommunicationField |  | com.gratex.bl.gko.ProjectEntityInterface |
| save | copyProjectItem | Synchronises the project item data to the shared project item service after each save. On creation, calls projectItemService.create with the item's code, name, text, dates, classType, and workflow state. On update, calls projectItemService.update with the changed name, text, dates, and workflow state. | com.gratex.bl.gko.ProjectItemInterface |




## Workflow Model

**Database Table** : `enum.milestone.state_workflow`

**Description** :

Workflow data

| Field                 | Name              | Description     | Data type | Length        | Flags         |
|:----------------------|-------------------|-----------------|-----------|---------------|---------------|
| **action** | Workflow action | Workflow action resolving | Ref<unknown> | 512 |  |
| **state** | Workflow state | Current workflow state | Ref<unknown> | 512 | required, calculated, resolve |
| **workflowId** | Workflow Id |  | String | 512 | required, calculated, framework |




## Work Model

**Database Table** : `enum.milestone.state_work`

**Description** :

Work summary for this project item, including total hours and per-role split. Calculated automatically and propagated to ancestor items in the hierarchy.

| Field                 | Name              | Description     | Data type | Length        | Flags         |
|:----------------------|-------------------|-----------------|-----------|---------------|---------------|
| **split** | Split | List of work hour allocations broken down by project role for this project item. | Array<Object> |  |  |
| **totalWorkHours** | Total Work Hours | Total work duration allocated to this project item, aggregated across all role splits. | Duration |  | required |




## Split Model

**Database Table** : `project.item.split`

**Description** :



| Field                 | Name              | Description     | Data type | Length        | Flags         |
|:----------------------|-------------------|-----------------|-----------|---------------|---------------|
| **itemId** | Item Id | System-generated unique identifier for this work split entry. | Long |  | required, generated |
| **role** | Role | Project role this work split is allocated to. References the project role code table. | Ref<projectRole> | 512 |  |
| **code** | Code | Code of the parent project item work record this split belongs to. | String | 512 | required, calculated |
| **workHours** | Work Hours | Work duration allocated to this role within the work split. | Duration |  | required |




## Description Note Model

**Database Table** : `enum.milestone.state_descriptionNote`

**Description** :

The note content for this communication event

| Field                 | Name              | Description     | Data type | Length        | Flags         |
|:----------------------|-------------------|-----------------|-----------|---------------|---------------|
| **attachments** | Attachments |  | Array<Object> |  |  |
| **text** | Text | Rich-text content of this note stored as a structured object (list of content blocks) | json |  |  |
| **type** | Type | Classification of this note (e.g. description, comment, solution) defining its purpose and visibility | Ref<noteType> | 512 | calculated |
| **parentId** | Parent Feed Item | Code of the feed item (communication or work item) this entry replies to; used for threaded replies | Ref<unknown> | 512 |  |




### descriptionNote Rules

| Type                  | Rule Name         | Description            | Implemented In Class   |
|:----------------------|-------------------|------------------------|------------------------|
| input | saveHistoryCommunicationField |  | com.gratex.bl.gko.CommunicationField |




## Attachment Model

**Database Table** : `global.doc.file`

**Description** :

Dms file data

| Field                 | Name              | Description     | Data type | Length        | Flags         |
|:----------------------|-------------------|-----------------|-----------|---------------|---------------|
| **fileName** | File name | File name | String | 100 | required, calculated |
| **created** | Dms file created | Dms file creation data | Object |  | calculated |
| **docType** | Doc Type | Classification of this document file defining its purpose within the project or SLA entity | Ref<projectDocType> | 512 |  |
| **entityId** | Entity Id | Identifier of the parent entity (by code) to which this file attachment belongs | String | 512 | calculated |
| **noteId** | Note Id | Reference to the parent note this file is attached to, when the attachment originates from a note | objectId |  | calculated |
| **dmsId** | Dms Id | Reference to DMS file storage | String | 512 | required, framework |
| **renameFileName** | Rename file name | Rename file name | String | 100 |  |
| **fileSize** | File size | File size | Long |  | calculated |
| **commentId** | Comment Id | Reference to the parent comment this file is attached to, when the attachment originates from a comment | objectId |  | calculated |
| **thumbnailContentType** | Thumbnail content type | Thumbnail content type if thumbnail exists | String | 512 | calculated, framework |
| **docFileId** | Doc File Id | System-generated unique identifier for this document file attachment | objectId |  | required, generated |
| **contentType** | Content type | File content type | String | 512 | required, calculated, framework |
| **dmsUrl** | Dms url | Url where this dms file is accessible | String | 512 | required, calculated, framework |




### attachment Rules

| Type                  | Rule Name         | Description            | Implemented In Class   |
|:----------------------|-------------------|------------------------|------------------------|
| input | extendFileInfo |  | com.gratex.bl.model.DmsFile |
| read | dmsUrl |  | com.gratex.bl.model.DmsFile |
| save | extendFileInfo |  | com.gratex.bl.model.DmsFile |




## Created Model

**Database Table** : `global.doc.file_created`

**Description** :

Dms file creation data

| Field                 | Name              | Description     | Data type | Length        | Flags         |
|:----------------------|-------------------|-----------------|-----------|---------------|---------------|
| **date** | Date created | Date time of the record creation | Datetime |  | required |
| **user** | User Id | User code who created the record | String | 512 |  |




## Comment Note Model

**Database Table** : `enum.milestone.state_commentNote`

**Description** :

Free-text note attached to this project entity

| Field                 | Name              | Description     | Data type | Length        | Flags         |
|:----------------------|-------------------|-----------------|-----------|---------------|---------------|
| **attachments** | Attachments |  | Array<Object> |  |  |
| **text** | Text | Rich-text content of this note stored as a structured object (list of content blocks) | json |  |  |
| **type** | Type | Classification of this note (e.g. description, comment, solution) defining its purpose and visibility | Ref<noteType> | 512 | calculated |
| **parentId** | Parent Feed Item | Code of the feed item (communication or work item) this entry replies to; used for threaded replies | Ref<unknown> | 512 |  |




### commentNote Rules

| Type                  | Rule Name         | Description            | Implemented In Class   |
|:----------------------|-------------------|------------------------|------------------------|
| input | saveCommunicationField |  | com.gratex.bl.gko.CommunicationField |




## Path Model

**Database Table** : `project.item.path`

**Description** :



| Field                 | Name              | Description     | Data type | Length        | Flags         |
|:----------------------|-------------------|-----------------|-----------|---------------|---------------|
| **code** | Code | Code of the project item at this level of the hierarchy. References the project item repository. | Ref<projectItem> | 512 | required, calculated |
| **level** | Level |  | Int |  |  |
| **pathId** | Path Id | System-generated unique identifier for this path entry row. | Long |  | required, generated |
| **classType** | Class Type | Class type of the ancestor item at this path level (e.g. PRJ, TSK, BUG). | String | 512 | required |
| **parentId** | Parent Id | Entity code of the parent project item at this path level. | String | 512 | required |
| **directParent** | Direct Parent | Indicates whether this path entry represents the immediate (direct) parent of the current item. | Boolean |  | required |




## Estimate Model

**Database Table** : `enum.milestone.state_estimate`

**Description** :

Estimate data for this project item, capturing total estimated hours, expected due date, and per-role hour breakdown.

| Field                 | Name              | Description     | Data type | Length        | Flags         |
|:----------------------|-------------------|-----------------|-----------|---------------|---------------|
| **split** | Split | List of estimated work hour allocations broken down by project role for this project item. | Array<Object> |  |  |
| **totalWorkHours** | Total Work Hours | Total estimated work duration for this project item, aggregated across all role splits. | Duration |  | required |
| **dueDate** | Due Date | The estimated due date by which this project item is expected to be completed. | Date |  |  |

---

<!-- Generated/modified by AI Kilo Code 7.4.22-gratex-016, used model gti-litellm/deepseek-v4-flash -->

*Generated/modified by AI Kilo Code 7.4.22-gratex-016, used model gti-litellm/deepseek-v4-flash*

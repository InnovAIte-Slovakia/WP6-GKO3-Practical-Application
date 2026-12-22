# Task State

## Task State UML Model

![Task State Class Diagram](taskState-class.svg)





## Task State Overview

**Base URL** : `enum/task-state`

**Database Table** : `enum.task.state`

### URL Permissions

Permissions required to call the REST endpoints of `enum/task-state`. They are independent of the workflow action permissions.

| Operation | Tokens                | Roles                 |
|:----------|:----------------------|:----------------------|
| read | pm#read | ESB_SLA, SS_PMO, IS_SLADIRECTOR, FIN_PPCGHEAD, FIN_PRJCONTROLLING, ALL_MEMBER, IS_SLAMEMBER, IS_SLAHEAD |




## Task State Model

**Description** :

Shared interface model for all task-based entities in the project management module. Captures task assignment roles (solver, approver, tester, analyst), priority, type, category, progress, tags, environment, and controlling cost allocation entries.

| Field                 | Name              | Description     | Data type | Length        | Flags         |
|:----------------------|-------------------|-----------------|-----------|---------------|---------------|
| **workTimeNote** | Work Time | Entity model for a work item (classType WIT). Represents a discrete unit of work logged by a developer against a task-based project item. Captures the user, hours worked, and date, and automatically propagates the work hours to the work summary of all ancestor project items in the hierarchy. | Object |  |  |
| **code** | Entity Id | Unique entity identifier (primary key) | String | 512 | required, calculated, entityId |
| **customerInternalSlaId** | Customer Internal Sla Id | Internal SLA identifier used by the sla-bridge integration app. Only non empty Ids are synchronized. | String | 512 |  |
| **solutionNote** | Solution | The note content for this communication event | Object |  |  |
| **dueDate** | Due Date | Planned due date by which the project entity should be completed | Date |  |  |
| **tester** | Tester | User responsible for testing the task. References the user info code table. | Ref<gkoUserInfo> | 512 |  |
| **descriptionNote** | Description | The note content for this communication event | Object |  |  |
| **path** | Path | Ordered list of ancestor project items forming the full hierarchy path from the root project down to the direct parent. Calculated automatically when parentItem changes. | Array<Object> |  | calculated |
| **taskType** | Task Type | The type of the task (e.g. feature, bug, change request). References the task type code table. | Ref<taskType> | 512 | required |
| **waitingFor** | Waiting For | Reason why the task is currently blocked or waiting. References the wait reason type code table. | Ref<waitReasonType> | 512 |  |
| **customerNote** | Customer | The note content for this work item | Object |  |  |
| **parentMilestone** | Parent Milestone |  | Ref<milestone> | 512 |  |
| **solver** | Solver | User responsible for solving/implementing the task. References the user info code table. | Ref<gkoUserInfo> | 512 |  |
| **approver** | Approver | User responsible for approving the task. References the user info code table. | Ref<gkoUserInfo> | 512 |  |
| **testCaseNote** | Test Case | The note content for this work item | Object |  |  |
| **parentProject** | Parent Project |  | Ref<project> | 512 | calculated |
| **_migrationFiltered** | Migration Filtered | Filtered subset of the migration payload after processing, retaining only fields relevant to the target entity structure | json |  |  |
| **workflow** | Workflow | Workflow data | Object |  | calculated |
| **work** | Work | Work summary for this project item, including total hours and per-role split. Calculated automatically and propagated to ancestor items in the hierarchy. | Object |  | calculated |
| **commitNote** | Commit | Entity model for a work item (classType WIT). Represents a discrete unit of work logged by a developer against a task-based project item. Captures the user, hours worked, and date, and automatically propagates the work hours to the work summary of all ancestor project items in the hierarchy. | Object |  |  |
| **projectTags** | Project Tags | Tags classifying the task. Accepts existing project tag codes or free text; free text is normalized to a lower-case code without spaces and diacritics, prefixed with the parent project code and resolved to a project tag. | Array<String<Ref<projectTag>>> |  |  |
| **taskPriority** | Task Priority | Internal priority of the task as defined by the project team. References the project priority code table. | Ref<taskPriority> | 512 | required |
| **customerSlaId** | Customer Sla Id | External SLA identifier assigned by the customer for cross-referencing with the customer's own tracking system. | String | 512 | calculated |
| **commentNote** | Comment | Free-text note attached to this project entity | Object |  |  |
| **environment** | Environment | The related environment for this task (e.g. DEV, TEST, PROD), if it make sense. References the project environment code table.                                      For bug it can be reported environment, for support tasks it can be the target environment | Ref<projectEnvironment> | 512 |  |
| **controllingItems** | Controlling Items | List of controlling (cost allocation) entries associated with this task, used for financial reporting. | Array<Object> |  |  |
| **reasonToWaitNote** | Reason to Wait | The note content for this work item | Object |  |  |
| **parentSlaRequest** | Parent Sla Request |  | Ref<projectItem> | 512 | calculated |
| **name** | Name | The display name of the project item (e.g. project, task, bug, milestone). Required for all item types. | String | 512 | required, resolve |
| **parentItem** | Parent Item | Reference to the parent project item in the hierarchy. Not persisted directly — used to compute the path. References the project item repository. | String | 512 | required |
| **_migration** | Migration | Raw JSON payload from the legacy system import, stored internally and not exposed through the public API | json |  |  |
| **analyst** | Analyst | User responsible for analysing the task requirements. References the user info code table. | Ref<gkoUserInfo> | 512 |  |
| **progress** | Progress | Completion progress of the task expressed as percentage fraction | Decimal |  |  |
| **ranking** | Ranking | Secondary ordering value used to rank tasks within the same priority level. Lower values indicate higher importance. | Int |  |  |
| **category** | Category | The category grouping this task belongs to. References the task category code table. | Ref<taskCategory> | 512 |  |
| **reopenCount** | Reopen Count | Number of times this task has been reopened after being closed. Calculated automatically by the system. | Int |  | calculated |
| **startDate** | Start Date | Planned start date of the project entity | Date |  |  |
| **lob** | Lob | Line of business this task is associated with. References the project line-of-business code table. | Ref<projectLob> | 512 |  |




### Entity Rules

| Type                  | Rule Name         | Description            | Implemented In Class   |
|:----------------------|-------------------|------------------------|------------------------|
| init | generateId | Generates a unique entity code for the project item on creation. Validates that non-project items (classType != 'PRJ') have a parentItem assigned. Sets the 'code' field using GkoUtils.generateEntityCode. | com.gratex.bl.gko.ProjectItemInterface |
| init | copyProjectItem | Synchronises the project item data to the shared project item service after each save. On creation, calls projectItemService.create with the item's code, name, text, dates, classType, and workflow state. On update, calls projectItemService.update with the changed name, text, dates, and workflow state. | com.gratex.bl.gko.ProjectItemInterface |
| input | checkProjectMembers | Task assignees must be members of the parent project  | com.gratex.bl.gko.TaskModel |
| input | updatePath |  | com.gratex.bl.gko.ProjectItemInterface |
| input | validateDateRange | Validates that date fields are within reasonable range (not too far in future or past) | com.gratex.bl.gko.ProjectEntityInterface |
| input | validateDueDateAfterStartDate | Validates that dueDate is not before startDate | com.gratex.bl.gko.ProjectEntityInterface |
| read | readAllHistoryCommunicationField |  | com.gratex.bl.gko.ProjectEntityInterface |
| save | slaBridgeEvent |  | com.gratex.bl.gko.TaskItemInterface |
| save | Resolve Project Tags | Takes the projectTags values sent by the UI, which may be existing project tag codes or free text. Free text is converted to a lower-case code without spaces and diacritics and prefixed with the task's parent project code. If that code already exists in the project tag dictionary it is reused; otherwise a new project tag is created on the task's parent project. The value in projectTags is always replaced with the resolved tag code. | com.gratex.bl.gko.ProjectTagsField |
| save | copyProjectItem | Synchronises the project item data to the shared project item service after each save. On creation, calls projectItemService.create with the item's code, name, text, dates, classType, and workflow state. On update, calls projectItemService.update with the changed name, text, dates, and workflow state. | com.gratex.bl.gko.ProjectItemInterface |




## Work Time Note Model

**Database Table** : `enum.task.state_workTimeNote`

**Description** :

Entity model for a work item (classType WIT). Represents a discrete unit of work logged by a developer against a task-based project item. Captures the user, hours worked, and date, and automatically propagates the work hours to the work summary of all ancestor project items in the hierarchy.

| Field                 | Name              | Description     | Data type | Length        | Flags         |
|:----------------------|-------------------|-----------------|-----------|---------------|---------------|
| **workDate** | Work Date |  | Date |  |  |
| **attachments** | Attachments |  | Array<Object> |  |  |
| **workHours** | Work Hours | Work duration logged in this work item. Defaults to zero if not specified. | Duration |  |  |
| **text** | Text | Rich-text content of this note stored as a structured object (list of content blocks) | json |  |  |
| **type** | Type | Classification of this note (e.g. description, comment, solution) defining its purpose and visibility | Ref<noteType> | 512 | calculated |
| **user** | User |  | Ref<gkoUserInfo> | 512 |  |
| **parentId** | Parent Feed Item | Code of the feed item (communication or work item) this work item replies to | Ref<unknown> | 512 |  |




### workTimeNote Rules

| Type                  | Rule Name         | Description            | Implemented In Class   |
|:----------------------|-------------------|------------------------|------------------------|
| input | saveWorkItem |  | com.gratex.bl.gko.WorkItemField |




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




## Solution Note Model

**Database Table** : `enum.task.state_solutionNote`

**Description** :

The note content for this communication event

| Field                 | Name              | Description     | Data type | Length        | Flags         |
|:----------------------|-------------------|-----------------|-----------|---------------|---------------|
| **attachments** | Attachments |  | Array<Object> |  |  |
| **text** | Text | Rich-text content of this note stored as a structured object (list of content blocks) | json |  |  |
| **type** | Type | Classification of this note (e.g. description, comment, solution) defining its purpose and visibility | Ref<noteType> | 512 | calculated |
| **parentId** | Parent Feed Item | Code of the feed item (communication or work item) this entry replies to; used for threaded replies | Ref<unknown> | 512 |  |




### solutionNote Rules

| Type                  | Rule Name         | Description            | Implemented In Class   |
|:----------------------|-------------------|------------------------|------------------------|
| input | saveHistoryCommunicationField |  | com.gratex.bl.gko.CommunicationField |




## Description Note Model

**Database Table** : `enum.task.state_descriptionNote`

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




## Customer Note Model

**Database Table** : `enum.task.state_customerNote`

**Description** :

The note content for this work item

| Field                 | Name              | Description     | Data type | Length        | Flags         |
|:----------------------|-------------------|-----------------|-----------|---------------|---------------|
| **attachments** | Attachments |  | Array<Object> |  |  |
| **text** | Text | Rich-text content of this note stored as a structured object (list of content blocks) | json |  |  |
| **type** | Type | Classification of this note (e.g. description, comment, solution) defining its purpose and visibility | Ref<noteType> | 512 | calculated |
| **parentId** | Parent Feed Item | Code of the feed item (communication or work item) this entry replies to; used for threaded replies | Ref<unknown> | 512 |  |




### customerNote Rules

| Type                  | Rule Name         | Description            | Implemented In Class   |
|:----------------------|-------------------|------------------------|------------------------|
| input | saveCommunicationField |  | com.gratex.bl.gko.CommunicationField |




## Test Case Note Model

**Database Table** : `enum.task.state_testCaseNote`

**Description** :

The note content for this work item

| Field                 | Name              | Description     | Data type | Length        | Flags         |
|:----------------------|-------------------|-----------------|-----------|---------------|---------------|
| **attachments** | Attachments |  | Array<Object> |  |  |
| **text** | Text | Rich-text content of this note stored as a structured object (list of content blocks) | json |  |  |
| **type** | Type | Classification of this note (e.g. description, comment, solution) defining its purpose and visibility | Ref<noteType> | 512 | calculated |
| **parentId** | Parent Feed Item | Code of the feed item (communication or work item) this entry replies to; used for threaded replies | Ref<unknown> | 512 |  |




### testCaseNote Rules

| Type                  | Rule Name         | Description            | Implemented In Class   |
|:----------------------|-------------------|------------------------|------------------------|
| input | saveHistoryCommunicationField |  | com.gratex.bl.gko.CommunicationField |




## Workflow Model

**Database Table** : `enum.task.state_workflow`

**Description** :

Workflow data

| Field                 | Name              | Description     | Data type | Length        | Flags         |
|:----------------------|-------------------|-----------------|-----------|---------------|---------------|
| **action** | Workflow action | Workflow action resolving | Ref<unknown> | 512 |  |
| **state** | Workflow state | Current workflow state | Ref<unknown> | 512 | required, calculated, resolve |
| **workflowId** | Workflow Id |  | String | 512 | required, calculated, framework |




## Work Model

**Database Table** : `enum.task.state_work`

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




## Commit Note Model

**Database Table** : `enum.task.state_commitNote`

**Description** :

Entity model for a work item (classType WIT). Represents a discrete unit of work logged by a developer against a task-based project item. Captures the user, hours worked, and date, and automatically propagates the work hours to the work summary of all ancestor project items in the hierarchy.

| Field                 | Name              | Description     | Data type | Length        | Flags         |
|:----------------------|-------------------|-----------------|-----------|---------------|---------------|
| **workDate** | Work Date |  | Date |  |  |
| **attachments** | Attachments |  | Array<Object> |  |  |
| **workHours** | Work Hours | Work duration logged in this work item. Defaults to zero if not specified. | Duration |  |  |
| **text** | Text | Rich-text content of this note stored as a structured object (list of content blocks) | json |  |  |
| **type** | Type | Classification of this note (e.g. description, comment, solution) defining its purpose and visibility | Ref<noteType> | 512 | calculated |
| **user** | User |  | Ref<gkoUserInfo> | 512 |  |
| **parentId** | Parent Feed Item | Code of the feed item (communication or work item) this work item replies to | Ref<unknown> | 512 |  |




### commitNote Rules

| Type                  | Rule Name         | Description            | Implemented In Class   |
|:----------------------|-------------------|------------------------|------------------------|
| input | saveWorkItem |  | com.gratex.bl.gko.WorkItemField |




## Comment Note Model

**Database Table** : `enum.task.state_commentNote`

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




## Controlling Item Model

**Database Table** : `enum.task.state_controllingItems`

**Description** :



| Field                 | Name              | Description     | Data type | Length        | Flags         |
|:----------------------|-------------------|-----------------|-----------|---------------|---------------|
| **projectTag** | Project Tag | Project tag associated with this controlling entry. References the project tag code table. | Ref<projectTag> | 512 |  |
| **project** | Project | Controlling project this entry is allocated to. References the controlling project code table. | Ref<controllingProject> | 512 |  |
| **weight** | Weight | Relative weight of this controlling entry used for cost distribution calculations. | Int |  |  |
| **category** | Category | Controlling category assigned to this cost allocation entry. References the controlling category code table. | Ref<controllingCategory> | 512 |  |




## Reason To Wait Note Model

**Database Table** : `enum.task.state_reasonToWaitNote`

**Description** :

The note content for this work item

| Field                 | Name              | Description     | Data type | Length        | Flags         |
|:----------------------|-------------------|-----------------|-----------|---------------|---------------|
| **attachments** | Attachments |  | Array<Object> |  |  |
| **text** | Text | Rich-text content of this note stored as a structured object (list of content blocks) | json |  |  |
| **type** | Type | Classification of this note (e.g. description, comment, solution) defining its purpose and visibility | Ref<noteType> | 512 | calculated |
| **parentId** | Parent Feed Item | Code of the feed item (communication or work item) this entry replies to; used for threaded replies | Ref<unknown> | 512 |  |




### reasonToWaitNote Rules

| Type                  | Rule Name         | Description            | Implemented In Class   |
|:----------------------|-------------------|------------------------|------------------------|
| input | saveCommunicationField |  | com.gratex.bl.gko.CommunicationField |

---

<!-- Generated/modified by AI Kilo Code 7.4.22-gratex-016, used model gti-litellm/deepseek-v4-flash -->

*Generated/modified by AI Kilo Code 7.4.22-gratex-016, used model gti-litellm/deepseek-v4-flash*

# Absence State

## Absence State UML Model

![Absence State Class Diagram](absenceState-class.svg)





## Absence State Overview

**Base URL** : `enum/absence-state`

**Database Table** : `enum.absence.state`

### URL Permissions

Permissions required to call the REST endpoints of `enum/absence-state`. They are independent of the workflow action permissions.

| Operation | Tokens                | Roles                 |
|:----------|:----------------------|:----------------------|
| read | request#read, pm#office | SS_PMO, ALL_MEMBER |




## Absence State Model

**Description** :

Interface providing migration-related metadata fields for tracking data imported from legacy systems

| Field                 | Name              | Description     | Data type | Length        | Flags         |
|:----------------------|-------------------|-----------------|-----------|---------------|---------------|
| **requester** | Requester | User who submitted the request; defaults to the currently logged-in user if not explicitly specified | Ref<gkoUserInfo> | 512 |  |
| **code** | Entity Id | Unique entity identifier (primary key) | String | 512 | required, calculated, entityId |
| **_migrationFiltered** | Migration Filtered | Filtered subset of the migration payload after processing, retaining only fields relevant to the target entity structure | json |  |  |
| **workflow** | Workflow | Workflow data | Object |  | calculated |
| **timeTo** | Time To | The exact date and time when the absence ends. Used to derive the end date and to calculate the number of working days. | Datetime |  | required |
| **workingDays** | Working Days | The number of working days covered by the absence, calculated automatically from timeFrom to timeTo. | Decimal |  | calculated |
| **isExternalRequester** | Is External Requester | Indicates whether the requester is an external user (derived from the access-level claim in the authentication token; read-only) | Boolean |  | calculated |
| **approvedBy** | Approved By | List of users who have already approved this request; calculated and updated as approvals are recorded | Array<String<Ref<gkoUserInfo>>> |  | calculated |
| **approvers** | Approvers | List of users authorized to approve this request; populated automatically based on the requester's division or department | Array<String<Ref<gkoUserInfo>>> |  |  |
| **dateFrom** | Date From | The start date of the absence, derived automatically from the timeFrom field. Not directly editable by the user. | Date |  |  |
| **commentNote** | Comment | Free-text note attached to this project entity | Object |  |  |
| **division** | Division | Division of the requester, populated automatically from the current user's profile at creation time | Ref<division> | 512 | calculated |
| **timeFrom** | Time From | The exact date and time when the absence begins. Used to derive the start date and to calculate the number of working days. | Datetime |  | required |
| **_migration** | Migration | Raw JSON payload from the legacy system import, stored internally and not exposed through the public API | json |  |  |
| **dateTo** | Date To | The end date of the absence, derived automatically from the timeTo field. Not directly editable by the user. | Date |  |  |
| **absenceType** | Absence Type | The type of absence (e.g. vacation, sick leave, personal day). References the absence type code table. | Ref<absenceType> | 512 | required |
| **department** | Department | Department of the requester, populated automatically from the current user's profile at creation time | Ref<department> | 512 | calculated |




### Entity Rules

| Type                  | Rule Name         | Description            | Implemented In Class   |
|:----------------------|-------------------|------------------------|------------------------|
| init | Calculate Defaults | Populates division and department on the new request from the current user's profile stored in the transaction context when they were not explicitly provided on the input. Sets the requester to the currently logged-in user if no requester was explicitly provided on the input. | com.gratex.bl.gko.request.RequestItemInterface |
| init | Generate Id | Generates a unique entity code for the request by calling GkoUtils.generateEntityCode with the class type discriminator of the target entity (e.g. LE, BTR, DAR). The code is written to the entity map and serves as the human-readable identifier for the request. | com.gratex.bl.gko.request.RequestItemInterface |
| input | No Overlapping Absence Or Leave |                          On creation and while in the initial state, verifies that the absence period does not overlap another absence or leave of the same requester.                         The comparison is slot based (morning/afternoon per day), so a half-day absence only conflicts with a half-day request that occupies the same half of a day.                         Checks both absences and leaves (cross check ABS <-> LE). | com.gratex.bl.gko.request.AbsenceModel |
| input | Set Default Times |                         Sets default values for timeFrom and timeTo when they are not yet provided by the user.                         Defaults timeFrom to 08:30 of today, and timeTo to 17:30 of the same day as timeFrom. | com.gratex.bl.gko.request.AbsenceModel |
| input | Derive Dates And Working Days |                          Recalculates the derived date fields and working day count whenever timeFrom or timeTo changes.                         Extracts dateFrom and dateTo from the date parts of timeFrom and timeTo respectively,                         and computes workingDays. | com.gratex.bl.gko.request.AbsenceModel |
| input | Set Default Requester |                         Sets the requester to the currently logged-in user when a new request is created without an explicit requester. | com.gratex.bl.gko.request.RequestItemInterface |
| save | Copy Request Item | Keeps the denormalized RequestItem summary record in sync with the actual request. On creation (isNew), creates a new RequestItem with the request code, name, class type, current workflow state, and date/time fields. On update, patches the existing RequestItem identified by the request code with the latest name, workflow state, and date/time fields. The workflow is stored as a workflow object with the combined <workflowId>-<state> context code (resolved against AllEntitiesStates), workflowId and state matching the RequestItemModel workflow field. Date/time fields are resolved by the concrete model bean via RequestItemDates.resolveRequestItemDates. | com.gratex.bl.gko.request.RequestItemInterface |




## Workflow Model

**Database Table** : `enum.absence.state_workflow`

**Description** :

Workflow data

| Field                 | Name              | Description     | Data type | Length        | Flags         |
|:----------------------|-------------------|-----------------|-----------|---------------|---------------|
| **action** | Workflow action | Workflow action resolving | Ref<unknown> | 512 |  |
| **state** | Workflow state | Current workflow state | Ref<unknown> | 512 | required, calculated, resolve |
| **workflowId** | Workflow Id |  | String | 512 | required, calculated, framework |




## Comment Note Model

**Database Table** : `enum.absence.state_commentNote`

**Description** :

Free-text note attached to this project entity

| Field                 | Name              | Description     | Data type | Length        | Flags         |
|:----------------------|-------------------|-----------------|-----------|---------------|---------------|
| **attachments** | Attachments |  | Array<Object> |  |  |
| **text** | Text | Rich-text content of this note stored as a structured object (list of content blocks) | json |  |  |
| **type** | Type | Classification of this note (e.g. description, comment, solution) defining its purpose and visibility | Ref<noteType> | 512 | calculated |
| **parentId** | Parent Comment Id | Reference to the parent comment when this entry is a reply in a threaded discussion | objectId |  |  |




### commentNote Rules

| Type                  | Rule Name         | Description            | Implemented In Class   |
|:----------------------|-------------------|------------------------|------------------------|
| input | saveComment |  | com.gratex.bl.gko.CommentField |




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

---

<!-- Generated/modified by AI Kilo Code 7.4.22-gratex-016, used model gti-litellm/deepseek-v4-flash -->

*Generated/modified by AI Kilo Code 7.4.22-gratex-016, used model gti-litellm/deepseek-v4-flash*

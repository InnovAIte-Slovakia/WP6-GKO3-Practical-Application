# Employment

## Employment UML Model

![Employment Class Diagram](employment-class.svg)





## Employment Overview

**Base URL** : `brq/employment`

**Database Table** : `brq.employment`

### URL Permissions

Permissions required to call the REST endpoints of `brq/employment`. They are independent of the workflow action permissions.

| Operation | Tokens                | Roles                 |
|:----------|:----------------------|:----------------------|
| read | request#read | ALL_MEMBER |
| write | employment#write, pm#office, request#approve | FIN_DIRECTOR, SLS_ESCMEMBER, SBD_SECRETARY, SD_HEAD, SD_DIRECTOR, FIN_PEMGHEAD, SBD_HEAD, FIN_HRMGHEAD, FIN_HRMGMEMBER, FIN_PEMGMEMBER, SBD_DIRECTOR, SS_PMO, SLS_DIRECTOR, IC_DIRECTOR, IS_ITSG_HEAD, SD_BOARD, FIN_HEAD, SLS_HEAD, IC_HEAD |




## Employment Model

**Description** :

Interface providing migration-related metadata fields for tracking data imported from legacy systems

| Field                 | Name              | Description     | Data type | Length        | Flags         |
|:----------------------|-------------------|-----------------|-----------|---------------|---------------|
| **employmentPosition** | Employment Position | Job position or role that the new employee will hold | Ref<employmentPosition> | 512 | required |
| **code** | Entity Id | Unique entity identifier (primary key) | String | 512 | required, calculated, entityId |
| **employmentContract** | Employment Contract | Type of employment contract offered to the new employee (e.g. indefinite period, fixed-term) | Ref<employmentContract> | 512 | required |
| **isExternalRequester** | Is External Requester | Indicates whether the requester is an external user (derived from the access-level claim in the authentication token; read-only) | Boolean |  | calculated |
| **approvedBy** | Approved By | List of users who have already approved this request; calculated and updated as approvals are recorded | Array<String<Ref<gkoUserInfo>>> |  | calculated |
| **approvers** | Approvers | List of users authorized to approve this request; populated automatically based on the requester's division or department | Array<String<Ref<gkoUserInfo>>> |  |  |
| **teamLeader** | Team Leader | Username or name of the direct team leader to whom the new employee will report | Ref<gkoUserInfo> | 512 |  |
| **division** | Division | Division of the requester, populated automatically from the current user's profile at creation time | Ref<division> | 512 | calculated |
| **trialPeriod** | Trial Period | Duration of the probationary period agreed for this employment (e.g. 1 month, 3 months, 6 months) | Ref<trialPeriod> | 512 | required |
| **department** | Department | Department to which the new employee will be assigned | Ref<department> | 512 | required |
| **workingHours** | Working Hours | Working hours arrangement for the new employee (e.g. full-time, part-time) | Ref<workingHours> | 512 | required |
| **requester** | Requester | User who submitted the request; defaults to the currently logged-in user if not explicitly specified | Ref<gkoUserInfo> | 512 | calculated |
| **_migrationFiltered** | Migration Filtered | Filtered subset of the migration payload after processing, retaining only fields relevant to the target entity structure | json |  |  |
| **computerType** | Computer Type | Hardware configuration of the computer to be provisioned for the new employee | Ref<computerType> | 512 |  |
| **workflow** | Workflow | Workflow data | Object |  | calculated |
| **dateFrom** | Date From | Start date of the employment contract; the first working day of the new employee | Date |  | required |
| **commentNote** | Comment | Free-text note attached to this project entity | Object |  |  |
| **_migration** | Migration | Raw JSON payload from the legacy system import, stored internally and not exposed through the public API | json |  |  |
| **name** | Name | Full name of the new employee being onboarded | String | 512 | required |
| **dateTo** | Date To | End date of the employment contract; left empty for indefinite-period contracts | Date |  |  |




### Entity Rules

| Type                  | Rule Name         | Description            | Implemented In Class   |
|:----------------------|-------------------|------------------------|------------------------|
| init | Calculate Defaults | Populates division and department on the new request from the current user's profile stored in the transaction context when they were not explicitly provided on the input. Sets the requester to the currently logged-in user if no requester was explicitly provided on the input. | com.gratex.bl.gko.request.RequestItemInterface |
| init | Generate Id | Generates a unique entity code for the request by calling GkoUtils.generateEntityCode with the class type discriminator of the target entity (e.g. LE, BTR, DAR). The code is written to the entity map and serves as the human-readable identifier for the request. | com.gratex.bl.gko.request.RequestItemInterface |
| init | Current Requester | Sets the requester to the currently logged-in user; the field is read-only and cannot be supplied by the client | com.gratex.bl.gko.request.EmploymentModel |
| input | Validate Team Leader Role | Verifies that the user selected as team leader has the GTI_TEAMLEADER role assigned whenever the teamLeader field is provided | com.gratex.bl.gko.request.EmploymentModel |
| input | Resolve Division | Derives the division from the department whenever the department is provided on create or changed on update, so the stored division always matches the requested department | com.gratex.bl.gko.request.EmploymentModel |
| input | Set Default Requester |                         Sets the requester to the currently logged-in user when a new request is created without an explicit requester. | com.gratex.bl.gko.request.RequestItemInterface |
| save | Copy Request Item | Keeps the denormalized RequestItem summary record in sync with the actual request. On creation (isNew), creates a new RequestItem with the request code, name, class type, current workflow state, and date/time fields. On update, patches the existing RequestItem identified by the request code with the latest name, workflow state, and date/time fields. The workflow is stored as a workflow object with the combined <workflowId>-<state> context code (resolved against AllEntitiesStates), workflowId and state matching the RequestItemModel workflow field. Date/time fields are resolved by the concrete model bean via RequestItemDates.resolveRequestItemDates. | com.gratex.bl.gko.request.RequestItemInterface |




## Workflow Model

**Database Table** : `brq.employment_workflow`

**Description** :

Workflow data

| Field                 | Name              | Description     | Data type | Length        | Flags         |
|:----------------------|-------------------|-----------------|-----------|---------------|---------------|
| **action** | Workflow action | Workflow action resolving | Ref<unknown> | 512 |  |
| **state** | Workflow state | Current workflow state | Ref<unknown> | 512 | required, calculated, resolve |
| **workflowId** | Workflow Id |  | String | 512 | required, calculated, framework |




## Comment Note Model

**Database Table** : `brq.employment_commentNote`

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

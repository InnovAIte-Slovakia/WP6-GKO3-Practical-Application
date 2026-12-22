# Sla Chr State

## Sla Chr State UML Model

![Sla Chr State Class Diagram](slaChrState-class.svg)





## Sla Chr State Overview

**Base URL** : `enum/sla-chr-state`

**Database Table** : `enum.sla.chr.state`

### URL Permissions

Permissions required to call the REST endpoints of `enum/sla-chr-state`. They are independent of the workflow action permissions.

| Operation | Tokens                | Roles                 |
|:----------|:----------------------|:----------------------|
| read | sla#read | FIN_DIRECTOR, SD_HEAD, SBD_HEAD, FIN_PRJCONTROLLING, SBD_MEMBER, SD_MEMBER, DIRECTOR_BOARD, SLS_DOMEMBER, SLS_DIRECTOR, SBD_BOARD, SBD_BDGMEMBER, FIN_HEAD, SD_SDSMEMBER, FIN_PEMGDIRECTOR, EXT_MEMBER, FIN_PPCGDIRECTOR, ESB_SLA, IS_ITSGMEMBER, SBD_SECRETARY, SLS_DOHEAD, FIN_PPCGHEAD, SD_DIRECTOR, IC_MEMBER, SBD_BDGDIRECTOR, SLS_DODIRECTOR, IS_SLAMEMBER, IS_SLAHEAD, SBD_DIRECTOR, SLS_BOARD, SS_PMO, IC_DIRECTOR, IS_SLADIRECTOR, SBD_BDGHEAD, SLS_HEAD, IC_HEAD |




## Sla Chr State Model

**Description** :

Shared interface model for all task-based entities in the project management module. Captures task assignment roles (solver, approver, tester, analyst), priority, type, category, progress, tags, environment, and controlling cost allocation entries.

| Field                 | Name              | Description     | Data type | Length        | Flags         |
|:----------------------|-------------------|-----------------|-----------|---------------|---------------|
| **serviceType** | Service Type | Type of service this SLA item falls under. References the service type code table. | Ref<serviceType> | 512 |  |
| **proposalNote** | Proposal | The note content for this work item | Object |  |  |
| **freezeRejectionNote** | Freeze Request | The note content for this work item | Object |  |  |
| **appraisalNote** | Appraisal | The note content for this work item | Object |  |  |
| **dueDate** | Due Date | Planned due date by which the project entity should be completed | Date |  |  |
| **investmentAction** | Investment Action | Investment action this SLA item is associated with for financial tracking purposes. References the investment action code table. | Ref<investmentAction> | 512 |  |
| **unfreezeAcceptationNote** | UnFreeze Request | The note content for this work item | Object |  |  |
| **path** | Path | Ordered list of ancestor project items forming the full hierarchy path from the root project down to the direct parent. Calculated automatically when parentItem changes. | Array<Object> |  | calculated |
| **domainExpert** | Domain Expert | User with domain expertise assigned to provide functional guidance and review for this change request. Responsible approver for SDP/Appraisal task | Ref<gkoUserInfo> | 512 |  |
| **limit** | Limit | Reference to the SLA limit applicable to this item. References the limit code table. | Ref<limit> | 512 |  |
| **externalState** | External State | State of this SLA item as reported in an external system (e.g. customer's ticketing system), used for synchronisation purposes. Derived by the server from the workflow state and cannot be supplied by clients. | Ref<entitiesStates> | 512 | calculated |
| **cancelAcceptationNote** | Cancel Request | The note content for this work item | Object |  |  |
| **parentMilestone** | Parent Milestone |  | Ref<milestone> | 512 |  |
| **solver** | Solver | User responsible for implementing this SLA request; references the user info code table. Responsible approver for Impl task | Ref<gkoUserInfo> | 512 |  |
| **proposalPlannedDate** | Proposal Planned Date | Planned date and time by which the proposal for this SLA item is to be submitted to the customer. | Datetime |  |  |
| **timeDemand** | Time Demand | Estimated or actual time demand for this SLA item (legacy SlaRequest.timeDemand was a Duration). | Duration |  |  |
| **priceExcludingVat** | Price Excluding Vat | Agreed price for this SLA item excluding VAT, expressed in the project's currency. | currency |  |  |
| **parentProject** | Parent Project |  | Ref<project> | 512 | calculated |
| **workflow** | Workflow | Workflow data | Object |  | calculated |
| **freezeRequestNote** | Freeze Request | The note content for this work item | Object |  |  |
| **work** | Work | Work summary for this project item, including total hours and per-role split. Calculated automatically and propagated to ancestor items in the hierarchy. | Object |  | calculated |
| **serviceAcceptationNote** | Service Acceptation | The note content for this work item | Object |  |  |
| **projectTags** | Project Tags | Tags classifying the task. Accepts existing project tag codes or free text; free text is normalized to a lower-case code without spaces and diacritics, prefixed with the parent project code and resolved to a project tag. | Array<String<Ref<projectTag>>> |  |  |
| **customerSlaId** | Customer Sla Id | External SLA identifier assigned by the customer for cross-referencing with the customer's own tracking system. | String | 512 |  |
| **buildNumberForDelivery** | Build Number For Delivery | Build number in which the solution for this SLA item is packaged for delivery to the customer. | String | 512 |  |
| **proposalPlannedAcceptationDate** | Proposal Planned Acceptation Date | Planned date and time by which the customer is expected to accept the proposal for this SLA item. | Datetime |  |  |
| **transitionLogs** | Transition Logs | Log of workflow state transitions for this SLA item, recording when and how the item moved between states. Managed by the server: entries are appended by workflow transition rules and cannot be supplied by clients. | Array<Object> |  | calculated |
| **transitionLogCorrection** | Transition Log Correction |  | Array<Object> |  |  |
| **unfreezeRequestNote** | UnFreeze Request | The note content for this work item | Object |  |  |
| **commentNote** | Comment | Free-text note attached to this project entity | Object |  |  |
| **businessPriority** | Business Priority | Customer priority of this SLA item as assessed by the SLA office. References the project priority code table. | Ref<businessPriority> | 512 |  |
| **billingDate** | Billing Date | Date on which this SLA item is to be billed to the customer. | Date |  |  |
| **controllingItems** | Controlling Items | List of controlling (cost allocation) entries associated with this task, used for financial reporting. | Array<Object> |  |  |
| **revisedName** | Revised Name | Translated name provided by customer to real meaning | String | 512 |  |
| **cancelRejectionNote** | Cancel Request | The note content for this work item | Object |  |  |
| **freezeAcceptationNote** | Freeze Request | The note content for this work item | Object |  |  |
| **name** | Name | The display name of the project item (e.g. project, task, bug, milestone). Required for all item types. | String | 512 | required, resolve |
| **parentItem** | Parent Item | Reference to the parent project item in the hierarchy. Not persisted directly — used to compute the path. References the project item repository. | String | 512 | required |
| **_migration** | Migration | Raw JSON payload from the legacy system import, stored internally and not exposed through the public API | json |  |  |
| **unfreezeRejectionNote** | UnFreeze Request | The note content for this work item | Object |  |  |
| **revisedDescriptionNote** | Revised Description | The note content for this work item | Object |  |  |
| **supplementationNote** | Supplementation | The note content for this work item | Object |  |  |
| **billingData** | Billing Data | List of billing data records associated with this SLA item, used for invoicing and financial reporting. | Array<Object> |  |  |
| **startDate** | Start Date | Planned start date of the project entity | Date |  |  |
| **lob** | Lob | Line of business this task is associated with. References the project line-of-business code table. | Ref<projectLob> | 512 |  |
| **rejectionNote** | Rejection | The note content for this work item | Object |  |  |
| **supervisor** | Supervisor | User assigned as supervisor for this SLA item. References the user info code table. | Ref<slaUserInfo> | 512 |  |
| **freezeProcessEnterState** | Freeze Process Enter State | Internal field capturing the workflow state at which the freeze process was initiated. Derived automatically, not directly editable. | String | 512 | calculated |
| **code** | Entity Id | Unique entity identifier (primary key) | String | 512 | required, calculated, entityId |
| **customerInternalSlaId** | Customer Internal Sla Id | Internal SLA identifier used by the sla-bridge integration app. Only non empty Ids are synchronized. | String | 512 |  |
| **serviceRejectionNote** | Service Rejection | The note content for this work item | Object |  |  |
| **solutionNote** | Solution | The note content for this communication event | Object |  |  |
| **environmentDeployment** | Environment Deployment | The current environment where the item is deployed (e.g. DEV, TEST, PROD). References the project environment code table. | Ref<projectEnvironment> | 512 |  |
| **activeCompany** | Active Company |  | Ref<company> | 512 | calculated |
| **limitItems** | Limit Items | List of limit tracking entries for this SLA item, recording consumption against the applicable SLA limits. | Array<Object> |  |  |
| **descriptionNote** | Description | The note content for this communication event | Object |  |  |
| **customerPriority** | Customer Priority | Priority of the task as reported by the customer. References the project priority code table. | Ref<projectPriority> | 512 |  |
| **subRequesterCompany** | Sub Requester Company | Sub-requester company on whose behalf this SLA item was submitted. References the company code table. | Ref<company> | 512 |  |
| **acceptationProtocolSigned** | Acceptation Protocol Signed | Date on which the acceptance protocol for this SLA item was signed by the customer. | Date |  |  |
| **projectPart** | Project Part |  | Ref<projectParts> | 512 |  |
| **salesReturnNote** | Proposal Return | The note content for this work item | Object |  |  |
| **nextStepDate** | Next Step Date | Planned date and time for the next action or follow-up step on this SLA item. | Datetime |  |  |
| **priceIncludingVat** | Price Including Vat | Agreed price for this SLA item including VAT, expressed in the project's currency. | currency |  |  |
| **resolutionTime** | Resolution Time | Total time taken or allowed to resolve this SLA item, used for SLA compliance tracking. | Duration |  |  |
| **submitterCompany** | Submitter Company | Company that submitted this SLA item (the requesting organisation). References the company code table. | Ref<company> | 512 |  |
| **cancelRequestNote** | Cancel Request | The note content for this work item | Object |  |  |
| **proposalReturnNote** | Proposal Return | The note content for this work item | Object |  |  |
| **_migrationFiltered** | Migration Filtered | Filtered subset of the migration payload after processing, retaining only fields relevant to the target entity structure | json |  |  |
| **taskPriority** | Task Priority | Internal priority of the task as defined by the project team. References the project priority code table. | Ref<taskPriority> | 512 | calculated |
| **solutionDuration** | Solution Duration | Estimated or actual duration required to deliver the solution for this SLA item. | Duration |  |  |
| **_migrationSla** | Migration SLA | Raw JSON payload from the legacy SLA system import, stored internally and not exposed through the public API | json |  |  |
| **cooperationNote** | Cooperation | The note content for this work item | Object |  |  |
| **environment** | Environment | The related environment for this task (e.g. DEV, TEST, PROD), if it make sense. References the project environment code table.                                      For bug it can be reported environment, for support tasks it can be the target environment | Ref<projectEnvironment> | 512 |  |
| **sdpVersion** | Sdp Version | Version number of the Software Delivery Plan (SDP) associated with this SLA item. | Int |  | calculated |
| **servicePlannedDate** | Service Planned Date | Planned date and time by which the service or solution for this SLA item is to be delivered. | Datetime |  |  |
| **cancelProcessEnterState** | Cancel Process Enter State | Internal field capturing the workflow state at which the cancellation process was initiated. Derived automatically, not directly editable. | String | 512 | calculated |
| **build** | Build | Build version or identifier associated with this SLA item, indicating the software build in which the issue or change is delivered. | String | 512 |  |
| **parentSlaRequest** | Parent Sla Request |  | Ref<projectItem> | 512 | calculated |
| **ranking** | Ranking | Secondary ordering value used to rank tasks within the same priority level. Lower values indicate higher importance. | Int |  |  |
| **reopenCount** | Reopen Count | Number of times this task has been reopened after being closed. Calculated automatically by the system. | Int |  | calculated |
| **acceptationNote** | Acceptation | The note content for this work item | Object |  |  |




### Entity Rules

| Type                  | Rule Name         | Description            | Implemented In Class   |
|:----------------------|-------------------|------------------------|------------------------|
| init | generateId | Generates a unique entity code for the project item on creation. Validates that non-project items (classType != 'PRJ') have a parentItem assigned. Sets the 'code' field using GkoUtils.generateEntityCode. | com.gratex.bl.gko.ProjectItemInterface |
| init | copyProjectItem | Synchronises the project item data to the shared project item service after each save. On creation, calls projectItemService.create with the item's code, name, text, dates, classType, and workflow state. On update, calls projectItemService.update with the changed name, text, dates, and workflow state. | com.gratex.bl.gko.ProjectItemInterface |
| init | Copy SLA Item | Synchronises the SLA item data to the shared SlaItemModel after each save. On creation, calls slaItemService.create with the item code, name, class type and all common SLA attributes exposed by SlaItemModel. | com.gratex.bl.gko.SlaItemInterface |
| input | updatePath |  | com.gratex.bl.gko.ProjectItemInterface |
| input | validateDateRange | Validates that date fields are within reasonable range (not too far in future or past) | com.gratex.bl.gko.ProjectEntityInterface |
| input | validateDueDateAfterStartDate | Validates that dueDate is not before startDate | com.gratex.bl.gko.ProjectEntityInterface |
| input | refreshTaskPriority |  | com.gratex.bl.gko.SlaItemInterface |
| read | readAllHistoryCommunicationField |  | com.gratex.bl.gko.ProjectEntityInterface |
| save | slaBridgeEvent |  | com.gratex.bl.gko.TaskItemInterface |
| save | Resolve Project Tags | Takes the projectTags values sent by the UI, which may be existing project tag codes or free text. Free text is converted to a lower-case code without spaces and diacritics and prefixed with the task's parent project code. If that code already exists in the project tag dictionary it is reused; otherwise a new project tag is created on the task's parent project. The value in projectTags is always replaced with the resolved tag code. | com.gratex.bl.gko.ProjectTagsField |
| save | calculateActiveCompany |  | com.gratex.bl.gko.SlaItemInterface |
| save | copyProjectItem | Synchronises the project item data to the shared project item service after each save. On creation, calls projectItemService.create with the item's code, name, text, dates, classType, and workflow state. On update, calls projectItemService.update with the changed name, text, dates, and workflow state. | com.gratex.bl.gko.ProjectItemInterface |
| save | Copy SLA Item | Synchronises the SLA item data to the shared SlaItemModel after each save. On update, calls slaItemService.update with the latest common SLA attributes exposed by SlaItemModel. | com.gratex.bl.gko.SlaItemInterface |
| save | Calculate Prices | Calculates the SLA item price from the applicable limit price or, when the limit has no price, from the project price. The price is derived from timeDemand at a rate of 8 working hours per day and rounded to two decimals. priceIncludingVat is calculated using the VAT rate configured on the parent project. An explicitly supplied priceExcludingVat is respected and only the VAT part is recalculated. Migrated legacy behaviour from the slaRequestSk event script. | com.gratex.bl.gko.SlaLimitInterface |
| save | Add First Limit Item | Creates the initial limit consumption entry when the SLA item has a limit and a time demand but no limit items yet. The proposalAccepted date is taken from the transition where the item entered proposalAccepted or serviceAccepted (the legacy stateDates map no longer exists). Migrated legacy behaviour from SlaRequestSk.beforeSave. | com.gratex.bl.gko.SlaLimitInterface |
| save | Deduplicate Transition Logs | Normalizes the server-managed transitionLogs collection. Older entities (and updates sent by clients before transitionLogs became calculated) can contain identical duplicated entries; they are collapsed here so the collection keeps only the real transitions. | com.gratex.bl.gko.SlaItemInterface |




## Proposal Note Model

**Database Table** : `enum.sla.chr.state_proposalNote`

**Description** :

The note content for this work item

| Field                 | Name              | Description     | Data type | Length        | Flags         |
|:----------------------|-------------------|-----------------|-----------|---------------|---------------|
| **attachments** | Attachments |  | Array<Object> |  |  |
| **text** | Text | Rich-text content of this note stored as a structured object (list of content blocks) | json |  |  |
| **type** | Type | Classification of this note (e.g. description, comment, solution) defining its purpose and visibility | Ref<noteType> | 512 | calculated |
| **parentId** | Parent Feed Item | Code of the feed item (communication or work item) this entry replies to; used for threaded replies | Ref<unknown> | 512 |  |




### proposalNote Rules

| Type                  | Rule Name         | Description            | Implemented In Class   |
|:----------------------|-------------------|------------------------|------------------------|
| input | saveCommunicationField |  | com.gratex.bl.gko.CommunicationField |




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




## Freeze Rejection Note Model

**Database Table** : `enum.sla.chr.state_freezeRejectionNote`

**Description** :

The note content for this work item

| Field                 | Name              | Description     | Data type | Length        | Flags         |
|:----------------------|-------------------|-----------------|-----------|---------------|---------------|
| **attachments** | Attachments |  | Array<Object> |  |  |
| **text** | Text | Rich-text content of this note stored as a structured object (list of content blocks) | json |  |  |
| **type** | Type | Classification of this note (e.g. description, comment, solution) defining its purpose and visibility | Ref<noteType> | 512 | calculated |
| **parentId** | Parent Feed Item | Code of the feed item (communication or work item) this entry replies to; used for threaded replies | Ref<unknown> | 512 |  |




### freezeRejectionNote Rules

| Type                  | Rule Name         | Description            | Implemented In Class   |
|:----------------------|-------------------|------------------------|------------------------|
| input | saveCommunicationField |  | com.gratex.bl.gko.CommunicationField |




## Appraisal Note Model

**Database Table** : `enum.sla.chr.state_appraisalNote`

**Description** :

The note content for this work item

| Field                 | Name              | Description     | Data type | Length        | Flags         |
|:----------------------|-------------------|-----------------|-----------|---------------|---------------|
| **attachments** | Attachments |  | Array<Object> |  |  |
| **text** | Text | Rich-text content of this note stored as a structured object (list of content blocks) | json |  |  |
| **type** | Type | Classification of this note (e.g. description, comment, solution) defining its purpose and visibility | Ref<noteType> | 512 | calculated |
| **parentId** | Parent Feed Item | Code of the feed item (communication or work item) this entry replies to; used for threaded replies | Ref<unknown> | 512 |  |




### appraisalNote Rules

| Type                  | Rule Name         | Description            | Implemented In Class   |
|:----------------------|-------------------|------------------------|------------------------|
| input | saveCommunicationField |  | com.gratex.bl.gko.CommunicationField |




## Unfreeze Acceptation Note Model

**Database Table** : `enum.sla.chr.state_unfreezeAcceptationNote`

**Description** :

The note content for this work item

| Field                 | Name              | Description     | Data type | Length        | Flags         |
|:----------------------|-------------------|-----------------|-----------|---------------|---------------|
| **attachments** | Attachments |  | Array<Object> |  |  |
| **text** | Text | Rich-text content of this note stored as a structured object (list of content blocks) | json |  |  |
| **type** | Type | Classification of this note (e.g. description, comment, solution) defining its purpose and visibility | Ref<noteType> | 512 | calculated |
| **parentId** | Parent Feed Item | Code of the feed item (communication or work item) this entry replies to; used for threaded replies | Ref<unknown> | 512 |  |




### unfreezeAcceptationNote Rules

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




## Cancel Acceptation Note Model

**Database Table** : `enum.sla.chr.state_cancelAcceptationNote`

**Description** :

The note content for this work item

| Field                 | Name              | Description     | Data type | Length        | Flags         |
|:----------------------|-------------------|-----------------|-----------|---------------|---------------|
| **attachments** | Attachments |  | Array<Object> |  |  |
| **text** | Text | Rich-text content of this note stored as a structured object (list of content blocks) | json |  |  |
| **type** | Type | Classification of this note (e.g. description, comment, solution) defining its purpose and visibility | Ref<noteType> | 512 | calculated |
| **parentId** | Parent Feed Item | Code of the feed item (communication or work item) this entry replies to; used for threaded replies | Ref<unknown> | 512 |  |




### cancelAcceptationNote Rules

| Type                  | Rule Name         | Description            | Implemented In Class   |
|:----------------------|-------------------|------------------------|------------------------|
| input | saveCommunicationField |  | com.gratex.bl.gko.CommunicationField |




## Workflow Model

**Database Table** : `enum.sla.chr.state_workflow`

**Description** :

Workflow data

| Field                 | Name              | Description     | Data type | Length        | Flags         |
|:----------------------|-------------------|-----------------|-----------|---------------|---------------|
| **action** | Workflow action | Workflow action resolving | Ref<unknown> | 512 |  |
| **state** | Workflow state | Current workflow state | Ref<unknown> | 512 | required, calculated, resolve |
| **workflowId** | Workflow Id |  | String | 512 | required, calculated, framework |




## Freeze Request Note Model

**Database Table** : `enum.sla.chr.state_freezeRequestNote`

**Description** :

The note content for this work item

| Field                 | Name              | Description     | Data type | Length        | Flags         |
|:----------------------|-------------------|-----------------|-----------|---------------|---------------|
| **attachments** | Attachments |  | Array<Object> |  |  |
| **text** | Text | Rich-text content of this note stored as a structured object (list of content blocks) | json |  |  |
| **type** | Type | Classification of this note (e.g. description, comment, solution) defining its purpose and visibility | Ref<noteType> | 512 | calculated |
| **parentId** | Parent Feed Item | Code of the feed item (communication or work item) this entry replies to; used for threaded replies | Ref<unknown> | 512 |  |




### freezeRequestNote Rules

| Type                  | Rule Name         | Description            | Implemented In Class   |
|:----------------------|-------------------|------------------------|------------------------|
| input | saveCommunicationField |  | com.gratex.bl.gko.CommunicationField |




## Work Model

**Database Table** : `enum.sla.chr.state_work`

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




## Service Acceptation Note Model

**Database Table** : `enum.sla.chr.state_serviceAcceptationNote`

**Description** :

The note content for this work item

| Field                 | Name              | Description     | Data type | Length        | Flags         |
|:----------------------|-------------------|-----------------|-----------|---------------|---------------|
| **attachments** | Attachments |  | Array<Object> |  |  |
| **text** | Text | Rich-text content of this note stored as a structured object (list of content blocks) | json |  |  |
| **type** | Type | Classification of this note (e.g. description, comment, solution) defining its purpose and visibility | Ref<noteType> | 512 | calculated |
| **parentId** | Parent Feed Item | Code of the feed item (communication or work item) this entry replies to; used for threaded replies | Ref<unknown> | 512 |  |




### serviceAcceptationNote Rules

| Type                  | Rule Name         | Description            | Implemented In Class   |
|:----------------------|-------------------|------------------------|------------------------|
| input | saveCommunicationField |  | com.gratex.bl.gko.CommunicationField |




## Transition Log Model

**Database Table** : `gratex.pm.slaChr.transitionLog`

**Description** :

Records a single workflow state transition on an SLA item, capturing the action taken, old and new states (both internal and external), whether the SLA time limit was overstepped, and the next planned step date

| Field                 | Name              | Description     | Data type | Length        | Flags         |
|:----------------------|-------------------|-----------------|-----------|---------------|---------------|
| **overstepTime** | Overstep Time | Duration by which the SLA response time was exceeded, if applicable | String | 512 |  |
| **oldState** | Old State | The workflow state before this transition | String | 512 |  |
| **created** | Created | Date and time when this transition log entry was created | Datetime |  | calculated |
| **slaItemId** | SLA Item Id | Code of the SLA item to which this transition log entry belongs | String | 512 | calculated |
| **newStateExternal** | New State External | The external (customer-facing) state label after this transition | String | 512 |  |
| **public** | Is Public | Indicates whether this transition log entry is visible to the customer | Boolean |  |  |
| **createdBy** | Created By | User code that performed the transition | String | 512 | calculated |
| **overstep** | Is Overstep | Indicates whether this transition exceeded the SLA response time limit | Boolean |  |  |
| **action** | Action | The workflow action that triggered this state transition | String | 512 |  |
| **oldStateExternal** | Old State External | The external (customer-facing) state label before this transition | String | 512 |  |
| **nextStepDate** | Next Step Date | Planned date and time for the next expected action following this transition | Datetime |  |  |
| **id** | Id | Unique identifier of this transition log entry | objectId |  | generated |
| **newState** | New State | The workflow state after this transition | String | 512 |  |




## Transition Log Correction Model

**Database Table** : `enum.sla.chr.state_transitionLogCorrection`

**Description** :



| Field                 | Name              | Description     | Data type | Length        | Flags         |
|:----------------------|-------------------|-----------------|-----------|---------------|---------------|
| **overstepTime** | Overstep Time | Corrected business duration by which the SLA deadline was exceeded or missed by | String | 512 |  |
| **overstep** | Is Overstep | Corrected flag indicating whether the SLA deadline was already exceeded | Boolean |  |  |
| **nextStepDate** | Next Step Date | Corrected next step date that was valid before the transition | Datetime |  |  |
| **id** | Log Id | Identifier of the existing transition log entry to correct | objectId |  | required |




### transitionLogCorrection Rules

| Type                  | Rule Name         | Description            | Implemented In Class   |
|:----------------------|-------------------|------------------------|------------------------|
| input | Apply Transition Log Correction | Applies the correction to the matching existing transition log entry and rejects unknown ids | com.gratex.bl.gko.TransitionLogField |




## Unfreeze Request Note Model

**Database Table** : `enum.sla.chr.state_unfreezeRequestNote`

**Description** :

The note content for this work item

| Field                 | Name              | Description     | Data type | Length        | Flags         |
|:----------------------|-------------------|-----------------|-----------|---------------|---------------|
| **attachments** | Attachments |  | Array<Object> |  |  |
| **text** | Text | Rich-text content of this note stored as a structured object (list of content blocks) | json |  |  |
| **type** | Type | Classification of this note (e.g. description, comment, solution) defining its purpose and visibility | Ref<noteType> | 512 | calculated |
| **parentId** | Parent Feed Item | Code of the feed item (communication or work item) this entry replies to; used for threaded replies | Ref<unknown> | 512 |  |




### unfreezeRequestNote Rules

| Type                  | Rule Name         | Description            | Implemented In Class   |
|:----------------------|-------------------|------------------------|------------------------|
| input | saveCommunicationField |  | com.gratex.bl.gko.CommunicationField |




## Comment Note Model

**Database Table** : `enum.sla.chr.state_commentNote`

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

**Database Table** : `enum.sla.chr.state_controllingItems`

**Description** :



| Field                 | Name              | Description     | Data type | Length        | Flags         |
|:----------------------|-------------------|-----------------|-----------|---------------|---------------|
| **projectTag** | Project Tag | Project tag associated with this controlling entry. References the project tag code table. | Ref<projectTag> | 512 |  |
| **project** | Project | Controlling project this entry is allocated to. References the controlling project code table. | Ref<controllingProject> | 512 |  |
| **weight** | Weight | Relative weight of this controlling entry used for cost distribution calculations. | Int |  |  |
| **category** | Category | Controlling category assigned to this cost allocation entry. References the controlling category code table. | Ref<controllingCategory> | 512 |  |




## Cancel Rejection Note Model

**Database Table** : `enum.sla.chr.state_cancelRejectionNote`

**Description** :

The note content for this work item

| Field                 | Name              | Description     | Data type | Length        | Flags         |
|:----------------------|-------------------|-----------------|-----------|---------------|---------------|
| **attachments** | Attachments |  | Array<Object> |  |  |
| **text** | Text | Rich-text content of this note stored as a structured object (list of content blocks) | json |  |  |
| **type** | Type | Classification of this note (e.g. description, comment, solution) defining its purpose and visibility | Ref<noteType> | 512 | calculated |
| **parentId** | Parent Feed Item | Code of the feed item (communication or work item) this entry replies to; used for threaded replies | Ref<unknown> | 512 |  |




### cancelRejectionNote Rules

| Type                  | Rule Name         | Description            | Implemented In Class   |
|:----------------------|-------------------|------------------------|------------------------|
| input | saveCommunicationField |  | com.gratex.bl.gko.CommunicationField |




## Freeze Acceptation Note Model

**Database Table** : `enum.sla.chr.state_freezeAcceptationNote`

**Description** :

The note content for this work item

| Field                 | Name              | Description     | Data type | Length        | Flags         |
|:----------------------|-------------------|-----------------|-----------|---------------|---------------|
| **attachments** | Attachments |  | Array<Object> |  |  |
| **text** | Text | Rich-text content of this note stored as a structured object (list of content blocks) | json |  |  |
| **type** | Type | Classification of this note (e.g. description, comment, solution) defining its purpose and visibility | Ref<noteType> | 512 | calculated |
| **parentId** | Parent Feed Item | Code of the feed item (communication or work item) this entry replies to; used for threaded replies | Ref<unknown> | 512 |  |




### freezeAcceptationNote Rules

| Type                  | Rule Name         | Description            | Implemented In Class   |
|:----------------------|-------------------|------------------------|------------------------|
| input | saveCommunicationField |  | com.gratex.bl.gko.CommunicationField |




## Unfreeze Rejection Note Model

**Database Table** : `enum.sla.chr.state_unfreezeRejectionNote`

**Description** :

The note content for this work item

| Field                 | Name              | Description     | Data type | Length        | Flags         |
|:----------------------|-------------------|-----------------|-----------|---------------|---------------|
| **attachments** | Attachments |  | Array<Object> |  |  |
| **text** | Text | Rich-text content of this note stored as a structured object (list of content blocks) | json |  |  |
| **type** | Type | Classification of this note (e.g. description, comment, solution) defining its purpose and visibility | Ref<noteType> | 512 | calculated |
| **parentId** | Parent Feed Item | Code of the feed item (communication or work item) this entry replies to; used for threaded replies | Ref<unknown> | 512 |  |




### unfreezeRejectionNote Rules

| Type                  | Rule Name         | Description            | Implemented In Class   |
|:----------------------|-------------------|------------------------|------------------------|
| input | saveCommunicationField |  | com.gratex.bl.gko.CommunicationField |




## Revised Description Note Model

**Database Table** : `enum.sla.chr.state_revisedDescriptionNote`

**Description** :

The note content for this work item

| Field                 | Name              | Description     | Data type | Length        | Flags         |
|:----------------------|-------------------|-----------------|-----------|---------------|---------------|
| **attachments** | Attachments |  | Array<Object> |  |  |
| **text** | Text | Rich-text content of this note stored as a structured object (list of content blocks) | json |  |  |
| **type** | Type | Classification of this note (e.g. description, comment, solution) defining its purpose and visibility | Ref<noteType> | 512 | calculated |
| **parentId** | Parent Feed Item | Code of the feed item (communication or work item) this entry replies to; used for threaded replies | Ref<unknown> | 512 |  |




### revisedDescriptionNote Rules

| Type                  | Rule Name         | Description            | Implemented In Class   |
|:----------------------|-------------------|------------------------|------------------------|
| input | saveHistoryCommunicationField |  | com.gratex.bl.gko.CommunicationField |




## Supplementation Note Model

**Database Table** : `enum.sla.chr.state_supplementationNote`

**Description** :

The note content for this work item

| Field                 | Name              | Description     | Data type | Length        | Flags         |
|:----------------------|-------------------|-----------------|-----------|---------------|---------------|
| **attachments** | Attachments |  | Array<Object> |  |  |
| **text** | Text | Rich-text content of this note stored as a structured object (list of content blocks) | json |  |  |
| **type** | Type | Classification of this note (e.g. description, comment, solution) defining its purpose and visibility | Ref<noteType> | 512 | calculated |
| **parentId** | Parent Feed Item | Code of the feed item (communication or work item) this entry replies to; used for threaded replies | Ref<unknown> | 512 |  |




### supplementationNote Rules

| Type                  | Rule Name         | Description            | Implemented In Class   |
|:----------------------|-------------------|------------------------|------------------------|
| input | saveCommunicationField |  | com.gratex.bl.gko.CommunicationField |




## Billing Data Model

**Database Table** : `enum.sla.chr.state_billingData`

**Description** :

Billing record associated with an SLA item, capturing invoice details, amounts, and billing period information

| Field                 | Name              | Description     | Data type | Length        | Flags         |
|:----------------------|-------------------|-----------------|-----------|---------------|---------------|
| **date** | Billing Date | Date on which this billing record is issued or the installment is due | Date |  |  |
| **priceIncludingVat** | Price Including VAT | Total billed amount for this installment including value-added tax, stored as a decimal monetary value | currency |  |  |
| **installmentPercent** | Installment Percent | Percentage of the total invoice amount covered by this billing installment | Int |  |  |




## Rejection Note Model

**Database Table** : `enum.sla.chr.state_rejectionNote`

**Description** :

The note content for this work item

| Field                 | Name              | Description     | Data type | Length        | Flags         |
|:----------------------|-------------------|-----------------|-----------|---------------|---------------|
| **attachments** | Attachments |  | Array<Object> |  |  |
| **text** | Text | Rich-text content of this note stored as a structured object (list of content blocks) | json |  |  |
| **type** | Type | Classification of this note (e.g. description, comment, solution) defining its purpose and visibility | Ref<noteType> | 512 | calculated |
| **parentId** | Parent Feed Item | Code of the feed item (communication or work item) this entry replies to; used for threaded replies | Ref<unknown> | 512 |  |




### rejectionNote Rules

| Type                  | Rule Name         | Description            | Implemented In Class   |
|:----------------------|-------------------|------------------------|------------------------|
| input | saveCommunicationField |  | com.gratex.bl.gko.CommunicationField |




## Service Rejection Note Model

**Database Table** : `enum.sla.chr.state_serviceRejectionNote`

**Description** :

The note content for this work item

| Field                 | Name              | Description     | Data type | Length        | Flags         |
|:----------------------|-------------------|-----------------|-----------|---------------|---------------|
| **attachments** | Attachments |  | Array<Object> |  |  |
| **text** | Text | Rich-text content of this note stored as a structured object (list of content blocks) | json |  |  |
| **type** | Type | Classification of this note (e.g. description, comment, solution) defining its purpose and visibility | Ref<noteType> | 512 | calculated |
| **parentId** | Parent Feed Item | Code of the feed item (communication or work item) this entry replies to; used for threaded replies | Ref<unknown> | 512 |  |




### serviceRejectionNote Rules

| Type                  | Rule Name         | Description            | Implemented In Class   |
|:----------------------|-------------------|------------------------|------------------------|
| input | saveCommunicationField |  | com.gratex.bl.gko.CommunicationField |




## Solution Note Model

**Database Table** : `enum.sla.chr.state_solutionNote`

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




## Limit Item Model

**Database Table** : `global.slaRequest.limitItem`

**Description** :



| Field                 | Name              | Description     | Data type | Length        | Flags         |
|:----------------------|-------------------|-----------------|-----------|---------------|---------------|
| **timeDemand** | Time Demand | The time or quantity demanded for this limit item, representing the amount consumed against the contracted SLA limit. | Duration |  |  |
| **limit** | Limit | Reference to the SLA contractual limit definition against which consumption is being tracked. References the limit code table. | Ref<limit> | 512 |  |
| **slaItemId** | Sla Item Id | Code of the SLA item to which this limit consumption entry belongs. | String | 512 | calculated |
| **id** | Id | System-generated unique identifier of the limit consumption entry. | objectId |  | required, generated |
| **proposalAccepted** | Proposal Accepted | Timestamp when the proposal associated with this limit consumption entry was accepted. | Datetime |  |  |




## Description Note Model

**Database Table** : `enum.sla.chr.state_descriptionNote`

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




## Sales Return Note Model

**Database Table** : `enum.sla.chr.state_salesReturnNote`

**Description** :

The note content for this work item

| Field                 | Name              | Description     | Data type | Length        | Flags         |
|:----------------------|-------------------|-----------------|-----------|---------------|---------------|
| **attachments** | Attachments |  | Array<Object> |  |  |
| **text** | Text | Rich-text content of this note stored as a structured object (list of content blocks) | json |  |  |
| **type** | Type | Classification of this note (e.g. description, comment, solution) defining its purpose and visibility | Ref<noteType> | 512 | calculated |
| **parentId** | Parent Feed Item | Code of the feed item (communication or work item) this entry replies to; used for threaded replies | Ref<unknown> | 512 |  |




### salesReturnNote Rules

| Type                  | Rule Name         | Description            | Implemented In Class   |
|:----------------------|-------------------|------------------------|------------------------|
| input | saveCommunicationField |  | com.gratex.bl.gko.CommunicationField |




## Cancel Request Note Model

**Database Table** : `enum.sla.chr.state_cancelRequestNote`

**Description** :

The note content for this work item

| Field                 | Name              | Description     | Data type | Length        | Flags         |
|:----------------------|-------------------|-----------------|-----------|---------------|---------------|
| **attachments** | Attachments |  | Array<Object> |  |  |
| **text** | Text | Rich-text content of this note stored as a structured object (list of content blocks) | json |  |  |
| **type** | Type | Classification of this note (e.g. description, comment, solution) defining its purpose and visibility | Ref<noteType> | 512 | calculated |
| **parentId** | Parent Feed Item | Code of the feed item (communication or work item) this entry replies to; used for threaded replies | Ref<unknown> | 512 |  |




### cancelRequestNote Rules

| Type                  | Rule Name         | Description            | Implemented In Class   |
|:----------------------|-------------------|------------------------|------------------------|
| input | saveCommunicationField |  | com.gratex.bl.gko.CommunicationField |




## Proposal Return Note Model

**Database Table** : `enum.sla.chr.state_proposalReturnNote`

**Description** :

The note content for this work item

| Field                 | Name              | Description     | Data type | Length        | Flags         |
|:----------------------|-------------------|-----------------|-----------|---------------|---------------|
| **attachments** | Attachments |  | Array<Object> |  |  |
| **text** | Text | Rich-text content of this note stored as a structured object (list of content blocks) | json |  |  |
| **type** | Type | Classification of this note (e.g. description, comment, solution) defining its purpose and visibility | Ref<noteType> | 512 | calculated |
| **parentId** | Parent Feed Item | Code of the feed item (communication or work item) this entry replies to; used for threaded replies | Ref<unknown> | 512 |  |




### proposalReturnNote Rules

| Type                  | Rule Name         | Description            | Implemented In Class   |
|:----------------------|-------------------|------------------------|------------------------|
| input | saveCommunicationField |  | com.gratex.bl.gko.CommunicationField |




## Cooperation Note Model

**Database Table** : `enum.sla.chr.state_cooperationNote`

**Description** :

The note content for this work item

| Field                 | Name              | Description     | Data type | Length        | Flags         |
|:----------------------|-------------------|-----------------|-----------|---------------|---------------|
| **attachments** | Attachments |  | Array<Object> |  |  |
| **text** | Text | Rich-text content of this note stored as a structured object (list of content blocks) | json |  |  |
| **type** | Type | Classification of this note (e.g. description, comment, solution) defining its purpose and visibility | Ref<noteType> | 512 | calculated |
| **parentId** | Parent Feed Item | Code of the feed item (communication or work item) this entry replies to; used for threaded replies | Ref<unknown> | 512 |  |




### cooperationNote Rules

| Type                  | Rule Name         | Description            | Implemented In Class   |
|:----------------------|-------------------|------------------------|------------------------|
| input | saveCommunicationField |  | com.gratex.bl.gko.CommunicationField |




## Acceptation Note Model

**Database Table** : `enum.sla.chr.state_acceptationNote`

**Description** :

The note content for this work item

| Field                 | Name              | Description     | Data type | Length        | Flags         |
|:----------------------|-------------------|-----------------|-----------|---------------|---------------|
| **attachments** | Attachments |  | Array<Object> |  |  |
| **text** | Text | Rich-text content of this note stored as a structured object (list of content blocks) | json |  |  |
| **type** | Type | Classification of this note (e.g. description, comment, solution) defining its purpose and visibility | Ref<noteType> | 512 | calculated |
| **parentId** | Parent Feed Item | Code of the feed item (communication or work item) this entry replies to; used for threaded replies | Ref<unknown> | 512 |  |




### acceptationNote Rules

| Type                  | Rule Name         | Description            | Implemented In Class   |
|:----------------------|-------------------|------------------------|------------------------|
| input | saveCommunicationField |  | com.gratex.bl.gko.CommunicationField |

---

<!-- Generated/modified by AI Kilo Code 7.4.22-gratex-016, used model gti-litellm/deepseek-v4-flash -->

*Generated/modified by AI Kilo Code 7.4.22-gratex-016, used model gti-litellm/deepseek-v4-flash*

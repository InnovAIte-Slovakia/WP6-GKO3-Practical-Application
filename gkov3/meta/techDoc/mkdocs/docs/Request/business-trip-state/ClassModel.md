# Business Trip State

## Business Trip State UML Model

![Business Trip State Class Diagram](businessTripState-class.svg)





## Business Trip State Overview

**Base URL** : `enum/business-trip-state`

**Database Table** : `enum.business.trip.state`

### URL Permissions

Permissions required to call the REST endpoints of `enum/business-trip-state`. They are independent of the workflow action permissions.

| Operation | Tokens                | Roles                 |
|:----------|:----------------------|:----------------------|
| read | request#read | ALL_MEMBER |




## Business Trip State Model

**Description** :

Interface providing migration-related metadata fields for tracking data imported from legacy systems

| Field                 | Name              | Description     | Data type | Length        | Flags         |
|:----------------------|-------------------|-----------------|-----------|---------------|---------------|
| **requesters** | Requesters | Users for whom a separate business trip request should be created; one of them is assigned to the original request | Array<String<Ref<gkoUserInfo>>> |  |  |
| **code** | Entity Id | Unique entity identifier (primary key) | String | 512 | required, calculated, entityId |
| **timeTo** | Time To | Exact return date and time of the business trip; must be later than timeFrom | Datetime |  | required |
| **businessTripGroup** | Business Trip Group | Identifier of the split group; set on every business trip request created together to the code of the original request. The original request references its own code and split copies reference the original code, so all members can be fetched by filtering on this field | String | 512 | calculated |
| **isExternalRequester** | Is External Requester | Indicates whether the requester is an external user (derived from the access-level claim in the authentication token; read-only) | Boolean |  | calculated |
| **approvedBy** | Approved By | List of users who have already approved this request; calculated and updated as approvals are recorded | Array<String<Ref<gkoUserInfo>>> |  | calculated |
| **businessTripCar** | Business Trip Car | Reference to the associated business trip car request created when the means of transport is a company car | Ref<businessTripCar> | 512 | calculated |
| **approvers** | Approvers | List of users authorized to approve this request; populated automatically based on the requester's division or department | Array<String<Ref<gkoUserInfo>>> |  |  |
| **dateFromReal** | Date From Real | Actual departure date and time as recorded after the trip is realized; required when the trip moves to the realized state | Datetime |  |  |
| **division** | Division | Division of the requester, populated automatically from the current user's profile at creation time | Ref<division> | 512 | calculated |
| **dateToReal** | Date To Real | Actual return date and time as recorded after the trip is realized; required when the trip moves to the realized state | Datetime |  |  |
| **department** | Department | Department of the requester, populated automatically from the current user's profile at creation time | Ref<department> | 512 | calculated |
| **requester** | Requester | User who submitted the request; defaults to the currently logged-in user if not explicitly specified | Ref<gkoUserInfo> | 512 |  |
| **_migrationFiltered** | Migration Filtered | Filtered subset of the migration payload after processing, retaining only fields relevant to the target entity structure | json |  |  |
| **businessTrip** | Business Trip | Reference to the original business trip request from which this record was split when multiple requesters were specified | Ref<businessTrip> | 512 | calculated |
| **workflow** | Workflow | Workflow data | Object |  | calculated |
| **dateFrom** | Date From | Start date of the business trip, derived automatically from the timeFrom field | Date |  | calculated |
| **customerName** | Customer Name | Name of the customer or partner being visited during the business trip | String | 512 |  |
| **commentNote** | Comment | Free-text note attached to this project entity | Object |  |  |
| **timeFrom** | Time From | Exact departure date and time of the business trip; must be earlier than timeTo | Datetime |  | required |
| **destinationCity** | Destination City | City or location that is the primary destination of the business trip | String | 512 | required |
| **foreignTrip** | Foreign Trip | Indicates whether the business trip destination is abroad, which may affect allowances and documentation requirements | Boolean |  |  |
| **_migration** | Migration | Raw JSON payload from the legacy system import, stored internally and not exposed through the public API | json |  |  |
| **dateTo** | Date To | End date of the business trip, derived automatically from the timeTo field | Date |  | calculated |
| **meansOfTransport** | Means Of Transport | Mode of transport used for the business trip (e.g. company car, plane, train, bus) | Ref<meansOfTransport> | 512 | required |




### Entity Rules

| Type                  | Rule Name         | Description            | Implemented In Class   |
|:----------------------|-------------------|------------------------|------------------------|
| init | Calculate Defaults | Populates division and department on the new request from the current user's profile stored in the transaction context when they were not explicitly provided on the input. Sets the requester to the currently logged-in user if no requester was explicitly provided on the input. | com.gratex.bl.gko.request.RequestItemInterface |
| init | Generate Id | Generates a unique entity code for the request by calling GkoUtils.generateEntityCode with the class type discriminator of the target entity (e.g. LE, BTR, DAR). The code is written to the entity map and serves as the human-readable identifier for the request. | com.gratex.bl.gko.request.RequestItemInterface |
| init | Validate And Derive Dates | Validates that timeFrom is strictly before timeTo; throws an IllegalArgumentException if the order is violated. When both times are provided, derives dateFrom and dateTo by extracting the date part of timeFrom and timeTo respectively. | jdk.proxy1. |
| input | Split Requesters | On creation only, creates the split business trip requests for the requesters. When requesters is empty, only the original business trip request for the requester is created. When requesters is filled, the original business trip request is assigned to one of them and a separate business trip request is created for every remaining requester. If the requester is present in requesters, the original request stays assigned to that requester; otherwise the first requester becomes the requester of the original request. The original request stores its own code in the businessTripGroup field and every split copy stores the original code, so the whole split group can be fetched by filtering on businessTripGroup. Clears the requesters field after splitting. | jdk.proxy1. |
| input | Set Default Requester |                         Sets the requester to the currently logged-in user when a new request is created without an explicit requester. | com.gratex.bl.gko.request.RequestItemInterface |
| save | Copy Request Item | Keeps the denormalized RequestItem summary record in sync with the actual request. On creation (isNew), creates a new RequestItem with the request code, name, class type, current workflow state, and date/time fields. On update, patches the existing RequestItem identified by the request code with the latest name, workflow state, and date/time fields. The workflow is stored as a workflow object with the combined <workflowId>-<state> context code (resolved against AllEntitiesStates), workflowId and state matching the RequestItemModel workflow field. Date/time fields are resolved by the concrete model bean via RequestItemDates.resolveRequestItemDates. | com.gratex.bl.gko.request.RequestItemInterface |




## Workflow Model

**Database Table** : `enum.business.trip.state_workflow`

**Description** :

Workflow data

| Field                 | Name              | Description     | Data type | Length        | Flags         |
|:----------------------|-------------------|-----------------|-----------|---------------|---------------|
| **action** | Workflow action | Workflow action resolving | Ref<unknown> | 512 |  |
| **state** | Workflow state | Current workflow state | Ref<unknown> | 512 | required, calculated, resolve |
| **workflowId** | Workflow Id |  | String | 512 | required, calculated, framework |




## Comment Note Model

**Database Table** : `enum.business.trip.state_commentNote`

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

# Communication

## Communication UML Model

![Communication Class Diagram](communication-class.svg)





## Communication Overview

**Base URL** : `pm/communication`

**Database Table** : `pm.communication`

### URL Permissions

Permissions required to call the REST endpoints of `pm/communication`. They are independent of the workflow action permissions.

| Operation | Tokens                | Roles                 |
|:----------|:----------------------|:----------------------|
| read | pm#read | ESB_SLA, SS_PMO, IS_SLADIRECTOR, FIN_PPCGHEAD, FIN_PRJCONTROLLING, ALL_MEMBER, IS_SLAMEMBER, IS_SLAHEAD |




## Communication Model

**Description** :

Shared interface model for all project hierarchy items (projects, tasks, bugs, milestones, etc.). Captures the item name, parent reference, full ancestor path, work hour allocations, and notes. Manages path recalculation and work hour propagation when the parent changes.

| Field                 | Name              | Description     | Data type | Length        | Flags         |
|:----------------------|-------------------|-----------------|-----------|---------------|---------------|
| **entityClassType** | Entity Class Type | Class type of the entity this communication belongs to (e.g. PRJ, TSK, BUG, SBUG, BRQ, AUD) | String | 512 | calculated |
| **note** | Note | The note content for this work item | Object |  |  |
| **code** | Entity Id | Unique entity identifier (primary key) | String | 512 | required, calculated, entityId |
| **parentProject** | Parent Project |  | Ref<project> | 512 | calculated |
| **customerUser** | Customer User | Identifier or name of the customer-side user involved in this communication event | String | 512 |  |
| **parentId** | Parent Feed Item | Code of the feed item (communication or work item) this entry replies to; used for threaded replies | Ref<unknown> | 512 |  |
| **path** | Path | Ordered list of ancestor project items forming the full hierarchy path from the root project down to the direct parent. Calculated automatically when parentItem changes. | Array<Object> |  | calculated |
| **parentSlaRequest** | Parent Sla Request |  | Ref<projectItem> | 512 | calculated |
| **parentItem** | Parent Item | Reference to the parent project item in the hierarchy. Not persisted directly — used to compute the path. References the project item repository. | Ref<projectItem> | 512 | required, calculated |
| **parentMilestone** | Parent Milestone |  | Ref<milestone> | 512 |  |




### Entity Rules

| Type                  | Rule Name         | Description            | Implemented In Class   |
|:----------------------|-------------------|------------------------|------------------------|
| init | generateId | Generates a unique entity code for the project item on creation. Validates that non-project items (classType != 'PRJ') have a parentItem assigned. Sets the 'code' field using GkoUtils.generateEntityCode. | com.gratex.bl.gko.ProjectItemInterface |
| init | copyProjectItem | Synchronises the project item data to the shared project item service after each save. On creation, calls projectItemService.create with the item's code, name, text, dates, classType, and workflow state. On update, calls projectItemService.update with the changed name, text, dates, and workflow state. | com.gratex.bl.gko.ProjectItemInterface |
| input | updatePath |  | com.gratex.bl.gko.ProjectItemInterface |
| input | validateParentId | Validates that parentId references an existing communication or work item from the same entity. Rejects comments and feed items that belong to a different entity. On update it also rejects self-replies and cycles in the reply thread. | com.gratex.bl.gko.CommunicationModel |
| save | copyProjectItem | Synchronises the project item data to the shared project item service after each save. On creation, calls projectItemService.create with the item's code, name, text, dates, classType, and workflow state. On update, calls projectItemService.update with the changed name, text, dates, and workflow state. | com.gratex.bl.gko.ProjectItemInterface |




## Note Model

**Database Table** : `pm.communication_note`

**Description** :

The note content for this work item

| Field                 | Name              | Description     | Data type | Length        | Flags         |
|:----------------------|-------------------|-----------------|-----------|---------------|---------------|
| **textSearch** | Text Search | Flattened plain-text version of the note content, maintained automatically for full-text search indexing | String | 4000 | calculated |
| **attachments** | Attachments |  | Array<Object> |  |  |
| **noteId** | Note Id | System-generated unique identifier for this note entry | objectId |  | generated |
| **text** | Text | Rich-text content of this note stored as a structured object (list of content blocks) | json |  |  |
| **type** | Type | Classification of this note (e.g. description, comment, solution) defining its purpose and visibility | Ref<noteType> | 512 | calculated |




### note Rules

| Type                  | Rule Name         | Description            | Implemented In Class   |
|:----------------------|-------------------|------------------------|------------------------|
| input | Compute Text Search | Extracts plain text from the 'text' JSON field into 'textSearch' for full-text search indexing. Runs whenever 'text' changes. | com.gratex.bl.gko.NoteInterface |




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

---

<!-- Generated/modified by AI Kilo Code 7.4.22-gratex-016, used model gti-litellm/deepseek-v4-flash -->

*Generated/modified by AI Kilo Code 7.4.22-gratex-016, used model gti-litellm/deepseek-v4-flash*

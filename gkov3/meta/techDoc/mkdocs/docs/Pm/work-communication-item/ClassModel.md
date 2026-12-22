# Work Communication Item

## Work Communication Item UML Model

![Work Communication Item Class Diagram](workCommunicationItem-class.svg)





## Work Communication Item Overview

**Base URL** : `pm/work-communication-item`

**Database Table** : `pm.work.communication.item`

### URL Permissions

Permissions required to call the REST endpoints of `pm/work-communication-item`. They are independent of the workflow action permissions.

| Operation | Tokens                | Roles                 |
|:----------|:----------------------|:----------------------|
| read | enums#read | SS_PMO, ALL_MEMBER |




## Work Communication Item Model

**Description** :



| Field                 | Name              | Description     | Data type | Length        | Flags         |
|:----------------------|-------------------|-----------------|-----------|---------------|---------------|
| **entityClassType** | Entity Class Type |  | String | 512 |  |
| **note** | Note | The note content for this work item | Object |  |  |
| **code** | Code |  | String | 512 | entityId |
| **parentProject** | Parent Project |  | String | 512 |  |
| **workDate** | Work Date |  | Date |  |  |
| **workHours** | Work Hours | Work duration logged in the underlying work item; null for comments and communications. | Duration |  |  |
| **entityId** | Entity Id |  | String | 512 |  |
| **user** | User |  | Ref<gkoUserInfo> | 512 |  |
| **classType** | Class Type |  | String | 512 |  |
| **parentId** | Parent Feed Item | Code of the feed item this entry replies to; null for root comments, root communications and root work items | String | 512 |  |




### Entity Rules

| Type                  | Rule Name         | Description            | Implemented In Class   |
|:----------------------|-------------------|------------------------|------------------------|
| read | addDefaultValues |  | com.gratex.bl.gko.WorkCommunicationItemModel |




## Note Model

**Database Table** : `pm.work.communication.item_note`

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

---

<!-- Generated/modified by AI Kilo Code 7.4.22-gratex-016, used model gti-litellm/deepseek-v4-flash -->

*Generated/modified by AI Kilo Code 7.4.22-gratex-016, used model gti-litellm/deepseek-v4-flash*

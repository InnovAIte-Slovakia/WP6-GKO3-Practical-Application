# Audit State

## Audit State UML Model

![Audit State Class Diagram](auditState-class.svg)





## Audit State Overview

**Base URL** : `enum/audit-state`

**Database Table** : `enum.audit.state`

### URL Permissions

Permissions required to call the REST endpoints of `enum/audit-state`. They are independent of the workflow action permissions.

| Operation | Tokens                | Roles                 |
|:----------|:----------------------|:----------------------|
| read | iso#read | ISO_TEAM |




## Audit State Model

**Description** :

Interface providing migration-related metadata fields for tracking data imported from legacy systems

| Field                 | Name              | Description     | Data type | Length        | Flags         |
|:----------------------|-------------------|-----------------|-----------|---------------|---------------|
| **leader** | Leader |  | Ref<gkoUserInfo> | 512 | required |
| **code** | Entity Id | Unique entity identifier (primary key) | String | 512 | required, calculated, entityId |
| **plannedEnd** | Planned End |  | Datetime |  | required |
| **auditType** | Audit Type |  | Ref<auditType> | 512 |  |
| **plannedStart** | Planned Start |  | Datetime |  | required |
| **descriptionNote** | Description | Free-text note attached to this project entity, previous values are archived as history | Object |  |  |
| **processOwners** | Process Owners |  | Array<String<Ref<gkoUserInfo>>> |  |  |
| **auditedStandards** | Audited Standards |  | Array<String<Ref<auditedStandards>>> |  |  |
| **auditors** | Auditors |  | String | 512 |  |
| **reportNote** | Report | The note content for this work item | Object |  |  |
| **certificateNote** | Certificate | The note content for this work item | Object |  |  |
| **_migrationFiltered** | Migration Filtered | Filtered subset of the migration payload after processing, retaining only fields relevant to the target entity structure | json |  |  |
| **workflow** | Workflow | Workflow data | Object |  | calculated |
| **team** | Team |  | Array<String<Ref<gkoUserInfo>>> |  |  |
| **scheduleNote** | Schedule | The note content for this work item | Object |  |  |
| **commentNote** | Comment | Free-text note attached to this project entity | Object |  |  |
| **_migration** | Migration | Raw JSON payload from the legacy system import, stored internally and not exposed through the public API | json |  |  |
| **name** | Name |  | String | 512 | resolve |




### Entity Rules

| Type                  | Rule Name         | Description            | Implemented In Class   |
|:----------------------|-------------------|------------------------|------------------------|
| init | generateId |  | com.gratex.bl.gko.iso.AuditModel |
| read | resolveFields |  | com.gratex.bl.gko.iso.IsoDocumentInterface |




## Description Note Model

**Database Table** : `enum.audit.state_descriptionNote`

**Description** :

Free-text note attached to this project entity, previous values are archived as history

| Field                 | Name              | Description     | Data type | Length        | Flags         |
|:----------------------|-------------------|-----------------|-----------|---------------|---------------|
| **attachments** | Attachments |  | Array<Object> |  |  |
| **text** | Text | Rich-text content of this note stored as a structured object (list of content blocks) | json |  |  |
| **type** | Type | Classification of this note (e.g. description, comment, solution) defining its purpose and visibility | Ref<noteType> | 512 | calculated |
| **parentId** | Parent Comment Id | Reference to the parent comment when this entry is a reply in a threaded discussion | objectId |  |  |




### descriptionNote Rules

| Type                  | Rule Name         | Description            | Implemented In Class   |
|:----------------------|-------------------|------------------------|------------------------|
| input | saveHistoryComment |  | com.gratex.bl.gko.CommentField |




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




## Report Note Model

**Database Table** : `enum.audit.state_reportNote`

**Description** :

The note content for this work item

| Field                 | Name              | Description     | Data type | Length        | Flags         |
|:----------------------|-------------------|-----------------|-----------|---------------|---------------|
| **attachments** | Attachments |  | Array<Object> |  |  |
| **text** | Text | Rich-text content of this note stored as a structured object (list of content blocks) | json |  |  |
| **type** | Type | Classification of this note (e.g. description, comment, solution) defining its purpose and visibility | Ref<noteType> | 512 | calculated |
| **parentId** | Parent Comment Id | Reference to the parent comment when this entry is a reply in a threaded discussion | objectId |  |  |




### reportNote Rules

| Type                  | Rule Name         | Description            | Implemented In Class   |
|:----------------------|-------------------|------------------------|------------------------|
| input | saveComment |  | com.gratex.bl.gko.CommentField |




## Certificate Note Model

**Database Table** : `enum.audit.state_certificateNote`

**Description** :

The note content for this work item

| Field                 | Name              | Description     | Data type | Length        | Flags         |
|:----------------------|-------------------|-----------------|-----------|---------------|---------------|
| **attachments** | Attachments |  | Array<Object> |  |  |
| **text** | Text | Rich-text content of this note stored as a structured object (list of content blocks) | json |  |  |
| **type** | Type | Classification of this note (e.g. description, comment, solution) defining its purpose and visibility | Ref<noteType> | 512 | calculated |
| **parentId** | Parent Comment Id | Reference to the parent comment when this entry is a reply in a threaded discussion | objectId |  |  |




### certificateNote Rules

| Type                  | Rule Name         | Description            | Implemented In Class   |
|:----------------------|-------------------|------------------------|------------------------|
| input | saveComment |  | com.gratex.bl.gko.CommentField |




## Workflow Model

**Database Table** : `enum.audit.state_workflow`

**Description** :

Workflow data

| Field                 | Name              | Description     | Data type | Length        | Flags         |
|:----------------------|-------------------|-----------------|-----------|---------------|---------------|
| **action** | Workflow action | Workflow action resolving | Ref<unknown> | 512 |  |
| **state** | Workflow state | Current workflow state | Ref<unknown> | 512 | required, calculated, resolve |
| **workflowId** | Workflow Id |  | String | 512 | required, calculated, framework |




## Schedule Note Model

**Database Table** : `enum.audit.state_scheduleNote`

**Description** :

The note content for this work item

| Field                 | Name              | Description     | Data type | Length        | Flags         |
|:----------------------|-------------------|-----------------|-----------|---------------|---------------|
| **attachments** | Attachments |  | Array<Object> |  |  |
| **text** | Text | Rich-text content of this note stored as a structured object (list of content blocks) | json |  |  |
| **type** | Type | Classification of this note (e.g. description, comment, solution) defining its purpose and visibility | Ref<noteType> | 512 | calculated |
| **parentId** | Parent Comment Id | Reference to the parent comment when this entry is a reply in a threaded discussion | objectId |  |  |




### scheduleNote Rules

| Type                  | Rule Name         | Description            | Implemented In Class   |
|:----------------------|-------------------|------------------------|------------------------|
| input | saveComment |  | com.gratex.bl.gko.CommentField |




## Comment Note Model

**Database Table** : `enum.audit.state_commentNote`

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

---

<!-- Generated/modified by AI Kilo Code 7.4.22-gratex-016, used model gti-litellm/deepseek-v4-flash -->

*Generated/modified by AI Kilo Code 7.4.22-gratex-016, used model gti-litellm/deepseek-v4-flash*

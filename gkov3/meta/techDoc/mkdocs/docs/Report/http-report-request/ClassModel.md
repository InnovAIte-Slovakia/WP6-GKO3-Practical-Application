# Http Report Request

## Http Report Request UML Model

![Http Report Request Class Diagram](httpReportRequest-class.svg)





## Http Report Request Overview

**Base URL** : `report/request`

**Database Table** : `report.request`

### URL Permissions

Permissions required to call the REST endpoints of `report/request`. They are independent of the workflow action permissions.

| Operation | Tokens                | Roles                 |
|:----------|:----------------------|:----------------------|
| read | report#read | — |
| delete | report#delete | — |
| create | report#create | — |




## Http Report Request Model

**Description** :

Report request executed asynchronously

| Field                 | Name              | Description     | Data type | Length        | Flags         |
|:----------------------|-------------------|-----------------|-----------|---------------|---------------|
| **server** | Server |  | String | 512 |  |
| **code** | Entity Id | Unique entity identifier (primary key) | String | 512 | required, calculated, entityId |
| **workflow** | Workflow | Workflow data | Object |  | calculated |
| **categorization** | Report categories | Report categories | Object |  | required |
| **reportRequestParameters** | Report parameters | Report parameter values | Object |  |  |
| **displayRequestParameters** | Display Report parameters | Report parameter display values | Object |  |  |
| **reportOutput** | Report output | Report output data stored in dms | Object |  |  |
| **dates** | Report request related dates | Report request related dates | Object |  |  |
| **requestName** | Report request name | Report request instance display name | String | 512 |  |
| **followUp** | Follow Up |  | Object |  |  |
| **progress** | Report progress | Report progress as number of rows processed | Long |  | calculated |




### Entity Rules

| Type                  | Rule Name         | Description            | Implemented In Class   |
|:----------------------|-------------------|------------------------|------------------------|
| init | initEntity |  | com.gratex.bl.httpreport.model.HttpReportRequest |
| read | reportProgress |  | com.gratex.bl.httpreport.model.HttpReportRequest |
| delete | cleanupFiles |  | com.gratex.bl.httpreport.model.HttpReportRequest |




## Workflow Model

**Database Table** : `report.request_workflow`

**Description** :

Workflow data

| Field                 | Name              | Description     | Data type | Length        | Flags         |
|:----------------------|-------------------|-----------------|-----------|---------------|---------------|
| **action** | Workflow action | Workflow action resolving | Ref<unknown> | 512 |  |
| **state** | Workflow state | Current workflow state | Ref<unknown> | 512 | required, calculated, resolve |
| **workflowId** | Workflow Id |  | String | 512 | required, calculated, framework |




## Categorization Model

**Database Table** : `report.request_categorization`

**Description** :

Report categories

| Field                 | Name              | Description     | Data type | Length        | Flags         |
|:----------------------|-------------------|-----------------|-----------|---------------|---------------|
| **report** | Report type | Report type | Ref<unknown> | 512 | required |
| **categories** | Categories |  | Array<String<Ref<httpReportCategory>>> |  |  |




## Report Output Model

**Database Table** : `report.request_reportOutput`

**Description** :

Report output data stored in dms

| Field                 | Name              | Description     | Data type | Length        | Flags         |
|:----------------------|-------------------|-----------------|-----------|---------------|---------------|
| **fileName** | Report filename | Filename of the generated report output | String | 512 | required |
| **dms** | Dms file | Dms file data | Object |  | required |




## Dms Model

**Database Table** : `report.request_reportOutput_dms`

**Description** :

Dms file data

| Field                 | Name              | Description     | Data type | Length        | Flags         |
|:----------------------|-------------------|-----------------|-----------|---------------|---------------|
| **dmsId** | Dms Id | Reference to DMS file storage | String | 512 | required, framework |
| **fileName** | File name | File name | String | 100 | required, calculated |
| **renameFileName** | Rename file name | Rename file name | String | 100 |  |
| **fileSize** | File size | File size | Long |  | calculated |
| **created** | Dms file created | Dms file creation data | Object |  | calculated |
| **thumbnailContentType** | Thumbnail content type | Thumbnail content type if thumbnail exists | String | 512 | calculated, framework |
| **contentType** | Content type | File content type | String | 512 | required, calculated, framework |
| **dmsUrl** | Dms url | Url where this dms file is accessible | String | 512 | required, calculated, framework |




### dms Rules

| Type                  | Rule Name         | Description            | Implemented In Class   |
|:----------------------|-------------------|------------------------|------------------------|
| input | extendFileInfo |  | com.gratex.bl.model.DmsFile |
| read | dmsUrl |  | com.gratex.bl.model.DmsFile |
| save | extendFileInfo |  | com.gratex.bl.model.DmsFile |




## Created Model

**Database Table** : `report.request_reportOutput_dms_created`

**Description** :

Dms file creation data

| Field                 | Name              | Description     | Data type | Length        | Flags         |
|:----------------------|-------------------|-----------------|-----------|---------------|---------------|
| **date** | Date created | Date time of the record creation | Datetime |  | required |
| **user** | User Id | User code who created the record | String | 512 |  |




## Dates Model

**Database Table** : `report.request_dates`

**Description** :

Report request related dates

| Field                 | Name              | Description     | Data type | Length        | Flags         |
|:----------------------|-------------------|-----------------|-----------|---------------|---------------|
| **processingStart** | Processing Start | Date and time when report processing by system has been started | Datetime |  |  |
| **processedOn** | Processed On | Transaction date and time when report was processed by system batch process | Datetime |  |  |
| **processingFinish** | Processing Finish | Date and time when report processing by system has been finished | Datetime |  |  |
| **processingDuration** | Processing Duration | Long containing processing duration in milliseconds | Duration |  |  |




## Follow Up Model

**Database Table** : `report.request_followUp`

**Description** :



| Field                 | Name              | Description     | Data type | Length        | Flags         |
|:----------------------|-------------------|-----------------|-----------|---------------|---------------|
| **reportRequestParameters** | Report Request Parameters |  | Object |  |  |
| **displayRequestParameters** | Display Report parameters | Report parameter display values | Object |  |  |

---

<!-- Generated/modified by AI Kilo Code 7.4.22-gratex-016, used model gti-litellm/deepseek-v4-flash -->

*Generated/modified by AI Kilo Code 7.4.22-gratex-016, used model gti-litellm/deepseek-v4-flash*

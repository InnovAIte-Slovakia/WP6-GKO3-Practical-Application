# Notification Profile Task

## Notification Profile Task UML Model

![Notification Profile Task Class Diagram](notificationProfileTask-class.svg)





## Notification Profile Task Overview

**Base URL** : `common/notification-profile-task`

**Database Table** : `common.notification.profile.task`

### URL Permissions

Permissions required to call the REST endpoints of `common/notification-profile-task`. They are independent of the workflow action permissions.

| Operation | Tokens                | Roles                 |
|:----------|:----------------------|:----------------------|
| read | allowAll | FIN_DIRECTOR, SLS_SPSPDIRECTOR, IS_MEMBER, SD_HEAD, FIN_PRJCONTROLLING, ALL_MEMBER, SD_MEMBER, SLS_DOMEMBER, SLS_SPSPHEAD, FIN_PPGMEMBER, SLS_DIRECTOR, IS_ITSG_HEAD, SBD_BOARD, FIN_MEMBER, SLS_SPSPMEMBER, SBD_MBGMEMBER, CUSTOMER, ADMIN, FIN_HEAD, FIN_PEMGDIRECTOR, IS_ITSGMEMBER, SLS_ESCHEAD, IS_ITSGDIRECTOR, SLS_DOHEAD, FIN_PPCGHEAD, FIN_PPCGMEMBER, SBD_BDGDIRECTOR, FIN_FAGDIRECTOR, FIN_PEMGMEMBER, IS_SLAMEMBER, GTI_GKO_ADMIN, FIN_PPGDIRECTOR, SLS_ESCDIRECTOR, IC_DIRECTOR, FIN_FAGHEAD, GTI_GKO_BATCH, IS_SLADIRECTOR, FIN_PPGHEAD, SLS_MEMBER, SLS_HEAD, IC_HEAD, PROJECT_SALES_ADMIN, FIN_HRMGDIRECTOR, MONITOR, SBD_HEAD, FIN_HRMGHEAD, GITLAB_ADMINS, FIN_FAGMEMBER, SBD_MEMBER, DIRECTOR_BOARD, IS_BOARD, SD_TEAMLEADER, GTI_TEAMLEADER, SD_ORADBA, SD_BOARD, SBD_BDGMEMBER, SD_SDSMEMBER, UR_ADMIN, EXT_MEMBER, CASH_CLERK, FIN_PPCGDIRECTOR, ESB_SLA, SLS_ESCMEMBER, SBD_SECRETARY, PROJECT_SALES_READER, SD_DIRECTOR, FIN_PEMGHEAD, IC_MEMBER, SLS_DODIRECTOR, AU_MEMBER, FIN_HRMGMEMBER, IS_SLAHEAD, SBD_DIRECTOR, SLS_BOARD, GTI_MEMBER, SS_PMO, SBD_MBGHEAD, SBD_BDGHEAD, SBD_MBGDIRECTOR, ISO_TEAM |
| write | pm#office | SS_PMO |




## Notification Profile Task Model

**Description** :

Common settings of a notification profile

| Field                 | Name              | Description     | Data type | Length        | Flags         |
|:----------------------|-------------------|-----------------|-----------|---------------|---------------|
| **excludeAuthor** | Exclude author | Do not notify the user who made the change about their own change. | Boolean |  |  |
| **code** | Entity Id | Unique entity identifier (primary key) | String | 512 | required, calculated, entityId |
| **notifyOnSuccess** | Notify on success | Notify about successfully applied transitions. | Boolean |  |  |
| **transitions** | Transitions | Reacts when one of these workflow transitions is applied. Empty: this trigger is not used. | Array<string> |  |  |
| **states** | States | Reacts when a document enters one of these states. Empty: this trigger is not used. | Array<string> |  |  |
| **recipientRoles** | Recipient roles | Notify only the project members and the users assigned to the task in these roles. Empty: all roles. | Array<string> |  |  |
| **notifyOnFailure** | Notify on failure | Notify about rejected or rolled back transitions. | Boolean |  |  |
| **recipients** | Recipients | Static recipients: user codes, logins or e-mail addresses. The profile function of the document type may add, remove or replace them. | Array<string> |  |  |
| **name** | Name | Display name of code table row | String | 512 | required, resolve, localized |
| **disabled** | Disabled | Switches the profile off: it never matches and never notifies | Boolean |  |  |
| **fields** | Fields | Reacts when one of these fields changes. Empty: this trigger is not used. | Array<string> |  |  |




### Entity Rules

| Type                  | Rule Name         | Description            | Implemented In Class   |
|:----------------------|-------------------|------------------------|------------------------|
| init | generateId |  | com.gratex.bl.gko.notification.TaskNotificationProfileModel |
| save | releaseNotificationProfiles |  | com.gratex.bl.gko.notification.TaskNotificationProfileModel |

---

<!-- Generated/modified by AI Kilo Code 7.4.22-gratex-016, used model gti-litellm/deepseek-v4-flash -->

*Generated/modified by AI Kilo Code 7.4.22-gratex-016, used model gti-litellm/deepseek-v4-flash*

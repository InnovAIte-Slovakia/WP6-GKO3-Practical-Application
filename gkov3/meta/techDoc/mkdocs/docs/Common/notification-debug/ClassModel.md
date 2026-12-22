# Notification Debug

## Notification Debug UML Model

![Notification Debug Class Diagram](notificationDebug-class.svg)





## Notification Debug Overview

**Base URL** : `common/notification-debug`

**Database Table** : `common.notification.debug`

### URL Permissions

Permissions required to call the REST endpoints of `common/notification-debug`. They are independent of the workflow action permissions.

| Operation | Tokens                | Roles                 |
|:----------|:----------------------|:----------------------|
| read | allowAll | FIN_DIRECTOR, SLS_SPSPDIRECTOR, IS_MEMBER, SD_HEAD, FIN_PRJCONTROLLING, ALL_MEMBER, SD_MEMBER, SLS_DOMEMBER, SLS_SPSPHEAD, FIN_PPGMEMBER, SLS_DIRECTOR, IS_ITSG_HEAD, SBD_BOARD, FIN_MEMBER, SLS_SPSPMEMBER, SBD_MBGMEMBER, CUSTOMER, ADMIN, FIN_HEAD, FIN_PEMGDIRECTOR, IS_ITSGMEMBER, SLS_ESCHEAD, IS_ITSGDIRECTOR, SLS_DOHEAD, FIN_PPCGHEAD, FIN_PPCGMEMBER, SBD_BDGDIRECTOR, FIN_FAGDIRECTOR, FIN_PEMGMEMBER, IS_SLAMEMBER, GTI_GKO_ADMIN, FIN_PPGDIRECTOR, SLS_ESCDIRECTOR, IC_DIRECTOR, FIN_FAGHEAD, GTI_GKO_BATCH, IS_SLADIRECTOR, FIN_PPGHEAD, SLS_MEMBER, SLS_HEAD, IC_HEAD, PROJECT_SALES_ADMIN, FIN_HRMGDIRECTOR, MONITOR, SBD_HEAD, FIN_HRMGHEAD, GITLAB_ADMINS, FIN_FAGMEMBER, SBD_MEMBER, DIRECTOR_BOARD, IS_BOARD, SD_TEAMLEADER, GTI_TEAMLEADER, SD_ORADBA, SD_BOARD, SBD_BDGMEMBER, SD_SDSMEMBER, UR_ADMIN, EXT_MEMBER, CASH_CLERK, FIN_PPCGDIRECTOR, ESB_SLA, SLS_ESCMEMBER, SBD_SECRETARY, PROJECT_SALES_READER, SD_DIRECTOR, FIN_PEMGHEAD, IC_MEMBER, SLS_DODIRECTOR, AU_MEMBER, FIN_HRMGMEMBER, IS_SLAHEAD, SBD_DIRECTOR, SLS_BOARD, GTI_MEMBER, SS_PMO, SBD_MBGHEAD, SBD_BDGHEAD, SBD_MBGDIRECTOR, ISO_TEAM |
| write | allowAll | FIN_DIRECTOR, SLS_SPSPDIRECTOR, IS_MEMBER, SD_HEAD, FIN_PRJCONTROLLING, ALL_MEMBER, SD_MEMBER, SLS_DOMEMBER, SLS_SPSPHEAD, FIN_PPGMEMBER, SLS_DIRECTOR, IS_ITSG_HEAD, SBD_BOARD, FIN_MEMBER, SLS_SPSPMEMBER, SBD_MBGMEMBER, CUSTOMER, ADMIN, FIN_HEAD, FIN_PEMGDIRECTOR, IS_ITSGMEMBER, SLS_ESCHEAD, IS_ITSGDIRECTOR, SLS_DOHEAD, FIN_PPCGHEAD, FIN_PPCGMEMBER, SBD_BDGDIRECTOR, FIN_FAGDIRECTOR, FIN_PEMGMEMBER, IS_SLAMEMBER, GTI_GKO_ADMIN, FIN_PPGDIRECTOR, SLS_ESCDIRECTOR, IC_DIRECTOR, FIN_FAGHEAD, GTI_GKO_BATCH, IS_SLADIRECTOR, FIN_PPGHEAD, SLS_MEMBER, SLS_HEAD, IC_HEAD, PROJECT_SALES_ADMIN, FIN_HRMGDIRECTOR, MONITOR, SBD_HEAD, FIN_HRMGHEAD, GITLAB_ADMINS, FIN_FAGMEMBER, SBD_MEMBER, DIRECTOR_BOARD, IS_BOARD, SD_TEAMLEADER, GTI_TEAMLEADER, SD_ORADBA, SD_BOARD, SBD_BDGMEMBER, SD_SDSMEMBER, UR_ADMIN, EXT_MEMBER, CASH_CLERK, FIN_PPCGDIRECTOR, ESB_SLA, SLS_ESCMEMBER, SBD_SECRETARY, PROJECT_SALES_READER, SD_DIRECTOR, FIN_PEMGHEAD, IC_MEMBER, SLS_DODIRECTOR, AU_MEMBER, FIN_HRMGMEMBER, IS_SLAHEAD, SBD_DIRECTOR, SLS_BOARD, GTI_MEMBER, SS_PMO, SBD_MBGHEAD, SBD_BDGHEAD, SBD_MBGDIRECTOR, ISO_TEAM |




## Notification Debug Model

**Description** :

Debug sink of the notification subsystem: exactly what would have been sent by e-mail, without sending it.

| Field                 | Name              | Description     | Data type | Length        | Flags         |
|:----------------------|-------------------|-----------------|-----------|---------------|---------------|
| **code** | Entity Id | Unique entity identifier (primary key) | String | 512 | required, calculated, entityId |
| **outboxCode** | Outbox code | Code of the outbox record this debug entry mirrors. | String | 512 | required |
| **created** | Created | Creation timestamp in ISO-8601 form. | String | 512 |  |
| **subject** | Subject | Rendered e-mail subject. | String | 1000 |  |
| **profile** | Profile | Notification profile that matched the transitions. | String | 512 |  |
| **entityId** | Entity id | Root document entity id. | String | 512 |  |
| **grouping** | Grouping | Grouping strategy used to build the record. | String | 512 |  |
| **users** | Users | Recipient identifiers (user codes, logins or e-mail addresses) before e-mail resolution. | Array<string> |  |  |
| **transactionId** | Transaction id | Transaction in which the transitions were applied. | String | 512 |  |
| **payload** | Payload | Sanitized snapshot of the grouped transitions and collected fields. | Object |  |  |
| **recipients** | Recipients | Resolved e-mail recipients; empty when no user has an address. | Array<string> |  |  |
| **targetState** | Target state | Last target state of the grouped transitions. | String | 512 |  |
| **action** | Action | First action of the grouped transitions. | String | 512 |  |
| **text** | Text | Rendered e-mail body. | String | 20000 |  |
| **mailFrom** | Mail from | Sender that would have been used for the e-mail. | String | 512 |  |
| **sourceState** | Source state | First source state of the grouped transitions. | String | 512 |  |
| **workflowId** | Workflow id | Workflow whose transition produced the record. | String | 512 |  |
| **outcome** | Outcome | Overall outcome of the grouped transitions. | String | 512 |  |




### Entity Rules

| Type                  | Rule Name         | Description            | Implemented In Class   |
|:----------------------|-------------------|------------------------|------------------------|
| init | generateId |  | com.gratex.bl.gko.notification.NotificationDebugModel |

---

<!-- Generated/modified by AI Kilo Code 7.4.22-gratex-016, used model gti-litellm/deepseek-v4-flash -->

*Generated/modified by AI Kilo Code 7.4.22-gratex-016, used model gti-litellm/deepseek-v4-flash*

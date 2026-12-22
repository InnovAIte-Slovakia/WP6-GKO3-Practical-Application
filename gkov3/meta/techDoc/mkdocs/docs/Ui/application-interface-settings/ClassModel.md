# Application Interface Settings

## Application Interface Settings UML Model

![Application Interface Settings Class Diagram](applicationInterfaceSettings-class.svg)





## Application Interface Settings Overview

**Base URL** : `ui/application-interface-settings`

**Database Table** : `ui.application.interface.settings`

### URL Permissions

Permissions required to call the REST endpoints of `ui/application-interface-settings`. They are independent of the workflow action permissions.

| Operation | Tokens                | Roles                 |
|:----------|:----------------------|:----------------------|
| read | allowAll | FIN_DIRECTOR, SLS_SPSPDIRECTOR, IS_MEMBER, SD_HEAD, FIN_PRJCONTROLLING, ALL_MEMBER, SD_MEMBER, SLS_DOMEMBER, SLS_SPSPHEAD, FIN_PPGMEMBER, SLS_DIRECTOR, IS_ITSG_HEAD, SBD_BOARD, FIN_MEMBER, SLS_SPSPMEMBER, SBD_MBGMEMBER, CUSTOMER, ADMIN, FIN_HEAD, FIN_PEMGDIRECTOR, IS_ITSGMEMBER, SLS_ESCHEAD, IS_ITSGDIRECTOR, SLS_DOHEAD, FIN_PPCGHEAD, FIN_PPCGMEMBER, SBD_BDGDIRECTOR, FIN_FAGDIRECTOR, FIN_PEMGMEMBER, IS_SLAMEMBER, GTI_GKO_ADMIN, FIN_PPGDIRECTOR, SLS_ESCDIRECTOR, IC_DIRECTOR, FIN_FAGHEAD, GTI_GKO_BATCH, IS_SLADIRECTOR, FIN_PPGHEAD, SLS_MEMBER, SLS_HEAD, IC_HEAD, PROJECT_SALES_ADMIN, FIN_HRMGDIRECTOR, MONITOR, SBD_HEAD, FIN_HRMGHEAD, GITLAB_ADMINS, FIN_FAGMEMBER, SBD_MEMBER, DIRECTOR_BOARD, IS_BOARD, SD_TEAMLEADER, GTI_TEAMLEADER, SD_ORADBA, SD_BOARD, SBD_BDGMEMBER, SD_SDSMEMBER, UR_ADMIN, EXT_MEMBER, CASH_CLERK, FIN_PPCGDIRECTOR, ESB_SLA, SLS_ESCMEMBER, SBD_SECRETARY, PROJECT_SALES_READER, SD_DIRECTOR, FIN_PEMGHEAD, IC_MEMBER, SLS_DODIRECTOR, AU_MEMBER, FIN_HRMGMEMBER, IS_SLAHEAD, SBD_DIRECTOR, SLS_BOARD, GTI_MEMBER, SS_PMO, SBD_MBGHEAD, SBD_BDGHEAD, SBD_MBGDIRECTOR, ISO_TEAM |
| write | ADMIN | SS_PMO, ADMIN |




## Application Interface Settings Model

**Description** :



| Field                 | Name              | Description     | Data type | Length        | Flags         |
|:----------------------|-------------------|-----------------|-----------|---------------|---------------|
| **settings** | Settings |  | json |  |  |
| **code** | Code |  | String | 512 | required, entityId |

---

<!-- Generated/modified by AI Kilo Code 7.4.22-gratex-016, used model gti-litellm/deepseek-v4-flash -->

*Generated/modified by AI Kilo Code 7.4.22-gratex-016, used model gti-litellm/deepseek-v4-flash*

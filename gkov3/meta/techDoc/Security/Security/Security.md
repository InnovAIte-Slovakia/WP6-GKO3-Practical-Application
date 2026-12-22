# Security

## Activities

| Activity                | Tokens |
|:------------------------|----------|
  | sysAdmin | ADMIN |
 | sysMonitor | MONITOR |
 | batchExecute | BATCH_EXECUTE |
 | batchMonitor | BATCH_MONITOR |
 | userWrite | user#read, user#write |
 | userRead | user#read |
 | enumsWrite | enums#read, enums#write |
 | enumsRead | enums#read |
 | requestWrite | request#write, request#read |
 | requestApprove | request#approve, request#approveLeader |
 | requestApproveLeader | request#approveLeader |
 | pmRead | pm#read |
 | pmWrite | pm#write, pm#read |
 | pmOffice | pm#office |
 | pmControlling | pm#controlling |
 | slaRead | sla#read |
 | slaAdmin | sla#write, sla#read |
 | slaOffice | sla#write, sla#read |
 | isoAdmin | iso#admin |
 | isoRead | iso#read |


## Roles

| Activity           | Name   | Ativities       |
|:-------------------|--------|-----------------|
  | ADMIN | Administrator | sysAdmin, sysMonitor |
 | MONITOR | Monitor | sysMonitor |
 | ALL_MEMBER | External&Internal GTI Member | userRead, enumsRead, requestWrite, pmWrite, pmRead |
 | AU_MEMBER | Australia Member |  |
 | DIRECTOR_BOARD | Board of directors |  |
 | ESB_SLA | SLA sync service account | slaAdmin |
 | EXT_MEMBER | External Member |  |
 | FIN_DIRECTOR | Finance Director |  |
 | FIN_HEAD | Finance Head | requestApprove, requestApproveLeader |
 | FIN_FAGDIRECTOR | Finance & Accounting Group Director |  |
 | FIN_FAGHEAD | Finance & Accounting Group Head | requestApproveLeader |
 | FIN_FAGMEMBER | Finance & Accounting Group Member |  |
 | FIN_HRMGDIRECTOR | Human Resources Management Group Director |  |
 | FIN_HRMGHEAD | Human Resources Management Group Head | requestApproveLeader |
 | FIN_HRMGMEMBER | Human Resources Management Group Member |  |
 | FIN_MEMBER | Finance Member |  |
 | FIN_PEMGDIRECTOR | Personal Management Group Director |  |
 | FIN_PEMGHEAD | Personal Management Group Head | requestApproveLeader |
 | FIN_PEMGMEMBER | Personal Management Group Member |  |
 | FIN_PPCGDIRECTOR | Property Procurement & Controlling Group Director |  |
 | FIN_PPCGHEAD | Property Procurement & Controlling Group Head | requestApproveLeader, pmControlling |
 | FIN_PPCGMEMBER | Property Procurement & Controlling Group Member |  |
 | FIN_PPGDIRECTOR | Property Protection Group Director |  |
 | FIN_PPGHEAD | Property Protection Group Head | requestApproveLeader |
 | FIN_PPGMEMBER | Property Protection Group Member |  |
 | FIN_PRJCONTROLLING | Project controlling group |  |
 | GITLAB_ADMINS | GITLAB Administrators |  |
 | GTI_GKO_ADMIN | Internal GKO administrator |  |
 | GTI_GKO_BATCH | Internal GKO batch accounts |  |
 | GTI_MEMBER | GTI Member |  |
 | GTI_TEAMLEADER | Gratex Teamleader |  |
 | IC_DIRECTOR | IC_DIRECTOR |  |
 | IC_HEAD | IC_HEAD | requestApprove, requestApproveLeader |
 | IC_MEMBER | IC_MEMBER |  |
 | ISO_TEAM | Internal ISO Team | isoAdmin, isoRead |
 | IS_BOARD | IS Leader |  |
 | IS_ITSGDIRECTOR | IS_ITSGDIRECTOR |  |
 | IS_ITSGMEMBER | IS_ITSGMEMBER |  |
 | IS_ITSG_HEAD | IS_ITSG_HEAD | requestApproveLeader |
 | IS_MEMBER | IS_MEMBER |  |
 | PROJECT_SALES_ADMIN | Project Sales Admin |  |
 | PROJECT_SALES_READER | Project Sales Reader |  |
 | SBD_BDGDIRECTOR | Business Development Group Director |  |
 | SBD_BDGHEAD | Business Development Group Head | requestApproveLeader |
 | SBD_BDGMEMBER | Business Development Group Member |  |
 | SBD_BOARD | Business Development Board |  |
 | SBD_DIRECTOR | Business Department Director |  |
 | SBD_HEAD | Business Department Head | requestApprove, requestApproveLeader |
 | SBD_MBGDIRECTOR | Marketing And BIG Group Director |  |
 | SBD_MBGHEAD | Marketing And BIG Group Head | requestApproveLeader |
 | SBD_MBGMEMBER | Marketing And BIG Group Member |  |
 | SBD_MEMBER | Business Department Member |  |
 | SBD_SECRETARY | Business Department Secretary | requestApprove, requestApproveLeader |
 | SD_BOARD | SDS Leader | requestApprove |
 | SD_DIRECTOR | Software Development and Services Director |  |
 | SD_HEAD | Software Development and Services Head |  |
 | SD_MEMBER | Software Development Member |  |
 | SD_ORADBA | Oracle Dadatase Administrators |  |
 | SD_SDSMEMBER | Software development and services member |  |
 | SD_TEAMLEADER | SDS Team Leader |  |
 | SLS_BOARD | Sales Board Member |  |
 | SLS_DIRECTOR | Sales Director |  |
 | SLS_DODIRECTOR | Delivery Organization Group Director |  |
 | SLS_DOHEAD | Delivery Organization Group Head |  |
 | SLS_DOMEMBER | Delivery Organization Group Member |  |
 | SLS_ESCDIRECTOR | Enterprise Sales And Consulting Group Director |  |
 | SLS_ESCHEAD | Enterprise Sales And Consulting Group Head |  |
 | SLS_ESCMEMBER | Enterprise Sales And Consulting Group Member |  |
 | SLS_HEAD | Sales Head | requestApprove, requestApproveLeader |
 | SLS_ISCDIRECTOR | Insurance Sales And Consulting Group Director |  |
 | SLS_ISCHEAD | Insurance Sales And Consulting Group Head |  |
 | SLS_ISCMEMBER | Insurance Sales And Consulting Group Member |  |
 | SLS_MEMBER | Sales Member |  |
 | SLS_RSGDIRECTOR | Realshop Director |  |
 | SLS_RSGHEAD | Realshop Head |  |
 | SLS_RSGMEMBER | Realshop Group Member |  |
 | SLS_SPSPDIRECTOR | SME and Partners Sales, Procurement Group Director |  |
 | SLS_SPSPHEAD | SME and Partners Sales. Procurement, Group Head |  |
 | SLS_SPSPMEMBER | SME And Partners, Procurement Group Member |  |
 | SS_ITSGMEMBER | SS ITSG Member |  |
 | SS_PMO | SS PMO | pmOffice, pmControlling, sysAdmin, enumsWrite |
 | IS_SLADIRECTOR | Sla director | slaOffice |
 | IS_SLAMEMBER | Sla member | slaOffice |
 | IS_SLAHEAD | Sla admin | slaOffice |
 | UR_ADMIN | User rights admin |  |




---

<!-- Generated/modified by AI Kilo Code 7.8.27, used model litellm/deepseek-v4.1-flash -->

*Generated/modified by AI Kilo Code 7.8.27, used model litellm/deepseek-v4.1-flash*

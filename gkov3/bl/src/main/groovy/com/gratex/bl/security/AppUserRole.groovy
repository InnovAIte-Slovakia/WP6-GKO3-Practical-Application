package com.gratex.bl.security

import com.gratex.bl.model.UserRole
import org.springframework.stereotype.Component

import static com.gratex.bl.dsl.DslFactory.*

@Component
class AppUserRole extends UserRole {

        @Override
        def init() {
                from(enumEntity.model, object([
                        activities : array( string())
                ]))
        }

        @Override
        List<? extends Map> data() {
                [
                        [
                                code      : 'ADMIN',
                                name      : 'Administrator',
                                activities: [
                                        'sysAdmin',
                                        'sysMonitor'
                                ]
                        ],
                        [
                                code      : 'MONITOR',
                                name      : 'Monitor',
                                activities: [
                                        'sysMonitor'
                                ]
                        ],
                        [
                                code      : 'ALL_MEMBER',
                                name      : 'External&Internal GTI Member',
                                activities: ['userRead','enumsRead','requestWrite', 'pmWrite', 'pmRead']
                        ],
                        [
                                code      : 'AU_MEMBER',
                                name      : 'Australia Member',
                                activities: []
                        ],
                        [
                                code      : 'CASH_CLERK',
                                name      : 'Cash Clerk',
                                activities: []
                        ],
                        [
                                code      : 'DIRECTOR_BOARD',
                                name      : 'Board of directors',
                                activities: ['slaRead']
                        ],
                        [
                                code      : 'ESB_SLA',
                                name      : 'SLA sync service account',
                                activities: ['pmWrite', 'slaWrite','slaOffice', 'userRead']
                        ],
                        [
                                code      : 'EXT_MEMBER',
                                name      : 'External Member',
                                activities: ['slaRead']
                        ],
                        [
                                code      : 'FIN_DIRECTOR',
                                name      : 'Finance Director',
                                activities: ['slaRead', 'requestApprove']
                        ],
                        [
                                code      : 'FIN_HEAD',
                                name      : 'Finance Head',
                                activities: ['requestApprove', 'slaRead']
                        ],
                        [
                                code      : 'FIN_FAGDIRECTOR',
                                name      : 'Finance & Accounting Group Director',
                                activities: []
                        ],
                        [
                                code      : 'FIN_FAGHEAD',
                                name      : 'Finance & Accounting Group Head',
                                activities: []
                        ],
                        [
                                code      : 'FIN_FAGMEMBER',
                                name      : 'Finance & Accounting Group Member',
                                activities: []
                        ],

                        [
                                code      : 'FIN_HRMGDIRECTOR',
                                name      : 'Human Resources Management Group Director',
                                activities: []
                        ],
                        [
                                code      : 'FIN_HRMGHEAD',
                                name      : 'Human Resources Management Group Head',
                                activities: ['employmentWrite']
                        ],
                        [
                                code      : 'FIN_HRMGMEMBER',
                                name      : 'Human Resources Management Group Member',
                                activities: ['employmentWrite']
                        ],
                        [
                                code      : 'FIN_MEMBER',
                                name      : 'Finance Member',
                                activities: []
                        ],
                        [
                                code      : 'FIN_PEMGDIRECTOR',
                                name      : 'Personal Management Group Director',
                                activities: ['slaRead']
                        ],
                        [
                                code      : 'FIN_PEMGHEAD',
                                name      : 'Personal Management Group Head',
                                activities: ['employmentWrite']
                        ],
                        [
                                code      : 'FIN_PEMGMEMBER',
                                name      : 'Personal Management Group Member',
                                activities: ['employmentWrite']
                        ],
                        [
                                code      : 'FIN_PPCGDIRECTOR',
                                name      : 'Property Procurement & Controlling Group Director',
                                activities: ['slaRead']
                        ],
                        [
                                code      : 'FIN_PPCGHEAD',
                                name      : 'Property Procurement & Controlling Group Head',
                                activities: ['purchaseOffice', 'pmControlling', 'slaRead']
                        ],
                        [
                                code      : 'FIN_PPCGMEMBER',
                                name      : 'Property Procurement & Controlling Group Member',
                                activities: ['purchaseOffice']
                        ],
                        [
                                code      : 'FIN_PPGDIRECTOR',
                                name      : 'Property Protection Group Director',
                                activities: []
                        ],
                        [
                                code      : 'FIN_PPGHEAD',
                                name      : 'Property Protection Group Head',
                                activities: []
                        ],
                        [
                                code      : 'FIN_PPGMEMBER',
                                name      : 'Property Protection Group Member',
                                activities: []
                        ],
                        [
                                code      : 'FIN_PRJCONTROLLING',
                                name      : 'Project controlling group',
                                activities: ['slaRead', 'pmControlling']
                        ],
                        [
                                code      : 'GITLAB_ADMINS',
                                name      : 'GITLAB Administrators',
                                activities: []
                        ],
                        [
                                code      : 'GTI_GKO_ADMIN',
                                name      : 'Internal GKO administrator',
                                activities: []
                        ],
                        [
                                code      : 'GTI_GKO_BATCH',
                                name      : 'Internal GKO batch accounts',
                                activities: []
                        ],
                        [
                                code      : 'GTI_MEMBER',
                                name      : 'GTI Member',
                                activities: []
                        ],
                        [
                                code      : 'GTI_TEAMLEADER',
                                name      : 'Gratex Teamleader',
                                activities: []
                        ],
                        [
                                code      : 'IC_DIRECTOR',
                                name      : 'IC_DIRECTOR',
                                activities: ['slaRead', 'requestApprove']
                        ],
                        [
                                code      : 'IC_HEAD',
                                name      : 'IC_HEAD',
                                activities: ['requestApprove', 'slaRead']
                        ],
                        [
                                code      : 'IC_MEMBER',
                                name      : 'IC_MEMBER',
                                activities: ['slaRead']
                        ],
                        [
                                code      : 'ISO_TEAM',
                                name      : 'Internal ISO Team',
                                activities: ['isoAdmin', 'isoRead']
                        ],
                        [
                                code      : 'IS_BOARD',
                                name      : 'IS Leader',
                                activities: []
                        ],
                        [
                                code      : 'IS_ITSGDIRECTOR',
                                name      : 'IS_ITSGDIRECTOR',
                                activities: []
                        ],
                        [
                                code      : 'IS_ITSGMEMBER',
                                name      : 'IS_ITSGMEMBER',
                                activities: ['slaRead']
                        ],
                        [
                                code      : 'IS_ITSG_HEAD',
                                name      : 'IS_ITSG_HEAD',
                                activities: ['requestApprove']
                        ],
                        [
                                code      : 'IS_MEMBER',
                                name      : 'IS_MEMBER',
                                activities: []
                        ],
                        [
                                code      : 'PROJECT_SALES_ADMIN',
                                name      : 'Project Sales Admin',
                                activities: []
                        ],
                        [
                                code      : 'PROJECT_SALES_READER',
                                name      : 'Project Sales Reader',
                                activities: []
                        ],
                        [
                                code      : 'SBD_BDGDIRECTOR',
                                name      : 'Business Development Group Director',
                                activities: ['slaRead']
                        ],
                        [
                                code      : 'SBD_BDGHEAD',
                                name      : 'Business Development Group Head',
                                activities: ['slaRead']
                        ],
                        [
                                code      : 'SBD_BDGMEMBER',
                                name      : 'Business Development Group Member',
                                activities: ['slaRead']
                        ],
                        [
                                code      : 'SBD_BOARD',
                                name      : 'Business Development Board',
                                activities: ['slaRead']
                        ],
                        [
                                code      : 'SBD_DIRECTOR',
                                name      : 'Business Department Director',
                                activities: ['slaRead', 'requestApprove']
                        ],
                        [
                                code      : 'SBD_HEAD',
                                name      : 'Business Department Head',
                                activities: ['requestApprove', 'slaRead']
                        ],
                        [
                                code      : 'SBD_MBGDIRECTOR',
                                name      : 'Marketing And BIG Group Director',
                                activities: []
                        ],
                        [
                                code      : 'SBD_MBGHEAD',
                                name      : 'Marketing And BIG Group Head',
                                activities: []
                        ],
                        [
                                code      : 'SBD_MBGMEMBER',
                                name      : 'Marketing And BIG Group Member',
                                activities: []
                        ],
                        [
                                code      : 'SBD_MEMBER',
                                name      : 'Business Department Member',
                                activities: ['slaRead']
                        ],
                        [
                                code      : 'SBD_SECRETARY',
                                name      : 'Business Department Secretary',
                                activities: ['requestApprove', 'slaRead']
                        ],
                        [
                                code      : 'SD_BOARD',
                                name      : 'SDS Leader',
                                activities: ['requestApprove']
                        ],
                        [
                                code      : 'SD_DIRECTOR',
                                name      : 'Software Development and Services Director',
                                activities: ['slaRead', 'requestApprove']
                        ],
                        [
                                code      : 'SD_HEAD',
                                name      : 'Software Development and Services Head',
                                activities: ['requestApprove', 'slaRead']
                        ],
                        [
                                code      : 'SD_MEMBER',
                                name      : 'Software Development Member',
                                activities: ['slaRead']
                        ],
                        [
                                code      : 'SD_ORADBA',
                                name      : 'Oracle Dadatase Administrators',
                                activities: []
                        ],
                        [
                                code      : 'SD_SDSMEMBER',
                                name      : 'Software development and services member',
                                activities: ['slaRead']
                        ],
                        [
                                code      : 'SD_TEAMLEADER',
                                name      : 'SDS Team Leader',
                                activities: []
                        ],
                        [
                                code      : 'SLS_BOARD',
                                name      : 'Sales Board Member',
                                activities: ['slaRead']
                        ],
                        [
                                code      : 'SLS_DIRECTOR',
                                name      : 'Sales Director',
                                activities: ['slaRead', 'requestApprove']
                        ],
                        [
                                code      : 'SLS_DODIRECTOR',
                                name      : 'Delivery Organization Group Director',
                                activities: ['slaRead']
                        ],
                        [
                                code      : 'SLS_DOHEAD',
                                name      : 'Delivery Organization Group Head',
                                activities: ['slaRead']
                        ],
                        [
                                code      : 'SLS_DOMEMBER',
                                name      : 'Delivery Organization Group Member',
                                activities: ['slaRead']
                        ],
                        [
                                code      : 'SLS_ESCDIRECTOR',
                                name      : 'Enterprise Sales And Consulting Group Director',
                                activities: []
                        ],
                        [
                                code      : 'SLS_ESCHEAD',
                                name      : 'Enterprise Sales And Consulting Group Head',
                                activities: []
                        ],
                        [
                                code      : 'SLS_ESCMEMBER',
                                name      : 'Enterprise Sales And Consulting Group Member',
                                activities: ['requestApprove']
                        ],
                        [
                                code      : 'SLS_HEAD',
                                name      : 'Sales Head',
                                activities: ['requestApprove', 'slaRead']
                        ],
//                        [
//                                code      : 'SLS_ISCDIRECTOR',
//                                name      : 'Insurance Sales And Consulting Group Director',
//                                activities: []
//                        ],
//                        [
//                                code      : 'SLS_ISCHEAD',
//                                name      : 'Insurance Sales And Consulting Group Head',
//                                activities: []
//                        ],
//                        [
//                                code      : 'SLS_ISCMEMBER',
//                                name      : 'Insurance Sales And Consulting Group Member',
//                                activities: []
//                        ],
                        [
                                code      : 'SLS_MEMBER',
                                name      : 'Sales Member',
                                activities: []
                        ],
//                        [
//                                code      : 'SLS_RSGDIRECTOR',
//                                name      : 'Realshop Director',
//                                activities: []
//                        ],
//                        [
//                                code      : 'SLS_RSGHEAD',
//                                name      : 'Realshop Head',
//                                activities: []
//                        ],
//                        [
//                                code      : 'SLS_RSGMEMBER',
//                                name      : 'Realshop Group Member',
//                                activities: []
//                        ],
                        [
                                code      : 'SLS_SPSPDIRECTOR',
                                name      : 'SME and Partners Sales, Procurement Group Director',
                                activities: []
                        ],
                        [
                                code      : 'SLS_SPSPHEAD',
                                name      : 'SME and Partners Sales. Procurement, Group Head',
                                activities: []
                        ],
                        [
                                code      : 'SLS_SPSPMEMBER',
                                name      : 'SME And Partners, Procurement Group Member',
                                activities: []
                        ],
//                        [
//                                code      : 'SS_ITSGMEMBER',
//                                name      : 'SS ITSG Member',
//                                activities: []
//                        ],
                        [
                                code      : 'SS_PMO',
                                name      : 'SS PMO',
                                activities: ['pmOffice', 'pmControlling', 'sysAdmin', 'enumsWrite', 'slaRead']
                        ],
                        [
                                code      : 'IS_SLADIRECTOR',
                                name      : 'Sla director',
                                activities: ['pmWrite', 'slaWrite', 'slaOffice']
                        ],
                        [
                                code      : 'IS_SLAMEMBER',
                                name      : 'Sla member',
                                activities: ['pmWrite', 'slaWrite', 'slaOffice']
                        ],
                        [
                                code      : 'IS_SLAHEAD',
                                name      : 'Sla admin',
                                activities: ['pmWrite', 'slaWrite', 'slaOffice']
                        ],
                        [
                                code      : 'UR_ADMIN',
                                name      : 'UR Admin',
                                activities: []
                        ],
                        [
                                code      : 'CUSTOMER',
                                name      : 'Customer',
                                activities: [
                                        'slaCustomer'
                                ]
                        ]
                ]
        }
}
// Generated/modified by AI Kilo Code 7.8.32, used model litellm/deepseek-v4.1-flash
package com.gratex.bl

import com.gratex.bl.config.RestMongoConfigDsl
import com.gratex.bl.config.SqlEventApplicationContext
import com.gratex.bl.gko.notification.NotificationApplicationContext
import com.gratex.bl.httpreport.configuration.HttpReportApplicationContext
import com.gratex.bl.model.SecurityModel
import com.gratex.bl.repository.CoreUserRoleRepository
import com.gratex.bl.security.AppUserInfoRepository
import com.gratex.bl.security.CoreSecurityPrivilegeCacheProvider

import static com.gratex.bl.config.RestMongoConfigDsl.ref

beans {

        //Security
        gkoUserInfoRepository(AppUserInfoRepository, ref('gkoAppUserInfo')) {
                allowChanges = true
                collection = 'security.user'
                resourceBundles = ['localization.security.User']
                modules = ['security']
        }
        userRoleRepository(CoreUserRoleRepository, ref('appUserRole')) {
                modules = ['security']
        }

        securityPrivilegeCacheProvider(CoreSecurityPrivilegeCacheProvider) {
                activityModel = ref('appActivityModel')
        }

        // Security
        def securityConfig = [
                gkoUserInfo      : [
                        repository: [
                                bean: ref('gkoUserInfoRepository'),
                                cached: true
                        ],
                        service   : [
                                workflow: ['appUserInfoWorkflow']
                        ],
                        controller: [
                                write : true,
                                url   : 'security/user',
                                permissions: [
                                        write : ['pm#office'],
                                        read: ['user#read']
                                ]
                        ]
                ],

                userInfoState : [
                        repository : [
                                model: [bean: ref('gkoAppUserInfo')],
                                enumPath : 'workflow.state'
                        ],
                        controller: [
                                url        : 'security/user-state',
                                permissions: [
                                        read: ['enums#read']
                                ]
                        ]
                ],
                slaUserInfo      : [
                        repository: [
                                model     : [bean: ref('slaAppUserInfo')],
                                collection: 'sla.security.user',
                                cached: true
                        ],
                        service   : [
                                workflow: ['appUserInfoWorkflow']
                        ],
                        controller: [
                                write : true,
                                url        : 'security/sla-user',
                                permissions: [
                                        write : ['sla#office'],
                                        read : ['user#read']
                                ]
                        ]
                ],
                allUserInfo      : [
                        repository: [
                                model     : [bean: ref('appUserInfo')],
                                collection: 'security.all_users_view',
                                cached: true,
                                view: true
                        ],
                        controller: [
                                url        : 'security/all-user',
                                permissions: [
                                        read: ['user#read']
                                ]
                        ]
                ],
                userRole      : [
                        repository: [
                                bean           : ref('userRoleRepository'),
                                resourceBundles: ['localization.user']
                        ],
                        controller: [
                                url        : 'security/user-role',
                                permissions: [
                                        read: ['enums#read']
                                ]
                        ]
                ]

                //project specific


        ]

        def isoConfig = [
                isoItem        : [
                        repository: [
                                model     : [bean: ref('isoItemModel')],
                                collection: 'global.iso.item',
                                view: true
                        ],

                        controller: [
                                url        : 'iso/item',
                                permissions: [
                                        read : ['iso#read'],
                                        write: ['iso#write']
                                ]
                        ]
                ],

                actionType          : [
                        repository: [
                                model     : [bean: ref('actionTypeModel')],
                                collection: 'gratex.iso.actionType',
                                cached    : true
                        ],
                        controller: [
                                url        : 'iso/action-type',
                                permissions: [
                                        read: ['iso#read']
                                ]
                        ]
                ],
                source              : [
                        repository: [
                                model     : [bean: ref('sourceModel')],
                                collection: 'gratex.iso.source',
                                cached    : true
                        ],
                        controller: [
                                url        : 'iso/source',
                                permissions: [
                                        read: ['iso#read']
                                ]
                        ]
                ],
                ismDocument        : [
                        repository: [
                                model     : [bean: ref('ismDocumentModel')],
                                collection: 'gratex.iso.ismDocument'
                        ],
                        service   : [
                                workflow: ['ismDocumentWorkflow']
                        ],
                        controller: [
                                write      : true,
                                url        : 'iso/ismdocument',
                                permissions: [
                                        read : ['iso#read'],
                                        write: ['iso#write']
                                ]
                        ]
                ],

                ismDocumentState : [
                        repository : [
                                model: [bean: ref('ismDocumentModel')],
                                enumPath : 'workflow.state'
                        ],
                        controller: [
                                url : 'enum/ism-document-state',
                                permissions: [
                                        read : ['iso#read' ]
                                ]
                        ]
                ],

                education           : [
                        repository: [
                                model     : [bean: ref('educationModel')],
                                collection: 'gratex.iso.education'
                        ],
                        service   : [
                                workflow: ['educationWorkflow']
                        ],
                        controller: [
                                write      : true,
                                url        : 'iso/education',
                                permissions: [
                                        read : ['iso#read'],
                                        write: ['iso#write']
                                ]
                        ]
                ],

                notificationTransitions : [
                        repository: [
                                model     : [bean: ref('notificationTransitionsModel')],
                                cached    : true,
                                memory    : true,
                                exportData: true
                        ],
                        controller: [
                                url        : 'enum/notification-transitions',
                                permissions: [
                                        read: ['enums#read']
                                ]
                        ]
                ],

                notificationFields : [
                        repository: [
                                model     : [bean: ref('notificationFieldsModel')],
                                cached    : true,
                                memory    : true,
                                exportData: true
                        ],
                        controller: [
                                url        : 'enum/notification-fields',
                                permissions: [
                                        read: ['enums#read']
                                ]
                        ]
                ],

                educationState : [
                        repository : [
                                model: [bean: ref('educationModel')],
                                enumPath : 'workflow.state',
                                exportData : true
                        ],
                        controller: [
                                url : 'enum/education-state',
                                permissions: [
                                        read : ['iso#read' ]
                                ]
                        ]
                ],
                educationCategory   : [
                        repository: [
                                model     : [bean: ref('educationCategoryModel')],
                                collection: 'gratex.iso.educationCategory',
                                cached    : true
                        ],
                        controller: [
                                url        : 'iso/education-category',
                                permissions: [
                                        read: ['iso#read']
                                ]
                        ]
                ],
                educationProgram    : [
                        repository: [
                                model     : [bean: ref('educationProgramModel')],
                                collection: 'gratex.iso.educationProgram'
                        ],
                        service   : [
                                workflow: ['educationProgramWorkflow']
                        ],
                        controller: [
                                write      : true,
                                url        : 'iso/education-program',
                                permissions: [
                                        read : ['iso#read'],
                                        write: ['iso#write']
                                ]
                        ]
                ],

                educationProgramState : [
                        repository : [
                                model: [bean: ref('educationProgramModel')],
                                enumPath : 'workflow.state'
                        ],
                        controller: [
                                url : 'enum/education-program-state',
                                permissions: [
                                        read : ['iso#read' ]
                                ]
                        ]
                ],
                programName         : [
                        repository: [
                                model     : [bean: ref('programNameModel')],
                                collection: 'gratex.iso.programName',
                                cached    : true
                        ],
                        controller: [
                                write      : true,
                                url        : 'iso/program-name',
                                permissions: [
                                        read : ['iso#read'],
                                        write: ['iso#write']
                                ]
                        ]
                ],

                audit               : [
                        repository: [
                                model     : [bean: ref('auditModel')],
                                collection: 'gratex.iso.audit'
                        ],
                        service   : [
                                workflow: ['auditWorkflow']
                        ],
                        controller: [
                                write      : true,
                                url        : 'iso/audit',
                                permissions: [
                                        read : ['iso#read'],
                                        write: ['iso#write']
                                ]
                        ]
                ],

                auditState : [
                        repository : [
                                model: [bean: ref('auditModel')],
                                enumPath : 'workflow.state'
                        ],
                        controller: [
                                url : 'enum/audit-state',
                                permissions: [
                                        read : ['iso#read' ]
                                ]
                        ]
                ],
                importance          : [
                        repository: [
                                model     : [bean: ref('importanceModel')],
                                collection: 'gratex.iso.importance',
                                cached    : true
                        ],
                        controller: [
                                url        : 'iso/importance',
                                permissions: [
                                        read: ['iso#read']
                                ]
                        ]
                ],
                incidentCategory    : [
                        repository: [
                                model     : [bean: ref('incidentCategoryModel')],
                                collection: 'gratex.iso.incidentCategory',
                                cached    : true
                        ],
                        controller: [
                                write      : true,
                                url        : 'iso/incident-category',
                                permissions: [
                                        read : ['iso#read'],
                                        write: ['iso#write']
                                ]
                        ]
                ],
                typeOfIncident      : [
                        repository: [
                                model     : [bean: ref('typeOfIncidentModel')],
                                collection: 'gratex.iso.typeOfIncident',
                                cached    : true
                        ],
                        controller: [
                                url        : 'iso/type-of-incident',
                                permissions: [
                                        read: ['iso#read']
                                ]
                        ]
                ],
                documentType        : [
                        repository: [
                                model     : [bean: ref('documentTypeModel')],
                                collection: 'gratex.iso.documentType',
                                cached    : true
                        ],
                        controller: [
                                url        : 'iso/document-type',
                                permissions: [
                                        read: ['iso#read']
                                ]
                        ]
                ],
                process             : [
                        repository: [
                                model     : [bean: ref('processModel')],
                                collection: 'gratex.iso.process',
                                cached    : true
                        ],
                        controller: [
                                url        : 'iso/process',
                                permissions: [
                                        read: ['iso#read']
                                ]
                        ]
                ],
                efficiencyInspection: [
                        repository: [
                                model     : [bean: ref('efficiencyInspectionModel')],
                                collection: 'gratex.iso.efficiencyInspection',
                                cached    : true
                        ],
                        controller: [
                                url        : 'iso/efficiency-inspection',
                                permissions: [
                                        read: ['iso#read']
                                ]
                        ]
                ],
                finding             : [
                        repository: [
                                model     : [bean: ref('findingModel')],
                                collection: 'gratex.iso.finding'
                        ],
                        service   : [
                                workflow: ['inactivateWorkflow']
                        ],
                        controller: [
                                write      : true,
                                url        : 'iso/finding',
                                permissions: [
                                        read : ['iso#read'],
                                        write: ['iso#write']
                                ]
                        ]
                ],

                findingState : [
                        repository : [
                                model: [bean: ref('findingModel')],
                                enumPath : 'workflow.state'
                        ],
                        controller: [
                                url : 'enum/finding-state',
                                permissions: [
                                        read : ['iso#read' ]
                                ]
                        ]
                ],
                resultingAction     : [
                        repository: [
                                model     : [bean: ref('resultingActionModel')],
                                collection: 'gratex.iso.resultingAction'
                        ],
                        service   : [
                                workflow: ['resultingActionWorkflow']
                        ],
                        controller: [
                                write      : true,
                                url        : 'iso/resulting-action',
                                permissions: [
                                        read : ['iso#read'],
                                        write: ['iso#write']
                                ]
                        ]
                ],

                resultingActionState : [
                        repository : [
                                model: [bean: ref('resultingActionModel')],
                                enumPath : 'workflow.state'
                        ],
                        controller: [
                                url : 'enum/resulting-action-state',
                                permissions: [
                                        read : ['iso#read' ]
                                ]
                        ]
                ],
                resultingActionType           : [
                        repository: [
                                model     : [bean: ref('resultingActionTypeModel')],
                                collection: 'gratex.iso.resultingActionType',
                                cached    : true
                        ],
                        controller: [
                                url        : 'iso/resulting-action-type',
                                permissions: [
                                        read: ['iso#read']
                                ]
                        ]
                ],
                incident            : [
                        repository: [
                                model     : [bean: ref('incidentModel')],
                                collection: 'gratex.iso.incident'
                        ],
                        service   : [
                                workflow: ['incidentWorkflow']
                        ],
                        controller: [
                                write      : true,
                                url        : 'iso/incident',
                                permissions: [
                                        read : ['iso#read'],
                                        write: ['iso#write']
                                ]
                        ]
                ],

                incidentState : [
                        repository : [
                                model: [bean: ref('incidentModel')],
                                enumPath : 'workflow.state'
                        ],
                        controller: [
                                url : 'enum/incident-state',
                                permissions: [
                                        read : ['iso#read' ]
                                ]
                        ]
                ],
                auditedStandards    : [
                        repository: [
                                model     : [bean: ref('auditedStandardsModel')],
                                collection: 'gratex.iso.auditedStandards',
                                cached    : true
                        ],
                        controller: [
                                url        : 'iso/audited-standards',
                                permissions: [
                                        read: ['iso#read']
                                ]
                        ]
                ],
                auditType           : [
                        repository: [
                                model     : [bean: ref('auditTypeModel')],
                                collection: 'gratex.iso.auditType',
                                cached    : true
                        ],
                        controller: [
                                url        : 'iso/audit-type',
                                permissions: [
                                        read: ['iso#read']
                                ]
                        ]
                ],
                risk           : [
                        repository: [
                                model     : [bean: ref('riskModel')],
                                collection: 'gratex.iso.risk',
                                cached    : true
                        ],
                        controller: [
                                url        : 'iso/risk',
                                permissions: [
                                        read: ['iso#read']
                                ]
                        ]
                ],

                riskType           : [
                        repository: [
                                model     : [bean: ref('riskTypeModel')],
                                collection: 'gratex.iso.riskType',
                                cached    : true
                        ],
                        controller: [
                                url        : 'iso/risk-type',
                                permissions: [
                                        read: ['iso#read']
                                ]
                        ]
                ],

                riskAsset           : [
                        repository: [
                                model     : [bean: ref('riskAssetModel')],
                                collection: 'gratex.iso.riskAsset',
                                cached    : true
                        ],
                        controller: [
                                url        : 'iso/risk-asset',
                                permissions: [
                                        read: ['iso#read']
                                ]
                        ]
                ],
                riskMeasure           : [
                        repository: [
                                model     : [bean: ref('riskMeasureModel')],
                                collection: 'gratex.iso.riskMeasure',
                                cached    : true
                        ],
                        controller: [
                                url        : 'iso/risk-measure',
                                permissions: [
                                        read: ['iso#read']
                                ]
                        ]
                ],

                riskThreatType           : [
                        repository: [
                                model     : [bean: ref('riskThreatTypeModel')],
                                collection: 'gratex.iso.riskThreatType',
                                cached    : true
                        ],
                        controller: [
                                url        : 'iso/risk-threat-type',
                                permissions: [
                                        read: ['iso#read']
                                ]
                        ]
                ],

                riskVulnerabilityType           : [
                        repository: [
                                model     : [bean: ref('riskVulnerabilityTypeModel')],
                                collection: 'gratex.iso.riskVulnerabilityType',
                                cached    : true
                        ],
                        controller: [
                                url        : 'iso/risk-vulnerability-type',
                                permissions: [
                                        read: ['iso#read']
                                ]
                        ]
                ],

                riskVulnerability           : [
                        repository: [
                                model     : [bean: ref('riskVulnerabilityModel')],
                                collection: 'gratex.iso.riskVulnerability',
                                cached    : true
                        ],
                        controller: [
                                url        : 'iso/risk-vulnerability',
                                permissions: [
                                        read: ['iso#read']
                                ]
                        ]
                ],

                riskThreat           : [
                        repository: [
                                model     : [bean: ref('riskThreatModel')],
                                collection: 'gratex.iso.riskThreat',
                                cached    : true
                        ],
                        controller: [
                                url        : 'iso/risk-threat',
                                permissions: [
                                        read: ['iso#read']
                                ]
                        ]
                ],

                riskProbabilityScore           : [
                        repository: [
                                model     : [bean: ref('riskProbabilityScoreModel')],
                                collection: 'gratex.iso.riskProbabilityScore',
                                cached    : true
                        ],
                        controller: [
                                url        : 'iso/risk-probability-score',
                                permissions: [
                                        read: ['iso#read']
                                ]
                        ]
                ],

                riskImpactScore           : [
                        repository: [
                                model     : [bean: ref('riskImpactScoreModel')],
                                collection: 'gratex.iso.riskImpactScore',
                                cached    : true
                        ],
                        controller: [
                                url        : 'iso/risk-impact-score',
                                permissions: [
                                        read: ['iso#read']
                                ]
                        ]
                ],

                opportunityImpactScore           : [
                        repository: [
                                model     : [bean: ref('opportunityImpactScoreModel')],
                                collection: 'gratex.iso.opportunityImpactScore',
                                cached    : true
                        ],
                        controller: [
                                url        : 'iso/opportunity-impact-score',
                                permissions: [
                                        read: ['iso#read']
                                ]
                        ]
                ],

                riskScore           : [
                        repository: [
                                model     : [bean: ref('riskScoreModel')],
                                collection: 'gratex.iso.riskScore',
                                cached    : true
                        ],
                        controller: [
                                url        : 'iso/risk-score',
                                permissions: [
                                        read: ['iso#read']
                                ]
                        ]
                ],

                opportunityScore           : [
                        repository: [
                                model     : [bean: ref('opportunityScoreModel')],
                                collection: 'gratex.iso.opportunityScore',
                                cached    : true
                        ],
                        controller: [
                                url        : 'iso/opportunity-score',
                                permissions: [
                                        read: ['iso#read']
                                ]
                        ]
                ],

                riskImpact           : [
                        repository: [
                                model     : [bean: ref('riskImpactModel')],
                                collection: 'gratex.iso.riskImpact',
                                cached    : true
                        ],
                        controller: [
                                url        : 'iso/risk-impact',
                                permissions: [
                                        read: ['iso#read']
                                ]
                        ]
                ],

                riskStrategy           : [
                        repository: [
                                model     : [bean: ref('riskStrategyModel')],
                                collection: 'gratex.iso.riskStrategy',
                                cached    : true
                        ],
                        controller: [
                                url        : 'iso/risk-strategy',
                                permissions: [
                                        read: ['iso#read']
                                ]
                        ]
                ],

                riskAnalysis        : [
                        repository: [
                                model     : [bean: ref('riskAnalysisModel')],
                                collection: 'gratex.iso.riskAnalysis'
                        ],
                        service   : [
                                workflow: ['riskAnalysisWorkflow']
                        ],
                        controller: [
                                write      : true,
                                url        : 'iso/risk-analysis',
                                permissions: [
                                        read : ['iso#read'],
                                        write: ['iso#write']
                                ]
                        ]
                ],

                riskAnalysisState : [
                        repository : [
                                model: [bean: ref('riskAnalysisModel')],
                                enumPath : 'workflow.state'
                        ],
                        controller: [
                                url : 'enum/risk-analysis-state',
                                permissions: [
                                        read : ['iso#read' ]
                                ]
                        ]
                ],

                riskAssetCategory            : [
                        repository: [
                                model     : [bean: ref('riskAssetCategoryModel')],
                                collection: 'gratex.iso.riskAssetCategory',
                                cached    : true
                        ],
                        controller: [
                                url        : 'iso/risk-asset-category',
                                permissions: [
                                        read : ['iso#read']
                                ]
                        ]
                ],

                riskAssetCriticality            : [
                        repository: [
                                model     : [bean: ref('riskAssetCriticalityModel')],
                                collection: 'gratex.iso.riskAssetCriticality',
                                cached    : true
                        ],
                        controller: [
                                url        : 'iso/risk-asset-criticality',
                                permissions: [
                                        read : ['iso#read']
                                ]
                        ]
                ],

                suspectedIncident   : [
                        repository: [
                                model     : [bean: ref('suspectedIncidentModel')],
                                collection: 'gratex.iso.suspectedIncident'
                        ],
                        service   : [
                                workflow: ['suspectedIncidentWorkflow']
                        ],
                        controller: [
                                write      : true,
                                url        : 'iso/suspected-incident',
                                permissions: [
                                        read : ['iso#read'],
                                        write: ['iso#read']
                                ]
                        ]
                ],

                suspectedIncidentState : [
                        repository : [
                                model: [bean: ref('suspectedIncidentModel')],
                                enumPath : 'workflow.state'
                        ],
                        controller: [
                                url : 'enum/suspected-incident-state',
                                permissions: [
                                        read : ['iso#read' ]
                                ]
                        ]
                ],

                opportunity           : [
                        repository: [
                                model     : [bean: ref('opportunityModel')],
                                collection: 'gratex.iso.opportunity',
                                cached    : true
                        ],
                        controller: [
                                url        : 'iso/opportunity',
                                permissions: [
                                        read: ['iso#read']
                                ]
                        ]
                ],

                opportunityAnalysis  : [
                        repository: [
                                model     : [bean: ref('opportunityAnalysisModel')],
                                collection: 'gratex.iso.opportunityAnalysis'
                        ],
                        service   : [
                                workflow: ['opportunityAnalysisWorkflow']
                        ],
                        controller: [
                                write      : true,
                                url        : 'iso/opportunity-analysis',
                                permissions: [
                                        read : ['iso#read'],
                                        write: ['iso#write']
                                ]
                        ]
                ],

                opportunityAnalysisState : [
                        repository : [
                                model: [bean: ref('opportunityAnalysisModel')],
                                enumPath : 'workflow.state'
                        ],
                        controller: [
                                url : 'enum/opportunity-analysis-state',
                                permissions: [
                                        read : ['iso#read' ]
                                ]
                        ]
                ],

                opportunityStrategy           : [
                        repository: [
                                model     : [bean: ref('opportunityStrategyModel')],
                                collection: 'gratex.iso.opportunityStrategy',
                                cached    : true
                        ],
                        controller: [
                                url        : 'iso/opportunity-strategy',
                                permissions: [
                                        read: ['iso#read']
                                ]
                        ]
                ],

                opportunityImpact           : [
                        repository: [
                                model     : [bean: ref('opportunityImpactModel')],
                                collection: 'gratex.iso.opportunityImpact',
                                cached    : true
                        ],
                        controller: [
                                url        : 'iso/opportunity-impact',
                                permissions: [
                                        read: ['iso#read']
                                ]
                        ]
                ],

                opportunityImpactType           : [
                        repository: [
                                model     : [bean: ref('opportunityImpactTypeModel')],
                                collection: 'gratex.iso.opportunityImpactType',
                                cached    : true
                        ],
                        controller: [
                                url        : 'iso/opportunity-impact-type',
                                permissions: [
                                        read: ['iso#read']
                                ]
                        ]
                ],
        ]

        def globalConfig = [
                classType  : [
                        repository: [
                                model     : [bean: ref('classTypeModel')],
                                collection: 'global.class.type',
                                cached    : true
                        ],
                        controller: [
                                url        : 'common/class-type',
                                permissions: [
                                        read: ['enums#read']
                                ]
                        ]
                ],

                colorPalette :              [
                        repository: [
                                model     : [bean: ref('colorPaletteModel')],
                                collection: 'global.common.color.palette',
                                cached    : true
                        ],
                        controller: [
                                url        : 'common/color-palette',
                                permissions: [
                                        read: ['enums#read']
                                ]
                        ]
                ],

                applicationFeature      : [
                        repository: [
                                model     : [bean: ref('applicationFeatureModel')],
                                collection: 'global.common.applicationFeature',
                                cached    : true
                        ],
                        controller: [
                                url        : 'common/application-feature',
                                permissions: [
                                        read: ['enums#read']
                                ]
                        ]
                ],
                noteType      : [
                        repository: [
                                model     : [bean: ref('noteTypeModel')],
                                collection: 'global.common.noteType',
                                cached    : true
                        ],
                        controller: [
                                url        : 'common/note-type',
                                permissions: [
                                        read: ['enums#read']
                                ]
                        ]
                ],
                comment      : [
                        repository: [
                                model     : [bean: ref('commentModel')],
                                collection: 'global.doc.comment'
                        ],
                        controller: [
                                dms        : true,
                                url        : 'common/comment',
                                permissions: [
                                        read: ['enums#read']
                                ]
                        ]
                ],
                workingHours  : [
                        repository: [
                                model     : [bean: ref('workingHoursModel')],
                                collection: 'gratex.brq.workingHours',
                                cached    : true
                        ],

                        controller: [
                                url        : 'common/working-hours',
                                permissions: [
                                        read: ['enums#read']
                                ]
                        ]
                ],
                holidayCalendar: [
                        repository: [
                                model     : [bean: ref('holidayCalendarModel')],
                                collection: 'global.common.holidayCalendar',
                                cached    : true
                        ],
                        controller: [
                                write      : true,
                                url        : 'common/holiday-calendar',
                                permissions: [
                                        read : ['pm#office'],
                                        write: ['pm#office']
                                ]
                        ]
                ],
                division      : [
                        repository: [
                                model     : [bean: ref('divisionModel')],
                                collection: 'gratex.doc.division',
                                cached    : true
                        ],
                        controller: [
                                write      : true,
                                url        : 'doc/division',
                                permissions: [
                                        read : ['pm#read'],
                                        write: ['pm#office']
                                ]
                        ]
                ],
                department    : [
                        repository: [
                                model     : [bean: ref('departmentModel')],
                                collection: 'gratex.doc.department',
                                cached    : true
                        ],
                        controller: [
                                write      : true,
                                url        : 'doc/department',
                                permissions: [
                                        read : ['pm#read'],
                                        write: ['pm#office']
                                ]
                        ]
                ],
                currencyEnum  : [
                        repository: [
                                model     : [bean: ref('currencyEnumModel')],
                                collection: 'global.common.currencyEnum',
                                cached    : true
                        ],
                        controller: [
                                url        : 'common/currency-enum',
                                permissions: [
                                        read: ['enums#read']
                                ]
                        ]
                ],
                projectDocType: [
                        repository: [
                                model     : [bean: ref('projectDocTypeModel')],
                                collection: 'global.common.projectDocType',
                                cached    : true

                        ],
                        controller: [
                                url        : 'pm/project-doc-type',
                                permissions: [
                                        read: ['enums#read']
                                ]
                        ]
                ],

                entitiesStates       : [
                        repository: [
                                model     : [bean: ref('entitiesStatesModel')],
                                cached    : true,
                                memory    : true,
                                exportData: true
                        ],
                        controller: [
                                url        : 'enum/entities-states',
                                permissions: [
                                        read: ['enums#read']
                                ]
                        ]
                ],

                allEntitiesStates       : [
                        repository: [
                                model     : [bean: ref('allEntitiesStatesModel')],
                                cached    : true,
                                memory    : true,
                                exportData: true
                        ],
                        controller: [
                                url        : 'enum/all-entities-states',
                                permissions: [
                                        read: ['enums#read']
                                ]
                        ]
                ]

        ]

        def requestConfig = [
                requestItem        : [
                        repository: [
                                model     : [bean: ref('requestItemModel')],
                                collection: 'gratex.brq.requestItem'
                        ],

                        controller: [
                                write      : false,
                                url        : 'brq/request-item',
                                permissions: [
                                        read: ['request#read']
                                ]
                        ]
                ],
                meansOfTransport     : [
                        repository: [
                                model     : [bean: ref('meansOfTransportModel')],
                                collection: 'gratex.brq.meansOfTransport',
                                cached    : true
                        ],

                        controller: [
                                url        : 'brq/means-of-transport',
                                permissions: [
                                        read: ['enums#read']
                                ]
                        ]
                ],

                dataAccess           : [
                        repository: [
                                model     : [bean: ref('dataAccessModel')],
                                collection: 'gratex.brq.dataAccess'
                        ],
                        service   : [
                                workflow: ['dataAccessWorkflow']
                        ],
                        controller: [
                                write      : true,
                                url        : 'brq/data-access',
                                permissions: [
                                        read : ['request#read'],
                                        write: ['request#write'],
                                ]
                        ]
                ],

                dataAccessState : [
                        repository : [
                                model: [bean: ref('dataAccessModel')],
                                enumPath : 'workflow.state'
                        ],
                        controller: [
                                url : 'enum/data-access-state',
                                permissions: [
                                        read : ['request#read' ]
                                ]
                        ]
                ],

                dataAccessRequestType: [
                        repository: [
                                model     : [bean: ref('dataAccessRequestTypeModel')],
                                collection: 'gratex.brq.dataAccessRequestType',
                                cached    : true
                        ],

                        controller: [
                                url        : 'brq/data-access-request-type',
                                permissions: [
                                        read: ['enums#read']
                                ]
                        ]
                ],
                dataAccessType       : [
                        repository: [
                                model     : [bean: ref('dataAccessTypeModel')],
                                collection: 'gratex.brq.dataAccessType',
                                cached    : true
                        ],

                        controller: [
                                url        : 'brq/data-access-type',
                                permissions: [
                                        read: ['enums#read']
                                ]
                        ]
                ],
                dataSystem           : [
                        repository: [
                                model     : [bean: ref('dataSystemModel')],
                                collection: 'gratex.brq.dataSystem',
                                cached    : true
                        ],

                        controller: [
                                url        : 'brq/data-system',
                                permissions: [
                                        read: ['enums#read']
                                ]
                        ]
                ],

                absence             : [
                        repository: [
                                model     : [bean: ref('absenceModel')],
                                collection: 'gratex.brq.absence'
                        ],
                        service   : [
                                workflow: ['absenceWorkflow']
                        ],
                        controller: [
                                write      : true,
                                url        : 'brq/absence',
                                permissions: [
                                        read : ['request#read', 'pm#office'],
                                        write: ['request#write', 'pm#office'],
                                ]
                        ]
                ],

                absenceState : [
                        repository : [
                                model: [bean: ref('absenceModel')],
                                enumPath : 'workflow.state'
                        ],
                        controller: [
                                url : 'enum/absence-state',
                                permissions: [
                                        read : ['request#read', 'pm#office' ]
                                ]
                        ]
                ],

                absenceType          : [
                        repository: [
                                model     : [bean: ref('absenceTypeModel')],
                                collection: 'gratex.brq.absenceType',
                                cached    : true
                        ],

                        controller: [
                                url        : 'brq/absence-type',
                                permissions: [
                                        read: ['enums#read']
                                ]
                        ]
                ],

                businessTrip         : [
                        repository: [
                                model     : [bean: ref('businessTripModel')],
                                collection: 'gratex.brq.businessTrip'
                        ],
                        service   : [
                                workflow: ['businessTripWorkflow']
                        ],
                        controller: [
                                write      : true,
                                url        : 'brq/business-trip',
                                permissions: [
                                        read : ['request#read'],
                                        write: ['request#write'],
                                ]
                        ]
                ],

                businessTripCreate   : [
                        post: [
                                url        : 'brq/business-trip-split',
                                service    : ref('businessTripCreateService'),
                                permissions: [
                                        execute: ['request#write']
                                ]
                        ]
                ],

                businessTripState : [
                        repository : [
                                model: [bean: ref('businessTripModel')],
                                enumPath : 'workflow.state'
                        ],
                        controller: [
                                url : 'enum/business-trip-state',
                                permissions: [
                                        read : ['request#read' ]
                                ]
                        ]
                ],

                businessTripCar         : [
                        repository: [
                                model     : [bean: ref('businessTripCarModel')],
                                collection: 'gratex.brq.businessTripCar'
                        ],
                        service   : [
                                workflow: ['businessTripCarWorkflow']
                        ],
                        controller: [
                                write      : true,
                                url        : 'brq/business-trip-car',
                                permissions: [
                                        read : ['request#read'],
                                        write: ['request#write'],
                                ]
                        ]
                ],

                businessTripCarState : [
                        repository : [
                                model: [bean: ref('businessTripCarModel')],
                                enumPath : 'workflow.state'
                        ],
                        controller: [
                                url : 'enum/business-trip-car-state',
                                permissions: [
                                        read : ['request#read' ]
                                ]
                        ]
                ],

                reasonToTermination: [
                        repository: [
                                model     : [bean: ref('reasonToTerminationModel')],
                                collection: 'gratex.brq.reasonToTermination',
                                cached    : true
                        ],
                        controller: [
                                url        : 'brq/reason-to-termination',
                                permissions: [
                                        read : ['enums#read']
                                ]
                        ]
                ],

                leave                : [
                        repository: [
                                model     : [bean: ref('leaveModel')],
                                collection: 'gratex.brq.leave'
                        ],
                        service   : [
                                workflow: ['leaveSDWorkflow', 'leaveWorkflow']
                        ],
                        controller: [
                                write      : true,
                                url        : 'brq/leave',
                                permissions: [
                                        read : ['request#read'],
                                        write: ['request#write'],
                                ]
                        ]
                ],

                leaveState : [
                        repository : [
                                model: [bean: ref('leaveModel')],
                                enumPath : 'workflow.state'
                        ],
                        controller: [
                                url : 'enum/leave-state',
                                permissions: [
                                        read : ['request#read' ]
                                ]
                        ]
                ],

                informationStoreType : [
                        repository: [
                                model     : [bean: ref('informationStoreTypeModel')],
                                collection: 'gratex.brq.informationStoreType',
                                cached: true
                        ],
                        controller: [
                                write      : true,
                                url        : 'brq/information-store-type',
                                permissions: [
                                        read : ['request#read'],
                                        write: ['request#write'],
                                ]
                        ]
                ],

                informationStore     : [
                        repository: [
                                model     : [bean: ref('informationStoreModel')],
                                collection: 'gratex.brq.informationStore',
                        ],
                        controller: [
                                write      : true,
                                url        : 'brq/information-store',
                                permissions: [
                                        read : ['request#read'],
                                        write: ['request#write'],
                                ]
                        ]
                ],

                userRights       : [
                        repository: [
                                model     : [bean: ref('userRightsModel')],
                                collection: 'gratex.brq.userRights',
                        ],
                        service   : [
                                workflow: ['userRightsWorkflow']
                        ],
                        controller: [
                                write      : true,
                                url        : 'brq/user-rights',
                                permissions: [
                                        read : ['request#read'],
                                        write: ['request#write'],
                                ]
                        ]
                ],

                userRightsCreate : [
                        post: [
                                url        : 'brq/user-rights-split',
                                service    : ref('userRightsCreateService'),
                                permissions: [
                                        execute: ['request#write']
                                ]
                        ]
                ],

                userRightsState : [
                        repository : [
                                model: [bean: ref('userRightsModel')],
                                enumPath : 'workflow.state'
                        ],
                        controller: [
                                url : 'enum/user-rights-state',
                                permissions: [
                                        read : ['request#read' ]
                                ]
                        ]
                ],

                userRightsType       : [
                        repository: [
                                model     : [bean: ref('userRightsTypeModel')],
                                collection: 'gratex.brq.userRightsType',
                                cached    : true
                        ],
                        controller: [
                                url        : 'brq/user-rights-type',
                                permissions: [
                                        read: ['enums#read']
                                ]
                        ]
                ],

                employment           : [
                        repository: [
                                model     : [bean: ref('employmentModel')],
                                collection: 'gratex.brq.employment',
                                extension : [ bean: ref( 'employmentRepositoryExtension')]
                        ],
                        service   : [
                                workflow: ['employmentWorkflow']
                        ],
                        controller: [
                                write      : true,
                                url        : 'brq/employment',
                                permissions: [
                                        read : ['request#read'],
                                        write: ['employment#write', 'pm#office', 'request#approve']
                                ]
                        ]
                ],

                employmentChange     : [
                        repository: [
                                model     : [bean: ref('employmentChangeModel')],
                                collection: 'gratex.brq.employmentChange',
                                extension : [ bean: ref( 'employmentRepositoryExtension')]
                        ],
                        service   : [
                                workflow: ['employmentChangeWorkflow']
                        ],
                        controller: [
                                write      : true,
                                url        : 'brq/employment-change',
                                permissions: [
                                        read : ['request#read'],
                                        write: ['request#write']
                                ]
                        ]
                ],

                employmentTermination: [
                        repository: [
                                model     : [bean: ref('employmentTerminationModel')],
                                collection: 'gratex.brq.employmentTermination',
                                extension : [ bean: ref( 'employmentRepositoryExtension')]
                        ],
                        service   : [
                                workflow: ['employmentTerminationWorkflow']
                        ],
                        controller: [
                                write      : true,
                                url        : 'brq/employment-termination',
                                permissions: [
                                        read : ['request#read'],
                                        write: ['request#write'],
                                ]
                        ]
                ],

                employmentState : [
                        repository : [
                                model: [bean: ref('employmentModel')],
                                enumPath : 'workflow.state'
                        ],
                        controller: [
                                url : 'enum/employment-state',
                                permissions: [
                                        read : ['request#read' ]
                                ]
                        ]
                ],

                employmentTerminationState : [
                        repository : [
                                model: [bean: ref('employmentTerminationModel')],
                                enumPath : 'workflow.state'
                        ],
                        controller: [
                                url : 'enum/employment-termination-state',
                                permissions: [
                                        read : ['request#read' ]
                                ]
                        ]
                ],

                employmentChangeState : [
                        repository : [
                                model: [bean: ref('employmentChangeModel')],
                                enumPath : 'workflow.state'
                        ],
                        controller: [
                                url : 'enum/employment-change-state',
                                permissions: [
                                        read : ['request#read' ]
                                ]
                        ]
                ],

                purchase            : [
                        repository: [
                                model     : [bean: ref('purchaseModel')],
                                collection: 'gratex.brq.purchase'
                        ],
                        service   : [
                                workflow: ['purchaseWorkflow']
                        ],
                        controller: [
                                write      : true,
                                url        : 'brq/purchase',
                                permissions: [
                                        read : ['request#read'],
                                        write: ['request#write'],
                                ]
                        ]
                ],

                purchaseCreate      : [
                        post: [
                                url        : 'brq/purchase-split',
                                service    : ref('purchaseCreateService'),
                                permissions: [
                                        execute: ['request#write']
                                ]
                        ]
                ],

                purchaseState : [
                        repository : [
                                model: [bean: ref('purchaseModel')],
                                enumPath : 'workflow.state'
                        ],
                        controller: [
                                url : 'enum/purchase-state',
                                permissions: [
                                        read : ['request#read' ]
                                ]
                        ]
                ],

                purchaseType         : [
                        repository: [
                                model     : [bean: ref('purchaseTypeModel')],
                                collection: 'gratex.brq.purchaseType',
                                cached    : true
                        ],
                        controller: [
                                url        : 'brq/purchase-type',
                                permissions: [read: ['enums#read']]
                        ]
                ],

                employmentPosition   : [
                        repository: [
                                model     : [bean: ref('employmentPositionModel')],
                                collection: 'gratex.brq.employmentPosition',
                                cached    : true
                        ],
                        controller: [
                                url        : 'brq/employment-position',
                                permissions: [read: ['enums#read']]
                        ]
                ],

                employmentContract   : [
                        repository: [
                                model     : [bean: ref('employmentContractModel')],
                                collection: 'gratex.brq.employmentContract',
                                cached    : true
                        ],
                        controller: [
                                url        : 'brq/employment-contract',
                                permissions: [read: ['enums#read']]
                        ]
                ],

                trialPeriod          : [
                        repository: [
                                model     : [bean: ref('trialPeriodModel')],
                                collection: 'gratex.brq.trialPeriod',
                                cached    : true
                        ],
                        controller: [
                                url        : 'brq/trial-period',
                                permissions: [read: ['enums#read']]
                        ]
                ],

                computerType         : [
                        repository: [
                                model     : [bean: ref('computerTypeModel')],
                                collection: 'gratex.brq.computerType',
                                cached    : true
                        ],
                        controller: [
                                url        : 'brq/computer-type',
                                permissions: [read: ['enums#read']]
                        ]
                ],
        ]

        def slaConfig = [
                slaItem            : [
                        repository: [
                                model        : [bean: ref('slaItemModel')],
                                collection   : 'global.pm.slaItem',
                                extension : [ bean: ref( 'projectItemRepositoryExtension')],
                                requiredProjection : ['parentProject']
                        ],
                        controller: [
                                url        : 'pm/sla-item',
                                permissions: [
                                        read: ['sla#read']
                                ]
                        ]
                ],

                issue              : [
                        repository: [
                                model     : [bean: ref('issueModel')],
                                requiredProjection : ['parentProject'],
                                extension : [ bean: ref( 'projectItemRepositoryExtension')],
                                collection: 'gratex.pm.issue'
                        ],
                        service   : [
                                workflow: ['issueWorkflow']
                        ],
                        controller: [
                                write      : true,
                                dms:true,
                                url        : 'pm/issue',
                                permissions: [
                                        read : ['sla#read'],
                                        write: ['sla#write'],
                                ]
                        ]
                ],

                issueState : [
                        repository : [
                                model: [bean: ref('issueModel')],
                                enumPath : 'workflow.state'
                        ],
                        controller: [
                                url : 'enum/issue-state',
                                permissions: [
                                        read : ['sla#read' ]
                                ]
                        ]
                ],

                slaBug             : [
                        repository: [
                                model     : [bean: ref('slaBugModel')],
                                extension : [ bean: ref( 'projectItemRepositoryExtension')],
                                requiredProjection : ['parentProject'],
                                collection: 'gratex.pm.slaBug'
                        ],
                        service   : [
                                workflow: ['slaBugWorkflow']
                        ],
                        controller: [
                                write      : true,
                                dms:true,
                                url        : 'pm/sla-bug',
                                permissions: [
                                        read : ['sla#read'],
                                        write: ['sla#write'],
                                ]
                        ]
                ],

                slaBugState : [
                        repository : [
                                model: [bean: ref('slaBugModel')],
                                enumPath : 'workflow.state'
                        ],
                        controller: [
                                url : 'enum/sla-bug-state',
                                permissions: [
                                        read : ['sla#read' ]
                                ]
                        ]
                ],

                slaChr             : [
                        repository: [
                                model     : [bean: ref('slaChrModel')],
                                requiredProjection : ['parentProject'],
                                extension : [ bean: ref( 'projectItemRepositoryExtension')],
                                collection: 'gratex.pm.slaChr'
                        ],
                        service   : [
                                workflow: ['slaChrWorkflow']
                        ],
                        controller: [
                                write      : true,
                                dms:true,
                                url        : 'pm/sla-chr',
                                permissions: [
                                        read : ['sla#read'],
                                        write: ['sla#write'],
                                ]
                        ]
                ],

                slaChrState : [
                        repository : [
                                model: [bean: ref('slaChrModel')],
                                enumPath : 'workflow.state'
                        ],
                        controller: [
                                url : 'enum/sla-chr-state',
                                permissions: [
                                        read : ['sla#read' ]
                                ]
                        ]
                ],

                slaSupport         : [
                        repository: [
                                model     : [bean: ref('slaSupportModel')],
                                requiredProjection : ['parentProject'],
                                extension : [ bean: ref( 'projectItemRepositoryExtension')],
                                collection: 'gratex.pm.slaSupport'
                        ],
                        service   : [
                                workflow: ['slaSupportWorkflow']
                        ],
                        controller: [
                                write      : true,
                                dms:true,
                                url        : 'pm/sla-support',
                                permissions: [
                                        read : ['sla#read'],
                                        write: ['sla#write'],
                                ]
                        ]
                ],

                slaSupportState : [
                        repository : [
                                model: [bean: ref('slaSupportModel')],
                                enumPath : 'workflow.state'
                        ],
                        controller: [
                                url : 'enum/sla-support-state',
                                permissions: [
                                        read : ['sla#read' ]
                                ]
                        ]
                ],


        ]

        def pmConfig = [
                company            : [
                        repository: [
                                model     : [bean: ref('companyModel')],
                                collection: 'global.pm.company',
                                cached: true

                        ],
                        controller: [
                                write      : true,
                                url        : 'pm/company',
                                permissions: [
                                        read : ['enums#read'],
                                        write: ['pm#office'],
                                ]
                        ]
                ],

                //project specific
                projectAll            : [
                        repository: [
                                model     : [bean: ref('projectModel')],
                                collection: 'global.pm.project',
                                view: true
                        ],
                        controller: [
                                url        : 'pm/project-all',
                                permissions: [
                                        read : ['pm#read']
                                ]
                        ]
                ],

                project            : [
                        repository: [
                                model     : [bean: ref('projectModel')],
                                extension : [ bean: ref( 'projectRepositoryExtension')],
                                collection: 'global.pm.project',
                                cached: true
                        ],
                        service   : [
                                workflow: ['projectWorkflow']
                        ],
                        controller: [
                                write      : true,
                                dms: true,
                                url        : 'pm/project',
                                permissions: [
                                        read : ['pm#read'],
                                        write: ['pm#office'], // Only PMO can modify project
                                ]
                        ]
                ],

                projectState : [
                        repository : [
                                model: [bean: ref('projectModel')],
                                enumPath : 'workflow.state'
                        ],
                        controller: [
                                url : 'enum/project-state',
                                permissions: [
                                        read : ['pm#read' ]
                                ]
                        ]
                ],

                milestone          : [
                        repository: [
                                model     : [bean: ref('milestoneModel')],
                                collection: 'gratex.pm.milestone',
                                extension : [ bean: ref( 'projectItemRepositoryExtension')],
                                requiredProjection : ['parentProject']
                        ],
                        service   : [
                                workflow: ['milestoneWorkflow']
                        ],
                        controller: [
                                write      : true,
                                dms: true,
                                url        : 'pm/milestone',
                                permissions: [
                                        read : ['pm#read'],
                                        write: ['pm#write'],
                                ]
                        ]
                ],

                milestoneState : [
                        repository : [
                                model: [bean: ref('milestoneModel')],
                                enumPath : 'workflow.state'
                        ],
                        controller: [
                                url : 'enum/milestone-state',
                                permissions: [
                                        read : ['pm#read' ]
                                ]
                        ]
                ],

                milestoneTaskCount : [
                        repository: [
                                model     : [bean: ref('milestoneTaskCountModel')],
                                collection: 'gratex.pm.milestoneTaskCount',
                                requiredProjection : ['parentProject'],
                                extension : [ bean: ref( 'projectItemRepositoryExtension')],
                                view      : true
                        ],
                        controller: [
                                url        : 'pm/milestone-task-count',
                                permissions: [
                                        read : ['pm#read']
                                ]
                        ]
                ],

                task               : [
                        repository: [
                                model     : [bean: ref('taskModel')],
                                collection: 'gratex.pm.task',
                                requiredProjection : ['parentProject'],
                                extension : [ bean: ref( 'projectItemRepositoryExtension')]
                        ],
                        service   : [
                                workflow: ['taskWorkflow']
                        ],
                        controller: [
                                write      : true,
                                dms: true,
                                url        : 'pm/task',
                                permissions: [
                                        read : ['pm#read'],
                                        write: ['pm#write'],
                                ]
                        ]
                ],

                taskState : [
                        repository : [
                                model: [bean: ref('taskModel')],
                                enumPath : 'workflow.state'
                        ],
                        controller: [
                                url : 'enum/task-state',
                                permissions: [
                                        read : ['pm#read' ]
                                ]
                        ]
                ],

                relatedProjectItem : [
                        repository : [
                                model: [bean: ref('relatedProjectItemModel')],
                                collection: 'gratex.pm.related',
                        ],
                        controller: [
                                write      : true,
                                url : 'pm/related-item',
                                permissions: [
                                        read : ['pm#read'],
                                        write: ['pm#write'],
                                ]
                        ]
                ],



                workItem           : [
                        repository: [
                                model     : [bean: ref('workItemModel')],
                                collection: 'gratex.pm.workItem',
                                extension : [ bean: ref( 'projectItemRepositoryExtension')],
                                requiredProjection : ['parentProject']
                        ],

                        controller: [
                                dms        : true,
                                url        : 'pm/work-item',
                                permissions: [
                                        read : ['pm#read']
                                ]
                        ]
                ],

                communication    : [
                        repository: [
                                model     : [bean: ref('communicationModel')],
                                collection: 'gratex.pm.communication',
                                extension : [ bean: ref( 'projectItemRepositoryExtension')],
                                requiredProjection : ['parentProject']
                        ],
                        controller: [
                                dms        : true,
                                url        : 'pm/communication',
                                permissions: [
                                        read : ['pm#read']
                                ]
                        ]
                ],

                workCommunicationItem  : [
                        repository: [
                                model     : [bean: ref('workCommunicationItemModel')],
                                extension : [ bean: ref( 'projectItemRepositoryExtension')],
                                collection: 'gko.work_communication_item_view',
                                requiredProjection : ['parentProject'],
                                view: true
                        ],
                        controller: [
                                url        : 'pm/work-communication-item',
                                permissions: [
                                        read: ['enums#read']
                                ]
                        ]
                ],

                taskPriority     : [
                        repository: [
                                model     : [bean: ref('taskPriorityModel')],
                                collection: 'gratex.pm.taskPriority',
                                cached    : true
                        ],
                        controller: [
                                url        : 'pm/task-priority',
                                permissions: [
                                        read: ['pm#read']
                                ]
                        ]
                ],

                projectPriority    : [
                        repository: [
                                model     : [bean: ref('projectPriorityModel')],
                                collection: 'gratex.pm.projectPriority',
                                extension : [ bean: ref( 'projectEnumRepositoryExtension')],
                                requiredProjection : ['project']

                        ],

                        controller: [
                                write      : true,
                                url        : 'pm/project-priority',
                                permissions: [
                                        read : ['pm#read'],
                                        write: ['pm#office', 'sla#office'],
                                ]
                        ]
                ],

                businessPriority    : [
                        repository: [
                                model     : [bean: ref('businessPriorityModel')],
                                collection: 'gratex.pm.businessPriority',
                                extension : [ bean: ref( 'projectEnumRepositoryExtension')],
                                requiredProjection : ['project']

                        ],

                        controller: [
                                write      : true,
                                url        : 'pm/business-priority',
                                permissions: [
                                        read : ['pm#read'],
                                        write: ['pm#office', 'sla#office'],
                                ]
                        ]
                ],

                projectParts    : [
                        repository: [
                                model     : [bean: ref('projectPartsModel')],
                                collection: 'gratex.pm.projectParts',
                                extension : [ bean: ref( 'projectMultiRepositoryExtension')],
                                cached    : true
                        ],

                        controller: [
                                write      : true,
                                url        : 'pm/project-parts',
                                permissions: [
                                        read : ['pm#read'],
                                        write: ['pm#office', 'sla#office'],
                                ]
                        ]
                ],
                
                projectEnvironment : [
                        repository: [
                                model     : [bean: ref('projectEnvironmentModel')],
                                collection: 'gratex.pm.projectEnvironment',
                                extension : [ bean: ref( 'projectEnumRepositoryExtension')],
                                requiredProjection : ['project']
                        ],

                        controller: [
                                write      : true,
                                url        : 'pm/project-environment',
                                permissions: [
                                        read : ['pm#read'],
                                        write: ['pm#office','sla#office'],
                                ]
                        ]
                ],

                projectLob         : [
                        repository: [
                                model     : [bean: ref('projectLobModel')],
                                extension : [ bean: ref( 'projectEnumRepositoryExtension')],
                                collection: 'gratex.pm.projectLob',
                                requiredProjection : ['project']
                        ],

                        controller: [
                                write      : true,
                                url        : 'pm/project-lob',
                                permissions: [
                                        read : ['pm#read'],
                                        write: ['pm#office','sla#office'],
                                ]
                        ]
                ],

                projectRole        : [
                        repository: [
                                model     : [bean: ref('projectRoleModel')],
                                collection: 'gratex.pm.projectRole',
                                extension : [ bean: ref( 'projectEnumRepositoryExtension')],
                                requiredProjection : ['project']
                        ],

                        controller: [
                                write      : true,
                                url        : 'pm/project-role',
                                permissions: [
                                        read : ['pm#read'],
                                        write: ['pm#office','sla#office'],
                                ]
                        ]
                ],

                projectMember      : [
                        repository: [
                                model     : [bean: ref('projectMemberModel')],
                                extension : [ bean: ref( 'projectEnumRepositoryExtension')],
                                collection: 'gratex.pm.projectMember',
                                requiredProjection : ['project']
                        ],

                        controller: [
                                write      : true,
                                url        : 'pm/project-member',
                                permissions: [
                                        read : ['pm#read'],
                                        write: ['pm#office','sla#office'],
                                ]
                        ]
                ],

                projectTag         : [
                        repository: [
                                model     : [bean: ref('projectTagModel')],
                                collection: 'gratex.pm.projectTag',
                                extension : [ bean: ref( 'projectEnumRepositoryExtension')],
                                requiredProjection : ['project']
                        ],

                        controller: [
                                write      : true,
                                url        : 'pm/project-tag',
                                permissions: [
                                        read : ['pm#read'],
                                        write: ['pm#write'],
                                ]
                        ]
                ],

                projectItem        : [
                        repository: [
                                model     : [bean: ref('projectItemModel')],
                                collection: 'global.pm.projectItem',
                                extension : [ bean: ref( 'projectItemRepositoryExtension')],
                                requiredProjection : ['parentProject']
                        ],

                        controller: [
                                url        : 'pm/project-item',
                                permissions: [
                                        read: ['pm#read']
                                ]
                        ]
                ],

                projectItemPath        : [
                        repository: [
                                model     : [bean: ref('projectItemPathModel')],
                                collection: 'project.item.path'
                        ]
                ],

//            priority        : [
//                    repository: [
//                            model     : [bean: ref('priorityModel')],
//                            collection: 'gratex.pm.priority'
//                    ],
//
//                    controller: [
//                            url        : 'pm/priority',
//                            permissions: [
//                                    read: ['pm#read']
//                            ]
//                    ]
//            ],

                implementationCategory        : [
                        repository: [
                                model     : [bean: ref('implementationCategoryModel')],
                                collection: 'sla.mt.implementationCategory',
                                cached    : true
                        ],

                        controller: [
                                url        : 'pm/implementation-category',
                                permissions: [
                                        read: ['pm#read']
                                ]
                        ]
                ],

//                taskSubtype        : [
//                        repository: [
//                                model     : [bean: ref('taskSubTypeModel')],
//                                collection: 'gratex.pm.taskSubType',
//                                cached    : true
//                        ],
//
//                        controller: [
//                                url        : 'pm/task-subtype',
//                                permissions: [
//                                        read : ['enums#read'],
//                                ]
//                        ]
//                ],

                taskType           : [
                        repository: [
                                model     : [bean: ref('taskTypeModel')],
                                collection: 'gratex.pm.taskType',
                                cached    : true
                        ],

                        controller: [
                                url        : 'pm/task-type',
                                permissions: [
                                        read : ['enums#read']
                                ]
                        ]
                ],

                serviceCategory    : [
                        repository: [
                                model     : [bean: ref('serviceCategoryModel')],
                                collection: 'sla.mt.serviceCategory',
                                cached    : true
                        ],

                        controller: [
                                url        : 'pm/service-category',
                                permissions: [
                                        read : ['enums#read'],
                                ]
                        ]
                ],

                serviceType        : [
                        repository: [
                                model     : [bean: ref('serviceTypeModel')],
                                collection: 'gratex.pm.serviceType',
                                extension : [ bean: ref( 'projectEnumRepositoryExtension')],
                                requiredProjection : ['project']
                        ],

                        controller: [
                                url        : 'pm/service-type',
                                write      : true,
                                permissions: [
                                        read : ['pm#read'],
                                        write: ['sla#office'],
                                ]
                        ]
                ],

                investmentAction   : [
                        repository: [
                                model     : [bean: ref('investmentActionModel')],
                                collection: 'gratex.pm.investmentAction',
                                extension : [ bean: ref( 'projectEnumRepositoryExtension')],
                                requiredProjection : ['project']
                        ],

                        controller: [
                                url        : 'pm/investment-action',
                                write      : true,
                                permissions: [
                                        read : ['pm#read'],
                                        write: ['sla#office'],
                                ]
                        ]
                ],

                waitReasonType     : [
                        repository: [
                                model     : [bean: ref('waitReasonTypeModel')],
                                collection: 'gratex.pm.waitReasonType',
                                cached    : true
                        ],

                        controller: [
                                url        : 'pm/wait-reason-type',
                                permissions: [
                                        read: ['enums#read']
                                ]
                        ]
                ],

                taskCategory       : [
                        repository: [
                                model     : [bean: ref('taskCategoryModel')],
                                collection: 'gratex.pm.taskCategory',
                                cached    : true
                        ],

                        controller: [
                                url        : 'pm/task-category',
                                permissions: [
                                        read: ['enums#read']
                                ]
                        ]
                ],

                controllingCategory: [
                        repository: [
                                model     : [bean: ref('controllingCategoryModel')],
                                collection: 'gratex.pm.controllingCategory',
                                cached    : true
                        ],

                        controller: [
                                url        : 'pm/controlling-category',
                                permissions: [
                                        read: ['enums#read']
                                ]
                        ]
                ],

                controllingProject : [
                        repository: [
                                model     : [bean: ref('controllingProjectModel')],
                                collection: 'gratex.pm.controllingProject',
                                cached    : true
                        ],

                        controller: [
                                write      : true,
                                url        : 'pm/controlling-project',
                                permissions: [
                                        read : ['enums#read'],
                                        write: ['pm#controlling'],
                                ]
                        ]
                ],

                chrStatus          : [
                        repository: [
                                model     : [bean: ref('chrStatusModel')],
                                collection: 'gratex.pm.chrStatus',
                                cached    : true
                        ],

                        controller: [
                                url        : 'pm/chr-status',
                                permissions: [
                                        read: ['enums#read']
                                ]
                        ]
                ],

                expertLevel        : [
                        repository: [
                                model     : [bean: ref('expertLevelModel')],
                                collection: 'sla.mt.expertLevel',
                                cached    : true
                        ],
                        controller: [
                                url        : 'pm/expert-level',
                                permissions: [
                                        read: ['pm#read']
                                ]
                        ]
                ],

                expertCategory     : [
                        repository: [
                                model     : [bean: ref('expertCategoryModel')],
                                collection: 'sla.mt.expertCategory',
                                cached    : true
                        ],
                        controller: [
                                url        : 'pm/expert-category',
                                permissions: [
                                        read: ['pm#read']
                                ]
                        ]
                ],

//                contract     : [
//                        repository: [
//                                model     : [bean: ref('contractModel')],
//                                collection: 'sla.mt.contract'
//                        ],
//                        controller: [
//                                url        : 'pm/contract',
//                                permissions: [
//                                        read: ['pm#read']
//                                ]
//                        ]
//                ],

                remote     : [
                        repository: [
                                model     : [bean: ref('remoteModel')],
                                collection: 'sla.mt.remote',
                                cached    : true
                        ],
                        controller: [
                                url        : 'pm/remote',
                                permissions: [
                                        read: ['pm#read']
                                ]
                        ]
                ],

                supportType     : [
                        repository: [
                                model     : [bean: ref('supportTypeModel')],
                                collection: 'sla.mt.supportType',
                                cached    : true
                        ],
                        controller: [
                                url        : 'pm/support-type',
                                permissions: [
                                        read: ['pm#read']
                                ]
                        ]
                ],

                limit              : [
                        repository: [
                                model     : [bean: ref('limitModel')],
                                collection: 'sla.mt.limit',
                                cached    : true
                        ],
                        controller: [
                                write      : true,
                                url        : 'pm/limit',
                                permissions: [
                                        read : ['pm#read'],
                                        write: ['sla#office'],
                                ]
                        ]
                ],
                // NOTE: Migrated from legacy SLA NextStepDateConfig (NSDC).
                // Legacy endpoint was /mt/nextstepdateconfig with SLA_Office privileges.
                // Collection name is camel-cased; legacy was sla.mt.nextstepdateconfig.
                nextStepDateConfig : [
                        repository: [
                                model     : [bean: ref('nextStepDateConfigModel')],
                                collection: 'sla.mt.nextStepDateConfig',
                                cached    : true
                        ],
                        controller: [
                                write      : true,
                                url        : 'pm/next-step-date-config',
                                permissions: [
                                        read : ['pm#read'],
                                        write: ['sla#office'],
                                ]
                        ]
                ]
        ]

        def interfaceSettingsConfig = [
                applicationInterfaceSettings              : [
                        repository: [
                                model     : [bean: ref('applicationInterfaceSettingsModel')],
                                collection: 'global.ui.applicationInterfaceSettings'
                        ],
                        controller: [
                                write      : true,
                                url        : 'ui/application-interface-settings',
                                permissions: [
                                        read : [SecurityModel.ALLOW_ALL],
                                        write: [SecurityModel.BuiltInTokens.ADMIN.toString()],
                                ]
                        ]
                ],
                userInterfaceSettings              : [
                        repository: [
                                model        : [bean: ref('userInterfaceSettingsModel')],
                                collection   : 'global.ui.userInterfaceSettings',
                                extension : [ bean: ref( 'userInterfaceSettingsRepositoryExtension')]
                        ],
                        controller: [
                                write      : true,
                                url        : 'ui/user-interface-settings',
                                permissions: [
                                        read : [SecurityModel.ALLOW_ALL],
                                        write: [SecurityModel.ALLOW_ALL],
                                ]
                        ]
                ],
        ]

        def httpReportConfig = HttpReportApplicationContext.config()
        RestMongoConfigDsl.apply(this,httpReportConfig,['report'])

        RestMongoConfigDsl.apply(this, securityConfig, ['security'])
        //uncomment for SQL version
        RestMongoConfigDsl.apply(this, SqlEventApplicationContext.config())
        RestMongoConfigDsl.apply(this, globalConfig, ['common'])
        RestMongoConfigDsl.apply(this, NotificationApplicationContext.config(), ['common'])
        RestMongoConfigDsl.apply(this, NotificationApplicationContext.profileConfig(), ['common'])
        RestMongoConfigDsl.apply(this, pmConfig, ['pm'])
        RestMongoConfigDsl.apply(this, slaConfig, ['sla'])
        RestMongoConfigDsl.apply(this, requestConfig, ['request'])
        RestMongoConfigDsl.apply(this, isoConfig, ['iso'])
        RestMongoConfigDsl.apply(this, interfaceSettingsConfig, ['ui'])
/*
        def docStatesConfig = [
                'doc/states/project'       : [workflow: 'projectWorkflow',     permissions: [read: ['project#read'],    write: ['project#write']]],
                'doc/states/milestone'     : [workflow: 'milestoneWorkflow',   permissions: [read: ['milestone#read'],  write: ['milestone#write']]],
                'doc/states/task'          : [workflow: 'taskWorkflow',        permissions: [read: ['task#read'],       write: ['task#write']]],
                'doc/states/bug'           : [workflow: 'taskWorkflow',        permissions: [read: ['bug#read'],        write: ['bug#write']]],
                'doc/states/change-request': [workflow: 'chrWorkflow',         permissions: [read: ['chr#read'],        write: ['chr#write']]],
                'doc/states/support'       : [workflow: 'taskWorkflow',        permissions: [read: ['support#read'],    write: ['support#write']]],
                'doc/states/free-tag'      : [workflow: 'createCloseWorkflow', permissions: [read: ['freeTag#read'],    write: ['freeTag#write']]],
                'doc/states/issue'         : [workflow: 'issueWorkflow',       permissions: [read: ['issue#read'],      write: ['issue#write']]],
                'doc/states/sla-bug'       : [workflow: 'slaBugWorkflow',      permissions: [read: ['slaBug#read'],     write: ['slaBug#write']]],
                'doc/states/sla-chr'       : [workflow: 'slaChrWorkflow',      permissions: [read: ['slaChr#read'],     write: ['slaChr#write']]],
                'doc/states/sla-update'    : [workflow: 'updateWorkflow',      permissions: [read: ['update#read'],     write: ['update#write']]],
                'doc/states/sla-support'   : [workflow: 'slaSupportWorkflow',  permissions: [read: ['slaSupport#read'], write: ['slaSupport#write']]],
        ]
        DocStatesConfigDsl.apply(this, docStatesConfig)*/
}

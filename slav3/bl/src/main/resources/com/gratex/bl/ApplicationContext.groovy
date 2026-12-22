// Generated/modified by AI Kilo Code 7.8.32, used model litellm/deepseek-v4.1-flash
package com.gratex.bl

import com.gratex.bl.config.RestMongoConfigDsl
import com.gratex.bl.config.SqlEventApplicationContext
import com.gratex.bl.gko.notification.NotificationApplicationContext
import com.gratex.bl.model.SecurityModel
import com.gratex.bl.repository.CoreUserRoleRepository
import com.gratex.bl.security.AppUserInfoRepository
import com.gratex.bl.security.CoreSecurityPrivilegeCacheProvider

import static com.gratex.bl.config.RestMongoConfigDsl.ref

beans {

        //Security
        slaUserInfoRepository(AppUserInfoRepository, ref('slaAppUserInfo')) {
                allowChanges = true
                collection = 'sla.security.user'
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
                gkoUserInfo   : [
                        repository: [
                                model     : [bean: ref('gkoAppUserInfo')],
                                collection: 'security.user',
                                cached    : true
                        ],
                        service   : [
                                workflow: ['appUserInfoWorkflow']
                        ],
                        controller: [
                                url        : 'security/user',
                                permissions: [
                                        read: ['sla#customer']
                                ]
                        ]
                ],
                slaUserInfo   : [
                        repository: [
                                bean: ref('slaUserInfoRepository'),
                        ],
                        service   : [
                                workflow: ['appUserInfoWorkflow']
                        ],
                        controller: [

                                url        : 'security/sla-user',
                                permissions: [
                                        read: ['sla#customer']
                                ]
                        ]
                ],
                allUserInfo   : [
                        repository: [
                                model     : [bean: ref('appUserInfo')],
                                collection: 'security.all_users_view',
                                view      : true,
                                cached    : true
                        ],
                        controller: [
                                url        : 'security/all-user',
                                permissions: [
                                        read: ['sla#customer']
                                ]
                        ]
                ],
                userInfoStates: [
                        repository: [
                                model   : [bean: ref('slaAppUserInfo')],
                                enumPath: 'workflow.state'
                        ],
                        controller: [
                                url        : 'security/user-state',
                                permissions: [
                                        read: ['sla#customer']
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
                                        read: ['sla#customer']
                                ]
                        ]
                ]

                //project specific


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
                                        read: ['sla#customer']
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
                                        read: ['sla#customer']
                                ]
                        ]
                ],

                workingHours      : [
                        repository: [
                                model     : [bean: ref('workingHoursModel')],
                                collection: 'gratex.brq.workingHours'
                        ]
                ],
                noteType          : [
                        repository: [
                                model     : [bean: ref('noteTypeModel')],
                                collection: 'global.common.noteType',
                                cached    : true
                        ],
                        controller: [
                                url        : 'common/note-type',
                                permissions: [
                                        read: ['sla#customer']
                                ]
                        ]
                ],
                applicationFeature: [
                        repository: [
                                model     : [bean: ref('applicationFeatureModel')],
                                collection: 'global.common.applicationFeature',
                                cached    : true
                        ],
                        controller: [
                                url        : 'common/application-feature',
                                permissions: [
                                        read: ['sla#customer']
                                ]
                        ]
                ],
                currencyEnum      : [
                        repository: [
                                model     : [bean: ref('currencyEnumModel')],
                                collection: 'global.common.currencyEnum',
                                cached    : true
                        ],
                        controller: [
                                url        : 'common/currency-enum',
                                permissions: [
                                        read: ['sla#customer']
                                ]
                        ]
                ],
                holidayCalendar   : [
                        repository: [
                                model     : [bean: ref('holidayCalendarModel')],
                                collection: 'global.common.holidayCalendar',
                        ],
                        controller: [
                                url        : 'common/holiday-calendar',
                                permissions: [
                                        read: ['sla#customer']
                                ]
                        ]
                ],
                division          : [
                        repository: [
                                model     : [bean: ref('divisionModel')],
                                collection: 'gratex.doc.division',
                                cached    : true
                        ]
                ],
                department        : [
                        repository: [
                                model     : [bean: ref('departmentModel')],
                                collection: 'gratex.doc.department',
                                cached    : true
                        ]
                ],

                entitiesStates       : [
                        repository: [
                                model     : [bean: ref('entitiesStatesModel')],
                                cached    : true,
                                memory    : true
                        ],
                        controller: [
                                url        : 'enum/entities-states',
                                permissions: [
                                        read: ['sla#customer']
                                ]
                        ]
                ],

                allEntitiesStates       : [
                        repository: [
                                model     : [bean: ref('allEntitiesStatesModel')],
                                cached    : true,
                                memory    : true
                        ],
                        controller: [
                                url        : 'enum/all-entities-states',
                                permissions: [
                                        read: ['sla#customer']
                                ]
                        ]
                ],

        ]

        def pmConfig = [
                projectDocType     : [
                        repository: [
                                model     : [bean: ref('projectDocTypeModel')],
                                collection: 'global.common.projectDocType',
                                cached    : true
                        ],
                        controller: [
                                url        : 'pm/project-doc-type',
                                permissions: [
                                        read: ['sla#customer']
                                ]
                        ]
                ],

                company            : [
                        repository: [
                                model     : [bean: ref('companyModel')],
                                collection: 'global.pm.company',
                                cached    : true

                        ],
                        controller: [
                                url        : 'pm/company',
                                permissions: [
                                        read: ['sla#customer']
                                ]
                        ]
                ],

                //project specific
                project            : [
                        repository: [
                                model     : [bean: ref('projectModel')],
                                extension : [bean: ref('projectRepositoryExtension')],
                                collection: 'global.pm.project',
                                cached    : true
                        ],
                        service   : [
                                workflow: ['projectWorkflow']
                        ],
                        controller: [
                                url        : 'pm/project',
                                permissions: [
                                        read: ['sla#customer']
                                ]
                        ]
                ],

                milestone          : [
                        repository: [
                                model             : [bean: ref('milestoneModel')],
                                extension         : [bean: ref('projectItemRepositoryExtension')],
                                requiredProjection: ['parentProject'],
                                collection        : 'gratex.pm.milestone'
                        ],
                        service   : [
                                workflow: ['milestoneWorkflow']
                        ],
                        controller: [
                                url        : 'pm/milestone',
                                permissions: [
                                        read: ['sla#customer']
                                ]
                        ]
                ],

                taskType           : [
                        repository: [
                                model     : [bean: ref('taskTypeModel')],
                                collection: 'gratex.pm.taskType',
                                cached    : true
                        ],

                        controller: [
                                url        : 'pm/task-type',
                                permissions: [
                                        read: ['sla#customer']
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
                                        read: ['sla#customer']
                                ]
                        ]
                ],

                serviceType        : [
                        repository: [
                                model             : [bean: ref('serviceTypeModel')],
                                extension         : [bean: ref('projectEnumRepositoryExtension')],
                                requiredProjection: ['project'],
                                collection        : 'gratex.pm.serviceType'
                        ],

                        controller: [
                                url        : 'pm/service-type',
                                permissions: [
                                        read: ['sla#customer']
                                ]
                        ]
                ],


                taskPriority       : [
                        repository: [
                                model     : [bean: ref('taskPriorityModel')],
                                collection: 'gratex.pm.taskPriority'
                        ],
                        controller: [
                                url        : 'pm/task-priority',
                                permissions: [
                                        read: ['sla#customer']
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
                                        read : ['sla#customer']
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
                                        read : ['sla#customer']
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
                                        read: ['sla#customer']
                                ]
                        ]
                ],

                investmentAction   : [
                        repository: [
                                model             : [bean: ref('investmentActionModel')],
                                collection        : 'gratex.pm.investmentAction',
                                extension         : [bean: ref('projectEnumRepositoryExtension')],
                                requiredProjection: ['project']
                        ],

                        controller: [
                                url        : 'pm/investment-action',
                                permissions: [
                                        read: ['sla#customer']
                                ]
                        ]
                ],

                projectPriority    : [
                        repository: [
                                model             : [bean: ref('projectPriorityModel')],
                                collection        : 'gratex.pm.projectPriority',
                                extension         : [bean: ref('projectEnumRepositoryExtension')],
                                requiredProjection: ['project']
                        ],

                        controller: [
                                url        : 'pm/project-priority',
                                permissions: [
                                        read: ['sla#customer']
                                ]
                        ]
                ],

                projectItem        : [
                        repository: [
                                model             : [bean: ref('projectItemModel')],
                                extension         : [bean: ref('projectItemRepositoryExtension')],
                                requiredProjection: ['parentProject'],
                                collection        : 'global.pm.projectItem'
                        ],

                        controller: [
                                url        : 'pm/project-item',
                                permissions: [
                                        read: ['sla#customer']
                                ]
                        ]
                ],

                projectItemPath    : [
                        repository: [
                                model     : [bean: ref('projectItemPathModel')],
                                collection: 'project.item.path'
                        ]
                ],


                projectEnvironment : [
                        repository: [
                                model             : [bean: ref('projectEnvironmentModel')],
                                collection        : 'gratex.pm.projectEnvironment',
                                extension         : [bean: ref('projectEnumRepositoryExtension')],
                                requiredProjection: ['project']
                        ],

                        controller: [
                                url        : 'pm/project-environment',
                                permissions: [
                                        read: ['sla#customer']
                                ]
                        ]
                ],

                projectLob         : [
                        repository: [
                                model             : [bean: ref('projectLobModel')],
                                collection        : 'gratex.pm.projectLob',
                                extension         : [bean: ref('projectEnumRepositoryExtension')],
                                requiredProjection: ['project']
                        ],

                        controller: [
                                url        : 'pm/project-lob',
                                permissions: [
                                        read: ['sla#customer']
                                ]
                        ]
                ],

                projectRole        : [
                        repository: [
                                model             : [bean: ref('projectRoleModel')],
                                collection        : 'gratex.pm.projectRole',
                                extension         : [bean: ref('projectEnumRepositoryExtension')],
                                requiredProjection: ['project']
                        ],

                        controller: [
                                url        : 'pm/project-role',
                                permissions: [
                                        read: ['sla#customer']
                                ]
                        ]
                ],

                nextStepDateConfig : [
                        repository: [
                                model     : [bean: ref('nextStepDateConfigModel')],
                                collection: 'sla.mt.nextStepDateConfig',
                                cached    : true
                        ],
                        controller: [
                                url        : 'pm/next-step-date-config',
                                permissions: [
                                        read: ['sla#customer']
                                ]
                        ]
                ],

                projectMember      : [
                        repository: [
                                model             : [bean: ref('projectMemberModel')],
                                extension         : [bean: ref('projectEnumRepositoryExtension')],
                                requiredProjection: ['project'],
                                collection        : 'gratex.pm.projectMember'
                        ],

                        controller: [
                                url        : 'pm/project-member',
                                permissions: [
                                        read: ['sla#customer']
                                ]
                        ]
                ],

                projectTag         : [
                        repository: [
                                model             : [bean: ref('projectTagModel')],
                                extension         : [bean: ref('projectEnumRepositoryExtension')],
                                requiredProjection: ['project'],
                                collection        : 'gratex.pm.projectTag'
                        ],

                        controller: [
                                url        : 'pm/project-tag-role',
                                permissions: [
                                        read: ['sla#customer']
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
                                        read: ['sla#customer']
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
                                url        : 'pm/task_category',
                                permissions: [
                                        read: ['sla#customer']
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
                                url        : 'pm/controlling_category',
                                permissions: [
                                        read: ['sla#customer']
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
                                url        : 'pm/controlling_project',
                                permissions: [
                                        read: ['sla#customer']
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
                                url        : 'pm/chr_status',
                                permissions: [
                                        read: ['sla#customer']
                                ]
                        ]
                ],

                task               : [
                        repository: [
                                model             : [bean: ref('taskModel')],
                                extension         : [bean: ref('projectItemRepositoryExtension')],
                                requiredProjection: ['parentProject'],
                                collection        : 'gratex.pm.task'
                        ],
                        service   : [
                                workflow: ['taskWorkflow']
                        ]
                ],

                businessPriority   : [
                        repository: [
                                model             : [bean: ref('businessPriorityModel')],
                                extension         : [bean: ref('projectEnumRepositoryExtension')],
                                requiredProjection: ['project'],
                                collection        : 'gratex.pm.businessPriority'

                        ],

                        controller: [
                                url        : 'pm/business-priority',
                                permissions: [
                                        read: ['sla#customer']
                                ]
                        ]
                ],
                projectParts       : [
                        repository: [
                                model     : [bean: ref('projectPartsModel')],
                                extension : [bean: ref('projectMultiRepositoryExtension')],
                                collection: 'gratex.pm.projectParts',
                                cached    : true
                        ],

                        controller: [
                                url        : 'pm/project-parts',
                                permissions: [
                                        read: ['sla#customer']
                                ]
                        ]
                ],

                expertLevel        : [
                        repository: [
                                model     : [bean: ref('expertLevelModel')],
                                collection: 'sla.mt.expertLevel'
                        ],
                        controller: [
                                url        : 'pm/expert-level',
                                permissions: [
                                        read: ['sla#customer']
                                ]
                        ]
                ],

                expertCategory     : [
                        repository: [
                                model     : [bean: ref('expertCategoryModel')],
                                collection: 'sla.mt.expertCategory'
                        ],
                        controller: [
                                url        : 'pm/expert-category',
                                permissions: [
                                        read: ['sla#customer']
                                ]
                        ]
                ],


                limit              : [
                        repository: [
                                model     : [bean: ref('limitModel')],
                                collection: 'sla.mt.limit'
                        ],
                        controller: [
                                url        : 'pm/limit',
                                permissions: [
                                        read: ['sla#customer']
                                ]
                        ]
                ]

        ]

        def slaConfig = [
                slaItem        : [
                        repository: [
                                model             : [bean: ref('slaItemModel')],
                                collection        : 'global.pm.slaItem',
                                extension         : [bean: ref('projectItemRepositoryExtension')],
                                requiredProjection: ['parentProject']
                        ],
                        controller: [
                                url        : 'pm/sla-item',
                                permissions: [
                                        read: ['sla#customer']
                                ]
                        ]
                ],

                issue          : [
                        repository: [
                                model             : [bean: ref('issueModel')],
                                requiredProjection: ['parentProject'],
                                extension         : [bean: ref('projectItemRepositoryExtension')],
                                collection        : 'gratex.pm.issue'
                        ],
                        service   : [
                                workflow: ['issueWorkflow']
                        ],
                        controller: [
                                write      : true,
                                dms        : true,
                                url        : 'pm/issue',
                                permissions: [
                                        read : ['sla#customer'],
                                        write: ['sla#customer']
                                ]
                        ]
                ],

                issueState     : [
                        repository: [
                                model   : [bean: ref('issueModel')],
                                enumPath: 'workflow.state'
                        ],
                        controller: [
                                url        : 'enum/issue-state',
                                permissions: [
                                        read: ['sla#customer']
                                ]
                        ]
                ],

                slaBug         : [
                        repository: [
                                model             : [bean: ref('slaBugModel')],
                                extension         : [bean: ref('projectItemRepositoryExtension')],
                                requiredProjection: ['parentProject'],
                                collection        : 'gratex.pm.slaBug'
                        ],
                        service   : [
                                workflow: ['slaBugWorkflow']
                        ],
                        controller: [
                                write      : true,
                                dms        : true,
                                url        : 'pm/sla-bug',
                                permissions: [
                                        read : ['sla#customer'],
                                        write: ['sla#customer']
                                ]
                        ]
                ],

                slaBugState    : [
                        repository: [
                                model   : [bean: ref('slaBugModel')],
                                enumPath: 'workflow.state'
                        ],
                        controller: [
                                url        : 'enum/sla-bug-state',
                                permissions: [
                                        read: ['sla#customer']
                                ]
                        ]
                ],


                slaChr         : [
                        repository: [
                                model             : [bean: ref('slaChrModel')],
                                extension         : [bean: ref('projectItemRepositoryExtension')],
                                requiredProjection: ['parentProject'],
                                collection        : 'gratex.pm.slaChr'
                        ],
                        service   : [
                                workflow: ['slaChrWorkflow']
                        ],
                        controller: [
                                write      : true,
                                dms        : true,
                                url        : 'pm/sla-chr',
                                permissions: [
                                        read : ['sla#customer'],
                                        write: ['sla#customer']
                                ]
                        ]
                ],


                slaChrState    : [
                        repository: [
                                model   : [bean: ref('slaChrModel')],
                                enumPath: 'workflow.state'
                        ],
                        controller: [
                                url        : 'enum/sla-chr-state',
                                permissions: [
                                        read: ['sla#customer']
                                ]
                        ]
                ],

                slaSupport     : [
                        repository: [
                                model             : [bean: ref('slaSupportModel')],
                                extension         : [bean: ref('projectItemRepositoryExtension')],
                                requiredProjection: ['parentProject'],
                                collection        : 'gratex.pm.slaSupport'
                        ],
                        service   : [
                                workflow: ['slaSupportWorkflow']
                        ],
                        controller: [
                                write      : true,
                                dms        : true,
                                url        : 'pm/sla-support',
                                permissions: [
                                        read : ['sla#customer'],
                                        write: ['sla#customer']
                                ]
                        ]
                ],

                slaSupportState: [
                        repository: [
                                model   : [bean: ref('slaSupportModel')],
                                enumPath: 'workflow.state'
                        ],
                        controller: [
                                url        : 'enum/sla-support-state',
                                permissions: [
                                        read: ['sla#customer']
                                ]
                        ]
                ]
        ]

        def interfaceSettingsConfig = [
                applicationInterfaceSettings: [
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
                userInterfaceSettings       : [
                        repository: [
                                model     : [bean: ref('userInterfaceSettingsModel')],
                                collection: 'global.ui.userInterfaceSettings',
                                extension : [bean: ref('userInterfaceSettingsRepositoryExtension')]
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

        RestMongoConfigDsl.apply(this, securityConfig, ['security'])

        //uncomment for SQL version
        RestMongoConfigDsl.apply(this, SqlEventApplicationContext.config())
        RestMongoConfigDsl.apply(this, pmConfig, ['pm'])
        RestMongoConfigDsl.apply(this, globalConfig, ['common'])
        RestMongoConfigDsl.apply(this, NotificationApplicationContext.config(), ['common'])
        RestMongoConfigDsl.apply(this, slaConfig, ['sla'])
        RestMongoConfigDsl.apply(this, interfaceSettingsConfig, ['ui'])

}

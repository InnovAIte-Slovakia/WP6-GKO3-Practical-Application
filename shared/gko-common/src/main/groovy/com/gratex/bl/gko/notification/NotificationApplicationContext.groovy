// Generated/modified by AI Kilo Code 7.8.40, used model litellm/google/claude-sonnet-5-5
// Modified by AI Kilo Code 7.8.40, used model litellm/deepseek-v4.1-flash: one-segment profile URLs for the generic router
package com.gratex.bl.gko.notification

import com.gratex.bl.model.SecurityModel

import static com.gratex.bl.config.RestMongoConfigDsl.ref

/**
 * Repository/controller configuration of the notification subsystem.
 *
 * <p>The configuration keys are the single source of the bean names: {@code RestMongoConfigDsl}
 * derives {@code <key>Repository} and {@code <key>Service} from them, and the collector and the
 * dispatcher look those beans up through {@link NotificationBeans}. The profile keys are the
 * {@code PROFILE_KEY} constants of the typed profile models, so a model and its repository can
 * never drift apart.</p>
 *
 * <p>There are two entry points. {@link #config()} registers the outbox only and is what an
 * application that does not use typed profiles calls. {@link #profileConfig()} registers the six
 * typed profiles and is added by an application that has the code tables the profile forms need
 * (see {@code NotificationTransitionsModel}, {@code NotificationFieldsModel}).</p>
 *
 * <p>Generated/modified by AI Kilo Code 7.8.40, used model litellm/google/claude-sonnet-5-5</p>
 */
class NotificationApplicationContext {

    /** Outbox only: no profile repository, so nothing is ever matched and nothing is sent. */
    static Map config() {
        return [
                (NotificationBeans.OUTBOX_KEY): [
                        repository: [
                                model     : [bean: ref('notificationOutboxModel')],
                                collection: 'global.common.notificationOutbox'
                        ],
                        controller: [
                                write      : false,
                                url        : 'common/notification-outbox',
                                permissions: [
                                        read : [SecurityModel.ALLOW_ALL],
                                        write: [SecurityModel.ALLOW_ALL]
                                ]
                        ]
                ],
                (NotificationBeans.SETTINGS_KEY): [
                        repository: [
                                model     : [bean: ref('notificationSettingsModel')],
                                collection: 'global.common.notificationSettings'
                        ],
                        controller: [
                                write      : true,
                                url        : 'common/notification-settings',
                                permissions: [
                                        read : [SecurityModel.ALLOW_ALL],
                                        write: ['pm#office', SecurityModel.BuiltInTokens.ADMIN.toString()]
                                ]
                        ]
                ],
                (NotificationBeans.DEBUG_KEY): [
                        repository: [
                                model     : [bean: ref('notificationDebugModel')],
                                collection: 'global.common.notificationDebug'
                        ],
                        controller: [
                                write      : false,
                                url        : 'common/notification-debug',
                                permissions: [
                                        read : [SecurityModel.ALLOW_ALL],
                                        write: [SecurityModel.ALLOW_ALL]
                                ]
                        ]
                ]
        ]
    }

    /**
     * The six typed notification profiles and the override collection, one endpoint each.
     * Permissions: reading is open to every user who may use notifications, writing is limited to
     * the office role that manages them.
     */
    static Map profileConfig() {
        Map result = [:]
        [
                [TaskNotificationProfileModel.PROFILE_KEY,       'taskNotificationProfileModel',       'task'],
                [ProjectNotificationProfileModel.PROFILE_KEY,    'projectNotificationProfileModel',    'project'],
                [IssueNotificationProfileModel.PROFILE_KEY,      'issueNotificationProfileModel',      'issue'],
                [SlaBugNotificationProfileModel.PROFILE_KEY,     'slaBugNotificationProfileModel',     'sla-bug'],
                [SlaChrNotificationProfileModel.PROFILE_KEY,     'slaChrNotificationProfileModel',     'sla-chr'],
                [SlaSupportNotificationProfileModel.PROFILE_KEY, 'slaSupportNotificationProfileModel', 'sla-support'],
        ].each { List<String> spec ->
            result.put(spec[0], [
                    repository: [
                            model     : [bean: ref(spec[1])],
                            collection: 'global.common.' + spec[0]
                    ],
                    controller: [
                            write      : true,
                            // The generic REST router only matches /{module}/{controller}, so the type
                            // cannot be a third path segment; each typed profile is its own controller.
                            url        : 'common/notification-profile-' + spec[2],
                            permissions: [
                                    read : [SecurityModel.ALLOW_ALL],
                                    write: ['pm#office']
                            ]
                    ]
            ])
        }
        result.put(NotificationOverrideModel.KEY, [
                repository: [
                        model     : [bean: ref('notificationOverrideModel')],
                        collection: 'global.common.' + NotificationOverrideModel.KEY,
                        extension : [bean: ref('notificationOverrideRepositoryExtension')]
                ],
                controller: [
                        write      : true,
                        url        : 'common/notification-override',
                        permissions: [
                                // every user manages their own overrides; the repository extension limits what they see
                                read : [SecurityModel.ALLOW_ALL],
                                write: [SecurityModel.ALLOW_ALL]
                        ]
                ]
        ])
        return result
    }
}

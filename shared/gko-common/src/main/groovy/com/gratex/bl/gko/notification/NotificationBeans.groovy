// Generated/modified by AI Kilo Code 7.8.40, used model litellm/google/claude-sonnet-5-5
package com.gratex.bl.gko.notification

import groovy.transform.CompileStatic

/**
 * Single source of truth for notification configuration keys and the Spring bean names derived
 * from them.
 *
 * <p>{@code RestMongoConfigDsl} derives the bean names from the configuration key: key
 * {@code notificationProfileTask} produces {@code notificationProfileTaskRepository} and
 * {@code notificationProfileTaskService}. The collector previously looked up a bean built from a
 * different word ({@code notificationPolicyRepository}) than the one the configuration produced,
 * so no profile was ever loaded. Every key and bean name is therefore defined here once and the
 * configuration and the lookup code both use these constants.</p>
 *
 * <p>Generated/modified by AI Kilo Code 7.8.40, used model litellm/google/claude-sonnet-5-5</p>
 */
@CompileStatic
final class NotificationBeans {

    /** Suffix {@code RestMongoConfigDsl} appends to a configuration key to name the repository bean. */
    static final String REPOSITORY_SUFFIX = 'Repository'

    /** Suffix {@code RestMongoConfigDsl} appends to a configuration key to name the service bean. */
    static final String SERVICE_SUFFIX = 'Service'

    /** Configuration key of the notification outbox. */
    static final String OUTBOX_KEY = 'notificationOutbox'

    /** Bean name of the outbox service, derived from {@link #OUTBOX_KEY}. */
    static final String OUTBOX_SERVICE = repositoryOrService(OUTBOX_KEY, SERVICE_SUFFIX)

    /** Bean name of the outbox repository, derived from {@link #OUTBOX_KEY}. */
    static final String OUTBOX_REPOSITORY = repositoryOrService(OUTBOX_KEY, REPOSITORY_SUFFIX)

    /** Bean name of the dispatcher component. */
    static final String OUTBOX_DISPATCHER = 'notificationOutboxDispatcher'

    /** Configuration key of the global notification settings. */
    static final String SETTINGS_KEY = 'notificationSettings'

    /** Bean name of the settings service, derived from {@link #SETTINGS_KEY}. */
    static final String SETTINGS_SERVICE = repositoryOrService(SETTINGS_KEY, SERVICE_SUFFIX)

    /** Bean name of the settings repository, derived from {@link #SETTINGS_KEY}. */
    static final String SETTINGS_REPOSITORY = repositoryOrService(SETTINGS_KEY, REPOSITORY_SUFFIX)

    /** Configuration key of the notification debug table. */
    static final String DEBUG_KEY = 'notificationDebug'

    /** Bean name of the debug service, derived from {@link #DEBUG_KEY}. */
    static final String DEBUG_SERVICE = repositoryOrService(DEBUG_KEY, SERVICE_SUFFIX)

    /** Bean name of the debug repository, derived from {@link #DEBUG_KEY}. */
    static final String DEBUG_REPOSITORY = repositoryOrService(DEBUG_KEY, REPOSITORY_SUFFIX)

    private NotificationBeans() {
    }

    /**
     * @param key configuration key
     * @return name of the repository bean {@code RestMongoConfigDsl} creates for the key
     */
    static String repositoryBean(String key) {
        return repositoryOrService(key, REPOSITORY_SUFFIX)
    }

    /**
     * @param key configuration key
     * @return name of the service bean {@code RestMongoConfigDsl} creates for the key
     */
    static String serviceBean(String key) {
        return repositoryOrService(key, SERVICE_SUFFIX)
    }

    private static String repositoryOrService(String key, String suffix) {
        if (!key) {
            throw new IllegalArgumentException('Notification configuration key must not be empty')
        }
        return key + suffix
    }
}

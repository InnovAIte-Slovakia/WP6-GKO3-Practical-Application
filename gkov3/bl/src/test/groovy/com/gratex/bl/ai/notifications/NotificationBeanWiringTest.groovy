// Generated/modified by AI Kilo Code 7.8.40, used model litellm/google/claude-sonnet-5-5
package com.gratex.bl.ai.notifications

import com.gratex.bl.config.RestMongoConfigDsl
import com.gratex.bl.gko.notification.NotificationApplicationContext
import com.gratex.bl.gko.notification.NotificationBeans
import org.junit.jupiter.api.Test
import org.springframework.beans.factory.groovy.GroovyBeanDefinitionReader
import org.springframework.beans.factory.support.DefaultListableBeanFactory

import static org.junit.jupiter.api.Assertions.assertEquals
import static org.junit.jupiter.api.Assertions.assertFalse
import static org.junit.jupiter.api.Assertions.assertThrows
import static org.junit.jupiter.api.Assertions.assertTrue

/**
 * Regression test for bean name mismatch between the notification configuration and the code
 * that looks the beans up.
 *
 * {@code RestMongoConfigDsl} names the beans after the configuration key
 * ({@code <key>Repository}, {@code <key>Service}). The collector once looked up
 * {@code notificationPolicyRepository} while the configuration produced
 * {@code notificationProfileRepository}, so no profile was ever loaded and the whole subsystem
 * silently did nothing. The test runs the real {@code RestMongoConfigDsl.apply} against a real
 * bean definition reader and compares the bean names it registers with the names
 * {@link NotificationBeans} promises.
 */
class NotificationBeanWiringTest {

    /**
     * Runs the real {@code RestMongoConfigDsl.apply} against a real Groovy bean definition reader
     * over an empty (never refreshed) container and returns the bean names it registered. The DSL
     * only registers definitions, so nothing is instantiated and no database is needed.
     */
    private static List<String> registeredBeanNames() {
        DefaultListableBeanFactory factory = new DefaultListableBeanFactory()
        GroovyBeanDefinitionReader reader = new GroovyBeanDefinitionReader(factory)
        def context = [beans: [owner: reader]]
        RestMongoConfigDsl.apply(context, NotificationApplicationContext.config(), ['common'])
        return factory.beanDefinitionNames.toList()
    }

    @Test
    void outboxBeansAreRegisteredUnderTheNamesTheCodeLooksUp() {
        List<String> names = registeredBeanNames()

        assertTrue(names.contains(NotificationBeans.OUTBOX_REPOSITORY),
                "Repository bean ${NotificationBeans.OUTBOX_REPOSITORY} is not registered, registered: ${names}")
        assertTrue(names.contains(NotificationBeans.OUTBOX_SERVICE),
                "Service bean ${NotificationBeans.OUTBOX_SERVICE} is not registered, registered: ${names}")
    }

    @Test
    void settingsAndDebugBeansAreRegisteredUnderTheNamesTheCodeLooksUp() {
        List<String> names = registeredBeanNames()

        assertTrue(names.contains(NotificationBeans.SETTINGS_REPOSITORY),
                "Repository bean ${NotificationBeans.SETTINGS_REPOSITORY} is not registered, registered: ${names}")
        assertTrue(names.contains(NotificationBeans.SETTINGS_SERVICE),
                "Service bean ${NotificationBeans.SETTINGS_SERVICE} is not registered, registered: ${names}")
        assertTrue(names.contains(NotificationBeans.DEBUG_REPOSITORY),
                "Repository bean ${NotificationBeans.DEBUG_REPOSITORY} is not registered, registered: ${names}")
        assertTrue(names.contains(NotificationBeans.DEBUG_SERVICE),
                "Service bean ${NotificationBeans.DEBUG_SERVICE} is not registered, registered: ${names}")
    }

    @Test
    void configurationRegistersNoBeanTheCodeDoesNotKnow() {
        List<String> names = registeredBeanNames()
        Set<String> expectedRepoOrService = [
                NotificationBeans.OUTBOX_REPOSITORY, NotificationBeans.OUTBOX_SERVICE,
                NotificationBeans.SETTINGS_REPOSITORY, NotificationBeans.SETTINGS_SERVICE,
                NotificationBeans.DEBUG_REPOSITORY, NotificationBeans.DEBUG_SERVICE,
        ] as Set

        // controller beans are named after the URL, everything else must be a known bean name
        List<String> unknown = names.findAll { String name ->
            !expectedRepoOrService.contains(name) && !name.startsWith('common/')
        }
        assertEquals([], unknown, "Configuration registers beans nobody looks up: ${unknown}")
    }

    @Test
    void obsoletePolicyBeanNamesAreGone() {
        List<String> names = registeredBeanNames()

        assertFalse(names.any { String name -> name.toLowerCase().contains('policy') },
                "Names with the obsolete word 'policy' must not be registered: ${names}")
    }

    @Test
    void derivedNamesFollowTheDslConvention() {
        assertEquals('notificationOutboxRepository', NotificationBeans.OUTBOX_REPOSITORY)
        assertEquals('notificationOutboxService', NotificationBeans.OUTBOX_SERVICE)
        assertEquals('fooRepository', NotificationBeans.repositoryBean('foo'))
        assertEquals('fooService', NotificationBeans.serviceBean('foo'))
    }

    @Test
    void emptyKeyIsRejected() {
        assertThrows(IllegalArgumentException) { NotificationBeans.repositoryBean('') }
        assertThrows(IllegalArgumentException) { NotificationBeans.serviceBean(null) }
    }
}

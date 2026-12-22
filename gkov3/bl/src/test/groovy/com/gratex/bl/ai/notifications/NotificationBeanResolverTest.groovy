// Generated/modified by AI Kilo Code 7.8.40, used model litellm/google/claude-sonnet-5-5
package com.gratex.bl.ai.notifications

import com.gratex.bl.gko.notification.NotificationBeanResolver
import groovy.transform.CompileStatic
import org.junit.jupiter.api.Test
import org.springframework.context.support.GenericApplicationContext

import java.util.function.Consumer

import static org.junit.jupiter.api.Assertions.assertEquals
import static org.junit.jupiter.api.Assertions.assertNotNull
import static org.junit.jupiter.api.Assertions.assertNull
import static org.junit.jupiter.api.Assertions.assertTrue

/**
 * Unit tests of the bean lookup: the missing required bean must be reported (the silent lookup
 * hid the bean name mismatch) and reported once, not on every request.
 */
@CompileStatic
class NotificationBeanResolverTest {

    private final List<String> reports = []

    private NotificationBeanResolver resolver() {
        return new NotificationBeanResolver({ String message -> reports.add(message) } as Consumer<String>)
    }

    private static GenericApplicationContext context(Map<String, Object> beans = [:]) {
        GenericApplicationContext context = new GenericApplicationContext()
        beans.each { String name, Object bean ->
            context.beanFactory.registerSingleton(name, bean)
        }
        context.refresh()
        return context
    }

    @Test
    void existingRequiredBeanIsReturnedWithoutReport() {
        Object bean = new Object()

        Object found = resolver().required(context([present: bean]), 'present')

        assertNotNull(found)
        assertTrue(reports.isEmpty())
    }

    @Test
    void missingRequiredBeanIsReported() {
        Object found = resolver().required(context(), 'notificationMissing')

        assertNull(found)
        assertEquals(1, reports.size())
        assertTrue(reports[0].contains('notificationMissing'), reports[0])
    }

    @Test
    void missingRequiredBeanIsReportedOnlyOncePerName() {
        NotificationBeanResolver resolver = resolver()
        GenericApplicationContext context = context()

        3.times { resolver.required(context, 'notificationMissing') }
        resolver.required(context, 'otherMissing')

        assertEquals(2, reports.size())
        assertEquals(['notificationMissing', 'otherMissing'] as Set, resolver.reportedMissing())
    }

    @Test
    void nullContextIsReportedNotThrown() {
        Object found = resolver().required(null, 'anything')

        assertNull(found)
        assertEquals(1, reports.size())
    }

    @Test
    void optionalMissingBeanIsSilent() {
        NotificationBeanResolver resolver = resolver()

        assertNull(resolver.optional(context(), 'absent'))
        assertNull(resolver.optional(null, 'absent'))

        assertTrue(reports.isEmpty())
        assertTrue(resolver.reportedMissing().isEmpty())
    }

    @Test
    void optionalReturnsExistingBean() {
        assertNotNull(resolver().optional(context([present: new Object()]), 'present'))
    }
}

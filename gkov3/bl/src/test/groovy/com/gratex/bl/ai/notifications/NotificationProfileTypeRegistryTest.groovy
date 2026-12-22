// Generated/modified by AI Kilo Code 7.8.40, used model litellm/google/claude-sonnet-5-5
package com.gratex.bl.ai.notifications

import com.gratex.bl.gko.notification.NotificationEvent
import com.gratex.bl.gko.notification.NotificationProfileDefaults
import com.gratex.bl.gko.notification.NotificationProfileType
import com.gratex.bl.gko.notification.NotificationProfileTypeRegistry
import groovy.transform.CompileStatic
import org.junit.jupiter.api.Test
import org.springframework.context.support.GenericApplicationContext

import static org.junit.jupiter.api.Assertions.assertEquals
import static org.junit.jupiter.api.Assertions.assertThrows
import static org.junit.jupiter.api.Assertions.assertTrue

/**
 * Tests of the lookup of profile types: by class type, with the optional verify refinement, with
 * several types covering one class type, and the checks done when the beans are discovered.
 */
@CompileStatic
class NotificationProfileTypeRegistryTest {

    private static class TestType implements NotificationProfileType, NotificationProfileDefaults {
        final String profileKey
        final Set<String> classTypes
        Closure<Boolean> verifyBody = { true }

        TestType(String profileKey, Collection<String> classTypes) {
            this.profileKey = profileKey
            this.classTypes = new LinkedHashSet<String>(classTypes)
        }

        @Override
        boolean verify(NotificationEvent event) {
            return verifyBody.call(event)
        }
    }

    private static NotificationEvent event(String classType) {
        NotificationEvent event = new NotificationEvent()
        event.classType = classType
        event.documentId = classType + '-1'
        return event
    }

    private static NotificationProfileTypeRegistry registry(NotificationProfileType... types) {
        return new NotificationProfileTypeRegistry().withTypes(types.toList())
    }

    // ---- lookup -------------------------------------------------------

    @Test
    void typeIsFoundByItsClassType() {
        NotificationProfileType task = new TestType('notificationProfileTask', ['TSK'])
        NotificationProfileType project = new TestType('notificationProfileProject', ['PRJ'])

        List<NotificationProfileType> found = registry(task, project).typesFor(event('TSK'))

        assertEquals([task], found)
    }

    @Test
    void unknownClassTypeFindsNothing() {
        assertTrue(registry(new TestType('notificationProfileTask', ['TSK'])).typesFor(event('XYZ')).isEmpty())
    }

    @Test
    void typeCoveringSeveralClassTypes() {
        NotificationProfileType sla = new TestType('notificationProfileSla', ['ISU', 'SBUG', 'SCHR', 'SSUP'])
        NotificationProfileTypeRegistry registry = registry(sla)

        assertEquals([sla], registry.typesFor(event('SCHR')))
        assertEquals([sla], registry.typesFor(event('ISU')))
        assertTrue(registry.typesFor(event('TSK')).isEmpty())
    }

    @Test
    void nullEventOrClassTypeFindsNothing() {
        NotificationProfileTypeRegistry registry = registry(new TestType('notificationProfileTask', ['TSK']))

        assertTrue(registry.typesFor(null).isEmpty())
        assertTrue(registry.typesFor(new NotificationEvent()).isEmpty())
    }

    @Test
    void noTypesAtAllFindsNothing() {
        assertTrue(registry().typesFor(event('TSK')).isEmpty())
    }

    // ---- several types on one class type ------------------------------------

    @Test
    void everyTypeCoveringTheClassTypeApplies() {
        NotificationProfileType a = new TestType('notificationProfileA', ['TSK'])
        NotificationProfileType b = new TestType('notificationProfileB', ['TSK', 'PRJ'])

        List<NotificationProfileType> found = registry(a, b).typesFor(event('TSK'))

        assertEquals([a, b], found)
    }

    // ---- verify refinement -----------------------------------------------

    @Test
    void verifyThatRejectsExcludesTheType() {
        TestType task = new TestType('notificationProfileTask', ['TSK'])
        task.verifyBody = { false }

        assertTrue(registry(task).typesFor(event('TSK')).isEmpty())
    }

    @Test
    void verifyDecidesPerEvent() {
        TestType task = new TestType('notificationProfileTask', ['TSK'])
        task.verifyBody = { NotificationEvent e -> e.documentId == 'TSK-1' }
        NotificationProfileTypeRegistry registry = registry(task)

        NotificationEvent other = event('TSK')
        other.documentId = 'TSK-2'

        assertEquals([task], registry.typesFor(event('TSK')))
        assertTrue(registry.typesFor(other).isEmpty())
    }

    @Test
    void verifyThatThrowsExcludesTheTypeAndDoesNotPropagate() {
        TestType broken = new TestType('notificationProfileBroken', ['TSK'])
        broken.verifyBody = { throw new IllegalStateException('boom') }
        NotificationProfileType healthy = new TestType('notificationProfileHealthy', ['TSK'])

        List<NotificationProfileType> found = registry(broken, healthy).typesFor(event('TSK'))

        assertEquals([healthy], found, 'one broken type must not hide the others')
    }

    @Test
    void verifyIsNotCalledForANonCoveredClassType() {
        int calls = 0
        TestType task = new TestType('notificationProfileTask', ['TSK'])
        task.verifyBody = { calls++; true }

        registry(task).typesFor(event('PRJ'))

        assertEquals(0, calls)
    }

    // ---- discovery from Spring ------------------------------------------

    private static NotificationProfileTypeRegistry discovering(Map<String, NotificationProfileType> beans) {
        GenericApplicationContext spring = new GenericApplicationContext()
        beans.each { String name, NotificationProfileType bean -> spring.beanFactory.registerSingleton(name, bean) }
        spring.refresh()
        NotificationProfileTypeRegistry registry = new NotificationProfileTypeRegistry()
        registry.applicationContext = spring
        return registry
    }

    @Test
    void beansAreDiscoveredAndOrderedByProfileKey() {
        TestType z = new TestType('notificationProfileZ', ['PRJ'])
        TestType a = new TestType('notificationProfileA', ['TSK'])

        NotificationProfileTypeRegistry registry = discovering([z: z, a: a])

        assertEquals(['notificationProfileA', 'notificationProfileZ'], registry.profileKeys())
    }

    @Test
    void noBeansIsFine() {
        assertTrue(discovering([:]).all().isEmpty())
    }

    @Test
    void twoTypesWithTheSameProfileKeyAreRejected() {
        NotificationProfileTypeRegistry registry = discovering([
                a: new TestType('notificationProfileX', ['TSK']),
                b: new TestType('notificationProfileX', ['PRJ'])])

        IllegalStateException error = assertThrows(IllegalStateException) { registry.all() }

        assertTrue(error.message.contains('notificationProfileX'), error.message)
    }

    @Test
    void typeWithoutAnyClassTypeIsRejected() {
        NotificationProfileTypeRegistry registry = discovering([a: new TestType('notificationProfileX', [])])

        assertThrows(IllegalStateException) { registry.all() }
    }

    @Test
    void withoutAnApplicationContextThereAreNoTypes() {
        assertTrue(new NotificationProfileTypeRegistry().all().isEmpty())
    }
}

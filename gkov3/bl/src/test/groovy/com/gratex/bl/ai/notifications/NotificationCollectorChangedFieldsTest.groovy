// Generated/modified by AI Kilo Code 7.8.40, used model litellm/google/claude-sonnet-5-5
package com.gratex.bl.ai.notifications

import com.gratex.bl.dsl.DslObject
import com.gratex.bl.gko.ClassType
import com.gratex.bl.gko.notification.AbstractDocumentNotificationCollector
import com.gratex.bl.gko.notification.NotificationEvent
import com.gratex.bl.gko.notification.NotificationProfiles
import com.gratex.bl.interfaces.EntityContext
import com.gratex.bl.interfaces.TransactionContext
import com.gratex.bl.interfaces.persistence.EntityRepository
import com.gratex.bl.interfaces.workflow.WorkflowInstance
import com.gratex.bl.model.EntityModel
import com.gratex.bl.object.MapExt
import groovy.transform.CompileStatic
import org.junit.jupiter.api.Test
import org.springframework.context.support.GenericApplicationContext

import java.lang.reflect.InvocationHandler
import java.lang.reflect.Method
import java.lang.reflect.Proxy

import static com.gratex.bl.dsl.DslFactory.*
import static org.junit.jupiter.api.Assertions.assertEquals
import static org.junit.jupiter.api.Assertions.assertFalse
import static org.junit.jupiter.api.Assertions.assertNull
import static org.junit.jupiter.api.Assertions.assertTrue

/**
 * Tests that the collector fills the changed fields of a recorded transition automatically from
 * the entity and its original, and that fields added by rules override the automatic ones.
 */
@CompileStatic
class NotificationCollectorChangedFieldsTest {

    private static final DslObject MODEL = from(object([
            code    : string().entityId(),
            name    : string(),
            priority: string(),
            frozen  : string().skipHistory(),
    ])).json(false).build()

    private static final class FakeProfiles extends NotificationProfiles {
        @Override
        List<Map> all() {
            return [[code: 'NPR-TSK-1', states: ['testing'], _classTypes: ['TSK']] as Map]
        }
    }

    private static final class TestModel extends EntityModel implements ClassType {
        @Override
        String getClassType() { return 'TSK' }

        @Override
        def init() { return null }
    }

    private static final class FixedContextCollector extends AbstractDocumentNotificationCollector {
        private final TransactionContext fixed

        FixedContextCollector(TransactionContext fixed) {
            this.fixed = fixed
        }

        @Override
        protected TransactionContext resolveTransactionContext() {
            return fixed
        }
    }

    private static final class Harness {
        final FixedContextCollector collector
        final Map<String, AutoCloseable> closeables = [:]
        final TransactionContext tctx

        Harness() {
            tctx = (TransactionContext) Proxy.newProxyInstance(
                    NotificationCollectorChangedFieldsTest.classLoader, [TransactionContext] as Class[],
                    { Object proxy, Method method, Object[] args ->
                        switch (method.name) {
                            case 'getCurrentUser': return 'anna'
                            case 'getTransactionId': return null
                            case 'getCloseable': return closeables.get((String) args[0])
                            case 'putCloseable':
                                closeables.put((String) args[0], (AutoCloseable) args[1])
                                return null
                            case 'getEntityManager': return null
                            default: throw new UnsupportedOperationException("tctx.${method.name}")
                        }
                    } as InvocationHandler)
            GenericApplicationContext spring = new GenericApplicationContext()
            spring.beanFactory.registerSingleton('transactionContext', tctx)
            spring.beanFactory.registerSingleton('notificationProfiles', new FakeProfiles())
            spring.refresh()
            collector = new FixedContextCollector(tctx)
            collector.applicationContext = spring
        }

        NotificationEvent record(MapExt entity, MapExt original) {
            collector.onTransitionApplied(workflow(), context(this, entity, original))
            AbstractDocumentNotificationCollector.CollectorState state =
                    (AbstractDocumentNotificationCollector.CollectorState) closeables.get('documentNotificationCollector')
            return state.attempts.last().toEvent()
        }
    }

    private static MapExt entity(Map<String, Object> values) {
        MapExt entity = MapExt.create(MODEL)
        values.each { String key, Object value -> entity.put(key, value) }
        return entity
    }

    private static WorkflowInstance workflow() {
        return (WorkflowInstance) Proxy.newProxyInstance(
                NotificationCollectorChangedFieldsTest.classLoader, [WorkflowInstance] as Class[],
                { Object proxy, Method method, Object[] args ->
                    switch (method.name) {
                        case 'getWorkflowId': return 'taskWorkflow'
                        case 'getAction': return 'start'
                        case 'getOriginalState': return 'initial'
                        case 'getState': return 'testing'
                        case 'getStack': return []
                        default: throw new UnsupportedOperationException("workflow.${method.name}")
                    }
                } as InvocationHandler)
    }

    private static EntityContext context(Harness harness, MapExt entity, MapExt original) {
        EntityRepository repository = (EntityRepository) Proxy.newProxyInstance(
                NotificationCollectorChangedFieldsTest.classLoader, [EntityRepository] as Class[],
                { Object proxy, Method method, Object[] args ->
                    switch (method.name) {
                        case 'getName': return 'taskRepository'
                        case 'getModelBean': return new TestModel()
                        default: throw new UnsupportedOperationException("repository.${method.name}")
                    }
                } as InvocationHandler)
        return (EntityContext) Proxy.newProxyInstance(
                NotificationCollectorChangedFieldsTest.classLoader, [EntityContext] as Class[],
                { Object proxy, Method method, Object[] args ->
                    switch (method.name) {
                        case 'getTransactionContext': return harness.tctx
                        case 'getEntity': return entity
                        case 'getValueMap': return entity
                        case 'getEntityId': return entity.get('code')
                        case 'getRepository': return repository
                        case 'getRootEntity': return entity
                        case 'getOriginalValueMap': return original
                        case 'getOriginal': return original
                        default: throw new UnsupportedOperationException("context.${method.name}")
                    }
                } as InvocationHandler)
    }

    @Test
    void changedFieldsAreComputedWithoutAnyManualCall() {
        Harness harness = new Harness()

        NotificationEvent event = harness.record(
                entity([code: 'TSK-1', name: 'A', priority: 'critical']),
                entity([code: 'TSK-1', name: 'A', priority: 'low']))

        assertEquals(['priority'], event.changedFields.keySet() as List)
        assertEquals('low', event.oldValue('priority'))
        assertEquals('critical', event.newValue('priority'))
        assertTrue(event.changedTo('priority', ['critical']))
    }

    @Test
    void skipHistoryChangeIsNotReported() {
        Harness harness = new Harness()

        NotificationEvent event = harness.record(
                entity([code: 'TSK-1', priority: 'low', frozen: 'f2']),
                entity([code: 'TSK-1', priority: 'low', frozen: 'f1']))

        assertTrue(event.changedFields.isEmpty())
    }

    @Test
    void manualChangeOverridesTheAutomaticNewValue() {
        Harness harness = new Harness()
        harness.collector.addChangedField('priority', 'blocker')

        NotificationEvent event = harness.record(
                entity([code: 'TSK-1', priority: 'critical']),
                entity([code: 'TSK-1', priority: 'low']))

        assertEquals('blocker', event.newValue('priority'))
        assertEquals('low', event.oldValue('priority'), 'the old value comes from the automatic diff')
    }

    @Test
    void manualChangeOfAFieldThatDidNotChangeIsReported() {
        Harness harness = new Harness()
        harness.collector.addChangedField('name', 'RECALCULATED')

        NotificationEvent event = harness.record(
                entity([code: 'TSK-1', name: 'A', priority: 'low']),
                entity([code: 'TSK-1', name: 'A', priority: 'low']))

        assertTrue(event.changed('name'))
        assertEquals('RECALCULATED', event.newValue('name'))
        assertEquals('A', event.oldValue('name'), 'the old value comes from the original entity')
    }

    @Test
    void creationHasNoOriginalAndReportsFilledFieldsWithNullOldValue() {
        Harness harness = new Harness()

        NotificationEvent event = harness.record(entity([code: 'TSK-1', name: 'N']), null)

        assertTrue(event.changed('name'))
        assertNull(event.oldValue('name'))
        assertEquals('N', event.newValue('name'))
    }

    @Test
    void plainMapEntityFallsBackToManualChangesOnly() {
        // not model bound: nothing to diff automatically, and nothing may blow up
        Harness harness = new Harness()
        harness.collector.addChangedField('priority', 'critical')
        MapExt plain = new MapExt(null)
        plain.put('code', 'TSK-1')
        plain.put('priority', 'critical')

        NotificationEvent event = harness.record(plain, null)

        assertEquals(['priority'], event.changedFields.keySet() as List)
        assertEquals('critical', event.newValue('priority'))
    }

    @Test
    void noChangeAndNoManualEntryGivesNoChangedFields() {
        Harness harness = new Harness()

        NotificationEvent event = harness.record(
                entity([code: 'TSK-1', priority: 'low']),
                entity([code: 'TSK-1', priority: 'low']))

        assertFalse(event.changedFields.containsKey('priority'))
        assertTrue(event.changedFields.isEmpty())
    }

    @Test
    void eachRecordedTransitionGetsItsOwnChangedFields() {
        Harness harness = new Harness()

        NotificationEvent first = harness.record(
                entity([code: 'TSK-1', priority: 'high']), entity([code: 'TSK-1', priority: 'low']))
        NotificationEvent second = harness.record(
                entity([code: 'TSK-1', priority: 'critical']), entity([code: 'TSK-1', priority: 'high']))

        assertEquals('high', first.newValue('priority'))
        assertEquals('critical', second.newValue('priority'))
        assertEquals('high', second.oldValue('priority'))
    }
}

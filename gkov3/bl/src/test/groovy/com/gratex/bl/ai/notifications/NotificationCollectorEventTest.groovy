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
import com.gratex.bl.object.ListExt
import com.gratex.bl.object.MapExt
import groovy.transform.CompileStatic
import org.junit.jupiter.api.Test
import org.springframework.context.support.GenericApplicationContext

import java.lang.reflect.InvocationHandler
import java.lang.reflect.Method
import java.lang.reflect.Proxy

import static org.junit.jupiter.api.Assertions.assertEquals
import static org.junit.jupiter.api.Assertions.assertNull
import static org.junit.jupiter.api.Assertions.assertTrue

/**
 * Tests the collector as a whole at the point this step changes: what a recorded transition
 * carries (author, project codes) and which transitions are recorded at all.
 *
 * The collector is driven through its real {@code onTransitionApplied} entry point with proxies
 * for the transaction and entity contexts, as the other rule unit tests of this project do. A
 * fake {@link NotificationProfiles} stands in for the cached profile repositories.
 */
@CompileStatic
class NotificationCollectorEventTest {

    private static final class FakeProfiles extends NotificationProfiles {
        private final List<Map> profiles

        FakeProfiles(List<Map> profiles) {
            this.profiles = profiles
        }

        @Override
        List<Map> all() {
            return profiles
        }
    }

    private static final class TestModel extends EntityModel implements ClassType {
        private final String type

        TestModel(String type) {
            this.type = type
        }

        @Override
        String getClassType() {
            return type
        }

        @Override
        def init() {
            return null
        }
    }

    /**
     * The production class resolves the transaction context from Spring by type. The test supplies
     * it directly, because the proxy is registered under a name and the lookup by type is not what
     * is being tested.
     */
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

    /** Exposes the recorded state, which the production class keeps in the transaction context. */
    private static final class Harness {
        final FixedContextCollector collector
        final Map<String, AutoCloseable> closeables = [:]
        final TransactionContext tctx

        Harness(String currentUser, List<Map> profiles) {
            tctx = (TransactionContext) Proxy.newProxyInstance(
                    NotificationCollectorEventTest.classLoader, [TransactionContext] as Class[],
                    { Object proxy, Method method, Object[] args ->
                        switch (method.name) {
                            case 'getCurrentUser': return currentUser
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
            spring.beanFactory.registerSingleton('notificationProfiles', new FakeProfiles(profiles))
            spring.refresh()

            collector = new FixedContextCollector(tctx)
            collector.applicationContext = spring
        }

        List<Map> attempts() {
            return (List<Map>) collector.snapshot().get('attempts')
        }
    }

    private static MapExt map(Map<String, Object> entries) {
        MapExt result = new MapExt(null)
        entries.each { String key, Object value -> result.put(key, value) }
        return result
    }

    private static ListExt<MapExt> path(List<List<String>> items) {
        ListExt<MapExt> list = new ListExt<MapExt>((DslObject) null)
        items.each { List<String> item -> list.add(map([classType: item[0], parentId: item[1]])) }
        return list
    }

    private static WorkflowInstance workflow() {
        return (WorkflowInstance) Proxy.newProxyInstance(
                NotificationCollectorEventTest.classLoader, [WorkflowInstance] as Class[],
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

    private static EntityContext entityContext(Harness harness, String classType, MapExt entity) {
        EntityRepository repository = (EntityRepository) Proxy.newProxyInstance(
                NotificationCollectorEventTest.classLoader, [EntityRepository] as Class[],
                { Object proxy, Method method, Object[] args ->
                    switch (method.name) {
                        case 'getName': return 'taskRepository'
                        case 'getModelBean': return new TestModel(classType)
                        case 'entityId': return ((Map) args[0]).get('code')
                        default: throw new UnsupportedOperationException("repository.${method.name}")
                    }
                } as InvocationHandler)
        return (EntityContext) Proxy.newProxyInstance(
                NotificationCollectorEventTest.classLoader, [EntityContext] as Class[],
                { Object proxy, Method method, Object[] args ->
                    switch (method.name) {
                        case 'getTransactionContext': return harness.tctx
                        case 'getEntity': return entity
                        case 'getValueMap': return entity
                        case 'getEntityId': return entity.get('code')
                        case 'getRepository': return repository
                        case 'getRootEntity': return entity
                        case 'getOriginalValueMap': return null
                        case 'getOriginal': return null
                        default: throw new UnsupportedOperationException("context.${method.name}")
                    }
                } as InvocationHandler)
    }

    private static MapExt task() {
        return map([code: 'TSK-1', classType: 'TSK', path: path([['PRJ', 'ROOT'], ['PRJ', 'CHILD'], ['TSK', 'TSK-0']])])
    }

    private static final List<Map> TASK_PROFILE = [[
            code: 'NPR-TSK-1', states: ['testing'], _classTypes: ['TSK']
    ] as Map]

    @Test
    void recordedTransitionCarriesTheAuthor() {
        Harness harness = new Harness('anna', TASK_PROFILE)

        harness.collector.onTransitionApplied(workflow(), entityContext(harness, 'TSK', task()))

        List<Map> attempts = harness.attempts()
        assertEquals(1, attempts.size())
        assertEquals('anna', attempts[0].get('user'))
    }

    @Test
    void transitionWithoutUserHasNoAuthor() {
        // batch, cron and event processing run without a user
        Harness harness = new Harness(null, TASK_PROFILE)

        harness.collector.onTransitionApplied(workflow(), entityContext(harness, 'TSK', task()))

        assertNull(harness.attempts()[0].get('user'))
    }

    @Test
    void recordedTransitionCarriesAllProjectCodesOfThePath() {
        Harness harness = new Harness('anna', TASK_PROFILE)

        harness.collector.onTransitionApplied(workflow(), entityContext(harness, 'TSK', task()))

        assertEquals(['ROOT', 'CHILD'], harness.attempts()[0].get('projectCodes'))
    }

    @Test
    void projectAddsItsOwnCodeToTheProjectCodes() {
        Harness harness = new Harness('anna', [[code: 'NPR-PRJ-1', states: ['testing'], _classTypes: ['PRJ']] as Map])
        MapExt project = map([code: 'SELF', classType: 'PRJ', path: path([['PRJ', 'ROOT']])])

        harness.collector.onTransitionApplied(workflow(), entityContext(harness, 'PRJ', project))

        assertEquals(['ROOT', 'SELF'], harness.attempts()[0].get('projectCodes'))
    }

    @Test
    void transitionOfAnUnwatchedClassTypeIsNotRecorded() {
        // the only profile belongs to PRJ, so a task transition must not even be snapshotted
        Harness harness = new Harness('anna', [[code: 'NPR-PRJ-1', states: ['testing'], _classTypes: ['PRJ']] as Map])

        harness.collector.onTransitionApplied(workflow(), entityContext(harness, 'TSK', task()))

        assertTrue(harness.attempts().isEmpty())
    }

    @Test
    void nothingIsRecordedWhenNoProfileExists() {
        Harness harness = new Harness('anna', [])

        harness.collector.onTransitionApplied(workflow(), entityContext(harness, 'TSK', task()))

        assertTrue(harness.attempts().isEmpty())
    }

    @Test
    void disabledProfileDoesNotMakeATypeWatched() {
        Harness harness = new Harness('anna', [[code: 'NPR-TSK-1', states: ['testing'], _classTypes: ['TSK'], disabled: true] as Map])

        harness.collector.onTransitionApplied(workflow(), entityContext(harness, 'TSK', task()))

        assertTrue(harness.attempts().isEmpty())
    }

    @Test
    void attemptBecomesAnEventWithCopiesOfItsData() {
        Harness harness = new Harness('anna', TASK_PROFILE)
        harness.collector.onTransitionApplied(workflow(), entityContext(harness, 'TSK', task()))

        AbstractDocumentNotificationCollector.CollectorState state =
                (AbstractDocumentNotificationCollector.CollectorState) harness.closeables.get('documentNotificationCollector')
        NotificationEvent event = state.attempts[0].toEvent()

        assertEquals('TSK', event.classType)
        assertEquals('TSK-1', event.documentId)
        assertEquals('taskWorkflow', event.workflowId)
        assertEquals('start', event.action)
        assertEquals('initial', event.sourceState)
        assertEquals('testing', event.targetState)
        assertEquals('anna', event.user)
        assertEquals(['ROOT', 'CHILD'], event.projectCodes)

        event.projectCodes.add('X')
        assertEquals(['ROOT', 'CHILD'], state.attempts[0].projectCodes, 'the event must hold a copy, not the attempt list')
    }

    @Test
    void manuallyAddedChangedFieldBecomesAnEventChangeWithOnlyTheNewValue() {
        Harness harness = new Harness('anna', TASK_PROFILE)
        harness.collector.addChangedField('taskPriority', 'critical')
        harness.collector.onTransitionApplied(workflow(), entityContext(harness, 'TSK', task()))

        AbstractDocumentNotificationCollector.CollectorState state =
                (AbstractDocumentNotificationCollector.CollectorState) harness.closeables.get('documentNotificationCollector')
        NotificationEvent event = state.attempts[0].toEvent()

        assertTrue(event.changed('taskPriority'))
        assertEquals('critical', event.newValue('taskPriority'))
        assertNull(event.oldValue('taskPriority'))
    }
}

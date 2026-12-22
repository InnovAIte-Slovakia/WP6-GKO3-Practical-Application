// Generated/modified by AI Kilo Code 7.8.40, used model litellm/google/claude-sonnet-5-5
package com.gratex.bl.ai.notifications

import com.gratex.bl.dsl.DslObject
import com.gratex.bl.gko.ClassType
import com.gratex.bl.gko.notification.AbstractDocumentNotificationCollector
import com.gratex.bl.gko.notification.NotificationProfileDefaults
import com.gratex.bl.gko.notification.NotificationProfileType
import com.gratex.bl.gko.notification.NotificationProfileTypeRegistry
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
import static org.junit.jupiter.api.Assertions.assertFalse
import static org.junit.jupiter.api.Assertions.assertTrue

/**
 * Tests the whole decision path of the collector, from a recorded transition to the recipients of
 * the outbox record: profile, profile functions, the users' overrides and the author exclusion.
 *
 * <p>The collector is driven through {@code buildOutboxRecords}, the step that turns recorded
 * transitions into records, with fakes for the profile cache and the user lookup. Recipients are
 * written as e-mail addresses so no user repository is needed to resolve them.</p>
 */
@CompileStatic
class NotificationCollectorOverridesTest {

    private static final String KEY = 'notificationProfileTask'

    private static Map profile(Map more = [:]) {
        return ([code: 'NPR-TSK-1', states: ['testing'], recipients: ['a@example.org', 'b@example.org'],
                 (NotificationProfiles.PROFILE_KEY_PROPERTY): KEY, _classTypes: ['TSK'],
                 version: [major: 1, minor: 0]] + more) as Map
    }

    private static class FakeProfiles extends NotificationProfiles {
        final List<Map> profiles
        final List<Map> overrides

        FakeProfiles(List<Map> profiles, List<Map> overrides) {
            this.profiles = profiles
            this.overrides = overrides
        }

        @Override
        List<Map> all() {
            return profiles
        }

        @Override
        Map<String, Collection<Map>> overridesOf(Collection<String> users, String profileType) {
            Map<String, Collection<Map>> result = new LinkedHashMap<>()
            overrides.each { Map o ->
                String subject = String.valueOf(o.get('subject'))
                if (users.contains(subject) && profileType == o.get('profileType')) {
                    result.computeIfAbsent(subject) { String k -> new ArrayList<Map>() }.add(o)
                }
            }
            return result
        }
    }

    private static class TaskType implements NotificationProfileType, NotificationProfileDefaults {
        String getProfileKey() { return KEY }

        Set<String> getClassTypes() { return ['TSK'] as Set }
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

        List<Map<String, Object>> records() {
            CollectorState state = (CollectorState) fixed.getCloseable('documentNotificationCollector')
            return buildOutboxRecords(state.attempts)
        }
    }

    private final Map<String, AutoCloseable> closeables = [:]

    private FixedContextCollector collector(String author, List<Map> profiles, List<Map> overrides) {
        TransactionContext tctx = (TransactionContext) Proxy.newProxyInstance(
                NotificationCollectorOverridesTest.classLoader, [TransactionContext] as Class[],
                { Object proxy, Method method, Object[] args ->
                    switch (method.name) {
                        case 'getCurrentUser': return author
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
        spring.beanFactory.registerSingleton('notificationProfiles', new FakeProfiles(profiles, overrides))
        spring.beanFactory.registerSingleton('notificationProfileTypeRegistry',
                new NotificationProfileTypeRegistry().withTypes([new TaskType()]))
        spring.refresh()
        FixedContextCollector collector = new FixedContextCollector(tctx)
        collector.applicationContext = spring
        return collector
    }

    private static MapExt task() {
        MapExt entity = new MapExt(null)
        entity.put('code', 'TSK-1')
        entity.put('classType', 'TSK')
        entity.put('path', new ListExt<MapExt>((DslObject) null))
        return entity
    }

    private static WorkflowInstance workflow() {
        return (WorkflowInstance) Proxy.newProxyInstance(
                NotificationCollectorOverridesTest.classLoader, [WorkflowInstance] as Class[],
                { Object proxy, Method method, Object[] args ->
                    switch (method.name) {
                        case 'getWorkflowId': return 'taskWorkflow'
                        case 'getAction': return 'forTesting'
                        case 'getOriginalState': return 'initial'
                        case 'getState': return 'testing'
                        case 'getStack': return []
                        default: throw new UnsupportedOperationException("workflow.${method.name}")
                    }
                } as InvocationHandler)
    }

    private List<String> recipients(String author, List<Map> profiles, List<Map> overrides) {
        FixedContextCollector collector = collector(author, profiles, overrides)
        MapExt entity = task()
        EntityRepository repository = (EntityRepository) Proxy.newProxyInstance(
                NotificationCollectorOverridesTest.classLoader, [EntityRepository] as Class[],
                { Object proxy, Method method, Object[] args ->
                    switch (method.name) {
                        case 'getName': return 'taskRepository'
                        case 'getModelBean': return new TestModel()
                        default: throw new UnsupportedOperationException("repository.${method.name}")
                    }
                } as InvocationHandler)
        EntityContext context = (EntityContext) Proxy.newProxyInstance(
                NotificationCollectorOverridesTest.classLoader, [EntityContext] as Class[],
                { Object proxy, Method method, Object[] args ->
                    switch (method.name) {
                        case 'getTransactionContext': return collector.@fixed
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
        collector.onTransitionApplied(workflow(), context)
        List<Map<String, Object>> records = collector.records()
        return records.isEmpty() ? [] : (records[0].get('recipients') as List<String>)
    }

    private static Map override(String user, Map more = [:]) {
        return ([code: 'NOV-' + user, subject: user, profileType: KEY] + more) as Map
    }

    // ---- baseline ----------------------------------------------------------------

    @Test
    void withoutOverridesEveryRecipientOfTheProfileIsNotified() {
        assertEquals(['a@example.org', 'b@example.org'], recipients('author', [profile()], []))
    }

    // ---- overrides narrow ------------------------------------------------------------

    @Test
    void mutedUserIsLeftOut() {
        // the recipients of this profile are e-mail addresses, so the override is keyed by the same text
        assertEquals(['b@example.org'], recipients('author', [profile()], [override('a@example.org', [muted: true])]))
    }

    @Test
    void overrideOfSomeoneWhoIsNotARecipientAddsNobody() {
        List<String> result = recipients('author', [profile()], [override('stranger', [project: 'ROOT'])])

        assertEquals(['a@example.org', 'b@example.org'], result)
        assertFalse(result.contains('stranger'))
    }

    @Test
    void overrideOfAnotherProfileTypeIsNotUsed() {
        Map other = override('a@example.org', [muted: true, profileType: 'notificationProfileProject'])

        assertEquals(['a@example.org', 'b@example.org'], recipients('author', [profile()], [other]))
    }

    @Test
    void outdatedOverrideDoesNotNarrowButStillMutes() {
        Map outdated = override('a@example.org', [removeStates: ['testing'], profileMajor: 0])
        Map mutedAndOutdated = override('b@example.org', [muted: true, profileMajor: 0])

        assertEquals([], recipients('author', [profile()], [outdated, mutedAndOutdated]).findAll { String r -> r == 'b@example.org' })
        assertEquals(['a@example.org'], recipients('author', [profile()], [outdated, mutedAndOutdated]))
    }

    // ---- author exclusion ----------------------------------------------------------------

    @Test
    void authorIsExcludedByDefault() {
        assertEquals(['b@example.org'], recipients('a@example.org', [profile()], []))
    }

    @Test
    void profileMayKeepTheAuthor() {
        assertEquals(['a@example.org', 'b@example.org'], recipients('a@example.org', [profile([excludeAuthor: false])], []))
    }

    @Test
    void usersOverrideMayKeepThemselvesAsRecipient() {
        List<String> result = recipients('a@example.org', [profile()], [override('a@example.org', [excludeAuthor: false])])

        assertTrue(result.contains('a@example.org'), 'the user asked to be told about their own changes')
    }

    @Test
    void usersOverrideMayExcludeThemselvesWhenTheProfileKeepsAuthors() {
        List<String> result = recipients('a@example.org', [profile([excludeAuthor: false])], [override('a@example.org', [excludeAuthor: true])])

        assertFalse(result.contains('a@example.org'))
    }

    @Test
    void noAuthorMeansNobodyIsExcluded() {
        assertEquals(['a@example.org', 'b@example.org'], recipients(null, [profile()], []))
    }
}

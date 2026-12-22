// Generated/modified by AI Kilo Code 7.8.40, used model litellm/google/claude-sonnet-5-5
// Modified by AI Kilo Code 7.8.40, used model litellm/deepseek-v4.1-flash: guard the two-segment profile controller URLs
package com.gratex.bl.ai.notifications

import com.gratex.bl.config.RestMongoConfigDsl
import com.gratex.bl.gko.notification.IssueNotificationProfileModel
import com.gratex.bl.gko.notification.NotificationApplicationContext
import com.gratex.bl.gko.notification.NotificationEvent
import com.gratex.bl.gko.notification.NotificationProfileType
import com.gratex.bl.gko.notification.ProjectNotificationProfileModel
import com.gratex.bl.gko.notification.SlaBugNotificationProfileModel
import com.gratex.bl.gko.notification.SlaChrNotificationProfileModel
import com.gratex.bl.gko.notification.SlaItemNotificationProfileInterface
import com.gratex.bl.gko.notification.SlaSupportNotificationProfileModel
import com.gratex.bl.gko.notification.TaskNotificationProfileModel
import com.gratex.bl.interfaces.persistence.EntityFinder
import com.gratex.bl.interfaces.persistence.EntityRepository
import com.gratex.bl.object.MapExt
import groovy.transform.CompileStatic
import org.bson.conversions.Bson
import org.junit.jupiter.api.Test
import org.springframework.beans.factory.groovy.GroovyBeanDefinitionReader
import org.springframework.beans.factory.support.DefaultListableBeanFactory

import java.lang.reflect.InvocationHandler
import java.lang.reflect.Method
import java.lang.reflect.Proxy

import static org.junit.jupiter.api.Assertions.assertEquals
import static org.junit.jupiter.api.Assertions.assertFalse
import static org.junit.jupiter.api.Assertions.assertTrue

/**
 * Tests of the six typed profile models: what they declare (class types, repository keys) and what
 * their developer written {@code recipients} function returns for each type.
 *
 * <p>The models are instantiated directly. Their dependencies are plain fields, so the test sets
 * the one it needs, the project member repository, and does not start Spring.</p>
 */
@CompileStatic
class NotificationProfileModelsTest {

    // ---- member repository stand-in ----------------------------------------

    private static EntityRepository members(List<Map> rows) {
        EntityFinder finder = (EntityFinder) Proxy.newProxyInstance(
                NotificationProfileModelsTest.classLoader, [EntityFinder] as Class[],
                { Object proxy, Method method, Object[] args ->
                    switch (method.name) {
                        case 'securityFilter':
                        case 'cache':
                            return proxy
                        case 'toArray':
                            return rows.collect { Map row ->
                                MapExt map = new MapExt(null)
                                row.each { Object key, Object value -> map.put(String.valueOf(key), value) }
                                map
                            }
                        default:
                            throw new UnsupportedOperationException('finder.' + method.name)
                    }
                } as InvocationHandler)
        return (EntityRepository) Proxy.newProxyInstance(
                NotificationProfileModelsTest.classLoader, [EntityRepository] as Class[],
                { Object proxy, Method method, Object[] args ->
                    if (method.name == 'find' && args != null && args.length == 1 && args[0] instanceof Bson) {
                        return finder
                    }
                    throw new UnsupportedOperationException('repository.' + method.name)
                } as InvocationHandler)
    }

    private static Map member(String user, String... roles) {
        Map row = [project: 'P', user: user] as Map
        roles.each { String role -> row.put(role, true) }
        return row
    }

    private static NotificationEvent event(String classType, Map<String, Object> entity, List<String> projects = ['ROOT', 'CHILD']) {
        NotificationEvent event = new NotificationEvent()
        event.classType = classType
        event.documentId = classType + '-1'
        event.projectCodes = projects
        event.entity = new LinkedHashMap<String, Object>(entity)
        return event
    }

    private static TaskNotificationProfileModel task(List<Map> rows) {
        TaskNotificationProfileModel model = new TaskNotificationProfileModel()
        model.projectMemberRepository = members(rows)
        return model
    }

    // ---- declarations ---------------------------------------------------------

    private static List<NotificationProfileType> allTypes() {
        return [
                new TaskNotificationProfileModel(), new ProjectNotificationProfileModel(), new IssueNotificationProfileModel(),
                new SlaBugNotificationProfileModel(), new SlaChrNotificationProfileModel(), new SlaSupportNotificationProfileModel(),
        ] as List<NotificationProfileType>
    }

    @Test
    void everyTypeCoversExactlyItsOwnClassType() {
        assertEquals(['TSK'] as Set, new TaskNotificationProfileModel().classTypes)
        assertEquals(['PRJ'] as Set, new ProjectNotificationProfileModel().classTypes)
        assertEquals(['ISU'] as Set, new IssueNotificationProfileModel().classTypes)
        assertEquals(['SBUG'] as Set, new SlaBugNotificationProfileModel().classTypes)
        assertEquals(['SCHR'] as Set, new SlaChrNotificationProfileModel().classTypes)
        assertEquals(['SSUP'] as Set, new SlaSupportNotificationProfileModel().classTypes)
    }

    @Test
    void everyTypeHasItsOwnProfileKey() {
        List<String> keys = allTypes().collect { NotificationProfileType type -> type.profileKey }

        assertEquals(6, keys.size())
        assertEquals(6, keys.toSet().size(), "profile keys must be unique: ${keys}")
    }

    @Test
    void everyClassTypeIsCoveredByExactlyOneType() {
        List<String> covered = allTypes().collectMany { NotificationProfileType type -> type.classTypes as List<String> }

        assertEquals(['TSK', 'PRJ', 'ISU', 'SBUG', 'SCHR', 'SSUP'].toSet(), covered.toSet())
        assertEquals(covered.size(), covered.toSet().size())
    }

    @Test
    void profileKeysFollowTheNamingConvention() {
        allTypes().each { NotificationProfileType type ->
            assertTrue(type.profileKey.startsWith('notificationProfile'), type.profileKey)
        }
    }

    @Test
    void slaTypesShareTheirImplementation() {
        [new IssueNotificationProfileModel(), new SlaBugNotificationProfileModel(),
         new SlaChrNotificationProfileModel(), new SlaSupportNotificationProfileModel()].each { Object model ->
            assertTrue(model instanceof SlaItemNotificationProfileInterface, model.getClass().name)
        }
    }

    // ---- the configuration agrees with the models --------------------------------

    @Test
    void profileConfigurationRegistersTheRepositoryBeanOfEveryType() {
        DefaultListableBeanFactory factory = new DefaultListableBeanFactory()
        GroovyBeanDefinitionReader reader = new GroovyBeanDefinitionReader(factory)
        RestMongoConfigDsl.apply([beans: [owner: reader]], NotificationApplicationContext.profileConfig(), ['common'])

        List<String> beans = factory.beanDefinitionNames.toList()

        allTypes().each { NotificationProfileType type ->
            assertTrue(beans.contains(type.profileKey + 'Repository'), "${type.profileKey}Repository missing in ${beans}")
            assertTrue(beans.contains(type.profileKey + 'Service'), "${type.profileKey}Service missing in ${beans}")
        }
    }

    @Test
    void profileConfigurationDoesNotContainTheOutbox() {
        assertFalse(NotificationApplicationContext.profileConfig().containsKey('notificationOutbox'))
        assertFalse(NotificationApplicationContext.config().keySet().any { Object key -> String.valueOf(key).startsWith('notificationProfile') })
    }

    /**
     * The generic REST router matches only {@code /{module}/{controller}}. A profile URL with a third
     * path segment is never registered and every request ends in 404, which is exactly what happened
     * before the URL was changed to {@code common/notification-profile-<type>}.
     */
    @Test
    void profileControllerUrlsHaveTheTwoSegmentsTheGenericRouterMatches() {
        NotificationApplicationContext.profileConfig().each { Object key, Object value ->
            Map spec = (Map) value
            Map controller = (Map) spec.controller
            String url = controller.url as String
            assertEquals(2, url.split('/').length,
                    "profile controller URL '${url}' must be /{module}/{controller}; the generic router cannot match three segments")
        }
    }

    // ---- task recipients -----------------------------------------------------------

    @Test
    void taskNotifiesTheMembersWithAnAllowedRole() {
        TaskNotificationProfileModel model = task([member('jano', 'tester'), member('anna', 'approver'), member('peter', 'admin')])

        Collection<String> result = model.recipients(event('TSK', [:]), [:], [])

        assertEquals(['jano', 'anna', 'peter'], result as List)
    }

    @Test
    void taskDoesNotNotifyMembersWithOnlyAnSlaRole() {
        TaskNotificationProfileModel model = task([member('jano', 'supervisor'), member('anna', 'salesUser')])

        assertTrue(model.recipients(event('TSK', [:]), [:], []).isEmpty())
    }

    @Test
    void taskKeepsTheStaticRecipientsFirst() {
        TaskNotificationProfileModel model = task([member('jano', 'tester')])

        Collection<String> result = model.recipients(event('TSK', [:]), [:], ['adam@example.com'])

        assertEquals(['adam@example.com', 'jano'], result as List)
    }

    @Test
    void taskNotifiesTheUsersAssignedDirectlyEvenIfTheyAreNoMembers() {
        TaskNotificationProfileModel model = task([])

        Collection<String> result = model.recipients(
                event('TSK', [solver: 'jano', tester: 'anna', approver: 'peter', analyst: 'eva']), [:], [])

        assertEquals(['peter', 'anna', 'jano', 'eva'].toSet(), result.toSet())
    }

    @Test
    void taskIgnoresEmptyAssignees() {
        TaskNotificationProfileModel model = task([])

        Collection<String> result = model.recipients(event('TSK', [solver: '  ', tester: null]), [:], [])

        assertTrue(result.isEmpty())
    }

    @Test
    void taskListsAMemberWhoIsAlsoAssignedOnlyOnce() {
        TaskNotificationProfileModel model = task([member('jano', 'solver')])

        Collection<String> result = model.recipients(event('TSK', [solver: 'jano']), [:], ['jano'])

        assertEquals(['jano'], result as List)
    }

    @Test
    void taskWithoutProjectsHasNoMemberRecipients() {
        TaskNotificationProfileModel model = task([member('jano', 'tester')])

        Collection<String> result = model.recipients(event('TSK', [:], []), [:], ['x'])

        assertEquals(['x'], result as List)
    }

    @Test
    void taskDefaultsAcceptEverything() {
        TaskNotificationProfileModel model = task([])

        assertTrue(model.verify(event('TSK', [:])))
        assertTrue(model.condition(event('TSK', [:]), [:]))
    }

    // ---- other types ---------------------------------------------------------------------

    @Test
    void projectNotifiesOnlyAdminsAndApprovers() {
        ProjectNotificationProfileModel model = new ProjectNotificationProfileModel()
        model.projectMemberRepository = members([member('jano', 'admin'), member('anna', 'approver'), member('peter', 'tester')])

        Collection<String> result = model.recipients(event('PRJ', [:], ['ROOT', 'SELF']), [:], [])

        assertEquals(['jano', 'anna'], result as List)
    }

    @Test
    void slaItemNotifiesSupervisorsAndTheAssignedUsers() {
        IssueNotificationProfileModel model = new IssueNotificationProfileModel()
        model.projectMemberRepository = members([member('jano', 'supervisor'), member('anna', 'tester')])

        Collection<String> result = model.recipients(
                event('ISU', [solver: 'peter', domainExpert: 'eva']), [:], [])

        assertEquals(['jano', 'peter', 'eva'].toSet(), result.toSet())
        assertFalse(result.contains('anna'), 'a plain tester is not notified about an SLA item')
    }

    @Test
    void everySlaTypeUsesTheSharedRecipientsFunction() {
        [new IssueNotificationProfileModel(), new SlaBugNotificationProfileModel(),
         new SlaChrNotificationProfileModel(), new SlaSupportNotificationProfileModel()].each { SlaItemNotificationProfileInterface model ->
            model.projectMemberRepository = members([member('jano', 'supervisor')])

            assertEquals(['jano'], model.recipients(event(model.typeCode, [:]), [:], []) as List, model.typeCode)
        }
    }

    @Test
    void slaTypesNameTheirOwnCodeType() {
        assertEquals('ISU', new IssueNotificationProfileModel().typeCode)
        assertEquals('SBUG', new SlaBugNotificationProfileModel().typeCode)
        assertEquals('SCHR', new SlaChrNotificationProfileModel().typeCode)
        assertEquals('SSUP', new SlaSupportNotificationProfileModel().typeCode)
    }
}

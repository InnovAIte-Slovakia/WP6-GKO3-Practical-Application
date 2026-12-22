// Generated/modified by AI Kilo Code 7.8.40, used model litellm/google/claude-sonnet-5-5
package com.gratex.bl.ai.notifications

import com.gratex.bl.gko.notification.NotificationEvent
import com.gratex.bl.gko.notification.TaskNotificationProfileModel
import com.gratex.bl.gko.notification.TaskRecipientSelection
import com.gratex.bl.interfaces.persistence.EntityFinder
import com.gratex.bl.interfaces.persistence.EntityRepository
import com.gratex.bl.object.MapExt
import groovy.transform.CompileStatic
import org.bson.conversions.Bson
import org.junit.jupiter.api.Test

import java.lang.reflect.InvocationHandler
import java.lang.reflect.Method
import java.lang.reflect.Proxy

import static org.junit.jupiter.api.Assertions.assertEquals
import static org.junit.jupiter.api.Assertions.assertTrue

/**
 * Tests of {@code recipientRoles} on a task profile: a profile restricted to a role notifies the
 * members of the project with that role and the user assigned to the task in that role, and nobody
 * else; a profile without roles keeps the behaviour it had before the field existed.
 */
@CompileStatic
class TaskRecipientRolesTest {

    private static EntityRepository members(List<Map> rows) {
        EntityFinder finder = (EntityFinder) Proxy.newProxyInstance(
                TaskRecipientRolesTest.classLoader, [EntityFinder] as Class[],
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
                TaskRecipientRolesTest.classLoader, [EntityRepository] as Class[],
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

    private static NotificationEvent event(Map<String, Object> entity) {
        NotificationEvent event = new NotificationEvent()
        event.classType = 'TSK'
        event.documentId = 'TSK-1'
        event.projectCodes = ['ROOT', 'CHILD']
        event.entity = new LinkedHashMap<String, Object>(entity)
        return event
    }

    private static TaskNotificationProfileModel task(List<Map> rows) {
        TaskNotificationProfileModel model = new TaskNotificationProfileModel()
        model.projectMemberRepository = members(rows)
        return model
    }

    private static final List<Map> TEAM = [
            member('tess', 'tester'), member('sol', 'solver'), member('adm', 'admin'),
            member('app', 'approver'), member('ana', 'analyst'),
    ]

    @Test
    void profileForTesterNotifiesOnlyTheTesterMembers() {
        Collection<String> result = task(TEAM).recipients(event([:]), [recipientRoles: ['tester']] as Map, [])

        assertEquals(['tess'], result as List)
    }

    @Test
    void profileForTesterNotifiesOnlyTheTesterAssignedToTheTask() {
        Collection<String> result = task([]).recipients(
                event([solver: 'sol', tester: 'tess', approver: 'app', analyst: 'ana']),
                [recipientRoles: ['tester']] as Map, [])

        assertEquals(['tess'], result as List)
    }

    @Test
    void profileForTesterCombinesMembersAndTheAssignedTesterWithoutDuplicates() {
        Collection<String> result = task(TEAM).recipients(
                event([tester: 'tess', solver: 'sol']), [recipientRoles: ['tester']] as Map, [])

        assertEquals(['tess'], result as List)
    }

    @Test
    void severalRolesAreAllNotified() {
        Collection<String> result = task(TEAM).recipients(
                event([:]), [recipientRoles: ['tester', 'solver']] as Map, [])

        assertEquals(['tess', 'sol'], result as List)
    }

    @Test
    void staticRecipientsStayWhenRolesAreChosen() {
        Collection<String> result = task(TEAM).recipients(
                event([:]), [recipientRoles: ['tester']] as Map, ['adam@example.com'])

        assertEquals(['adam@example.com', 'tess'], result as List)
    }

    @Test
    void profileWithoutRolesKeepsTheBehaviourItHadBefore() {
        Collection<String> result = task(TEAM).recipients(
                event([solver: 'sol2', tester: 'tess2']), [:], [])

        assertEquals(['tess', 'sol', 'adm', 'app', 'ana', 'tess2', 'sol2'].toSet(), (result as List).toSet())
    }

    @Test
    void emptyRolesListMeansAllRoles() {
        Collection<String> withEmpty = task(TEAM).recipients(event([:]), [recipientRoles: []] as Map, [])
        Collection<String> without = task(TEAM).recipients(event([:]), [:], [])

        assertEquals(without as List, withEmpty as List)
    }

    @Test
    void roleWithNoMemberAndNoAssigneeNotifiesNobody() {
        assertTrue(task([member('sol', 'solver')]).recipients(event([:]), [recipientRoles: ['tester']] as Map, []).isEmpty())
    }

    @Test
    void validationAcceptsTheRolesOfATask() {
        assertTrue(TaskRecipientSelection.validate(
                [recipientRoles: ['tester', 'solver', 'admin', 'approver', 'analyst']] as Map,
                TaskNotificationProfileModel.RECIPIENT_ROLES).isEmpty())
    }

    @Test
    void validationRefusesAnUnknownRoleAndAnSlaOnlyRole() {
        List<String> problems = TaskRecipientSelection.validate(
                [recipientRoles: ['tester', 'supervisor', 'boss']] as Map, TaskNotificationProfileModel.RECIPIENT_ROLES)

        assertEquals(2, problems.size())
        assertTrue(problems[0].contains("'supervisor'"))
        assertTrue(problems[1].contains("'boss'"))
    }
}

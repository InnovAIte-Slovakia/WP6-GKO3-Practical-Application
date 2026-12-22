// Generated/modified by AI Kilo Code 7.8.40, used model litellm/google/claude-sonnet-5-5
package com.gratex.bl.ai.notifications

import com.gratex.bl.gko.notification.ProjectMembersRecipients
import com.gratex.bl.gko.notification.ProjectMembersRecipientsSupport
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
 * Tests of the project member lookup: which members are chosen, and that the repository is read
 * without the security filter, which is the property the whole recipient list depends on.
 */
@CompileStatic
class ProjectMembersRecipientsTest {

    // ---- selection of members (pure) -----------------------------------------

    private static Map member(String user, String... roles) {
        Map row = [project: 'P', user: user] as Map
        roles.each { String role -> row.put(role, true) }
        return row
    }

    @Test
    void memberWithARequestedRoleIsChosen() {
        List<String> users = ProjectMembersRecipientsSupport.usersWithRole(
                [member('jano', 'tester'), member('anna', 'solver')], ['tester'])

        assertEquals(['jano'], users)
    }

    @Test
    void memberWithoutAnyRequestedRoleIsNotChosen() {
        assertTrue(ProjectMembersRecipientsSupport.usersWithRole([member('jano', 'solver')], ['tester', 'approver']).isEmpty())
    }

    @Test
    void oneOfSeveralRolesIsEnough() {
        List<String> users = ProjectMembersRecipientsSupport.usersWithRole(
                [member('jano', 'solver'), member('anna', 'approver')], ['tester', 'approver', 'solver'])

        assertEquals(['jano', 'anna'], users)
    }

    @Test
    void sameUserInSeveralProjectsAppearsOnce() {
        Map inFirst = member('jano', 'tester')
        Map inSecond = member('jano', 'tester')
        inSecond.put('project', 'Q')

        assertEquals(['jano'], ProjectMembersRecipientsSupport.usersWithRole([inFirst, inSecond], ['tester']))
    }

    @Test
    void orderOfFirstAppearanceIsKept() {
        List<String> users = ProjectMembersRecipientsSupport.usersWithRole(
                [member('c', 'tester'), member('a', 'tester'), member('b', 'tester')], ['tester'])

        assertEquals(['c', 'a', 'b'], users)
    }

    @Test
    void falseOrMissingFlagDoesNotCount() {
        Map explicitFalse = [project: 'P', user: 'jano', tester: false] as Map

        assertTrue(ProjectMembersRecipientsSupport.usersWithRole([explicitFalse], ['tester']).isEmpty())
    }

    @Test
    void rowsWithoutAUserAreSkipped() {
        Map noUser = [project: 'P', tester: true] as Map
        List<Map> rows = [noUser, null, member('jano', 'tester')]

        assertEquals(['jano'], ProjectMembersRecipientsSupport.usersWithRole(rows, ['tester']))
    }

    @Test
    void nullInputsGiveAnEmptyList() {
        assertTrue(ProjectMembersRecipientsSupport.usersWithRole(null, ['tester']).isEmpty())
        assertTrue(ProjectMembersRecipientsSupport.usersWithRole([member('jano', 'tester')], null).isEmpty())
    }

    // ---- the repository lookup ----------------------------------------------

    /** Records how the repository was queried. */
    private static class Probe {
        final List<String> calls = []
        List<Map> rows = []
        int finds
    }

    private static EntityRepository repository(Probe probe) {
        EntityFinder finder = (EntityFinder) Proxy.newProxyInstance(
                ProjectMembersRecipientsTest.classLoader, [EntityFinder] as Class[],
                { Object proxy, Method method, Object[] args ->
                    switch (method.name) {
                        case 'securityFilter':
                            probe.calls.add('securityFilter=' + args[0])
                            return proxy
                        case 'cache':
                            probe.calls.add('cache=' + args[0])
                            return proxy
                        case 'toArray':
                            return probe.rows.collect { Map row ->
                                MapExt map = new MapExt(null)
                                row.each { Object key, Object value -> map.put(String.valueOf(key), value) }
                                map
                            }
                        default:
                            throw new UnsupportedOperationException('finder.' + method.name)
                    }
                } as InvocationHandler)
        return (EntityRepository) Proxy.newProxyInstance(
                ProjectMembersRecipientsTest.classLoader, [EntityRepository] as Class[],
                { Object proxy, Method method, Object[] args ->
                    if (method.name == 'find' && args != null && args.length == 1 && args[0] instanceof Bson) {
                        probe.finds++
                        return finder
                    }
                    throw new UnsupportedOperationException('repository.' + method.name)
                } as InvocationHandler)
    }

    private static class Recipients implements ProjectMembersRecipients {
        final EntityRepository repository
        long remember = 5_000L

        Recipients(EntityRepository repository) {
            this.repository = repository
        }

        @Override
        EntityRepository getProjectMemberRepository() {
            return repository
        }

        @Override
        long rememberFor() {
            return remember
        }
    }

    @Test
    void repositoryIsReadWithoutTheSecurityFilter() {
        // with the filter the repository returns only the members of the current user's projects
        Probe probe = new Probe()
        probe.rows = [member('jano', 'tester')]

        new Recipients(repository(probe)).projectMembers(['P'], ['tester'])

        assertTrue(probe.calls.contains('securityFilter=false'), "calls: ${probe.calls}")
    }

    @Test
    void lookupReturnsTheMembersWithTheRole() {
        Probe probe = new Probe()
        probe.rows = [member('jano', 'tester'), member('anna', 'solver')]

        List<String> users = new Recipients(repository(probe)).projectMembers(['P', 'ROOT'], ['tester'])

        assertEquals(['jano'], users)
        assertEquals(1, probe.finds)
    }

    @Test
    void noProjectCodesMeansNoQuery() {
        Probe probe = new Probe()

        assertTrue(new Recipients(repository(probe)).projectMembers([], ['tester']).isEmpty())
        assertTrue(new Recipients(repository(probe)).projectMembers(null, ['tester']).isEmpty())

        assertEquals(0, probe.finds)
    }

    @Test
    void sameLookupIsRememberedForABulkChange() {
        Probe probe = new Probe()
        probe.rows = [member('jano', 'tester')]
        Recipients recipients = new Recipients(repository(probe))

        50.times { recipients.projectMembers(['P', 'ROOT'], ['tester']) }

        assertEquals(1, probe.finds, 'fifty documents of one project must cost one query')
    }

    @Test
    void differentProjectsOrRolesAreSeparateLookups() {
        Probe probe = new Probe()
        probe.rows = [member('jano', 'tester')]
        Recipients recipients = new Recipients(repository(probe))

        recipients.projectMembers(['P'], ['tester'])
        recipients.projectMembers(['Q'], ['tester'])
        recipients.projectMembers(['P'], ['solver'])

        assertEquals(3, probe.finds)
    }

    @Test
    void projectOrderDoesNotMatterForTheRememberedLookup() {
        Probe probe = new Probe()
        probe.rows = [member('jano', 'tester')]
        Recipients recipients = new Recipients(repository(probe))

        recipients.projectMembers(['P', 'Q'], ['tester'])
        recipients.projectMembers(['Q', 'P'], ['tester'])

        assertEquals(1, probe.finds)
    }

    @Test
    void rememberedLookupExpires() {
        Probe probe = new Probe()
        probe.rows = [member('jano', 'tester')]
        Recipients recipients = new Recipients(repository(probe))
        recipients.remember = 1L

        recipients.projectMembers(['P'], ['tester'])
        Thread.sleep(20)
        recipients.projectMembers(['P'], ['tester'])

        assertEquals(2, probe.finds, 'membership must reflect changes, so a lookup may not be kept for long')
    }

    @Test
    void membershipChangeIsVisibleAfterExpiry() {
        Probe probe = new Probe()
        probe.rows = [member('jano', 'tester')]
        Recipients recipients = new Recipients(repository(probe))
        recipients.remember = 1L
        assertEquals(['jano'], recipients.projectMembers(['P'], ['tester']))

        probe.rows = [member('jano', 'tester'), member('anna', 'tester')]
        Thread.sleep(20)

        assertEquals(['jano', 'anna'], recipients.projectMembers(['P'], ['tester']))
    }

    @Test
    void emptyRolesMeansEveryRole() {
        Probe probe = new Probe()
        probe.rows = [member('jano', 'supervisor'), member('anna', 'salesUser')]

        List<String> users = new Recipients(repository(probe)).projectMembers(['P'], [])

        assertEquals(['jano', 'anna'], users)
    }

    @Test
    void returnedListIsACopyTheCallerMayChange() {
        Probe probe = new Probe()
        probe.rows = [member('jano', 'tester')]
        Recipients recipients = new Recipients(repository(probe))

        recipients.projectMembers(['P'], ['tester']).add('x')

        assertEquals(['jano'], recipients.projectMembers(['P'], ['tester']))
    }
}

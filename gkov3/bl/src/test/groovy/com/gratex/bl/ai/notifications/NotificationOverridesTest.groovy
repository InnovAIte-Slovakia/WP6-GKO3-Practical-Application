// Generated/modified by AI Kilo Code 7.8.40, used model litellm/google/claude-sonnet-5-5
package com.gratex.bl.ai.notifications

import com.gratex.bl.gko.notification.NotificationEvent
import com.gratex.bl.gko.notification.NotificationOverrides
import groovy.transform.CompileStatic
import org.junit.jupiter.api.Test

import static org.junit.jupiter.api.Assertions.assertEquals
import static org.junit.jupiter.api.Assertions.assertFalse
import static org.junit.jupiter.api.Assertions.assertNull
import static org.junit.jupiter.api.Assertions.assertTrue

/**
 * Tests of applying the users' overrides to the recipients a profile function produced.
 *
 * The rule under test: an override changes what a member of the circle receives; it never adds a
 * person to the circle. The circle is decided by the developer written recipients function.
 */
@CompileStatic
class NotificationOverridesTest {

    private static final Map PROFILE = [
            code: 'NPR-TSK-1', states: ['testing', 'approved'], transitions: [], fields: [], version: [major: 1, minor: 0],
    ] as Map

    private static NotificationEvent event(String targetState, List<String> projects = ['ROOT']) {
        NotificationEvent event = new NotificationEvent()
        event.classType = 'TSK'
        event.workflowId = 'taskWorkflow'
        event.sourceState = 'initial'
        event.action = 'forTesting'
        event.targetState = targetState
        event.projectCodes = projects
        return event
    }

    private static Map override(Map values) {
        return ([code: 'NOV-1', subjectType: 'USER', profileType: 'TSK'] + values) as Map
    }

    private static List<String> names(List<NotificationOverrides.Recipient> result) {
        return result.collect { NotificationOverrides.Recipient r -> r.recipient }
    }

    private static List<NotificationOverrides.Recipient> apply(Collection<String> recipients, Map<String, Collection<Map>> overrides,
                                                                String state = 'testing') {
        return NotificationOverrides.apply(PROFILE, event(state), recipients, overrides)
    }

    // ---- no overrides ------------------------------------------------------

    @Test
    void everyoneReceivesWhenThereAreNoOverrides() {
        assertEquals(['jano', 'anna'], names(apply(['jano', 'anna'], null)))
        assertEquals(['jano', 'anna'], names(apply(['jano', 'anna'], [:])))
    }

    @Test
    void orderOfTheRecipientsIsKept() {
        assertEquals(['c', 'a', 'b'], names(apply(['c', 'a', 'b'], null)))
    }

    @Test
    void emptyOrNullRecipientsGiveNothing() {
        assertTrue(apply([], null).isEmpty())
        assertTrue(apply(null, null).isEmpty())
    }

    @Test
    void nullRecipientEntryIsSkipped() {
        assertEquals(['jano'], names(apply([null, 'jano'], null)))
    }

    // ---- an override narrows --------------------------------------------------

    @Test
    void mutedUserIsDropped() {
        List<NotificationOverrides.Recipient> result = apply(['jano', 'anna'], [jano: [override([muted: true])]])

        assertEquals(['anna'], names(result))
    }

    @Test
    void userWhoRemovedTheEventsStateIsDropped() {
        List<NotificationOverrides.Recipient> result = apply(['jano', 'anna'],
                [jano: [override([removeStates: ['testing', 'approved']])]])

        assertEquals(['anna'], names(result))
    }

    @Test
    void userWhoRemovedOnlyAnotherStateStillReceives() {
        List<NotificationOverrides.Recipient> result = apply(['jano'], [jano: [override([removeStates: ['approved']])]])

        assertEquals(['jano'], names(result))
        assertEquals(['testing'], result[0].settings.states)
    }

    @Test
    void userOutsideTheirProjectRestrictionIsDropped() {
        List<NotificationOverrides.Recipient> result = apply(['jano', 'anna'], [jano: [override([project: 'OTHER'])]])

        assertEquals(['anna'], names(result))
    }

    @Test
    void userInsideTheirProjectRestrictionReceives() {
        assertEquals(['jano'], names(apply(['jano'], [jano: [override([project: 'ROOT'])]])))
    }

    @Test
    void settingsOfEachRecipientAreTheirOwn() {
        List<NotificationOverrides.Recipient> result = apply(['jano', 'anna'], [
                jano: [override([delivery: 'DAILY_DIGEST'])],
                anna: [override([code: 'NOV-2', excludeAuthor: false])]])

        assertEquals('DAILY_DIGEST', result[0].settings.delivery)
        assertEquals('IMMEDIATE', result[1].settings.delivery)
        assertTrue(result[0].settings.excludeAuthor)
        assertFalse(result[1].settings.excludeAuthor)
    }

    // ---- an override never adds -----------------------------------------------------

    @Test
    void overrideOfAUserWhoIsNotInTheCircleHasNoEffect() {
        // Anna has an override, but the recipients function did not return her
        List<NotificationOverrides.Recipient> result = apply(['jano'], [
                anna: [override([project: 'ROOT'])],
                jano: [override([code: 'NOV-2', muted: false])]])

        assertEquals(['jano'], names(result))
        assertFalse(names(result).contains('anna'))
    }

    @Test
    void overrideCannotAddAStateThatTheProfileDoesNotHave() {
        // the event enters a state the profile does not list; no override can make it match
        List<NotificationOverrides.Recipient> result = apply(['jano'],
                [jano: [override([addStates: ['analysis'], states: ['analysis']])]], 'analysis')

        assertTrue(result.isEmpty())
    }

    @Test
    void overrideWithOnlyAProjectDoesNotAddRecipientsForThatProject() {
        List<NotificationOverrides.Recipient> result = apply([], [anna: [override([project: 'ROOT'])]])

        assertTrue(result.isEmpty())
    }

    // ---- recipients that are not user codes -----------------------------------------------

    @Test
    void emailRecipientReceivesAsTheProfileSays() {
        List<NotificationOverrides.Recipient> result = apply(['adam@example.com'], [jano: [override([muted: true])]])

        assertEquals(['adam@example.com'], names(result))
        assertNull(result[0].settings.overrideCode)
    }

    // ---- the event must still be triggering ---------------------------------------------------

    @Test
    void eventThatNoLongerMatchesAfterRemovalDropsOnlyThatUser() {
        List<NotificationOverrides.Recipient> result = apply(['jano', 'anna', 'peter'], [
                jano : [override([removeStates: ['testing', 'approved']])],
                peter: [override([code: 'NOV-2', removeStates: ['approved']])]])

        assertEquals(['anna', 'peter'], names(result))
    }

    @Test
    void stillTriggeredIsFalseWithoutAnEvent() {
        assertFalse(NotificationOverrides.stillTriggered(
                com.gratex.bl.gko.notification.NotificationEffectiveProfile.apply(PROFILE, null, []), null))
    }

    @Test
    void fieldTriggerOfTheProfileKeepsAUserWhoOnlyRemovedStates() {
        Map profile = [code: 'NPR-TSK-1', states: ['testing'], fields: ['TSK.taskPriority']] as Map
        NotificationEvent event = event('approved')
        event.changedFields = [taskPriority: [old: 'low', new: 'high'] as Map<String, Object>]

        List<NotificationOverrides.Recipient> result = NotificationOverrides.apply(profile, event, ['jano'],
                [jano: [override([removeStates: ['testing']])]])

        assertEquals(['jano'], names(result), 'the field trigger still applies to this user')
    }
}

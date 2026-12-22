// Generated/modified by AI Kilo Code 7.8.40, used model litellm/google/claude-sonnet-5-5
package com.gratex.bl.ai.notifications

import com.gratex.bl.gko.notification.NotificationOverrideValidation
import groovy.transform.CompileStatic
import org.junit.jupiter.api.Test

import static org.junit.jupiter.api.Assertions.assertEquals
import static org.junit.jupiter.api.Assertions.assertFalse
import static org.junit.jupiter.api.Assertions.assertNull
import static org.junit.jupiter.api.Assertions.assertTrue

/**
 * Tests of the validation of an override on save: only users, only known profile types, a profile
 * of the right type, and an override that actually changes something.
 */
@CompileStatic
class NotificationOverrideValidationTest {

    private static final Map<String, Collection<String>> TYPES = [
            notificationProfileTask   : ['TSK'],
            notificationProfileProject: ['PRJ'],
            notificationProfileSlaBug : ['SBUG'],
    ] as Map<String, Collection<String>>

    private static Map valid(Map more = [:]) {
        return ([subjectType: 'USER', profileType: 'notificationProfileTask', removeStates: ['testing']] + more) as Map
    }

    private static List<String> validate(Map override) {
        return NotificationOverrideValidation.validate(override, TYPES)
    }

    // ---- valid ------------------------------------------------------------------

    @Test
    void aWellFormedOverrideIsValid() {
        assertTrue(validate(valid()).isEmpty())
    }

    @Test
    void overrideForAWholeTypeIsValid() {
        assertTrue(validate(valid([profile: null])).isEmpty())
    }

    @Test
    void overrideNamingAProfileOfTheRightTypeIsValid() {
        assertTrue(validate(valid([profile: 'NPR-TSK-0123456789ABCDEF'])).isEmpty())
    }

    @Test
    void missingSubjectTypeIsAcceptedBecauseTheServerFillsTheDefault() {
        Map override = valid()
        override.remove('subjectType')

        assertTrue(validate(override).isEmpty())
    }

    // ---- subject type -------------------------------------------------------------

    @Test
    void roleOverrideIsRefused() {
        List<String> problems = validate(valid([subjectType: 'ROLE']))

        assertEquals(1, problems.size())
        assertTrue(problems[0].contains('ROLE') && problems[0].contains('USER'), problems[0])
    }

    // ---- profile type ---------------------------------------------------------------

    @Test
    void profileTypeIsRequired() {
        Map override = valid()
        override.remove('profileType')

        List<String> problems = validate(override)

        assertTrue(problems.any { String p -> p.contains('Profile type is required') }, problems.toString())
    }

    @Test
    void unknownProfileTypeIsRefused() {
        List<String> problems = validate(valid([profileType: 'notificationProfileNothing']))

        assertEquals(1, problems.size())
        assertTrue(problems[0].contains('Unknown profile type'), problems[0])
    }

    // ---- profile code --------------------------------------------------------------------

    @Test
    void profileOfAnotherTypeIsRefused() {
        List<String> problems = validate(valid([profile: 'NPR-PRJ-0123456789ABCDEF']))

        assertEquals(1, problems.size())
        assertTrue(problems[0].contains('does not belong'), problems[0])
    }

    @Test
    void profileCodeThatIsNotANotificationCodeIsRefused() {
        List<String> problems = validate(valid([profile: 'something-else']))

        assertEquals(1, problems.size())
        assertTrue(problems[0].contains('not a notification profile code'), problems[0])
    }

    @Test
    void profileCheckIsSkippedWhenTheProfileTypeIsUnknown() {
        // one problem, not two: the unknown type is already reported
        List<String> problems = validate(valid([profileType: 'notificationProfileNothing', profile: 'NPR-TSK-0123456789ABCDEF']))

        assertEquals(1, problems.size())
    }

    @Test
    void typeCodeIsReadFromTheProfileCode() {
        assertEquals('TSK', NotificationOverrideValidation.typeCodeOf('NPR-TSK-0123456789ABCDEF'))
        assertEquals('SBUG', NotificationOverrideValidation.typeCodeOf('NPR-SBUG-0123456789abcdef'))
        assertNull(NotificationOverrideValidation.typeCodeOf('NPR-TSK'))
        assertNull(NotificationOverrideValidation.typeCodeOf(null))
    }

    // ---- an override must change something ------------------------------------------------------

    @Test
    void overrideThatChangesNothingIsRefused() {
        List<String> problems = validate([subjectType: 'USER', profileType: 'notificationProfileTask'])

        assertEquals(1, problems.size())
        assertTrue(problems[0].contains('changes nothing'), problems[0])
    }

    @Test
    void eachKindOfChangeCounts() {
        assertTrue(NotificationOverrideValidation.changesSomething([removeStates: ['a']]))
        assertTrue(NotificationOverrideValidation.changesSomething([removeTransitions: ['a']]))
        assertTrue(NotificationOverrideValidation.changesSomething([removeFields: ['a']]))
        assertTrue(NotificationOverrideValidation.changesSomething([project: 'P']))
        assertTrue(NotificationOverrideValidation.changesSomething([muted: true]))
        assertTrue(NotificationOverrideValidation.changesSomething([excludeAuthor: false]))
        assertTrue(NotificationOverrideValidation.changesSomething([delivery: 'DAILY_DIGEST']))
    }

    @Test
    void defaultsAloneChangeNothing() {
        assertFalse(NotificationOverrideValidation.changesSomething([removeStates: [], muted: false, delivery: 'INHERIT', project: '  ']))
    }

    @Test
    void nullOverrideIsReported() {
        assertEquals(1, NotificationOverrideValidation.validate(null, TYPES).size())
    }

    @Test
    void everyProblemIsReported() {
        List<String> problems = validate([subjectType: 'ROLE', profileType: 'notificationProfileNothing'])

        assertEquals(3, problems.size())
    }
}

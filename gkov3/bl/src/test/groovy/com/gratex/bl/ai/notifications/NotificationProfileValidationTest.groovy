// Generated/modified by AI Kilo Code 7.8.40, used model litellm/google/claude-sonnet-5-5
package com.gratex.bl.ai.notifications

import com.gratex.bl.gko.notification.NotificationProfileSupport
import com.gratex.bl.gko.notification.NotificationProfileValidation
import groovy.transform.CompileStatic
import org.junit.jupiter.api.Test

import static org.junit.jupiter.api.Assertions.assertEquals
import static org.junit.jupiter.api.Assertions.assertFalse
import static org.junit.jupiter.api.Assertions.assertTrue

/**
 * Tests of the server side validation of a notification profile and of the generated profile code.
 */
@CompileStatic
class NotificationProfileValidationTest {

    private static final Collection<String> TASK = ['TSK']

    private static final Map<String, String> TRANSITIONS = [
            'taskWorkflow-initial-forTesting'   : 'TSK',
            'taskWorkflow-start-start'          : 'TSK',
            'projectWorkflow-start-start'       : 'PRJ',
    ]

    private static final Map<String, String> FIELDS = [
            'TSK.taskPriority': 'TSK',
            'TSK.solver'      : 'TSK',
            'PRJ.name'        : 'PRJ',
    ]

    private static List<String> validate(Map profile) {
        return NotificationProfileValidation.validate(profile, TASK, TRANSITIONS, FIELDS)
    }

    // ---- triggers ------------------------------------------------------------

    @Test
    void profileWithoutAnyTriggerIsAnError() {
        List<String> problems = validate([code: 'NPR-TSK-1', states: [], transitions: [], fields: []])

        assertEquals(1, problems.size())
        assertTrue(problems[0].contains('no trigger'), problems[0])
    }

    @Test
    void profileWithMissingTriggerPropertiesIsAnError() {
        assertEquals(1, validate([code: 'NPR-TSK-1']).size())
    }

    @Test
    void oneKindOfTriggerIsEnough() {
        assertTrue(validate([states: ['testing']]).isEmpty())
        assertTrue(validate([transitions: ['taskWorkflow-initial-forTesting']]).isEmpty())
        assertTrue(validate([fields: ['TSK.taskPriority']]).isEmpty())
    }

    // ---- transitions -------------------------------------------------------------

    @Test
    void knownTransitionOfTheRightTypeIsAccepted() {
        assertTrue(validate([transitions: ['taskWorkflow-initial-forTesting', 'taskWorkflow-start-start']]).isEmpty())
    }

    @Test
    void unknownTransitionIsRejected() {
        List<String> problems = validate([transitions: ['taskWorkflow-initial-nonsense']])

        assertEquals(1, problems.size())
        assertTrue(problems[0].contains('Unknown transition') && problems[0].contains('nonsense'), problems[0])
    }

    @Test
    void transitionOfAnotherDocumentTypeIsRejected() {
        List<String> problems = validate([transitions: ['projectWorkflow-start-start']])

        assertEquals(1, problems.size())
        assertTrue(problems[0].contains('belongs to PRJ'), problems[0])
    }

    // ---- fields ------------------------------------------------------------------

    @Test
    void knownFieldOfTheRightTypeIsAccepted() {
        assertTrue(validate([fields: ['TSK.taskPriority', 'TSK.solver']]).isEmpty())
    }

    @Test
    void unknownFieldIsRejected() {
        List<String> problems = validate([fields: ['TSK.noSuchField']])

        assertEquals(1, problems.size())
        assertTrue(problems[0].contains('Unknown field'), problems[0])
    }

    @Test
    void fieldOfAnotherDocumentTypeIsRejected() {
        List<String> problems = validate([fields: ['PRJ.name']])

        assertEquals(1, problems.size())
        assertTrue(problems[0].contains('belongs to PRJ'), problems[0])
    }

    @Test
    void everyProblemIsReported() {
        List<String> problems = validate([
                transitions: ['projectWorkflow-start-start', 'nope'],
                fields     : ['PRJ.name', 'TSK.nope']])

        assertEquals(4, problems.size())
    }

    @Test
    void typeCoveringSeveralClassTypesAcceptsAnyOfThem() {
        List<String> problems = NotificationProfileValidation.validate(
                [fields: ['TSK.solver', 'PRJ.name']], ['TSK', 'PRJ'], TRANSITIONS, FIELDS)

        assertTrue(problems.isEmpty())
    }

    @Test
    void nullProfileIsReported() {
        assertEquals(1, NotificationProfileValidation.validate(null, TASK, TRANSITIONS, FIELDS).size())
    }

    // ---- generated code ----------------------------------------------------------

    @Test
    void generatedCodeCarriesTheTypeAndIsUnique() {
        String first = NotificationProfileSupport.generateCode('TSK')
        String second = NotificationProfileSupport.generateCode('TSK')

        assertTrue(first.matches('NPR-TSK-[0-9A-F]{16}'), first)
        assertFalse(first == second)
    }

    @Test
    void codeBelongsToItsType() {
        String code = NotificationProfileSupport.generateCode('SBUG')

        assertTrue(NotificationProfileSupport.codeBelongsTo(code, 'SBUG'))
        assertFalse(NotificationProfileSupport.codeBelongsTo(code, 'SCHR'))
        assertFalse(NotificationProfileSupport.codeBelongsTo(null, 'SBUG'))
    }
}

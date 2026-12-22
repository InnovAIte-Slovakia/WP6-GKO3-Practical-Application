// Generated/modified by AI Kilo Code 7.8.40, used model litellm/google/claude-sonnet-5-5
package com.gratex.bl.ai.notifications

import com.gratex.bl.gko.notification.NotificationMatcher
import groovy.transform.CompileStatic
import org.junit.jupiter.api.Test

import static org.junit.jupiter.api.Assertions.assertEquals
import static org.junit.jupiter.api.Assertions.assertFalse
import static org.junit.jupiter.api.Assertions.assertTrue

/**
 * Unit tests of the data driven part of profile matching.
 *
 * Contract: a profile reacts when at least one configured trigger (target state, transition code,
 * changed field) matches; a profile with no trigger matches nothing; a disabled profile never
 * matches. An empty list is never a wildcard.
 */
@CompileStatic
class NotificationMatcherBaseTest {

    private static NotificationMatcher.Facts facts(String targetState = null, String transition = null,
                                                   Collection<String> changed = []) {
        NotificationMatcher.Facts facts = new NotificationMatcher.Facts()
        facts.targetState = targetState
        facts.transition = transition
        facts.changedFields = changed
        return facts
    }

    private static NotificationMatcher.MatchResult match(Map profile, NotificationMatcher.Facts facts) {
        return NotificationMatcher.match(profile, facts)
    }

    @Test
    void profileWithoutAnyTriggerMatchesNothing() {
        Map profile = [code: 'NPR-TSK-1', states: [], transitions: [], fields: []]

        assertFalse(match(profile, facts('testing', 'taskWorkflow-initial-start', ['taskPriority'])).matched)
    }

    @Test
    void missingTriggerPropertiesAreNotAWildcard() {
        assertFalse(match([code: 'NPR-TSK-1'], facts('testing', 'wf-a-b', ['x'])).matched)
    }

    @Test
    void targetStateMatches() {
        Map profile = [states: ['testing']]

        NotificationMatcher.MatchResult result = match(profile, facts('testing'))

        assertTrue(result.matched)
        assertEquals(['state:testing'], result.reasons)
    }

    @Test
    void targetStateDoesNotMatchOtherState() {
        assertFalse(match([states: ['testing']], facts('approved')).matched)
    }

    @Test
    void rejectedTransitionWithoutTargetStateDoesNotMatchStateTrigger() {
        assertFalse(match([states: ['testing']], facts(null)).matched)
    }

    @Test
    void transitionMatches() {
        Map profile = [transitions: ['taskWorkflow-initial-start']]

        NotificationMatcher.MatchResult result = match(profile, facts(null, 'taskWorkflow-initial-start'))

        assertTrue(result.matched)
        assertEquals(['transition:taskWorkflow-initial-start'], result.reasons)
    }

    @Test
    void transitionDoesNotMatchOtherAction() {
        assertFalse(match([transitions: ['taskWorkflow-initial-start']], facts(null, 'taskWorkflow-initial-cancel')).matched)
    }

    @Test
    void changedFieldMatches() {
        Map profile = [fields: ['taskPriority']]

        NotificationMatcher.MatchResult result = match(profile, facts(null, null, ['name', 'taskPriority']))

        assertTrue(result.matched)
        assertEquals(['field:taskPriority'], result.reasons)
    }

    /**
     * Regression: the field dropdown stores {@code <classType>.<field>} while the diff reports the
     * bare field name. A profile built from the dropdown never reacted to a changed field, because the
     * matcher compared the two forms directly.
     */
    @Test
    void fieldStoredAsTheDropdownCodeMatchesTheBareChangedField() {
        NotificationMatcher.Facts facts = facts(null, null, ['taskPriority'])
        facts.classType = 'TSK'

        NotificationMatcher.MatchResult result = match([fields: ['TSK.taskPriority']], facts)

        assertTrue(result.matched)
        assertEquals(['field:taskPriority'], result.reasons)
    }

    @Test
    void dropdownCodeOfAnotherClassTypeDoesNotMatch() {
        NotificationMatcher.Facts facts = facts(null, null, ['taskPriority'])
        facts.classType = 'PRJ'

        assertFalse(match([fields: ['TSK.taskPriority']], facts).matched)
    }

    @Test
    void bareNameStillMatchesWithoutAClassType() {
        assertTrue(match([fields: ['taskPriority']], facts(null, null, ['taskPriority'])).matched)
    }

    @Test
    void dropdownCodeCannotMatchWithoutAClassType() {
        assertFalse(match([fields: ['TSK.taskPriority']], facts(null, null, ['taskPriority'])).matched)
    }

    @Test
    void fieldCodeIsBuiltLikeTheDropdownCode() {
        assertEquals('TSK.taskPriority', NotificationMatcher.fieldCode('TSK', 'taskPriority'))
        assertEquals('taskPriority', NotificationMatcher.fieldCode(null, 'taskPriority'))
    }

    @Test
    void unchangedFieldDoesNotMatch() {
        assertFalse(match([fields: ['taskPriority']], facts(null, null, ['name'])).matched)
    }

    @Test
    void triggersCombineWithOr() {
        Map profile = [states: ['testing'], fields: ['taskPriority']]

        // only the field matches
        assertTrue(match(profile, facts('approved', null, ['taskPriority'])).matched)
        // only the state matches
        assertTrue(match(profile, facts('testing', null, [])).matched)
        // neither
        assertFalse(match(profile, facts('approved', null, ['name'])).matched)
    }

    @Test
    void everyMatchingTriggerIsReported() {
        Map profile = [states: ['testing'], transitions: ['wf-a-b'], fields: ['f1', 'f2']]

        NotificationMatcher.MatchResult result = match(profile, facts('testing', 'wf-a-b', ['f1', 'f2', 'other']))

        assertEquals(['state:testing', 'transition:wf-a-b', 'field:f1', 'field:f2'], result.reasons)
    }

    @Test
    void disabledProfileNeverMatches() {
        assertFalse(match([states: ['testing'], disabled: true], facts('testing')).matched)
    }

    @Test
    void disabledGivenAsTextIsHonoured() {
        assertFalse(match([states: ['testing'], disabled: 'true'], facts('testing')).matched)
    }

    @Test
    void explicitlyEnabledProfileMatches() {
        assertTrue(match([states: ['testing'], disabled: false], facts('testing')).matched)
    }

    @Test
    void nullProfileOrFactsMatchNothing() {
        assertFalse(match(null, facts('testing')).matched)
        assertFalse(match([states: ['testing']], null).matched)
    }

    @Test
    void nullEntriesInChangedFieldsAreIgnored() {
        assertFalse(match([fields: ['x']], facts(null, null, [null, 'y'])).matched)
    }

    @Test
    void resultReasonsCannotBeModified() {
        NotificationMatcher.MatchResult result = match([states: ['testing']], facts('testing'))

        try {
            result.reasons.add('x')
            org.junit.jupiter.api.Assertions.fail('reasons must be unmodifiable')
        } catch (UnsupportedOperationException expected) {
            // expected
        }
    }
}

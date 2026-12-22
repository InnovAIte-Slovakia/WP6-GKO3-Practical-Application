// Generated/modified by AI Kilo Code 7.8.40, used model litellm/google/claude-sonnet-5-5
package com.gratex.bl.ai.notifications

import com.gratex.bl.gko.notification.NotificationDiff
import groovy.transform.CompileStatic
import org.junit.jupiter.api.Test

import static org.junit.jupiter.api.Assertions.assertEquals
import static org.junit.jupiter.api.Assertions.assertNull
import static org.junit.jupiter.api.Assertions.assertTrue

/**
 * Tests of how changes added by rules by hand are merged with the automatic diff: a manual entry
 * wins, a manual value carries only the new value, and the old value is looked up.
 */
@CompileStatic
class NotificationDiffMergeTest {

    /** Builds an automatic diff from {@code field: [old, new]} literals. */
    private static Map<String, Map<String, Object>> auto(Map entries) {
        Map<String, Map<String, Object>> result = new LinkedHashMap<>()
        entries.each { Object field, Object pair ->
            List list = (List) pair
            result.put(String.valueOf(field), [old: list[0], new: list[1]] as Map<String, Object>)
        }
        return result
    }

    @Test
    void automaticChangesPassThroughWhenNothingIsAddedByHand() {
        Map<String, Map<String, Object>> result = NotificationDiff.merge(auto([priority: ['low', 'high']]), null, null)

        assertEquals('low', result.get('priority').get('old'))
        assertEquals('high', result.get('priority').get('new'))
    }

    @Test
    void manualEntryOverridesTheAutomaticNewValueAndKeepsTheAutomaticOldValue() {
        // a rule recalculated the value after the user changed it
        Map<String, Map<String, Object>> result = NotificationDiff.merge(
                auto([priority: ['low', 'high']]), [priority: 'critical'] as Map<String, Object>, null)

        assertEquals('low', result.get('priority').get('old'))
        assertEquals('critical', result.get('priority').get('new'))
    }

    @Test
    void manualEntryForAFieldNotInTheDiffTakesTheOldValueFromTheOriginalEntity() {
        Map<String, Map<String, Object>> result = NotificationDiff.merge(
                [:], [score: 9] as Map<String, Object>, [score: 3] as Map<String, Object>)

        assertEquals(3, result.get('score').get('old'))
        assertEquals(9, result.get('score').get('new'))
    }

    @Test
    void manualEntryForANewFieldHasNullOldValue() {
        Map<String, Map<String, Object>> result = NotificationDiff.merge(
                [:], [score: 9] as Map<String, Object>, [other: 1] as Map<String, Object>)

        assertNull(result.get('score').get('old'))
    }

    @Test
    void manualEntryWithoutAnyOriginalHasNullOldValue() {
        Map<String, Map<String, Object>> result = NotificationDiff.merge([:], [score: 9] as Map<String, Object>, null)

        assertNull(result.get('score').get('old'))
        assertEquals(9, result.get('score').get('new'))
    }

    @Test
    void manualEntryAlreadyShapedAsOldAndNewIsKeptAsGiven() {
        Map<String, Object> manual = [priority: [old: 'x', new: 'y'] as Map<String, Object>]

        Map<String, Map<String, Object>> result = NotificationDiff.merge(auto([priority: ['low', 'high']]), manual, null)

        assertEquals('x', result.get('priority').get('old'))
        assertEquals('y', result.get('priority').get('new'))
    }

    @Test
    void manualNullMeansTheFieldWasCleared() {
        Map<String, Object> manual = new LinkedHashMap<>()
        manual.put('solver', null)

        Map<String, Map<String, Object>> result = NotificationDiff.merge([:], manual, [solver: 'jano'] as Map<String, Object>)

        assertEquals('jano', result.get('solver').get('old'))
        assertNull(result.get('solver').get('new'))
    }

    @Test
    void automaticAndManualChangesOfDifferentFieldsAreBothKept() {
        Map<String, Map<String, Object>> result = NotificationDiff.merge(
                auto([name: ['A', 'B']]), [priority: 'high'] as Map<String, Object>, [priority: 'low'] as Map<String, Object>)

        assertEquals(['name', 'priority'] as Set, result.keySet())
    }

    @Test
    void inputsAreNotModified() {
        Map<String, Map<String, Object>> automatic = auto([priority: ['low', 'high']])
        Map<String, Object> manual = [priority: 'critical'] as Map<String, Object>

        NotificationDiff.merge(automatic, manual, null)

        assertEquals('high', automatic.get('priority').get('new'))
        assertEquals('critical', manual.get('priority'))
    }

    @Test
    void nullInputsGiveAnEmptyResult() {
        assertTrue(NotificationDiff.merge(null, null, null).isEmpty())
    }
}

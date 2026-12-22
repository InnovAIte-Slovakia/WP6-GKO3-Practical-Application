// Generated/modified by AI Kilo Code 7.8.40, used model litellm/google/claude-sonnet-5-5
package com.gratex.bl.ai.notifications

import com.gratex.bl.gko.notification.NotificationEvent
import groovy.transform.CompileStatic
import org.junit.jupiter.api.Test

import static org.junit.jupiter.api.Assertions.assertEquals
import static org.junit.jupiter.api.Assertions.assertFalse
import static org.junit.jupiter.api.Assertions.assertNull
import static org.junit.jupiter.api.Assertions.assertTrue

/**
 * Unit tests of the helper methods the developer written profile functions use to read changes.
 */
@CompileStatic
class NotificationEventTest {

    /** Accepts plain map literals; converts them to the typed structure the event holds. */
    private static NotificationEvent event(Map changes, Map entity = [:]) {
        NotificationEvent event = new NotificationEvent()
        Map<String, Map<String, Object>> typed = new LinkedHashMap<>()
        changes.each { Object field, Object change ->
            typed.put(String.valueOf(field), new LinkedHashMap<String, Object>((Map) change))
        }
        event.changedFields = typed
        event.entity = new LinkedHashMap<String, Object>(entity)
        return event
    }

    @Test
    void changedIsTrueOnlyForChangedFields() {
        NotificationEvent event = event([priority: [old: 'low', new: 'critical']])

        assertTrue(event.changed('priority'))
        assertFalse(event.changed('name'))
        assertFalse(event.changed(null))
    }

    @Test
    void newAndOldValueOfAChangedField() {
        NotificationEvent event = event([priority: [old: 'low', new: 'critical']])

        assertEquals('critical', event.newValue('priority'))
        assertEquals('low', event.oldValue('priority'))
    }

    @Test
    void newValueFallsBackToEntityForUnchangedField() {
        NotificationEvent event = event([:], [priority: 'high'])

        assertEquals('high', event.newValue('priority'))
    }

    @Test
    void oldValueOfUnchangedFieldIsNull() {
        assertNull(event([:], [priority: 'high']).oldValue('priority'))
    }

    @Test
    void oldValueOfNewlyCreatedFieldIsNull() {
        NotificationEvent event = event([priority: [old: null, new: 'critical']])

        assertNull(event.oldValue('priority'))
        assertEquals('critical', event.newValue('priority'))
    }

    @Test
    void changedToMatchesAnyOfTheValues() {
        NotificationEvent event = event([priority: [old: 'low', new: 'critical']])

        assertTrue(event.changedTo('priority', ['high', 'critical']))
        assertFalse(event.changedTo('priority', ['high', 'medium']))
    }

    @Test
    void changedToRequiresTheFieldToHaveChanged() {
        // the entity already has the value, but it did not change in this transition
        NotificationEvent event = event([:], [priority: 'critical'])

        assertFalse(event.changedTo('priority', ['critical']))
    }

    @Test
    void changedFromMatchesTheOldValue() {
        NotificationEvent event = event([priority: [old: 'low', new: 'critical']])

        assertTrue(event.changedFrom('priority', ['low']))
        assertFalse(event.changedFrom('priority', ['critical']))
    }

    @Test
    void changedToNullMatchesAClearedField() {
        NotificationEvent event = event([solver: [old: 'jano', new: null]])

        assertTrue(event.changedTo('solver', [null]))
        assertFalse(event.changedTo('solver', ['jano']))
    }

    @Test
    void valuesAreComparedByTheirTextForm() {
        NotificationEvent event = event([progress: [old: 1, new: 2]])

        assertTrue(event.changedTo('progress', ['2']))
        assertTrue(event.changedTo('progress', [2]))
    }

    @Test
    void emptyOrNullCandidatesNeverMatch() {
        NotificationEvent event = event([priority: [old: 'low', new: 'critical']])

        assertFalse(event.changedTo('priority', []))
        assertFalse(event.changedTo('priority', null))
        assertFalse(event.changedFrom('priority', null))
    }

    @Test
    void anEventWithoutChangesAnswersFalse() {
        NotificationEvent event = new NotificationEvent()

        assertFalse(event.changed('x'))
        assertFalse(event.changedTo('x', ['y']))
        assertTrue(event.projectCodes.isEmpty())
    }
}

// Generated/modified by AI Kilo Code 7.8.40, used model litellm/google/claude-sonnet-5-5
package com.gratex.bl.ai.notifications

import com.gratex.bl.dsl.DslObject
import com.gratex.bl.gko.notification.NotificationDiff
import com.gratex.bl.object.MapExt
import groovy.transform.CompileStatic
import org.junit.jupiter.api.Test

import static com.gratex.bl.dsl.DslFactory.*
import static org.junit.jupiter.api.Assertions.assertEquals
import static org.junit.jupiter.api.Assertions.assertFalse
import static org.junit.jupiter.api.Assertions.assertNull
import static org.junit.jupiter.api.Assertions.assertTrue

/**
 * Tests of the changed field computation against a real DSL model.
 *
 * The expectations were first verified against the real {@code MapDiffUtils} (a probe printed its
 * output for every case below), so they describe actual behaviour, not assumptions. The key
 * facts: {@code PERMISSION} returns new values, {@code HISTORY} returns old values and omits
 * {@code skipHistory} properties; {@link NotificationDiff} reports a field only when both agree.
 */
@CompileStatic
class NotificationDiffTest {

    private static DslObject model() {
        return from(object([
                code    : string().entityId(),
                name    : string(),
                priority: string(),
                progress: int32(),
                frozen  : string().skipHistory(),
                note    : object([text: string()]),
                tags    : array(string()),
                rows    : array(object([id: string().itemId(), text: string()])),
        ])).json(false).build()
    }

    private static MapExt entity(Map<String, Object> values) {
        MapExt entity = MapExt.create(model())
        values.each { String key, Object value -> entity.put(key, value) }
        return entity
    }

    private static Map<String, Map<String, Object>> diff(Map<String, Object> current, Map<String, Object> original) {
        return NotificationDiff.diff(entity(current), original == null ? null : entity(original))
    }

    // ---- scalars -----------------------------------------------------

    @Test
    void equalEntitiesHaveNoChange() {
        Map<String, Object> values = [code: 'X', name: 'A', priority: 'low']

        assertTrue(diff(values, values).isEmpty())
    }

    @Test
    void changedScalarCarriesOldAndNewValue() {
        Map<String, Map<String, Object>> result = diff(
                [code: 'X', name: 'A', priority: 'critical'],
                [code: 'X', name: 'A', priority: 'low'])

        assertEquals(['priority'], result.keySet() as List)
        assertEquals('low', result.get('priority').get('old'))
        assertEquals('critical', result.get('priority').get('new'))
    }

    @Test
    void numbersKeepTheirType() {
        Map<String, Map<String, Object>> result = diff([code: 'X', progress: 2], [code: 'X', progress: 1])

        assertEquals(1, result.get('progress').get('old'))
        assertEquals(2, result.get('progress').get('new'))
    }

    @Test
    void severalChangedFieldsAreAllReported() {
        Map<String, Map<String, Object>> result = diff(
                [code: 'X', name: 'B', priority: 'critical'],
                [code: 'X', name: 'A', priority: 'low'])

        assertEquals(['name', 'priority'] as Set, result.keySet())
    }

    @Test
    void unchangedFieldsAreNotReported() {
        Map<String, Map<String, Object>> result = diff(
                [code: 'X', name: 'A', priority: 'critical'],
                [code: 'X', name: 'A', priority: 'low'])

        assertFalse(result.containsKey('name'))
        assertFalse(result.containsKey('code'))
    }

    // ---- skipHistory --------------------------------------------------

    @Test
    void skipHistoryPropertyIsNeverReported() {
        // the workflow history is a skipHistory property that changes on every transition
        Map<String, Map<String, Object>> result = diff(
                [code: 'X', priority: 'critical', frozen: 'f2'],
                [code: 'X', priority: 'low', frozen: 'f1'])

        assertEquals(['priority'], result.keySet() as List)
    }

    @Test
    void onlyASkipHistoryChangeYieldsNothing() {
        assertTrue(diff([code: 'X', frozen: 'f2'], [code: 'X', frozen: 'f1']).isEmpty())
    }

    // ---- set and cleared values ---------------------------------------

    @Test
    void valueSetOnAnExistingEntityHasNullOldValue() {
        Map<String, Map<String, Object>> result = diff([code: 'X', name: 'A', priority: 'high'], [code: 'X', name: 'A'])

        assertNull(result.get('priority').get('old'))
        assertEquals('high', result.get('priority').get('new'))
    }

    @Test
    void clearedValueHasNullNewValueNotAnInternalMarker() {
        Map<String, Map<String, Object>> result = diff([code: 'X', name: 'A'], [code: 'X', name: 'A', priority: 'low'])

        assertEquals('low', result.get('priority').get('old'))
        assertNull(result.get('priority').get('new'), 'the internal REMOVE marker must not leak out')
    }

    @Test
    void emptyStringBecomingAValueIsAChange() {
        Map<String, Map<String, Object>> result = diff([code: 'X', name: 'N'], [code: 'X', name: ''])

        assertEquals('', result.get('name').get('old'))
        assertEquals('N', result.get('name').get('new'))
    }

    // ---- creation ------------------------------------------------------

    @Test
    void creationReportsEveryFilledFieldWithNullOldValue() {
        Map<String, Map<String, Object>> result = diff([code: 'X', name: 'N'], null)

        assertEquals('N', result.get('name').get('new'))
        assertNull(result.get('name').get('old'))
    }

    @Test
    void creationWithEmptyOriginalBehavesTheSame() {
        Map<String, Map<String, Object>> result = diff([code: 'X', name: 'N'], [:])

        assertEquals('N', result.get('name').get('new'))
        assertNull(result.get('name').get('old'))
    }

    // ---- objects and arrays ------------------------------------------

    @Test
    void changedNestedObjectIsReportedAsAWholeUnderItsName() {
        Map<String, Map<String, Object>> result = diff(
                [code: 'X', note: [text: 't2'] as Map],
                [code: 'X', note: [text: 't1'] as Map])

        assertEquals(['note'], result.keySet() as List)
        assertEquals('t1', ((Map) result.get('note').get('old')).get('text'))
        assertEquals('t2', ((Map) result.get('note').get('new')).get('text'))
    }

    @Test
    void changedArrayOfScalarsIsReportedWithOldAndNewList() {
        Map<String, Map<String, Object>> result = diff(
                [code: 'X', tags: ['a', 'c']],
                [code: 'X', tags: ['a', 'b']])

        assertEquals(['a', 'b'], result.get('tags').get('old') as List)
        assertEquals(['a', 'c'], result.get('tags').get('new') as List)
    }

    @Test
    void unchangedArrayIsNotReported() {
        assertTrue(diff([code: 'X', tags: ['a', 'b']], [code: 'X', tags: ['a', 'b']]).isEmpty())
    }

    // ---- bookkeeping and robustness -------------------------------------

    @Test
    void keysStartingWithUnderscoreAreBookkeeping() {
        assertTrue(NotificationDiff.isBookkeeping('_revision'))
        assertTrue(NotificationDiff.isBookkeeping('_meta'))
        assertTrue(NotificationDiff.isBookkeeping(null))
        assertFalse(NotificationDiff.isBookkeeping('priority'))
    }

    @Test
    void nullCurrentEntityHasNoChange() {
        assertTrue(NotificationDiff.diff(null, null).isEmpty())
        assertTrue(NotificationDiff.diff(null, entity([code: 'X'])).isEmpty())
    }

    @Test
    void resultHasNoReferenceToTheInputOrderOfChangedFieldsIsStable() {
        Map<String, Map<String, Object>> result = diff(
                [code: 'X', name: 'B', priority: 'critical'],
                [code: 'X', name: 'A', priority: 'low'])

        assertEquals(['name', 'priority'], result.keySet() as List)
    }
}

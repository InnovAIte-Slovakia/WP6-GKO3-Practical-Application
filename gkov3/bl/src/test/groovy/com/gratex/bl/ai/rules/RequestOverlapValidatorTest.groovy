// Generated/modified by AI Kilo Code 7.8.40, used model litellm/deepseek-v4.1-flash
package com.gratex.bl.ai.rules

import com.gratex.bl.gko.request.RequestOverlapValidator
import com.gratex.bl.object.MapExt
import groovy.transform.CompileStatic
import org.junit.jupiter.api.Test

import java.time.LocalDate
import java.time.LocalDateTime

import static org.junit.jupiter.api.Assertions.assertFalse
import static org.junit.jupiter.api.Assertions.assertNotNull
import static org.junit.jupiter.api.Assertions.assertNull
import static org.junit.jupiter.api.Assertions.assertTrue

/**
 * Unit tests for the slot-based overlap detection shared by leave and absence.
 *
 * Each working day is split into a morning (AM) and an afternoon (PM) slot so that half-day
 * requests only collide when they occupy the same half of a day.
 */
@CompileStatic
class RequestOverlapValidatorTest {

    private static LocalDate d(String iso) {
        LocalDate.parse(iso)
    }

    private static LocalDateTime dt(String iso) {
        LocalDateTime.parse(iso)
    }

    private static MapExt leave(String dateFrom, String dateTo, boolean firstHalfDay = false,
                                boolean lastHalfDay = false) {
        MapExt map = new MapExt((com.gratex.bl.dsl.DslObject) null)
        map.putAll([
                dateFrom     : d(dateFrom),
                dateTo       : d(dateTo),
                firstHalfDay : firstHalfDay,
                lastHalfDay  : lastHalfDay,
        ] as Map<String, Object>)
        return map
    }

    private static MapExt absence(String timeFrom, String timeTo) {
        MapExt map = new MapExt((com.gratex.bl.dsl.DslObject) null)
        map.putAll([
                timeFrom: dt(timeFrom),
                timeTo  : dt(timeTo),
        ] as Map<String, Object>)
        return map
    }

    // ---------------------------------------------------------------------------------------------
    // Full-day overlaps
    // ---------------------------------------------------------------------------------------------

    @Test
    void singleDayLeaveOverlapsSameDayLeave() {
        Map requested = RequestOverlapValidator.leaveSlots(leave('2026-09-14', '2026-09-14'))
        Map existing = RequestOverlapValidator.leaveSlots(leave('2026-09-14', '2026-09-14'))
        assertNotNull(RequestOverlapValidator.firstOverlap(requested, existing))
    }

    @Test
    void adjacentDaysDoNotOverlap() {
        Map requested = RequestOverlapValidator.leaveSlots(leave('2026-09-14', '2026-09-14'))
        Map existing = RequestOverlapValidator.leaveSlots(leave('2026-09-15', '2026-09-15'))
        assertNull(RequestOverlapValidator.firstOverlap(requested, existing))
    }

    @Test
    void partialRangeOverlapIsDetected() {
        Map requested = RequestOverlapValidator.leaveSlots(leave('2026-09-14', '2026-09-16'))
        Map existing = RequestOverlapValidator.leaveSlots(leave('2026-09-16', '2026-09-18'))
        RequestOverlapValidator.DaySlot overlap = RequestOverlapValidator.firstOverlap(requested, existing)
        assertNotNull(overlap)
        assertTrue(overlap.date == d('2026-09-16'))
    }

    @Test
    void leaveAndAbsenceOnSameDayOverlap() {
        Map requested = RequestOverlapValidator.leaveSlots(leave('2026-09-14', '2026-09-14'))
        Map existing = RequestOverlapValidator.absenceSlots(absence('2026-09-14T08:30:00', '2026-09-14T17:30:00'))
        assertNotNull(RequestOverlapValidator.firstOverlap(requested, existing))
    }

    // ---------------------------------------------------------------------------------------------
    // Half-day semantics
    // ---------------------------------------------------------------------------------------------

    @Test
    void morningHalfDayLeaveDoesNotConflictWithAfternoonHalfDayAbsence() {
        // Leave ends at midday (lastHalfDay) -> occupies only the morning.
        Map requested = RequestOverlapValidator.leaveSlots(leave('2026-09-14', '2026-09-14', false, true))
        // Absence starts after noon -> occupies only the afternoon.
        Map existing = RequestOverlapValidator.absenceSlots(absence('2026-09-14T12:30:00', '2026-09-14T17:30:00'))
        assertNull(RequestOverlapValidator.firstOverlap(requested, existing))
    }

    @Test
    void morningHalfDayLeaveConflictsWithMorningHalfDayAbsence() {
        // Leave ends at midday (lastHalfDay) -> morning only.
        Map requested = RequestOverlapValidator.leaveSlots(leave('2026-09-14', '2026-09-14', false, true))
        // Absence ends at midday -> morning only.
        Map existing = RequestOverlapValidator.absenceSlots(absence('2026-09-14T08:30:00', '2026-09-14T12:00:00'))
        assertNotNull(RequestOverlapValidator.firstOverlap(requested, existing))
    }

    @Test
    void afternoonHalfDayLeaveDoesNotConflictWithMorningHalfDayLeave() {
        // Requested leave starts in the afternoon (firstHalfDay) -> afternoon only.
        Map requested = RequestOverlapValidator.leaveSlots(leave('2026-09-14', '2026-09-14', true, false))
        // Existing leave ends at midday (lastHalfDay) -> morning only.
        Map existing = RequestOverlapValidator.leaveSlots(leave('2026-09-14', '2026-09-14', false, true))
        assertNull(RequestOverlapValidator.firstOverlap(requested, existing))
    }

    @Test
    void afternoonHalfDayLeaveConflictsWithFullDayAbsence() {
        Map requested = RequestOverlapValidator.leaveSlots(leave('2026-09-14', '2026-09-14', true, false))
        Map existing = RequestOverlapValidator.absenceSlots(absence('2026-09-14T08:30:00', '2026-09-14T17:30:00'))
        assertNotNull(RequestOverlapValidator.firstOverlap(requested, existing))
    }

    @Test
    void fullDayLeaveConflictsWithAnyHalfDayOnThatDay() {
        Map requested = RequestOverlapValidator.leaveSlots(leave('2026-09-14', '2026-09-14'))
        Map morningAbsence = RequestOverlapValidator.absenceSlots(absence('2026-09-14T08:30:00', '2026-09-14T12:00:00'))
        Map afternoonAbsence = RequestOverlapValidator.absenceSlots(absence('2026-09-14T12:30:00', '2026-09-14T17:30:00'))
        assertNotNull(RequestOverlapValidator.firstOverlap(requested, morningAbsence))
        assertNotNull(RequestOverlapValidator.firstOverlap(requested, afternoonAbsence))
    }

    @Test
    void multiDayRangeOverlapsWhenOnlyOneSlotOnOneDayCollides() {
        // Leave Mon..Wed, first day afternoon only, last day morning only.
        Map requested = RequestOverlapValidator.leaveSlots(leave('2026-09-14', '2026-09-16', true, true))
        // Absence only on Tuesday afternoon -> collides with the full Tuesday.
        Map existing = RequestOverlapValidator.absenceSlots(absence('2026-09-15T12:30:00', '2026-09-15T17:30:00'))
        RequestOverlapValidator.DaySlot overlap = RequestOverlapValidator.firstOverlap(requested, existing)
        assertNotNull(overlap)
        assertTrue(overlap.date == d('2026-09-15'))
    }

    @Test
    void emptyRangeYieldsNoSlots() {
        assertTrue(RequestOverlapValidator.leaveSlots(leave('2026-09-16', '2026-09-14')).isEmpty())
        assertFalse(RequestOverlapValidator.leaveSlots(leave('2026-09-14', '2026-09-14')).isEmpty())
    }
}

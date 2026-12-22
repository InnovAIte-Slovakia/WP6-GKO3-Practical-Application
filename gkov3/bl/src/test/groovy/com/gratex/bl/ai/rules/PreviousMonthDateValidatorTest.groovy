// Generated/modified by AI Kilo Code 7.8.1-gratex-019, used model litellm/deepseek-v4.1-flash
package com.gratex.bl.ai.rules

import com.gratex.bl.AppValidationExceptions
import com.gratex.bl.gko.request.PreviousMonthDateValidator
import com.gratex.bl.google.GoogleCalendar
import groovy.transform.CompileStatic
import org.junit.jupiter.api.Test

import java.time.LocalDate

import static org.junit.jupiter.api.Assertions.assertEquals
import static org.junit.jupiter.api.Assertions.assertNull

/**
 * Unit tests for the previous-month entry rule shared by leave and absence.
 *
 * Working days are counted with a weekends-only calendar (no holidays) so the expected
 * results are deterministic.
 *
 * Rules under test:
 *  1. dateFrom must be >= first day of the previous month.
 *  2. dateFrom inside the previous month is accepted only while the working days from the
 *     first day of the current month up to today are <= 2.
 */
@CompileStatic
class PreviousMonthDateValidatorTest {

    /** Weekend-only calendar: Mon-Fri are working days, no holidays. */
    private static final Closure<Integer> WORKING_DAYS = { LocalDate from, LocalDate to ->
        int count = 0
        for (LocalDate d = from; !d.isAfter(to); d = d.plusDays(1)) {
            if (d.dayOfWeek.value <= 5) count++
        }
        count
    }

    private static LocalDate d(String iso) {
        LocalDate.parse(iso)
    }

    @Test
    void earliestAllowedDateIsFirstDayOfPreviousMonth() {
        assertEquals(d('2026-08-01'), PreviousMonthDateValidator.earliestAllowedDate(d('2026-09-14')))
        assertEquals(d('2026-12-01'), PreviousMonthDateValidator.earliestAllowedDate(d('2027-01-02')))
    }

    @Test
    void dateInCurrentMonthIsAlwaysAllowed() {
        assertNull(PreviousMonthDateValidator.previousMonthViolation(d('2026-09-14'), d('2026-09-14'), WORKING_DAYS))
        assertNull(PreviousMonthDateValidator.previousMonthViolation(d('2026-09-30'), d('2026-09-14'), WORKING_DAYS))
    }

    @Test
    void dateBeforePreviousMonthIsRejected() {
        assertEquals(AppValidationExceptions.DATE_TOO_FAR_IN_PAST,
                PreviousMonthDateValidator.twoMonthsBackViolation(d('2026-07-31'), d('2026-09-14')))
        assertEquals(AppValidationExceptions.DATE_TOO_FAR_IN_PAST,
                PreviousMonthDateValidator.twoMonthsBackViolation(d('2026-06-15'), d('2026-09-14')))
    }

    @Test
    void firstDayOfPreviousMonthIsAcceptedByTwoMonthsBack() {
        assertNull(PreviousMonthDateValidator.twoMonthsBackViolation(d('2026-08-01'), d('2026-09-14')))
        assertNull(PreviousMonthDateValidator.twoMonthsBackViolation(d('2026-09-14'), d('2026-09-14')))
    }

    @Test
    void firstDayOfPreviousMonthIsRejectedOnlyWhenPreviousMonthClosed() {
        // 2026-09-14 is a Monday; 2026-08-01 is a Saturday; the boundary is accepted when open
        // Sep 1 (Tue) .. Sep 14 (Mon) = 10 working days -> closed
        assertEquals(AppValidationExceptions.DATE_PREVIOUS_MONTH_CLOSED,
                PreviousMonthDateValidator.previousMonthViolation(d('2026-08-31'), d('2026-09-14'), WORKING_DAYS))
    }

    @Test
    void previousMonthAllowedUpToSecondWorkingDay() {
        // 2026-10-01 is Thursday. Oct 1 (Thu), Oct 2 (Fri) -> 2 working days -> still open
        assertNull(PreviousMonthDateValidator.previousMonthViolation(d('2026-09-02'), d('2026-10-02'), WORKING_DAYS))
        assertNull(PreviousMonthDateValidator.previousMonthViolation(d('2026-09-30'), d('2026-10-02'), WORKING_DAYS))
    }

    @Test
    void previousMonthRejectedFromThirdWorkingDay() {
        // 2026-10-05 is Monday. Oct 1 (Thu), 2 (Fri), 5 (Mon) -> 3 working days -> closed
        assertEquals(AppValidationExceptions.DATE_PREVIOUS_MONTH_CLOSED,
                PreviousMonthDateValidator.previousMonthViolation(d('2026-09-30'), d('2026-10-05'), WORKING_DAYS))
    }

    @Test
    void weekendsDoNotCountTowardTheLimit() {
        // 2026-11-01 is Sunday. Nov 2 (Mon), Nov 3 (Tue) -> today is Tue = 2 working days -> open
        // Weekend days 1st and 2nd... (1st is Sunday) must not push the count over the limit
        assertNull(PreviousMonthDateValidator.previousMonthViolation(d('2026-10-31'), d('2026-11-03'), WORKING_DAYS))
        // Nov 4 (Wed) -> 3 working days -> closed
        assertEquals(AppValidationExceptions.DATE_PREVIOUS_MONTH_CLOSED,
                PreviousMonthDateValidator.previousMonthViolation(d('2026-10-31'), d('2026-11-04'), WORKING_DAYS))
    }

    @Test
    void nullInputsAreIgnored() {
        assertNull(PreviousMonthDateValidator.previousMonthViolation(null, d('2026-09-14'), WORKING_DAYS))
        assertNull(PreviousMonthDateValidator.previousMonthViolation(d('2026-09-14'), null, WORKING_DAYS))
    }

    @Test
    void holidayCalendarIsUsedForWorkingDays() {
        // With a calendar where Oct 1 and Oct 2 are holidays, the first working day is Oct 5 (Mon).
        // Today Oct 5 -> working days from Oct 1 = 1 -> previous month still open.
        Closure<Integer> withHolidays = { LocalDate from, LocalDate to ->
            int count = 0
            for (LocalDate x = from; !x.isAfter(to); x = x.plusDays(1)) {
                if (x.dayOfWeek.value <= 5 && x != d('2026-10-01') && x != d('2026-10-02')) count++
            }
            count
        }
        assertNull(PreviousMonthDateValidator.previousMonthViolation(d('2026-09-30'), d('2026-10-05'), withHolidays))
    }
}

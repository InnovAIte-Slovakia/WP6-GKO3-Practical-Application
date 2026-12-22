// Generated/modified by AI Kilo Code 7.8.1-gratex-019, used model litellm/deepseek-v4.1-flash
package com.gratex.bl.ai.rules

import com.gratex.bl.AppValidationExceptions
import com.gratex.bl.exception.ExceptionCode
import com.gratex.bl.gko.request.PreviousMonthDateValidator
import com.gratex.bl.interfaces.RuleContext
import com.gratex.bl.interfaces.TransactionContext
import com.gratex.bl.object.MapExt
import groovy.transform.CompileStatic
import org.junit.jupiter.api.Test

import java.lang.reflect.InvocationHandler
import java.lang.reflect.Method
import java.lang.reflect.Proxy
import java.time.LocalDate

import static org.junit.jupiter.api.Assertions.assertEquals
import static org.junit.jupiter.api.Assertions.assertTrue

/**
 * Verifies that {@link PreviousMonthDateValidator} reports the right error on the rule context, that it is
 * applied on create and in the initial state (but not in later states). No exemptions apply.
 *
 * The rule context is a dynamic proxy, the same approach as {@code BusinessTripCarSplitRuleWiringTest}.
 */
@CompileStatic
class PreviousMonthDateRuleTest {

    /** Weekend-only calendar, no holidays. */
    private static final Closure<Integer> WORKING_DAYS = { LocalDate from, LocalDate to ->
        int count = 0
        for (LocalDate d = from; !d.isAfter(to); d = d.plusDays(1)) {
            if (d.dayOfWeek.value <= 5) count++
        }
        count
    }

    /** Captured reports from ctx.error(...) */
    private static class Recorder {
        List<ExceptionCode> codes = []
        List<List<Object>> params = []
    }

    private static RuleContext context(String today, boolean isNew, String state, Recorder recorder) {
        LocalDate date = LocalDate.parse(today)
        TransactionContext tctx = (TransactionContext) Proxy.newProxyInstance(
                PreviousMonthDateRuleTest.classLoader,
                [TransactionContext] as Class[],
                { Object proxy, Method method, Object[] args ->
                    if (method.name == 'getTransactionDate') return date
                    throw new UnsupportedOperationException("Unexpected tctx call: ${method.name}")
                } as InvocationHandler)

        return (RuleContext) Proxy.newProxyInstance(
                PreviousMonthDateRuleTest.classLoader,
                [RuleContext] as Class[],
                { Object proxy, Method method, Object[] args ->
                    switch (method.name) {
                        case 'isNew':
                            return isNew
                        case 'getEntityMap': {
                            MapExt m = new MapExt(null)
                            if (state != null) {
                                MapExt workflow = new MapExt(null)
                                workflow.put('state', state)
                                m.put('workflow', workflow)
                            }
                            return m
                        }
                        case 'getTransactionContext':
                            return tctx
                        case 'error':
                            recorder.codes << (args[0] as ExceptionCode)
                            // varargs arrive as one Object[] argument after the code
                            recorder.params << (args.length > 1 && args[1] instanceof Object[]
                                    ? (args[1] as Object[]).toList() as List<Object>
                                    : args.drop(1).toList() as List<Object>)
                            return null
                        default:
                            throw new UnsupportedOperationException("Unexpected ctx call: ${method.name}")
                    }
                } as InvocationHandler)
    }

    private static void run(String today, LocalDate dateFrom, boolean isNew, String state, Recorder recorder) {
        PreviousMonthDateValidator.validatePreviousMonth(context(today, isNew, state, recorder), dateFrom, { false }, WORKING_DAYS)
    }

    private static void runTwoMonthsBack(String today, LocalDate dateFrom, boolean isNew, String state, Recorder recorder) {
        PreviousMonthDateValidator.validateTwoMonthsBack(context(today, isNew, state, recorder), dateFrom, false)
    }

    @Test
    void twoMonthsBackExemptForHomeOffice() {
        Recorder r = new Recorder()
        PreviousMonthDateValidator.validateTwoMonthsBack(context('2026-09-14', true, null, r), LocalDate.parse('2026-07-31'), true)
        assertTrue(r.codes.empty)
    }

    @Test
    void previousMonthExemptForHomeOffice() {
        Recorder r = new Recorder()
        PreviousMonthDateValidator.validatePreviousMonth(context('2026-09-14', true, null, r), LocalDate.parse('2026-08-31'),
                { true } as Closure<Boolean>, WORKING_DAYS)
        assertTrue(r.codes.empty)
    }

    @Test
    void twoMonthsBackReportsDateBeforePreviousMonth() {
        Recorder r = new Recorder()
        runTwoMonthsBack('2026-09-14', LocalDate.parse('2026-07-31'), true, null, r)
        assertEquals([AppValidationExceptions.DATE_TOO_FAR_IN_PAST], r.codes)
    }

    @Test
    void currentMonthDateIsAccepted() {
        Recorder r = new Recorder()
        run('2026-09-14', LocalDate.parse('2026-09-20'), true, null, r)
        assertTrue(r.codes.empty)
    }

    @Test
    void previousMonthWithinLimitIsAccepted() {
        // Oct 2 (Fri) is the 2nd working day of October -> Sep 30 still allowed
        Recorder r = new Recorder()
        run('2026-10-02', LocalDate.parse('2026-09-30'), true, null, r)
        assertTrue(r.codes.empty)
    }

    @Test
    void previousMonthAfterSecondWorkingDayIsReported() {
        // Sep 14 is the 10th working day of September -> Aug 31 is closed
        Recorder r = new Recorder()
        run('2026-09-14', LocalDate.parse('2026-08-31'), true, null, r)
        assertEquals([AppValidationExceptions.DATE_PREVIOUS_MONTH_CLOSED], r.codes)
        assertEquals(['2026-08-31'], r.params[0].collect { it.toString() })
    }

    @Test
    void tooFarInPastIsReportedWithBoundary() {
        Recorder r = new Recorder()
        runTwoMonthsBack('2026-09-14', LocalDate.parse('2026-07-31'), true, null, r)
        assertEquals([AppValidationExceptions.DATE_TOO_FAR_IN_PAST], r.codes)
        assertEquals(['2026-07-31', '2026-08-01'], r.params[0].collect { it.toString() })
    }

    @Test
    void updateInInitialIsValidated() {
        Recorder r = new Recorder()
        run('2026-09-14', LocalDate.parse('2026-07-01'), false, 'initial', r)
        assertEquals([AppValidationExceptions.DATE_PREVIOUS_MONTH_CLOSED], r.codes)
    }

    @Test
    void updateInLaterStateIsNotValidated() {
        Recorder r = new Recorder()
        run('2026-09-14', LocalDate.parse('2026-07-01'), false, 'approved', r)
        assertTrue(r.codes.empty, 'validation applies only on creation and in the initial state')
    }

    @Test
    void twoMonthsBackIsNotAppliedInLaterState() {
        Recorder r = new Recorder()
        runTwoMonthsBack('2026-09-14', LocalDate.parse('2026-07-01'), false, 'approved', r)
        assertTrue(r.codes.empty)
    }

}

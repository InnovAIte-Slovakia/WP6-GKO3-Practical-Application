// Generated/modified by AI Kilo Code 7.8.1-gratex-019, used model litellm/deepseek-v4.1-flash
package com.gratex.bl.gko.request

import com.gratex.bl.AppValidationExceptions
import com.gratex.bl.exception.ExceptionCode
import com.gratex.bl.interfaces.RuleContext
import com.gratex.bl.object.MapExt
import groovy.transform.CompileStatic

import java.time.LocalDate

/**
 * Shared rules for entering absences and leaves into the previous month (mirrors gko2
 * AbsenceRequest / LeaveRequest business rules).
 *
 * <ul>
 *   <li>twomonthsback: the start date may not be earlier than the first day of the previous month.
 *       Exempt only for home office (absences).</li>
 *   <li>previousmonth: a start date in the previous month is accepted only while the working days
 *       from the first day of the current month up to today are at most
 *       {@link #MAX_WORKING_DAYS_INTO_MONTH}. Exempt for home office (absences) only.</li>
 * </ul>
 *
 * Applies only on creation in the initial state.
 */
@CompileStatic
class PreviousMonthDateValidator {

    static final int MAX_WORKING_DAYS_INTO_MONTH = 3

    /**
     * Returns the earliest date that may be used as the start of a request on {@code today}.
     */
    static LocalDate earliestAllowedDate(LocalDate today) {
        today.withDayOfMonth(1).minusMonths(1)
    }

    /**
     * Returns the two-months-back violation for {@code dateFrom}, or null when allowed.
     */
    static ExceptionCode twoMonthsBackViolation(LocalDate dateFrom, LocalDate today) {
        if (dateFrom == null || today == null)
            return null
        dateFrom.isBefore(earliestAllowedDate(today)) ? AppValidationExceptions.DATE_TOO_FAR_IN_PAST : null
    }

    /**
     * Returns the previous-month violation for {@code dateFrom}, or null when allowed.
     */
    static ExceptionCode previousMonthViolation(LocalDate dateFrom, LocalDate today, Closure<Integer> workingDaysBetween) {
        if (dateFrom == null || today == null)
            return null

        LocalDate currentMonthStart = today.withDayOfMonth(1)
        if (dateFrom.isBefore(currentMonthStart)) {
            int days = workingDaysBetween.call(currentMonthStart, today) as int
            if (days > MAX_WORKING_DAYS_INTO_MONTH)
                return AppValidationExceptions.DATE_PREVIOUS_MONTH_CLOSED
        }
        return null
    }

    /**
     * Returns true when the request is being created or is still in the initial state,
     * mirroring gko2 ({@code getState() == null || "initial" == getState()}).
     */
    static boolean applies(RuleContext ctx) {
        if (ctx.isNew())
            return true
        MapExt workflow = ctx.entityMap?.map('workflow')
        String state = workflow?.string('state')
        return state == null || state == 'initial'
    }

    /**
     * Validates the two-months-back rule. Skipped when not in the initial state or when {@code exempt} is true.
     */
    static void validateTwoMonthsBack(RuleContext ctx, LocalDate dateFrom, boolean exempt) {
        if (exempt || !applies(ctx))
            return
        LocalDate today = ctx.transactionContext.transactionDate
        ExceptionCode error = twoMonthsBackViolation(dateFrom, today)
        if (error != null)
            ctx.error(error, dateFrom.toString(), earliestAllowedDate(today).toString())
    }

    /**
     * Validates the previous-month rule. Skipped when not in the initial state or when {@code exempt}
     * resolves to true. The exemption is evaluated lazily.
     */
    static void validatePreviousMonth(RuleContext ctx, LocalDate dateFrom, Closure<Boolean> exempt,
                                      Closure<Integer> workingDaysBetween) {
        if (!applies(ctx))
            return
        if (exempt.call())
            return
        LocalDate today = ctx.transactionContext.transactionDate
        ExceptionCode error = previousMonthViolation(dateFrom, today, workingDaysBetween)
        if (error != null)
            ctx.error(error, dateFrom.toString())
    }
}

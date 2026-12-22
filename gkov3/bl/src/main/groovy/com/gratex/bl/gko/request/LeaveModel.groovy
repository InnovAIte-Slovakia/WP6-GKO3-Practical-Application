// Generated/modified by AI Kilo Code 7.8.40, used model litellm/deepseek-v4.1-flash
// Modified by AI Kilo Code, used model google/claude-sonnet-5-5: working days from default holiday calendar via HolidayCalendarResolver
package com.gratex.bl.gko.request

import com.gratex.bl.gko.ClassType
import com.gratex.bl.gko.HolidayCalendarResolver
import com.gratex.bl.interfaces.TransactionContext
import com.gratex.bl.interfaces.persistence.EntityRepository
import com.gratex.bl.interfaces.security.UserInfoRepository
import com.gratex.bl.model.EntityModel
import com.gratex.bl.object.MapExt
import groovy.transform.CompileStatic
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.context.annotation.Lazy
import org.springframework.stereotype.Component

import java.time.LocalDate

import static com.gratex.bl.dsl.DslFactory.*

@CompileStatic
@Component
class LeaveModel extends EntityModel implements ClassType, RequestItemDates {
    @Autowired
    RequestItemInterface requestItemInterface

    @Autowired
    UserInfoRepository userInfoRepository

    @Autowired
    HolidayCalendarResolver holidayCalendarResolver

    @Autowired
    @Lazy
    EntityRepository absenceRepository

    @Override
    def init() {
        from(
                requestItemInterface.model,
                object([
                        firstHalfDay : bool()
                                .name('First Half Day')
                                .description('Indicates that the leave starts in the afternoon; deducts half a working day from the total leave duration'),
                        lastHalfDay : bool()
                                .name('Last Half Day')
                                .description('Indicates that the leave ends at midday; deducts half a working day from the total leave duration'),
                        dateFrom : date().required()
                                .name('Date From')
                                .description('Start date of the leave period')
                                .inputValidation(function('twoMonthsBackDateFrom')
                                        .name('Two Months Back Date From')
                                        .description('''On creation in the initial state, dateFrom may not be earlier than the first day of the previous month. No exemption applies.'''), ctx -> {
                                    PreviousMonthDateValidator.validateTwoMonthsBack(ctx, ctx.value as LocalDate, false)
                                })
                                .inputValidation(function('previousMonthDateFromAllowed')
                                        .name('Previous Month Date From Allowed')
                                        .description('''On creation in the initial state, a dateFrom in the previous month is accepted only up to the second working day of the current month.
No exemption applies.'''), ctx -> {
                                    PreviousMonthDateValidator.validatePreviousMonth(ctx,
                                            ctx.value as LocalDate,
                                            { false },
                                            { LocalDate from, LocalDate to -> holidayCalendarResolver.googleCalendar().workingDays(from, to) })
                                }),
                        dateTo : date().required()
                                .name('Date To')
                                .description('End date of the leave period'),
                        deputies : array(string().ref(userInfoRepository))
                                .name('Deputies')
                                .description('List of colleagues designated to cover the requester\'s responsibilities during the leave'),
                        workingDays : decimal().calculated()
                                .name('Working Days')
                                .description('Number of working days covered by the leave, calculated automatically from dateFrom to dateTo using the company calendar, adjusted for half-day flags')
                ]).name('Leave').description('Represents an employee leave request covering a date range, with optional half-day adjustments at the start or end and a list of designated deputies')
        )
        .inputRule(function("workingDays")
                .name('Calculate Working Days')
                .description('''Recalculates the workingDays field whenever any of the date or half-day fields change.
If both dateFrom and dateTo are set, queries the Google Calendar context for the number of working days in the range.
Deducts 0.5 days for firstHalfDay and 0.5 days for lastHalfDay; clamps the result to a minimum of zero.
Sets workingDays to zero when either date is missing.'''), ctx -> {
            def e = ctx.valueMap
            def p = ctx.patch ?: [:]

            boolean shouldCalculateWorkingDays =
                    p.containsKey('firstHalfDay') ||
                    p.containsKey('lastHalfDay')  ||
                    p.containsKey('dateFrom')     ||
                    p.containsKey('dateTo')

            if (!shouldCalculateWorkingDays)
                return

            if (!e.dateFrom || !e.dateTo) {
                ctx.valueMap.workingDays = 0G
                return
            }

            BigDecimal days = holidayCalendarResolver.googleCalendar().workingDays(
                    e.dateFrom as LocalDate,
                    e.dateTo   as LocalDate
            )

            if (e.firstHalfDay) days -= 0.5G
            if (e.lastHalfDay)  days -= 0.5G

            ctx.valueMap.workingDays = (days < 0G ? 0G : days)
        })
        .inputRule(function("noOverlappingRequest")
                .name('No Overlapping Leave Or Absence')
                .description('''On creation and while in the initial state, verifies that the leave period does not overlap another leave or absence of the same requester.
The comparison is slot based (morning/afternoon per day), so half-day leaves and half-day absences only conflict when they occupy the same half of a day.
Checks both leaves and absences (cross check LE <-> ABS).'''), ctx -> {
            RequestOverlapValidator.validate(ctx, absenceRepository)
        })
        .json(false)
    }

    @Override
    String getClassType() { 'LE' }

    @Override
    Map<String, Object> resolveRequestItemDates(MapExt map, TransactionContext tctx) {
        [
            startDate: map.get('dateFrom'),
            dueDate  : map.get('dateTo'),
            timeFrom: tctx.getLocalDateTime(map.date('dateFrom')),
            timeTo  : tctx.getLocalDateTime(map.date('dateTo').plusDays(1)),
        ]
    }
}

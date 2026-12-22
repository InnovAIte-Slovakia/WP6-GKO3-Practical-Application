// Generated/modified by AI Kilo Code 7.8.40, used model litellm/deepseek-v4.1-flash
// Modified by AI Kilo Code, used model google/claude-sonnet-5-5: working days from default holiday calendar via HolidayCalendarResolver
package com.gratex.bl.gko.request

import com.gratex.bl.gko.ClassType
import com.gratex.bl.gko.HolidayCalendarResolver
import com.gratex.bl.interfaces.TransactionContext
import com.gratex.bl.interfaces.persistence.EntityRepository
import com.gratex.bl.model.EntityModel
import com.gratex.bl.object.MapExt
import groovy.transform.CompileStatic
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.context.annotation.Lazy
import org.springframework.stereotype.Component

import static com.gratex.bl.dsl.DslFactory.*

import java.time.LocalDate
import java.time.LocalDateTime
import java.time.LocalTime

@CompileStatic
@Component
class AbsenceModel extends EntityModel implements ClassType, RequestItemDates {

    @Autowired
    RequestItemInterface requestItemInterface

    @Autowired
    EntityRepository absenceTypeRepository

    @Autowired
    HolidayCalendarResolver holidayCalendarResolver

    @Autowired
    @Lazy
    EntityRepository leaveRepository

    static final String HOME_OFFICE_TYPE = 'HO'



    @Override
    def init() {
        from(
                requestItemInterface.model,
                object([
                        absenceType : string().ref(absenceTypeRepository).required()
                                .name('Absence Type')
                                .description("The type of absence (e.g. vacation, sick leave, personal day). References the absence type code table."),
                        dateFrom    : date().internal()
                                .name('Date From')
                                .description("The start date of the absence, derived automatically from the timeFrom field. Not directly editable by the user."),
                        dateTo      : date().internal()
                                .name('Date To')
                                .description("The end date of the absence, derived automatically from the timeTo field. Not directly editable by the user."),
                        timeFrom    : dateTime().required()
                                .name('Time From')
                                .description("The exact date and time when the absence begins. Used to derive the start date and to calculate the number of working days.")
                                .inputValidation(function('twoMonthsBackTimeFrom')
                                        .name('Two Months Back Time From')
                                        .description('''On creation in the initial state, the start date may not be earlier than the first day of the previous month.
Home office absences (absenceType HO) are exempt. Not exempt by the skip token.'''), ctx -> {
                                    MapExt entity = ctx.entityMap
                                    boolean homeOffice = entity.string('absenceType') == HOME_OFFICE_TYPE
                                    PreviousMonthDateValidator.validateTwoMonthsBack(ctx,
                                            ctx.value ? (ctx.value as LocalDateTime).toLocalDate() : null,
                                            homeOffice)
                                })
                                .inputValidation(function('previousMonthTimeFromAllowed')
                                        .name('Previous Month Time From Allowed')
                                        .description('''On creation in the initial state, a start date in the previous month is accepted only up to the second working day of the current month.
Home office absences (absenceType HO) are exempt. Not exempt by the skip token.'''), ctx -> {
                                    MapExt entity = ctx.entityMap
                                    boolean homeOffice = entity.string('absenceType') == HOME_OFFICE_TYPE
                                    PreviousMonthDateValidator.validatePreviousMonth(ctx,
                                            ctx.value ? (ctx.value as LocalDateTime).toLocalDate() : null,
                                            { homeOffice },
                                            { LocalDate from, LocalDate to -> holidayCalendarResolver.googleCalendar().workingDays(from, to) })
                                }),
                        timeTo      : dateTime().required()
                                .name('Time To')
                                .description("The exact date and time when the absence ends. Used to derive the end date and to calculate the number of working days."),
                        workingDays : decimal().calculated()
                                .name('Working Days')
                                .description("The number of working days covered by the absence, calculated automatically from timeFrom to timeTo.")
                ]).name('Absence').description("Represents an employee absence request. Captures the type of absence, the start and end date-times, and automatically derives the date range and the number of working days covered by the absence.")
                .defaultValues {ctx-> {
                    MapExt _meta = ctx.entity.makeMap('_meta')
                    _meta.put("requiredCommentByAbsenceType", ["HO", "Privat", "CourseAttendance"])
                }}
        )
                .inputRule(function("defaultTimes")
                        .name('Set Default Times')
                        .description("""\
                        Sets default values for timeFrom and timeTo when they are not yet provided by the user. \
                        Defaults timeFrom to 08:30 of today, and timeTo to 17:30 of the same day as timeFrom."""), ctx -> {
                    def e = ctx.valueMap

                    boolean timeFromTouched = ctx.isChanged('timeFrom')
                    boolean timeToTouched   = ctx.isChanged('timeTo')

                    if (!timeFromTouched && !e.timeFrom) {
                        LocalDate today = LocalDate.now()
                        e.timeFrom = LocalDateTime.of(today, LocalTime.of(8, 30))
                    }
                    if (!timeToTouched && !e.timeTo) {
                        LocalDate today = (e.timeFrom ? (e.timeFrom as LocalDateTime).toLocalDate() : LocalDate.now())
                        e.timeTo = LocalDateTime.of(today, LocalTime.of(17, 30))
                    }
                })

                .inputRule(function("derivedDatesAndWorkingDays")
                        .name('Derive Dates And Working Days')
                        .description("""
                        Recalculates the derived date fields and working day count whenever timeFrom or timeTo changes. \
                        Extracts dateFrom and dateTo from the date parts of timeFrom and timeTo respectively, \
                        and computes workingDays."""), ctx -> {
                    def e = ctx.valueMap

                    boolean shouldRecalc = ctx.isChanged('timeFrom','timeTo')

                    if (!shouldRecalc)
                        return

                    if (!e.timeFrom || !e.timeTo) {
                        e.workingDays = 0G
                        e.dateFrom = null
                        e.dateTo = null
                        return
                    }

                    LocalDate fromDate = (e.timeFrom as LocalDateTime).toLocalDate()
                    LocalDate toDate   = (e.timeTo   as LocalDateTime).toLocalDate()

                    e.dateFrom = fromDate
                    e.dateTo   = toDate
                    e.workingDays = holidayCalendarResolver.googleCalendar().workingDays(fromDate, toDate)
                })

                .inputRule(function("noOverlappingRequest")
                        .name('No Overlapping Absence Or Leave')
                        .description("""
                        On creation and while in the initial state, verifies that the absence period does not overlap another absence or leave of the same requester. \
                        The comparison is slot based (morning/afternoon per day), so a half-day absence only conflicts with a half-day request that occupies the same half of a day. \
                        Checks both absences and leaves (cross check ABS <-> LE)."""), ctx -> {
                    RequestOverlapValidator.validate(ctx, leaveRepository)
                })
                .json(false)
    }

    @Override
    String getClassType() { 'ABS' }

    @Override
    Map<String, Object> resolveRequestItemDates(MapExt map, TransactionContext tctx) {
        [
            startDate: map.get('dateFrom'),
            dueDate  : map.get('dateTo'),
            timeFrom: map.get('timeFrom'),
            timeTo  : map.get('timeTo')
        ]
    }
}

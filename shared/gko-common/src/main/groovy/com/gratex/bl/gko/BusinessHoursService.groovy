// Generated/modified by AI Kilo Code, used model litellm/deepseek-v4.1-flash
// Modified by AI Kilo Code, used model google/claude-sonnet-5-5: holidays computed from project holidayCalendar via ContextGoogleCalendar
// Modified by AI Kilo Code 7.8.27, used model litellm/deepseek-v4.1-flash: added nextBusinessDayEnd (port of the legacy groovy/sla/mt/NextBusinessDayEnd script)
package com.gratex.bl.gko

import com.gratex.bl.google.GoogleCalendar
import com.gratex.bl.object.MapExt
import groovy.transform.CompileStatic
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.stereotype.Component

import java.time.Duration
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.LocalTime

/**
 * Replacement for the legacy gko-global BusinessHoursService used by SLA next step date calculation.
 *
 * Legacy source:
 *   gko-global-*-sources.jar -> com/gratex/bl/gko/global/pm/application/service/BusinessHoursService.java
 *
 * NOTES / OPEN POINTS (to be resolved by the team):
 *  - Legacy Project.businessHours was a LIST of intervals per day. The current gko-v3 model
 *    (ProjectSlaItemInterface) has only ONE interval {from,to}. This implementation therefore
 *    supports a single interval. If multiple intervals are still required, the model must be
 *    extended back to an array and this service updated.
 *  - Holidays are taken from the project holidayCalendar (default holiday calendar when not set); its
 *    googleCalendarCodes are merged by ContextGoogleCalendar. Weekends are always non-working days.
 *  - Legacy used Joda Time; this implementation uses java.time.
 *  - Time zone / DST handling is inherited from the stored LocalDateTime values. Please confirm
 *    whether SLA business hours should be evaluated in a fixed project/customer time zone.
 */
@CompileStatic
@Component
class BusinessHoursService {

    private static final int MaxHolidayLookaheadDays = 3660

    @Autowired
    HolidayCalendarResolver holidayCalendarResolver

    LocalTime startTime(MapExt project) {
        project.time('businessHours.from')
    }

    LocalTime endTime(MapExt project) {
        project.time('businessHours.to')
    }

    boolean hasBusinessHours(MapExt project) {
        startTime(project) != null && endTime(project) != null
    }

    /**
     * Returns true when the given date time falls on a non-working day (weekend or holiday) of the holiday
     * calendar of the project.
     *
     * The calendar is the one referenced by {@code project.holidayCalendar}; when not set, the calendar flagged
     * {@code default} is used. Holidays are computed from all Google calendars listed in the calendar's
     * {@code googleCalendarCodes}, merged into one by {@link HolidayCalendarResolver}.
     *
     * NOTE: When neither the project nor a default calendar provides any Google calendar, no day is
     *       considered non-working (legacy behaviour for projects without calendars).
     */
    boolean isHoliday(MapExt project, LocalDateTime dateTime) {
        if (dateTime == null)
            return false

        GoogleCalendar calendar = googleCalendar(project)
        if (calendar == null)
            return false

        LocalDate date = dateTime.toLocalDate()
        return calendar.isWeekend(date) || calendar.isHoliday(date)
    }

    /**
     * Merged Google calendar for the holiday calendar of the project, or null when none is configured.
     */
    private GoogleCalendar googleCalendar(MapExt project) {
        return holidayCalendarResolver.googleCalendarOrNull(project?.string('holidayCalendar'))
    }

    boolean isWithinBusinessHours(MapExt project, LocalDateTime dateTime) {
        if (dateTime == null || !hasBusinessHours(project) || isHoliday(project, dateTime))
            return false

        LocalTime start = startTime(project)
        LocalTime end = endTime(project)
        LocalTime time = dateTime.toLocalTime()
        return !time.isBefore(start) && time.isBefore(end)
    }

    /**
     * End of the next business day, mirroring the legacy
     * {@code groovy/sla/mt/NextBusinessDayEnd} script:
     * take the transaction time plus one day, skip non-working days/holidays and return that day
     * at the end of the project business hours.
     *
     * Example: transaction time Friday 15:00, business hours 7:30-15:30, weekend in the project
     * calendars =&gt; Monday 15:30.
     */
    LocalDateTime nextBusinessDayEnd(MapExt project, LocalDateTime dateTime) {
        if (dateTime == null)
            return null

        LocalTime end = endTime(project)
        if (end == null)
            throw new IllegalStateException("Project ${project?.string('code')} has no business hours configured")

        LocalDateTime nextDay = dateTime.plusDays(1)
        int guard = 0
        while (isHoliday(project, nextDay)) {
            nextDay = nextDay.plusDays(1)
            if (++guard >= MaxHolidayLookaheadDays)
                throw new IllegalStateException(
                    "Next business day not found within $MaxHolidayLookaheadDays days for project ${project?.string('code')}"
                )
        }

        return nextDay.toLocalDate().atTime(end)
    }

    /**
     * Adds business hours to the given date time. Mirrors legacy
     * BusinessHoursService.addBusinessHours(project, dateTime, hours).
     */
    LocalDateTime addBusinessHours(MapExt project, LocalDateTime dateTime, int hours) {
        addBusinessHours(project, dateTime, Duration.ofHours(hours))
    }

    LocalDateTime addBusinessHours(MapExt project, LocalDateTime dateTime, Duration duration) {
        if (dateTime == null)
            return null
        if (!hasBusinessHours(project))
            throw new IllegalStateException("Project ${project.string('code')} has no business hours configured")

        long minutesToAdd = duration.toMinutes()
        if (minutesToAdd <= 0)
            return roundUpToMinute(dateTime)

        LocalDateTime current = roundUpToMinute(dateTime)
        int guard = 0
        while (minutesToAdd > 0 && guard++ < 100000) {
            if (isHoliday(project, current)) {
                current = current.toLocalDate().plusDays(1).atStartOfDay()
                continue
            }

            LocalTime start = startTime(project)
            LocalTime end = endTime(project)
            LocalTime time = current.toLocalTime()

            if (time.isBefore(start)) {
                current = current.toLocalDate().atTime(start)
                continue
            }
            if (!time.isBefore(end)) {
                current = current.toLocalDate().plusDays(1).atStartOfDay()
                continue
            }

            LocalDateTime endOfBusinessDay = current.toLocalDate().atTime(end)
            long available = Duration.between(current, endOfBusinessDay).toMinutes()
            if (available <= 0) {
                current = current.toLocalDate().plusDays(1).atStartOfDay()
                continue
            }

            long toAdd = Math.min(available, minutesToAdd)
            current = current.plusMinutes(toAdd)
            minutesToAdd -= toAdd
        }

        if (guard >= 100000)
            throw new IllegalStateException("Business hours calculation exceeded safety limit for project ${project.string('code')}")

        return current
    }

    /**
     * Returns the business time between two date times. Mirrors legacy
     * BusinessHoursService.getBusinessPeriodBetween(project, start, end).
     *
     * NOTE: This implementation assumes a single business interval per day. It is used mainly for
     *       the transition-log "overstepTime" and "cumulatedHours", not for high-volume reporting.
     */
    Duration getBusinessPeriodBetween(MapExt project, LocalDateTime startDateTime, LocalDateTime endDateTime) {
        if (startDateTime == null || endDateTime == null || !hasBusinessHours(project))
            return Duration.ZERO

        LocalDateTime end = roundUpToMinute(endDateTime)
        LocalDateTime cursor = roundUpToMinute(startDateTime)
        long minutes = 0

        LocalDate day = cursor.toLocalDate()
        LocalDate lastDay = end.toLocalDate()
        while (!day.isAfter(lastDay)) {
            if (!isHoliday(project, day.atStartOfDay())) {
                LocalDateTime dayStart = day.atTime(startTime(project))
                LocalDateTime dayEnd = day.atTime(endTime(project))
                LocalDateTime overlapStart = cursor.isAfter(dayStart) ? cursor : dayStart
                LocalDateTime overlapEnd = end.isBefore(dayEnd) ? end : dayEnd
                if (overlapEnd.isAfter(overlapStart))
                    minutes += Duration.between(overlapStart, overlapEnd).toMinutes()
            }
            day = day.plusDays(1)
        }

        return Duration.ofMinutes(minutes)
    }

    Duration getBusinessHoursPerDay(MapExt project) {
        if (!hasBusinessHours(project))
            return Duration.ZERO
        return Duration.between(startTime(project), endTime(project))
    }

    private LocalDateTime roundUpToMinute(LocalDateTime dateTime) {
        LocalDateTime rounded = dateTime.withSecond(0).withNano(0)
        if (dateTime.second > 0 || dateTime.nano > 0)
            rounded = rounded.plusMinutes(1)
        return rounded
    }
}

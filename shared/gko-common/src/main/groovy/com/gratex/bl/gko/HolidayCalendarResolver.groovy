// Generated/modified by AI Kilo Code, used model google/claude-sonnet-5-5
package com.gratex.bl.gko

import com.gratex.bl.google.ContextGoogleCalendar
import com.gratex.bl.google.GoogleCalendar
import com.gratex.bl.interfaces.persistence.EntityRepository
import com.gratex.bl.object.MapExt
import com.mongodb.client.model.Filters
import groovy.transform.CompileStatic
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.stereotype.Component

/**
 * Resolves the Google calendar used for working day computations from the holiday calendar table
 * (holidayCalendarRepository).
 *
 * A holiday calendar is selected by its code or, when no code is given (or the code is unknown), the first calendar
 * flagged {@code default}. Its {@code googleCalendarCodes} are sent to {@link ContextGoogleCalendar}, which merges
 * the holidays of all of them (e.g. official country calendar extended with a custom company calendar).
 */
@CompileStatic
@Component
class HolidayCalendarResolver {

    @Autowired
    EntityRepository holidayCalendarRepository

    @Autowired
    ContextGoogleCalendar calendarContext

    /**
     * The holiday calendar with the given code, falling back to the default one; null when there is none.
     */
    MapExt holidayCalendar(String code) {
        if (code != null && !code.isBlank()) {
            MapExt calendar = holidayCalendarRepository.getByEntityId(code)
            if (calendar != null)
                return calendar
        }
        return defaultHolidayCalendar()
    }

    /**
     * The first holiday calendar flagged as default; null when there is none.
     */
    MapExt defaultHolidayCalendar() {
        return holidayCalendarRepository.find(Filters.eq('default', true)).first()
    }

    /**
     * Google calendar ids of the holiday calendar with the given code (default calendar when code is empty).
     */
    List<String> googleCalendarCodes(String code) {
        MapExt calendar = holidayCalendar(code)
        List<String> codes = calendar == null ? null : (List<String>) calendar.get('googleCalendarCodes')
        return codes == null ? Collections.<String> emptyList() : codes.findAll { it != null && !it.isBlank() }
    }

    /**
     * Google calendar of the holiday calendar with the given code (default calendar when code is empty). When no
     * Google calendar ids are configured, the calendar configured by the {@code google.calendar.*} properties
     * (see {@link ContextGoogleCalendar#get()}, application wide {@code google.calendar.api.default}) is returned.
     */
    GoogleCalendar googleCalendar(String code = null) {
        return calendarContext.get(googleCalendarCodes(code))
    }

    /**
     * Like {@link #googleCalendar}, but returns null when the holiday calendar has no Google calendar ids
     * (no property based fallback).
     */
    GoogleCalendar googleCalendarOrNull(String code = null) {
        List<String> codes = googleCalendarCodes(code)
        return codes.isEmpty() ? null : calendarContext.get(codes)
    }
}

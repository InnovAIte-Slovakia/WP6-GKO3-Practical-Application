// Generated/modified by AI Kilo Code 7.8.40, used model litellm/deepseek-v4.1-flash
package com.gratex.bl.gko.request

import com.gratex.bl.AppValidationExceptions
import com.gratex.bl.gko.ClassType
import com.gratex.bl.interfaces.RuleContext
import com.gratex.bl.interfaces.persistence.EntityRepository
import com.gratex.bl.object.MapExt
import com.mongodb.client.model.Filters
import groovy.transform.CompileStatic

import java.time.LocalDate
import java.time.LocalDateTime
import java.time.LocalTime

/**
 * Cross-checks that a leave (LE) or absence (ABS) created for the current user does not overlap
 * with another leave or absence already recorded for the same user.
 *
 * <p>The check is not just a date comparison: each day is split into a morning (AM) and an
 * afternoon (PM) slot, so a half-day request only collides with a half-day request that occupies
 * the same slot.</p>
 *
 * <ul>
 *   <li>A leave occupies its whole {@code dateFrom..dateTo} range. {@code firstHalfDay} clears the
 *       morning slot of the first day, {@code lastHalfDay} clears the afternoon slot of the last
 *       day.</li>
 *   <li>An absence occupies its whole {@code dateFrom..dateTo} range. A start after noon occupies
 *       only the afternoon slot of the first day; an end before noon occupies only the morning slot
 *       of the last day.</li>
 * </ul>
 *
 * <p>The overlap is evaluated against leaves and absences of the same requester that are still
 * live (initial or approved). Cancelled and rejected requests no longer block the period. The check
 * applies on creation and while the request is still in the initial state.</p>
 */
@CompileStatic
class RequestOverlapValidator {

    /** Boundary between the morning and the afternoon slot of a working day. */
    static final LocalTime NOON = LocalTime.NOON

    /** Workflow states of an existing request that still block the requested period. */
    static final List<String> BLOCKING_STATES = ['initial', 'approved']

    private static final int AM = 0
    private static final int PM = 1

    /**
     * A day split into two slots. {@code am}/{@code pm} are true when the request occupies the
     * corresponding half of the day.
     */
    @CompileStatic
    static class DaySlot {
        final LocalDate date
        final boolean am
        final boolean pm

        DaySlot(LocalDate date, boolean am, boolean pm) {
            this.date = date
            this.am = am
            this.pm = pm
        }

        boolean overlaps(DaySlot other) {
            if (other == null || date != other.date)
                return false
            return (am && other.am) || (pm && other.pm)
        }
    }

    /**
     * Validates the current leave/absence request in {@code ctx} against the other live requests of
     * the same requester. Reports a {@link AppValidationExceptions#REQUEST_DATE_OVERLAP} error for
     * the first conflicting day.
     */
    static void validate(RuleContext ctx, EntityRepository otherRepository) {
        if (!applies(ctx))
            return
        if (isHomeOfficeAbsence(ctx.entityMap, ctx.repository))
            return

        MapExt entity = ctx.entityMap
        String requester = entity.string('requester')
        if (!requester)
            requester = ctx.transactionContext.currentUser
        if (!requester)
            return

        Map<LocalDate, DaySlot> requested = currentSlots(ctx)
        if (requested.isEmpty())
            return

        // leave <-> absence cross check: always the opposite repository, never the current one.
        Conflict conflict = findConflict(ctx, otherRepository, requester, requested)
        if (conflict != null) {
            DaySlot slot = firstOverlap(requested, entitySlots(conflict.repository, conflict.entity))
            String type = conflict.repository.modelBean instanceof ClassType
                    ? ((ClassType) conflict.repository.modelBean).classType
                    : conflict.repository.name
            String conflictCode = conflict.entity.string('code')
            String date = slot != null ? slot.date.toString() : requested.keySet().first().toString()
            ctx.error(AppValidationExceptions.REQUEST_DATE_OVERLAP, type, conflictCode, date)
        }
    }

    /** An existing request together with the repository it was loaded from. */
    @CompileStatic
    static class Conflict {
        final EntityRepository repository
        final MapExt entity

        Conflict(EntityRepository repository, MapExt entity) {
            this.repository = repository
            this.entity = entity
        }
    }

    /**
     * Returns the first existing request (with its repository) that overlaps the requested slots, or
     * null when the period is free.
     */
    private static Conflict findConflict(RuleContext ctx, EntityRepository repository, String requester,
                                         Map<LocalDate, DaySlot> requested) {
        LocalDate from = requested.keySet().min()
        LocalDate to = requested.keySet().max()

        List<MapExt> existing = repository.find(Filters.and(
                Filters.eq('requester', requester),
                Filters.in('workflow.state', BLOCKING_STATES),
                Filters.lte('dateFrom', to),
                Filters.gte('dateTo', from)))
                .securityFilter(false)
                .validityFilter(false)
                .toArray()

        String ownCode = ctx.entityMap.string('code')
        for (MapExt candidate : existing) {
            if (ownCode && ownCode == candidate.string('code'))
                continue
            if (isHomeOfficeAbsence(candidate, repository))
                continue
            DaySlot overlap = firstOverlap(requested, entitySlots(repository, candidate))
            if (overlap != null)
                return new Conflict(repository, candidate)
        }
        return null
    }

    /** Returns the first requested slot that collides with any existing slot, or null. */
    static DaySlot firstOverlap(Map<LocalDate, DaySlot> requested, Map<LocalDate, DaySlot> existing) {
        for (Map.Entry<LocalDate, DaySlot> entry : requested.entrySet()) {
            if (entry.value.overlaps(existing.get(entry.key)))
                return entry.value
        }
        return null
    }

    /** Builds the day-slot map for the request currently being validated. */
    static Map<LocalDate, DaySlot> currentSlots(RuleContext ctx) {
        MapExt entity = ctx.entityMap
        if (ctx.repository.modelBean instanceof AbsenceModel)
            return absenceSlots(entity)
        return leaveSlots(entity)
    }

    /** Builds the day-slot map for a stored request loaded from {@code repository}. */
    static Map<LocalDate, DaySlot> entitySlots(EntityRepository repository, MapExt entity) {
        if (repository.modelBean instanceof AbsenceModel)
            return absenceSlots(entity)
        return leaveSlots(entity)
    }

    /**
     * Slots covered by a leave. The first day loses its morning slot when {@code firstHalfDay} is
     * set; the last day loses its afternoon slot when {@code lastHalfDay} is set.
     */
    static Map<LocalDate, DaySlot> leaveSlots(MapExt entity) {
        LocalDate from = asDate(entity.get('dateFrom'))
        LocalDate to = asDate(entity.get('dateTo'))
        if (from == null || to == null || from.isAfter(to))
            return Collections.emptyMap()

        boolean firstHalfDay = Boolean.TRUE == entity.get('firstHalfDay')
        boolean lastHalfDay = Boolean.TRUE == entity.get('lastHalfDay')

        Map<LocalDate, DaySlot> result = new LinkedHashMap<>()
        for (LocalDate day = from; !day.isAfter(to); day = day.plusDays(1)) {
            boolean am = true
            boolean pm = true
            if (firstHalfDay && day == from)
                am = false
            if (lastHalfDay && day == to)
                pm = false
            result.put(day, new DaySlot(day, am, pm))
        }
        return result
    }

    /**
     * Slots covered by an absence. The start after noon clears the morning slot of the first day;
     * the end before noon clears the afternoon slot of the last day.
     */
    static Map<LocalDate, DaySlot> absenceSlots(MapExt entity) {
        LocalDateTime timeFrom = asDateTime(entity.get('timeFrom'))
        LocalDateTime timeTo = asDateTime(entity.get('timeTo'))

        LocalDate from = timeFrom != null ? timeFrom.toLocalDate() : asDate(entity.get('dateFrom'))
        LocalDate to = timeTo != null ? timeTo.toLocalDate() : asDate(entity.get('dateTo'))
        if (from == null || to == null || from.isAfter(to))
            return Collections.emptyMap()

        boolean startPmOnly = timeFrom != null && timeFrom.toLocalTime().isAfter(NOON)
        boolean endAmOnly = timeTo != null && !timeTo.toLocalTime().isAfter(NOON)

        Map<LocalDate, DaySlot> result = new LinkedHashMap<>()
        for (LocalDate day = from; !day.isAfter(to); day = day.plusDays(1)) {
            boolean am = true
            boolean pm = true
            if (startPmOnly && day == from)
                am = false
            if (endAmOnly && day == to)
                pm = false
            result.put(day, new DaySlot(day, am, pm))
        }
        return result
    }

    /** Home office absences (absenceType HO) are excluded from the overlap check on both sides. */
    static boolean isHomeOfficeAbsence(MapExt entity, EntityRepository repository) {
        return repository.modelBean instanceof AbsenceModel
                && entity.string('absenceType') == AbsenceModel.HOME_OFFICE_TYPE
    }

    /**
     * The overlap check applies on creation and while the request is still in the initial state,
     * mirroring the previous-month rules.
     */
    static boolean applies(RuleContext ctx) {
        return PreviousMonthDateValidator.applies(ctx)
    }

    private static LocalDate asDate(Object value) {
        if (value == null) return null
        if (value instanceof LocalDate) return (LocalDate) value
        if (value instanceof LocalDateTime) return ((LocalDateTime) value).toLocalDate()
        return LocalDate.parse(value.toString())
    }

    private static LocalDateTime asDateTime(Object value) {
        if (value == null) return null
        if (value instanceof LocalDateTime) return (LocalDateTime) value
        if (value instanceof LocalDate) return ((LocalDate) value).atStartOfDay()
        return LocalDateTime.parse(value.toString())
    }
}

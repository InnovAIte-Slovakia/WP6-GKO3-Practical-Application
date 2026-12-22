package com.gratex.bl.gko.validation

import com.gratex.bl.interfaces.RuleContext
import groovy.transform.CompileStatic

import java.time.LocalDate

/**
 * Utility class for date validation in GKO entities.
 * Provides reusable validation logic for date fields like startDate, dueDate, etc.
 */
@CompileStatic
class DateValidationUtils {

    /**
     * Validates that date fields are within a reasonable range.
     * Can be used with inputRule in entity models.
     *
     * @param ctx the rule context from the inputRule
     * @param dateFields List of field names to validate (e.g., ['startDate', 'dueDate'])
     * @param maxYearsInFuture Maximum years allowed in the future (default: 100)
     * @param minYear Minimum year allowed (default: 1900)
     */
    static void validateDateRange(RuleContext ctx, List dateFields,
                                   int maxYearsInFuture, int minYear) {
        int currentYear = LocalDate.now().year
        int maxYear = currentYear + maxYearsInFuture
        
        dateFields.each { def field ->
            Object value = ctx.entityMap.get(field)
            if (value != null) {
                def yearVal = extractYear(value)
                if (yearVal instanceof Integer) {
                    int year = (int) yearVal
                    if (year > maxYear) {
                        ctx.error("${field} must not be more than ${maxYearsInFuture} years in the future (current year: ${currentYear})")
                    }
                    if (year < minYear) {
                        ctx.error("${field} must not be before year ${minYear}")
                    }
                }
            }
        }
    }

    /**
     * Validates date fields with per-field configuration.
     * Use this when different fields need different validation rules.
     *
     * @param ctx the rule context from the inputRule
     * @param fieldConfigs Map where key is field name and value is map with maxYearsInFuture and minYearsBack
     *                     e.g., ['startDate': [maxYearsInFuture: 100, minYearsBack: 5], 'dueDate': [maxYearsInFuture: 100]]
     */
    static void validateDateRangePerField(RuleContext ctx, Map fieldConfigs) {
        int currentYear = LocalDate.now().year
        
        for (Object entryObj : fieldConfigs.entrySet()) {
            Map.Entry entry = (Map.Entry) entryObj
            String field = entry.getKey().toString()
            Map config = (Map) entry.getValue()
            
            def maxYearsFutureVal = config.get('maxYearsInFuture')
            int maxYearsInFuture = maxYearsFutureVal != null ? (int) maxYearsFutureVal : 100
            
            def minYearsBackVal = config.get('minYearsBack')
            int minYearsBack = minYearsBackVal != null ? (int) minYearsBackVal : 0
            
            int maxYear = currentYear + maxYearsInFuture
            int minYear = currentYear - minYearsBack
            
            Object value = ctx.entityMap.get(field)
            if (value != null) {
                def yearVal = extractYear(value)
                if (yearVal instanceof Integer) {
                    int year = (int) yearVal
                    if (year > maxYear) {
                        ctx.error("${field} must not be more than ${maxYearsInFuture} years in the future (current year: ${currentYear})")
                    }
                    if (minYearsBack > 0 && year < minYear) {
                        ctx.error("${field} must not be older than ${minYearsBack} years (minimum year: ${minYear})")
                    }
                }
            }
        }
    }

    /**
     * Creates an inputRule closure for date range validation.
     * Use this in entity model init() methods.
     *
     * @param dateFields List of date field names to validate
     * @param config Optional configuration map with maxYearsInFuture and minYear
     * @return Closure that can be used as inputRule
     */
    static Closure createDateRangeValidator(List<String> dateFields, Map config = [:]) {
        def maxYearsFutureVal = config.get('maxYearsInFuture')
        int maxYearsInFuture = maxYearsFutureVal instanceof Integer ? (int) maxYearsFutureVal : 100
        
        def minYearVal = config.get('minYear')
        int minYear = minYearVal instanceof Integer ? (int) minYearVal : 1900
        
        return { ctx -> validateDateRange(ctx as RuleContext, dateFields, maxYearsInFuture, minYear) }
    }

    /**
     * Validates that dueDate is not before startDate.
     * Use this for cross-field validation where one date must not be before another.
     *
     * @param ctx the rule context from the inputRule
     * @param startDateField the name of the start date field
     * @param dueDateField the name of the due date field
     */
    static void validateDueDateAfterStartDate(RuleContext ctx, String startDateField, String dueDateField) {
        Object startDateValue = ctx.entityMap.get(startDateField)
        Object dueDateValue = ctx.entityMap.get(dueDateField)

        // Skip validation if either date is missing
        if (startDateValue == null || dueDateValue == null) {
            return
        }

        LocalDate startDate = parseToLocalDate(startDateValue)
        LocalDate dueDate = parseToLocalDate(dueDateValue)

        if (startDate != null && dueDate != null && dueDate.isBefore(startDate)) {
            ctx.error("${dueDateField} must not be before ${startDateField}")
        }
    }

    /**
     * Creates an inputRule closure for validating that dueDate >= startDate.
     * Use this in entity model init() methods.
     *
     * @param startDateField the name of the start date field
     * @param dueDateField the name of the due date field
     * @return Closure that can be used as inputRule
     */
    static Closure createDueDateAfterStartDateValidator(String startDateField, String dueDateField) {
        return { ctx -> validateDueDateAfterStartDate(ctx as RuleContext, startDateField, dueDateField) }
    }

    /**
     * Parses various date representations to LocalDate.
     *
     * @param value The date value (LocalDate, String, Date, etc.)
     * @return LocalDate or null if parsing fails
     */
    static LocalDate parseToLocalDate(Object value) {
        if (value == null) {
            return null
        }

        if (value instanceof LocalDate) {
            return (LocalDate) value
        }

        if (value instanceof String) {
            try {
                return LocalDate.parse((String) value)
            } catch (Exception e) {
                return null
            }
        }

        if (value instanceof java.util.Date) {
            try {
                return ((java.util.Date) value).toInstant().atZone(java.time.ZoneId.systemDefault()).toLocalDate()
            } catch (Exception e) {
                return null
            }
        }

        return null
    }

    /**
     * Extracts year from various date representations.
     *
     * @param value The date value (LocalDate, String, Date, etc.)
     * @return The year as Integer, or null if extraction fails
     */
    static Integer extractYear(Object value) {
        if (value == null) {
            return null
        }
        
        if (value instanceof LocalDate) {
            return ((LocalDate) value).year
        }
        
        if (value instanceof String) {
            try {
                return LocalDate.parse((String) value).year
            } catch (Exception e) {
                return null
            }
        }
        
        if (value instanceof java.util.Date) {
            try {
                return ((java.util.Date) value).toInstant().atZone(java.time.ZoneId.systemDefault()).toLocalDate().year
            } catch (Exception e) {
                return null
            }
        }
        
        return null
    }
}
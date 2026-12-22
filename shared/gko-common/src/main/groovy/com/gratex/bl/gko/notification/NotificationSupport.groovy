// Generated/modified by AI Kilo Code 7.8.32, used model litellm/deepseek-v4.1-flash
package com.gratex.bl.gko.notification

import com.gratex.bl.exception.FrameworkException

import java.time.temporal.Temporal
import java.time.temporal.TemporalAmount

/**
 * Stateless helpers shared by the notification collector and the outbox dispatcher.
 *
 * <p>Generated/modified by AI Kilo Code 7.8.32, used model
 * litellm/deepseek-v4.1-flash</p>
 */
final class NotificationSupport {

    static final String WILDCARD = '*'
    static final List<String> DEFAULT_PROJECT_FIELDS = ['parentProject', 'project', 'controllingProject']

    private NotificationSupport() {
    }

    /**
     * Returns {@code true} when the configured list does not restrict the value.
     */
    static boolean wildcardMatch(List<String> configured, String value) {
        if (configured == null || configured.isEmpty())
            return true
        if (configured.contains(WILDCARD))
            return true
        if (value == null)
            return false
        configured.contains(value)
    }

    /**
     * Converts any value to a plain, JSON-friendly snapshot. Live {@code MapExt}/{@code ListExt}
     * references are never kept.
     */
    static Object sanitize(Object value, int maxFields = 200, int maxValueLength = 2000) {
        sanitizeInternal(value, maxFields, maxValueLength, Collections.newSetFromMap(new IdentityHashMap<Object, Boolean>()), 0)
    }

    private static Object sanitizeInternal(Object value, int maxFields, int maxValueLength, Set<Object> seen, int depth) {
        if (value == null)
            return null
        if (value instanceof CharSequence)
            return truncate(value.toString(), maxValueLength)
        if (value instanceof Number || value instanceof Boolean)
            return value
        if (value instanceof Character)
            return value.toString()
        if (value instanceof Enum)
            return ((Enum) value).name()
        if (value instanceof Temporal || value instanceof Date || value instanceof Calendar)
            return value.toString()
        if (value instanceof TemporalAmount)
            return value.toString()
        if (depth > 16)
            return truncate(String.valueOf(value), maxValueLength)

        if (value instanceof Map) {
            if (!seen.add(value))
                return '<cycle>'
            try {
                Map<String, Object> result = new LinkedHashMap<>()
                int count = 0
                for (Object entryObject : ((Map) value).entrySet()) {
                    if (count++ >= maxFields)
                        break
                    Map.Entry entry = (Map.Entry) entryObject
                    result.put(String.valueOf(entry.key), sanitizeInternal(entry.value, maxFields, maxValueLength, seen, depth + 1))
                }
                return result
            } finally {
                seen.remove(value)
            }
        }

        if (value instanceof Iterable) {
            if (!seen.add(value))
                return '<cycle>'
            try {
                List<Object> result = new ArrayList<>()
                int count = 0
                for (Object item : (Iterable) value) {
                    if (count++ >= maxFields)
                        break
                    result.add(sanitizeInternal(item, maxFields, maxValueLength, seen, depth + 1))
                }
                return result
            } finally {
                seen.remove(value)
            }
        }

        if (value.getClass().isArray()) {
            List<Object> result = new ArrayList<>()
            int length = java.lang.reflect.Array.getLength(value)
            for (int i = 0; i < length && i < maxFields; i++) {
                result.add(sanitizeInternal(java.lang.reflect.Array.get(value, i), maxFields, maxValueLength, seen, depth + 1))
            }
            return result
        }

        return truncate(String.valueOf(value), maxValueLength)
    }

    static String truncate(String value, int maxValueLength) {
        if (value == null || maxValueLength <= 0 || value.length() <= maxValueLength)
            return value
        return value.substring(0, maxValueLength)
    }

    static String stringValue(Object value) {
        if (value == null)
            return null
        if (value instanceof Map)
            return (String) ((Map) value).get('code') ?: (String) ((Map) value).get('value')
        if (value instanceof CharSequence)
            return value.toString()
        return String.valueOf(value)
    }

    static List<String> stringList(Object value) {
        if (value == null)
            return []
        if (value instanceof Iterable)
            return ((Iterable) value).collect { Object item -> stringValue(item) }.findAll { String item -> item != null }
        String single = stringValue(value)
        return single != null ? [single] : []
    }

    static String errorCode(Throwable error) {
        if (error == null)
            return null
        Throwable current = error
        while (current != null) {
            if (current instanceof FrameworkException) {
                String code = ((FrameworkException) current).code
                if (code)
                    return code
            }
            current = current.cause
        }
        return error.getClass().simpleName
    }

    static String errorMessage(Throwable error) {
        if (error == null)
            return null
        Throwable current = error
        String message = null
        while (current != null) {
            if (current.message) {
                message = current.message
                break
            }
            current = current.cause
        }
        return truncate(message ?: error.getClass().name, 4000)
    }
}

// Generated/modified by AI Kilo Code 7.8.40, used model litellm/google/claude-sonnet-5-5
package com.gratex.bl.gko.notification

import com.gratex.bl.interfaces.EntityContext
import com.gratex.bl.interfaces.persistence.EntityRepository
import com.gratex.bl.object.MapExt
import groovy.transform.CompileStatic

/**
 * Shared behaviour of the typed profile models: generating the profile code, and releasing the
 * cached profiles when one is saved. Kept out of the models so each model stays a small, readable
 * declaration of its own fields and functions.
 *
 * <p>Generated/modified by AI Kilo Code 7.8.40, used model litellm/google/claude-sonnet-5-5</p>
 */
@CompileStatic
final class NotificationProfileSupport {

    private NotificationProfileSupport() {
    }

    /**
     * Profile code of the form {@code NPR-<TYPE>-<16 hex>}; the type is part of the code so a code
     * alone tells which document type the profile belongs to.
     */
    static String generateCode(String typeCode) {
        return 'NPR-' + typeCode + '-' + UUID.randomUUID().toString().replace('-', '').substring(0, 16).toUpperCase()
    }

    /**
     * Fills the code of a new profile when none was given.
     */
    static void initCode(EntityContext ctx, String typeCode) {
        Map map = (Map) ctx.entity
        if (!map.get('code')) {
            map.put('code', generateCode(typeCode))
        }
    }

    /**
     * Validates a profile on save against the code tables of transitions and fields and reports
     * every problem as a validation error.
     *
     * <p>The two code tables belong to the application. When one is not available (an application
     * that does not define it, for example SLA) the check that needs it is skipped, rather than
     * rejecting every profile.</p>
     *
     * @param transitions repository of the transitions code table, may be {@code null}
     * @param fields      repository of the fields code table, may be {@code null}
     */
    static void validateOnSave(EntityContext ctx, Collection<String> classTypes,
                               EntityRepository transitions, EntityRepository fields) {
        Map<String, String> knownTransitions = codeToClassType(transitions)
        Map<String, String> knownFields = codeToClassType(fields)
        Map profile = (Map) ctx.entity
        List<String> problems = NotificationProfileValidation.validate(
                profile, classTypes, knownTransitions == null ? acceptAll(profile, 'transitions', classTypes) : knownTransitions,
                knownFields == null ? acceptAll(profile, 'fields', classTypes) : knownFields)
        problems.each { String problem -> ctx.error(problem) }
    }

    /** Maps a code table to code -> class type; {@code null} when the table is unavailable. */
    private static Map<String, String> codeToClassType(EntityRepository repository) {
        if (repository == null) {
            return null
        }
        Map<String, String> result = new HashMap<>()
        for (MapExt row : repository.find().toArray()) {
            result.put(String.valueOf(row.get('code')), NotificationSupport.stringValue(row.get('classType')))
        }
        return result
    }

    /** Treats every listed value as known and owned by the profile type, i.e. skips that check. */
    private static Map<String, String> acceptAll(Map profile, String property, Collection<String> classTypes) {
        Map<String, String> result = new HashMap<>()
        String owner = classTypes.isEmpty() ? null : classTypes.iterator().next()
        NotificationSupport.stringList(profile.get(property)).each { String value -> result.put(value, owner) }
        return result
    }

    /**
     * @return {@code true} when the code carries the given type, i.e. it starts with
     *         {@code NPR-<TYPE>-}
     */
    static boolean codeBelongsTo(String code, String typeCode) {
        return code != null && code.startsWith('NPR-' + typeCode + '-')
    }
}

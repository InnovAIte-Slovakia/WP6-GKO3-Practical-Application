// Generated/modified by AI Kilo Code 7.8.40, used model litellm/google/claude-sonnet-5-5
package com.gratex.bl.gko.notification

import groovy.transform.CompileStatic

/**
 * Plain, immutable-by-convention description of one workflow transition, handed to the developer
 * written profile functions ({@code verify}, {@code condition}, {@code recipients}).
 *
 * <p>The event holds only plain data ({@code Map}, {@code List}, strings). It never keeps a live
 * {@code MapExt}, an {@code EntityContext} or a transaction, so a function cannot reach back into
 * the request, and the same event can be evaluated later in another thread (the asynchronous
 * evaluator) or replayed by the dry-run.</p>
 *
 * <p>Generated/modified by AI Kilo Code 7.8.40, used model litellm/google/claude-sonnet-5-5</p>
 */
@CompileStatic
class NotificationEvent {

    /** root document entity id */
    String documentId
    /** class type of the document, e.g. TSK */
    String classType
    String workflowId
    String action
    String sourceState
    /** {@code null} when the transition was rejected */
    String targetState
    /** SUCCESS or FAILURE */
    String outcome
    String errorCode
    /**
     * Author of the change, captured when the transition was recorded. {@code null} for batch,
     * cron or event processing without a user. Functions must read the author here and not from a
     * transaction context, which may belong to another user or to none.
     */
    String user
    /** every project code the document belongs to, see {@link #projectCodesOf} */
    List<String> projectCodes = []
    /** entity after the transition */
    Map<String, Object> entity = [:]
    /** entity before the transition, empty for a newly created entity */
    Map<String, Object> originalEntity = [:]
    /** field name to {@code [old: ..., new: ...]} */
    Map<String, Map<String, Object>> changedFields = [:]
    /** values the rules added with {@code addField} */
    Map<String, Object> collectedFields = [:]
    List<String> tags = []

    // ------------------------------------------------------------------
    // helpers for the profile functions
    // ------------------------------------------------------------------

    /**
     * @return {@code true} when the field changed during the transition
     */
    boolean changed(String field) {
        return field != null && changedFields.containsKey(field)
    }

    /**
     * @return the value after the change; falls back to the entity when the field did not change
     */
    Object newValue(String field) {
        Map<String, Object> change = changedFields.get(field)
        if (change != null) {
            return change.get('new')
        }
        return entity.get(field)
    }

    /**
     * @return the value before the change; {@code null} when the field did not change or is new
     */
    Object oldValue(String field) {
        Map<String, Object> change = changedFields.get(field)
        return change == null ? null : change.get('old')
    }

    /**
     * @return {@code true} when the field changed and its new value is one of the given values
     */
    boolean changedTo(String field, Collection<?> values) {
        return changed(field) && sameAny(newValue(field), values)
    }

    /**
     * @return {@code true} when the field changed and its old value was one of the given values
     */
    boolean changedFrom(String field, Collection<?> values) {
        return changed(field) && sameAny(oldValue(field), values)
    }

    private static boolean sameAny(Object value, Collection<?> candidates) {
        if (candidates == null) {
            return false
        }
        for (Object candidate : candidates) {
            if (value == null ? candidate == null : value.toString() == String.valueOf(candidate)) {
                return true
            }
        }
        return false
    }

    // ------------------------------------------------------------------
    // project codes
    // ------------------------------------------------------------------

    /**
     * Collects the codes of the projects a document belongs to: every {@code PRJ} item of its
     * {@code path} and, when the document is itself a project, its own code.
     *
     * <p>This is the same rule as {@code UserProjectSecurity.parentProjectCodes}, deliberately, so
     * the group of people notified about a document is the group of people who can see it: project
     * membership is inherited downwards through the path.</p>
     *
     * @param path       the {@code path} list of the entity, may be {@code null}
     * @param classType  class type of the entity
     * @param entityCode code of the entity
     * @return distinct project codes in path order; never {@code null}
     */
    static List<String> projectCodesOf(Object path, String classType, String entityCode) {
        LinkedHashSet<String> codes = new LinkedHashSet<>()
        if (path instanceof Iterable) {
            for (Object item : (Iterable) path) {
                if (!(item instanceof Map)) {
                    continue
                }
                Map map = (Map) item
                if (NotificationSupport.stringValue(map.get('classType')) != 'PRJ') {
                    continue
                }
                String parentId = NotificationSupport.stringValue(map.get('parentId'))
                if (parentId != null) {
                    codes.add(parentId)
                }
            }
        }
        if (classType == 'PRJ' && entityCode != null) {
            codes.add(entityCode)
        }
        return new ArrayList<String>(codes)
    }
}

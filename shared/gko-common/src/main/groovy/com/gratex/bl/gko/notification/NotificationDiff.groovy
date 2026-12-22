// Generated/modified by AI Kilo Code 7.8.40, used model litellm/google/claude-sonnet-5-5
package com.gratex.bl.gko.notification

import com.gratex.bl.object.MapExt
import com.gratex.bl.util.MapDiffUtils
import com.gratex.bl.util.ObjectTraverse
import groovy.transform.CompileStatic

/**
 * Computes the changed fields of a transition as {@code field -> [old: ..., new: ...]}.
 *
 * <p>Built on {@link MapDiffUtils}, which already understands the model: it matches array items by
 * id, honours {@code skipHistory} and is pinned by {@code MapDiffUtilsTest}. It is called twice,
 * because one call yields only one direction:</p>
 * <ul>
 *   <li>{@code PERMISSION} (forward) returns the <b>new</b> values; a removed value comes back as
 *   the internal marker {@code ObjectTraverse.ReturnValue.REMOVE}, which is turned into
 *   {@code null} here.</li>
 *   <li>{@code HISTORY} (reverse) returns the <b>old</b> values, skips {@code skipHistory}
 *   properties (for example the workflow history, which changes with every transition and is
 *   never a business change) and, for a created entity, returns every key with {@code null}.</li>
 * </ul>
 *
 * <p>The two calls do not return the same set of keys: {@code HISTORY} omits {@code skipHistory}
 * properties, {@code PERMISSION} does not. A field is therefore reported <b>only when both</b>
 * calls know it. That makes the {@code skipHistory} properties drop out, which is the wanted
 * behaviour, and means no field can appear with only one of its two values.</p>
 *
 * <p>An object or an array is reported as a whole under its property name, as the diff returns
 * it; the old and the new value are the complete structures. Keys starting with an underscore
 * (revision, migration data, warnings) are framework bookkeeping and are never reported.</p>
 *
 * <p>Both inputs must be {@code MapExt} bound to the entity model; the diff needs the model to
 * find {@code skipHistory} and item ids.</p>
 *
 * <p>Generated/modified by AI Kilo Code 7.8.40, used model litellm/google/claude-sonnet-5-5</p>
 */
@CompileStatic
final class NotificationDiff {

    private NotificationDiff() {
    }

    /**
     * @param current  the entity after the transition; may be {@code null}
     * @param original the entity before the transition; {@code null} for a newly created entity
     * @return changed fields in the order of the new state; empty when nothing changed or the
     *         current entity is {@code null}; never {@code null}
     */
    static Map<String, Map<String, Object>> diff(MapExt current, MapExt original) {
        Map<String, Map<String, Object>> result = new LinkedHashMap<>()
        if (current == null) {
            return result
        }

        MapExt forward = MapDiffUtils.diff(current, original, MapDiffUtils.DiffMode.PERMISSION)
        MapExt reverse = MapDiffUtils.diff(current, original, MapDiffUtils.DiffMode.HISTORY)
        if (forward == null || reverse == null) {
            return result
        }

        for (Map.Entry<String, Object> entry : forward.entrySet()) {
            String field = entry.key
            if (isBookkeeping(field) || !reverse.containsKey(field)) {
                continue
            }
            Map<String, Object> change = new LinkedHashMap<>()
            change.put('old', plain(reverse.get(field)))
            change.put('new', plain(entry.value))
            result.put(field, change)
        }
        return result
    }

    /**
     * Merges the automatic diff with the changes a rule added by hand ({@code addChangedField}).
     * A manual entry <b>wins</b> over the automatic one for the same field: a rule may know the
     * value better, for example after it recalculated it.
     *
     * <p>A manual value carries only the new value. The old value is taken from the automatic diff
     * when the field is in it, otherwise from the original entity; it is {@code null} when the
     * field did not exist before. A manual entry that already has the shape
     * {@code [old: ..., new: ...]} is kept as given.</p>
     *
     * @param automatic      result of {@link #diff}, already converted to plain data
     * @param manual         field to new value as added by rules, plain data
     * @param originalEntity the entity before the transition, plain data; may be {@code null}
     * @return a new map; the inputs are not modified; never {@code null}
     */
    static Map<String, Map<String, Object>> merge(Map<String, Map<String, Object>> automatic,
                                                  Map<String, Object> manual,
                                                  Map<String, Object> originalEntity) {
        Map<String, Map<String, Object>> result = new LinkedHashMap<>()
        if (automatic != null) {
            for (Map.Entry<String, Map<String, Object>> entry : automatic.entrySet()) {
                result.put(entry.key, new LinkedHashMap<String, Object>(entry.value))
            }
        }
        if (manual == null) {
            return result
        }
        for (Map.Entry<String, Object> entry : manual.entrySet()) {
            String field = entry.key
            if (field == null) {
                continue
            }
            Object value = entry.value
            if (value instanceof Map && ((Map) value).containsKey('new')) {
                result.put(field, new LinkedHashMap<String, Object>((Map) value))
                continue
            }
            Map<String, Object> change = new LinkedHashMap<>()
            Map<String, Object> known = result.get(field)
            if (known != null) {
                change.put('old', known.get('old'))
            } else {
                change.put('old', originalEntity == null ? null : originalEntity.get(field))
            }
            change.put('new', value)
            result.put(field, change)
        }
        return result
    }

    /**
     * @return {@code true} for keys the framework maintains itself, which are not business changes
     */
    static boolean isBookkeeping(String field) {
        return field == null || field.startsWith('_')
    }

    /**
     * Turns the diff marker for a removed value into {@code null}; any other value is returned
     * unchanged.
     */
    private static Object plain(Object value) {
        return value == ObjectTraverse.ReturnValue.REMOVE ? null : value
    }
}

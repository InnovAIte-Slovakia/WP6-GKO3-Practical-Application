// Generated/modified by AI Kilo Code 7.8.40, used model litellm/google/claude-sonnet-5-5
package com.gratex.bl.gko.notification

import groovy.transform.CompileStatic

/**
 * Pure decision whether any enabled profile can apply to a document class type.
 *
 * <p>Every profile carries the class types it belongs to in the property {@link #CLASS_TYPES_PROPERTY},
 * written by the typed profile model when the profile is loaded. A profile without that property
 * is treated as applying to every class type: the collector must never silently drop a transition
 * because a profile does not say what it is for.</p>
 *
 * <p>This is only a cost gate. It does not decide whether a profile matches a transition; that is
 * {@link NotificationMatcher}.</p>
 *
 * <p>Generated/modified by AI Kilo Code 7.8.40, used model litellm/google/claude-sonnet-5-5</p>
 */
@CompileStatic
final class NotificationWatchedTypes {

    /** Property the loader adds to a profile: the class types its profile type covers. */
    static final String CLASS_TYPES_PROPERTY = '_classTypes'

    private NotificationWatchedTypes() {
    }

    /**
     * @param classType class type of the document, {@code null} when unknown
     * @param profiles  profiles as served by the cache
     * @return {@code true} when at least one enabled profile may apply to the class type
     */
    static boolean isWatched(String classType, Collection<Map> profiles) {
        if (classType == null) {
            return true
        }
        if (profiles == null || profiles.isEmpty()) {
            return false
        }
        for (Map profile : profiles) {
            if (profile == null || NotificationMatcher.isDisabled(profile)) {
                continue
            }
            List<String> covered = NotificationSupport.stringList(profile.get(CLASS_TYPES_PROPERTY))
            if (covered.isEmpty() || covered.contains(classType)) {
                return true
            }
        }
        return false
    }
}

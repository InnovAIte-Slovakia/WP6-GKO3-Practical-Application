// Generated/modified by AI Kilo Code 7.8.40, used model litellm/google/claude-sonnet-5-5
package com.gratex.bl.gko.notification

import groovy.transform.CompileStatic

/**
 * Pure validation of a notification override when it is saved.
 *
 * <p>The checks guard what the data model cannot express:</p>
 * <ul>
 *   <li>only the subject type {@code USER} exists in this version; an override for a role is
 *   refused, because a role cannot be reliably resolved to users,</li>
 *   <li>the profile type must be one of the registered profile types,</li>
 *   <li>a profile code, when given, must belong to that type: profile codes carry the type
 *   ({@code NPR-TSK-...}), so a code of another type is caught without a database read,</li>
 *   <li>an override that changes nothing is refused, because it only clutters the user's list.</li>
 * </ul>
 *
 * <p>That a named profile really exists is not checked here; it needs the profile repository and
 * is done by the model, which can read it.</p>
 *
 * <p>Generated/modified by AI Kilo Code 7.8.40, used model litellm/google/claude-sonnet-5-5</p>
 */
@CompileStatic
final class NotificationOverrideValidation {

    private NotificationOverrideValidation() {
    }

    /**
     * @param override     the override being saved
     * @param typeClassTypes profile repository key of each registered profile type to the class types it
     *                       covers, as the registry reports them; the single source of the relation
     *                       between a profile type and the code type in its profile codes
     * @return human readable problems; empty when the override is valid
     */
    static List<String> validate(Map override, Map<String, Collection<String>> typeClassTypes) {
        Collection<String> profileKeys = typeClassTypes.keySet()
        List<String> problems = new ArrayList<>()
        if (override == null) {
            problems.add('Override is missing')
            return problems
        }

        String subjectType = NotificationSupport.stringValue(override.get('subjectType'))
        if (subjectType != null && subjectType != NotificationOverrideModel.USER) {
            problems.add("Subject type '${subjectType}' is not supported, only ${NotificationOverrideModel.USER} is".toString())
        }

        String profileType = NotificationSupport.stringValue(override.get('profileType'))
        if (profileType == null) {
            problems.add('Profile type is required')
        } else if (!profileKeys.contains(profileType)) {
            problems.add("Unknown profile type '${profileType}'".toString())
        }

        String profile = isFilled(override.get('profile')) ? NotificationSupport.stringValue(override.get('profile')).trim() : null
        if (profile != null && profileType != null && profileKeys.contains(profileType)) {
            String typeCode = typeCodeOf(profile)
            if (typeCode == null) {
                problems.add("Profile code '${profile}' is not a notification profile code".toString())
            } else if (!typeClassTypes.get(profileType).contains(typeCode)) {
                problems.add("Profile '${profile}' does not belong to profile type '${profileType}'".toString())
            }
        }

        if (!changesSomething(override)) {
            problems.add('The override changes nothing: remove a state, transition or field, restrict it to a project, or mute it')
        }
        return problems
    }

    /**
     * @return the type part of a profile code {@code NPR-<TYPE>-<id>}, or {@code null} when the code
     *         has another form
     */
    static String typeCodeOf(String profileCode) {
        if (profileCode == null) {
            return null
        }
        def matcher = (profileCode =~ /^NPR-([A-Z]+)-[0-9A-Fa-f]+$/)
        return matcher.matches() ? matcher.group(1) : null
    }

    /**
     * @return {@code true} when the override restricts, removes or mutes something, or chooses a
     *         delivery or author setting different from the default
     */
    static boolean changesSomething(Map override) {
        if (!NotificationSupport.stringList(override.get('removeStates')).isEmpty()
                || !NotificationSupport.stringList(override.get('removeTransitions')).isEmpty()
                || !NotificationSupport.stringList(override.get('removeFields')).isEmpty()) {
            return true
        }
        if (isFilled(override.get('project'))) {
            return true
        }
        if (Boolean.TRUE == override.get('muted') || 'true' == String.valueOf(override.get('muted'))) {
            return true
        }
        if (override.get('excludeAuthor') != null) {
            return true
        }
        String delivery = NotificationSupport.stringValue(override.get('delivery'))
        return isFilled(delivery) && delivery.trim() != NotificationEffectiveProfile.INHERIT
    }

    /** @return {@code true} when the value is text with something other than white space in it */
    private static boolean isFilled(Object value) {
        String text = NotificationSupport.stringValue(value)
        return text != null && !text.trim().isEmpty()
    }
}

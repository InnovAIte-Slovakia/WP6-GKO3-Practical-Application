// Generated/modified by AI Kilo Code 7.8.40, used model litellm/google/claude-sonnet-5-5
package com.gratex.bl.gko.notification

import groovy.transform.CompileStatic

/**
 * Pure computation of what one user actually gets from a profile once the user's own overrides are
 * applied.
 *
 * <p><b>An override only narrows.</b> It can remove states, transitions and fields from the
 * profile, restrict the user to one project, mute everything, switch the author exclusion and pick
 * the delivery mode. It can never add a trigger and it can never add a recipient: the circle of
 * people who may be notified is decided by the developer written {@code recipients} function, and
 * an override only changes what a member of that circle receives. This is checked by the caller,
 * which applies the override only to users the function returned.</p>
 *
 * <p>Two kinds of override can exist for the same user and profile: a <b>specific</b> one that
 * names the profile and a <b>general</b> one for the whole profile type that leaves the profile
 * empty. The specific one wins; the general one is used only when no specific one exists.</p>
 *
 * <p>An override is bound to the {@code major} version of the profile it was made for. When the
 * profile's major version has moved on, the override is ignored and the user gets the profile as
 * it is. A user who had muted the profile stays muted: {@code muted} is kept even for an outdated
 * override, so a change of the profile never switches notifications on again by surprise.</p>
 *
 * <p>Generated/modified by AI Kilo Code 7.8.40, used model litellm/google/claude-sonnet-5-5</p>
 */
@CompileStatic
final class NotificationEffectiveProfile {

    /** Delivery mode that follows the profile. */
    static final String INHERIT = 'INHERIT'
    static final String IMMEDIATE = 'IMMEDIATE'
    static final String DAILY_DIGEST = 'DAILY_DIGEST'

    /** The result of applying overrides to a profile for one user and one event. */
    static class Result {
        /** the user is muted and receives nothing */
        boolean muted
        /** the user's override restricts the profile to a project that does not match the event */
        boolean outsideProject
        /** the override that was used, or {@code null} when the user has none that applies */
        String overrideCode
        List<String> states = []
        List<String> transitions = []
        List<String> fields = []
        boolean excludeAuthor = true
        String delivery = IMMEDIATE
        /** why an existing override was not used, for example {@code outdated}; {@code null} otherwise */
        String ignoredBecause

        /** @return {@code true} when the user should be notified at all */
        boolean receives() {
            return !muted && !outsideProject
        }
    }

    private NotificationEffectiveProfile() {
    }

    /**
     * @param profile    the profile record
     * @param overrides  every override of this user for the profile's type, both specific and general
     * @param projectCodes project codes of the event's document, see {@link NotificationEvent#projectCodes}
     * @param projectAncestors for each project code of the override, whether the event's document is below it;
     *                         resolved by the caller from {@code projectCodes}, which already contain the whole path
     * @return the effective settings; never {@code null}
     */
    static Result apply(Map profile, Collection<Map> overrides, Collection<String> projectCodes) {
        Result result = new Result()
        result.states = new ArrayList<String>(NotificationSupport.stringList(profile?.get('states')))
        result.transitions = new ArrayList<String>(NotificationSupport.stringList(profile?.get('transitions')))
        result.fields = new ArrayList<String>(NotificationSupport.stringList(profile?.get('fields')))
        result.excludeAuthor = NotificationRecipientFilter.excludeAuthor(profile?.get('excludeAuthor'), null)
        result.delivery = IMMEDIATE

        Map chosen = choose(profile, overrides)
        if (chosen == null) {
            return result
        }
        result.overrideCode = NotificationSupport.stringValue(chosen.get('code'))

        // A muted override stays in force even when its profile version is outdated.
        boolean muted = asBoolean(chosen.get('muted'))
        if (isOutdated(profile, chosen)) {
            result.ignoredBecause = 'outdated'
            result.muted = muted
            result.overrideCode = null
            return result
        }

        result.muted = muted
        result.states.removeAll(NotificationSupport.stringList(chosen.get('removeStates')))
        result.transitions.removeAll(NotificationSupport.stringList(chosen.get('removeTransitions')))
        result.fields.removeAll(NotificationSupport.stringList(chosen.get('removeFields')))
        result.excludeAuthor = NotificationRecipientFilter.excludeAuthor(profile?.get('excludeAuthor'), chosen.get('excludeAuthor'))

        String delivery = NotificationSupport.stringValue(chosen.get('delivery'))
        result.delivery = delivery == null || delivery == INHERIT ? IMMEDIATE : delivery

        String project = NotificationSupport.stringValue(chosen.get('project'))
        if (project != null && !project.trim().isEmpty()) {
            boolean includeSub = asBoolean(chosen.get('includeSubProjects'))
            result.outsideProject = !inProject(project, includeSub, projectCodes)
        }
        return result
    }

    /**
     * Picks the override that applies to the profile: a specific one beats a general one. Overrides
     * of the same kind are ordered by code so the choice is repeatable.
     *
     * @return the override, or {@code null} when none applies
     */
    static Map choose(Map profile, Collection<Map> overrides) {
        if (overrides == null || overrides.isEmpty()) {
            return null
        }
        String profileCode = NotificationSupport.stringValue(profile?.get('code'))
        List<Map> sorted = new ArrayList<Map>(overrides.findAll { Map o -> o != null })
        sorted.sort { Map a, Map b -> String.valueOf(a.get('code')) <=> String.valueOf(b.get('code')) }

        Map specific = sorted.find { Map o -> profileCode != null && profileCode == blankToNull(o.get('profile')) }
        if (specific != null) {
            return specific
        }
        return sorted.find { Map o -> blankToNull(o.get('profile')) == null }
    }

    /**
     * @return {@code true} when the profile's major version differs from the one the override was
     *         made for; an override without a recorded version is treated as current
     */
    static boolean isOutdated(Map profile, Map override) {
        Object made = override?.get('profileMajor')
        if (made == null) {
            return false
        }
        return major(profile) != toInt(made)
    }

    /** @return major version of the profile; 1 when the profile carries none */
    static int major(Map profile) {
        Object version = profile?.get('version')
        if (version instanceof Map) {
            Object major = ((Map) version).get('major')
            if (major != null) {
                return toInt(major)
            }
        }
        return 1
    }

    /**
     * @return {@code true} when the document belongs to the project; with {@code includeSubProjects}
     *         a project anywhere on the path counts, otherwise only the document's own (last) project
     */
    static boolean inProject(String project, boolean includeSubProjects, Collection<String> projectCodes) {
        if (projectCodes == null || projectCodes.isEmpty()) {
            return false
        }
        if (includeSubProjects) {
            return projectCodes.contains(project)
        }
        return projectCodes.last() == project
    }

    /** @return the text, or {@code null} when it is missing or only white space */
    private static String blankToNull(Object value) {
        String text = NotificationSupport.stringValue(value)
        return text == null || text.trim().isEmpty() ? null : text.trim()
    }

    private static int toInt(Object value) {
        if (value instanceof Number) {
            return ((Number) value).intValue()
        }
        try {
            return Integer.parseInt(String.valueOf(value).trim())
        } catch (NumberFormatException ignored) {
            return Integer.MIN_VALUE
        }
    }

    /** @return {@code true} for a Boolean true or the text {@code true}; a missing value is {@code false} */
    static boolean asBooleanValue(Object value) {
        return asBoolean(value)
    }

    private static boolean asBoolean(Object value) {
        if (value instanceof Boolean) {
            return (Boolean) value
        }
        return value != null && Boolean.parseBoolean(String.valueOf(value))
    }
}

// Generated/modified by AI Kilo Code 7.8.40, used model litellm/google/claude-sonnet-5-5
package com.gratex.bl.gko.notification

import groovy.transform.CompileStatic

/**
 * Pure (Spring free) rules for the set of triggers a user may choose from.
 *
 * <p>The administrator defines a profile with the triggers {@code states}, {@code transitions} and
 * {@code fields}. That list is the <b>allowed set</b>. A user may only remove items from it
 * ({@code removeStates}, {@code removeTransitions}, {@code removeFields} of an override) and put
 * them back by removing them from the override again. A user can never add an item that the
 * profile does not allow.</p>
 *
 * <p>This class answers two questions: what the user sees as allowed and whether each item is
 * currently on, and whether an override is a subset of the allowed set (checked on save).</p>
 *
 * <p>Generated/modified by AI Kilo Code 7.8.40, used model litellm/google/claude-sonnet-5-5</p>
 */
@CompileStatic
final class NotificationAllowedSet {

    /** One item of the allowed set as the user interface shows it. */
    static class Item {
        /** kind of trigger: {@code state}, {@code transition} or {@code field} */
        final String kind
        /** code of the item, as the profile and the override store it */
        final String code
        /** whether the item is currently on for the user (not removed by the override) */
        final boolean enabled

        Item(String kind, String code, boolean enabled) {
            this.kind = kind
            this.code = code
            this.enabled = enabled
        }
    }

    static final String STATE = 'state'
    static final String TRANSITION = 'transition'
    static final String FIELD = 'field'

    private NotificationAllowedSet() {
    }

    /**
     * @param profile  the profile, may be {@code null}
     * @param override the override that applies to the profile, may be {@code null}
     * @return every item the profile allows, in profile order (states, transitions, fields), with
     *         whether the user has it on; never {@code null}
     */
    static List<Item> items(Map profile, Map override) {
        List<Item> result = new ArrayList<>()
        if (profile == null) {
            return result
        }
        addAll(result, STATE, NotificationSupport.stringList(profile.get('states')),
                NotificationSupport.stringList(override?.get('removeStates')))
        addAll(result, TRANSITION, NotificationSupport.stringList(profile.get('transitions')),
                NotificationSupport.stringList(override?.get('removeTransitions')))
        addAll(result, FIELD, NotificationSupport.stringList(profile.get('fields')),
                NotificationSupport.stringList(override?.get('removeFields')))
        return result
    }

    /**
     * An override may remove only items the profile allows. Anything else is reported as a problem.
     *
     * <p>A specific override is checked against its one profile. A general override covers every
     * profile of its type, so the allowed set is the union over those profiles: an item that no
     * profile of the type allows cannot be removed.</p>
     *
     * @param profiles the profiles the override applies to: one for a specific override, every profile
     *                 of the type for a general one
     * @param override the override being saved
     * @return human readable problems; empty when the override is a subset of the allowed set
     */
    static List<String> validateSubset(Collection<Map> profiles, Map override) {
        List<String> problems = new ArrayList<>()
        if (override == null) {
            return problems
        }
        Set<String> states = new LinkedHashSet<>()
        Set<String> transitions = new LinkedHashSet<>()
        Set<String> fields = new LinkedHashSet<>()
        for (Map profile : (profiles ?: []) as Collection<Map>) {
            states.addAll(NotificationSupport.stringList(profile?.get('states')))
            transitions.addAll(NotificationSupport.stringList(profile?.get('transitions')))
            fields.addAll(NotificationSupport.stringList(profile?.get('fields')))
        }
        checkSubset(problems, 'state', NotificationSupport.stringList(override.get('removeStates')), states)
        checkSubset(problems, 'transition', NotificationSupport.stringList(override.get('removeTransitions')), transitions)
        checkSubset(problems, 'field', NotificationSupport.stringList(override.get('removeFields')), fields)
        return problems
    }

    private static void addAll(List<Item> result, String kind, List<String> allowed, List<String> removed) {
        for (String code : allowed) {
            result.add(new Item(kind, code, !removed.contains(code)))
        }
    }

    private static void checkSubset(List<String> problems, String kind, List<String> removed, Collection<String> allowed) {
        for (String code : removed) {
            if (!allowed.contains(code)) {
                problems.add("Removed ${kind} '${code}' is not allowed by the profile".toString())
            }
        }
    }
}

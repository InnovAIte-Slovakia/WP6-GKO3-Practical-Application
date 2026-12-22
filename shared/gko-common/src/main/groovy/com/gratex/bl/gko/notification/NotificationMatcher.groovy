// Generated/modified by AI Kilo Code 7.8.40, used model litellm/google/claude-sonnet-5-5
package com.gratex.bl.gko.notification

import groovy.transform.CompileStatic

/**
 * Pure (Spring free) decision whether a notification profile reacts to a transition.
 *
 * <p>A profile has three triggers: {@code states} (target state), {@code transitions}
 * (workflow transition codes) and {@code fields} (names of changed fields). The profile matches
 * when <b>at least one configured trigger</b> matches (logical OR). A profile with <b>no trigger
 * configured matches nothing</b>: an empty list is never a wildcard. A disabled profile never
 * matches.</p>
 *
 * <p>This class decides only the cheap, data driven part. The developer functions
 * {@code verify}, {@code condition} and {@code recipients} are applied by the caller afterwards
 * and only for profiles that matched here.</p>
 *
 * <p>Generated/modified by AI Kilo Code 7.8.40, used model litellm/google/claude-sonnet-5-5</p>
 */
@CompileStatic
final class NotificationMatcher {

    private NotificationMatcher() {
    }

    /**
     * Facts about one transition the matcher needs. Deliberately minimal so the matcher stays
     * independent of how the collector stores attempts.
     */
    static class Facts {
        /** target state of the transition, {@code null} when the transition was rejected */
        String targetState
        /** transition code in the form {@code <workflowId>-<sourceState>-<action>} */
        String transition
        /** names of the fields that changed during the transition, as the diff reports them (no class type) */
        Collection<String> changedFields = []
        /**
         * class type of the document. A profile stores a field as {@code <classType>.<field>}, the code
         * the field dropdown offers, while the diff reports the bare field name. When the class type is
         * known the matcher compares the code; without it only a bare name in the profile can match.
         */
        String classType
    }

    /**
     * Outcome of a match with the reasons, so a later dry-run can explain a decision.
     */
    static class MatchResult {
        final boolean matched
        /** which triggers matched, e.g. {@code state:testing}; empty when nothing matched */
        final List<String> reasons

        MatchResult(boolean matched, List<String> reasons) {
            this.matched = matched
            this.reasons = Collections.unmodifiableList(new ArrayList<String>(reasons))
        }
    }

    /**
     * @param profile profile record, may be {@code null}
     * @param facts   facts about the transition, may be {@code null}
     * @return the match result; never {@code null}
     */
    static MatchResult match(Map profile, Facts facts) {
        if (profile == null || facts == null) {
            return new MatchResult(false, [])
        }
        if (isDisabled(profile)) {
            return new MatchResult(false, [])
        }

        List<String> states = NotificationSupport.stringList(profile.get('states'))
        List<String> transitions = NotificationSupport.stringList(profile.get('transitions'))
        List<String> fields = NotificationSupport.stringList(profile.get('fields'))

        List<String> reasons = new ArrayList<>()

        if (facts.targetState != null && states.contains(facts.targetState)) {
            reasons.add('state:' + facts.targetState)
        }
        if (facts.transition != null && transitions.contains(facts.transition)) {
            reasons.add('transition:' + facts.transition)
        }
        if (facts.changedFields != null) {
            for (String field : facts.changedFields) {
                if (field == null) {
                    continue
                }
                if (fields.contains(fieldCode(facts.classType, field)) || fields.contains(field)) {
                    reasons.add('field:' + field)
                }
            }
        }

        return new MatchResult(!reasons.isEmpty(), reasons)
    }

    /**
     * @return the code of a field as the field dropdown and the profile store it,
     *         {@code <classType>.<field>}; the bare name when the class type is unknown
     */
    static String fieldCode(String classType, String field) {
        return classType == null ? field : classType + '.' + field
    }

    /**
     * @return {@code true} when the profile is switched off; a missing flag means enabled
     */
    static boolean isDisabled(Map profile) {
        Object value = profile?.get('disabled')
        if (value == null) {
            return false
        }
        if (value instanceof Boolean) {
            return (Boolean) value
        }
        return Boolean.parseBoolean(String.valueOf(value))
    }
}

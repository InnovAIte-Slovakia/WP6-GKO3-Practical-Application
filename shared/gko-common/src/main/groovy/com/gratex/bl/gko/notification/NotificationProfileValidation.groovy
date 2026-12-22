// Generated/modified by AI Kilo Code 7.8.40, used model litellm/google/claude-sonnet-5-5
package com.gratex.bl.gko.notification

import groovy.transform.CompileStatic

/**
 * Pure validation of a notification profile against the document types it is for.
 *
 * <p>The dropdowns of the profile form offer only the values of the right document type, but a
 * request can carry anything, so the server checks it again when the profile is saved:</p>
 * <ul>
 *   <li>a {@code transitions} entry must be a known transition and belong to one of the class types
 *   of the profile type,</li>
 *   <li>a {@code fields} entry must be the code of an editable field of one of those class types,</li>
 *   <li>a profile must have at least one trigger, otherwise it would react to nothing; this is
 *   reported as an error because an empty profile is almost certainly a mistake.</li>
 * </ul>
 *
 * <p>States are checked by the framework itself through the reference to the states code table,
 * and a state is shared between document types, so no class type check is made for them.</p>
 *
 * <p>Generated/modified by AI Kilo Code 7.8.40, used model litellm/google/claude-sonnet-5-5</p>
 */
@CompileStatic
final class NotificationProfileValidation {

    private NotificationProfileValidation() {
    }

    /**
     * @param profile             the profile being saved
     * @param classTypes          class types of the profile type
     * @param knownTransitions    transition code to its class type, from the transitions code table
     * @param knownFields         field code to its class type, from the fields code table
     * @return human readable problems; empty when the profile is valid
     */
    static List<String> validate(Map profile, Collection<String> classTypes,
                                 Map<String, String> knownTransitions, Map<String, String> knownFields) {
        List<String> problems = new ArrayList<>()
        if (profile == null) {
            problems.add('Profile is missing')
            return problems
        }

        List<String> states = NotificationSupport.stringList(profile.get('states'))
        List<String> transitions = NotificationSupport.stringList(profile.get('transitions'))
        List<String> fields = NotificationSupport.stringList(profile.get('fields'))

        if (states.isEmpty() && transitions.isEmpty() && fields.isEmpty()) {
            problems.add('The profile has no trigger: set at least one of states, transitions or fields')
        }

        for (String transition : transitions) {
            String owner = knownTransitions.get(transition)
            if (owner == null) {
                problems.add("Unknown transition '${transition}'".toString())
            } else if (!classTypes.contains(owner)) {
                problems.add("Transition '${transition}' belongs to ${owner}, this profile is for ${classTypes}".toString())
            }
        }

        for (String field : fields) {
            String owner = knownFields.get(field)
            if (owner == null) {
                problems.add("Unknown field '${field}'".toString())
            } else if (!classTypes.contains(owner)) {
                problems.add("Field '${field}' belongs to ${owner}, this profile is for ${classTypes}".toString())
            }
        }
        return problems
    }
}

// Generated/modified by AI Kilo Code 7.8.40, used model litellm/google/claude-sonnet-5-5
package com.gratex.bl.gko.notification

import groovy.transform.CompileStatic

/**
 * Pure (Spring free) choice of the roles a task notification goes to.
 *
 * <p>A task profile may restrict its recipients to some project roles with {@code recipientRoles}.
 * The same restriction applies to the users assigned directly to the task: the task has one field per
 * role ({@code approver}, {@code tester}, {@code solver}, {@code analyst}), and an assigned user is
 * notified only when the field of a chosen role holds them. A profile for the role {@code tester}
 * therefore does not notify the solver of the task.</p>
 *
 * <p>An empty {@code recipientRoles} keeps the behaviour profiles had before the field existed: every
 * role in {@code defaultRoles} and every assignee.</p>
 *
 * <p>The role flags are the ones of a project member, see {@code UserProjectSecurity.ROLES}. Only the
 * roles a task can have are accepted ({@code allowedRoles}); an unknown value is refused on save.</p>
 *
 * <p>Generated/modified by AI Kilo Code 7.8.40, used model litellm/google/claude-sonnet-5-5</p>
 */
@CompileStatic
final class TaskRecipientSelection {

    /** Name of the profile field that holds the chosen roles. */
    static final String RECIPIENT_ROLES = 'recipientRoles'

    private TaskRecipientSelection() {
    }

    /**
     * @param profile      the profile record, may be {@code null}
     * @param defaultRoles roles used when the profile chose none
     * @return the project roles whose members are notified; never {@code null}
     */
    static List<String> projectRoles(Map profile, Collection<String> defaultRoles) {
        List<String> chosen = NotificationSupport.stringList(profile?.get(RECIPIENT_ROLES))
        return chosen.isEmpty() ? new ArrayList<String>(defaultRoles) : chosen
    }

    /**
     * @param profile        the profile record, may be {@code null}
     * @param assigneeFields task fields that hold an assigned user, one per role
     * @return the task fields whose user is notified; every field when the profile chose no role
     */
    static List<String> assigneeFields(Map profile, Collection<String> assigneeFields) {
        List<String> chosen = NotificationSupport.stringList(profile?.get(RECIPIENT_ROLES))
        if (chosen.isEmpty()) {
            return new ArrayList<String>(assigneeFields)
        }
        return assigneeFields.findAll { String field -> chosen.contains(field) } as List<String>
    }

    /**
     * @return problems with the chosen roles: a value that is not one of {@code allowedRoles}; empty when valid
     */
    static List<String> validate(Map profile, Collection<String> allowedRoles) {
        List<String> problems = new ArrayList<>()
        for (String role : NotificationSupport.stringList(profile?.get(RECIPIENT_ROLES))) {
            if (!allowedRoles.contains(role)) {
                problems.add("Recipient role '${role}' is not valid for this profile, allowed: ${allowedRoles}".toString())
            }
        }
        return problems
    }
}

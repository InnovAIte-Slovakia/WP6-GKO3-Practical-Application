// Generated/modified by AI Kilo Code 7.8.40, used model litellm/google/claude-sonnet-5-5
package com.gratex.bl.gko.notification

import groovy.transform.CompileStatic

/**
 * Pure selection of recipients from project member rows; the part of
 * {@link ProjectMembersRecipients} that needs no repository and so is tested directly.
 *
 * <p>Generated/modified by AI Kilo Code 7.8.40, used model litellm/google/claude-sonnet-5-5</p>
 */
@CompileStatic
final class ProjectMembersRecipientsSupport {

    private ProjectMembersRecipientsSupport() {
    }

    /**
     * @param members project member rows, each with {@code user} and boolean role flags
     * @param roles   role flags to accept; a member counts when at least one of them is {@code true}
     * @return the member users without duplicates, in order of first appearance; never {@code null}
     */
    static List<String> usersWithRole(Collection<? extends Map> members, Collection<String> roles) {
        LinkedHashSet<String> users = new LinkedHashSet<>()
        if (members == null || roles == null) {
            return new ArrayList<String>()
        }
        for (Map member : members) {
            if (member == null) {
                continue
            }
            String user = NotificationSupport.stringValue(member.get('user'))
            if (user == null) {
                continue
            }
            for (String role : roles) {
                if (Boolean.TRUE.equals(member.get(role))) {
                    users.add(user)
                    break
                }
            }
        }
        return new ArrayList<String>(users)
    }
}

// Generated/modified by AI Kilo Code 7.8.40, used model litellm/google/claude-sonnet-5-5
package com.gratex.bl.gko.notification

import com.gratex.bl.gko.security.UserProjectSecurity
import com.gratex.bl.interfaces.persistence.EntityRepository
import com.gratex.bl.object.MapExt
import com.mongodb.client.model.Filters
import groovy.transform.CompileStatic

/**
 * Helper for profile functions that notify the members of the projects a document belongs to.
 *
 * <p>The members come from the {@code projectMember} repository. A member counts when at least one
 * of the requested role flags ({@code admin}, {@code approver}, {@code tester}, {@code solver},
 * {@code analyst}, ...) is set. The project codes come from {@link NotificationEvent#projectCodes}
 * and already contain the whole path, because project membership is inherited downwards.</p>
 *
 * <p><b>The repository is always read with {@code securityFilter(false)}.</b> Without it the
 * repository returns only the members of the projects of the <i>current user</i>, which is the
 * author of the change, or nobody when the code runs in a thread without a user. Either way the
 * list of recipients would be silently incomplete.</p>
 *
 * <p>Within one trait instance the result of a lookup is remembered for the duration of
 * {@link #rememberFor}, so a bulk change of many documents in one project does not repeat the same
 * query for each of them.</p>
 *
 * <p>Generated/modified by AI Kilo Code 7.8.40, used model litellm/google/claude-sonnet-5-5</p>
 */
@CompileStatic
trait ProjectMembersRecipients {

    /** The {@code projectMember} repository; supplied by the model that mixes this trait in. */
    abstract EntityRepository getProjectMemberRepository()

    private final Map<String, Remembered> lookups = Collections.synchronizedMap(new HashMap<String, Remembered>())

    private static final class Remembered {
        final List<String> users
        final long at

        Remembered(List<String> users, long at) {
            this.users = users
            this.at = at
        }
    }

    /**
     * How long a lookup is remembered. Short on purpose: it exists to absorb the burst of a bulk
     * change, not to cache membership, which must reflect changes within seconds.
     */
    long rememberFor() {
        return 5_000L
    }

    /**
     * @param projectCodes project codes of the document, usually {@link NotificationEvent#projectCodes}
     * @param roles        role flags to accept, see {@code UserProjectSecurity.ROLES}; empty means every role
     * @return codes of the member users, without duplicates, in a stable order; never {@code null}
     */
    List<String> projectMembers(Collection<String> projectCodes, Collection<String> roles) {
        if (projectCodes == null || projectCodes.isEmpty()) {
            return new ArrayList<String>()
        }
        List<String> wanted = roles == null || roles.isEmpty() ? UserProjectSecurity.ROLES : new ArrayList<String>(roles)
        String key = new TreeSet<String>(projectCodes).toString() + '|' + new TreeSet<String>(wanted).toString()

        Remembered known = lookups.get(key)
        long now = System.currentTimeMillis()
        if (known != null && now - known.at < rememberFor()) {
            return new ArrayList<String>(known.users)
        }

        List<MapExt> members = projectMemberRepository
                .find(Filters.in('project', projectCodes))
                .securityFilter(false)
                .cache(false)
                .toArray()
        List<String> users = ProjectMembersRecipientsSupport.usersWithRole(members, wanted)
        lookups.put(key, new Remembered(users, now))
        return new ArrayList<String>(users)
    }
}

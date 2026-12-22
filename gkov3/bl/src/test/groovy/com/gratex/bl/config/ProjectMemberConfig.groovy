// Generated/modified by AI Kilo Code 7.4.22-gratex-016, used model deepseek-v4.1-flash
// Modified by AI Kilo Code 7.4.22-gratex-016, used model deepseek-v4.1-flash: configure the supervisor role on every project for a FIN division user
// Modified by AI Kilo Code 7.4.22-gratex-016, used model gti-litellm/deepseek-v4.1-flash: the supervisor user is resolved from the SlaAppUserInfo WS (no constant login)
// Modified by AI Kilo Code 7.4.22-gratex-016, used model gti-litellm/deepseek-v4.1-flash: the supervisor member uses the predefined SLA user code customer1
package com.gratex.bl.config

import groovy.transform.CompileStatic

/**
 * Realistic project configuration shared by the PM construction tests.
 *
 * Every project gets one project role per distinct role name and one project member per
 * entry of {@link #MEMBERS_BY_ROLE}. Solver, tester and analyst have two members each.
 * All members are SD-department users (login starts with {@code sd.}) except the Sales
 * User from the SLS department (login starts with {@code sls.}). The supervisor member is
 * the predefined SLA user {@code customer1}.
 *
 * The list is intentionally explicit: it is the single place where the members per role
 * are defined, so the configured project team is visible at a glance.
 *
 * Generated/modified by AI Kilo Code 7.4.22-gratex-016, used model deepseek-v4.1-flash
 */
@CompileStatic
class ProjectMemberConfig {

    /** One project role together with the user that becomes its project member. */
    static final class RoleMember {

        /** Human-readable project role name, also used as the project role entity name. */
        final String roleName

        /** Boolean property on the project member entity that enables this role. */
        final String flag

        /**
         * Test user login. SD roles use {@code sd.*} and the sales role uses {@code sls.*}.
         * A {@code null} login marks the supervisor member, whose user is the predefined
         * SLA user code {@code customer1}.
         */
        final String login

        /** True when the role and its member belong only to SLA projects. */
        final boolean slaOnly

        RoleMember(String roleName, String flag, String login, boolean slaOnly = false) {
            this.roleName = roleName
            this.flag = flag
            this.login = login
            this.slaOnly = slaOnly
        }

        /**
         * True when the member is the SLA supervisor, whose user is the predefined SLA user
         * code {@code customer1} instead of a gko login.
         */
        boolean isResolvedFromSlaUser() {
            return login == null
        }

    }

    /**
     * The project team configuration.
     *
     * <pre>
     * Role        Flag        Member
     * Admin       admin       sd.director
     * Analyst     analyst     sd.head
     * Analyst     analyst     sd.sadghead
     * Approver    approver    sd.teamleader
     * Solver      solver      sd.sdghead
     * Solver      solver      sd.sadgmember
     * Tester      tester      sd.sdgmember
     * Tester      tester      sd.sqagmember
     * Supervisor  supervisor  customer1 (predefined SLA user)
     * Sales User  salesUser   sls.spspmember   (SLA projects only)
     * </pre>
     *
     * Solver, tester and analyst intentionally have two members each so that more complex
     * scenario tests can exercise role resolution with multiple candidates. The supervisor
     * role uses the predefined SLA user {@code customer1}; any project can carry SLA items,
     * so the supervisor is configured on every project.
     */
    static final List<RoleMember> MEMBERS_BY_ROLE = [
            new RoleMember('Admin', 'admin', 'sd.director'),
            new RoleMember('Analyst', 'analyst', 'sd.head'),
            new RoleMember('Analyst', 'analyst', 'sd.sadghead'),
            new RoleMember('Approver', 'approver', 'sd.teamleader'),
            new RoleMember('Solver', 'solver', 'sd.sdghead'),
            new RoleMember('Solver', 'solver', 'sd.sadgmember'),
            new RoleMember('Tester', 'tester', 'sd.sdgmember'),
            new RoleMember('Tester', 'tester', 'sd.sqagmember'),
            new RoleMember('Supervisor', 'supervisor', null),
            new RoleMember('Sales User', 'salesUser', 'sls.spspmember', true),
    ]

    /**
     * Returns the role/member configuration that applies to a project.
     *
     * @param slaProject true for SLA projects; they additionally get the Sales User role
     * @return configured roles and their members, excluding SLA-only entries for non-SLA projects
     */
    static List<RoleMember> membersFor(boolean slaProject) {
        return MEMBERS_BY_ROLE.findAll { RoleMember roleMember ->
            slaProject || !roleMember.slaOnly
        } as List<RoleMember>
    }

    /**
     * Returns the distinct project roles that apply to a project. A role that has multiple
     * members (solver, tester, analyst) is still created only once per project.
     */
    static List<RoleMember> rolesFor(boolean slaProject) {
        Map<String, RoleMember> distinct = new LinkedHashMap<String, RoleMember>()
        membersFor(slaProject).each { RoleMember roleMember ->
            if (!distinct.containsKey(roleMember.roleName)) {
                distinct.put(roleMember.roleName, roleMember)
            }
        }
        return new ArrayList<RoleMember>(distinct.values())
    }

    /**
     * Returns every constant login referenced by the configuration (used to resolve user
     * codes once). Members resolved from the SlaAppUserInfo web service have no login and
     * are excluded.
     */
    static List<String> allLogins() {
        return MEMBERS_BY_ROLE.findAll { RoleMember roleMember -> !roleMember.isResolvedFromSlaUser() }
                .collect { RoleMember roleMember -> roleMember.login } as List<String>
    }

}

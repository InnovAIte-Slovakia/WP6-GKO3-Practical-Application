// Generated/modified by AI Kilo Code 7.4.22-gratex-016, used model gti-litellm/deepseek-v4-flash: fix getApprovers ABS branch (by-id endpoint returns a single object -> MismatchedInputException on List deserialization; read approvers via getEntityMap and return the codes as maps, propagate closure result)
package com.gratex.bl.common

import com.gratex.bl.test.TestContext
import com.gratex.bl.test.TestHttp

class RequestTestBase extends TestBase {

    /**
     * Returns the requester for a given request entity.
     *
     * This method extracts the requester from the entity's requester field
     * and returns the user information.
     *
     * @param entity the request entity to get requester for
     * @return the requester map or null if not found
     */
    static Map getRequester(Map entity) {
        if (!entity) return null

        Object requesterValue = entity['requester']
        if (!requesterValue) return null

        String requesterCode = resolveUserCode(requesterValue)
        if (!requesterCode) return null

        // Fetch user info, restricted to users defined in EnvironmentConfig
        List<String> configuredCodes = testUsers()
        List<Map> users = TestContext.withUserAndApp(
                TestContext.getRandomUserInRole('SS_PMO'), 'gko', () -> {
            TestHttp.getRql("/security/user/", "eq(code,${requesterCode})&in(code,(${configuredCodes.join(",")}))")
        })

        return users ? users[0] : null
    }

    /**
     * Returns all approvers for a given request entity.
     *
     * This method extracts the approvers from the entity's approvers field
     * and returns all approver user information.
     *
     * @param entity the request entity to get approvers for
     * @return list of approver maps
     */
    static List<Map> getApprovers(Map entity) {
        if (!entity) return []

        String requestType = entity.code.split('-')[0]
        Map department = (Map)entity.department
        Map division = (Map)entity.division
        // Fetch user info for all approvers
        List<Map> approvers = TestContext.withUserAndApp(
            TestContext.getRandomUserInRole('SS_PMO'), 'gko', () -> {

                    if (!department?.code) return []
                    // by-id endpoint returns a single department object (never a list)
                    Map departmentEntity = TestHttp.getEntityMap("/doc/department/${department.code}")
                    Object approversValue = departmentEntity?.approvers
                    if (!(approversValue instanceof Collection)) return []
                    return ((Collection) approversValue).findAll { it != null }.collect { Object approver ->
                        approver instanceof Map ? [code: ((Map) approver).code] : [code: approver.toString()]
                    }

        })

        if (!approvers) return []

        // Keep only approvers whose login is defined in EnvironmentConfig
        Set<String> configuredCodes = new HashSet<>(testUsers())
        return approvers.findAll { Map approver ->
            configuredCodes.contains(approver['code'] as String)
        }
    }

    /**
     * Returns all approvedBy users for a given request entity.
     *
     * This method extracts the approvedBy field from the entity
     * and returns all user information who have approved the request.
     *
     * @param entity the request entity to get approved by users for
     * @return list of approved by user maps
     */
    static List<Map> getApprovedBy(Map entity) {
        if (!entity) return []

        Object approvedByValue = entity['approvedBy']
        if (!approvedByValue) return []

        List<String> approvedByCodes = []
        collectUserCodes(approvedByValue, approvedByCodes)

        // Keep only users whose login is defined in EnvironmentConfig
        Set<String> configuredCodes = new HashSet<>(testUsers())
        approvedByCodes = approvedByCodes.findAll { String code -> configuredCodes.contains(code) }

        if (!approvedByCodes) return []

        // Fetch user info for all approved by users
        List<Map> approvedBy = TestContext.withUserAndApp(
                TestContext.getRandomUserInRole('SS_PMO'), 'gko', () -> {
            TestHttp.getRql("/security/user/", "in(code,(${approvedByCodes.join(',')}))")
        })

        return approvedBy
    }

    /**
     * Returns users that have the specified roles for a given request entity.
     *
     * This method handles both entity-specific roles (prefixed with @) and
     * global application roles. For request entities, supported roles are:
     * - @requester - the person who created the request
     * - @approver - people who can approve the request
     *
     * @param entity the request entity to get role users for
     * @param roles list of role names (e.g., ['@requester', '@approver', 'SS_PMO'])
     * @return list of user logins that have the specified roles
     */
    @Override
    List<String> entityRolesUsers(Map entity, List<String> roles) {
        // Codes collected from entity fields (need conversion to logins)
        Set<String> collectedCodes = new LinkedHashSet<>()
        // Logins collected directly from getUsersInRole (already logins)
        Set<String> collectedLogins = new LinkedHashSet<>()

        for (String role : roles) {
            if (role.startsWith('@') && entity) {
                String fieldName = role.substring(1)

                if (fieldName == 'requester') {
                    Map requester = getRequester(entity)
                    if (requester) {
                        String memberCode = resolveUserCode(requester['code'])
                        if (memberCode) collectedCodes.add(memberCode)
                    }
                } else if (fieldName == 'approver') {
                    List<Map> approvers = getApprovers(entity)
                    approvers.each { Map approver ->
                        String memberCode = resolveUserCode(approver['code'])
                        if (memberCode) collectedCodes.add(memberCode)
                    }
                } else {
                    // Direct entity field — value may be a code String, a user Map, or a List thereof
                    Object fieldValue = entity[fieldName]
                    if (fieldValue != null) {
                        collectUserCodes(fieldValue, collectedCodes)
                    }
                }
            } else {
                // Global application role (e.g. SS_PMO) — use parent implementation
                List<String> logins = super.entityRolesUsers(entity, [role])
                collectedLogins.addAll(logins)
            }
        }

        // Convert collected codes to logins and merge with directly collected logins
        if (!collectedCodes.isEmpty()) {
            List<String> convertedLogins = TestContext.withUserAndApp(
                    TestContext.getRandomUserInRole('SS_PMO'), 'gko', () -> {
                TestContext.getUserLoginsFromCodes(new ArrayList<>(collectedCodes))
            })
            collectedLogins.addAll(convertedLogins)
        }

        return TestContext.configuredUserLogins(collectedLogins)
    }
}

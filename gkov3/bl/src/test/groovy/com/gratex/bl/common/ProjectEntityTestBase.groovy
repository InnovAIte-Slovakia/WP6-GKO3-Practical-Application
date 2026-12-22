package com.gratex.bl.common
import com.gratex.bl.test.TestContext
import com.gratex.bl.test.TestHttp
import com.gratex.bl.test.TestSnapshot

// Generated/modified by AI Kilo Code 7.4.22-gratex-016, used model gti-litellm/deepseek-v4-flash
// Modified by AI Kilo Code 7.4.22-gratex-016, used model gti-litellm/deepseek-v4-flash: dropped seedRoutingCompanies/seedSlaUsers
// (the InitDump snapshot carries the application data - companies and enums; the SLA users are export-ignored and stay in the database)
// Modified by AI Kilo Code 7.4.22-gratex-016, used model gti-litellm/deepseek-v4-flash: removed seedProjectItemProjects - since 1304b732
// ProjectItemInterface.calculatePath resolves parentItem through projectRepository first, the ghost PRJ rows are no longer needed

class ProjectEntityTestBase extends TestBase {
    /**
     * Returns the parent projects for a given entity map.
     *
     * This method extracts project codes from the entity's path field (entries with classType='PRJ')
     * and fetches the corresponding project entities. If the entity itself is a project
     * (determined by classType field), it is also included in the result.
     *
     * @param entity the entity map (e.g. a task, bug, issue, …) to get parent projects for
     * @return list of parent project maps
     */
    static List<Map> getParentProjects(Map entity) {
        List<Map> result = []

        // Extract project codes from path
        List path = entity['path'] as List
        Collection<String> projectCodes = []
        if (path) {
            projectCodes = path.findResults { item ->
                if (item instanceof Map) {
                    String classType = item['classType'] as String
                    if (classType == 'PRJ') {
                        return item['parentId'] as String
                    }
                }
                return null
            }.findAll { it != null }
        }

        // Fetch projects if we have codes
        if (projectCodes) {
            List<Map> projects = TestContext.withUserAndApp(
                    TestContext.getRandomUserInRole('SS_PMO'), 'gko', () -> {
                TestHttp.getRql("/pm/project/", "in(code,(${projectCodes.join(',')}))")
            })
            result.addAll(projects)
        }

        // If the entity itself is a project, add it
        String classType = entity['code'] as String
        if (classType.contains('PRJ')) {
            result.add(entity)
        }

        return result
    }

    /**
     * Returns all project members for all parent projects of the given entity.
     *
     * This method finds all parent projects for the given entity and returns
     * all project members from all those projects.
     *
     * @param entity the entity map to get project members for
     * @return list of all project members from all parent projects
     */
    static List<Map> getProjectMembers(Map entity) {
        List<Map> projects = getParentProjects(entity)
        if (!projects) {
            return []
        }

        List<Map> allMembers = []
        Set<String> configuredCodes = new HashSet<>(testUsers())

        for (Map project in projects) {
            String projectCode = project['code'] as String
            List<Map> members = TestContext.withUserAndApp(
                    TestContext.getRandomUserInRole('SS_PMO'), 'gko', () -> {
                TestHttp.getRql("/pm/project-member/", "eq(project,${projectCode})")
            })
            allMembers.addAll(members)
        }

        // Keep only members whose login is defined in EnvironmentConfig
        return allMembers.findAll { Map member ->
            String code = resolveUserCode(member['user'])
            code != null && configuredCodes.contains(code)
        }
    }

    /**
     * Returns all admin project members for all parent projects of the given entity.
     *
     * This method finds all parent projects for the given entity and returns
     * all admin project members from all those projects.
     *
     * @param entity the entity map to get project admins for
     * @return list of all admin project members from all parent projects
     */
    static List<Map> getProjectAdmins(Map entity) {
        List<Map> projects = getParentProjects(entity)
        if (!projects) {
            return []
        }

        List<Map> allAdmins = []
        Set<String> configuredCodes = new HashSet<>(testUsers())

        for (Map project in projects) {
            String projectCode = project['code'] as String
            List<Map> members = TestContext.withUserAndApp(
                    TestContext.getRandomUserInRole('SS_PMO'), 'gko', () -> {
                TestHttp.getRql("/pm/project-member/", "eq(project,${projectCode})")
            })
            def admins = members.findAll { it['admin'] == true }
            allAdmins.addAll(admins)
        }

        // Keep only admins whose login is defined in EnvironmentConfig
        return allAdmins.findAll { Map member ->
            String code = resolveUserCode(member['user'])
            code != null && configuredCodes.contains(code)
        }
    }

    @Override
    List<String> entityRolesUsers(Map entity, List<String> roles) {
        // Codes collected from entity fields / project-member (need conversion to logins)
        Set<String> collectedCodes = new LinkedHashSet<>()
        // Logins collected directly from getUsersInRole (already logins)
        Set<String> collectedLogins = new LinkedHashSet<>()

        for (String role : roles) {
            if (role.startsWith('@') && entity) {
                String fieldName = role.substring(1)

                if (fieldName == 'projectMember') {
                    List<Map> members = getProjectMembers(entity)
                    members.each { Map member ->
                        String memberCode = resolveUserCode(member['user'])
                        if (memberCode) collectedCodes.add(memberCode)
                    }
                } else if (fieldName == 'projectAdmin'){
                    List<Map> admins = getProjectAdmins(entity)
                    admins.each { Map member ->
                        String memberCode = resolveUserCode(member['user'])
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

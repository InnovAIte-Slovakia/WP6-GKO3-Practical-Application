// Modified by AI Kilo Code 7.4.22-gratex-016, used model deepseek-v4.1-flash: @BeforeAll setup wrapped in TestContext.withUserAndApp (base test init kept outside)
// Generated/modified by AI Kilo Code 7.4.22-gratex-016, used model gti-litellm/deepseek-v4-flash
// Modified by AI Kilo Code 7.4.22-gratex-016, used model gti-litellm/deepseek-v4-flash: construction tests grouped into baseUrl-prefix subpackages (iso/pm/brq/common)
// Modified by AI Kilo Code 7.4.22-gratex-016, used model deepseek-v4.1-flash: configure a realistic project team from ProjectMemberConfig — SD users for every project role and an SLS user for the SLA-only sales role
// Modified by AI Kilo Code 7.4.22-gratex-016, used model deepseek-v4.1-flash: drop the name property (excluded from the project member model); the member user is the identifying field
// Modified by AI Kilo Code 7.4.22-gratex-016, used model gti-litellm/deepseek-v4.1-flash: loads the SlaAppUserInfo dump and resolves the supervisor member from the SLA user WS for the project's customer company
// Modified by AI Kilo Code 7.4.22-gratex-016, used model gti-litellm/deepseek-v4.1-flash: the SlaAppUserInfo construction test was removed from the suite, so this test now loads the ProjectRole dump directly and resolves the supervisor from the SLA user WS at runtime
// Modified by AI Kilo Code 7.4.22-gratex-016, used model gti-litellm/deepseek-v4.1-flash: the supervisor member uses the predefined SLA user code customer1 instead of resolving it per company
package com.gratex.bl.ai.construction.pm.project

import com.gratex.bl.common.ProjectEntityTestBase
import com.gratex.bl.config.ProjectMemberConfig
import com.gratex.bl.config.ProjectMemberConfig.RoleMember
import com.gratex.bl.test.TestContext
import com.gratex.bl.test.TestHttp
import com.gratex.bl.test.TestSnapshot
import groovy.transform.CompileStatic
import io.restassured.response.Response
import org.junit.jupiter.api.AfterAll
import org.junit.jupiter.api.BeforeAll
import org.junit.jupiter.api.Test

import java.util.concurrent.atomic.AtomicInteger
import org.slf4j.Logger
import org.slf4j.LoggerFactory

/**
 * Construction test for ProjectMember.
 *
 * Builds a realistic project team on every project: one member per project role from the
 * shared {@link ProjectMemberConfig} configuration. The configured project roles are created
 * by {@link ProjectRoleConstructionTest}; this test only assigns the members.
 *
 * All SD roles are covered by SD-department users (logins starting with {@code sd.}).
 * SLA projects additionally receive the Sales User member from the SLS department
 * (login starting with {@code sls.}). The supervisor member is the predefined SLA user
 * {@code customer1}.
 */
@CompileStatic
class ProjectMemberConstructionTest {

    private static final ProjectEntityTestBase PROJECT_ENTITY_BASE_TEST = new ProjectEntityTestBase()

    private static final String ENTITY_URL = '/pm/project-member/'
    private static final String PROJECT_URL = '/pm/project/'
    private static final String ROLE_URL = '/pm/project-role/'
    private static final String USER_URL = '/security/user/'

    private static final String APP_GKO = 'gko'
    private static final String ROLE_SS_PMO = 'SS_PMO'

    /** Predefined SlaAppUserInfo code used for the supervisor project member. */
    private static final String SUPERVISOR_USER_CODE = 'customer1'

    private static final Logger LOG = LoggerFactory.getLogger(ProjectMemberConstructionTest)

    @BeforeAll
    static void snapshotLoad() {
        PROJECT_ENTITY_BASE_TEST.init()
        TestContext.withUserAndApp(TestContext.getRandomUserInRole(ROLE_SS_PMO), APP_GKO, () -> {
            // The project roles (and the projects/companies they depend on) come from the
            // previous suite step. The supervisor member uses the predefined SLA user code
            // customer1, so no SlaAppUserInfo construction dump is loaded.
            File snapshotRoot = PROJECT_ENTITY_BASE_TEST.getSnapshotRoot(ProjectRoleConstructionTest)
            File sqlFile = new File(snapshotRoot, 'projectRoleConstructionDump.sql')
            TestSnapshot.reloadTables(sqlFile)

            TestHttp.post('/cache/release', null, [:])
        })
    }

    @AfterAll
    static void snapshotSave() {
        if (!PROJECT_ENTITY_BASE_TEST.allTestRun()) {
            return
        }
        TestContext.withUserAndApp(TestContext.getRandomUserInRole(ROLE_SS_PMO), APP_GKO, () -> {
            File snapshotRoot = PROJECT_ENTITY_BASE_TEST.getSnapshotRoot(ProjectMemberConstructionTest)
            TestSnapshot.exportSql(new File(snapshotRoot, 'projectMemberConstructionDump.sql'))
            TestSnapshot.exportJson(new File(snapshotRoot, 'projectMemberConstructionDump.json'))
        })
    }

    @Test
    void generateEntities() {
        List<Map<String, Object>> projects = fetchEntities(PROJECT_URL)
        Map<String, String> userCodeByLogin = resolveUserCodes(ProjectMemberConfig.allLogins())

        AtomicInteger entityCounter = new AtomicInteger(0)

        projects.each { Map<String, Object> project ->
            String projectCode = project.code as String
            boolean slaProject = project.slaProject == true

            Map<String, String> roleCodeByName = fetchRoleCodeByName(projectCode)

            ProjectMemberConfig.membersFor(slaProject).each { RoleMember roleMember ->
                int currentCount = entityCounter.incrementAndGet()

                String userCode
                if (roleMember.isResolvedFromSlaUser()) {
                    // The supervisor member is the predefined SlaAppUserInfo customer1.
                    userCode = SUPERVISOR_USER_CODE
                } else {
                    userCode = userCodeByLogin.get(roleMember.login)
                    if (!userCode) {
                        throw new IllegalStateException(
                                "Configured project member login '${roleMember.login}' was not found in ${USER_URL}")
                    }
                }

                String roleCode = roleCodeByName.get(roleMember.roleName)
                if (!roleCode) {
                    throw new IllegalStateException(
                            "Project role '${roleMember.roleName}' was not created for project '${projectCode}'")
                }

                String user = TestContext.randomUser(
                        PROJECT_ENTITY_BASE_TEST.entityRolesUsers(null, [ROLE_SS_PMO]))

                Map<String, Object> body = entityBody(projectCode, roleCode, userCode, roleMember.flag)

                TestContext.withUserAndApp(user, APP_GKO, () -> {
                    TestHttp.get(ENTITY_URL + 'create-info?project=' + body.project)
                    Response entity = TestHttp.createEntity(ENTITY_URL, body)
                    String entityId = TestHttp.id(entity)
                    TestHttp.getEntityMap("${ENTITY_URL}${entityId}")
                })

                LOG.info("Created ProjectMember #{} for project '{}': role '{}', user '{}' ({}).",
                        currentCount, projectCode, roleMember.roleName, userCode, roleMember.flag)
            }
        }
    }

    private static Map<String, Object> entityBody(String projectCode,
                                                  String roleCode,
                                                  String userCode,
                                                  String roleFlag) {
        Map<String, Object> body = new LinkedHashMap<String, Object>([
                admin     : false,
                analyst   : false,
                approver  : false,
                disabled  : false,
                project   : projectCode,
                role      : roleCode,
                salesUser : false,
                solver    : false,
                supervisor: false,
                tester    : false,
                user      : userCode,
        ])
        body.put(roleFlag, true)
        return body
    }

    /**
     * Resolves the configured user logins into userInfo codes in one query.
     */
    private static Map<String, String> resolveUserCodes(List<String> logins) {
        List<String> distinctLogins = new ArrayList<String>(new LinkedHashSet<String>(logins))
        return TestContext.withUserAndApp(TestContext.getRandomUserInRole(ROLE_SS_PMO), APP_GKO, () -> {
            List<Map<String, Object>> users = TestHttp.getRql(USER_URL,
                    "in(login,(${distinctLogins.join(',')}))&limit(${distinctLogins.size()})")
            Map<String, String> result = new LinkedHashMap<String, String>()
            users.each { Map<String, Object> user ->
                result.put(user.login as String, user.code as String)
            }
            return result
        })
    }

    /**
     * Returns the project role codes of a project keyed by role name.
     */
    private static Map<String, String> fetchRoleCodeByName(String projectCode) {
        Map<String, String> result = new LinkedHashMap<String, String>()
        fetchEntities(ROLE_URL, "eq(project,${projectCode})").each { Map<String, Object> role ->
            result.put(role.name as String, role.code as String)
        }
        return result
    }

    private static List<Map<String, Object>> fetchEntities(String url, String rql = '') {
        return TestContext.withUserAndApp(TestContext.getRandomUserInRole(ROLE_SS_PMO), APP_GKO, () -> {
            return TestHttp.getRql(url, rql)
        })
    }

}

// Modified by AI Kilo Code 7.4.22-gratex-016, used model deepseek-v4.1-flash: @BeforeAll setup wrapped in TestContext.withUserAndApp (base test init kept outside)
// Generated/modified by AI Kilo Code, used model gti-litellm/deepseek-v4-flash
// Modified by AI Kilo Code 7.4.22-gratex-016, used model gti-litellm/deepseek-v4-flash: construction tests grouped into baseUrl-prefix subpackages (iso/pm/brq/common)
// Modified by AI Kilo Code 7.4.22-gratex-016, used model deepseek-v4.1-flash: create the configured project roles per project (see ProjectMemberConfig), including the SLA-only Sales User role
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

import java.util.concurrent.ThreadLocalRandom
import java.util.concurrent.atomic.AtomicInteger
import org.slf4j.Logger
import org.slf4j.LoggerFactory

/**
 * Construction test for ProjectRole entity.
 *
 * Creates the configured project roles on every project. The role list is not duplicated
 * here: {@link ProjectMemberConfig#rolesFor(boolean)} is the single source of truth for
 * the project roles, and {@link ProjectMemberConstructionTest} assigns the members to these
 * roles (solver, tester and analyst have two members each, but only one project role).
 * SLA projects receive the additional Sales User role.
 *
 * Exports a snapshot reused by the project member construction test.
 */
@CompileStatic
class ProjectRoleConstructionTest {

    private static final ProjectEntityTestBase PROJECT_ENTITY_BASE_TEST = new ProjectEntityTestBase()

    private static final String ENTITY_URL = '/pm/project-role/'
    private static final String EXPERT_CATEGORY_URL = '/pm/expert-category/'
    private static final String CURRENCY_ENUM_URL = '/common/currency-enum/'
    private static final String EXPERT_LEVEL_URL = '/pm/expert-level/'
    private static final String PROJECT_URL = '/pm/project/'

    private static final String ROLE_SS_PMO = 'SS_PMO'
    private static final String APP_GKO = 'gko'

    private static final Logger LOG = LoggerFactory.getLogger(ProjectRoleConstructionTest)

    @BeforeAll
    static void snapshotLoad() {
        PROJECT_ENTITY_BASE_TEST.init()
        TestContext.withUserAndApp(TestContext.getRandomUserInRole(ROLE_SS_PMO), APP_GKO, () -> {
            File snapshotRoot = PROJECT_ENTITY_BASE_TEST.getSnapshotRoot(ProjectPriorityConstructionTest)
            File sqlFile = new File(snapshotRoot, 'projectPriorityConstructionDump.sql')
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
            File snapshotRoot = PROJECT_ENTITY_BASE_TEST.getSnapshotRoot(ProjectRoleConstructionTest)
            TestSnapshot.exportSql(new File(snapshotRoot, 'projectRoleConstructionDump.sql'))
            TestSnapshot.exportJson(new File(snapshotRoot, 'projectRoleConstructionDump.json'))
        })
    }

    @Test
    void generateEntities() {
        List<Map<String, Object>> projects = fetchEntities(PROJECT_URL)
        List<String> categoryCodes = fetchCodes(EXPERT_CATEGORY_URL, 'limit(1)')
        List<String> currencyCodes = fetchCodes(CURRENCY_ENUM_URL, 'limit(1)')
        List<String> levelCodes = fetchCodes(EXPERT_LEVEL_URL, 'limit(1)')

        String categoryCode = categoryCodes ? categoryCodes.first() : null
        String currencyCode = currencyCodes ? currencyCodes.first() : null
        String levelCode = levelCodes ? levelCodes.first() : null

        AtomicInteger entityCounter = new AtomicInteger(0)

        projects.each { Map<String, Object> project ->
            String projectCode = project.code as String
            boolean slaProject = project.slaProject == true

            ProjectMemberConfig.rolesFor(slaProject).each { RoleMember roleMember ->
                int currentCount = entityCounter.incrementAndGet()

                String user = TestContext.randomUser(
                        PROJECT_ENTITY_BASE_TEST.entityRolesUsers(null, [ROLE_SS_PMO]))

                Map<String, Object> body = entityBody(projectCode, roleMember.roleName,
                        categoryCode, currencyCode, levelCode)

                TestContext.withUserAndApp(user, APP_GKO, () -> {
                    Response entity = TestHttp.createEntity(ENTITY_URL, body)
                    String entityId = TestHttp.id(entity)
                    TestHttp.getEntityMap("${ENTITY_URL}${entityId}")
                })

                LOG.info("Created ProjectRole #{} '{}' for project '{}' (SLA project: {}).",
                        currentCount, roleMember.roleName, projectCode, slaProject)
            }
        }
    }

    private static Map<String, Object> entityBody(String projectCode,
                                                  String roleName,
                                                  String categoryCode,
                                                  String currencyCode,
                                                  String levelCode) {
        return new LinkedHashMap<String, Object>([
                name     : roleName,
                project  : projectCode ?: null,
                category : categoryCode ?: null,
                currency : currencyCode ?: null,
                disabled : false,
                level    : levelCode ?: null,
                price    : 100.0,
        ])
    }

    private static List<String> fetchCodes(String url, String rql = '') {
        return TestContext.withUserAndApp(TestContext.getRandomUserInRole(ROLE_SS_PMO), APP_GKO, () -> {
            List<Map<String, Object>> response = TestHttp.getRql(url, rql)
            response.collect { Map<String, Object> entry -> entry.code as String }
        })
    }

    private static List<Map<String, Object>> fetchEntities(String url, String rql = '') {
        return TestContext.withUserAndApp(TestContext.getRandomUserInRole(ROLE_SS_PMO), APP_GKO, () -> {
            return TestHttp.getRql(url, rql)
        })
    }

}

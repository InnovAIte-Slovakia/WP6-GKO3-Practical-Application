// Modified by AI Kilo Code 7.4.22-gratex-016, used model deepseek-v4.1-flash: @BeforeAll setup wrapped in TestContext.withUserAndApp (base test init kept outside)
// Generated/modified by AI Kilo Code 7.4.22-gratex-016, used model gti-litellm/deepseek-v4-flash
// Modified by AI Kilo Code 7.4.22-gratex-016, used model gti-litellm/deepseek-v4-flash: construction tests grouped into baseUrl-prefix subpackages (iso/pm/brq/common)
package com.gratex.bl.ai.construction.pm.project

import com.gratex.bl.common.ProjectEntityTestBase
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
 * Construction test for projectEnvironment entity (/pm/project-environment/).
 *
 * The projectEnvironment entity defines a deployment environment (e.g. DEV, TEST, PROD)
 * scoped to a specific project. It requires a 'project' reference and has standard
 * fields like 'name' and 'disabled'. The entity code is auto-generated with 'PRJE' prefix.
 *
 * This test creates projectEnvironment entities using projects from the projectConstructionDump
 * snapshot and exports the resulting snapshot (projectEnvironmentConstructionDump) so that
 * downstream tests — e.g. ProjectLobConstructionTest — can seed project environment data.
 *
 * Generated/modified by AI Kilo Code 7.4.22-gratex-016, used model gti-litellm/deepseek-v4-flash
 */
@CompileStatic
class ProjectEnvironmentConstructionTest {

    private static final ProjectEntityTestBase PROJECT_ENTITY_BASE_TEST = new ProjectEntityTestBase()

    private static final String ENTITY_URL = '/pm/project-environment/'

    private static final String PROJECT_URL = '/pm/project/'

    private static final String ROLE_SS_PMO = 'SS_PMO'

    private static final String APP_GKO = 'gko'

    private static final List<String> ENVIRONMENT_NAMES = ['Development', 'Testing', 'Production']

    private static final Logger LOG = LoggerFactory.getLogger(ProjectEnvironmentConstructionTest)

    @BeforeAll
    static void snapshotLoad() {
        PROJECT_ENTITY_BASE_TEST.init()
        TestContext.withUserAndApp(TestContext.getRandomUserInRole(ROLE_SS_PMO), APP_GKO, () -> {
            File snapshotRoot = PROJECT_ENTITY_BASE_TEST.getSnapshotRoot(ProjectConstructionTest)
            File sqlFile = new File(snapshotRoot, 'projectConstructionDump.sql')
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
            File snapshotRoot = PROJECT_ENTITY_BASE_TEST.getSnapshotRoot(ProjectEnvironmentConstructionTest)
            TestSnapshot.exportSql(new File(snapshotRoot, 'projectEnvironmentConstructionDump.sql'))
            TestSnapshot.exportJson(new File(snapshotRoot, 'projectEnvironmentConstructionDump.json'))
        })
    }

    @Test
    void generateEntities() {
        List<String> projectCodes = fetchCodes(PROJECT_URL)

        if (!projectCodes) {
            LOG.warn('No projects found in snapshot. Skipping projectEnvironment creation.')
            return
        }

        AtomicInteger entityCounter = new AtomicInteger(0)

        projectCodes.each { String projectCode ->
            ENVIRONMENT_NAMES.each { String envName ->
                int currentCount = entityCounter.incrementAndGet()

                boolean disabled = (currentCount % 3 == 0)

                List<String> usersInRole = PROJECT_ENTITY_BASE_TEST.entityRolesUsers(null, [ROLE_SS_PMO])
                String user = TestContext.randomUser(usersInRole)

                Map<String, Object> body = entityBody(envName, projectCode, disabled)

                TestContext.withUserAndApp(user, APP_GKO, () -> {
                    Response entity = TestHttp.createEntity(ENTITY_URL, body)
                    String entityId = TestHttp.id(entity)
                    TestHttp.getEntityMap("${ENTITY_URL}${entityId}")
                })

                LOG.info("Created Entity #{} '{}' for project '{}', disabled={}.",
                        currentCount, envName, projectCode, disabled)
            }
        }
    }

    private static Map<String, Object> entityBody(String envName, String projectCode, boolean disabled = false) {
        return new LinkedHashMap<String, Object>([
                name: envName,
                project: projectCode,
                disabled: disabled,
        ])
    }

    private static List<String> fetchCodes(String url, String rql = '') {
        return TestContext.withUserAndApp(TestContext.getRandomUserInRole(ROLE_SS_PMO), APP_GKO, () -> {
            List<Map<String, Object>> response = TestHttp.getRql(url, rql)
            response.collect { Map<String, Object> entry -> entry.code as String }
        })
    }

}

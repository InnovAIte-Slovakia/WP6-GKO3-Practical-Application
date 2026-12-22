// Modified by AI Kilo Code 7.4.22-gratex-016, used model google/claude-sonnet-5-5: creates the lobs sla-bridge sends for the routing projects with explicit codes <project>-<lob>
// Modified by AI Kilo Code 7.4.22-gratex-016, used model deepseek-v4.1-flash: @BeforeAll setup wrapped in TestContext.withUserAndApp (base test init kept outside)
// Generated/modified by AI Kilo Code 7.4.22-gratex-016, used model gti-litellm/deepseek-v4-flash
// Modified by AI Kilo Code 7.4.22-gratex-016, used model gti-litellm/deepseek-v4-flash: construction tests grouped into baseUrl-prefix subpackages (iso/pm/brq/common)
// Modified by AI Kilo Code 7.4.22-gratex-016, used model deepseek-v4.1-flash: aligned construction body with current metadata
package com.gratex.bl.ai.construction.pm.project

import com.gratex.bl.ai.construction.ServiceTypeConstructionTest
import com.gratex.bl.common.ProjectEntityTestBase
import com.gratex.bl.config.SlaBridgeRoutingConfig
import com.gratex.bl.config.SlaBridgeRoutingConfig.RoutingProject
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
 * Construction test for projectLob entity (/pm/project-lob/).
 *
 * The projectLob entity represents a Line of Business associated with one or more projects.
 * It requires a 'project' reference and optionally a 'domainExpert' user.
 * The entity code is auto-generated with 'PRJL' prefix.
 *
 * This test creates a projectLob entity for each project in the projectEnvironmentConstructionDump
 * snapshot (which contains projects from projectConstructionDump).
 *
 * Generated/modified by AI Kilo Code 7.4.22-gratex-016, used model gti-litellm/deepseek-v4-flash
 */
@CompileStatic
class ProjectLobConstructionTest {

    private static final ProjectEntityTestBase PROJECT_ENTITY_BASE_TEST = new ProjectEntityTestBase()

    private static final String ENTITY_URL = '/pm/project-lob/'

    private static final String PROJECT_URL = '/pm/project/'

    private static final String ROLE_SS_PMO = 'SS_PMO'

    private static final String APP_GKO = 'gko'

    private static final List<String> LOB_NAMES = ['Finance', 'Healthcare', 'Insurance', 'Manufacturing']

    private static final Logger LOG = LoggerFactory.getLogger(ProjectLobConstructionTest)

    @BeforeAll
    static void snapshotLoad() {
        PROJECT_ENTITY_BASE_TEST.init()
        TestContext.withUserAndApp(TestContext.getRandomUserInRole(ROLE_SS_PMO), APP_GKO, () -> {
            File snapshotRoot = PROJECT_ENTITY_BASE_TEST.getSnapshotRoot(ServiceTypeConstructionTest)
            File sqlFile = new File(snapshotRoot, 'serviceTypeConstructionDump.sql')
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
            File snapshotRoot = PROJECT_ENTITY_BASE_TEST.getSnapshotRoot(ProjectLobConstructionTest)
            TestSnapshot.exportSql(new File(snapshotRoot, 'projectLobConstructionDump.sql'))
            TestSnapshot.exportJson(new File(snapshotRoot, 'projectLobConstructionDump.json'))
        })
    }

    @Test
    void generateEntities() {
        List<String> projectCodes = fetchCodes(PROJECT_URL)

        if (!projectCodes) {
            LOG.warn('No projects found in snapshot. Skipping projectLob creation.')
            return
        }

        List<String> allUsers = PROJECT_ENTITY_BASE_TEST.testUsers()

        AtomicInteger entityCounter = new AtomicInteger(0)

        // Create a LOB for each project in the snapshot, using all LOB names
        projectCodes.eachWithIndex { String projectCode, int index ->
            LOB_NAMES.each { String lobName ->
                int currentCount = entityCounter.incrementAndGet()

                // Assign a domain expert to every other LOB to cover both variants
                boolean withDomainExpert = (index % 2 == 1)

                Map<String, Object> body = entityBody(projectCode, lobName, allUsers, withDomainExpert)
                String detail = withDomainExpert
                        ? "project '${projectCode}', LOB '${lobName}' and domain expert"
                        : "project '${projectCode}', LOB '${lobName}'"
                persistAndLogEntity(body, currentCount, lobName, detail)
            }
        }

        createRoutingLobs(projectCodes, entityCounter)
    }

    /**
     * Creates the lines of business that sla-bridge sends for the routing projects, with the explicit code
     * {@code <project>-<lob>} (the bridge scopes every lob code with the project code, SlaPayload.scoped).
     *
     * Generated/modified by AI Kilo Code 7.4.22-gratex-016, used model google/claude-sonnet-5-5
     */
    private static void createRoutingLobs(List<String> projectCodes, AtomicInteger entityCounter) {
        SlaBridgeRoutingConfig.PROJECTS.each { RoutingProject routing ->
            if (!projectCodes.contains(routing.code)) {
                LOG.warn("Routing project '{}' is not in the snapshot, its lobs are skipped.", routing.code)
                return
            }
            routing.lobs.each { String lob ->
                Map<String, Object> body = entityBody(routing.code, lob, [], false)
                body.put('code', routing.scopedLob(lob))
                persistAndLogEntity(body, entityCounter.incrementAndGet(), lob,
                        "project '${routing.code}' and code '${routing.scopedLob(lob)}'")
            }
        }
    }

    private static void persistAndLogEntity(Map<String, Object> body, int currentCount,
                                            String lobName, String detail) {
        List<String> usersInRole = PROJECT_ENTITY_BASE_TEST.entityRolesUsers(null, [ROLE_SS_PMO])
        String user = TestContext.randomUser(usersInRole)

        TestContext.withUserAndApp(user, APP_GKO, () -> {
            Response entity = TestHttp.createEntity(ENTITY_URL, body)
            String entityId = TestHttp.id(entity)
            TestHttp.getEntityMap("${ENTITY_URL}${entityId}")
        })

        LOG.info("Created Entity #{} '{}' with {}.", currentCount, lobName, detail)
    }

    private static Map<String, Object> entityBody(
            String projectCode, String lobName, List<String> allUsers, boolean withDomainExpert = false) {
        Map<String, Object> body = new LinkedHashMap<String, Object>([
                name: lobName,
                project: projectCode,
        ])

        if (withDomainExpert && allUsers) {
            String domainExpert = allUsers[ThreadLocalRandom.current().nextInt(allUsers.size())]
            body.domainExpert = domainExpert
        }

        return body
    }

    private static List<String> fetchCodes(String url, String rql = '') {
        return TestContext.withUserAndApp(TestContext.getRandomUserInRole(ROLE_SS_PMO), APP_GKO, () -> {
            List<Map<String, Object>> response = TestHttp.getRql(url, rql)
            response.collect { Map<String, Object> entry -> entry.code as String }
        })
    }

}

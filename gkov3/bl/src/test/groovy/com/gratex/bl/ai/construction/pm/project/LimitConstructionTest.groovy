// Modified by AI Kilo Code 7.4.22-gratex-016, used model google/claude-sonnet-5-5: creates a limit also for every sla-bridge routing project
// Modified by AI Kilo Code 7.4.22-gratex-016, used model deepseek-v4.1-flash: @BeforeAll setup wrapped in TestContext.withUserAndApp (base test init kept outside)
// Modified by AI Kilo Code 7.4.22-gratex-016, used model gti-litellm/deepseek-v4-flash: construction tests grouped into baseUrl-prefix subpackages (iso/pm/brq/common)
// Modified by AI Kilo Code 7.4.22-gratex-016, used model deepseek-v4.1-flash: aligned construction body with current metadata
// Modified by AI Kilo Code 7.4.22-gratex-016, used model deepseek-v4.1-flash: moved into the project subpackage
// Modified by AI Kilo Code 7.8.1-gratex-019, used model litellm/deepseek-v4.1-flash: create a limit for the project only when missing (SLA construction tests require it for deliverService); runs last on top of the Milestone dump so the suite snapshot carries the limit
// Generated/modified by AI, used model `laguna-s-2.1`
package com.gratex.bl.ai.construction.pm.project

import com.gratex.bl.common.ProjectEntityTestBase
import com.gratex.bl.config.SlaBridgeRoutingConfig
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
 * Construction test for the Limit entity.
 * Generates Limit records via the /pm/limit/ REST endpoint using runtime-fetched
 * reference data (project codes). The entity has no workflow, so a single instance
 * is created in the initial state. Snapshots are exported for reuse by other tests.
 */
@CompileStatic
class LimitConstructionTest {

    private static final ProjectEntityTestBase PROJECT_ENTITY_BASE_TEST = new ProjectEntityTestBase()

    private static final String ENTITY_URL = '/pm/limit/'
    private static final String PROJECT_URL = '/pm/project/'

    private static final String ROLE_IS_SLAMEMBER = 'IS_SLAMEMBER'
    private static final String APP_GKO = 'gko'

    private static final Logger LOG = LoggerFactory.getLogger(LimitConstructionTest)

    @BeforeAll
    static void snapshotLoad() {
        PROJECT_ENTITY_BASE_TEST.init()
        TestContext.withUserAndApp(TestContext.getRandomUserInRole(ROLE_IS_SLAMEMBER), APP_GKO, () -> {
            File snapshotRoot = PROJECT_ENTITY_BASE_TEST.getSnapshotRoot(MilestoneConstructionTest)
            File sqlFile = new File(snapshotRoot, 'milestoneConstructionDump.sql')
            TestSnapshot.reloadTables(sqlFile)

            TestHttp.post('/cache/release', null, [:])
        })
    }

    @AfterAll
    static void snapshotSave() {
        if (!PROJECT_ENTITY_BASE_TEST.allTestRun()) {
            return
        }
        TestContext.withUserAndApp(TestContext.getRandomUserInRole(ROLE_IS_SLAMEMBER), APP_GKO, () -> {
            File snapshotRoot = PROJECT_ENTITY_BASE_TEST.getSnapshotRoot(LimitConstructionTest)
            TestSnapshot.exportSql(new File(snapshotRoot, 'limitConstructionDump.sql'))
            TestSnapshot.exportJson(new File(snapshotRoot, 'limitConstructionDump.json'))
        })
    }

    @Test
    void generateEntities() {
        List<String> projectCodes = fetchCodes(PROJECT_URL, 'limit(1)')
        String projectCode = projectCodes ? projectCodes.first() : null

        if (projectCode == null) {
            LOG.warn('No project found in snapshot. Skipping limit creation.')
            return
        }

        AtomicInteger entityCounter = new AtomicInteger(0)

        // The first project plus every sla-bridge routing project (SlaBridgeRoutingConfig): the bridge
        // integration tests deliver services on them, which requires a project limit.
        Set<String> targets = new LinkedHashSet<String>([projectCode])
        SlaBridgeRoutingConfig.projectCodes().each { String code ->
            if (fetchCodes(PROJECT_URL, "eq(code,${code})")) {
                targets.add(code)
            }
        }

        targets.each { String target ->
            // A limit is project configuration. Create it only when the project has none yet, so
            // SLA construction tests can resolve the limit required by their deliverService action.
            List<String> existingLimits = fetchCodes(ENTITY_URL, "eq(project,${target})")
            if (existingLimits) {
                LOG.info("Limit for project '{}' already exists: {}", target, existingLimits.first())
                return
            }

            List<String> createRoles = [ROLE_IS_SLAMEMBER]
            List<String> usersInRole = PROJECT_ENTITY_BASE_TEST.entityRolesUsers(null, createRoles)
            String user = TestContext.randomUser(usersInRole)

            int currentCount = entityCounter.incrementAndGet()

            Map<String, Object> body = entityBody(target)

            TestContext.withUserAndApp(user, APP_GKO, () -> {
                Response entity = TestHttp.createEntity(ENTITY_URL, body)
                String entityId = TestHttp.id(entity)
                TestHttp.getEntityMap("${ENTITY_URL}${entityId}")
            })

            LOG.info("Created Entity #{} for project '{}' in state 'initial'.", currentCount, target)
        }
    }

    private static Map<String, Object> entityBody(String projectCode) {
        return new LinkedHashMap<String, Object>([
                name               : "Limit-${System.currentTimeMillis()}",
                disabled           : false,
                priceExcludingVat  : 100.0,
                project            : projectCode,
        ])
    }

    private static List<String> fetchCodes(String url, String rql = '') {
        return TestContext.withUserAndApp(TestContext.getRandomUserInRole(ROLE_IS_SLAMEMBER), APP_GKO, () -> {
            List<Map<String, Object>> response = TestHttp.getRql(url, rql)
            response.collect { Map<String, Object> entry -> entry.code as String }
        })
    }

}

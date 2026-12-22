// Modified by AI Kilo Code 7.4.22-gratex-016, used model google/claude-sonnet-5-5: creates the customer priorities sla-bridge sends for the routing projects
// Modified by AI Kilo Code 7.4.22-gratex-016, used model deepseek-v4.1-flash: @BeforeAll setup wrapped in TestContext.withUserAndApp (base test init kept outside)
// Generated/modified by AI Kilo Code 7.4.22-gratex-016, used model gti-litellm/deepseek-v4-flash
// Modified by AI Kilo Code 7.4.22-gratex-016, used model gti-litellm/deepseek-v4-flash: construction tests grouped into baseUrl-prefix subpackages (iso/pm/brq/common)
package com.gratex.bl.ai.construction.pm.project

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
 * Construction test for projectPriority entity (/pm/project-priority/).
 *
 * The projectPriority entity represents customer-defined priority levels for SLA items on a project,
 * mapping customer labels (customerPriority) to internal task priorities (taskPriority).
 * It requires a 'project' reference and 'taskPriority' reference.
 *
 * This test creates projectPriority entities for ALL projects found in the projectLobConstructionDump
 * snapshot (which contains projects from projectEnvironmentConstructionDump). Every project receives
 * each customer priority (Low, Medium, High, Critical), with the creation flavor
 * (plain / default / with sort value) varied across projects for data diversity.
 *
 * Generated/modified by AI Kilo Code 7.4.22-gratex-016, used model gti-litellm/deepseek-v4-flash
 */
@CompileStatic
class ProjectPriorityConstructionTest {

    private static final ProjectEntityTestBase PROJECT_ENTITY_BASE_TEST = new ProjectEntityTestBase()

    private static final String ENTITY_URL = '/pm/project-priority/'

    private static final String PROJECT_URL = '/pm/project/'

    private static final String TASK_PRIORITY_URL = '/pm/task-priority/'

    private static final String ROLE_SS_PMO = 'SS_PMO'

    private static final String APP_GKO = 'gko'

    private static final List<String> CUSTOMER_PRIORITIES = ['Low', 'Medium', 'High', 'Critical']

    private static final Logger LOG = LoggerFactory.getLogger(ProjectPriorityConstructionTest)

    @BeforeAll
    static void snapshotLoad() {
        PROJECT_ENTITY_BASE_TEST.init()
        TestContext.withUserAndApp(TestContext.getRandomUserInRole(ROLE_SS_PMO), APP_GKO, () -> {
            File snapshotRoot = PROJECT_ENTITY_BASE_TEST.getSnapshotRoot(ProjectLobConstructionTest)
            File sqlFile = new File(snapshotRoot, 'projectLobConstructionDump.sql')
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
            File snapshotRoot = PROJECT_ENTITY_BASE_TEST.getSnapshotRoot(ProjectPriorityConstructionTest)
            TestSnapshot.exportSql(new File(snapshotRoot, 'projectPriorityConstructionDump.sql'))
            TestSnapshot.exportJson(new File(snapshotRoot, 'projectPriorityConstructionDump.json'))
        })
    }

    @Test
    void generateEntities() {
        List<String> projectCodes = fetchCodes(PROJECT_URL)

        if (!projectCodes) {
            LOG.warn('No projects found in snapshot. Skipping projectPriority creation.')
            return
        }

        List<String> taskPriorityCodes = fetchCodes(TASK_PRIORITY_URL, 'limit(5)')

        if (!taskPriorityCodes) {
            LOG.warn('No task priorities found. Skipping projectPriority creation.')
            return
        }

        AtomicInteger entityCounter = new AtomicInteger(0)

        // Create every customer priority for EVERY project, varying the creation flavor per project
        projectCodes.eachWithIndex { String projectCode, int projectIndex ->
            boolean isDefault = projectIndex % 3 == 1
            boolean withSort = projectIndex % 3 == 2

            CUSTOMER_PRIORITIES.eachWithIndex { String customerPriority, int priorityIndex ->
                int currentCount = entityCounter.incrementAndGet()

                List<String> usersInRole = PROJECT_ENTITY_BASE_TEST.entityRolesUsers(null, [ROLE_SS_PMO])
                String user = TestContext.randomUser(usersInRole)

                String taskPriorityCode = randomTaskPriority(taskPriorityCodes)

                String sortValue = withSort ? "${priorityIndex + 1}" : null

                Map<String, Object> body = entityBody(projectCode, taskPriorityCode, customerPriority, isDefault, sortValue)

                TestContext.withUserAndApp(user, APP_GKO, () -> {
                    Response entity = TestHttp.createEntity(ENTITY_URL, body)
                    String entityId = TestHttp.id(entity)
                    TestHttp.getEntityMap("${ENTITY_URL}${entityId}")
                })

                LOG.info("Created Entity #{} for project '{}' with customer priority '{}'{}.",
                        currentCount, projectCode, customerPriority,
                        isDefault ? ' as default priority' : (sortValue ? " and sort value '${sortValue}'" : ''))
            }
        }

        createRoutingPriorities(projectCodes, taskPriorityCodes, entityCounter)
    }

    /**
     * Creates the customer priorities that sla-bridge sends for the routing projects (high/normal, SYSD_A..C, the CUSTB
     * priority list). The project priority code is generated as {@code <project>-<customerPriority>}, which is exactly the
     * scoped code the bridge writes, so only the customer priority values have to match.
     *
     * Generated/modified by AI Kilo Code 7.4.22-gratex-016, used model google/claude-sonnet-5-5
     */
    private static void createRoutingPriorities(List<String> projectCodes, List<String> taskPriorityCodes,
                                                AtomicInteger entityCounter) {
        List<String> usersInRole = PROJECT_ENTITY_BASE_TEST.entityRolesUsers(null, [ROLE_SS_PMO])
        String user = TestContext.randomUser(usersInRole)

        SlaBridgeRoutingConfig.PROJECTS.each { RoutingProject routing ->
            if (!projectCodes.contains(routing.code)) {
                LOG.warn("Routing project '{}' is not in the snapshot, its priorities are skipped.", routing.code)
                return
            }
            routing.priorities.eachWithIndex { String customerPriority, int index ->
                Map<String, Object> body = entityBody(routing.code, randomTaskPriority(taskPriorityCodes),
                        customerPriority, index == 0)

                Map created = TestContext.withUserAndApp(user, APP_GKO, () -> {
                    Response entity = TestHttp.createEntity(ENTITY_URL, body)
                    String entityId = TestHttp.id(entity)
                    TestHttp.getEntityMap("${ENTITY_URL}${entityId}")
                })
                assert created.code == routing.scopedPriority(customerPriority)

                LOG.info("Created Entity #{} priority '{}' for routing project '{}'.",
                        entityCounter.incrementAndGet(), created.code, routing.code)
            }
        }
    }

    private static Map<String, Object> entityBody(
            String projectCode,
            String taskPriorityCode,
            String customerPriority,
            boolean isDefault,
            String sortValue = null) {

        Map<String, Object> body = new LinkedHashMap<String, Object>([
                name             : "${customerPriority}",
                project          : projectCode,
                taskPriority     : taskPriorityCode,
                customerPriority : customerPriority,
                isDefault        : isDefault,
        ])

        if (sortValue) {
            body.sortValue = sortValue
        }

        return body
    }

    private static String randomTaskPriority(List<String> taskPriorityCodes) {
        return taskPriorityCodes[ThreadLocalRandom.current().nextInt(taskPriorityCodes.size())]
    }

    private static List<String> fetchCodes(String url, String rql = '') {
        return TestContext.withUserAndApp(TestContext.getRandomUserInRole(ROLE_SS_PMO), APP_GKO, () -> {
            List<Map<String, Object>> response = TestHttp.getRql(url, rql)
            response.collect { Map<String, Object> entry -> entry.code as String }
        })
    }

}

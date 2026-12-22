// Modified by AI Kilo Code 7.4.22-gratex-016, used model deepseek-v4.1-flash: @BeforeAll setup wrapped in TestContext.withUserAndApp (base test init kept outside)
// Generated/modified by AI Kilo Code 7.4.22-gratex-016, used model gti-litellm/deepseek-v4-flash
package com.gratex.bl.ai.scenario

import com.gratex.bl.ai.construction.pm.project.CompanyConstructionTest
import com.gratex.bl.common.ProjectEntityTestBase
import com.gratex.bl.test.TestContext
import com.gratex.bl.test.TestHttp
import com.gratex.bl.test.TestSnapshot
import groovy.transform.CompileStatic
import io.restassured.response.Response
import org.junit.jupiter.api.BeforeAll
import org.junit.jupiter.api.Test
import org.slf4j.Logger
import org.slf4j.LoggerFactory

/**
 * Scenario test: Create project and two projectPriority entities with same project and same name
 *  1. Load companyConstructionDump snapshot (contains company data)
 *  2. Fetch company from snapshot to use as customer
 *  3. Create project entity (using company from snapshot as customer)
 *  4. Get taskPriority reference
 *  5. Create first projectPriority with project reference and name
 *  6. Create second projectPriority with same project and same name
 */
@CompileStatic
class ProjectPriorityDuplicateNameTest {

    private static final ProjectEntityTestBase PROJECT_ENTITY_BASE_TEST = new ProjectEntityTestBase()

    private static final Logger LOG = LoggerFactory.getLogger(ProjectPriorityDuplicateNameTest)

    private static final String COMPANY_URL = '/pm/company/'
    private static final String PROJECT_URL = '/pm/project/'
    private static final String PROJECT_PRIORITY_URL = '/pm/project-priority/'

    @BeforeAll
    static void snapshotLoad() {
        PROJECT_ENTITY_BASE_TEST.init()
        TestContext.withUserAndApp(TestContext.getRandomUserInRole('SS_PMO'), 'gko', () -> {
            // Load companyConstructionDump snapshot (contains company data for customer reference)
            // Source class: CompanyConstructionTest
            File sqlFile = new File(PROJECT_ENTITY_BASE_TEST.getSnapshotRoot(CompanyConstructionTest),
                    'companyConstructionDump.sql')
            TestSnapshot.reloadTables(sqlFile)
            TestHttp.post('/cache/release', null, [:])
        })
    }

    @Test
    void duplicateProjectPriorityNameRejected() {
        // ── Step 1: Fetch company from snapshot to use as customer ───────────────
        List<Map<String, Object>> companies = TestContext.withUserAndApp(
                TestContext.getRandomUserInRole('SS_PMO'), 'gko', () -> {
            TestHttp.getRql(COMPANY_URL, 'eq(disabled,false)')
        })
        assert !companies.empty, 'No company found in snapshot - need at least one company'
        String customerCode = companies.first().code as String
        LOG.info('Using customer company: {}', customerCode)

        // ── Step 2: Create project entity ───────────────────────────────────────
        String projectId = TestContext.withUserAndApp(
                TestContext.getRandomUserInRole('SS_PMO'), 'gko', () -> {
            Map<String, Object> body = [
                    name     : 'Test Project for Priority Duplicate',
                    customer : customerCode,  // Required field - customer company from snapshot
            ] as Map<String, Object>
            Response response = TestHttp.createEntity(PROJECT_URL, body)
            TestHttp.id(response)
        })
        assert projectId, 'Project creation failed'
        LOG.info('Created project with ID: {}', projectId)

        // Verify project was created
        List<Map<String, Object>> projectResults = TestContext.withUserAndApp(
                TestContext.getRandomUserInRole('SS_PMO'), 'gko', () -> {
            TestHttp.getRql(PROJECT_URL, "eq(code,${projectId})")
        })
        assert !projectResults.empty, 'Project not found via RQL'
        Map<String, Object> project = projectResults.first()
        LOG.info('Project created: code={}, name={}, customer={}', project.code, project.name, project.customer)

        // ── Step 3: Get taskPriority reference (required for projectPriority) ──
        // We need to find a valid taskPriority to reference
        List<Map<String, Object>> taskPriorities = TestContext.withUserAndApp(
                TestContext.getRandomUserInRole('SS_PMO'), 'gko', () -> {
            TestHttp.getRql('/pm/task-priority/', 'eq(disabled,false)')
        })
        assert !taskPriorities.empty, 'No taskPriority found - need at least one taskPriority in system'
        String taskPriorityCode = taskPriorities.first().code as String
        LOG.info('Using taskPriority: {}', taskPriorityCode)

        // ── Step 4: Create first projectPriority with project reference ───────
        String priorityName = 'High Priority'
        String firstPriorityId = TestContext.withUserAndApp(
                TestContext.getRandomUserInRole('SS_PMO'), 'gko', () -> {
            Map<String, Object> body = [
                    project         : projectId,
                    name            : priorityName,
                    taskPriority    : taskPriorityCode,
                    customerPriority: 'PRIO_HIGH'
            ] as Map<String, Object>
            Response response = TestHttp.createEntity(PROJECT_PRIORITY_URL, body)
            TestHttp.id(response)
        })
        assert firstPriorityId, 'First projectPriority creation failed'
        LOG.info('Created first projectPriority with ID: {}', firstPriorityId)

        // Verify first priority was created
        List<Map<String, Object>> firstPriorityResults = TestContext.withUserAndApp(
                TestContext.getRandomUserInRole('SS_PMO'), 'gko', () -> {
            TestHttp.getRql(PROJECT_PRIORITY_URL, "eq(code,${firstPriorityId})")
        })
        assert !firstPriorityResults.empty, 'First projectPriority not found via RQL'
        Map<String, Object> firstPriority = firstPriorityResults.first()
        LOG.info('First priority: code={}, project={}, name={}, taskPriority={}',
                firstPriority.code, firstPriority.project, firstPriority.name, firstPriority.taskPriority)

        // ── Step 5: Create second projectPriority with same project and same name ──
        String secondPriorityId = TestContext.withUserAndApp(
                TestContext.getRandomUserInRole('SS_PMO'), 'gko', () -> {
            Map<String, Object> body = [
                    project         : projectId,
                    name            : priorityName,  // Same name as first priority
                    taskPriority    : taskPriorityCode,
                    customerPriority: 'PRIO_HIGH'
            ] as Map<String, Object>
            Response response = TestHttp.createEntity(PROJECT_PRIORITY_URL, body, 409)
            TestHttp.id(response)
        })
        assert secondPriorityId == null,
                'Second projectPriority should not be created - duplicate name for same project is rejected'
        LOG.info('Second projectPriority rejected (no ID assigned, duplicate name for same project)')
    }

}

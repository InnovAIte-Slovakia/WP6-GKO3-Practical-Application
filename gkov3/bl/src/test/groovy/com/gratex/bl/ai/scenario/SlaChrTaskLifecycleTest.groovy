// Modified by AI Kilo Code 7.4.22-gratex-016, used model deepseek-v4.1-flash: @BeforeAll setup wrapped in TestContext.withUserAndApp (base test init kept outside)
// Generated/modified by AI RooCode 3.52.1, used model google/claude-sonnet-4-6
// Modified by AI Kilo Code 7.4.22-gratex-016, used model deepseek-v4-flash
package com.gratex.bl.ai.scenario

import static org.junit.jupiter.api.Assertions.assertEquals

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
 * Workflow test for SlaChr → Task lifecycle:
 *  1. Create a slaChr (initial state)
 *  2. Accept it (register → registered)
 *  3. Set solver (update slaChr with solver)
 *  4. Start task (solutionToProgress → solutionInProgress), then create a task with slaChr as parentItem
 *  5. Find the task and move it to approved state (startWork → complete → approve)
 *  6. Check that slaChr is in solutionInProgress state (task completed state)
 */
@CompileStatic
class SlaChrTaskLifecycleTest {

    private static final ProjectEntityTestBase PROJECT_ENTITY_BASE_TEST = new ProjectEntityTestBase()

    private static final Logger LOG = LoggerFactory.getLogger(SlaChrTaskLifecycleTest)

    private static final String SLA_CHR_URL   = '/pm/sla-chr/'
    private static final String TASK_URL      = '/pm/task/'
    private static final String PROJECT_URL   = '/pm/project/'
    private static final String PROJECT_MEMBER_URL = '/pm/project-member/'

    @BeforeAll
    static void snapshotLoad() {
        PROJECT_ENTITY_BASE_TEST.init()
        TestContext.withUserAndApp(TestContext.getRandomUserInRole('SS_PMO'), 'gko', () -> {
            File sqlFile = new File(
                    PROJECT_ENTITY_BASE_TEST.getSnapshotRoot('ProjectMemberConstructionTest'),
                    'projectMemberConstructionDump.sql')
            TestSnapshot.reloadTables(sqlFile)
            TestHttp.post('/cache/release', null, [:])
        })
    }

    @Test
    void slaChrTaskWorkflow() {
        // ── Step 1: Find a project to use as parent for the slaChr ──────────────
        List<Map<String, Object>> projects = TestContext.withUserAndApp(
                TestContext.getRandomUserInRole('SS_PMO'), 'gko', () -> {
            TestHttp.getRql(PROJECT_URL, 'limit(1)')
        })
        assert !projects.empty, 'No projects found in snapshot – run ProjectConstructionTest first'
        String projectCode = projects.first().code as String
        LOG.info('Using project: {}', projectCode)

        // ── Step 2: Resolve a solver user from project members ───────────────────
        List<Map<String, Object>> projectMembers = TestContext.withUserAndApp(
                TestContext.getRandomUserInRole('SS_PMO'), 'gko', () -> {
            TestHttp.getRql(PROJECT_MEMBER_URL, "eq(project,${projectCode})")
        })
        String solverUser =
                (projectMembers.find { member -> member.solver as boolean }?.user as Map)?.code as String
        String domainExpertUser =
                (projectMembers.find { member -> member.analyst as boolean }?.user as Map)?.code as String
        // Fall back to first member if no role-specific user found
        if (!solverUser && !projectMembers.empty) {
            solverUser = (projectMembers.first().user as Map)?.code as String
        }
        if (!domainExpertUser && !projectMembers.empty) {
            domainExpertUser = (projectMembers.first().user as Map)?.code as String
        }
        LOG.info('Solver: {}, DomainExpert: {}', solverUser, domainExpertUser)

        // ── Step 3: Create slaChr (initial state) ────────────────────────────────
        String slaChrId = TestContext.withUserAndApp(
                TestContext.getRandomUserInRole('IS_SLAMEMBER'), 'gko', () -> {
            Map<String, Object> body = [
                    name        : 'SlaChr Workflow Test',
                    parentItem  : projectCode,
                    domainExpert: domainExpertUser,
                    solver      : solverUser,
            ] as Map<String, Object>
            Response response = TestHttp.createEntity(SLA_CHR_URL, body)
            TestHttp.id(response)
        })
        LOG.info('Created slaChr: {}', slaChrId)

        // Verify initial state
        Map<String, Object> slaChr = TestContext.withUserAndApp(
                TestContext.getRandomUserInRole('IS_SLAMEMBER'), 'gko', () -> {
            TestHttp.getEntityMap("${SLA_CHR_URL}${slaChrId}")
        })
        assertEquals('initial', ((slaChr.workflow as Map)?.state as Map).code,
                'SlaChr should be in initial state after creation')

        // ── Step 4: Accept slaChr (register → registered) ───────────────────────
        TestContext.withUserAndApp(TestContext.getRandomUserInRole('IS_SLAMEMBER'), 'gko', () -> {
            TestHttp.updateWorkflowEntity("${SLA_CHR_URL}${slaChrId}", 'register', [:])
        })
        slaChr = TestContext.withUserAndApp(TestContext.getRandomUserInRole('IS_SLAMEMBER'), 'gko', () -> {
            TestHttp.getEntityMap("${SLA_CHR_URL}${slaChrId}")
        })
        assertEquals('registered', ((slaChr.workflow as Map)?.state as Map)?.code,
                'SlaChr should be in registered state after register action')
        LOG.info('SlaChr accepted (registered)')

        // ── Step 5: Set solver (update slaChr with solver field) ─────────────────
        TestContext.withUserAndApp(TestContext.getRandomUserInRole('IS_SLAMEMBER'), 'gko', () -> {
            TestHttp.updateEntity("${SLA_CHR_URL}${slaChrId}", [solver: solverUser] as Map<String, Object>)
        })
        slaChr = TestContext.withUserAndApp(TestContext.getRandomUserInRole('IS_SLAMEMBER'), 'gko', () -> {
            TestHttp.getEntityMap("${SLA_CHR_URL}${slaChrId}")
        })
        assertEquals(solverUser, (slaChr.solver as Map)?.code as String,
                'SlaChr solver should be set')
        LOG.info('SlaChr solver set to: {}', solverUser)

        // ── Step 6: Start task (solutionToProgress → solutionInProgress) ─────────
//        TestContext.withUserAndApp(TestContext.getRandomUserInRole('SS_PMO'), 'gko', () -> {
//            TestHttp.updateWorkflowEntity("${SLA_CHR_URL}${slaChrId}", 'solutionToProgress', [:])
//        })
//        slaChr = TestContext.withUserAndApp(TestContext.getRandomUserInRole('SS_PMO'), 'gko', () -> {
//            TestHttp.getEntityMap("${SLA_CHR_URL}${slaChrId}")
//        })
//        assertEquals('solutionInProgress', ((slaChr.workflow as Map)?.state as Map)?.code,
//                'SlaChr should be in solutionInProgress state after solutionToProgress action')
//        LOG.info('SlaChr moved to solutionInProgress (task started)')

        // ── Step 7: Create a task with slaChr as parentItem ──────────────────────
        String taskId = TestContext.withUserAndApp(TestContext.getRandomUserInRole('SS_PMO'), 'gko', () -> {
            // Resolve task-specific role users from project members
            String taskSolverUser =
                    (projectMembers.find { member -> member.solver as boolean }?.user as Map)?.code as String
            String taskApproverUser =
                    (projectMembers.find { member -> member.approver as boolean }?.user as Map)?.code as String
            String taskAnalystUser =
                    (projectMembers.find { member -> member.analyst as boolean }?.user as Map)?.code as String
            String taskTesterUser =
                    (projectMembers.find { member -> member.tester as boolean }?.user as Map)?.code as String

            Map<String, Object> taskBody = [
                    name        : 'Task for SlaChr Workflow Test',
                    parentItem  : slaChrId,
                    solver      : taskSolverUser,
                    approver    : taskApproverUser,
                    analyst     : taskAnalystUser,
                    tester      : taskTesterUser,
                    taskPriority: 'high',
            ] as Map<String, Object>
            Response taskResponse = TestHttp.createEntity(TASK_URL, taskBody)
            TestHttp.id(taskResponse)
        })
        LOG.info('Created task: {} with slaChr parent: {}', taskId, slaChrId)

        // ── Step 8: Find the task via RQL ─────────────────────────────────────────
        List<Map<String, Object>> tasks = TestContext.withUserAndApp(
                TestContext.getRandomUserInRole('SS_PMO'), 'gko', () -> {
            TestHttp.getRql(TASK_URL, "eq(code,${taskId})")
        })
        assert !tasks.empty, "Task ${taskId} not found via RQL"
        Map<String, Object> task = tasks.first()
        assertEquals(taskId, task.code as String, 'Task code should match')
        LOG.info('Found task via RQL: {}', taskId)

        // ── Step 9: Move task to approved state (startWork → complete → approve) ──
        // startWork: initial → inProgress
        TestContext.withUserAndApp(TestContext.getRandomUserInRole('SS_PMO'), 'gko', () -> {
            TestHttp.updateWorkflowEntity("${TASK_URL}${taskId}", 'startWork', [:])
        })
        LOG.info('Task moved to inProgress')

        // complete: inProgress → completed
        TestContext.withUserAndApp(TestContext.getRandomUserInRole('SS_PMO'), 'gko', () -> {
            TestHttp.updateWorkflowEntity("${TASK_URL}${taskId}", 'complete', [:])
        })
        LOG.info('Task moved to completed')

        // approve: completed → approved
        TestContext.withUserAndApp(TestContext.getRandomUserInRole('SS_PMO'), 'gko', () -> {
            TestHttp.updateWorkflowEntity("${TASK_URL}${taskId}", 'approve', [:])
        })
        LOG.info('Task moved to approved')

        // Verify task is in approved state
        Map<String, Object> approvedTask = TestContext.withUserAndApp(
                TestContext.getRandomUserInRole('SS_PMO'), 'gko', () -> {
            TestHttp.getEntityMap("${TASK_URL}${taskId}")
        })
        assertEquals('approved', ((approvedTask.workflow as Map)?.state as Map)?.code,
                'Task should be in approved state')
        LOG.info('Task is in approved state')

        // ── Step 10: Check slaChr is in solutionInProgress state (task completed) ─
        Map<String, Object> finalSlaChr = TestContext.withUserAndApp(
                TestContext.getRandomUserInRole('IS_SLAMEMBER'), 'gko', () -> {
            TestHttp.getEntityMap("${SLA_CHR_URL}${slaChrId}")
        })
        assertEquals('solutionInProgress', ((finalSlaChr.workflow as Map)?.state as Map)?.code,
                'SlaChr should be in solutionInProgress state (task completed state) after task is approved')
        LOG.info('SlaChr is in solutionInProgress state (task completed) – workflow test passed')
    }

}

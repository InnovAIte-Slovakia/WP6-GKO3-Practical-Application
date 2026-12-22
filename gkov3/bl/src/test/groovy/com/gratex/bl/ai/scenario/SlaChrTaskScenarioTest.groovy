// Modified by AI Kilo Code 7.4.22-gratex-016, used model deepseek-v4.1-flash: @BeforeAll setup wrapped in TestContext.withUserAndApp (base test init kept outside)
// Generated/modified by AI Kilo Code 7.4.22-gratex-016, used model gti-litellm/deepseek-v4-flash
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
 * Scenario test: SlaChr → Task workflow integration
 *  1. Find a project from the snapshot to use as parent
 *  2. Resolve project members (solver, domainExpert)
 *  3. Create slaChr (initial state)
 *  4. Accept slaChr via register action (initial → registered)
 *  5. Set solver on slaChr (PUT update)
 *  6. Create task with slaChr as parentItem (initial state)
 *  7. Find task via RQL
 *  8. Start task work (initial → inProgress)
 *  9. Complete task (inProgress → completed)
 * 10. Approve task (completed → approved)
 * 11. Assert slaChr is in solutionInProgress state (automatic transition triggered by task approval)
 */
@CompileStatic
class SlaChrTaskScenarioTest {

    private static final ProjectEntityTestBase PROJECT_ENTITY_BASE_TEST = new ProjectEntityTestBase()
    private static final Logger LOG = LoggerFactory.getLogger(SlaChrTaskScenarioTest)

    private static final String PROJECT_URL        = '/pm/project/'
    private static final String PROJECT_MEMBER_URL = '/pm/project-member/'
    private static final String SLA_CHR_URL        = '/pm/sla-chr/'
    private static final String TASK_URL           = '/pm/task/'
    private static final String PROJECT_LOB_URL    = '/pm/project-lob/'

    @BeforeAll
    static void snapshotLoad() {
        PROJECT_ENTITY_BASE_TEST.init()
        TestContext.withUserAndApp(TestContext.getRandomUserInRole('SS_PMO'), 'gko', () -> {
            File sqlFile = new File(PROJECT_ENTITY_BASE_TEST.getSnapshotRoot('ProjectMemberConstructionTest'),
                    'projectMemberConstructionDump.sql')
            TestSnapshot.reloadTables(sqlFile)
            TestHttp.post('/cache/release', null, [:])
        })
    }

    @Test
    void slaChrTaskApprovalScenario() {
        // ── Step 1: Find a project from the snapshot ──────────────────────────────
        List<Map<String, Object>> projects = TestContext.withUserAndApp(
                TestContext.getRandomUserInRole('SS_PMO'), 'gko', () -> {
            TestHttp.getRql(PROJECT_URL, null)
        })
        assert !projects.empty, 'No projects found in snapshot – run ProjectEntitiesConstructionTest first'
        String projectCode = projects.first().code as String
        LOG.info('Using project: {}', projectCode)

        // ── Step 2: Resolve project members (solver, domainExpert) ────────────────
        List<Map<String, Object>> projectMembers = TestContext.withUserAndApp(
                TestContext.getRandomUserInRole('SS_PMO'), 'gko', () -> {
            TestHttp.getRql(PROJECT_MEMBER_URL, "eq(project,${projectCode})")
        })
        assert !projectMembers.empty, "No project members found for project ${projectCode}"
        // ProjectMember has no domainExpert flag – SLA domain expert is the analyst member
        String solverUser = (projectMembers.find { member -> member.solver as boolean }?.user as Map)?.code as String
        String domainExpertUser =
                (projectMembers.find { member -> member.analyst as boolean }?.user as Map)?.code as String
        String supervisorUser =
                (projectMembers.find { member -> member.approver as boolean }?.user as Map)?.code as String
        // Fall back to first member if no role-specific user found
        solverUser = solverUser ?: ((projectMembers.first().user as Map)?.code as String)
        domainExpertUser = domainExpertUser ?: ((projectMembers.first().user as Map)?.code as String)
        supervisorUser = supervisorUser ?: ((projectMembers.first().user as Map)?.code as String)
        LOG.info('Resolved solverUser: {}, domainExpertUser: {}, supervisorUser: {}',
                solverUser, domainExpertUser, supervisorUser)

        // ── Step 3: Create slaChr (initial state) ─────────────────────────────────
        String slaChrId = TestContext.withUserAndApp(
                TestContext.getRandomUserInRole('IS_SLAMEMBER'), 'gko', () -> {
            Map<String, Object> body = [
                    name        : 'SlaChr Task Scenario Test',
                    parentItem  : projectCode,
                    solver      : solverUser,
                    domainExpert: domainExpertUser,
            ] as Map<String, Object>
            Response response = TestHttp.createEntity(SLA_CHR_URL, body)
            TestHttp.id(response)
        })
        LOG.info('Created slaChr: {}', slaChrId)
        Map<String, Object> slaChr = TestContext.withUserAndApp(
                TestContext.getRandomUserInRole('IS_SLAMEMBER'), 'gko', () -> {
            TestHttp.getEntityMap("${SLA_CHR_URL}${slaChrId}")
        })
        String slaChrState = ((slaChr.workflow as Map)?.state as Map)?.code as String
        assertEquals('initial', slaChrState, 'SlaChr should be in initial state after creation')

        // ── Step 4: Accept slaChr (register → registered) ────────────────────────
        String lobCode = TestContext.withUserAndApp(
                TestContext.getRandomUserInRole('SS_PMO'), 'gko', () -> {
            List<Map<String, Object>> lobs = TestHttp.getRql(PROJECT_LOB_URL, 'limit(1)')
            assert !lobs.empty, 'No project LOBs found in snapshot'
            lobs.first().code as String
        })
        LOG.info('Using lob: {}', lobCode)
        TestContext.withUserAndApp(TestContext.getRandomUserInRole('IS_SLAMEMBER'), 'gko', () -> {
            Map<String, Object> updateBody = [
                    supervisor          : supervisorUser,
                    lob                 : lobCode,
                    serviceDescriptionNote: [type: 'comment',
                                             text: [
                                                     content: [
                                                             [type: 'comment', value: 'poznamocka']
                                                     ]
                                             ]],
                    serviceType         : 'SOS',
                    stepsToReproduceNote: [type: 'comment',
                                           text: [
                                                   content: [
                                                           [type: 'comment', value: 'kroky']
                                                   ]
                                           ]],
            ] as Map<String, Object>
            TestHttp.updateWorkflowEntity("${SLA_CHR_URL}${slaChrId}", 'register', updateBody)
        })
        slaChr = TestContext.withUserAndApp(TestContext.getRandomUserInRole('IS_SLAMEMBER'), 'gko', () -> {
            TestHttp.getEntityMap("${SLA_CHR_URL}${slaChrId}")
        })
        slaChrState = ((slaChr.workflow as Map)?.state as Map)?.code as String
        assertEquals('registered', slaChrState, 'SlaChr should be in registered state after register action')
        LOG.info('SlaChr accepted (registered)')

        // ── Step 5: Set solver on slaChr ──────────────────────────────────────────
        String slaChrSolver = (slaChr.solver as Map)?.code as String
        assertEquals(solverUser, slaChrSolver, 'SlaChr solver should be set')
        LOG.info('SlaChr solver set to: {}', solverUser)

        // ── Step 6: Create task with slaChr as parentItem ─────────────────────────
        String taskId = TestContext.withUserAndApp(
                TestContext.getRandomUserInRole('SS_PMO'), 'gko', () -> {
            Map<String, Object> body = [
                    name        : 'Task for SlaChr Scenario Test',
                    parentItem  : slaChrId,
                    solver      : solverUser,
                    taskPriority: 'high',
            ] as Map<String, Object>
            Response response = TestHttp.createEntity(TASK_URL, body)
            TestHttp.id(response)
        })
        LOG.info('Created task: {}', taskId)
        Map<String, Object> task = TestContext.withUserAndApp(
                TestContext.getRandomUserInRole('SS_PMO'), 'gko', () -> {
            TestHttp.getEntityMap("${TASK_URL}${taskId}")
        })
        String taskState = ((task.workflow as Map)?.state as Map)?.code as String
        assertEquals('initial', taskState, 'Task should be in initial state after creation')

        // ── Step 7: Find task via RQL ─────────────────────────────────────────────
        List<Map<String, Object>> taskResults = TestContext.withUserAndApp(
                TestContext.getRandomUserInRole('SS_PMO'), 'gko', () -> {
            TestHttp.getRql(TASK_URL, "eq(code,${taskId})")
        })
        assert !taskResults.empty, "Task ${taskId} not found via RQL"
        task = taskResults.first()
        LOG.info('Found task via RQL: {}', taskId)

        // ── Step 8: Start task work (initial → inProgress) ────────────────────────
        TestContext.withUserAndApp(TestContext.getRandomUserInRole('SS_PMO'), 'gko', () -> {
            TestHttp.updateWorkflowEntity("${TASK_URL}${taskId}", 'startWork', [:])
        })
        task = TestContext.withUserAndApp(TestContext.getRandomUserInRole('SS_PMO'), 'gko', () -> {
            TestHttp.getEntityMap("${TASK_URL}${taskId}")
        })
        taskState = ((task.workflow as Map)?.state as Map)?.code as String
        assertEquals('inProgress', taskState, 'Task should be in inProgress state after startWork action')
        LOG.info('Task started (inProgress)')

        // ── Step 9: Complete task (inProgress → completed) ────────────────────────
        TestContext.withUserAndApp(TestContext.getRandomUserInRole('SS_PMO'), 'gko', () -> {
            TestHttp.updateWorkflowEntity("${TASK_URL}${taskId}", 'complete', [:])
        })
        task = TestContext.withUserAndApp(TestContext.getRandomUserInRole('SS_PMO'), 'gko', () -> {
            TestHttp.getEntityMap("${TASK_URL}${taskId}")
        })
        taskState = ((task.workflow as Map)?.state as Map)?.code as String
        assertEquals('completed', taskState, 'Task should be in completed state after complete action')
        LOG.info('Task completed')

        // ── Step 10: Approve task (completed → approved) ──────────────────────────
        TestContext.withUserAndApp(TestContext.getRandomUserInRole('SS_PMO'), 'gko', () -> {
            TestHttp.updateWorkflowEntity("${TASK_URL}${taskId}", 'approve', [:])
        })
        task = TestContext.withUserAndApp(TestContext.getRandomUserInRole('SS_PMO'), 'gko', () -> {
            TestHttp.getEntityMap("${TASK_URL}${taskId}")
        })
        taskState = ((task.workflow as Map)?.state as Map)?.code as String
        assertEquals('approved', taskState, 'Task should be in approved state after approve action')
        LOG.info('Task approved')

        // ── Step 11: Check slaChr state (automatic transition, no manual action) ──
        slaChr = TestContext.withUserAndApp(TestContext.getRandomUserInRole('IS_SLAMEMBER'), 'gko', () -> {
            TestHttp.getEntityMap("${SLA_CHR_URL}${slaChrId}")
        })
        slaChrState = ((slaChr.workflow as Map)?.state as Map)?.code as String
        assertEquals('solutionInProgress', slaChrState,
                'SlaChr should be automatically moved to solutionInProgress state after task is approved')
        LOG.info('SlaChr is in solutionInProgress state as expected (automatic transition after task approval)')
    }

}

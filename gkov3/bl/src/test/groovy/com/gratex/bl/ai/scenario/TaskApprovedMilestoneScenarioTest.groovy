// Generated/modified by AI Kilo Code 7.8.40, used model litellm/google/claude-haiku-5-5
package com.gratex.bl.ai.scenario

import com.gratex.bl.common.ProjectEntityTestBase
import com.gratex.bl.init.InitDump
import com.gratex.bl.test.AbstractBaseTest
import com.gratex.bl.test.TestContext
import com.gratex.bl.test.TestHttp
import com.gratex.bl.test.TestSnapshot
import groovy.json.JsonOutput
import groovy.transform.CompileStatic
import io.restassured.response.Response
import org.junit.jupiter.api.BeforeAll
import org.junit.jupiter.api.Test

import java.time.LocalDate

import static org.junit.jupiter.api.Assertions.assertEquals
import static org.junit.jupiter.api.Assertions.assertNotEquals
import static org.junit.jupiter.api.Assertions.assertNotNull
import static org.junit.jupiter.api.Assertions.assertTrue

/**
 * Checks that the {@code parentMilestone} of an approved task can be changed by a project admin only.
 *
 * <p>Permission: {@code TaskWorkflow} grants {@code allowWrite(['parentMilestone'], ['@projectAdmin'])}
 * on the {@code update} action of the {@code approved} state. Other states are not changed.</p>
 *
 * <ul>
 *   <li>admin member of the task's project can move an approved task to another milestone of the same project</li>
 *   <li>non-admin project member (solver) cannot change the milestone of an approved task</li>
 *   <li>a milestone from another project is rejected ({@code Milestone project does not match})</li>
 * </ul>
 *
 * <p>Generated/modified by AI Kilo Code 7.8.40, used model litellm/google/claude-haiku-5-5</p>
 */
@CompileStatic
class TaskApprovedMilestoneScenarioTest {

    @Delegate
    static ProjectEntityTestBase projectEntityBaseTest = new ProjectEntityTestBase()

    static final String PROJECT_URL = '/pm/project/'
    static final String MILESTONE_URL = '/pm/milestone/'
    static final String TASK_URL = '/pm/task/'
    static final String TASK_PRIORITY_URL = '/pm/task-priority/'
    static final String TASK_TYPE_URL = '/pm/task-type/'
    static final String PROJECT_MEMBER_URL = '/pm/project-member/'

    /** Actor with {@code pm#office}; creates the structure and performs workflow actions. */
    static final String ACTOR = 'ss.pmo'

    /** Project admin member (the only one allowed to change the milestone of an approved task). */
    static final String ADMIN_LOGIN = 'bdm.head'
    /** Plain project member, without admin role. */
    static final String SOLVER_LOGIN = 'sd.sdgmember'
    /** Approver of the task, needed for the complete action. */
    static final String APPROVER_LOGIN = 'sd.head'
    static final String TESTER_LOGIN = 'tester.unq_t'

    @BeforeAll
    static void snapshotLoad() {
        projectEntityBaseTest.init()
        TestContext.withUserAndApp(ACTOR, 'gko', () -> {
            File sqlFile = new File(AbstractBaseTest.getSnapshotRoot(InitDump), 'emptyDump.sql')
            TestSnapshot.reloadTables(sqlFile)
        })
        TestContext.withUserAndApp(ACTOR, 'gko', () -> {
            TestHttp.post('/cache/release', null, [:])
        })
    }

    @Test
    void projectAdminCanChangeMilestoneOfApprovedTask() {
        Map ctx = approvedTaskFixture('Admin change')

        String otherMilestone = createMilestone(ctx.projectId as String, 'Milestone B')
        setMilestone(ctx, ADMIN_LOGIN, otherMilestone)

        assertEquals(otherMilestone, taskMilestone(ctx))
    }

    @Test
    void nonAdminMemberCannotChangeMilestoneOfApprovedTask() {
        Map ctx = approvedTaskFixture('Solver change')
        String before = taskMilestone(ctx)

        String otherMilestone = createMilestone(ctx.projectId as String, 'Milestone C')
        Response response = trySetMilestone(ctx, SOLVER_LOGIN, otherMilestone)

        assertNotEquals(otherMilestone, taskMilestone(ctx),
                "non-admin must not change parentMilestone, response ${response.statusCode()} ${response.asString()}")
        assertEquals(before, taskMilestone(ctx))
    }

    @Test
    void milestoneOfAnotherProjectIsRejectedForAdmin() {
        Map ctx = approvedTaskFixture('Foreign milestone')

        String otherProjectId = createProject('Foreign project')
        String foreignMilestone = createMilestone(otherProjectId, 'Foreign milestone')

        String before = taskMilestone(ctx)
        Response response = trySetMilestone(ctx, ADMIN_LOGIN, foreignMilestone)

        // The milestone of another project is outside the task's project scope, so the reference lookup
        // rejects it before the updatePath rule ('Milestone project does not match') runs.
        assertEquals(400, response.statusCode(),
                "foreign milestone must be rejected, got ${response.statusCode()} ${response.asString()}")
        assertTrue(response.asString().contains('Reference not found for property parentMilestone'),
                "expected reference error for parentMilestone, got ${response.asString()}")
        assertEquals(before, taskMilestone(ctx))
    }

    // ------------------------------------------------------------------
    // Fixture
    // ------------------------------------------------------------------

    /**
     * Project with admin, solver, approver and tester members, two milestones in it, and a task
     * attached to the first milestone that has been moved to {@code approved}.
     */
    private static Map approvedTaskFixture(String prefix) {
        String projectId = createProject("${prefix} Project")

        String adminCode = userCode(ADMIN_LOGIN)
        String solverCode = userCode(SOLVER_LOGIN)
        String approverCode = userCode(APPROVER_LOGIN)
        String testerCode = userCode(TESTER_LOGIN)

        addMember(projectId, userCode(ACTOR), 'solver')
        addMember(projectId, adminCode, 'admin')
        addMember(projectId, solverCode, 'solver')
        addMember(projectId, approverCode, 'approver')
        addMember(projectId, testerCode, 'tester')

        String milestoneA = createMilestone(projectId, "${prefix} Milestone A")

        String taskPriorityCode = TestContext.withUserAndApp(ACTOR, 'gko', () -> {
            List<Map<String, Object>> priorities = TestHttp.getRql(TASK_PRIORITY_URL, 'eq(disabled,false)')
            assertTrue(!priorities.isEmpty(), 'no task priority found')
            priorities.first().code as String
        })
        String taskTypeCode = TestContext.withUserAndApp(ACTOR, 'gko', () -> {
            List<Map<String, Object>> taskTypes = TestHttp.getRql(TASK_TYPE_URL, 'limit(1)')
            assertTrue(!taskTypes.isEmpty(), 'no task type found')
            taskTypes.first().code as String
        })

        String taskId = TestContext.withUserAndApp(ACTOR, 'gko', () -> {
            TestHttp.id(TestHttp.createEntity(TASK_URL, [
                    name        : "${prefix} Task",
                    parentItem  : projectId,
                    parentMilestone: milestoneA,
                    taskPriority: taskPriorityCode,
                    taskType    : taskTypeCode,
                    tester      : testerCode,
                    solver      : solverCode,
                    approver    : approverCode,
            ] as Map<String, Object>))
        })
        assertNotNull(taskId, 'task creation failed')

        Map ctx = [taskId: taskId, projectId: projectId] as Map
        act(ctx, 'startWork', [:])
        complete(ctx)
        act(ctx, 'approve', [:], APPROVER_LOGIN)
        assertEquals('approved', taskState(ctx), 'task must be approved before the milestone change')
        return ctx
    }

    // ------------------------------------------------------------------
    // Actions
    // ------------------------------------------------------------------

    private static String createProject(String name) {
        String companyId = TestContext.withUserAndApp(ACTOR, 'gko', () -> {
            TestHttp.id(TestHttp.createEntity('/pm/company/', [name: "${name} Company"] as Map<String, Object>))
        })
        return TestContext.withUserAndApp(ACTOR, 'gko', () -> {
            TestHttp.id(TestHttp.createEntity(PROJECT_URL, [name: name, customer: companyId] as Map<String, Object>))
        })
    }

    private static String createMilestone(String projectId, String name) {
        return TestContext.withUserAndApp(ACTOR, 'gko', () -> {
            TestHttp.id(TestHttp.createEntity(MILESTONE_URL, [
                    name      : name,
                    parentItem: projectId,
                    startDate : LocalDate.now().toString(),
                    dueDate   : LocalDate.now().plusDays(365).toString(),
            ] as Map<String, Object>))
        })
    }

    /** Sets {@code parentMilestone} through the entity update endpoint as {@code login}; expects success. */
    private static void setMilestone(Map ctx, String login, String milestoneId) {
        Response response = trySetMilestone(ctx, login, milestoneId)
        assertTrue(response.statusCode() in [200, 201],
                "admin update of parentMilestone failed: ${response.statusCode()} ${response.asString()}")
    }

    private static Response trySetMilestone(Map ctx, String login, String milestoneId) {
        String taskUrl = "${TASK_URL}${ctx.taskId}".toString()
        return TestContext.withUserAndApp(login, 'gko', () -> {
            Map current = TestHttp.getEntityMap(taskUrl)
            Map<String, Object> payload = [
                    _revision     : [revisionId: ((Map) current.get('_revision')).get('revisionId')],
                    parentMilestone: milestoneId,
            ] as Map<String, Object>
            return TestHttp.post(taskUrl, null, JsonOutput.toJson(payload), [200, 201, 400, 403, 409, 422, 500])
        })
    }

    private static void complete(Map ctx) {
        String taskUrl = "${TASK_URL}${ctx.taskId}".toString()
        TestContext.withUserAndApp(ACTOR, 'gko', () -> {
            Map current = TestHttp.getEntityMap(taskUrl)
            Map<String, Object> payload = [
                    _revision    : [revisionId: ((Map) current.get('_revision')).get('revisionId')],
                    solutionNote : [text: [content: [[type: 'text', value: 'done']]]],
                    workTimeNote : [text: [content: [[type: 'text', value: 'done']]], workHours: 'PT1H',
                                    workDate: LocalDate.now().toString()],
            ] as Map<String, Object>
            TestHttp.post(taskUrl, null, JsonOutput.toJson(payload), [200, 201])
        })
        act(ctx, 'complete', [:])
    }

    private static void act(Map ctx, String action, Map<String, Object> body, String login = ACTOR) {
        TestContext.withUserAndApp(login, 'gko', () -> {
            Response response = TestHttp.updateWorkflowEntity("${TASK_URL}${ctx.taskId}".toString(), action, body, [200, 201])
            assertTrue(response.statusCode() in [200, 201], "action ${action} failed: ${response.asString()}")
        })
    }

    // ------------------------------------------------------------------
    // Reads and setup helpers
    // ------------------------------------------------------------------

    private static String taskMilestone(Map ctx) {
        return TestContext.withUserAndApp(ACTOR, 'gko', () -> {
            Map entity = TestHttp.getEntityMap("${TASK_URL}${ctx.taskId}".toString())
            Object milestone = entity.get('parentMilestone')
            return milestone instanceof Map ? ((Map) milestone).get('code') as String : milestone as String
        })
    }

    private static String taskState(Map ctx) {
        return TestContext.withUserAndApp(ACTOR, 'gko', () -> {
            Map entity = TestHttp.getEntityMap("${TASK_URL}${ctx.taskId}".toString())
            return ((Map) ((Map) entity.get('workflow')).get('state')).get('code') as String
        })
    }

    private static String userCode(String login) {
        String code = TestContext.withUserAndApp(ACTOR, 'gko', () -> {
            TestContext.getUserCodes([login]).first()
        })
        assertNotNull(code, "user code of ${login} must resolve")
        return code
    }

    /** A project member with the one role flag set; the other flags are written explicitly as the model requires. */
    private static void addMember(String projectId, String userCode, String role) {
        TestContext.withUserAndApp(ACTOR, 'gko', () -> {
            Map<String, Object> body = [
                    project   : projectId,
                    user      : userCode,
                    admin     : role == 'admin',
                    approver  : role == 'approver',
                    tester    : role == 'tester',
                    solver    : role == 'solver',
                    analyst   : false,
                    supervisor: false,
                    salesUser : false,
            ] as Map<String, Object>
            TestHttp.createEntity(PROJECT_MEMBER_URL, body)
        })
    }
}

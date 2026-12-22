// Generated/modified by AI Kilo Code 7.8.40, used model litellm/google/claude-sonnet-5-5
package com.gratex.bl.ai.scenario

import com.gratex.bl.common.ProjectEntityTestBase
import com.gratex.bl.init.InitDump
import com.gratex.bl.test.AbstractBaseTest
import com.gratex.bl.test.TestContext
import com.gratex.bl.test.TestHttp
import com.gratex.bl.test.TestSnapshot
import groovy.transform.CompileStatic
import io.restassured.response.Response

import java.time.LocalDate
import org.junit.jupiter.api.BeforeAll
import org.junit.jupiter.api.Test

import static org.junit.jupiter.api.Assertions.assertEquals
import static org.junit.jupiter.api.Assertions.assertNotNull
import static org.junit.jupiter.api.Assertions.assertTrue

/**
 * End-to-end check of the five task role profiles stored in {@code global.common.notificationProfileTask}
 * (inserted by hand, not created by this test). Each test runs one workflow path and verifies which
 * role received the notification:
 *
 * <pre>
 *   tester    NPR-TSK-T0000000000000001  states [testing]                       startWork -> forTesting
 *   solver    NPR-TSK-S0000000000000001  transitions [taskWorkflow-testing-backToWork]  startWork -> forTesting -> backToWork
 *   analyst   NPR-TSK-A0000000000000001  states [completed]                     startWork -> complete
 *   approver  NPR-TSK-P0000000000000001  states [completed]                     startWork -> complete
 *   admin     NPR-TSK-M0000000000000001  states [canceled]                      startWork -> cancel
 * </pre>
 *
 * <p>The profiles are read from the database, the test never deletes them. Users: each role is held by
 * a different project member, so a record that reaches the wrong role is visible in its {@code users}.</p>
 *
 * <p>Generated/modified by AI Kilo Code 7.8.40, used model litellm/google/claude-sonnet-5-5</p>
 */
@CompileStatic
class TaskRoleProfilesScenarioTest {

    @Delegate
    static ProjectEntityTestBase projectEntityBaseTest = new ProjectEntityTestBase()

    static final String COMPANY_URL = '/pm/company/'
    static final String PROJECT_URL = '/pm/project/'
    static final String TASK_URL = '/pm/task/'
    static final String TASK_PRIORITY_URL = '/pm/task-priority/'
    static final String TASK_TYPE_URL = '/pm/task-type/'
    static final String PROJECT_MEMBER_URL = '/pm/project-member/'
    static final String OUTBOX_URL = '/common/notification-outbox/'

    static final String TESTER_PROFILE = 'NPR-TSK-T0000000000000001'
    static final String SOLVER_PROFILE = 'NPR-TSK-S0000000000000001'
    static final String ANALYST_PROFILE = 'NPR-TSK-A0000000000000001'
    static final String APPROVER_PROFILE = 'NPR-TSK-P0000000000000001'
    static final String ADMIN_PROFILE = 'NPR-TSK-M0000000000000001'

    /** Actor with {@code pm#office}; performs every workflow action. */
    static final String ACTOR = 'ss.pmo'

    /** Member logins, one per role. Each login is present in the local database and in EnvironmentConfig. */
    static final String TESTER_LOGIN = 'tester.unq_t'
    static final String SOLVER_LOGIN = 'sd.sdgmember'
    static final String ANALYST_LOGIN = 'bdm.bdgmember'
    static final String APPROVER_LOGIN = 'sd.head'
    static final String ADMIN_LOGIN = 'bdm.head'

    @BeforeAll
    static void snapshotLoad() {
        projectEntityBaseTest.init()
        TestContext.withUserAndApp(ACTOR, 'gko', () -> {
            File sqlFile = new File(AbstractBaseTest.getSnapshotRoot(InitDump), 'emptyDump.sql')
            TestSnapshot.reloadTables(sqlFile)
        })
        // The five profiles are not created by the test. They are inserted by hand into the table, so they
        // are restored here after the snapshot cleared it, and the application cache is released to see them.
        TestSnapshot.sql.execute(ROLE_PROFILES_SQL)
        TestContext.withUserAndApp(ACTOR, 'gko', () -> {
            TestHttp.post('/cache/release', null, [:])
        })
    }

    /** Insert of the five role profiles, identical to the manual insert of the project. */
    static final String ROLE_PROFILES_SQL = '''
INSERT INTO "global.common.notificationProfileTask"
    (code, name, disabled, "notifyOnSuccess", "notifyOnFailure", "excludeAuthor",
     "_revision_created_date", "_revision_created_user", "_revision_modified_date", "_revision_modified_user",
     "_revision_transactionId", "_revision_revisionId", "_revision_valid", "_revision_caller", data)
VALUES
 ('NPR-TSK-T0000000000000001', 'Tester – forTesting', false, true, false, true,
  now(), 'ss-pmo', now(), 'ss-pmo', gen_random_uuid(), gen_random_uuid(), true, 'db-insert',
  '{"states": ["testing"], "recipientRoles": ["tester"]}'),
 ('NPR-TSK-S0000000000000001', 'Riešiteľ – backToWork z testovania', false, true, false, true,
  now(), 'ss-pmo', now(), 'ss-pmo', gen_random_uuid(), gen_random_uuid(), true, 'db-insert',
  '{"transitions": ["taskWorkflow-testing-backToWork"], "recipientRoles": ["solver"]}'),
 ('NPR-TSK-A0000000000000001', 'Analytik – completed', false, true, false, true,
  now(), 'ss-pmo', now(), 'ss-pmo', gen_random_uuid(), gen_random_uuid(), true, 'db-insert',
  '{"states": ["completed"], "recipientRoles": ["analyst"]}'),
 ('NPR-TSK-P0000000000000001', 'Schvaľovateľ – completed', false, true, false, true,
  now(), 'ss-pmo', now(), 'ss-pmo', gen_random_uuid(), gen_random_uuid(), true, 'db-insert',
  '{"states": ["completed"], "recipientRoles": ["approver"]}'),
 ('NPR-TSK-M0000000000000001', 'Administrátor projektu – canceled', false, true, false, true,
  now(), 'ss-pmo', now(), 'ss-pmo', gen_random_uuid(), gen_random_uuid(), true, 'db-insert',
  '{"states": ["canceled"], "recipientRoles": ["admin"]}')
ON CONFLICT (code) DO NOTHING
'''

    @Test
    void testerProfileNotifiesOnlyTheTesterWhenEnteringTesting() {
        Map ctx = newTask('Tester profile')
        startWork(ctx)
        forTesting(ctx)

        assertRecipients(ctx, TESTER_PROFILE, ['tester'], 'testing')
    }

    @Test
    void solverProfileNotifiesOnlyTheSolverWhenWorkIsSentBack() {
        Map ctx = newTask('Solver profile')
        startWork(ctx)
        forTesting(ctx)
        backToWork(ctx)

        assertRecipients(ctx, SOLVER_PROFILE, ['solver'], 'inProgress')
    }

    @Test
    void analystProfileNotifiesOnlyTheAnalystWhenCompleted() {
        Map ctx = newTask('Analyst profile')
        startWork(ctx)
        complete(ctx)

        assertRecipients(ctx, ANALYST_PROFILE, ['analyst'], 'completed')
    }

    @Test
    void approverProfileNotifiesOnlyTheApproverWhenCompleted() {
        Map ctx = newTask('Approver profile')
        startWork(ctx)
        complete(ctx)

        assertRecipients(ctx, APPROVER_PROFILE, ['approver'], 'completed')
    }

    @Test
    void adminProfileNotifiesOnlyTheProjectAdminWhenCanceled() {
        Map ctx = newTask('Admin profile')
        startWork(ctx)
        cancel(ctx)

        assertRecipients(ctx, ADMIN_PROFILE, ['admin'], 'canceled')
    }

    // ------------------------------------------------------------------
    // Assertions
    // ------------------------------------------------------------------

    /**
     * Exactly one record for the profile, and its recipients are the users of the expected roles.
     * The users are compared by code, so a notification to a user of another role fails the test.
     */
    private static void assertRecipients(Map ctx, String profileCode, List<String> roles, String targetState) {
        List<Map<String, Object>> records = outboxRecords(ctx.taskId as String, profileCode)
        assertEquals(1, records.size(), "profile ${profileCode} must produce exactly one record, got ${records}")

        List<String> expected = roles.collect { String role -> (ctx.codes as Map<String, String>)[role] }
        List<String> users = ((List<String>) records.first().users).sort()
        assertEquals(expected.sort(), users,
                "profile ${profileCode}: notified users ${users} differ from expected ${expected}")
        assertEquals(targetState, records.first().targetState as String,
                'the record must carry the target state of the transition')
    }

    // ------------------------------------------------------------------
    // Setup and workflow helpers
    // ------------------------------------------------------------------

    /**
     * Creates company, project and task, adds one member per role with the matching flag, and assigns the
     * task fields. Returns the task id and the user code of every role.
     */
    private static Map newTask(String prefix) {
        Map<String, String> codes = [:] as Map<String, String>
        codes.tester = userCode(TESTER_LOGIN)
        codes.solver = userCode(SOLVER_LOGIN)
        codes.analyst = userCode(ANALYST_LOGIN)
        codes.approver = userCode(APPROVER_LOGIN)
        codes.admin = userCode(ADMIN_LOGIN)

        String companyId = TestContext.withUserAndApp(ACTOR, 'gko', () -> {
            TestHttp.id(TestHttp.createEntity(COMPANY_URL, [name: "${prefix} Company"] as Map<String, Object>))
        })
        String projectId = TestContext.withUserAndApp(ACTOR, 'gko', () -> {
            TestHttp.id(TestHttp.createEntity(PROJECT_URL, [name: "${prefix} Project", customer: companyId] as Map<String, Object>))
        })

        // the actor records the work of complete, so it must be a project member as well
        addMember(projectId, userCode(ACTOR), 'solver')
        addMember(projectId, codes.tester, 'tester')
        addMember(projectId, codes.solver, 'solver')
        addMember(projectId, codes.analyst, 'analyst')
        addMember(projectId, codes.approver, 'approver')
        addMember(projectId, codes.admin, 'admin')

        String taskPriorityCode = TestContext.withUserAndApp(ACTOR, 'gko', () -> {
            List<Map<String, Object>> priorities = TestHttp.getRql(TASK_PRIORITY_URL, 'eq(disabled,false)')
            assert !priorities.isEmpty(), 'no task priority found'
            priorities.first().code as String
        })
        String taskTypeCode = TestContext.withUserAndApp(ACTOR, 'gko', () -> {
            List<Map<String, Object>> taskTypes = TestHttp.getRql(TASK_TYPE_URL, 'limit(1)')
            assert !taskTypes.isEmpty(), 'no task type found'
            taskTypes.first().code as String
        })

        String taskId = TestContext.withUserAndApp(ACTOR, 'gko', () -> {
            TestHttp.id(TestHttp.createEntity(TASK_URL, [
                    name        : "${prefix} Task",
                    parentItem  : projectId,
                    taskPriority: taskPriorityCode,
                    taskType    : taskTypeCode,
                    tester      : codes.tester,
                    solver      : codes.solver,
                    analyst     : codes.analyst,
                    approver    : codes.approver,
            ] as Map<String, Object>))
        })
        assertNotNull(taskId, 'task creation failed')
        return [taskId: taskId, codes: codes] as Map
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
                    analyst   : role == 'analyst',
                    supervisor: false,
                    salesUser : false,
            ] as Map<String, Object>
            TestHttp.createEntity(PROJECT_MEMBER_URL, body)
        })
    }

    private static void startWork(Map ctx) {
        act(ctx, 'startWork', [:])
    }

    private static void forTesting(Map ctx) {
        act(ctx, 'forTesting', [tester: (ctx.codes as Map<String, String>).tester])
    }

    private static void backToWork(Map ctx) {
        act(ctx, 'backToWork', [:])
    }

    /**
     * {@code complete} requires the solution note and the work time note (the field the workflow calls
     * {@code work}), written before the action as {@code TaskConstructionTest} does.
     */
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
            TestHttp.post(taskUrl, null, groovy.json.JsonOutput.toJson(payload), [200, 201])
        })
        act(ctx, 'complete', [:])
    }

    private static void cancel(Map ctx) {
        act(ctx, 'cancel', [:])
    }

    private static void act(Map ctx, String action, Map<String, Object> body) {
        TestContext.withUserAndApp(ACTOR, 'gko', () -> {
            Response response = TestHttp.updateWorkflowEntity("${TASK_URL}${ctx.taskId}".toString(), action, body, [200, 201])
            assertTrue(response.statusCode() in [200, 201], "action ${action} failed: ${response.asString()}")
        })
    }

    private static List<Map<String, Object>> outboxRecords(String taskId, String profileCode) {
        return TestContext.withUserAndApp(ACTOR, 'gko', () -> {
            TestHttp.getRql(OUTBOX_URL, "and(eq(entityId,${taskId}),eq(profile,${profileCode}))")
        })
    }
}

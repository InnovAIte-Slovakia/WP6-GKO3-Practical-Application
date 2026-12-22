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
import org.junit.jupiter.api.BeforeAll
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test

import static org.junit.jupiter.api.Assertions.assertEquals
import static org.junit.jupiter.api.Assertions.assertNotNull
import static org.junit.jupiter.api.Assertions.assertTrue

/**
 * End-to-end scenario of the allowed set: an administrator defines a task profile, a user removes
 * an allowed state and transition by an override, and the workflow then produces notifications only
 * for what the user kept on.
 *
 * <p>Profile {@code states: [inProgress]}, {@code transitions: [startWork, forTesting]}. The override
 * removes the state {@code inProgress} and the transition {@code startWork}. Then:</p>
 * <ul>
 *   <li>{@code startWork} (enters {@code inProgress}) produces no record for the profile,</li>
 *   <li>{@code forTesting} (enters {@code testing}, a transition the user kept) produces exactly one.</li>
 * </ul>
 * <p>Removing the state alone is not enough for {@code startWork}, because the transition still matches,
 * so the override removes both. The test checks that both removals take effect.</p>
 *
 * <p>Generated/modified by AI Kilo Code 7.8.40, used model litellm/google/claude-sonnet-5-5</p>
 */
@CompileStatic
class NotificationOverrideFlowScenarioTest {

    @Delegate
    static ProjectEntityTestBase projectEntityBaseTest = new ProjectEntityTestBase()

    static final String COMPANY_URL = '/pm/company/'
    static final String PROJECT_URL = '/pm/project/'
    static final String TASK_URL = '/pm/task/'
    static final String TASK_PRIORITY_URL = '/pm/task-priority/'
    static final String TASK_TYPE_URL = '/pm/task-type/'
    static final String PROFILE_URL = '/common/notification-profile-task/'
    static final String OVERRIDE_URL = '/common/notification-override/'
    static final String OUTBOX_URL = '/common/notification-outbox/'
    static final String PROJECT_MEMBER_URL = '/pm/project-member/'

    static final String START_WORK = 'taskWorkflow-initial-startWork'
    static final String FOR_TESTING = 'taskWorkflow-inProgress-forTesting'

    /** Fixed login with the {@code pm#office} token, same as the other notification scenarios. */
    static final String ACTOR = 'ss.pmo'

    @BeforeAll
    static void snapshotLoad() {
        projectEntityBaseTest.init()
        TestContext.withUserAndApp(ACTOR, 'gko', () -> {
            File sqlFile = new File(AbstractBaseTest.getSnapshotRoot(InitDump), 'emptyDump.sql')
            TestSnapshot.reloadTables(sqlFile)
            TestHttp.post('/cache/release', null, [:])
        })
    }

    /** Profiles and overrides of an earlier method must not match this method's task. */
    @BeforeEach
    void cleanNotificationProfiles() {
        TestSnapshot.sql.execute('DELETE FROM "public"."global.common.notificationOverride"')
        TestSnapshot.sql.execute('DELETE FROM "public"."global.common.notificationProfileTask"')
    }

    @Test
    void userOverrideSuppressesRemovedStateAndTransitionButKeepsTheRest() {
        String userCode = actorUserCode()
        String profileCode = createProfile('Override flow', [
                states       : ['inProgress'],
                transitions  : [START_WORK, FOR_TESTING],
                recipients   : [userCode],
                excludeAuthor: false,
        ])
        createOverride(profileCode, [
                removeStates     : ['inProgress'],
                removeTransitions: [START_WORK],
        ])

        String taskId = createTask('Override Flow', userCode)

        // startWork enters inProgress: the state and the transition are both removed by the user
        startWork(taskId)
        assertEquals(0, outboxRecords(taskId, profileCode).size(),
                'the user removed the state and the transition, so startWork must not notify')

        // forTesting is a transition the user kept, and it enters testing, which the user did not remove
        forTesting(taskId, userCode)
        List<Map<String, Object>> records = outboxRecords(taskId, profileCode)
        assertEquals(1, records.size(), "forTesting must notify exactly once, got ${records}")
        assertEquals('testing', records.first().targetState as String)
    }

    /**
     * A muted override switches the whole profile off for the user: no transition of the profile
     * produces a record for that user, even one whose state and transition are still allowed.
     */
    @Test
    void mutedOverrideSuppressesEveryTransitionOfTheProfile() {
        String userCode = actorUserCode()
        String profileCode = createProfile('Override muted', [
                states       : ['inProgress'],
                transitions  : [START_WORK, FOR_TESTING],
                recipients   : [userCode],
                excludeAuthor: false,
        ])
        createOverride(profileCode, [muted: true])

        String taskId = createTask('Override Muted', userCode)

        startWork(taskId)
        forTesting(taskId, userCode)

        assertEquals(0, outboxRecords(taskId, profileCode).size(),
                'a muted override must suppress every transition of the profile for the user')
    }

    /**
     * A profile restricted to the role tester: entering {@code testing} notifies the tester and nobody
     * else, even though the same project has an admin and a solver member.
     *
     * <p>The recipients of the record are read from {@code users} (the codes before they are translated
     * to e-mail addresses), because in the local database every user has the same address.</p>
     */
    @Test
    void profileForTesterRoleNotifiesOnlyTheTester() {
        String testerCode = actorUserCode()
        String profileCode = createProfile('Tester only', [
                states        : ['testing'],
                recipientRoles: ['tester'],
                excludeAuthor : false,
        ])

        String taskId = createTask('Tester Only', testerCode)
        startWork(taskId)
        forTesting(taskId, testerCode)

        List<Map<String, Object>> records = outboxRecords(taskId, profileCode)
        assertEquals(1, records.size(), "entering testing must notify once, got ${records}")
        assertEquals('testing', records.first().targetState as String)
        List<String> users = (List<String>) records.first().users
        assertEquals([testerCode], users, 'only the tester is notified')
    }

    // ------------------------------------------------------------------
    // Helpers
    // ------------------------------------------------------------------

    private static String actorUserCode() {
        String code = TestContext.withUserAndApp(ACTOR, 'gko', () -> {
            TestContext.getUserCodes([ACTOR]).first()
        })
        assertNotNull(code, 'user code of the actor should be resolved')
        return code
    }

    private static String createTask(String prefix, String userCode) {
        String companyId = TestContext.withUserAndApp(ACTOR, 'gko', () -> {
            TestHttp.id(TestHttp.createEntity(COMPANY_URL, [name: "${prefix} Company"] as Map<String, Object>))
        })
        String projectId = TestContext.withUserAndApp(ACTOR, 'gko', () -> {
            TestHttp.id(TestHttp.createEntity(PROJECT_URL, [name: "${prefix} Project", customer: companyId] as Map<String, Object>))
        })
        // forTesting requires a tester, and the tester must be a member of the project
        TestContext.withUserAndApp(ACTOR, 'gko', () -> {
            TestHttp.createEntity(PROJECT_MEMBER_URL, [
                    project   : projectId,
                    user      : userCode,
                    admin     : false,
                    approver  : false,
                    tester    : true,
                    solver    : false,
                    analyst   : false,
                    supervisor: false,
                    salesUser : false,
            ] as Map<String, Object>)
        })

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
            ] as Map<String, Object>))
        })
        assertNotNull(taskId, 'task creation failed')
        return taskId
    }

    private static String createProfile(String name, Map<String, Object> body) {
        return TestContext.withUserAndApp(ACTOR, 'gko', () -> {
            Map<String, Object> payload = new LinkedHashMap<>()
            payload.put('name', name)
            payload.putAll(body)
            TestHttp.id(TestHttp.createEntity(PROFILE_URL, payload))
        })
    }

    private static void createOverride(String profileCode, Map<String, Object> body) {
        TestContext.withUserAndApp(ACTOR, 'gko', () -> {
            Map<String, Object> payload = new LinkedHashMap<>()
            payload.put('name', 'Override flow')
            payload.put('subjectType', 'USER')
            payload.put('profileType', 'notificationProfileTask')
            payload.put('profile', profileCode)
            payload.putAll(body)
            Response response = TestHttp.createEntity(OVERRIDE_URL, payload)
            assertNotNull(TestHttp.id(response), 'override creation failed')
        })
    }

    private static void startWork(String taskId) {
        TestContext.withUserAndApp(ACTOR, 'gko', () -> {
            TestHttp.updateWorkflowEntity("${TASK_URL}${taskId}", 'startWork', [:])
        })
    }

    /** The action requires the tester, the actor is the tester of the test task. */
    private static void forTesting(String taskId, String testerCode) {
        TestContext.withUserAndApp(ACTOR, 'gko', () -> {
            TestHttp.updateWorkflowEntity("${TASK_URL}${taskId}", 'forTesting', [tester: testerCode] as Map<String, Object>)
        })
    }

    private static List<Map<String, Object>> outboxRecords(String taskId, String profileCode) {
        return TestContext.withUserAndApp(ACTOR, 'gko', () -> {
            TestHttp.getRql(OUTBOX_URL, "and(eq(entityId,${taskId}),eq(profile,${profileCode}))")
        })
    }
}

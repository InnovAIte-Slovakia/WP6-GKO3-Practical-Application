// Generated/modified by AI Kilo Code 7.8.40, used model litellm/deepseek-v4.1-flash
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
import org.slf4j.Logger
import org.slf4j.LoggerFactory

import static org.junit.jupiter.api.Assertions.assertEquals
import static org.junit.jupiter.api.Assertions.assertFalse
import static org.junit.jupiter.api.Assertions.assertNotNull
import static org.junit.jupiter.api.Assertions.assertTrue

/**
 * End-to-end scenario of the notification debug mode on a real database and a running application.
 * When the global delivery mode is DEBUG, the dispatcher stores the notification in the debug table
 * instead of sending an e-mail, and it stores it even when the recipient has no e-mail address, so a
 * single tester can verify every notification without owning a mailbox.
 */
@CompileStatic
class NotificationDebugModeScenarioTest {

    @Delegate
    static ProjectEntityTestBase projectEntityBaseTest = new ProjectEntityTestBase()

    private static final Logger log = LoggerFactory.getLogger(NotificationDebugModeScenarioTest)

    static final String COMPANY_URL = '/pm/company/'
    static final String PROJECT_URL = '/pm/project/'
    static final String TASK_URL = '/pm/task/'
    static final String TASK_PRIORITY_URL = '/pm/task-priority/'
    static final String TASK_TYPE_URL = '/pm/task-type/'
    static final String PROFILE_URL = '/common/notification-profile-task/'
    static final String OUTBOX_URL = '/common/notification-outbox/'
    static final String SETTINGS_URL = '/common/notification-settings/'
    static final String DEBUG_URL = '/common/notification-debug/'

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

    @BeforeEach
    void cleanNotificationData() {
        TestSnapshot.sql.execute('DELETE FROM "public"."global.common.notificationProfileTask"')
        TestSnapshot.sql.execute('DELETE FROM "public"."global.common.notificationOutbox"')
        TestSnapshot.sql.execute('DELETE FROM "public"."global.common.notificationDebug"')
        TestSnapshot.sql.execute('DELETE FROM "public"."global.common.notificationSettings"')
    }

    @Test
    void debugModeStoresTheNotificationInsteadOfSendingEmail() {
        setDeliveryMode('DEBUG')

        String taskId = createTask('Notification Debug Mode')
        // A recipient without any e-mail address: the notification is aimed at this user, so it must
        // still reach the debug table with the user identifier even though recipients stays empty.
        String profileCode = createProfile('Debug in progress', [
                states       : ['inProgress'],
                recipients   : ['no-such-user'],
                excludeAuthor: false,
        ])

        startWork(taskId)

        Map<String, Object> outbox = waitForOutboxStatus(taskId, profileCode, 'DEBUG')
        assertEquals(['no-such-user'], stringList(outbox.users), 'the target users must be kept in the outbox')
        assertEquals([], stringList(outbox.recipients), 'no e-mail address is resolved for the unknown user')

        String outboxCode = outbox.code as String
        Map<String, Object> debug = waitForDebugRecord(outboxCode)
        assertEquals(outboxCode, debug.outboxCode as String, 'the debug row mirrors the outbox record')
        assertEquals(['no-such-user'], stringList(debug.users), 'the debug row must name the target user')
        assertEquals([], stringList(debug.recipients), 'no recipients were resolved')
        assertFalse((debug.subject as String).isEmpty(), 'the debug row must hold the rendered subject')
        assertFalse((debug.text as String).isEmpty(), 'the debug row must hold the rendered e-mail body')
        assertNotNull(debug.mailFrom, 'the debug row must hold the sender that would have been used')
        log.info('Debug record {} stored for outbox {} without sending an e-mail', debug.code, outboxCode)
    }

    @Test
    void emailModeIsUnaffectedByTheDebugFlag() {
        setDeliveryMode('EMAIL')

        String taskId = createTask('Notification Email Mode')
        String profileCode = createProfile('Email in progress', [
                states       : ['inProgress'],
                recipients   : ['adam@example.com'],
                excludeAuthor: false,
        ])

        startWork(taskId)

        Map<String, Object> outbox = waitForOutboxStatus(taskId, profileCode, ['SENT', 'FAILED', 'PENDING'])
        assertTrue(stringList(outbox.recipients).contains('adam@example.com'), 'e-mail mode keeps the resolved recipient')
    }

    // ------------------------------------------------------------------
    // Helpers
    // ------------------------------------------------------------------

    private static void setDeliveryMode(String mode) {
        TestContext.withUserAndApp(ACTOR, 'gko', () -> {
            TestHttp.createEntity(SETTINGS_URL, [deliveryMode: mode] as Map<String, Object>)
        })
    }

    private static String createTask(String prefix) {
        String companyId = TestContext.withUserAndApp(ACTOR, 'gko', () -> {
            Response response = TestHttp.createEntity(COMPANY_URL, [name: "${prefix} Company"] as Map<String, Object>)
            TestHttp.id(response)
        })
        String projectId = TestContext.withUserAndApp(ACTOR, 'gko', () -> {
            Response response = TestHttp.createEntity(PROJECT_URL, [name: "${prefix} Project", customer: companyId] as Map<String, Object>)
            TestHttp.id(response)
        })
        String taskPriorityCode = TestContext.withUserAndApp(ACTOR, 'gko', () -> {
            TestHttp.getRql(TASK_PRIORITY_URL, 'eq(disabled,false)').first().code as String
        })
        String taskTypeCode = TestContext.withUserAndApp(ACTOR, 'gko', () -> {
            TestHttp.getRql(TASK_TYPE_URL, 'limit(1)').first().code as String
        })
        String taskId = TestContext.withUserAndApp(ACTOR, 'gko', () -> {
            Response response = TestHttp.createEntity(TASK_URL, [
                    name        : "${prefix} Task",
                    parentItem  : projectId,
                    taskPriority: taskPriorityCode,
                    taskType    : taskTypeCode,
            ] as Map<String, Object>)
            TestHttp.id(response)
        })
        log.info('Created company {} -> project {} -> task {}', companyId, projectId, taskId)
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

    private static void startWork(String taskId) {
        TestContext.withUserAndApp(ACTOR, 'gko', () -> {
            TestHttp.updateWorkflowEntity("${TASK_URL}${taskId}", 'startWork', [:])
        })
    }

    private static List<Map<String, Object>> outboxRecords(String taskId, String profileCode) {
        return TestContext.withUserAndApp(ACTOR, 'gko', () -> {
            TestHttp.getRql(OUTBOX_URL, "and(eq(entityId,${taskId}),eq(profile,${profileCode}))")
        })
    }

    private static Map<String, Object> waitForOutboxStatus(String taskId, String profileCode, Object wanted) {
        List<String> wantedStatuses = wanted instanceof List ? (List<String>) wanted : [String.valueOf(wanted)]
        long deadline = System.currentTimeMillis() + 30_000L
        while (System.currentTimeMillis() < deadline) {
            List<Map<String, Object>> records = outboxRecords(taskId, profileCode)
            if (!records.isEmpty()) {
                Map<String, Object> record = records.first()
                if (wantedStatuses.contains(record.status as String))
                    return record
            }
            Thread.sleep(1000L)
        }
        throw new AssertionError((Object) ("outbox record for ${taskId}/${profileCode} never reached status ${wantedStatuses}"))
    }

    private static Map<String, Object> waitForDebugRecord(String outboxCode) {
        long deadline = System.currentTimeMillis() + 30_000L
        while (System.currentTimeMillis() < deadline) {
            List<Map<String, Object>> records = TestContext.withUserAndApp(ACTOR, 'gko', () -> {
                TestHttp.getRql(DEBUG_URL, "eq(outboxCode,${outboxCode})")
            })
            if (!records.isEmpty())
                return records.first()
            Thread.sleep(1000L)
        }
        throw new AssertionError((Object) ("no debug record for outbox ${outboxCode}"))
    }

    private static List<String> stringList(Object value) {
        if (value == null)
            return []
        if (value instanceof Iterable)
            return ((Iterable) value).collect { Object item -> String.valueOf(item) }
        return [String.valueOf(value)]
    }
}

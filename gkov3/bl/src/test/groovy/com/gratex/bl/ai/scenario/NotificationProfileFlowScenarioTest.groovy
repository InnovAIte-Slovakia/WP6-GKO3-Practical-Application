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
 * End-to-end scenario of the notification profile path on a real database and a running application:
 * a task transition enters a state selected by a task notification profile and the collector writes
 * exactly one outbox record for that profile.
 *
 * <p>The test also covers the two facts that the unit tests cannot prove:</p>
 * <ul>
 *   <li>a recipient entered as a user code is translated to the user's e-mail address by the collector
 *   (the code travels through the profile function and the e-mail repository),</li>
 *   <li>a profile whose trigger does not match the transition produces no record.</li>
 * </ul>
 *
 * <p>The dispatcher may change the record from {@code PENDING} to {@code SENT} immediately, so the
 * test accepts both statuses and never waits for {@code PENDING}.</p>
 *
 * <p>Generated/modified by AI Kilo Code 7.8.40, used model litellm/deepseek-v4.1-flash</p>
 */
@CompileStatic
class NotificationProfileFlowScenarioTest {

    @Delegate
    static ProjectEntityTestBase projectEntityBaseTest = new ProjectEntityTestBase()

    private static final Logger log = LoggerFactory.getLogger(NotificationProfileFlowScenarioTest)

    static final String COMPANY_URL = '/pm/company/'
    static final String PROJECT_URL = '/pm/project/'
    static final String TASK_URL = '/pm/task/'
    static final String TASK_PRIORITY_URL = '/pm/task-priority/'
    static final String TASK_TYPE_URL = '/pm/task-type/'
    static final String PROFILE_URL = '/common/notification-profile-task/'
    static final String OUTBOX_URL = '/common/notification-outbox/'

    /**
     * A fixed login with the {@code pm#office} token: it may write profiles and start work.
     * A random user cannot be used because the local database no longer contains every login the
     * test environment configuration lists, and resolving a role queries {@code environment/info}
     * for all of them.
     */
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

    /**
     * Removes the task profiles left by an earlier test method, because each test creates its own
     * profile and a leftover profile would match the next task as well. Outbox records are kept on
     * purpose: the dispatcher runs asynchronously and every produced notification must survive long
     * enough to be delivered, and the test queries them per profile and task anyway.
     */
    @BeforeEach
    void cleanNotificationProfiles() {
        TestSnapshot.sql.execute('DELETE FROM "public"."global.common.notificationProfileTask"')
    }

    @Test
    void profileMatchingTheEnteredStateWritesExactlyOneOutboxRecord() {
        String expectedEmail = expectedEmailOfTheActor()
        String taskId = createTask('Notification Profile Match')
        String profileCode = createProfile('Task enters inProgress', [
                states    : ['inProgress'],
                recipients: [expectedEmail],
        ])

        startWork(taskId)

        List<Map<String, Object>> records = outboxRecords(taskId, profileCode)
        assertEquals(1, records.size(),
                "exactly one outbox record expected for profile ${profileCode} and task ${taskId}")

        Map<String, Object> record = records.first()
        assertEquals(profileCode, record.profile as String, 'record should belong to the created profile')
        assertEquals('inProgress', record.targetState as String, 'record should carry the target state')
        // The dispatcher may already have processed the record. A local environment without an SMTP
        // server makes it FAILED; delivery itself is the subject of the dispatcher step, not of this test.
        assertTrue(record.status in ['PENDING', 'SENT', 'FAILED'], "unexpected status ${record.status}")
        assertEquals('SUCCESS', record.outcome as String, 'the transition itself succeeded')
        assertNotNull(record.subject, 'record should have a rendered subject')
        assertFalse((record.subject as String).isEmpty(), 'subject should not be empty')
        assertTrue(recipientsOf(record).contains(expectedEmail),
                "recipients should contain ${expectedEmail} but were ${record.recipients}")
        log.info('Profile {} produced outbox record {} for task {}', profileCode, record.code, taskId)
    }

    @Test
    void recipientEnteredAsUserCodeIsTranslatedToTheEmailAddress() {
        String actor = ACTOR
        String expectedEmail = expectedEmailOfTheActor()
        String userCode = TestContext.withUserAndApp(actor, 'gko', () -> {
            TestContext.getUserCodes([actor]).first()
        })
        assertNotNull(userCode, 'user code of the actor should be resolved')

        String taskId = createTask('Notification Code Translation')
        // The author of the transition is excluded by default; a profile that deliberately notifies the
        // author therefore has excludeAuthor=false so the code reaches the e-mail resolution.
        String profileCode = createProfile('Task notifies a user by code', [
                states       : ['inProgress'],
                recipients   : [userCode],
                excludeAuthor: false,
        ])

        startWork(taskId)

        List<Map<String, Object>> records = outboxRecords(taskId, profileCode)
        assertEquals(1, records.size(),
                "exactly one outbox record expected for profile ${profileCode} and task ${taskId}")
        List<String> recipients = recipientsOf(records.first())
        assertTrue(recipients.contains(expectedEmail),
                "user code ${userCode} should be translated to ${expectedEmail} but recipients were ${recipients}")
        assertFalse(recipients.contains(userCode), 'the raw user code must not stay in the recipients')
        log.info('User code {} was translated to {} for task {}', userCode, recipients, taskId)
    }

    @Test
    void profileForAnotherStateProducesNoRecord() {
        String taskId = createTask('Notification Profile Mismatch')
        String profileCode = createProfile('Task canceled', [
                states    : ['canceled'],
                recipients: [expectedEmailOfTheActor()],
        ])

        startWork(taskId)

        List<Map<String, Object>> records = outboxRecords(taskId, profileCode)
        assertTrue(records.isEmpty(),
                "no outbox record expected for profile ${profileCode} on a task entering inProgress, got ${records}")
    }

    // ------------------------------------------------------------------
    // Helpers
    // ------------------------------------------------------------------

    /**
     * Reads the actor's e-mail from the user endpoint instead of hardcoding it. The local database
     * currently rewrites every address to one value, but the test must also work on a clean database
     * or on another configured environment.
     */
    private static String expectedEmailOfTheActor() {
        return TestContext.withUserAndApp(ACTOR, 'gko', () -> {
            List<Map<String, Object>> users = TestHttp.getRql('/security/user/', "in(login,(${ACTOR}))&select(email)")
            assert !users.isEmpty(), "user ${ACTOR} not found"
            users.first().email as String
        })
    }

    private static String createTask(String prefix) {
        String companyId = TestContext.withUserAndApp(
                ACTOR, 'gko', () -> {
            Response response = TestHttp.createEntity(COMPANY_URL, [
                    name: "${prefix} Company",
            ] as Map<String, Object>)
            TestHttp.id(response)
        })
        assertNotNull(companyId, 'company creation failed')

        String projectId = TestContext.withUserAndApp(
                ACTOR, 'gko', () -> {
            Response response = TestHttp.createEntity(PROJECT_URL, [
                    name    : "${prefix} Project",
                    customer: companyId,
            ] as Map<String, Object>)
            TestHttp.id(response)
        })
        assertNotNull(projectId, 'project creation failed')

        String taskPriorityCode = TestContext.withUserAndApp(
                ACTOR, 'gko', () -> {
            List<Map<String, Object>> priorities = TestHttp.getRql(TASK_PRIORITY_URL, 'eq(disabled,false)')
            assert !priorities.isEmpty(), 'no task priority found - at least one taskPriority is required'
            priorities.first().code as String
        })

        String taskTypeCode = TestContext.withUserAndApp(
                ACTOR, 'gko', () -> {
            List<Map<String, Object>> taskTypes = TestHttp.getRql(TASK_TYPE_URL, 'limit(1)')
            assert !taskTypes.isEmpty(), 'no task type found - a taskType is required'
            taskTypes.first().code as String
        })

        String taskId = TestContext.withUserAndApp(
                ACTOR, 'gko', () -> {
            Response response = TestHttp.createEntity(TASK_URL, [
                    name        : "${prefix} Task",
                    parentItem  : projectId,
                    taskPriority: taskPriorityCode,
                    taskType    : taskTypeCode,
            ] as Map<String, Object>)
            TestHttp.id(response)
        })
        assertNotNull(taskId, 'task creation failed')
        log.info('Created company {} -> project {} -> task {}', companyId, projectId, taskId)
        return taskId
    }

    private static String createProfile(String name, Map<String, Object> body) {
        return TestContext.withUserAndApp(ACTOR, 'gko', () -> {
            Map<String, Object> payload = new LinkedHashMap<>()
            payload.put('name', name)
            payload.putAll(body)
            Response response = TestHttp.createEntity(PROFILE_URL, payload)
            TestHttp.id(response)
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

    private static List<String> recipientsOf(Map<String, Object> record) {
        Object recipients = record.recipients
        return recipients == null ? [] : (List<String>) recipients
    }
}

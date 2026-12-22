// Generated/modified by AI Kilo, used model litellm/google/claude-sonnet-4-6
package com.gratex.bl.ai.scenario

import com.gratex.bl.CommonValidationExceptions
import com.gratex.bl.common.TestBase
import com.gratex.bl.gko.ProjectWorkflow
import com.gratex.bl.init.InitDump
import com.gratex.bl.repository.type.LocalizedString
import com.gratex.bl.test.TestContext
import com.gratex.bl.test.TestHttp
import com.gratex.bl.test.TestSnapshot
import groovy.transform.CompileStatic
import io.restassured.response.Response
import org.junit.jupiter.api.BeforeAll
import org.junit.jupiter.api.Test
import org.slf4j.Logger
import org.slf4j.LoggerFactory

import static org.junit.jupiter.api.Assertions.assertEquals
import static org.junit.jupiter.api.Assertions.assertNotNull
import static org.junit.jupiter.api.Assertions.assertTrue

/**
 * Scenario test: a project cannot be closed while it has an open task.
 *  1. Create a company, a project and a task under the project (task state initial)
 *  2. Close the project from inProgress -> rejected with 400 and the open task code in the message
 *  3. Move the project to supported, close it again -> rejected with 400 (rule is wired on both transitions)
 *  4. Cancel the task (initial -> canceled, no longer open)
 *  5. Close the project from supported -> accepted, project state is closed
 */
@CompileStatic
class ProjectCloseOpenTasksScenarioTest {

    private static final TestBase BASE_TEST = new TestBase()

    private static final Logger LOG = LoggerFactory.getLogger(ProjectCloseOpenTasksScenarioTest)

    private static final String COMPANY_URL = '/pm/company/'
    private static final String PROJECT_URL = '/pm/project/'
    private static final String TASK_URL = '/pm/task/'
    private static final String TASK_PRIORITY_URL = '/pm/task-priority/'

    private static final String ROLE_SS_PMO = 'SS_PMO'
    private static final String APP_GKO = 'gko'

    private static final List<String> CLOSE_ERROR_MESSAGES = [
            'Project nie je možné uzavrieť, skontrolujte otvorené úlohy',
            'Project cannot be closed, check open tasks',
    ]

    @BeforeAll
    static void setupTest() {
        BASE_TEST.init()
        TestContext.withUserAndApp(TestContext.getRandomUserInRole(ROLE_SS_PMO), APP_GKO, () -> {
            File sqlFile = new File(BASE_TEST.getSnapshotRoot(InitDump), 'emptyDump.sql')
            TestSnapshot.reloadTables(sqlFile)
            TestHttp.post('/cache/release', null, [:])
        })
    }

    @Test
    void projectWithOpenTaskCannotBeClosed() {
        String companyId = createCompany()
        String projectId = createProject(companyId)
        String taskId = createTask(projectId)

        assertEquals('initial', taskState(taskId),
                'Task must be in the initial state (an open state) before closing the project')

        assertCloseRejected(projectId, taskId)
        assertEquals('inProgress', projectState(projectId), 'Rejected close must keep the project inProgress')

        TestContext.withUserAndApp(TestContext.getRandomUserInRole(ROLE_SS_PMO), APP_GKO, () -> {
            TestHttp.updateWorkflowEntity("${PROJECT_URL}${projectId}", 'toSupported', [:])
        })
        assertEquals('supported', projectState(projectId), 'Project must be in the supported state')

        assertCloseRejected(projectId, taskId)
        assertEquals('supported', projectState(projectId), 'Rejected close must keep the project supported')

        TestContext.withUserAndApp(TestContext.getRandomUserInRole(ROLE_SS_PMO), APP_GKO, () -> {
            TestHttp.updateWorkflowEntity("${TASK_URL}${taskId}", 'cancel', [:])
        })
        assertEquals('canceled', taskState(taskId), 'Task must be canceled before the project is closed')

        TestContext.withUserAndApp(TestContext.getRandomUserInRole(ROLE_SS_PMO), APP_GKO, () -> {
            TestHttp.updateWorkflowEntity("${PROJECT_URL}${projectId}", 'close', [:])
        })
        assertEquals('closed', projectState(projectId), 'Project must be closed once no task is open')
        LOG.info('Project {} closed after task {} was canceled', projectId, taskId)
    }

    @Test
    void ruleCoversAllOpenTaskStates() {
        assertEquals(['initial', 'inProgress', 'testing'], ProjectWorkflow.OPEN_TASK_STATES,
                'Close rule must treat initial, inProgress and testing tasks as open')
    }

    @Test
    void closeErrorMessageIsLocalized() {
        LocalizedString message = CommonValidationExceptions.PROJECT_HAS_OPEN_TASKS.message
        assertEquals('Project nie je možné uzavrieť, skontrolujte otvorené úlohy: {0}', message.localized['sk'],
                'Slovak close error message must match the requested wording')
        assertEquals('Project cannot be closed, check open tasks: {0}', message.localized['en'],
                'English close error message must match the requested wording')
    }

    private static void assertCloseRejected(String projectId, String taskId) {
        Response response = TestContext.withUserAndApp(TestContext.getRandomUserInRole(ROLE_SS_PMO), APP_GKO, () -> {
            TestHttp.updateWorkflowEntity("${PROJECT_URL}${projectId}", 'close', [:], 400)
        })
        String message = response.asString()
        assertTrue(CLOSE_ERROR_MESSAGES.any { String prefix -> message.contains(prefix) },
                "Close error must say the project cannot be closed, got: ${message}")
        assertTrue(message.contains(taskId),
                "Close error must list the open task ${taskId}, got: ${message}")
        LOG.info('Close rejected as expected: {}', message)
    }

    private static String createCompany() {
        return TestContext.withUserAndApp(TestContext.getRandomUserInRole(ROLE_SS_PMO), APP_GKO, () -> {
            Response response = TestHttp.createEntity(COMPANY_URL, [name: 'Close Test Company'] as Map<String, Object>)
            TestHttp.id(response)
        })
    }

    private static String createProject(String companyId) {
        return TestContext.withUserAndApp(TestContext.getRandomUserInRole(ROLE_SS_PMO), APP_GKO, () -> {
            Response response = TestHttp.createEntity(PROJECT_URL,
                    [name: 'Close Test Project', customer: companyId] as Map<String, Object>)
            TestHttp.id(response)
        })
    }

    private static String createTask(String projectId) {
        String taskPriorityCode = TestContext.withUserAndApp(TestContext.getRandomUserInRole(ROLE_SS_PMO), APP_GKO, () -> {
            List<Map<String, Object>> priorities = TestHttp.getRql(TASK_PRIORITY_URL, 'eq(disabled,false)')
            assertTrue(!priorities.isEmpty(), 'No task priority found in the test environment')
            priorities.first().code as String
        })
        assertNotNull(taskPriorityCode, 'taskPriority code is required')

        return TestContext.withUserAndApp(TestContext.getRandomUserInRole(ROLE_SS_PMO), APP_GKO, () -> {
            Map<String, Object> body = [
                    name        : 'Close Test Task',
                    parentItem  : projectId,
                    taskType    : 'impl',
                    taskPriority: taskPriorityCode,
            ] as Map<String, Object>
            Response response = TestHttp.createEntity(TASK_URL, body)
            TestHttp.id(response)
        })
    }

    private static String projectState(String projectId) {
        return TestContext.withUserAndApp(TestContext.getRandomUserInRole(ROLE_SS_PMO), APP_GKO, () -> {
            Map entity = TestHttp.getEntityMap("${PROJECT_URL}${projectId}")
            ((entity.workflow as Map)?.state as Map)?.code as String
        })
    }

    private static String taskState(String taskId) {
        return TestContext.withUserAndApp(TestContext.getRandomUserInRole(ROLE_SS_PMO), APP_GKO, () -> {
            Map entity = TestHttp.getEntityMap("${TASK_URL}${taskId}")
            ((entity.workflow as Map)?.state as Map)?.code as String
        })
    }
}

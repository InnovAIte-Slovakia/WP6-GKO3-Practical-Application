// Modified by AI Kilo Code 7.4.22-gratex-016, used model gti-litellm/deepseek-v4.1-flash: workHours is now a duration (ISO-8601)
// Modified by AI Kilo Code 7.4.22-gratex-016, used model deepseek-v4.1-flash: @BeforeAll setup wrapped in TestContext.withUserAndApp (base test init kept outside)
// Generated/modified by AI Kilo Code 7.4.22-gratex-016, used model gti-litellm/deepseek-v4-flash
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
import org.junit.jupiter.api.Test
import org.slf4j.Logger
import org.slf4j.LoggerFactory

import java.time.LocalDate

import static org.junit.jupiter.api.Assertions.assertEquals
import static org.junit.jupiter.api.Assertions.assertNotNull
import static org.junit.jupiter.api.Assertions.assertTrue

/**
 * Scenario test: create company → project → task, filling only the required properties.
 *  1. Create a company (only required property: name)
 *  2. Create a project referencing the company as customer (only required properties: name, customer)
 *  3. Create a task under the project (required properties: name, taskPriority;
 *     parentItem is required by the checkParentItem init rule)
 *  4. Assert all three entities were created and the references are correctly set
 *  5. GET the created task, modify the solution text and push the update back to the server (twice in a row)
 */
@CompileStatic
class CompanyProjectTaskScenarioTest {
    @Delegate
    static ProjectEntityTestBase projectEntityBaseTest = new ProjectEntityTestBase()

    private static final Logger log = LoggerFactory.getLogger(CompanyProjectTaskScenarioTest)

    static final String COMPANY_URL = '/pm/company/'
    static final String PROJECT_URL = '/pm/project/'
    static final String TASK_URL = '/pm/task/'
    static final String TASK_PRIORITY_URL = '/pm/task-priority/'

    @BeforeAll
    static void snapshotLoad() {
        projectEntityBaseTest.init()
        TestContext.withUserAndApp(TestContext.getRandomUserInRole('SS_PMO'), 'gko', () -> {
            File sqlFile = new File(AbstractBaseTest.getSnapshotRoot(InitDump), 'emptyDump.sql')
            TestSnapshot.reloadTables(sqlFile)
            TestHttp.post('/cache/release', null, [:])
        })
    }

    @Test
    void createCompanyProjectTaskWithRequiredProperties() {
        // ── Step 1: Create company (only required property: name) ─────────────
        String companyId = TestContext.withUserAndApp(
                TestContext.getRandomUserInRole('SS_PMO'), 'gko', () -> {
            Map<String, Object> body = [
                    name: 'Scenario Test Company',
            ] as Map<String, Object>
            Response response = TestHttp.createEntity(COMPANY_URL, body)
            TestHttp.id(response)
        })
        assertNotNull(companyId, 'Company creation failed')
        log.info('Created company: {}', companyId)

        Map<String, Object> company = getEntity(COMPANY_URL, companyId)
        assertEquals('Scenario Test Company', company.name as String,
                'Company name should match')

        // ── Step 2: Create project (only required properties: name, customer) ──
        String projectId = TestContext.withUserAndApp(
                TestContext.getRandomUserInRole('SS_PMO'), 'gko', () -> {
            Map<String, Object> body = [
                    name    : 'Scenario Test Project',
                    customer: companyId,
            ] as Map<String, Object>
            Response response = TestHttp.createEntity(PROJECT_URL, body)
            TestHttp.id(response)
        })
        assertNotNull(projectId, 'Project creation failed')
        log.info('Created project: {}', projectId)

        Map<String, Object> project = getEntity(PROJECT_URL, projectId)
        assertEquals(companyId, (project.customer as Map)?.code as String,
                'Project customer should reference the created company')

        // ── Step 3: Create task under the project ─────────────────────────────
        // Required properties: name, taskPriority; parentItem is required by the
        // checkParentItem init rule (a task based entity must be assigned to a valid parent).
        String taskPriorityCode = fetchTaskPriorityCode()
        String taskId = TestContext.withUserAndApp(
                TestContext.getRandomUserInRole('SS_PMO'), 'gko', () -> {
            Map<String, Object> body = [
                    name        : 'Scenario Test Task',
                    parentItem  : projectId,
                    taskPriority: taskPriorityCode,
                    customer    : [
                            type: 'customerCommunication',
                            text: [
                                    content: [
                                            [
                                                    value: 'Scenario Test Customer'
                                            ]
                                    ],
                            ],
                    ],
                    solution    : [
                            type: 'solution',
                            text: [
                                    content: [
                                            [
                                                    value: 'Scenario Test Solution'
                                            ]
                                    ],
                            ],
                    ],
                    testCase    : [
                            type: 'testCase',
                            text: [
                                    content: [
                                            [
                                                    value: 'Scenario Test Case'
                                            ]
                                    ],
                            ],
                    ],
                    workTime    : [
                            type     : 'workTime',
                            workDate : LocalDate.now(),
                            workHours: 'PT8H',
                            text     : [
                                    content: [
                                            [
                                                    value: 'Scenario Test Work Time'
                                            ]
                                    ],
                            ],
                    ],
            ] as Map<String, Object>
            Response response = TestHttp.createEntity(TASK_URL, body)
            TestHttp.id(response)
        })
        assertNotNull(taskId, 'Task creation failed')
        log.info('Created task: {} with project parent: {}', taskId, projectId)

        // ── Step 4: Assert task state and references ──────────────────────────
        Map<String, Object> task = getEntity(TASK_URL, taskId)
        assertEquals('initial', ((task.workflow as Map)?.state as Map)?.code,
                'Task should be in initial state after creation')
//        assertEquals(projectId, (task.parentItem as Map)?.code as String,     // parentItem is in path.parentId
//                'Task parentItem should reference the created project')
        assertEquals(taskPriorityCode, (task.taskPriority as Map)?.code as String,
                'Task taskPriority should be set')
//        assertEquals('Scenario Test Solution',
//                ((((task.solution as Map)?.text as Map)?.content as List)?.first() as Map)?.value as String,
//                'Task solution should be persisted')
        log.info('Scenario passed: company {} → project {} → task {}', companyId, projectId, taskId)

        // ── Step 4b: Verify customer communication record was created ───────
        List<Map<String, Object>> communications = TestContext.withUserAndApp(
                TestContext.getRandomUserInRole('SS_PMO'), 'gko', () -> {
            TestHttp.getRql('/pm/communication/',
                    "and(eq(note.type,customerCommunication),elemMatch(path,and(eq(parentId,${taskId}),eq(directParent,true))))")
        })
        Map<String, Object> customerCommunication = communications.isEmpty() ? null : communications.first()
        assertNotNull(customerCommunication, 'customer communication record should be created')
        assertEquals('Scenario Test Customer',
                ((((customerCommunication.note as Map)?.text as Map)?.content as List)?.first() as Map)?.value as String,
                'customer communication text should match')
        log.info('Customer communication record created: {}', customerCommunication.code)

        // ── Step 4c: Append 5 more numbered customer texts (always create) ──
        List<String> expectedCustomerTexts = ['Scenario Test Customer']
        for (int i = 1; i <= 5; i++) {
            String numberedText = "Scenario Test Customer ${i}"
            expectedCustomerTexts.add(numberedText)
            Map<String, Object> customerUpdateBody = [
                    customer: [
                            type: 'customerCommunication',
                            text : [
                                    content: [
                                            [
                                                    value: numberedText
                                            ]
                                    ],
                            ],
                    ],
            ] as Map<String, Object>
            TestContext.withUserAndApp(
                    TestContext.getRandomUserInRole('SS_PMO'), 'gko', () -> {
                TestHttp.updateEntity("${TASK_URL}${taskId}", customerUpdateBody)
            })
            log.info('Appended customer communication #{}: {}', i, numberedText)
        }

        List<Map<String, Object>> allCustomerCommunications = TestContext.withUserAndApp(
                TestContext.getRandomUserInRole('SS_PMO'), 'gko', () -> {
            TestHttp.getRql('/pm/communication/',
                    "and(eq(note.type,customerCommunication),elemMatch(path,and(eq(parentId,${taskId}),eq(directParent,true))))")
        })
        assertEquals(6, allCustomerCommunications.size(),
                'expected 6 customer communication records (1 initial + 5 numbered)')
        Set<String> customerTexts = allCustomerCommunications.collect { Map it ->
            ((((it.note as Map)?.text as Map)?.content as List)?.first() as Map)?.value as String
        } as Set<String>
        for (String expectedText : expectedCustomerTexts) {
            assertTrue(customerTexts.contains(expectedText),
                    "customer communication text should contain '${expectedText}'")
        }
        log.info('All {} customer communication records present', allCustomerCommunications.size())

        // ── Step 5: GET task, modify solution text and push back to server (2x) ──
        Map<String, Object> fetchedTask = getEntity(TASK_URL, taskId)
        Map<String, Object> fetchedSolution = (Map<String, Object>) fetchedTask.solution
        assertNotNull(fetchedSolution, 'Task solution should be present after creation')

        Map<String, Object> fetchedSolutionText = (Map<String, Object>) fetchedSolution.text
        List<Map<String, Object>> fetchedSolutionContent = (List<Map<String, Object>>) fetchedSolutionText.content
        Map<String, Object> firstContent = new LinkedHashMap<>(fetchedSolutionContent.first())
        firstContent['value'] = 'Scenario Test Solution Updated'

        Map<String, Object> updatedText = new LinkedHashMap<>(fetchedSolutionText)
        updatedText['content'] = [firstContent]
        Map<String, Object> updatedSolution = new LinkedHashMap<>(fetchedSolution)
        updatedSolution['text'] = updatedText
        // GET resolves type to a full object {code, name, colorCode}, but the update schema
        // only accepts String/null or a reference object with just `code`.
        Object fetchedType = fetchedSolution.type
        updatedSolution['type'] = (fetchedType instanceof Map) ? [code: ((Map) fetchedType).code] : fetchedType

        Map<String, Object> updateBody = [
                solution: updatedSolution,
        ] as Map<String, Object>
        TestContext.withUserAndApp(
                TestContext.getRandomUserInRole('SS_PMO'), 'gko', () -> {
            TestHttp.updateEntity("${TASK_URL}${taskId}", updateBody)
        })

        Map<String, Object> updatedTask = getEntity(TASK_URL, taskId)
        assertEquals('Scenario Test Solution Updated',
                ((((updatedTask.solution as Map)?.text as Map)?.content as List)?.first() as Map)?.value as String,
                'Task solution text should be updated after 1st update')
        log.info('Task solution updated 1st time: {}', taskId)

        // ── Step 6: Update solution text a second time ────────────────────────
        Map<String, Object> solutionForSecondUpdate = (Map<String, Object>) updatedTask.solution
        Map<String, Object> solutionTextForSecondUpdate = (Map<String, Object>) solutionForSecondUpdate.text
        List<Map<String, Object>> solutionContentForSecondUpdate = (List<Map<String, Object>>) solutionTextForSecondUpdate.content
        Map<String, Object> secondContent = new LinkedHashMap<>(solutionContentForSecondUpdate.first())
        secondContent['value'] = 'Scenario Test Solution Updated Again'

        Map<String, Object> secondUpdatedText = new LinkedHashMap<>(solutionTextForSecondUpdate)
        secondUpdatedText['content'] = [secondContent]
        Map<String, Object> secondUpdatedSolution = new LinkedHashMap<>(solutionForSecondUpdate)
        secondUpdatedSolution['text'] = secondUpdatedText
        Object secondFetchedType = solutionForSecondUpdate.type
        secondUpdatedSolution['type'] = (secondFetchedType instanceof Map) ? [code: ((Map) secondFetchedType).code] : secondFetchedType

        Map<String, Object> secondUpdateBody = [
                solution: secondUpdatedSolution,
        ] as Map<String, Object>
        TestContext.withUserAndApp(
                TestContext.getRandomUserInRole('SS_PMO'), 'gko', () -> {
            TestHttp.updateEntity("${TASK_URL}${taskId}", secondUpdateBody)
        })

        Map<String, Object> updatedTaskSecond = getEntity(TASK_URL, taskId)
        assertEquals('Scenario Test Solution Updated Again',
                ((((updatedTaskSecond.solution as Map)?.text as Map)?.content as List)?.first() as Map)?.value as String,
                'Task solution text should be updated after 2nd update')
        log.info('Task solution updated 2nd time: {}', taskId)
    }

    private static Map<String, Object> getEntity(String url, String code) {
        return TestContext.withUserAndApp(
                TestContext.getRandomUserInRole('SS_PMO'), 'gko', () -> {
            TestHttp.getEntityMap("${url}${code}")
        })
    }

    private static String fetchTaskPriorityCode() {
        return TestContext.withUserAndApp(
                TestContext.getRandomUserInRole('SS_PMO'), 'gko', () -> {
            List<Map<String, Object>> priorities = TestHttp.getRql(TASK_PRIORITY_URL, 'eq(disabled,false)')
            assert !priorities.isEmpty(), 'No task priority found - need at least one taskPriority in system'
            priorities.first().code as String
        })
    }
}

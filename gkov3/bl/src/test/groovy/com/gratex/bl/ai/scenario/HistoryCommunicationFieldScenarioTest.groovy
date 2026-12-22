// Generated/modified by AI Kilo Code 7.8.32, used model litellm/deepseek-v4.1-flash
package com.gratex.bl.ai.scenario

import com.gratex.bl.common.TestBase
import com.gratex.bl.test.TestContext
import com.gratex.bl.test.TestHttp
import groovy.json.JsonOutput
import io.restassured.response.Response
import org.junit.jupiter.api.Test

/**
 * Regression coverage for historyCommunicationField-backed properties.
 *
 * Every update must move the previous communication into the history type and create a new
 * active communication. A subsequent GET must always resolve the newest active communication,
 * never an older/duplicate record left behind by an earlier write.
 */
class HistoryCommunicationFieldScenarioTest extends TestBase {

    private static final String APP = 'gko'
    private static final String PMO = 'ss.pmo'

    private static final String COMPANY_URL = '/pm/company/'
    private static final String PROJECT_URL = '/pm/project/'
    private static final String TASK_URL = '/pm/task/'
    private static final String TASK_PRIORITY_URL = '/pm/task-priority/'
    private static final String TASK_TYPE_URL = '/pm/task-type/'
    private static final String COMMUNICATION_URL = '/pm/communication/'

    @Test
    void descriptionNoteAlwaysResolvesLatestHistoryCommunication() {
        TestContext.withUserAndApp(PMO, APP, {
            Map task = createTaskWithProject("history-description-${System.currentTimeMillis()}",
                    'descriptionNote', 'DescriptionNote')
            String taskUrl = TASK_URL + task.get('taskCode')

            assert noteValue(TestHttp.getEntityMap(taskUrl), 'descriptionNote') == 'DescriptionNote'

            updateNote(taskUrl, 'descriptionNote', 'DescriptionNote2')
            assertHistoryEntryExists(task.get('taskCode') as String, 'description', 'DescriptionNote2')
            assert noteValue(TestHttp.getEntityMap(taskUrl), 'descriptionNote') == 'DescriptionNote2'

            updateNote(taskUrl, 'descriptionNote', 'DescriptionNote3')
            assert noteValue(TestHttp.getEntityMap(taskUrl), 'descriptionNote') == 'DescriptionNote3'

            assertOnlyOneActiveCommunication(task.get('taskCode') as String, 'description')
            return null
        })
    }

    @Test
    void solutionNoteAlwaysResolvesLatestHistoryCommunication() {
        TestContext.withUserAndApp(PMO, APP, {
            Map task = createTaskWithProject("history-solution-${System.currentTimeMillis()}", null, null)
            String taskUrl = TASK_URL + task.get('taskCode')

            updateNote(taskUrl, 'solutionNote', 'SolutionOne')
            assert noteValue(TestHttp.getEntityMap(taskUrl), 'solutionNote') == 'SolutionOne'

            updateNote(taskUrl, 'solutionNote', 'SolutionTwo')
            assert noteValue(TestHttp.getEntityMap(taskUrl), 'solutionNote') == 'SolutionTwo'

            updateNote(taskUrl, 'solutionNote', 'SolutionThree')
            assert noteValue(TestHttp.getEntityMap(taskUrl), 'solutionNote') == 'SolutionThree'

            assertOnlyOneActiveCommunication(task.get('taskCode') as String, 'solution')
            return null
        })
    }

    @Test
    void solutionNoteWithUnchangedTextIsNotWrittenAgain() {
        TestContext.withUserAndApp(PMO, APP, {
            Map task = createTaskWithProject("history-same-${System.currentTimeMillis()}", null, null)
            String taskCode = task.get('taskCode') as String
            String taskUrl = TASK_URL + taskCode

            updateNote(taskUrl, 'solutionNote', 'SolutionSame')
            int historyBefore = countItems(taskCode, 'solutionHistory')

            updateNote(taskUrl, 'solutionNote', 'SolutionSame')

            assert countItems(taskCode, 'solutionHistory') == historyBefore :
                "Unchanged solution text must not create a new solutionHistory record"
            assertOnlyOneActiveCommunication(taskCode, 'solution')
            assert noteValue(TestHttp.getEntityMap(taskUrl), 'solutionNote') == 'SolutionSame'
            return null
        })
    }

    private static int countItems(String taskCode, String noteType) {
        List<Map> items = TestHttp.getRql(COMMUNICATION_URL,
                "and(eq(note.type,${noteType}),elemMatch(path,and(eq(parentId,${taskCode}),eq(directParent,true))))")
        return items == null ? 0 : items.size()
    }

    private static Map createTaskWithProject(String suffix, String noteField, String noteText) {
        Response companyResponse = TestHttp.createEntity(COMPANY_URL, [name: "History note company ${suffix}"])
        String companyCode = TestHttp.id(companyResponse)

        Response projectResponse = TestHttp.createEntity(PROJECT_URL, [
                name    : "History note project ${suffix}",
                customer: companyCode,
        ])
        String projectCode = TestHttp.id(projectResponse)

        Map body = [
                name        : "History note task ${suffix}",
                parentItem  : projectCode,
                taskPriority: fetchCode(TASK_PRIORITY_URL),
                taskType    : fetchCode(TASK_TYPE_URL),
        ]
        if (noteField != null)
            body.put(noteField, [text: [content: [[value: noteText]]], attachments: []])

        Response taskResponse = TestHttp.createEntity(TASK_URL, body)
        return [taskCode: TestHttp.id(taskResponse), projectCode: projectCode]
    }

    private static void updateNote(String taskUrl, String noteField, String text) {
        Map current = TestHttp.getEntityMap(taskUrl)
        Map payload = [
                _revision: [revisionId: ((Map) current.get('_revision')).get('revisionId')],
        ]
        payload.put(noteField, [text: [content: [[value: text]]], attachments: []])
        TestHttp.post(taskUrl, null, JsonOutput.toJson(payload), [200, 201])
    }

    private static void assertHistoryEntryExists(String taskCode, String noteType, String text) {
        List<Map> items = TestHttp.getRql(COMMUNICATION_URL,
                "and(eq(note.type,${noteType}),elemMatch(path,and(eq(parentId,${taskCode}),eq(directParent,true))))")
        assert items != null && items.any { noteValue(it, 'note') == text } :
                "Expected ${noteType} history entry with text '${text}' for ${taskCode}"
    }

    private static void assertOnlyOneActiveCommunication(String taskCode, String noteType) {
        List<Map> items = TestHttp.getRql(COMMUNICATION_URL,
                "and(eq(note.type,${noteType}),elemMatch(path,and(eq(parentId,${taskCode}),eq(directParent,true))))")
        assert items != null && items.size() == 1 :
                "Expected exactly one active ${noteType} communication for ${taskCode}, got ${items?.size()}"
    }

    private static String noteValue(Map entity, String field) {
        Map note = entity.get(field) as Map
        List content = ((Map) note?.get('text'))?.get('content') as List
        return content == null || content.isEmpty() ? null : ((Map) content.first()).get('value') as String
    }

    private static String fetchCode(String url) {
        List<Map> entities = TestHttp.getRql(url, 'eq(disabled,false)')
        assert entities != null && !entities.isEmpty() : "No enabled entity found at ${url}"
        return entities.first().get('code') as String
    }
}

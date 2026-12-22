// Modified by AI Kilo Code 7.4.22-gratex-016, used model gti-litellm/deepseek-v4.1-flash: workHours is now a duration (ISO-8601)
// Generated/modified by AI Kilo Code 7.8.1-gratex-019, used model litellm/deepseek-v4.1-flash
package com.gratex.bl.ai.tmp

import com.gratex.bl.common.TestBase
import com.gratex.bl.test.TestContext
import com.gratex.bl.test.TestHttp
import groovy.json.JsonOutput
import io.restassured.response.Response
import org.junit.jupiter.api.Test

import java.time.LocalDateTime

/**
 * Verifies that all note field traits persist DMS attachments:
 * - CommunicationField: task descriptionNote
 * - CommentField: ISO incident descriptionNote and commentNote
 * - WorkItemField: task workTimeNote
 *
 * The test is self-contained: it creates its own company, project and task
 * so it does not depend on a pre-existing local database state.
 */
class AttachmentsTest extends TestBase {

    private static final String APP = 'gko'
    private static final String PMO = 'ss.pmo'
    private static final String ATTACHMENT_RESOURCE = 'tmp/task-description-attachment.txt'

    private static final String COMPANY_URL = '/pm/company/'
    private static final String PROJECT_URL = '/pm/project/'
    private static final String TASK_URL = '/pm/task/'
    private static final String TASK_PRIORITY_URL = '/pm/task-priority/'
    private static final String TASK_TYPE_URL = '/pm/task-type/'
    private static final String INCIDENT_URL = '/iso/incident/'
    private static final String COMMENT_URL = '/common/comment/'
    private static final String PROJECT_MEMBER_URL = '/pm/project-member/'
    private static final String WORK_ITEM_URL = '/pm/work-item/'
    private static final String ROLE_ISO_TEAM = 'ISO_TEAM'

    @Test
    void communicationFieldStoresDescriptionNoteAttachment() {
        String uniqueText = "descriptionNote attachment ${System.currentTimeMillis()}"

        TestContext.withUserAndApp(PMO, APP, {
            String dmsId = TestHttp.postDms(ATTACHMENT_RESOURCE)
            println "Uploaded attachment dmsId: ${dmsId}"

            Map task = createTaskWithProject("comm-${System.currentTimeMillis()}")
            String taskUrl = TASK_URL + task.get('taskCode')
            String revisionId = freshRevision(taskUrl)
            println "Current revisionId: ${revisionId}"

            Map payload = [
                    descriptionNote: [
                            text       : [content: [[value: uniqueText]]],
                            attachments: [[dmsId: dmsId, renameFileName: 'task-description-attachment']]
                    ],
                    _revision      : [revisionId: revisionId]
            ]
            String json = JsonOutput.toJson(payload)
            println "Update payload: ${json}"

            Response update = TestHttp.post(taskUrl, null, json, [200, 201])
            println "Update HTTP status: ${update.statusCode}"

            Response after = TestHttp.get(taskUrl, null, 200)
            println 'GET response after update:'
            println after.prettyPrint()

            Map afterMap = after.as(Map)
            List attachments = attachmentsOf(afterMap, 'descriptionNote')
            println "descriptionNote.attachments after update: ${attachments}"
            println "revisionId after update: ${((Map) afterMap.get('_revision')).get('revisionId')}"

            assertNotEmpty(attachments, 'descriptionNote attachment was not persisted by CommunicationField')
            return null
        })
    }

    @Test
    void communicationFieldAcceptsRetainedAttachmentOnNextUpdate() {
        TestContext.withUserAndApp(PMO, APP, {
            Map task = createTaskWithProject("comm-retained-${System.currentTimeMillis()}")
            String taskUrl = TASK_URL + task.get('taskCode')

            String firstDmsId = TestHttp.postDms(ATTACHMENT_RESOURCE)
            String revisionId = freshRevision(taskUrl)

            Map firstPayload = [
                    descriptionNote: [
                            text       : [content: [[value: "first attachment ${System.currentTimeMillis()}"]]],
                            attachments: [[dmsId: firstDmsId]]
                    ],
                    _revision      : [revisionId: revisionId]
            ]
            TestHttp.post(taskUrl, null, JsonOutput.toJson(firstPayload), [200, 201])

            Map afterFirst = TestHttp.getEntityMap(taskUrl)
            List retained = attachmentsOf(afterFirst, 'descriptionNote')
            assertNotEmpty(retained, 'first descriptionNote attachment was not persisted')

            String secondDmsId = TestHttp.postDms(ATTACHMENT_RESOURCE)
            // Retained attachments must be sent back as a minimal reference; read-only
            // fields from the GET response (fileSize, fileName, created, ...) are rejected.
            List attachments = retained.collect { [dmsId: ((Map) it).get('dmsId')] }
            attachments.add([dmsId: secondDmsId])
            String secondRevisionId = ((Map) afterFirst.get('_revision')).get('revisionId') as String

            Map secondPayload = [
                    descriptionNote: [
                            text       : [content: [[value: "second attachment ${System.currentTimeMillis()}"]]],
                            attachments: attachments
                    ],
                    _revision      : [revisionId: secondRevisionId]
            ]
            TestHttp.post(taskUrl, null, JsonOutput.toJson(secondPayload), [200, 201])

            List persisted = attachmentsOf(TestHttp.getEntityMap(taskUrl), 'descriptionNote')
            assert persisted != null && persisted.size() == 2 :
                    "Expected both descriptionNote attachments after second update, but got: ${persisted}"
            assert persisted*.dmsId.containsAll([firstDmsId, secondDmsId]) :
                    "Expected dmsIds ${[firstDmsId, secondDmsId]} in ${persisted}"

            return null
        })
    }

    @Test
    void commentFieldStoresAttachments() {
        String user = TestContext.getRandomUserInRole(ROLE_ISO_TEAM)
        String uniqueText = "commentField attachment ${System.currentTimeMillis()}"

        TestContext.withUserAndApp(user, APP, {
            String incidentCode = createIncident(user)
            String dmsId = TestHttp.postDms(ATTACHMENT_RESOURCE)

            // descriptionNote -> historyCommentField (saveHistoryComment)
            String revisionId = freshRevision(INCIDENT_URL + incidentCode)
            Map payload = [
                    descriptionNote: [
                            text       : [content: [[value: uniqueText]]],
                            attachments: [[dmsId: dmsId, renameFileName: 'comment-description-attachment']]
                    ],
                    _revision      : [revisionId: revisionId]
            ]
            Response update = TestHttp.post(INCIDENT_URL + incidentCode, null, JsonOutput.toJson(payload), [200, 201])
            println "CommentField descriptionNote update: ${update.statusCode}"

            Map after = TestHttp.getEntityMap(INCIDENT_URL + incidentCode)
            List descriptionAttachments = attachmentsOf(after, 'descriptionNote')
            println "descriptionNote.attachments: ${descriptionAttachments}"
            assertNotEmpty(descriptionAttachments, 'descriptionNote attachment was not persisted by CommentField')

            // commentNote -> commentField (saveComment)
            String revisionId2 = ((Map) after.get('_revision')).get('revisionId') as String
            String commentText = "commentNote attachment ${System.currentTimeMillis()}"
            Map commentPayload = [
                    commentNote: [
                            text       : [content: [[value: commentText]]],
                            attachments: [[dmsId: dmsId, renameFileName: 'comment-note-attachment']]
                    ],
                    _revision  : [revisionId: revisionId2]
            ]
            Response commentUpdate = TestHttp.post(INCIDENT_URL + incidentCode, null, JsonOutput.toJson(commentPayload), [200, 201])
            println "CommentField commentNote update: ${commentUpdate.statusCode}"

            List<Map> comments = TestHttp.getRql(COMMENT_URL,
                    "and(eq(entityId,${incidentCode}),eq(note.type,comment))")
            Map comment = comments.find { Map c ->
                List content = ((Map) c.get('note'))?.get('text')?.get('content') as List
                content?.any { ((Map) it).get('value') == commentText }
            }
            assert comment != null : "commentNote record was not created for ${incidentCode}"

            List commentAttachments = ((Map) comment.get('note'))?.get('attachments') as List
            println "commentNote.attachments: ${commentAttachments}"
            assertNotEmpty(commentAttachments, 'commentNote attachment was not persisted by CommentField')

            return null
        })
    }

    @Test
    void workItemFieldStoresAttachments() {
        String uniqueText = "workTimeNote attachment ${System.currentTimeMillis()}"

        TestContext.withUserAndApp(PMO, APP, {
            String userCode = TestContext.getUserCodes([PMO]).get(0)
            Map task = createTaskWithProject("work-item-${System.currentTimeMillis()}")
            String taskCode = task.get('taskCode') as String
            createProjectMember(task.get('projectCode') as String, userCode)

            String dmsId = TestHttp.postDms(ATTACHMENT_RESOURCE)
            String revisionId = freshRevision(TASK_URL + taskCode)

            Map payload = [
                    workTimeNote: [
                            text       : [content: [[value: uniqueText]]],
                            workHours  : 'PT0S',
                            attachments: [[dmsId: dmsId, renameFileName: 'work-item-attachment']]
                    ],
                    _revision   : [revisionId: revisionId]
            ]
            Response update = TestHttp.post(TASK_URL + taskCode, null, JsonOutput.toJson(payload), [200, 201])
            println "WorkItemField workTimeNote update: ${update.statusCode}"

            List<Map> items = TestHttp.getRql(WORK_ITEM_URL,
                    "and(eq(note.type,workTime),elemMatch(path,and(eq(parentId,${taskCode}),eq(directParent,true))))")
            Map item = items.find { Map w ->
                List content = ((Map) w.get('note'))?.get('text')?.get('content') as List
                content?.any { ((Map) it).get('value') == uniqueText }
            }
            assert item != null : "work item record was not created for ${taskCode}"

            Map fullItem = TestHttp.getEntityMap(WORK_ITEM_URL + item.get('code'))
            List attachments = attachmentsOf(fullItem, 'note')
            println "workItem.note.attachments: ${attachments}"
            assertNotEmpty(attachments, 'workTimeNote attachment was not persisted by WorkItemField')

            return null
        })
    }

    private static Map createTaskWithProject(String suffix) {
        Response companyResponse = TestHttp.createEntity(COMPANY_URL, [name: "Attachment company ${suffix}"])
        String companyCode = TestHttp.id(companyResponse)

        Response projectResponse = TestHttp.createEntity(PROJECT_URL, [
                name    : "Attachment project ${suffix}",
                customer: companyCode,
        ])
        String projectCode = TestHttp.id(projectResponse)

        Response taskResponse = TestHttp.createEntity(TASK_URL, [
                name        : "Attachment task ${suffix}",
                parentItem  : projectCode,
                taskPriority: fetchTaskPriorityCode(),
                taskType    : fetchTaskTypeCode(),
        ])
        String taskCode = TestHttp.id(taskResponse)
        println "Created task ${taskCode} in project ${projectCode}"
        return [taskCode: taskCode, projectCode: projectCode]
    }

    private static void createProjectMember(String projectCode, String userCode) {
        TestHttp.createEntity(PROJECT_MEMBER_URL, [
                project   : projectCode,
                user      : userCode,
                admin     : true,
                approver  : false,
                tester    : false,
                solver    : true,
                analyst   : false,
                supervisor: false,
                salesUser : false
        ])
    }

    private static String createIncident(String user) {
        return TestContext.withUserAndApp(user, APP, {
            Map body = [
                    name              : "Attachment probe incident ${System.currentTimeMillis()}",
                    dateOfIncident    : LocalDateTime.now(),
                    accidentEnd       : LocalDateTime.now().plusDays(365),
                    place             : 'Test Place',
                    reason            : 'Test Reason',
                    transitionToNormal: LocalDateTime.now().plusDays(250)
            ]
            Response response = TestHttp.createEntity(INCIDENT_URL, body)
            String code = TestHttp.id(response)
            println "Created incident: ${code}"
            return code
        })
    }

    private static String freshRevision(String url) {
        Map current = TestHttp.getEntityMap(url)
        return ((Map) current.get('_revision')).get('revisionId') as String
    }

    private static List attachmentsOf(Map entity, String field) {
        return ((Map) entity.get(field))?.get('attachments') as List
    }

    private static void assertNotEmpty(List attachments, String message) {
        assert attachments != null && !attachments.isEmpty() : message
    }

    private static String fetchTaskPriorityCode() {
        List<Map> priorities = TestHttp.getRql(TASK_PRIORITY_URL, 'eq(disabled,false)')
        assert priorities != null && !priorities.isEmpty() : 'No task priority found - need at least one taskPriority in system'
        return priorities.get(0).get('code') as String
    }

    private static String fetchTaskTypeCode() {
        List<Map> taskTypes = TestHttp.getRql(TASK_TYPE_URL, 'eq(disabled,false)')
        assert taskTypes != null && !taskTypes.isEmpty() : 'No task type found - need at least one taskType in system'
        return taskTypes.get(0).get('code') as String
    }
}

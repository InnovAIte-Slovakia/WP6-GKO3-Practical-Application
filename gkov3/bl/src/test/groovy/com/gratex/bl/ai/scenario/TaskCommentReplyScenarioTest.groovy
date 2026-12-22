// Modified by AI Kilo Code 7.4.22-gratex-016, used model gti-litellm/deepseek-v4.1-flash: workHours is now a duration (ISO-8601)
// Modified by AI Kilo Code 7.8.27, used model litellm/deepseek-v4.1-flash: attachment feed regression coverage
package com.gratex.bl.ai.scenario

import com.gratex.bl.common.TestBase
import com.gratex.bl.init.InitDump
import com.gratex.bl.test.AbstractBaseTest
import com.gratex.bl.test.TestContext
import com.gratex.bl.test.TestHttp
import com.gratex.bl.test.TestSnapshot
import groovy.transform.CompileStatic
import io.restassured.response.Response
import org.junit.jupiter.api.BeforeAll
import org.junit.jupiter.api.Test

import java.time.LocalDateTime

import static org.junit.jupiter.api.Assertions.assertEquals
import static org.junit.jupiter.api.Assertions.assertNotNull
import static org.junit.jupiter.api.Assertions.assertNull

/**
 * Scenario test for threaded task comments.
 *
 *  1. Create a company, a project and a task (only required properties).
 *  2. Send a commentNote without parentId and verify it is persisted as a root communication.
 *  3. Send another commentNote with parentId set to the first comment code.
 *  4. Verify the reply is persisted and that its parentId points to the root comment.
 *     The reply must belong to the same task (path.directParent.parentId == task code).
 *  5. Verify that the read-only pm/work-communication-item feed exposes parentId for threading
 *     and still rejects writes (HTTP 405).
 */
@CompileStatic
class TaskCommentReplyScenarioTest {

    private static final String APP = 'gko'
    private static final String COMPANY_URL = '/pm/company/'
    private static final String PROJECT_URL = '/pm/project/'
    private static final String TASK_URL = '/pm/task/'
    private static final String TASK_PRIORITY_URL = '/pm/task-priority/'
    private static final String TASK_TYPE_URL = '/pm/task-type/'
    private static final String COMMUNICATION_URL = '/pm/communication/'
    private static final String COMMENT_URL = '/common/comment/'
    private static final String INCIDENT_URL = '/iso/incident/'
    private static final String ROLE_ISO_TEAM = 'ISO_TEAM'
    private static final String WORK_COMMUNICATION_ITEM_URL = '/pm/work-communication-item/'
    private static final String WORK_ITEM_URL = '/pm/work-item/'
    private static final String PROJECT_MEMBER_URL = '/pm/project-member/'
    private static final String ATTACHMENT_RESOURCE = 'tmp/task-description-attachment.txt'

    @BeforeAll
    static void snapshotLoad() {
        TestBase.init()
        TestContext.withUserAndApp(TestContext.getRandomUserInRole('SS_PMO'), APP, () -> {
//            File sqlFile = new File(AbstractBaseTest.getSnapshotRoot(InitDump), 'emptyDump.sql')
//            TestSnapshot.reloadTables(sqlFile)
//            TestHttp.post('/cache/release', null, [:])
        })
    }

    @Test
    void commentNoteCreatesRootCommentAndThreadedReply() {
        String user = TestContext.getRandomUserInRole('SS_PMO')
        String suffix = String.valueOf(System.currentTimeMillis())
        String rootText = "Parent comment ${suffix}"
        String replyText = "Child reply ${suffix}"

        TestContext.withUserAndApp(user, APP, {
            String taskCode = createTask(suffix)

            postComment(taskCode, rootText, null)
            Map<String, Object> rootComment = findComment(taskCode, rootText)
            assertNotNull(rootComment, "Root commentNote was not created for ${taskCode}")

            Map<String, Object> rootFull = TestHttp.getEntityMap(COMMUNICATION_URL + rootComment.get('code'))
            assertNull(rootFull.get('parentId'), 'Root comment must not have a parentId')

            postComment(taskCode, replyText, rootComment.get('code') as String)
            Map<String, Object> replyComment = findComment(taskCode, replyText)
            assertNotNull(replyComment, "Reply commentNote was not created for ${taskCode}")

            Map<String, Object> replyFull = TestHttp.getEntityMap(COMMUNICATION_URL + replyComment.get('code'))
            Map<String, Object> parentRef = replyFull.get('parentId') as Map<String, Object>
            assertNotNull(parentRef, 'Reply comment must have a parentId')
            assertEquals(rootComment.get('code'), parentRef.get('code'),
                    'Reply parentId must point to the root comment')

            List<Map<String, Object>> comments = listComments(taskCode)
            assertEquals(2, comments.size(),
                    "Exactly one root comment and one reply were expected for ${taskCode}")

            assertEquals(taskCode, directParentCode(rootFull),
                    'Root comment must belong to the task')
            assertEquals(taskCode, directParentCode(replyFull),
                    'Reply comment must belong to the same task')

            List<Map<String, Object>> feed = listFeed(taskCode)
            Map<String, Object> rootFeed = findFeedItem(feed, rootComment.get('code') as String)
            Map<String, Object> replyFeed = findFeedItem(feed, replyComment.get('code') as String)
            assertNotNull(rootFeed, 'Root comment is missing from work-communication-item')
            assertNotNull(replyFeed, 'Reply is missing from work-communication-item')
            assertNull(rootFeed.get('parentId'), 'Root comment in work-communication-item must not have a parentId')
            assertEquals(rootComment.get('code'), replyFeed.get('parentId'),
                    'work-communication-item must expose the reply parentId for thread rendering')

            // The feed is a read-only view for resolving references; replies are created on the task endpoint.
            TestHttp.post(WORK_COMMUNICATION_ITEM_URL, null,
                    [entityId: taskCode,
                     note    : [type: 'comment', text: [content: [[value: 'must not be created']]]]] as Map<String, Object>,
                    405)

            return null
        })
    }

    @Test
    void commentAttachmentIsExposedInFeedWithDownloadableDmsUrl() {
        String user = TestContext.getRandomUserInRole('SS_PMO')
        String suffix = String.valueOf(System.currentTimeMillis())
        String commentText = "Attachment comment ${suffix}"

        TestContext.withUserAndApp(user, APP, {
            String taskCode = createTask(suffix)
            String dmsId = TestHttp.postDms(ATTACHMENT_RESOURCE)

            List<Map<String, Object>> requestAttachments = new ArrayList<>()
            requestAttachments.add([dmsId: dmsId] as Map<String, Object>)
            postComment(taskCode, commentText, null, requestAttachments)
            Map<String, Object> comment = findComment(taskCode, commentText)
            assertNotNull(comment, "Attachment comment was not created for ${taskCode}")

            Map<String, Object> feedItem = findFeedItem(listFeed(taskCode), comment.get('code') as String)
            assertNotNull(feedItem, 'Attachment comment is missing from work-communication-item')

            Map<String, Object> note = feedItem.get('note') as Map<String, Object>
            List<Map<String, Object>> attachments = note.get('attachments') as List<Map<String, Object>>
            assertNotNull(attachments, 'work-communication-item must expose note.attachments')
            assert attachments.size() == 1 : "Expected one feed attachment but got: ${attachments}"

            Map<String, Object> attachment = attachments.get(0)
            assertEquals(dmsId, attachment.get('dmsId'), 'Feed attachment must reference the uploaded dmsId')
            String dmsUrl = attachment.get('dmsUrl') as String
            assertNotNull(dmsUrl, 'Feed attachment must expose dmsUrl')
            assert dmsUrl == "pm/communication/${comment.get('code')}/dms/document/${dmsId}" :
                    "Unexpected feed attachment dmsUrl: ${dmsUrl}"

            Response download = TestHttp.get('/' + dmsUrl + '/content/download', null, 200)
            assert download.body().asByteArray().length > 0 : 'Attachment download must return content'

            return null
        })
    }

    @Test
    void globalCommentAttachmentIsDownloadableFromCommentDmsEndpoint() {
        String user = TestContext.getRandomUserInRole(ROLE_ISO_TEAM)
        String suffix = String.valueOf(System.currentTimeMillis())
        String commentText = "Global comment attachment ${suffix}"

        TestContext.withUserAndApp(user, APP, {
            String incidentCode = createIncident(suffix)
            String dmsId = TestHttp.postDms(ATTACHMENT_RESOURCE)

            List<Map<String, Object>> requestAttachments = new ArrayList<>()
            requestAttachments.add([dmsId: dmsId] as Map<String, Object>)

            TestHttp.updateEntity(INCIDENT_URL + incidentCode, [
                    commentNote: [
                            text       : [content: [[value: commentText]]],
                            attachments: requestAttachments
                    ]
            ] as Map<String, Object>)

            Map<String, Object> comment = findGlobalComment(incidentCode, commentText)
            assertNotNull(comment, "Global comment was not created for ${incidentCode}")
            String commentCode = (comment.get('commentId') ?: comment.get('code')) as String

            Map<String, Object> fullComment = TestHttp.getEntityMap(COMMENT_URL + commentCode)
            List<Map<String, Object>> commentAttachments =
                    ((Map<String, Object>) fullComment.get('note')).get('attachments') as List<Map<String, Object>>
            assertNotNull(commentAttachments, 'common/comment must expose note.attachments')
            assert commentAttachments.size() == 1 : "Expected one comment attachment but got: ${commentAttachments}"

            Map<String, Object> commentAttachment = commentAttachments.get(0)
            String commentDmsUrl = commentAttachment.get('dmsUrl') as String
            assert commentDmsUrl == "common/comment/${commentCode}/dms/document/${dmsId}" :
                    "Unexpected comment attachment dmsUrl: ${commentDmsUrl}"

            Response commentDownload = TestHttp.get('/' + commentDmsUrl + '/content/download', null, 200)
            assert commentDownload.body().asByteArray().length > 0 :
                    'Attachment download through common/comment must return content'

            Map<String, Object> feedItem = findFeedItem(listFeed(incidentCode), commentCode)
            assertNotNull(feedItem, 'Global comment is missing from work-communication-item')

            List<Map<String, Object>> feedAttachments =
                    ((Map<String, Object>) feedItem.get('note')).get('attachments') as List<Map<String, Object>>
            assertNotNull(feedAttachments, 'work-communication-item must expose attachments for a global comment')
            assert feedAttachments.size() == 1 : "Expected one feed attachment but got: ${feedAttachments}"
            assertEquals(dmsId, feedAttachments.get(0).get('dmsId'),
                    'Feed attachment for a global comment must reference the uploaded dmsId')

            return null
        })
    }

    @Test
    void workItemCanReplyToCommunication() {
        String user = TestContext.getRandomUserInRole('SS_PMO')
        String suffix = String.valueOf(System.currentTimeMillis())
        String rootText = "Work item parent comment ${suffix}"
        String workText = "Reply work log ${suffix}"

        TestContext.withUserAndApp(user, APP, {
            String userCode = TestContext.getUserCodes([user]).get(0)
            Map<String, Object> task = createTaskWithProject(suffix)
            String taskCode = task.get('taskCode') as String
            String projectCode = task.get('projectCode') as String
            createProjectMember(projectCode, userCode, suffix)

            postComment(taskCode, rootText, null)
            Map<String, Object> rootComment = findComment(taskCode, rootText)
            assertNotNull(rootComment, "Root comment was not created for ${taskCode}")

            TestHttp.updateEntity(TASK_URL + taskCode, [
                    workTimeNote: [
                            text     : [content: [[value: workText]]],
                            workHours: 'PT1H',
                            parentId : rootComment.get('code')
                    ]
            ] as Map<String, Object>)

            Map<String, Object> workItem = findWorkItem(taskCode, workText)
            assertNotNull(workItem, "Work item reply was not created for ${taskCode}")

            Map<String, Object> workItemFull = TestHttp.getEntityMap(WORK_ITEM_URL + workItem.get('code'))
            assertEquals(rootComment.get('code'), parentCode(workItemFull.get('parentId')),
                    'Work item parentId must point to the parent communication')

            Map<String, Object> workItemFeed = findFeedItem(listFeedAll(taskCode), workItem.get('code') as String)
            assertNotNull(workItemFeed, 'Work item reply is missing from work-communication-item')
            assertEquals(rootComment.get('code'), workItemFeed.get('parentId'),
                    'work-communication-item must expose the parent communication for a work item reply')

            return null
        })
    }

    @Test
    void commentCanReplyToWorkItemAndToAnotherCommunication() {
        String user = TestContext.getRandomUserInRole('SS_PMO')
        String suffix = String.valueOf(System.currentTimeMillis())
        String workText = "Work log ${suffix}"
        String workItemReplyText = "Reply to work item ${suffix}"
        String communicationReplyText = "Reply to communication ${suffix}"

        TestContext.withUserAndApp(user, APP, {
            String userCode = TestContext.getUserCodes([user]).get(0)
            Map<String, Object> task = createTaskWithProject(suffix)
            String taskCode = task.get('taskCode') as String
            String projectCode = task.get('projectCode') as String
            createProjectMember(projectCode, userCode, suffix)

            TestHttp.updateEntity(TASK_URL + taskCode, [
                    workTimeNote: [
                            text     : [content: [[value: workText]]],
                            workHours: 'PT1H'
                    ]
            ] as Map<String, Object>)

            Map<String, Object> workItem = findWorkItem(taskCode, workText)
            assertNotNull(workItem, "Work item was not created for ${taskCode}")
            String workItemCode = workItem.get('code') as String

            postComment(taskCode, workItemReplyText, workItemCode)
            Map<String, Object> workItemReply = findComment(taskCode, workItemReplyText)
            assertNotNull(workItemReply, "Reply to work item was not created for ${taskCode}")

            Map<String, Object> workItemReplyFull = TestHttp.getEntityMap(COMMUNICATION_URL + workItemReply.get('code'))
            assertEquals(workItemCode, parentCode(workItemReplyFull.get('parentId')),
                    'Reply parentId must point to the work item')

            postComment(taskCode, communicationReplyText, workItemReply.get('code') as String)
            Map<String, Object> communicationReply = findComment(taskCode, communicationReplyText)
            assertNotNull(communicationReply, "Reply to communication was not created for ${taskCode}")

            Map<String, Object> communicationReplyFull = TestHttp.getEntityMap(COMMUNICATION_URL + communicationReply.get('code'))
            assertEquals(workItemReply.get('code'), parentCode(communicationReplyFull.get('parentId')),
                    'Reply parentId must point to the parent communication')

            Map<String, Object> workItemReplyFeed = findFeedItem(listFeed(taskCode), workItemReply.get('code') as String)
            assertNotNull(workItemReplyFeed, 'Work item reply is missing from work-communication-item')
            assertEquals(workItemCode, workItemReplyFeed.get('parentId'),
                    'work-communication-item must expose the work item as the reply parent')

            return null
        })
    }

    private static Map<String, Object> findWorkItem(String taskCode, String text) {
        String rql = "and(eq(note.type,workTime),elemMatch(path,and(eq(parentId,${taskCode}),eq(directParent,true))))"
        List<Map<String, Object>> items = TestHttp.getRql(WORK_ITEM_URL, rql) as List<Map<String, Object>>
        for (Map<String, Object> item : items) {
            if (noteText(item) == text)
                return item
        }
        return null
    }

    private static String parentCode(Object parentId) {
        if (parentId instanceof Map)
            return (parentId as Map).get('code') as String
        return parentId as String
    }

    private static String createTask(String suffix) {
        return createTaskWithProject(suffix).get('taskCode') as String
    }

    private static String createIncident(String suffix) {
        Map<String, Object> body = [
                name              : "Comment attachment incident ${suffix}",
                dateOfIncident    : LocalDateTime.now(),
                accidentEnd       : LocalDateTime.now().plusDays(365),
                place             : 'Test Place',
                reason            : 'Test Reason',
                transitionToNormal: LocalDateTime.now().plusDays(250)
        ]
        Response response = TestHttp.createEntity(INCIDENT_URL, body)
        return TestHttp.id(response)
    }

    private static Map<String, Object> createTaskWithProject(String suffix) {
        Map<String, Object> companyBody = [name: "Comment reply company ${suffix}"]
        Response companyResponse = TestHttp.createEntity(COMPANY_URL, companyBody)
        String companyCode = TestHttp.id(companyResponse)

        Map<String, Object> projectBody = [
                name    : "Comment reply project ${suffix}",
                customer: companyCode,
        ]
        Response projectResponse = TestHttp.createEntity(PROJECT_URL, projectBody)
        String projectCode = TestHttp.id(projectResponse)

        Map<String, Object> taskBody = [
                name        : "Comment reply task ${suffix}",
                parentItem  : projectCode,
                taskPriority: fetchTaskPriorityCode(),
                taskType    : fetchTaskTypeCode(),
        ]
        Response taskResponse = TestHttp.createEntity(TASK_URL, taskBody)
        return [taskCode: TestHttp.id(taskResponse), projectCode: projectCode]
    }

    private static void createProjectMember(String projectCode, String userCode, String suffix) {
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

    private static void postComment(String taskCode, String text, String parentId, List<Map<String, Object>> attachments = []) {
        Map<String, Object> comment = [
                text       : [content: [[value: text]]],
                attachments: attachments,
        ]
        if (parentId != null)
            comment.put('parentId', parentId)

        Map<String, Object> body = [commentNote: comment]
        TestHttp.updateEntity(TASK_URL + taskCode, body)
    }

    private static List<Map<String, Object>> listComments(String taskCode) {
        String rql = "and(eq(note.type,comment),elemMatch(path,and(eq(parentId,${taskCode}),eq(directParent,true))))"
        return TestHttp.getRql(COMMUNICATION_URL, rql) as List<Map<String, Object>>
    }

    private static Map<String, Object> findComment(String taskCode, String text) {
        for (Map<String, Object> comment : listComments(taskCode)) {
            if (noteText(comment) == text)
                return comment
        }
        return null
    }

    private static Map<String, Object> findGlobalComment(String entityId, String text) {
        String rql = "and(eq(entityId,${entityId}),eq(note.type,comment))"
        List<Map<String, Object>> comments = TestHttp.getRql(COMMENT_URL, rql) as List<Map<String, Object>>
        for (Map<String, Object> comment : comments) {
            if (noteText(comment) == text)
                return comment
        }
        return null
    }

    private static List<Map<String, Object>> listFeed(String taskCode) {
        String rql = "and(eq(entityId,${taskCode}),eq(note.type,comment))"
        return TestHttp.getRql(WORK_COMMUNICATION_ITEM_URL, rql) as List<Map<String, Object>>
    }

    private static List<Map<String, Object>> listFeedAll(String taskCode) {
        String rql = "eq(entityId,${taskCode})"
        return TestHttp.getRql(WORK_COMMUNICATION_ITEM_URL, rql) as List<Map<String, Object>>
    }

    private static Map<String, Object> findFeedItem(List<Map<String, Object>> feed, String code) {
        for (Map<String, Object> item : feed) {
            if (code == (item.get('code') as String))
                return item
        }
        return null
    }

    private static String noteText(Map<String, Object> comment) {
        Map<String, Object> note = comment.get('note') as Map<String, Object>
        if (note == null)
            return null
        Map<String, Object> text = note.get('text') as Map<String, Object>
        if (text == null)
            return null
        List<Map<String, Object>> content = text.get('content') as List<Map<String, Object>>
        if (content == null || content.isEmpty())
            return null
        return content.get(0).get('value') as String
    }

    private static String directParentCode(Map<String, Object> communication) {
        List<Map<String, Object>> path = communication.get('path') as List<Map<String, Object>>
        if (path == null)
            return null
        for (Map<String, Object> item : path) {
            if (item.get('directParent') == Boolean.TRUE)
                return item.get('parentId') as String
        }
        return null
    }

    private static String fetchTaskPriorityCode() {
        List<Map<String, Object>> priorities = TestHttp.getRql(TASK_PRIORITY_URL, 'eq(disabled,false)')
        assert priorities != null && !priorities.isEmpty() : 'No task priority found - need at least one taskPriority in system'
        return priorities.get(0).get('code') as String
    }

    private static String fetchTaskTypeCode() {
        List<Map<String, Object>> taskTypes = TestHttp.getRql(TASK_TYPE_URL, 'eq(disabled,false)')
        assert taskTypes != null && !taskTypes.isEmpty() : 'No task type found - need at least one taskType in system'
        return taskTypes.get(0).get('code') as String
    }
}

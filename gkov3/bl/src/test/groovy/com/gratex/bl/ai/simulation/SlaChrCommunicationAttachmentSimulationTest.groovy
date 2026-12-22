// Generated/modified by AI Kilo Code 7.4.22-gratex-016, used model gti-litellm/deepseek-v4.1-flash
package com.gratex.bl.ai.simulation

import static org.junit.jupiter.api.Assertions.assertEquals

import com.gratex.bl.common.ProjectEntityTestBase
import com.gratex.bl.test.ApiCallTracker
import com.gratex.bl.test.TestContext
import com.gratex.bl.test.TestHttp
import groovy.transform.CompileStatic
import io.restassured.response.Response
import org.junit.jupiter.api.BeforeAll
import org.junit.jupiter.api.DisplayName
import org.junit.jupiter.api.Test
import org.slf4j.Logger
import org.slf4j.LoggerFactory

/**
 * Issue simulation: an SLA CHR comment has an attachment, but the comment feed
 * ({@code /pm/work-communication-item/}) returns the comment without
 * {@code note.attachments}. Saving works - the attachment row exists in
 * {@code global.doc.file} with the matching {@code noteId}/{@code entityId}; loading it
 * into the read model does not.
 *
 * Reported request:
 *
 * <pre>
 * GET /gko/svc/pm/work-communication-item/?eq(entityId,SCHR-26-00000266)
 * -> comment CMNT-26-01424717 is returned without its attachment
 * </pre>
 *
 * Evidence from the dev database for {@code CMNT-26-01424717}:
 * <pre>
 * global.doc.file: fileName=test23.pdf, contentType=application/pdf,
 *                  dmsId=2026-12-11-97cb79ec9e484792a2144a3a47d93b97,
 *                  entityId=CMNT-26-01424717,
 *                  noteId=0b852f2b-4259-45bc-8c34-f9764c53c693
 * </pre>
 *
 * RED-BEFORE-GREEN CONTRACT: this test asserts the CORRECT behaviour (the feed
 * exposes the attachment). It fails on the unfixed application and must turn
 * green only after the read/load defect is fixed.
 *
 * Root cause (current investigation): {@code NoteInterface.attachments} is a
 * {@code global.doc.file} subcollection, but the {@code pm/communication} read
 * returns no attachments for a note whose {@code global.doc.file} rows exist.
 * {@code WorkCommunicationItemModel.resolveNoteAttachments} only copies
 * {@code note.attachments} from that source communication, so the feed stays empty.
 * The attachment metadata is present; the read path does not resolve it.
 *
 * No snapshot is loaded - the issue is reproduced against the existing data
 * ("don't load the db dump").
 *
 * Generated/modified by AI Kilo Code 7.4.22-gratex-016, used model gti-litellm/deepseek-v4.1-flash
 */
@CompileStatic
class SlaChrCommunicationAttachmentSimulationTest {

    private static final ProjectEntityTestBase BASE_TEST = new ProjectEntityTestBase()
    private static final Logger LOG = LoggerFactory.getLogger(SlaChrCommunicationAttachmentSimulationTest)

    private static final String FEED_URL = '/pm/work-communication-item/'
    private static final String COMMUNICATION_URL = '/pm/communication/'
    private static final String APP = 'gko'

    /** Login from the reported JWT ({@code preferred_username}). */
    private static final String USER = 'is.slahead'

    private static final String ENTITY_ID = 'SCHR-26-00000266'
    private static final String COMMENT_CODE = 'CMNT-26-01424717'
    private static final String EXPECTED_DMS_ID = '2026-12-11-97cb79ec9e484792a2144a3a47d93b97'
    private static final String EXPECTED_FILE_NAME = 'test23.pdf'

    @BeforeAll
    static void setupTest() {
        BASE_TEST.init()
        // Intentionally no TestSnapshot.reloadTables(...) - the comment and its
        // attachment already exist in the database.
    }

    @Test
    @DisplayName('REGRESSION: work-communication-item exposes the attachment of CMNT-26-01424717')
    void testFeedExposesCommentAttachment() {
        TestContext.withUserAndApp(USER, APP, () -> {
            ApiCallTracker.clear()

            List<Map<String, Object>> feed = TestHttp.getRql(FEED_URL,
                    "eq(entityId,${ENTITY_ID})".toString())
            Map<String, Object> item = feed.find { Map<String, Object> entry ->
                COMMENT_CODE == entry.get('code')
            } as Map<String, Object>

            assert item != null : "Comment ${COMMENT_CODE} is missing from the feed for ${ENTITY_ID}"

            Map<String, Object> note = item.get('note') as Map<String, Object>
            List<Map<String, Object>> attachments = note?.get('attachments') as List<Map<String, Object>>

            LOG.info('Feed note for {}: {}', COMMENT_CODE, note)
            assert attachments != null && !attachments.isEmpty() :
                    "Expected ${COMMENT_CODE} to expose note.attachments (file ${EXPECTED_FILE_NAME}), " +
                            "but the feed returned: ${note}"

            Map<String, Object> attachment = attachments.find { Map<String, Object> entry ->
                EXPECTED_DMS_ID == entry.get('dmsId')
            } as Map<String, Object>
            assert attachment != null :
                    "Expected attachment dmsId ${EXPECTED_DMS_ID} on ${COMMENT_CODE}, got: ${attachments}"

            assertEquals(EXPECTED_FILE_NAME, attachment.get('fileName'))
            String dmsUrl = attachment.get('dmsUrl') as String
            assertEquals("pm/communication/${COMMENT_CODE}/dms/document/${EXPECTED_DMS_ID}".toString(), dmsUrl)

            Response download = TestHttp.get('/' + dmsUrl + '/content/download', null, 200)
            assert download.body().asByteArray().length > 0 :
                    'Attachment download through dmsUrl must return content'
            return null
        })
    }

    @Test
    @DisplayName('REGRESSION: pm/communication source exposes the same attachment')
    void testCommunicationSourceExposesAttachment() {
        TestContext.withUserAndApp(USER, APP, () -> {
            ApiCallTracker.clear()

            Map<String, Object> communication = TestHttp.getEntityMap(COMMUNICATION_URL + COMMENT_CODE)
            Map<String, Object> note = communication.get('note') as Map<String, Object>
            List<Map<String, Object>> attachments = note?.get('attachments') as List<Map<String, Object>>

            LOG.info('Communication {} note: {}', COMMENT_CODE, note)
            assert attachments != null && !attachments.isEmpty() :
                    "Expected ${COMMENT_CODE} to expose note.attachments on the source communication, " +
                            "but it returned: ${note}"
            assert attachments.any { Map<String, Object> entry -> EXPECTED_DMS_ID == entry.get('dmsId') } :
                    "Expected attachment dmsId ${EXPECTED_DMS_ID} on ${COMMENT_CODE}, got: ${attachments}"
            return null
        })
    }
}

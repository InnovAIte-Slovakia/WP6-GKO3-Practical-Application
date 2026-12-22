// Modified by AI Kilo Code 7.4.22-gratex-016, used model deepseek-v4.1-flash: @BeforeAll setup wrapped in TestContext.withUserAndApp (base test init kept outside)
// Modified by AI Kilo Code 7.4.22-gratex-016, used model gti-litellm/deepseek-v4-flash
// Modified by AI Kilo Code 7.4.22-gratex-016, used model gti-litellm/deepseek-v4-flash: construction tests grouped into baseUrl-prefix subpackages (iso/pm/brq/common)
package com.gratex.bl.ai.construction.common

import com.gratex.bl.common.TestBase
import com.gratex.bl.test.TestContext
import com.gratex.bl.test.TestHttp
import com.gratex.bl.test.TestSnapshot
import groovy.transform.CompileStatic
import org.junit.jupiter.api.AfterAll
import org.junit.jupiter.api.BeforeAll
import org.junit.jupiter.api.Test

/**
 * Construction test for the comment entity used with absences.
 *
 * Modified by AI Kilo Code 7.4.22-gratex-016, used model gti-litellm/deepseek-v4-flash
 */
@CompileStatic
class CommentForAbsenceConstructionTest {

    private static final TestBase BASE_TEST = new TestBase()

    private static final String ABSENCE_URL = '/brq/absence/'
    private static final String COMMENT_URL = '/common/comment/'

    private static final List<String> ABSENCE_IDS = []

    @BeforeAll
    static void snapshotLoad() {
        BASE_TEST.init()
        TestContext.withUserAndApp('ss.pmo', 'gko') {
            File sqlFile = new File(BASE_TEST.getSnapshotRoot('AbsenceConstructionTest'), 'absenceConstructionDump.sql')
            TestSnapshot.reloadTables(sqlFile)
            TestHttp.post('/cache/release', null, [:])
        }
    }

    @AfterAll
    static void snapshotSave() {
        if (!BASE_TEST.allTestRun()) {
            return
        }
        TestContext.withUserAndApp(TestContext.getRandomUserInRole('SS_PMO'), 'gko', () -> {
            File snapshotRoot = BASE_TEST.getSnapshotRoot(CommentForAbsenceConstructionTest)
            TestSnapshot.exportSql(new File(snapshotRoot, 'commentForAbsenceConstructionDump.sql'))
            TestSnapshot.exportJson(new File(snapshotRoot, 'commentForAbsenceConstructionDump.json'))
        })
    }

    @Test
    void generateCommentForAbsence() {
        fetchAbsences()
        ABSENCE_IDS.eachWithIndex { String absenceId, int index ->
            addCommentForAbsence(absenceId, index)
        }
    }

    private static void fetchAbsences() {
        List<Map<String, Object>> absences = TestContext.withUserAndApp(
                TestContext.getRandomUserInRole('SS_PMO'), 'gko') {
            TestHttp.getRql(ABSENCE_URL, '')
        }
        absences.each { absence ->
            ABSENCE_IDS.add(absence.code as String)
        }
    }

    private static void addCommentForAbsence(String absenceId, int index) {
        String user = TestContext.randomUser(TestContext.getRandomUserInRole('SS_PMO'))

        TestContext.withUserAndApp(user, 'gko') {
            Map commentBody = [
                    entityId: absenceId,
            ]
            Map note = [
                    text: [
                            content: [
                                    [
                                            type: 'text',
                                            value: "Note for comment ${System.currentTimeMillis()}",
                                    ],
                            ],
                    ],
                    type: 'comment',
            ]
            commentBody.note = note

            if (index % 5 == 0 && !ABSENCE_IDS.empty) {
                String parentAbsenceId = ABSENCE_IDS[index % ABSENCE_IDS.size()]
                List<Map<String, Object>> parentComment = TestHttp.getRql(COMMENT_URL, "entityId==${parentAbsenceId}")
                if (parentComment && parentComment.size() > 0) {
                    commentBody.parentCommentId = parentComment[0].commentId
                }
            }

            if (index % 3 == 0) { // maybe wont work
                String dmsId =
                        TestContext.withUserAndApp(user, 'gko') {
                            TestHttp.postDms('snapshot/AbsenceConstructionTest/dump.json')
                        }
                List attachments =
                        (dmsId ? [[
                                docType: 'task',
                                dmsId  : dmsId,
                        ]] : [])
                commentBody.note['attachments'] = attachments
            }
            TestHttp.createEntity(COMMENT_URL, commentBody)
        }
    }

}

// Modified by AI Kilo Code 7.4.22-gratex-016, used model deepseek-v4.1-flash: @BeforeAll setup wrapped in TestContext.withUserAndApp (base test init kept outside)
package com.gratex.bl.ai.scenario

import com.gratex.bl.ai.construction.iso.AuditConstructionTest

// Generated/modified by AI RooCode 3.51.1, used model google/claude-sonnet-4-6
// Issue: gko3/gkov3#1 - delete attachments from audit.report
// Bug: when we load audit entity with attachment on report property and then delete them,
// we receive application error 500.

import com.gratex.bl.common.TestBase
import com.gratex.bl.test.TestContext
import com.gratex.bl.test.TestHttp
import com.gratex.bl.test.TestSnapshot
import groovy.transform.CompileStatic
import io.restassured.response.Response
import org.junit.jupiter.api.BeforeAll
import org.junit.jupiter.api.Test
import org.slf4j.Logger
import org.slf4j.LoggerFactory

/**
 * Regression test for issue gko3/gkov3#1 - deleting attachments from the audit
 * report property must not produce application error 500.
 */
@CompileStatic
class DeleteAuditReportAttachmentBugTest extends TestBase {

    private static final Logger LOG = LoggerFactory.getLogger(DeleteAuditReportAttachmentBugTest)

    private static final String AUDIT_URL = '/iso/audit/'

    @BeforeAll
    static void snapshotLoad() {
        TestContext.withUserAndApp('ss.pmo', 'gko', () -> {
            File sqlFile = new File(getSnapshotRoot(AuditConstructionTest), 'auditConstructionDump.sql')
            TestSnapshot.reloadTables(sqlFile)
            TestHttp.post('/cache/release', null, [:])
        })
    }

    @Test
    void deleteAttachmentsFromAuditReport() {
        // Step 1: Locate an audit entity that has attachments on the report property
        List<Map> audits = TestContext.withUserAndApp(
                TestContext.getRandomUserInRole('ISO_TEAM'), 'gko', () -> {
            TestHttp.getRql(AUDIT_URL, 'report.attachments=gt=0')
        }) as List<Map>

        assert audits != null && !audits.empty :
                'No audit entities with report.attachments found in snapshot'

        Map audit = audits[0]
        String auditId = audit._id as String

        // Verify the audit has report attachments before simulating the bug
        Map reportBefore = audit.report as Map
        List reportAttachmentsBefore = reportBefore?.attachments as List
        assert reportAttachmentsBefore != null && !reportAttachmentsBefore.empty :
                "Audit ${auditId} must have report.attachments to simulate the bug"

        LOG.info("Found audit ${auditId} with ${reportAttachmentsBefore.size()} report attachment(s)")

        // Step 2: Simulate the bug - update the audit entity with empty report.attachments (delete them)
        // This should trigger the HTTP 500 error described in issue gko3/gkov3#1
        Map updateBody = [
                report: [
                        text       : reportBefore.text,
                        attachments: []   // clearing attachments to simulate deletion
                ]
        ]

        Response response = TestContext.withUserAndApp(
                TestContext.getRandomUserInRole('ISO_TEAM'), 'gko', () -> {
            TestHttp.updateEntity("${AUDIT_URL}${auditId}", updateBody, 201)
        })

        // Verify the update succeeded (bug would cause HTTP 500 instead of 201)
        assert response.statusCode == 201 :
                'Expected HTTP 201 after deleting report attachments, but got ' +
                "${response.statusCode} - bug gko3/gkov3#1 reproduced"

        // Verify the attachments are actually removed
        Map auditAfter = TestContext.withUserAndApp(
                TestContext.getRandomUserInRole('ISO_TEAM'), 'gko', () -> {
            TestHttp.getEntityMap("${AUDIT_URL}${auditId}")
        })

        Map reportAfter = auditAfter.report as Map
        List reportAttachmentsAfter = reportAfter?.attachments as List

        assert reportAttachmentsAfter == null || reportAttachmentsAfter.empty :
                "report.attachments should be empty after deletion, but found: ${reportAttachmentsAfter}"

        LOG.info("Bug simulation complete: report.attachments successfully deleted from audit ${auditId}")
    }

}

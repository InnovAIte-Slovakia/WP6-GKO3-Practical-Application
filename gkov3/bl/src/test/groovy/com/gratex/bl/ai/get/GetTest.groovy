// Generated/modified by AI Kilo Code 7.4.22-gratex-016, used model deepseek-v4-flash
package com.gratex.bl.ai.get

import com.gratex.bl.common.TestBase
import com.gratex.bl.test.TestContext
import com.gratex.bl.test.TestHttp
import groovy.transform.CompileStatic
import io.restassured.response.Response
import org.junit.jupiter.api.BeforeAll
import org.junit.jupiter.api.Test
import org.slf4j.Logger
import org.slf4j.LoggerFactory

/**
 * Test that sends GET requests to all entity endpoints
 * to verify they are accessible and return valid responses.
 */
@CompileStatic
class GetTest {

    @Delegate
    private static final TestBase BASE_TEST = new TestBase()

    private static final Logger LOG = LoggerFactory.getLogger(GetTest)

    @BeforeAll
    static void init() {
        BASE_TEST.init()
    }

    private static final String USER = 'ss.pmo'
    private static final String APP = 'gko'

    // BRQ (Business Request) URLs
    private static final List<String> BRQ_URLS = [
        '/brq/absence/',
        '/brq/absence-type/',
        '/brq/business-trip/',
        '/brq/business-trip-car/',
        '/brq/computer-type/',
        '/brq/data-access/',
        '/brq/data-access-request-type/',
        '/brq/data-access-type/',
        '/brq/data-system/',
        '/brq/employment/',
        '/brq/employment-change/',
        '/brq/employment-contract/',
        '/brq/employment-position/',
        '/brq/employment-termination/',
        '/brq/information-store/',
        '/brq/information-store-type/',
        '/brq/leave/',
        '/brq/means-of-transport/',
        '/brq/purchase/',
        '/brq/trial-period/',
        '/brq/user-rights/',
        '/brq/user-rights-type/',
    ]

    // Common URLs
    private static final List<String> COMMON_URLS = [
        '/common/currency-enum/',
        '/common/note-type/',
        '/common/working-hours/',
    ]

    // DOC (Documentation) URLs
    private static final List<String> DOC_URLS = [
        '/doc/department/',
        '/doc/division/',
    ]

    // ISO (Information Security) URLs
    private static final List<String> ISO_URLS = [
        '/iso/action-type/',
        '/iso/audit/',
        '/iso/audited-standards/',
        '/iso/audit-type/',
        '/iso/document-type/',
        '/iso/education/',
        '/iso/education-category/',
        '/iso/education-program/',
        '/iso/efficiency-inspection/',
        '/iso/finding/',
        '/iso/importance/',
        '/iso/incident/',
        '/iso/incident-category/',
        '/iso/ismdocument/',
        '/iso/opportunity/',
        '/iso/opportunity-analysis/',
        '/iso/opportunity-impact/',
        '/iso/opportunity-impact-type/',
        '/iso/opportunity-strategy/',
        '/iso/opportunity-type/',
        '/iso/process/',
        '/iso/program-name/',
        '/iso/resulting-action/',
        '/iso/resulting-action-type/',
        '/iso/risk/',
        '/iso/risk-analysis/',
        '/iso/risk-asset/',
        '/iso/risk-asset-category/',
        '/iso/risk-asset-criticality/',
        '/iso/risk-impact/',
        '/iso/risk-impact-score/',
        '/iso/risk-measure/',
        '/iso/risk-probability-score/',
        '/iso/risk-score/',
        '/iso/risk-strategy/',
        '/iso/risk-threat/',
        '/iso/risk-threat-type/',
        '/iso/risk-vulnerability/',
        '/iso/risk-vulnerability-type/',
        '/iso/source/',
        '/iso/suspected-incident/',
        '/iso/type-of-incident/',
    ]

    // PM (Project Management) URLs
    private static final List<String> PM_URLS = [
        '/pm/build/',
        '/pm/change-request/',
        '/pm/chr-status/',
        '/pm/company/',
        '/pm/contract/',
        '/pm/controlling-category/',
        '/pm/controlling-project/',
        '/pm/expert-category/',
        '/pm/expert-level/',
        '/pm/free-tag/',
        '/pm/implementation-category/',
        '/pm/investment-action/',
        '/pm/issue/',
        '/pm/limit/',
        '/pm/milestone/',
        '/pm/project/',
        '/pm/project-doc-type/',
        '/pm/project-environment/',
        '/pm/project-expert-level/',
        '/pm/project-item/',
        '/pm/project-lob/',
        '/pm/project-member/',
        '/pm/project-priority/',
        '/pm/project-role/',
        '/pm/project-tag-role/',
        '/pm/remote/',
        '/pm/request-item/',
        '/pm/service-category/',
        '/pm/service-type/',
        '/pm/sla-bug/',
        '/pm/sla-chr/',
        '/pm/sla-support/',
        '/pm/sla-update/',
        '/pm/support/',
        '/pm/support-type/',
        '/pm/task/',
        '/pm/task-category/',
        '/pm/task-priority/',
        '/pm/task-subtype/',
        '/pm/task-type/',
        '/pm/wait-reason-type/',
        '/pm/work-item/',
    ]

    // Security URLs
    private static final List<String> SECURITY_URLS = [
        '/security/user/',
        '/security/user-role/',
        '/security/user-state/',
    ]

    // All URLs combined
    private static final List<String> ALL_URLS = BRQ_URLS + COMMON_URLS + DOC_URLS + ISO_URLS + PM_URLS + SECURITY_URLS

    @Test
    void testGetBrqUrls() {
        testEntityUrls(BRQ_URLS, 'BRQ')
    }

    @Test
    void testGetCommonUrls() {
        testEntityUrls(COMMON_URLS, 'Common')
    }

    @Test
    void testGetDocUrls() {
        testEntityUrls(DOC_URLS, 'DOC')
    }

    @Test
    void testGetIsoUrls() {
        testEntityUrls(ISO_URLS, 'ISO')
    }

    @Test
    void testGetPmUrls() {
        testEntityUrls(PM_URLS, 'PM')
    }

    @Test
    void testGetSecurityUrls() {
        testEntityUrls(SECURITY_URLS, 'Security')
    }

    @Test
    void testGetAllUrls() {
        testEntityUrls(ALL_URLS, 'All')
    }

    private static void testEntityUrls(List<String> urls, String category) {
        TestContext.withUserAndApp(USER, APP, () -> {
            int successCount = 0
            int failureCount = 0
            List<String> failedUrls = []

            urls.each { String url ->
                try {
                    Response response = TestHttp.get(url)
                    assert response != null : "Response should not be null for $url"
                    assert response.statusCode < 400 :
                        "Response status code should be < 400 for $url, got: ${response.statusCode}"
                    successCount++
                    LOG.info("✓ GET $url - Status: ${response.statusCode}")
                } catch (ConnectException | SocketTimeoutException e) {
                    failureCount++
                    failedUrls.add(url)
                    LOG.info("✗ GET $url - Error: ${e.message}")
                }
            }

            LOG.info("\n--- $category Summary ---")
            LOG.info("Total: ${urls.size()}")
            LOG.info("Success: $successCount")
            LOG.info("Failures: $failureCount")
            if (failedUrls) {
                LOG.info("Failed URLs: $failedUrls")
            }

            assert failureCount == 0 : "All $category GET requests should succeed. Failed: $failedUrls"
        })
    }

}

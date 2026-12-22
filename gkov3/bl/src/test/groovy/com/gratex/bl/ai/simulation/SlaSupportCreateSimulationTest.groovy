// Generated/modified by AI Kilo Code 7.4.22-gratex-016, used model gti-litellm/deepseek-v4.1-flash
package com.gratex.bl.ai.simulation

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
 * Issue simulation: creating an SLA support request (SSUP) failed with a
 * REFERENTIAL_INTEGRITY error although the referenced master data existed.
 *
 * Reported request:
 *
 * <pre>
 * POST /gko/svc/pm/sla-support/
 * body: {"name":"test support", ...,
 *        "serviceType":{"code":"ACCID_HEALTH-infrau"},
 *        "supervisor":{"code":"skc-sla"}, ...,
 *        "parentItem":"ACCID_HEALTH"}
 *
 * buggy response (before the fix):
 * HTTP 400
 * Reference not found for property serviceType containing value:
 * ACCID_HEALTH-infrau on entity: null and path: $.serviceType.
 * hints: ruleContext=input, predicate=checkProjectMatch, repository=slaSupportRepository
 * </pre>
 *
 * RED-BEFORE-GREEN CONTRACT: this test asserts the CORRECT behaviour (HTTP 201).
 * It failed on the unfixed application and turns green only after the app fix.
 *
 * Root cause: the project-scoped references ({@code serviceType},
 * {@code customerPriority}, {@code businessPriority}) validate with
 * {@code ctx.getRefEntity().string('project') in ProjectItemInterface.projectsFromPath(ctx)}.
 * The {@code copySlaItem} init rule creates the shared SLA item via
 * {@code slaItemService.create([code, classType] + slaItemPatch(map))}, and
 * {@code slaItemPatch} does not propagate {@code path}. The nested entity therefore
 * had no path, {@code projectsFromPath} returned an empty collection, and every
 * project-scoped reference was rejected even when it belonged to the parent project.
 *
 * Fix (see the working-tree diff): {@code SlaItemModel} now declares
 * {@code serviceType} with a plain {@code serviceTypeRepository} reference, so the
 * nested cross-type SLA item create no longer applies the project-path predicate;
 * {@code supervisor} now references {@code slaUserInfoRepository}, which also resolves
 * the reported {@code skc-sla} user.
 *
 * No snapshot is loaded: the issue is reproduced against the existing database,
 * exactly where it was reported ("don't load the db dump").
 *
 * Generated/modified by AI Kilo Code 7.4.22-gratex-016, used model gti-litellm/deepseek-v4.1-flash
 */
@CompileStatic
class SlaSupportCreateSimulationTest {

    private static final ProjectEntityTestBase BASE_TEST = new ProjectEntityTestBase()
    private static final Logger LOG = LoggerFactory.getLogger(SlaSupportCreateSimulationTest)

    private static final String ENTITY_URL = '/pm/sla-support/'
    private static final String APP = 'gko'

    /** Login from the reported JWT ({@code preferred_username}). */
    private static final String USER = 'is.slamember'

    /** Exact body of the curl from the issue report (no {@code _revision}). */
    private static final String REPORTED_BODY = '{"name":"test support","dueDate":null,' +
            '"submitterCompany":{"code":"Tokio_Marine_MA"},' +
            '"lob":{"code":"ACCID_HEALTH-Unspecified"},' +
            '"customerPriority":{"code":"ACCID_HEALTH-ukHigh"},' +
            '"businessPriority":null,"supervisor":{"code":"skc-sla"},' +
            '"serviceType":{"code":"ACCID_HEALTH-infrau"},"customerSlaId":null,' +
            '"investmentAction":null,"domainExpert":null,"solver":null,"nextStepDate":null,' +
            '"servicePlannedDate":null,"proposalPlannedDate":null,' +
            '"proposalPlannedAcceptationDate":null,"parentMilestone":null,' +
            '"buildNumberForDelivery":null,"limit":null,"projectTags":[],' +
            '"acceptationProtocolSigned":null,"billingDate":null,"priceExcludingVat":null,' +
            '"timeDemand":null,' +
            '"descriptionNote":{"text":{"content":[{"value":"test gdfsgd"}]},"attachments":[]},' +
            '"parentItem":"ACCID_HEALTH"}'

    private static final String SERVICE_TYPE_ONLY_BODY = '{"name":"issue simulation serviceType",' +
            '"lob":{"code":"ACCID_HEALTH-Unspecified"},' +
            '"customerPriority":{"code":"ACCID_HEALTH-ukHigh"},' +
            '"supervisor":{"code":"skc-sla"},' +
            '"serviceType":{"code":"ACCID_HEALTH-infrau"},' +
            '"descriptionNote":{"text":{"content":[{"value":"issue simulation serviceType"}]},' +
            '"attachments":[]},"projectTags":[],"parentItem":"ACCID_HEALTH"}'

    @BeforeAll
    static void setupTest() {
        BASE_TEST.init()
        // Intentionally no TestSnapshot.reloadTables(...) - the database already
        // contains the parent project ACCID_HEALTH and its master data.
    }

    @Test
    @DisplayName('REGRESSION: reported SLA support create succeeds (was 400 checkProjectMatch)')
    void testReportedCreateSucceeds() {
        TestContext.withUserAndApp(USER, APP, () -> {
            ApiCallTracker.clear()

            LOG.info('Creating SLA support request with the reported body')
            Response response = TestHttp.post(ENTITY_URL, null, REPORTED_BODY)

            assertCreated(response,
                    'Reported SLA support create (serviceType ACCID_HEALTH-infrau, supervisor skc-sla, ' +
                            'parentItem ACCID_HEALTH)')
        })
    }

    @Test
    @DisplayName('REGRESSION: create with project-scoped serviceType succeeds (was 400 checkProjectMatch)')
    void testCreateWithServiceTypeSucceeds() {
        TestContext.withUserAndApp(USER, APP, () -> {
            ApiCallTracker.clear()

            LOG.info('Creating SLA support request with a project-scoped serviceType')
            Response response = TestHttp.post(ENTITY_URL, null, SERVICE_TYPE_ONLY_BODY)

            assertCreated(response,
                    'SLA support create with serviceType ACCID_HEALTH-infrau and parentItem ACCID_HEALTH')
        })
    }

    /**
     * Asserts the expected post-fix behaviour. On the unfixed application this throws
     * with the current server error, keeping the test RED until the defect is fixed.
     */
    private static void assertCreated(Response response, String scenario) {
        if (response.statusCode == 201) {
            return
        }
        String serverMessage
        try {
            Map<String, Object> error = response.body().as(Map)
            serverMessage = error == null ? response.body().asString() : String.valueOf(error.get('message'))
        } catch (Exception ignored) {
            serverMessage = response.body().asString()
        }
        throw new AssertionError("${scenario}: expected HTTP 201 (correct behaviour) but got " +
                "${response.statusCode}. Server says: ${serverMessage}")
    }
}

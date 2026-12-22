// Modified by AI Kilo Code 7.4.22-gratex-016, used model deepseek-v4.1-flash: @BeforeAll setup wrapped in TestContext.withUserAndApp (base test init kept outside)
// Generated/modified by AI Kilo Code 7.4.22-gratex-016, used model gti-litellm/deepseek-v4-flash
// Issue: gko3/gkov3#54 - C49 Madness: Unicode null bytes in destinationCity cause REFERENTIAL_INTEGRITY_ERROR
// Reproduces: POST /brq/business-trip/ with destinationCity containing null bytes + control chars.
package com.gratex.bl.ai.scenario

import com.gratex.bl.ai.construction.brq.BusinessTripConstructionTest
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
 * Regression test for issue gko3/gkov3#54 - C49 Madness.
 *
 * Reproduces POST /brq/business-trip/ with a destinationCity containing Unicode null bytes
 * and control characters, which triggers a misleading REFERENTIAL_INTEGRITY_ERROR on the
 * unrelated `requester` field instead of a clear validation error on destinationCity itself.
 */
@CompileStatic
class BusinessTripNullBytesDestinationCityBugTest {

    private static final Logger LOG = LoggerFactory.getLogger(BusinessTripNullBytesDestinationCityBugTest)

    private static final TestBase BASE_TEST = new TestBase()

    private static final String BUSINESS_TRIP_URL = '/brq/business-trip/'
    private static final String USER = 'ss.pmo'

    @BeforeAll
    static void setupTest() {
        BASE_TEST.init()
        TestContext.withUserAndApp(USER, 'gko', () -> {
            File sqlFile = new File(BASE_TEST.getSnapshotRoot(BusinessTripConstructionTest),
                    'businessTripConstructionDump.sql')
            TestSnapshot.reloadTables(sqlFile)
            TestHttp.post('/cache/release', null, [:] as Map<String, Object>)
        })
    }

    @Test
    void nullBytesInDestinationCityCauseMisleadingError() {
        TestContext.withUserAndApp(USER, 'gko', () -> {
            // Exact payload of reported call C49 from issue gko3/gkov3#54
            Map body = [
                    timeFrom        : '2026-07-01T11:55:54.614244',
                    timeTo          : '2026-07-02T11:55:54.614274',
                    destinationCity : '\u0000\u0001\u007F\u00FF\u0080\u00FE\u00EF\u00FF',
                    meansOfTransport: 'CAR',
//                    requester       : USER,
            ]

            // Reported actual behavior: HTTP 400 with REFERENTIAL_INTEGRITY_ERROR blaming `requester`
            Response response = TestHttp.createEntity(BUSINESS_TRIP_URL, body)
            Map errorBody = response.body().as(Map)

            LOG.info("Received status ${response.statusCode}, error: ${errorBody.error}, message: ${errorBody.message}")

            // The bug: null bytes in destinationCity produce a misleading error on the unrelated `requester` field.
            // Expected instead: sanitization of control chars OR a clear validation error on destinationCity itself.
            assert errorBody.error != 'ValidationExceptions.REFERENTIAL_INTEGRITY_ERROR' :
                    'BUG gko3/gkov3#54 reproduced: misleading REFERENTIAL_INTEGRITY_ERROR ' +
                    'on requester for null-byte destinationCity'
        })
    }

}

// Modified by AI Kilo Code 7.4.22-gratex-016, used model deepseek-v4.1-flash: @BeforeAll setup wrapped in TestContext.withUserAndApp (base test init kept outside)
// Generated/modified by AI Kilo Code 7.8.27, used model litellm/deepseek-v4.1-flash
package com.gratex.bl.ai.scenario

import com.gratex.bl.common.TestBase
import com.gratex.bl.init.InitDump
import com.gratex.bl.test.TestContext
import com.gratex.bl.test.TestHttp
import com.gratex.bl.test.TestSnapshot
import groovy.transform.CompileStatic
import org.junit.jupiter.api.BeforeAll
import org.junit.jupiter.api.Test

import java.time.LocalDateTime

/**
 * Verifies that the odometer readings are optional while a company-car business trip is created
 * and approved, but mandatory when it is realized. Zero values (submitted by clients for untouched
 * numeric inputs) count as not filled. Plain business trips must keep realizing without odometer
 * values because they do not carry those fields.
 */
@CompileStatic
class BusinessTripCarOdometerRealizeTest {

    private static final TestBase BASE_TEST = new TestBase()

    private static final String BUSINESS_TRIP_URL = '/brq/business-trip/'
    private static final String BUSINESS_TRIP_CAR_URL = '/brq/business-trip-car/'

    private static final String USER = 'sd.sdsmember'
    private static final String PMO = 'ss.pmo'

    @BeforeAll
    static void setupTest() {
        BASE_TEST.init()
        TestContext.withUserAndApp(TestContext.getRandomUserInRole('SS_PMO'), 'gko', () -> {
            File sqlFile = new File(BASE_TEST.getSnapshotRoot(InitDump), 'emptyDump.sql')
            TestSnapshot.reloadTables(sqlFile)
            TestHttp.post('/cache/release', null, [:] as Map<String, Object>)
        })
    }

    @Test
    void realizeWithoutOdometerFailsForCarTrip() {
        TestContext.withUserAndApp(USER, 'gko', () -> {
            String entityUrl = BUSINESS_TRIP_CAR_URL + createCarTrip()

            TestContext.withUserAndApp(PMO, 'gko', () -> {
                TestHttp.updateWorkflowEntity(entityUrl, 'approve', [:], 201)

                TestHttp.updateWorkflowEntity(entityUrl, 'realize', [:], 400)

                TestHttp.updateWorkflowEntity(entityUrl, 'realize', [
                        initialOdometerValue: 10000,
                        finalOdometerValue  : 10150,
                ] as Map<String, Serializable>, 201)
            })
        })
    }

    @Test
    void realizeWithZeroOdometerFailsForCarTrip() {
        TestContext.withUserAndApp(USER, 'gko', () -> {
            String entityUrl = BUSINESS_TRIP_CAR_URL + createCarTrip()

            TestContext.withUserAndApp(PMO, 'gko', () -> {
                TestHttp.updateWorkflowEntity(entityUrl, 'approve', [:], 201)

                // untouched numeric inputs are submitted as 0 by the client
                TestHttp.updateWorkflowEntity(entityUrl, 'realize', [
                        initialOdometerValue: 0,
                        finalOdometerValue  : 0,
                ] as Map<String, Serializable>, 400)

                TestHttp.updateWorkflowEntity(entityUrl, 'realize', [
                        initialOdometerValue: 10000,
                        finalOdometerValue  : 10150,
                ] as Map<String, Serializable>, 201)
            })
        })
    }

    @Test
    void realizeWithoutOdometerStillWorksForPlainBusinessTrip() {
        TestContext.withUserAndApp(USER, 'gko', () -> {
            Map<String, Serializable> body = [
                    destinationCity : 'Kosice',
                    timeFrom        : LocalDateTime.now().plusDays(1).toString(),
                    timeTo          : LocalDateTime.now().plusDays(2).toString(),
                    meansOfTransport: 'CAR',
                    customerName    : 'Customer',
            ]
            String entityUrl = BUSINESS_TRIP_URL + TestHttp.id(TestHttp.createEntity(BUSINESS_TRIP_URL, body))

            TestContext.withUserAndApp(PMO, 'gko', () -> {
                TestHttp.updateWorkflowEntity(entityUrl, 'approve', [:], 201)
                TestHttp.updateWorkflowEntity(entityUrl, 'realize', [:], 201)
            })
        })
    }

    private static String createCarTrip() {
        Map<String, Serializable> body = [
                destinationCity   : 'Bratislava',
                destinationStreet : 'Obchodna 1',
                timeFrom          : LocalDateTime.now().plusDays(1).toString(),
                timeTo            : LocalDateTime.now().plusDays(2).toString(),
                registrationNumber: 'BA-000XY',
                foreignTrip       : false,
                customerName      : 'Customer',
        ]
        return TestHttp.id(TestHttp.createEntity(BUSINESS_TRIP_CAR_URL, body))
    }
}

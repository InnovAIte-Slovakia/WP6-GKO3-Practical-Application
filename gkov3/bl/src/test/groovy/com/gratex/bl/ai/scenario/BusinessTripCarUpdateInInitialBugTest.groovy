// Modified by AI Kilo Code 7.4.22-gratex-016, used model deepseek-v4.1-flash: @BeforeAll setup wrapped in TestContext.withUserAndApp (base test init kept outside)
// Generated/modified by AI Kilo Code 7.8.1-gratex-019, used model litellm/deepseek-v4.1-flash
// Issue: BTRC update in state Initial fails with "Unwanted property" for car-specific fields
// (registrationNumber, destinationStreet, passengers).
package com.gratex.bl.ai.scenario

import com.gratex.bl.common.TestBase
import com.gratex.bl.init.InitDump
import com.gratex.bl.test.TestContext
import com.gratex.bl.test.TestHttp
import com.gratex.bl.test.TestSnapshot
import groovy.transform.CompileStatic
import io.restassured.response.Response
import org.junit.jupiter.api.BeforeAll
import org.junit.jupiter.api.Test
import org.slf4j.Logger
import org.slf4j.LoggerFactory

import java.time.LocalDateTime

/**
 * Regression test for BTRC (businessTripCar) update in the Initial state.
 *
 * The businessTripCar entity extends the businessTrip model, but the shared
 * businessTripWorkflow validates update actions against the base businessTrip model.
 * As a result every car-specific property (registrationNumber, destinationStreet,
 * passengers, odometer values, ...) is rejected with "Unwanted property" even though
 * it is a valid part of the BTRC model and was accepted on creation.
 */
@CompileStatic
class BusinessTripCarUpdateInInitialBugTest {

    private static final Logger LOG = LoggerFactory.getLogger(BusinessTripCarUpdateInInitialBugTest)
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
    void updateInInitialAcceptsCarSpecificProperties() {
        TestContext.withUserAndApp(USER, 'gko', () -> {
            String userCode = TestContext.getUserCodes([USER])[0]
            Map<String, Serializable> createBody = [
                    destinationCity     : 'Bratislava',
                    destinationStreet   : 'Obchodna 1',
                    timeFrom            : LocalDateTime.now().plusDays(1).toString(),
                    timeTo              : LocalDateTime.now().plusDays(2).toString(),
                    distance            : 150,
                    registrationNumber  : 'BA-000XY',
                    foreignTrip         : false,
                    initialOdometerValue: 10000,
                    finalOdometerValue  : 10150,
                    customerName        : 'Customer',
                    passengers          : [userCode],
            ]

            Response createResponse = TestHttp.createEntity(BUSINESS_TRIP_CAR_URL, createBody)
            String entityId = TestHttp.id(createResponse)
            LOG.info('Created BTRC {}', entityId)

            Map<String, Serializable> updateBody = [
                    destinationCity     : 'Bratislava',
                    destinationStreet   : 'Obchodna 2',
                    timeFrom            : createBody.timeFrom,
                    timeTo              : createBody.timeTo,
                    distance            : 160,
                    registrationNumber  : 'BA-111ZZ',
                    foreignTrip         : false,
                    initialOdometerValue: 10000,
                    finalOdometerValue  : 10160,
                    customerName        : 'Customer',
                    passengers          : [userCode],
            ]

            TestHttp.updateWorkflowEntity(BUSINESS_TRIP_CAR_URL + entityId, 'update', updateBody, 201)

            Map entity = TestHttp.getEntityMap(BUSINESS_TRIP_CAR_URL + entityId)
            assert entity.registrationNumber == 'BA-111ZZ'
            assert entity.destinationStreet == 'Obchodna 2'
            assert entity.distance == 160
            List passengerRefs = entity.passengers as List
            assert passengerRefs.collect { it instanceof Map ? (it as Map).code : it } == [userCode]
        })
    }

    @Test
    void businessTripWorkflowStillWorks() {
        TestContext.withUserAndApp(USER, 'gko', () -> {
            Map<String, Serializable> createBody = [
                    destinationCity : 'Kosice',
                    timeFrom        : LocalDateTime.now().plusDays(1).toString(),
                    timeTo          : LocalDateTime.now().plusDays(2).toString(),
                    meansOfTransport: 'CAR',
                    customerName    : 'Customer',
            ]

            Response createResponse = TestHttp.createEntity(BUSINESS_TRIP_URL, createBody)
            String entityId = TestHttp.id(createResponse)
            LOG.info('Created BTR {}', entityId)
            String entityUrl = BUSINESS_TRIP_URL + entityId

            // initial -> update
            TestHttp.updateWorkflowEntity(entityUrl, 'update', [
                    destinationCity: 'Presov',
                    customerName   : 'Customer 2',
            ] as Map<String, Serializable>, 201)
            assertBusinessTripState(entityUrl, 'initial')

            TestContext.withUserAndApp(PMO, 'gko', () -> {
                TestHttp.updateWorkflowEntity(entityUrl, 'approve', [:], 201)
                assertBusinessTripState(entityUrl, 'approved')

                TestHttp.updateWorkflowEntity(entityUrl, 'update', [
                        customerName: 'Customer 3',
                ] as Map<String, Serializable>, 201)
                assertBusinessTripState(entityUrl, 'approved')

                TestHttp.updateWorkflowEntity(entityUrl, 'realize', [:], 201)
                assertBusinessTripState(entityUrl, 'realized')

                TestHttp.updateWorkflowEntity(entityUrl, 'update', [
                        customerName: 'Customer realized',
                ] as Map<String, Serializable>, 201)
                assertBusinessTripState(entityUrl, 'realized')

                TestHttp.updateWorkflowEntity(entityUrl, 'supplementation', [:], 201)
                assertBusinessTripState(entityUrl, 'approved')

                TestHttp.updateWorkflowEntity(entityUrl, 'reject', [:], 201)
                assertBusinessTripState(entityUrl, 'rejected')
            })

            // cancel path from initial
            Response cancelCreateResponse = TestHttp.createEntity(BUSINESS_TRIP_URL, createBody)
            String cancelEntityId = TestHttp.id(cancelCreateResponse)
            String cancelEntityUrl = BUSINESS_TRIP_URL + cancelEntityId
            TestHttp.updateWorkflowEntity(cancelEntityUrl, 'cancel', [:], 201)
            assertBusinessTripState(cancelEntityUrl, 'canceled')

            Map entity = TestHttp.getEntityMap(entityUrl)
            assert entity.destinationCity == 'Presov'
        })
    }

    private static void assertBusinessTripState(String entityUrl, String expectedState) {
        Map entity = TestHttp.getEntityMap(entityUrl)
        Map workflow = entity.get('workflow') as Map
        Map state = workflow.get('state') as Map
        assert state.get('code') == expectedState
    }
}

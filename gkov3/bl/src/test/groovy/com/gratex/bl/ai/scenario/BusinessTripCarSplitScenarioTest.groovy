// Generated/modified by AI Kilo Code 7.8.1-gratex-019, used model litellm/deepseek-v4.1-flash
package com.gratex.bl.ai.scenario

import com.gratex.bl.common.RequestTestBase
import com.gratex.bl.test.TestContext
import com.gratex.bl.test.TestHttp
import com.gratex.bl.test.TestPrint
import groovy.transform.CompileStatic
import io.restassured.response.Response
import org.junit.jupiter.api.BeforeAll
import org.junit.jupiter.api.Test
import org.slf4j.Logger
import org.slf4j.LoggerFactory

import java.time.LocalDateTime

import static org.junit.jupiter.api.Assertions.assertEquals
import static org.junit.jupiter.api.Assertions.assertFalse
import static org.junit.jupiter.api.Assertions.assertNotNull

/**
 * Scenario test: create a businessTripCar with four passengers so that it splits into four
 * separate businessTrips, then GET the car and print the response (including the calculated
 * businessTrips array) for manual inspection. No snapshot is loaded - the test runs against
 * the current database state.
 */
@CompileStatic
class BusinessTripCarSplitScenarioTest {

    private static final RequestTestBase REQUEST_BASE_TEST = new RequestTestBase()
    private static final Logger LOG = LoggerFactory.getLogger(BusinessTripCarSplitScenarioTest)

    private static final String BUSINESS_TRIP_URL = '/brq/business-trip/'
    private static final String BUSINESS_TRIP_CAR_URL = '/brq/business-trip-car/'

    @BeforeAll
    static void init() {
        REQUEST_BASE_TEST.init()
    }

    @Test
    void createBtrcWithPassengerSplitAndGet() {
        String requesterLogin = TestContext.getRandomUserInRole('SS_PMO')
        String requesterCode = TestContext.withUserAndApp(requesterLogin, 'gko', () -> {
            List<String> codes = TestContext.getUserCodes([requesterLogin])
            return codes.isEmpty() ? null : codes[0]
        })

        List<String> passengerCodes = RequestTestBase.testUsers()
                .findAll { String code -> code != requesterCode }
                .take(4)
        assertEquals(4, passengerCodes.size(), 'Need at least 4 configured users different from the requester')
        LOG.info('Using requester {} ({}) and passengers {}', requesterLogin, requesterCode, passengerCodes)

        // ── Step 1: create BTRC with 4 passengers -> split creates 4 child BTRs ──
        String btrcId = TestContext.withUserAndApp(requesterLogin, 'gko', () -> {
            Map<String, Serializable> body = [
                    destinationCity     : 'Bratislava',
                    destinationStreet   : 'Obchodna 1',
                    registrationNumber  : 'BA-123XY',
                    timeFrom            : LocalDateTime.now().plusDays(1).toString(),
                    timeTo              : LocalDateTime.now().plusDays(2).toString(),
                    foreignTrip         : false,
                    initialOdometerValue: 10000,
                    finalOdometerValue  : 10150,
                    distance            : 150,
                    customerName        : 'Split manual check',
                    passengers          : passengerCodes,
            ] as Map<String, Serializable>

            Response response = TestHttp.createEntity(BUSINESS_TRIP_CAR_URL, body)
            return TestHttp.id(response)
        })
        assertNotNull(btrcId, 'BTRC creation failed')
        LOG.info('Created BTRC {}', btrcId)

        // ── Step 2: find the businessTrip created by the split ──────────────────
        List<Map<String, Object>> splitTrips = TestContext.withUserAndApp(requesterLogin, 'gko', () -> {
            return TestHttp.getRql(BUSINESS_TRIP_URL, "eq(businessTripCar,${btrcId})")
        })
        assertFalse(splitTrips.isEmpty(), "No businessTrip was created for BTRC ${btrcId}")
        assertEquals(4, splitTrips.size(), "Expected 4 split businessTrips for BTRC ${btrcId}")

        Set<String> splitTripCodes = splitTrips.collect { Map<String, Object> trip -> trip.code as String } as Set<String>
        Set<String> splitRequesters = splitTrips.collect { Map<String, Object> trip -> refCode(trip.requester) } as Set<String>
        assertEquals(passengerCodes as Set<String>, splitRequesters,
                'Every split businessTrip should have one of the passengers as requester')
        LOG.info('Split businessTrips {} created for passengers {}', splitTripCodes, passengerCodes)

        // ── Step 3: GET the BTRC and print it for manual inspection ─────────────
        Map<String, Object> btrc = TestContext.withUserAndApp(requesterLogin, 'gko', () -> {
            return TestHttp.getEntityMap(BUSINESS_TRIP_CAR_URL + btrcId)
        })
        String prettyBtrc = TestPrint.printJson(btrc)
        LOG.info('GET {}{} response for manual inspection:\n{}', BUSINESS_TRIP_CAR_URL, btrcId, prettyBtrc)

        List splitBusinessTrips = (List) btrc.businessTrips
        assertNotNull(splitBusinessTrips, 'GET response must contain the calculated businessTrips array')
        assertEquals(splitTripCodes, splitBusinessTrips.collect { Object item -> refCode(item) } as Set<String>,
                'businessTrips array must contain all split businessTrip codes')

        // ── Step 4: GET every child BTR and print it for manual inspection ──────
        splitTripCodes.each { String splitTripCode ->
            Map<String, Object> child = TestContext.withUserAndApp(requesterLogin, 'gko', () -> {
                return TestHttp.getEntityMap(BUSINESS_TRIP_URL + splitTripCode)
            })
            String prettyChild = TestPrint.printJson(child)
            LOG.info('GET {}{} response for manual inspection:\n{}', BUSINESS_TRIP_URL, splitTripCode, prettyChild)
            assertEquals(btrcId, refCode(child.businessTripCar),
                    "Child businessTrip ${splitTripCode} must reference the original businessTripCar")
        }
    }

    private static String refCode(Object value) {
        if (value instanceof Map) return (value as Map).code as String
        return value as String
    }
}

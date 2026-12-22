// Generated/modified by AI Kilo Code 7.8.1-gratex-019, used model litellm/deepseek-v4.1-flash
package com.gratex.bl.ai.scenario

import com.gratex.bl.common.RequestTestBase
import com.gratex.bl.test.TestContext
import com.gratex.bl.test.TestHttp
import groovy.transform.CompileStatic
import io.restassured.response.Response
import org.junit.jupiter.api.Assumptions
import org.junit.jupiter.api.BeforeAll
import org.junit.jupiter.api.Test
import org.slf4j.Logger
import org.slf4j.LoggerFactory

import java.time.LocalDateTime

import static org.junit.jupiter.api.Assertions.assertEquals
import static org.junit.jupiter.api.Assertions.assertNotNull
import static org.junit.jupiter.api.Assertions.assertNull
import static org.junit.jupiter.api.Assertions.assertTrue

/**
 * Regression test for the passenger split on the UPDATE path of businessTripCar.
 *
 * Original bug (observed 2026-11-05, BTRC-26-00000135/136):
 *  - ObjectTraverse.apply(EntityContext, Map) - the overload used for init/input rules -
 *    did not copy entityId into CoreRuleContext (ObjectTraverse.java:281-288), so inside
 *    an input rule ctx.entityId was always null.
 *  - BusinessTripCarModel.split therefore always took the create branch, also on updates.
 *    Every update of a BTRC with non-empty passengers recreated child BTRs for all
 *    passengers except the requester (duplicates).
 *
 * Fixed by gating the split with ctx.isNew() and by comparing passenger values with the
 * persisted original, so an update only generates BTRs for newly added passengers.
 *
 * These tests run against a live server (localhost:8060), so the server must be restarted
 * with the current build before running them.
 */
@CompileStatic
class BusinessTripCarPassengerSplitOnUpdateBugTest {

    private static final RequestTestBase REQUEST_BASE_TEST = new RequestTestBase()
    private static final Logger LOG = LoggerFactory.getLogger(BusinessTripCarPassengerSplitOnUpdateBugTest)

    private static final String BUSINESS_TRIP_URL = '/brq/business-trip/'
    private static final String BUSINESS_TRIP_CAR_URL = '/brq/business-trip-car/'

    @BeforeAll
    static void init() {
        REQUEST_BASE_TEST.init()
    }

    @Test
    void updateThatAddsPassengerMustCreateChildBusinessTrip() {
        String requesterLogin = TestContext.getRandomUserInRole('SS_PMO')
        String requesterCode = userCode(requesterLogin)
        assertNotNull(requesterCode, 'Could not resolve requester user code')

        List<String> passengers = passengersFor(requesterCode, 2)
        assertEquals(2, passengers.size(), 'Need at least 2 configured users different from the requester')
        String firstPassenger = passengers[0]
        String newPassenger = passengers[1]

        Response createResponse = createCar(requesterLogin, carBody('Obchodna 1', [firstPassenger], null))
        String btrcId = TestHttp.id(createResponse)
        assertNotNull(btrcId, 'BTRC creation failed')
        LOG.info('Created BTRC {} with passengers {}', btrcId, [firstPassenger])

        List<Map<String, Object>> childrenAfterCreate = childrenOf(requesterLogin, btrcId)
        assertEquals(1, childrenAfterCreate.size(), 'Create path should split one child BTR per passenger')
        assertEquals([firstPassenger] as Set, requesterCodes(childrenAfterCreate))

        Response updateResponse = null
        Throwable updateFailure = null
        try {
            updateResponse = updateCar(requesterLogin, btrcId, carBody('Obchodna 2', [firstPassenger, newPassenger], null))
        } catch (Throwable t) {
            updateFailure = t
        }
        if (updateResponse != null) {
            LOG.info('Update adding passenger {} returned {}: {}', newPassenger, updateResponse.statusCode(), updateResponse.body().asString())
        } else {
            LOG.error('Update adding passenger {} failed', newPassenger, updateFailure)
        }
        assertNull(updateFailure, "Update adding passenger ${newPassenger} failed: ${updateFailure}")
        assertEquals(201, updateResponse.statusCode(), 'Update adding a passenger should succeed')

        List<Map<String, Object>> childrenAfterUpdate = childrenOf(requesterLogin, btrcId)
        Set<String> requestersAfterUpdate = requesterCodes(childrenAfterUpdate)
        LOG.info('After update children are {} with requesters {}',
                childrenAfterUpdate.collect { Map<String, Object> trip -> trip.code }, requestersAfterUpdate)

        assertEquals(2, childrenAfterUpdate.size(),
                "Update adding passenger ${newPassenger} must not recreate child BTRs for existing passengers; actual requesters: ${requestersAfterUpdate}")
        assertEquals([firstPassenger, newPassenger] as Set, requestersAfterUpdate,
                'Split BTRs must have the passengers as requesters')
    }

    @Test
    void updateAddingNewTopLevelKeyMustNotUsePropertyNameAsRequester() {
        String requesterLogin = TestContext.getRandomUserInRole('SS_PMO')
        String requesterCode = userCode(requesterLogin)
        assertNotNull(requesterCode, 'Could not resolve requester user code')

        List<String> passengers = passengersFor(requesterCode, 1)
        assertTrue(!passengers.isEmpty(), 'Need at least 1 configured user different from the requester')
        String passenger = passengers[0]

        Response createResponse = createCar(requesterLogin, minimalCarBody('Obchodna 3', [passenger]))
        String btrcId = TestHttp.id(createResponse)
        assertNotNull(btrcId, 'BTRC creation failed')

        Map<String, Object> created = TestContext.withUserAndApp(requesterLogin, 'gko', () -> {
            return TestHttp.getEntityMap(BUSINESS_TRIP_CAR_URL + btrcId)
        }) as Map<String, Object>
        LOG.info('BTRC {} persisted keys: {}', btrcId, created.keySet())

        List<String> candidates = ['customerName', 'foreignTrip', 'distance', 'finalOdometerValue', 'initialOdometerValue']
        String newKey = candidates.find { String key -> !created.containsKey(key) }
        Assumptions.assumeTrue(newKey != null,
                "None of ${candidates} is absent on the created BTRC; cannot probe the new-key update branch")

        Map<String, Serializable> updateBody = new LinkedHashMap<>(minimalCarBody('Obchodna 4', [passenger]))
        updateBody.put(newKey, newKeyValue(newKey))

        Response updateResponse = null
        Throwable updateFailure = null
        try {
            updateResponse = updateCar(requesterLogin, btrcId, updateBody)
        } catch (Throwable t) {
            updateFailure = t
        }
        if (updateResponse != null) {
            LOG.info('Update adding new top-level key {} returned {}: {}', newKey, updateResponse.statusCode(), updateResponse.body().asString())
        } else {
            LOG.error('Update adding new top-level key {} failed', newKey, updateFailure)
        }
        assertNull(updateFailure, "Update adding non-passenger field '${newKey}' failed: ${updateFailure}")
        assertEquals(201, updateResponse.statusCode(),
                "Update adding non-passenger field '${newKey}' while passengers is non-empty must not fail")
        Map<String, Object> updated = TestContext.withUserAndApp(requesterLogin, 'gko', () -> {
            return TestHttp.getEntityMap(BUSINESS_TRIP_CAR_URL + btrcId)
        }) as Map<String, Object>
        assertEquals(newKeyValue(newKey), updated.get(newKey),
                "BTRC field '${newKey}' should be stored")

        List<Map<String, Object>> childrenAfterUpdate = childrenOf(requesterLogin, btrcId)
        Set<String> requestersAfterUpdate = requesterCodes(childrenAfterUpdate)
        LOG.info('After adding new top-level key {} children are {} with requesters {}',
                newKey, childrenAfterUpdate.collect { Map<String, Object> trip -> trip.code }, requestersAfterUpdate)

        assertEquals(1, childrenAfterUpdate.size(),
                "Adding non-passenger field '${newKey}' must not create another split BTR; actual requesters: ${requestersAfterUpdate}")
        assertEquals([passenger] as Set, requestersAfterUpdate,
                "Split BTR requester must stay a real user code, never a property name; got: ${requestersAfterUpdate}")
    }

    private static String userCode(String login) {
        return TestContext.withUserAndApp(login, 'gko', () -> {
            List<String> codes = TestContext.getUserCodes([login])
            return codes.isEmpty() ? null : codes[0]
        })
    }

    private static List<String> passengersFor(String requesterCode, int count) {
        return RequestTestBase.testUsers()
                .findAll { String code -> code != requesterCode }
                .take(count)
    }

    private static Response createCar(String login, Map<String, Serializable> body) {
        return TestContext.withUserAndApp(login, 'gko', () -> {
            return TestHttp.createEntity(BUSINESS_TRIP_CAR_URL, body)
        })
    }

    private static Response updateCar(String login, String btrcId, Map<String, Serializable> body, Object statusCode = 201) {
        return TestContext.withUserAndApp(login, 'gko', () -> {
            return TestHttp.updateWorkflowEntity(BUSINESS_TRIP_CAR_URL + btrcId, 'update', body, statusCode)
        })
    }

    private static List<Map<String, Object>> childrenOf(String login, String btrcId) {
        return TestContext.withUserAndApp(login, 'gko', () -> {
            return TestHttp.getRql(BUSINESS_TRIP_URL, "eq(businessTripCar,${btrcId})")
        })
    }

    private static Set<String> requesterCodes(List<Map<String, Object>> trips) {
        return trips.collect { Map<String, Object> trip -> refCode(trip.requester) } as Set<String>
    }

    private static String refCode(Object value) {
        if (value instanceof Map) return (value as Map).code as String
        return value as String
    }

    private static Map<String, Serializable> minimalCarBody(String street, List<String> passengers) {
        return [
                destinationCity   : 'Bratislava',
                destinationStreet : street,
                registrationNumber: 'BA-999XY',
                timeFrom          : LocalDateTime.now().plusDays(1).toString(),
                timeTo            : LocalDateTime.now().plusDays(2).toString(),
                passengers        : passengers,
        ] as Map<String, Serializable>
    }

    private static Map<String, Serializable> carBody(String street, List<String> passengers, String customerName) {
        Map<String, Serializable> body = new LinkedHashMap<>(minimalCarBody(street, passengers))
        body.put('foreignTrip', false)
        body.put('initialOdometerValue', 10000)
        body.put('finalOdometerValue', 10150)
        body.put('distance', 150)
        if (customerName != null) {
            body.put('customerName', customerName)
        }
        return body
    }

    private static Serializable newKeyValue(String key) {
        switch (key) {
            case 'customerName': return 'New Customer'
            case 'foreignTrip': return true
            case 'distance': return 160
            case 'finalOdometerValue': return 10160
            case 'initialOdometerValue': return 10010
            default: return 'probe'
        }
    }
}

// Generated/modified by AI Kilo Code 7.8.27, used model litellm/deepseek-v4.1-flash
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

import java.time.LocalDate

import static org.junit.jupiter.api.Assertions.assertEquals
import static org.junit.jupiter.api.Assertions.assertFalse
import static org.junit.jupiter.api.Assertions.assertNotNull

/**
 * Scenario test for the ETR (Employment Termination) requester handling:
 *  1. when the create payload has no requester, the current user becomes the requester,
 *  2. when the create payload has an explicit requester, that user is kept,
 *  3. the model has no requesters field.
 */
@CompileStatic
class EmploymentTerminationRequesterScenarioTest extends TestBase {

    private static final Logger LOG = LoggerFactory.getLogger(EmploymentTerminationRequesterScenarioTest)

    private static final String APP = 'gko'
    private static final String SYSTEM_USER = 'ss.pmo'

    private static final String EMPLOYMENT_TERMINATION_URL = '/brq/employment-termination/'

    @BeforeAll
    static void snapshotLoad() {
        init()
        TestContext.withUserAndApp(SYSTEM_USER, APP, () -> {
            File sqlFile = new File(getSnapshotRoot(InitDump), 'emptyDump.sql')
            TestSnapshot.reloadTables(sqlFile)
            TestHttp.post('/cache/release', null, [:])
        })
    }

    @Test
    void requesterDefaultsToCurrentUserWhenMissing() {
        String creatorLogin = TestContext.getRandomUserInRole('SS_PMO')
        String creatorCode = userCode(creatorLogin)

        String entityId = createEmploymentTermination(creatorLogin, null)
        Map<String, Object> created = readAs(creatorLogin, entityId)

        assertEquals('initial', stateOf(created), 'ETR must be created in initial state')
        assertEquals(creatorCode, refCode(created.requester), 'requester must default to the creating user')
        assertFalse(created.containsKey('requesters'), 'ETR model must not contain requesters')
        LOG.info('Created ETR {} without requester, requester={}', entityId, creatorCode)
    }

    @Test
    void explicitRequesterIsPreservedOnCreate() {
        List<String> pmoUsers = TestContext.getUsersInRole('SS_PMO')
        assert pmoUsers.size() >= 2 : 'At least two SS_PMO users are required'

        String creatorLogin = pmoUsers[0]
        String otherUserLogin = pmoUsers[1]
        String otherUserCode = userCode(otherUserLogin)

        String entityId = createEmploymentTermination(creatorLogin, otherUserCode)
        Map<String, Object> created = readAs(creatorLogin, entityId)

        assertEquals('initial', stateOf(created), 'ETR must be created in initial state')
        assertEquals(otherUserCode, refCode(created.requester), 'explicit requester must be kept')
        assertFalse(created.containsKey('requesters'), 'ETR model must not contain requesters')
        LOG.info('Created ETR {} with explicit requester {}', entityId, otherUserCode)
    }

    private static String createEmploymentTermination(String creatorLogin, String requesterCode) {
        Map<String, Object> body = [
                dateTo: LocalDate.now().plusMonths(2).toString(),
        ] as Map<String, Object>
        if (requesterCode) {
            body.requester = requesterCode
        }

        String entityId = TestContext.withUserAndApp(creatorLogin, APP, () -> {
            Response response = TestHttp.createEntity(EMPLOYMENT_TERMINATION_URL, body)
            return TestHttp.id(response)
        })
        assertNotNull(entityId, 'Employment termination creation failed')
        return entityId
    }

    private static Map<String, Object> readAs(String login, String entityId) {
        return TestContext.withUserAndApp(login, APP, () -> {
            TestHttp.getEntityMap(EMPLOYMENT_TERMINATION_URL + entityId)
        })
    }

    private static String userCode(String login) {
        List<String> codes = TestContext.withUserAndApp(login, APP, () -> {
            TestContext.getUserCodes([login])
        })
        assertNotNull(codes && !codes.isEmpty(), "No user code found for ${login}")
        return codes.first()
    }

    private static String stateOf(Map<String, Object> entity) {
        return ((entity.workflow as Map)?.state as Map)?.code as String
    }

    private static String refCode(Object value) {
        if (value instanceof Map) {
            return (value as Map).get('code') as String
        }
        return value == null ? null : value.toString()
    }
}

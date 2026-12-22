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
 * Scenario test for the EMPC (Employment Change) requester handling:
 *  1. when the create payload has no requester, the current user becomes the requester,
 *  2. when the create payload has an explicit requester, that user is kept,
 *  3. the model has no requesters field.
 */
@CompileStatic
class EmploymentChangeRequesterScenarioTest extends TestBase {

    private static final Logger LOG = LoggerFactory.getLogger(EmploymentChangeRequesterScenarioTest)

    private static final String APP = 'gko'
    private static final String SYSTEM_USER = 'ss.pmo'

    private static final String EMPLOYMENT_CHANGE_URL = '/brq/employment-change/'
    private static final String DEPARTMENT_URL = '/doc/department/'
    private static final String WORKING_HOURS_URL = '/common/working-hours/'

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

        String entityId = createEmploymentChange(creatorLogin, null, firstCode(DEPARTMENT_URL))
        Map<String, Object> created = readAs(creatorLogin, entityId)

        assertEquals('initial', stateOf(created), 'EMPC must be created in initial state')
        assertEquals(creatorCode, refCode(created.requester), 'requester must default to the creating user')
        assertFalse(created.containsKey('requesters'), 'EMPC model must not contain requesters')
        LOG.info('Created EMPC {} without requester, requester={}', entityId, creatorCode)
    }

    @Test
    void explicitRequesterIsPreservedOnCreate() {
        List<String> pmoUsers = TestContext.getUsersInRole('SS_PMO')
        assert pmoUsers.size() >= 2 : 'At least two SS_PMO users are required'

        String creatorLogin = pmoUsers[0]
        String otherUserLogin = pmoUsers[1]
        String otherUserCode = userCode(otherUserLogin)

        String entityId = createEmploymentChange(creatorLogin, otherUserCode, firstCode(DEPARTMENT_URL))
        Map<String, Object> created = readAs(creatorLogin, entityId)

        assertEquals('initial', stateOf(created), 'EMPC must be created in initial state')
        assertEquals(otherUserCode, refCode(created.requester), 'explicit requester must be kept')
        assertFalse(created.containsKey('requesters'), 'EMPC model must not contain requesters')
        LOG.info('Created EMPC {} with explicit requester {}', entityId, otherUserCode)
    }

    @Test
    void departmentChangeRecalculatesDivision() {
        String creatorLogin = TestContext.getRandomUserInRole('SS_PMO')
        Map<String, String> departments = resolveTwoDepartmentsWithDifferentDivisions()
        assertNotNull(departments, 'At least two departments with different divisions are required')

        String entityId = createEmploymentChange(creatorLogin, null, departments.departmentA)
        Map<String, Object> created = readAs(creatorLogin, entityId)
        assertEquals(departments.departmentA, refCode(created.department), 'department from input must not be overwritten')
        assertEquals(departments.divisionA, refCode(created.division), 'division must match the department')

        TestContext.withUserAndApp(creatorLogin, APP, () -> {
            TestHttp.updateEntity(EMPLOYMENT_CHANGE_URL + entityId, [department: departments.departmentB] as Map<String, Object>)
        })

        Map<String, Object> updated = readAs(creatorLogin, entityId)
        assertEquals(departments.departmentB, refCode(updated.department), 'department change must be applied')
        assertEquals(departments.divisionB, refCode(updated.division), 'division must be recalculated from the new department')
        LOG.info('Changed EMPC department {} -> {}, division {} -> {}',
                departments.departmentA, departments.departmentB, departments.divisionA, departments.divisionB)
    }

    private static String createEmploymentChange(String creatorLogin, String requesterCode, String department) {
        String workingHours = firstCode(WORKING_HOURS_URL)

        assertNotNull(department, 'No department found')
        assertNotNull(workingHours, 'No working hours found')

        Map<String, Object> body = [
                department  : department,
                dateFrom    : LocalDate.now().plusDays(7).toString(),
                workingHours: workingHours,
                teamLeader  : 'Test Team Leader',
        ] as Map<String, Object>
        if (requesterCode) {
            body.requester = requesterCode
        }

        String entityId = TestContext.withUserAndApp(creatorLogin, APP, () -> {
            Response response = TestHttp.createEntity(EMPLOYMENT_CHANGE_URL, body)
            return TestHttp.id(response)
        })
        assertNotNull(entityId, 'Employment change creation failed')
        return entityId
    }

    private static Map<String, Object> readAs(String login, String entityId) {
        return TestContext.withUserAndApp(login, APP, () -> {
            TestHttp.getEntityMap(EMPLOYMENT_CHANGE_URL + entityId)
        })
    }

    private static String userCode(String login) {
        List<String> codes = TestContext.withUserAndApp(login, APP, () -> {
            TestContext.getUserCodes([login])
        })
        assertNotNull(codes && !codes.isEmpty(), "No user code found for ${login}")
        return codes.first()
    }

    private static String firstCode(String url) {
        return TestContext.withUserAndApp(SYSTEM_USER, APP, () -> {
            List<Map<String, Object>> entities = TestHttp.getRql(url, 'limit(1)')
            return entities ? entities.first().code as String : null
        })
    }

    private static Map<String, String> resolveTwoDepartmentsWithDifferentDivisions() {
        List<Map<String, Object>> departments = TestContext.withUserAndApp(SYSTEM_USER, APP, () -> {
            TestHttp.getRql(DEPARTMENT_URL, '')
        })

        Map<String, Map<String, Object>> departmentByDivision = [:]
        for (Map<String, Object> department : departments) {
            String divisionCode = refCode(department.division)
            if (divisionCode && !departmentByDivision.containsKey(divisionCode)) {
                departmentByDivision[divisionCode] = department
            }
        }
        if (departmentByDivision.size() < 2) {
            return null
        }

        List<String> divisionCodes = departmentByDivision.keySet().toList()
        Map<String, Object> departmentA = departmentByDivision[divisionCodes[0]]
        Map<String, Object> departmentB = departmentByDivision[divisionCodes[1]]
        return [
                departmentA: departmentA.code as String,
                divisionA  : divisionCodes[0],
                departmentB: departmentB.code as String,
                divisionB  : divisionCodes[1]
        ]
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

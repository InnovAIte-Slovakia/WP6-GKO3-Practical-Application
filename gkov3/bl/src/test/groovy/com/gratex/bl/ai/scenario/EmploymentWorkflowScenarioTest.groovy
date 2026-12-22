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
import static org.junit.jupiter.api.Assertions.assertNotNull

/**
 * Scenario test for the EMP workflow:
 *  1. resolve a department whose division has configured approvers,
 *  2. create an employment request as a regular user (requester must be the current user),
 *  3. approve it as a real division approver,
 *  4. create another request and reject it,
 *  5. create another request and cancel it as the requester.
 */
@CompileStatic
class EmploymentWorkflowScenarioTest extends TestBase {

    private static final Logger LOG = LoggerFactory.getLogger(EmploymentWorkflowScenarioTest)

    private static final String APP = 'gko'
    private static final String SYSTEM_USER = 'ss.pmo'

    private static final String EMPLOYMENT_URL = '/brq/employment/'
    private static final String DEPARTMENT_URL = '/doc/department/'
    private static final String DIVISION_URL = '/doc/division/'
    private static final String COMPUTER_TYPE_URL = '/brq/computer-type/'
    private static final String EMPLOYMENT_CONTRACT_URL = '/brq/employment-contract/'
    private static final String EMPLOYMENT_POSITION_URL = '/brq/employment-position/'
    private static final String TRIAL_PERIOD_URL = '/brq/trial-period/'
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
    void createAndApproveEmployment() {
        String creatorLogin = TestContext.getRandomUserInRole('SS_PMO')
        String creatorCode = resolveCreatorCode(creatorLogin)
        Map<String, Object> context = resolveDepartmentAndApprover()
        assertNotNull(context, 'No department with a PMO division approver found')
        String departmentCode = context.department as String
        String employmentId = createEmployment(creatorLogin, departmentCode)

        Map<String, Object> created = readAs(creatorLogin, employmentId)
        assertEquals('initial', stateOf(created), 'EMP must be created in initial state')
        assertEquals(creatorCode, refCode(created.requester), 'requester must be the creating user')
        assertEquals(departmentCode, refCode(created.department), 'department from input must not be overwritten')
        LOG.info('Created EMP {} in initial state, requester {}, department {}', employmentId, creatorCode, departmentCode)

        String approverLogin = context.approverLogin as String
        TestContext.withUserAndApp(approverLogin, APP, () -> {
            TestHttp.updateWorkflowEntity(EMPLOYMENT_URL + employmentId, 'approve', [:])
        })

        Map<String, Object> approved = readAs(creatorLogin, employmentId)
        assertEquals('approved', stateOf(approved), 'EMP must be approved')
        assertEquals(creatorCode, refCode(approved.requester), 'approve must not change the requester')
        LOG.info('Approved EMP {} as {}', employmentId, approverLogin)
    }

    @Test
    void createAndRejectEmployment() {
        String creatorLogin = TestContext.getRandomUserInRole('SS_PMO')
        Map<String, Object> context = resolveDepartmentAndApprover()
        assertNotNull(context, 'No department with a PMO division approver found')
        String departmentCode = context.department as String
        String employmentId = createEmployment(creatorLogin, departmentCode)

        Map<String, Object> created = readAs(creatorLogin, employmentId)
        assertEquals(departmentCode, refCode(created.department), 'department from input must not be overwritten')

        String approverLogin = context.approverLogin as String
        TestContext.withUserAndApp(approverLogin, APP, () -> {
            TestHttp.updateWorkflowEntity(EMPLOYMENT_URL + employmentId, 'reject', [:])
        })

        Map<String, Object> rejected = readAs(creatorLogin, employmentId)
        assertEquals('rejected', stateOf(rejected), 'EMP must be rejected')
        LOG.info('Rejected EMP {} as {}', employmentId, approverLogin)
    }

    @Test
    void createAndCancelEmployment() {
        String creatorLogin = TestContext.getRandomUserInRole('SS_PMO')
        String creatorCode = resolveCreatorCode(creatorLogin)
        Map<String, Object> context = resolveDepartmentAndApprover()
        assertNotNull(context, 'No department with a PMO division approver found')
        String departmentCode = context.department as String
        String employmentId = createEmployment(creatorLogin, departmentCode)

        Map<String, Object> created = readAs(creatorLogin, employmentId)
        assertEquals(departmentCode, refCode(created.department), 'department from input must not be overwritten')

        TestContext.withUserAndApp(creatorLogin, APP, () -> {
            TestHttp.updateWorkflowEntity(EMPLOYMENT_URL + employmentId, 'cancel', [:])
        })

        Map<String, Object> canceled = readAs(creatorLogin, employmentId)
        assertEquals('canceled', stateOf(canceled), 'EMP must be canceled')
        assertEquals(creatorCode, refCode(canceled.requester), 'cancel must not change the requester')
        LOG.info('Canceled EMP {} as {}', employmentId, creatorLogin)
    }

    @Test
    void departmentChangeRecalculatesDivision() {
        String creatorLogin = TestContext.getRandomUserInRole('SS_PMO')
        Map<String, String> departments = resolveTwoDepartmentsWithDifferentDivisions()
        assertNotNull(departments, 'At least two departments with different divisions are required')

        String employmentId = createEmployment(creatorLogin, departments.departmentA)
        Map<String, Object> created = readAs(creatorLogin, employmentId)
        assertEquals(departments.departmentA, refCode(created.department), 'department from input must not be overwritten')
        assertEquals(departments.divisionA, refCode(created.division), 'division must match the department')

        TestContext.withUserAndApp(creatorLogin, APP, () -> {
            TestHttp.updateEntity(EMPLOYMENT_URL + employmentId, [department: departments.departmentB] as Map<String, Object>)
        })

        Map<String, Object> updated = readAs(creatorLogin, employmentId)
        assertEquals(departments.departmentB, refCode(updated.department), 'department change must be applied')
        assertEquals(departments.divisionB, refCode(updated.division), 'division must be recalculated from the new department')
        LOG.info('Changed department {} -> {}, division {} -> {}',
                departments.departmentA, departments.departmentB, departments.divisionA, departments.divisionB)
    }

    private static String createEmployment(String creatorLogin, String departmentCode) {
        String position = firstCode(EMPLOYMENT_POSITION_URL)
        String contract = firstCode(EMPLOYMENT_CONTRACT_URL)
        String workingHours = firstCode(WORKING_HOURS_URL)
        String trialPeriod = firstCode(TRIAL_PERIOD_URL)
        String computerType = firstCode(COMPUTER_TYPE_URL)

        assertNotNull(departmentCode, 'No department with division approvers found')
        assertNotNull(position, 'No employment position found')
        assertNotNull(contract, 'No employment contract found')
        assertNotNull(workingHours, 'No working hours found')
        assertNotNull(trialPeriod, 'No trial period found')

        Map<String, Object> body = [
                name              : "EMP workflow ${System.nanoTime()}",
                department        : departmentCode,
                employmentPosition: position,
                dateFrom          : LocalDate.now().plusDays(1).toString(),
                dateTo            : LocalDate.now().plusMonths(6).toString(),
                employmentContract: contract,
                workingHours      : workingHours,
                trialPeriod       : trialPeriod,
        ] as Map<String, Object>
        if (computerType) {
            body.computerType = computerType
        }

        String employmentId = TestContext.withUserAndApp(creatorLogin, APP, () -> {
            Response response = TestHttp.createEntity(EMPLOYMENT_URL, body)
            return TestHttp.id(response)
        })
        assertNotNull(employmentId, 'Employment creation failed')
        return employmentId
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

    private static Map<String, Object> resolveDepartmentAndApprover() {
        List<Map<String, Object>> departments = TestContext.withUserAndApp(SYSTEM_USER, APP, () -> {
            TestHttp.getRql(DEPARTMENT_URL, '')
        })
        List<String> pmoUsers = TestContext.getUsersInRole('SS_PMO')

        for (Map<String, Object> department : departments) {
            String departmentCode = department.code as String
            String divisionCode = refCode(department.division)
            if (!divisionCode) {
                continue
            }

            Map<String, Object> division = TestContext.withUserAndApp(SYSTEM_USER, APP, () -> {
                TestHttp.getEntityMap(DIVISION_URL + divisionCode)
            })
            List<String> approverCodes = refCodes(division?.approvers)
            if (approverCodes.isEmpty()) {
                continue
            }

            List<String> approverLogins = TestContext.withUserAndApp(SYSTEM_USER, APP, () -> {
                TestContext.getUserLoginsFromCodes(approverCodes)
            })
            String pmoApprover = approverLogins.find { String login -> pmoUsers.contains(login) }
            if (pmoApprover) {
                LOG.info('Using department {} / division {} with approver {}',
                        departmentCode, divisionCode, pmoApprover)
                return [department: departmentCode, approverLogin: pmoApprover]
            }
        }

        return null
    }

    private static String resolveCreatorCode(String login) {
        List<String> codes = TestContext.withUserAndApp(login, APP, () -> {
            TestContext.getUserCodes([login])
        })
        assertNotNull(codes && !codes.isEmpty(), "No user code found for ${login}")
        return codes.first()
    }

    private static Map<String, Object> readAs(String login, String employmentId) {
        return TestContext.withUserAndApp(login, APP, () -> {
            TestHttp.getEntityMap(EMPLOYMENT_URL + employmentId)
        })
    }

    private static String firstCode(String url) {
        return TestContext.withUserAndApp(SYSTEM_USER, APP, () -> {
            List<Map<String, Object>> entities = TestHttp.getRql(url, 'limit(1)')
            return entities ? entities.first().code as String : null
        })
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

    private static List<String> refCodes(Object value) {
        if (!(value instanceof Collection)) {
            return []
        }
        return ((Collection) value)
                .collect { Object item -> refCode(item) }
                .findAll { String item -> item != null } as List<String>
    }
}

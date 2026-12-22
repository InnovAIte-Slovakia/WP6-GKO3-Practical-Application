// Generated/modified by AI Kilo Code 7.8.27, used model litellm/deepseek-v4.1-flash
// Regression test: dataAccess (DAR) must evaluate approvers from the requester's department.
// Previously DataAccessWorkflow.start had no "approvers" rule, so the approvers field stayed
// empty and the "@approver" token could not be resolved for a DAR.
package com.gratex.bl.ai.scenario

import com.gratex.bl.ai.construction.pm.project.ProjectConfigurationConstructionSuiteTest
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

import java.time.LocalDateTime

import static org.junit.jupiter.api.Assertions.assertEquals
import static org.junit.jupiter.api.Assertions.assertFalse
import static org.junit.jupiter.api.Assertions.assertNotNull

/**
 * Regression test for "DAR nevyhodnoti approverov" (data access request did not evaluate approvers).
 *
 * Steps:
 *  1. Find an inProgress project and one of its members whose department has configured
 *     approvers - this user becomes the DAR requester.
 *  2. Create a dataAccess request as that requester (no approvers supplied by the client).
 *  3. Assert the created DAR is in initial state and its approvers field equals the
 *     requester's department approvers.
 *  4. Approve the DAR as SS_PMO (same action as the reported curl
 *     POST /brq/data-access/{id}/action/approve) and assert the approved state.
 */
@CompileStatic
class DataAccessApproversNotEvaluatedBugTest {

    private static final Logger LOG = LoggerFactory.getLogger(DataAccessApproversNotEvaluatedBugTest)

    private static final TestBase BASE_TEST = new TestBase()

    private static final String APP = 'gko'
    private static final String SS_PMO_ROLE = 'SS_PMO'

    private static final String ENTITY_URL = '/brq/data-access/'
    private static final String DATA_ACCESS_REQUEST_TYPE_URL = '/brq/data-access-request-type/'
    private static final String DATA_ACCESS_TYPE_URL = '/brq/data-access-type/'
    private static final String DATA_SYSTEM_URL = '/brq/data-system/'
    private static final String PROJECT_URL = '/pm/project/'
    private static final String PROJECT_MEMBER_URL = '/pm/project-member/'
    private static final String USER_URL = '/security/user/'
    private static final String DEPARTMENT_URL = '/doc/department/'

    @BeforeAll
    static void snapshotLoad() {
        BASE_TEST.init()
        File snapshotRoot = BASE_TEST.getSnapshotRoot(ProjectConfigurationConstructionSuiteTest)
        File sqlFile = new File(snapshotRoot, 'projectConfigurationConstructionSuiteDump.sql')
        TestSnapshot.reloadTables(sqlFile)
        TestContext.withUserAndApp(TestContext.getRandomUserInRole(SS_PMO_ROLE), APP, () -> {
            TestHttp.post('/cache/release', null, [:])
        })
    }

    @Test
    void dataAccessApproversEvaluatedOnCreateAndApprove() {
        // ── Step 1: find an inProgress project and its members ───────────────────
        List<Map<String, Object>> projects = TestContext.withUserAndApp(
                TestContext.getRandomUserInRole(SS_PMO_ROLE), APP, () -> {
            TestHttp.getRql(PROJECT_URL, 'workflow.state=inProgress&limit(1)')
        })
        assertFalse(projects.isEmpty(), 'No project in state inProgress found')
        String projectCode = projects.first().code as String

        List<Map<String, Object>> members = TestContext.withUserAndApp(
                TestContext.getRandomUserInRole(SS_PMO_ROLE), APP, () -> {
            TestHttp.getRql(PROJECT_MEMBER_URL, "eq(project,${projectCode})")
        })
        List<String> memberUserCodes = members.collect { Map<String, Object> member ->
            refCode(member.user)
        }.findAll { String code -> code != null }
        assertFalse(memberUserCodes.isEmpty(), "No members found for project ${projectCode}")

        List<Map<String, Object>> memberUsers = TestContext.withUserAndApp(
                TestContext.getRandomUserInRole(SS_PMO_ROLE), APP, () -> {
            TestHttp.getRql(USER_URL, "in(code,(${memberUserCodes.join(',')}))")
        })

        // ── Step 1b: pick a requester whose DEPARTMENT has approvers ────────────
        // DataAccessWorkflow resolves approvers via ApproverResolver.getDepartmentApprovers,
        // so the requester must belong to a department with configured approvers.
        Map<String, Object> requester = null
        List<String> expectedApprovers = []
        for (Map<String, Object> user : memberUsers) {
            String login = user.login as String
            if (!TestContext.isConfiguredUserLogin(login)) {
                continue
            }
            List<String> userDepartmentApprovers = approversOf(DEPARTMENT_URL, refCode(user.department))
            if (!userDepartmentApprovers.isEmpty()) {
                requester = user
                expectedApprovers = userDepartmentApprovers
                break
            }
        }
        assertNotNull(requester, "No project member of ${projectCode} has configured department approvers")
        String requesterLogin = requester.login as String
        LOG.info('Requester {} (department {}, approvers {})',
                requesterLogin, refCode(requester.department), expectedApprovers)

        // ── Step 2: create the DAR as the requester (approvers NOT supplied) ─────
        List<String> dataAccessRequestTypeCodes = fetchCodes(DATA_ACCESS_REQUEST_TYPE_URL)
        List<String> dataAccessTypeCodes = fetchCodes(DATA_ACCESS_TYPE_URL)
        List<String> dataSystemCodes = fetchCodes(DATA_SYSTEM_URL)
        assertFalse(dataAccessRequestTypeCodes.isEmpty(), 'No dataAccessRequestType found')
        assertFalse(dataAccessTypeCodes.isEmpty(), 'No dataAccessType found')
        assertFalse(dataSystemCodes.isEmpty(), 'No dataSystem found')

        String darId = TestContext.withUserAndApp(requesterLogin, APP, () -> {
            Map<String, Object> body = [
                    dataAccessRequestOnBehalf: requesterLogin,
                    dataAccessRequestType    : dataAccessRequestTypeCodes.first(),
                    dataAccessType           : dataAccessTypeCodes.first(),
                    dataSystem               : dataSystemCodes.first(),
                    project                  : projectCode,
                    timeFrom                 : LocalDateTime.now().minusDays(1).toString(),
                    timeTo                   : LocalDateTime.now().plusDays(30).toString(),
            ] as Map<String, Object>
            Response response = TestHttp.createEntity(ENTITY_URL, body)
            return TestHttp.id(response)
        })
        assertNotNull(darId, 'DataAccess creation failed')
        LOG.info('Created dataAccess {} for project {} as {}', darId, projectCode, requesterLogin)

        // ── Step 3: read the created DAR (creation state / approvers) ────────────
        Map<String, Object> created = TestContext.withUserAndApp(requesterLogin, APP, () -> {
            TestHttp.getEntityMap(ENTITY_URL + darId)
        })
        assertEquals('initial', stateOf(created), 'DAR should be created in initial state')
        List<String> createdApprovers = refCodes(created.approvers)
        LOG.info('Created DAR approvers: {} (expected department approvers: {})',
                createdApprovers, expectedApprovers)

        // ── Step 4: approve as SS_PMO (reported curl) ────────────────────────────
        TestContext.withUserAndApp(TestContext.getRandomUserInRole(SS_PMO_ROLE), APP, () -> {
            TestHttp.updateWorkflowEntity(ENTITY_URL + darId, 'approve', [:])
        })
        Map<String, Object> approved = TestContext.withUserAndApp(requesterLogin, APP, () -> {
            TestHttp.getEntityMap(ENTITY_URL + darId)
        })
        assertEquals('approved', stateOf(approved), 'DAR should be in approved state after approve action')
        List<String> approvedApprovers = refCodes(approved.approvers)
        assertEquals(createdApprovers as Set, approvedApprovers as Set,
                'Approvers must not change during the approve action')

        // ── Step 5: approvers must equal the requester's department approvers ────
        assertFalse(createdApprovers.isEmpty(),
                'DAR approvers were not evaluated from the requester department ' +
                        "${refCode(requester.department)} (expected ${expectedApprovers})")
        assertEquals(expectedApprovers as Set, createdApprovers as Set,
                'DAR approvers must be resolved from the requester department approvers')
    }

    private static List<String> fetchCodes(String url) {
        return TestContext.withUserAndApp(TestContext.getRandomUserInRole(SS_PMO_ROLE), APP, () -> {
            List<Map<String, Object>> response = TestHttp.getRql(url, 'limit(1)')
            return response.collect { Map<String, Object> item -> item.code as String }
        })
    }

    private static List<String> approversOf(String entityUrl, String code) {
        if (!code) {
            return []
        }
        return TestContext.withUserAndApp(TestContext.getRandomUserInRole(SS_PMO_ROLE), APP, () -> {
            Map<String, Object> entity = TestHttp.getEntityMap(entityUrl + code)
            return refCodes(entity.approvers)
        })
    }

    private static String stateOf(Map<String, Object> entity) {
        return ((entity.workflow as Map)?.state as Map)?.code as String
    }

    private static String refCode(Object value) {
        if (value instanceof Map) {
            return (value as Map).code as String
        }
        return value == null ? null : value.toString()
    }

    private static List<String> refCodes(Object value) {
        if (!(value instanceof Collection)) {
            return []
        }
        return ((Collection) value)
                .collect { Object item -> refCode(item) }
                .findAll { String code -> code != null } as List<String>
    }
}

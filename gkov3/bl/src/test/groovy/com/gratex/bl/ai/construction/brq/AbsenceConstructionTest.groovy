// Modified by AI Kilo Code 7.4.22-gratex-016, used model deepseek-v4.1-flash: @BeforeAll setup wrapped in TestContext.withUserAndApp (base test init kept outside)
// Generated/modified by AI RooCode 3.51.1, used model google/claude-sonnet-4-6
// Modified by AI Kilo Code 7.4.22-gratex-016, used model gti-litellm/deepseek-v4-flash: construction tests grouped into baseUrl-prefix subpackages (iso/pm/brq/common)
// Modified by AI Kilo Code 7.4.22-gratex-016, used model gti-litellm/deepseek-v4-flash
// Modified by AI Kilo Code 7.4.22-gratex-016, used model deepseek-v4.1-flash: aligned with current metadata (commentNote, workflow states)
package com.gratex.bl.ai.construction.brq

import com.gratex.bl.common.RequestTestBase
import com.gratex.bl.init.InitDump
import com.gratex.bl.test.TestContext
import com.gratex.bl.test.TestHttp
import com.gratex.bl.test.TestSnapshot
import groovy.transform.CompileStatic
import io.restassured.response.Response
import org.junit.jupiter.api.AfterAll
import org.junit.jupiter.api.BeforeAll
import org.junit.jupiter.api.Test

import java.time.LocalDate
import java.util.concurrent.atomic.AtomicInteger
import org.slf4j.Logger
import org.slf4j.LoggerFactory

/**
 * Construction test for absence entity.
 *
 * Generated/modified by AI RooCode 3.51.1, used model google/claude-sonnet-4-6
 * Modified by AI Kilo Code 7.4.22-gratex-016, used model gti-litellm/deepseek-v4-flash
 */
@CompileStatic
class AbsenceConstructionTest {

    // (CoupledTestCase is known-accepted for construction tests: they intentionally
    // couple to base test classes for snapshot root / run coordination.)

    private static final RequestTestBase REQUEST_BASE_TEST = new RequestTestBase()

    private static final String ENTITY_URL = '/brq/absence/'
    private static final String ABSENCE_TYPE_URL = '/brq/absence-type/'

    private static final List<Map<String, Object>> ENTITY_WORKFLOW_STATES = new ArrayList<Map<String, Object>>([
            [state: 'initial', actions: []],
            [state: 'approved', actions: [
                    [action: 'approve', roles: ['@approver'], writableByRole: [:]],
            ]],
            [state: 'rejected', actions: [
                    [action: 'reject', roles: ['@approver'], writableByRole: [:]],
            ]],
            [state: 'rejected', actions: [
                    [action: 'approve', roles: ['@approver'], writableByRole: [:]],
                    [action: 'reject', roles: ['@approver'], writableByRole: [:]],
            ]],
            [state: 'canceled', actions: [
                    [action: 'cancel', roles: ['@requester'], writableByRole: [:]],
            ]],
    ])

    private static final Logger LOG = LoggerFactory.getLogger(AbsenceConstructionTest)

    @BeforeAll
    static void snapshotLoad() {
        REQUEST_BASE_TEST.init()
        TestContext.withUserAndApp(TestContext.getRandomUserInRole('SS_PMO'), 'gko', () -> {
            File sqlFile = new File(REQUEST_BASE_TEST.getSnapshotRoot(InitDump), 'emptyDump.sql')
            TestSnapshot.reloadTables(sqlFile)
            TestHttp.post('/cache/release', null, [:])
        })
    }

    @AfterAll
    static void snapshotSave() {
        if (!REQUEST_BASE_TEST.allTestRun()) {
            return
        }
        TestContext.withUserAndApp(TestContext.getRandomUserInRole('SS_PMO'), 'gko', () -> {
            File snapshotRoot = REQUEST_BASE_TEST.getSnapshotRoot(AbsenceConstructionTest)
            TestSnapshot.exportSql(new File(snapshotRoot, 'absenceConstructionDump.sql'))
            TestSnapshot.exportJson(new File(snapshotRoot, 'absenceConstructionDump.json'))
        })
    }

    @Test
    void generateEntities() {
        List<String> users = REQUEST_BASE_TEST.testUsers()

        List<String> absenceTypeCodes = fetchCodes(ABSENCE_TYPE_URL)

        List<String> absenceTypeList = absenceTypeCodes.empty ? [null] : absenceTypeCodes

        List combs = [
                ENTITY_WORKFLOW_STATES,
                absenceTypeList,
        ].combinations()

        AtomicInteger entityCounter = new AtomicInteger(0)

        List<Map<String, Object>> testUsersWithApprover = TestContext.withUserAndApp(
                TestContext.getRandomUserInRole('SS_PMO'), 'gko') {
            TestHttp.getRql('/security/user/', "in(code,(${users.join(',')}))&department=SD_SDG")
        }

        combs.each { wfEntry, absenceTypeCode ->
            Map<String, Object> wfEntryMap = wfEntry as Map<String, Object>
            String targetState = wfEntryMap.state as String
            List<Map<String, Object>> actionSteps = wfEntryMap.actions as List<Map<String, Object>>

            int currentCount = entityCounter.incrementAndGet()

            String entityName = "Absence ${currentCount} - ${targetState}"

            LocalDate today = LocalDate.now()
            LocalDate dateFrom = today.minusDays(currentCount % 7)
            String timeFrom = dateFrom.toString() + 'T08:30:00'
            String timeTo = dateFrom.toString() + 'T17:30:00'
            List<String> usersWithApprovers = testUsersWithApprover.collect { user -> user.login as String }
            // just users in SD_SDG department has approver
            Map entity = TestContext.withUserAndApp(TestContext.randomUser(usersWithApprovers), 'gko') {
                Map<String, Object> body = [
                        absenceType: absenceTypeCode,
                        timeFrom: timeFrom,
                        timeTo: timeTo,
                        commentNote: [
                                text: [
                                        content: [
                                                [
                                                        type: 'text',
                                                        value: "Test absence note - ${System.currentTimeMillis()}",
                                                ],
                                        ],
                                ],
                        ],
                ]

                Response project = TestHttp.createEntity(ENTITY_URL, body)
                String entityId = TestHttp.id(project)
                TestHttp.getEntityMap("${ENTITY_URL}${entityId}")
            }

            actionSteps.each { stepMap ->
                String actionName = stepMap.action as String
                List<String> stepRoles = stepMap.roles as List<String>

                List<String> usersInRole = REQUEST_BASE_TEST.entityRolesUsers(entity, stepRoles)
                String user = TestContext.randomUser(usersInRole)
                TestContext.withUserAndApp(user, 'gko') {
                    TestHttp.updateWorkflowEntity("${ENTITY_URL}${entity.code}", actionName, [:])
                }
            }

            LOG.info("Created Absence #{} '{}' in state '{}'.", currentCount, entityName, targetState)
        }
    }

    private static List<String> fetchCodes(String url, String rql = '') {
        List<String> codes = []
        TestContext.withUserAndApp(TestContext.getRandomUserInRole('SS_PMO'), 'gko', () -> {
            List<Map<String, Object>> response = TestHttp.getRql(url, rql)
            response.each { user ->
                codes.add(user.code as String)
            }
        })
        return codes
    }

}

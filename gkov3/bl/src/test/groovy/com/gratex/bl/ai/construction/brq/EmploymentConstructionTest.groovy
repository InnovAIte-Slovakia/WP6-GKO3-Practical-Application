// Modified by AI Kilo Code 7.4.22-gratex-016, used model deepseek-v4.1-flash: @BeforeAll setup wrapped in TestContext.withUserAndApp (base test init kept outside)
// Generated/modified by AI Kilo Code 7.4.22-gratex-016, used model gti-litellm/deepseek-v4-flash
// Modified by AI Kilo Code 7.4.22-gratex-016, used model gti-litellm/deepseek-v4-flash: construction tests grouped into baseUrl-prefix subpackages (iso/pm/brq/common)
// Modified by AI Kilo Code 7.4.22-gratex-016, used model deepseek-v4.1-flash: aligned with current metadata (commentNote)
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

import java.util.concurrent.atomic.AtomicInteger
import org.slf4j.Logger
import org.slf4j.LoggerFactory

/**
 * Construction test for Employment entity.
 * Creates employment records with all reference data for test data reuse.
 */
@CompileStatic
class EmploymentConstructionTest {

    private static final RequestTestBase REQUEST_BASE_TEST = new RequestTestBase()

    private static final String ENTITY_URL = '/brq/employment/'

    private static final String COMPUTER_TYPE_URL = '/brq/computer-type/'
    private static final String DEPARTMENT_URL = '/doc/department/'
    private static final String EMPLOYMENT_CONTRACT_URL = '/brq/employment-contract/'
    private static final String EMPLOYMENT_POSITION_URL = '/brq/employment-position/'
    private static final String PROJECT_DOC_TYPE_URL = '/pm/project-doc-type/'
    private static final String TRIAL_PERIOD_URL = '/brq/trial-period/'
    private static final String WORKING_HOURS_URL = '/common/working-hours/'

    private static final String ROLE_SS_PMO = 'SS_PMO'
    private static final String APP_GKO = 'gko'

    private static final Logger LOG = LoggerFactory.getLogger(EmploymentConstructionTest)

    @BeforeAll
    static void snapshotLoad() {
        REQUEST_BASE_TEST.init()
        TestContext.withUserAndApp(TestContext.getRandomUserInRole(ROLE_SS_PMO), APP_GKO, () -> {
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
        TestContext.withUserAndApp(TestContext.getRandomUserInRole(ROLE_SS_PMO), APP_GKO, () -> {
            File snapshotRoot = REQUEST_BASE_TEST.getSnapshotRoot(EmploymentConstructionTest)
            TestSnapshot.exportSql(new File(snapshotRoot, 'employmentConstructionDump.sql'))
            TestSnapshot.exportJson(new File(snapshotRoot, 'employmentConstructionDump.json'))
        })
    }

    @Test
    void generateEntities() {
        List<String> computerTypeCodes = fetchCodes(COMPUTER_TYPE_URL, 'limit(1)')
        List<String> departmentCodes = fetchCodes(DEPARTMENT_URL, 'limit(1)')
        List<String> employmentContractCodes = fetchCodes(EMPLOYMENT_CONTRACT_URL, 'limit(1)')
        List<String> employmentPositionCodes = fetchCodes(EMPLOYMENT_POSITION_URL, 'limit(1)')
        List<String> projectDocTypeCodes = fetchCodes(PROJECT_DOC_TYPE_URL, 'limit(1)')
        List<String> trialPeriodCodes = fetchCodes(TRIAL_PERIOD_URL, 'limit(1)')
        List<String> workingHoursCodes = fetchCodes(WORKING_HOURS_URL, 'limit(1)')
        List<String> userInfoCodes = REQUEST_BASE_TEST.testUsers()

        Map<String, Object> refData = new HashMap<>([
                computerTypeCode       : computerTypeCodes ? computerTypeCodes.first() : null,
                departmentCode         : departmentCodes ? departmentCodes.first() : null,
                employmentContractCode : employmentContractCodes ? employmentContractCodes.first() : null,
                employmentPositionCode : employmentPositionCodes ? employmentPositionCodes.first() : null,
                projectDocTypeCode     : projectDocTypeCodes ? projectDocTypeCodes.first() : null,
                trialPeriodCode        : trialPeriodCodes ? trialPeriodCodes.first() : null,
                workingHoursCode       : workingHoursCodes ? workingHoursCodes.first() : null,
                userInfoCode           : userInfoCodes ? userInfoCodes.first() : null,
        ])

        AtomicInteger entityCounter = new AtomicInteger(0)

        int currentCount = entityCounter.incrementAndGet()

        List<String> usersInRole = REQUEST_BASE_TEST.entityRolesUsers(null, [ROLE_SS_PMO])
        String user = TestContext.randomUser(usersInRole)

        Map<String, Object> body = entityBody(refData)

        TestContext.withUserAndApp(user, APP_GKO, () -> {
            Response entity = TestHttp.createEntity(ENTITY_URL, body)
            String entityId = TestHttp.id(entity)
            TestHttp.getEntityMap("${ENTITY_URL}${entityId}")
        })

        LOG.info("Created Employment #{} in state 'initial'.", currentCount)
    }

    private static Map<String, Object> entityBody(Map<String, Object> refData) {
        String projectDocTypeCode = refData.projectDocTypeCode as String

        String dmsId = TestContext.withUserAndApp(
                TestContext.getRandomUserInRole(ROLE_SS_PMO), APP_GKO,
                () -> { return TestHttp.postDms('snapshot/InitDump/emptyDump.json') })

        List<Map<String, String>> attachments = []
        if (dmsId && projectDocTypeCode) {
            attachments << ([docType: projectDocTypeCode, dmsId: dmsId])
        }

        Map<String, Object> commentNote = [
                text: [
                        content: [
                                [type: 'text', value: "Test note - ${System.currentTimeMillis()}"],
                        ],
                ],
        ]
        if (attachments) {
            commentNote.attachments = attachments
        }

        Map<String, Object> body = new LinkedHashMap<String, Object>([
                name               : "Test Employment ${System.currentTimeMillis()}",
                dateFrom           : '2025-01-01',
                dateTo             : '2025-12-31',
                teamLeader         : refData.userInfoCode ?: null,
                requester          : refData.userInfoCode ?: null,
                approvers          : refData.userInfoCode ? [refData.userInfoCode] : [],
                computerType       : refData.computerTypeCode ?: null,
                department         : refData.departmentCode ?: null,
                employmentContract : refData.employmentContractCode ?: null,
                employmentPosition : refData.employmentPositionCode ?: null,
                trialPeriod        : refData.trialPeriodCode ?: null,
                workingHours       : refData.workingHoursCode ?: null,
        ])
        if (commentNote) {
            body.commentNote = commentNote
        }
        return body
    }

    private static List<String> fetchCodes(String url, String rql = '') {
        return TestContext.withUserAndApp(TestContext.getRandomUserInRole(ROLE_SS_PMO), APP_GKO, () -> {
            List<Map<String, Object>> response = TestHttp.getRql(url, rql)
            response.collect { Map<String, Object> entry -> entry.code as String }
        })
    }

}

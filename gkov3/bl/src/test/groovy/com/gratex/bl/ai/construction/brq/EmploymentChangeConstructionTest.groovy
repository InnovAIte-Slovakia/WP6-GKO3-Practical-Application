// Modified by AI Kilo Code 7.4.22-gratex-016, used model deepseek-v4.1-flash: @BeforeAll setup wrapped in TestContext.withUserAndApp (base test init kept outside)
// Generated/modified by AI Kilo Code 7.4.22-gratex-016, used model laguna-s-2.1
// Modified by AI Kilo Code 7.4.22-gratex-016, used model gti-litellm/deepseek-v4-flash: construction tests grouped into baseUrl-prefix subpackages (iso/pm/brq/common)
// Modified by AI Kilo, used model deepseek-v4-flash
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
 * Construction test for EmploymentChange — creates entities in all workflow states.
 */
@CompileStatic
class EmploymentChangeConstructionTest {

    private static final RequestTestBase REQUEST_BASE_TEST = new RequestTestBase()

    private static final String ENTITY_URL = '/brq/employment-change/'

    private static final String DEPARTMENT_URL = '/doc/department/'
    private static final String PROJECT_DOC_TYPE_URL = '/pm/project-doc-type/'
    private static final String WORKING_HOURS_URL = '/common/working-hours/'

    private static final String ROLE_SS_PMO = 'SS_PMO'
    private static final String APP_GKO = 'gko'

    private static final Logger LOG = LoggerFactory.getLogger(EmploymentChangeConstructionTest)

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
            File snapshotRoot = REQUEST_BASE_TEST.getSnapshotRoot(EmploymentChangeConstructionTest)
            TestSnapshot.exportSql(new File(snapshotRoot, 'employmentChangeConstructionDump.sql'))
            TestSnapshot.exportJson(new File(snapshotRoot, 'employmentChangeConstructionDump.json'))
        })
    }

    @Test
    void generateEntities() {
        List<String> approversCodes = REQUEST_BASE_TEST.testUsers()
        List<String> departmentCodes = fetchCodes(DEPARTMENT_URL, 'limit(1)')
        List<String> docTypeCodes = fetchCodes(PROJECT_DOC_TYPE_URL, 'limit(1)')
        List<String> requesterCodes = REQUEST_BASE_TEST.testUsers()
        List<String> workingHoursCodes = fetchCodes(WORKING_HOURS_URL, 'limit(1)')

        String approverCode = approversCodes ? approversCodes.first() : null
        String departmentCode = departmentCodes ? departmentCodes.first() : null
        String docTypeCode = docTypeCodes ? docTypeCodes.first() : null
        String requesterCode = requesterCodes ? requesterCodes.first() : null
        String workingHoursCode = workingHoursCodes ? workingHoursCodes.first() : null

        Map<String, Object> refData = new HashMap<>([
                approverCode     : approverCode,
                departmentCode   : departmentCode,
                docTypeCode      : docTypeCode,
                requesterCode    : requesterCode,
                workingHoursCode : workingHoursCode,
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

        LOG.info("Created EmploymentChange #{} in state 'initial'.", currentCount)
    }

    private static Map<String, Object> entityBody(Map<String, Object> refData = [:]) {
        String approverCode = refData.approverCode as String
        String departmentCode = refData.departmentCode as String
        String docTypeCode = refData.docTypeCode as String
        String requesterCode = refData.requesterCode as String
        String workingHoursCode = refData.workingHoursCode as String

        String dmsId = TestContext.withUserAndApp(
                TestContext.getRandomUserInRole(ROLE_SS_PMO), APP_GKO,
                () -> { return TestHttp.postDms('snapshot/InitDump/emptyDump.json') })

        List<Map<String, String>> attachments = []
        if (dmsId && docTypeCode) {
            attachments.add([docType: docTypeCode, dmsId: dmsId])
        }

        return new LinkedHashMap<String, Object>([
                approvers     : approverCode ? [approverCode] : [],
                dateFrom      : '2026-09-22',
                department    : departmentCode ?: null,
                commentNote   : [
                        text        : [
                                content: [
                                        [type: 'text', value: "Test note - ${System.currentTimeMillis()}"],
                                ],
                        ],
                        attachments : attachments,
                ],
                requester     : requesterCode ?: null,
                teamLeader    : approverCode ?: null,
                workingHours  : workingHoursCode ?: null,
        ])
    }

    private static List<String> fetchCodes(String url, String rql = '') {
        return TestContext.withUserAndApp(TestContext.getRandomUserInRole(ROLE_SS_PMO), APP_GKO, () -> {
            List<Map<String, Object>> response = TestHttp.getRql(url, rql)
            response.collect { Map<String, Object> entry -> entry.code as String }
        })
    }

}

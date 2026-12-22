// Modified by AI Kilo Code 7.4.22-gratex-016, used model deepseek-v4.1-flash: @BeforeAll setup wrapped in TestContext.withUserAndApp (base test init kept outside)
// Modified by AI Kilo Code 7.4.22-gratex-016, used model gti-litellm/deepseek-v4-flash: construction tests grouped into baseUrl-prefix subpackages (iso/pm/brq/common)
// Modified by AI Kilo Code 7.4.22-gratex-016, used model deepseek-v4.1-flash: aligned with current metadata (commentNote)
// Generated/modified by AI, used model `laguna-s-2.1`
// Modified by AI Kilo Code 7.4.22-gratex-016, used model deepseek-v4.1-flash: load project data from ProjectConfigurationConstructionSuiteTest dump
package com.gratex.bl.ai.construction.brq

import com.gratex.bl.ai.construction.pm.project.ProjectConfigurationConstructionSuiteTest
import com.gratex.bl.common.RequestTestBase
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
 * Construction test for userRights — keep this Javadoc directly above the class annotation.
 * See the header comment of the skeleton for adaptation instructions; remove it when done.
 */
@CompileStatic
class UserRightsConstructionTest {

    private static final RequestTestBase REQUEST_BASE_TEST = new RequestTestBase()

    private static final String ENTITY_URL = '/brq/user-rights/'
    private static final String USER_RIGHTS_TYPE_URL = '/brq/user-rights-type/'
    private static final String INFORMATION_STORE_URL = '/brq/information-store/'
    private static final String INFORMATION_STORE_TYPE_URL = '/brq/information-store-type/'
    private static final String PROJECT_URL = '/pm/project/'
    private static final String PROJECT_DOC_TYPE_URL = '/pm/project-doc-type/'

    private static final String ROLE_SS_PMO = 'SS_PMO'
    private static final String APP_GKO = 'gko'

    private static final Logger LOG = LoggerFactory.getLogger(UserRightsConstructionTest)

    @BeforeAll
    static void snapshotLoad() {
        REQUEST_BASE_TEST.init()
        TestContext.withUserAndApp(TestContext.getRandomUserInRole(ROLE_SS_PMO), APP_GKO, () -> {
            File snapshotRoot = REQUEST_BASE_TEST.getSnapshotRoot(ProjectConfigurationConstructionSuiteTest)
            File sqlFile = new File(snapshotRoot, 'projectConfigurationConstructionSuiteDump.sql')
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
            File snapshotRoot = REQUEST_BASE_TEST.getSnapshotRoot(UserRightsConstructionTest)
            TestSnapshot.exportSql(new File(snapshotRoot, 'userRightsConstructionDump.sql'))
            TestSnapshot.exportJson(new File(snapshotRoot, 'userRightsConstructionDump.json'))
        })
    }

    @Test
    void generateEntities() {
        List<String> rightsTypeCodes = fetchCodes(USER_RIGHTS_TYPE_URL, 'limit(1)')
        List<String> storeCodes = fetchCodes(INFORMATION_STORE_URL, 'limit(1)')
        List<String> storeTypeCodes = fetchCodes(INFORMATION_STORE_TYPE_URL, 'limit(1)')
        List<String> projectCodes = fetchCodes(PROJECT_URL, 'limit(1)')
        List<String> docTypeCodes = fetchCodes(PROJECT_DOC_TYPE_URL, 'limit(1)')
        List<String> userInfoCodes = REQUEST_BASE_TEST.testUsers()

        String rightsTypeCode = rightsTypeCodes ? rightsTypeCodes.first() : null
        String storeCode = storeCodes ? storeCodes.first() : null
        String storeTypeCode = storeTypeCodes ? storeTypeCodes.first() : null
        String projectCode = projectCodes ? projectCodes.first() : null
        String docTypeCode = docTypeCodes ? docTypeCodes.first() : null
        String requesterCode = userInfoCodes ? userInfoCodes.first() : null
        String solverCode = userInfoCodes && userInfoCodes.size() > 1 ? userInfoCodes.get(1) : null
        String administratorCode = userInfoCodes && userInfoCodes.size() > 2 ? userInfoCodes.get(2) : null
        String approverCode = userInfoCodes && userInfoCodes.size() > 3 ? userInfoCodes.get(3) : null

        Map<String, Object> refData = new HashMap<>([
                rightsTypeCode: rightsTypeCode,
                storeCode: storeCode,
                storeTypeCode: storeTypeCode,
                projectCode: projectCode,
                docTypeCode: docTypeCode,
                requesterCode: requesterCode,
                solverCode: solverCode,
                administratorCode: administratorCode,
                approverCode: approverCode,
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

        LOG.info("Created Entity #{} in state 'initial'.", currentCount)
    }

    private static Map<String, Object> entityBody(Map<String, Object> refData) {
        String dmsId = TestContext.withUserAndApp(
                TestContext.getRandomUserInRole(ROLE_SS_PMO), APP_GKO,
                () -> { return TestHttp.postDms('snapshot/InitDump/emptyDump.json') })

        List<Map<String, String>> attachments = []
        if (dmsId && refData.docTypeCode) {
            attachments << ([docType: refData.docTypeCode as String, dmsId: dmsId] as Map<String, String>)
        }

        return new LinkedHashMap<String, Object>([
                rightsType: refData.rightsTypeCode ?: null,
                store: refData.storeCode ?: null,
                storeType: refData.storeTypeCode ?: null,
                administrators: (refData.administratorCode) ? [refData.administratorCode as String] : [],
                approvers: (refData.approverCode) ? [refData.approverCode as String] : [],
                commentNote: [
                        text: [
                                content: [
                                        [type: 'text', value: "Test note - ${System.currentTimeMillis()}"],
                                ],
                        ],
                        attachments: attachments,
                ],
                project: refData.projectCode ?: null,
                requester: refData.requesterCode ?: null,
                solver: refData.solverCode ?: null,
                validTo: LocalDate.now().plusDays(30),
        ])
    }

    private static List<String> fetchCodes(String url, String rql = '') {
        return TestContext.withUserAndApp(TestContext.getRandomUserInRole(ROLE_SS_PMO), APP_GKO, () -> {
            List<Map<String, Object>> response = TestHttp.getRql(url, rql)
            response.collect { Map<String, Object> entry -> entry.code as String }
        })
    }

}

// Modified by AI Kilo Code 7.4.22-gratex-016, used model deepseek-v4.1-flash: @BeforeAll setup wrapped in TestContext.withUserAndApp (base test init kept outside)
// Modified by AI Kilo Code 7.4.22-gratex-016, used model gti-litellm/deepseek-v4-flash: construction tests grouped into baseUrl-prefix subpackages (iso/pm/brq/common)
// Modified by AI Kilo Code 7.4.22-gratex-016, used model deepseek-v4.1-flash: aligned with current metadata (commentNote)
// Modified by AI Kilo Code 7.4.22-gratex-016, used model deepseek-v4.1-flash: load project data from ProjectConfigurationConstructionSuiteTest dump
// Modified by AI Kilo Code 7.4.22-gratex-016, used model deepseek-v4.1-flash: select inProgress project and act as its project member (project ref security filter)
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
import org.slf4j.Logger
import org.slf4j.LoggerFactory

import java.time.LocalDateTime

/**
 * Construction test for dataAccess entity.
 *
 * Generated/modified by AI Kilo Code 7.4.22-gratex-016, used model gti-litellm/deepseek-v4-flash
 */
@CompileStatic
class DataAccessConstructionTest {

    // (CoupledTestCase is known-accepted for construction tests: they intentionally
    // couple to base test classes for snapshot root / run coordination.)

    private static final RequestTestBase REQUEST_BASE_TEST = new RequestTestBase()

    private static final String ENTITY_URL = '/brq/data-access/'
    private static final String DATA_ACCESS_REQUEST_TYPE_URL = '/brq/data-access-request-type/'
    private static final String DATA_ACCESS_TYPE_URL = '/brq/data-access-type/'
    private static final String DATA_SYSTEM_URL = '/brq/data-system/'
    private static final String PROJECT_DOC_TYPE_URL = '/pm/project-doc-type/'
    private static final String PROJECT_URL = '/pm/project/'
    private static final String PROJECT_MEMBER_URL = '/pm/project-member/'

    private static final Logger LOG = LoggerFactory.getLogger(DataAccessConstructionTest)

    @BeforeAll
    static void snapshotLoad() {
        REQUEST_BASE_TEST.init()
        TestContext.withUserAndApp(TestContext.getRandomUserInRole('SS_PMO'), 'gko', () -> {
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
        TestContext.withUserAndApp(TestContext.getRandomUserInRole('SS_PMO'), 'gko', () -> {
            File snapshotRoot = REQUEST_BASE_TEST.getSnapshotRoot(DataAccessConstructionTest)
            TestSnapshot.exportSql(new File(snapshotRoot, 'dataAccessConstructionDump.sql'))
            TestSnapshot.exportJson(new File(snapshotRoot, 'dataAccessConstructionDump.json'))
        })
    }

    @Test
    void generateEntities() {
        // The project reference is filtered by the acting user's project membership
        // (ProjectBaseRepositoryExtension.securityFilter), so the DAR must be created by a
        // member of the selected inProgress project.
        List<Map<String, Object>> projects = fetchEntities(PROJECT_URL, 'workflow.state=inProgress&limit(1)')
        assert !projects.empty, 'No project in state inProgress found – run ProjectConfigurationConstructionSuiteTest first'
        String projectCode = projects.first().code as String

        List<Map<String, Object>> projectMembers = fetchEntities(PROJECT_MEMBER_URL, "eq(project,${projectCode})")
        List<String> memberUserCodes = new ArrayList<String>()
        projectMembers.each { Map<String, Object> member ->
            Object memberUser = member.user
            if (memberUser instanceof Map) {
                String code = ((Map) memberUser).code as String
                if (code) {
                    memberUserCodes.add(code)
                }
            } else if (memberUser != null) {
                memberUserCodes.add(memberUser as String)
            }
        }
        assert !memberUserCodes.empty, "No project members found for project ${projectCode}"

        String requesterCode = memberUserCodes.first()
        String approverCode = memberUserCodes.size() > 1 ? memberUserCodes.get(1) : requesterCode
        String actingLogin = TestContext.withUserAndApp(
                TestContext.getRandomUserInRole('SS_PMO'), 'gko',
                () -> { TestContext.getUserLoginsFromCodes(new ArrayList<String>([requesterCode])).first() })

        List<String> dataAccessRequestTypeCodes = fetchCodes(DATA_ACCESS_REQUEST_TYPE_URL, 'limit(1)')
        List<String> dataAccessTypeCodes = fetchCodes(DATA_ACCESS_TYPE_URL, 'limit(1)')
        List<String> dataSystemCodes = fetchCodes(DATA_SYSTEM_URL, 'limit(1)')
        List<String> docTypeCodes = fetchCodes(PROJECT_DOC_TYPE_URL, 'limit(1)')

        String dataAccessRequestTypeCode = dataAccessRequestTypeCodes ? dataAccessRequestTypeCodes.first() : null
        String dataAccessTypeCode = dataAccessTypeCodes ? dataAccessTypeCodes.first() : null
        String dataSystemCode = dataSystemCodes ? dataSystemCodes.first() : null
        String docTypeCode = docTypeCodes ? docTypeCodes.first() : null

        Map createdEntity = TestContext.withUserAndApp(actingLogin, 'gko') {
            String expectedDmsId = TestHttp.postDms('snapshot/InitDump/emptyDump.json')

            Map<String, Object> body = [
                approvers: [approverCode],
                dataAccessRequestOnBehalf: actingLogin,
                dataAccessRequestType: dataAccessRequestTypeCode,
                dataAccessType: dataAccessTypeCode,
                dataSystem: dataSystemCode,
                project: projectCode,
                requester: requesterCode,
                timeFrom: LocalDateTime.now().minusDays(5).toString(),
                timeTo: LocalDateTime.now().plusDays(30).toString(),
                commentNote: [
                    text: [
                        content: [
                            [type: 'text', value: "Test note - ${System.currentTimeMillis()}"],
                        ],
                    ],
                    attachments: (expectedDmsId && docTypeCode)
                            ? [[dmsId: expectedDmsId, docType: docTypeCode, renameFileName: 'testfile.json']]
                            : [],
                ],
            ]

            Response project = TestHttp.createEntity(ENTITY_URL, body)
            String entityId = TestHttp.id(project)
            TestHttp.getEntityMap("${ENTITY_URL}${entityId}")
        }

        LOG.info("Created dataAccess entity '{}' in state 'initial' for project '{}'.",
                createdEntity.code, projectCode)
    }

    private static List<Map<String, Object>> fetchEntities(String url, String rql = '') {
        return TestContext.withUserAndApp(TestContext.getRandomUserInRole('SS_PMO'), 'gko', () -> {
            TestHttp.getRql(url, rql)
        })
    }

    private static List<String> fetchCodes(String url, String rql = '') {
        return TestContext.withUserAndApp(TestContext.getRandomUserInRole('SS_PMO'), 'gko', () -> {
            List<Map<String, Object>> response = TestHttp.getRql(url, rql)
            response.collect { item -> item.code as String }
        })
    }

}

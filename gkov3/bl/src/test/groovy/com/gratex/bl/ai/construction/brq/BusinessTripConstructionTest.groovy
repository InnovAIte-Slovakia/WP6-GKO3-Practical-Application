// Modified by AI Kilo Code 7.4.22-gratex-016, used model deepseek-v4.1-flash: @BeforeAll setup wrapped in TestContext.withUserAndApp (base test init kept outside)
// Generated/modified by AI RooCode 3.52.1, used model minimax-m2.5
// Modified by AI Kilo Code 7.4.22-gratex-016, used model gti-litellm/deepseek-v4-flash: construction tests grouped into baseUrl-prefix subpackages (iso/pm/brq/common)
// Modified by AI Kilo Code 7.4.22-gratex-016, used model gti-litellm/deepseek-v4-flash
// Modified by AI Kilo Code 7.4.22-gratex-016, used model deepseek-v4.1-flash: aligned with current metadata (commentNote, workflow states)
package com.gratex.bl.ai.construction.brq

import com.gratex.bl.common.RequestTestBase
import com.gratex.bl.test.TestContext
import com.gratex.bl.test.TestHttp
import com.gratex.bl.test.TestSnapshot
import groovy.transform.CompileStatic
import io.restassured.response.Response
import org.junit.jupiter.api.AfterAll
import org.junit.jupiter.api.BeforeAll
import org.junit.jupiter.api.Test

import java.time.LocalDateTime
import java.time.format.DateTimeFormatter
import java.util.concurrent.atomic.AtomicInteger
import org.slf4j.Logger
import org.slf4j.LoggerFactory

/**
 * Construction test for businessTrip entity.
 *
 * Generated/modified by AI RooCode 3.52.1, used model minimax-m2.5
 * Modified by AI Kilo Code 7.4.22-gratex-016, used model gti-litellm/deepseek-v4-flash
 */
@CompileStatic
class BusinessTripConstructionTest {

    private static final RequestTestBase REQUEST_BASE_TEST = new RequestTestBase()

    private static final String ENTITY_URL = '/brq/business-trip/'

    private static final String MEANS_OF_TRANSPORT_URL = '/brq/means-of-transport/'
    private static final String PROJECT_DOC_TYPE_URL = '/pm/project-doc-type/'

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
            [state: 'realized', actions: [
                    [action: 'approve', roles: ['@approver'], writableByRole: [:]],
                    [action: 'realize', roles: ['@requester'], writableByRole: [:]],
            ]],
            [state: 'approved', actions: [
                    [action: 'approve', roles: ['@approver'], writableByRole: [:]],
                    [action: 'realize', roles: ['@requester'], writableByRole: [:]],
                    [action: 'supplementation', roles: ['@approver'], writableByRole: [:]],
            ]],
            [state: 'canceled', actions: [
                    [action: 'cancel', roles: ['@requester', '@approver'], writableByRole: [:]],
            ]],
    ])

    private static final Logger LOG = LoggerFactory.getLogger(BusinessTripConstructionTest)

    private static final int DEFAULT_DAYS_BACK = 10
    private static final int DEFAULT_DAYS_FORWARD = 30

    @BeforeAll
    static void snapshotLoad() {
        REQUEST_BASE_TEST.init()
        TestContext.withUserAndApp(TestContext.getRandomUserInRole('SS_PMO'), 'gko', () -> {
            File sqlFile = new File(REQUEST_BASE_TEST.getSnapshotRoot(BusinessTripCarConstructionTest),
                    'businessTripCarConstructionDump.sql')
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
            File snapshotRoot = REQUEST_BASE_TEST.getSnapshotRoot(BusinessTripConstructionTest)
            TestSnapshot.exportSql(new File(snapshotRoot, 'businessTripConstructionDump.sql'))
            TestSnapshot.exportJson(new File(snapshotRoot, 'businessTripConstructionDump.json'))
        })
    }

    @Test
    void generateEntities() {
        List<String> meansOfTransportCodes = fetchCodes(MEANS_OF_TRANSPORT_URL)
        List<String> docTypeCodes = fetchCodes(PROJECT_DOC_TYPE_URL, 'limit(1)')

        List<String> users = REQUEST_BASE_TEST.testUsers()

        List<String> meansOfTransportList = meansOfTransportCodes.empty ? [null] : meansOfTransportCodes
        List<String> docTypeList = docTypeCodes.empty ? [null] : docTypeCodes

        List<List> combs = [
                ENTITY_WORKFLOW_STATES,
                meansOfTransportList,
                [true, false],
        ].combinations()

        AtomicInteger entityCounter = new AtomicInteger(0)

        List<Map<String, Object>> testUsersWithApprover = TestContext.withUserAndApp(
                TestContext.getRandomUserInRole('SS_PMO'), 'gko') {
            TestHttp.getRql('/security/user/', "in(code,(${users.join(',')}))&department=SD_SDG")
        }

        combs.each { List<Object> comb ->
            Map<String, Object> wfEntryMap = comb[0] as Map<String, Object>
            String targetState = wfEntryMap.state as String
            List<Map<String, Object>> actionSteps = wfEntryMap.actions as List<Map<String, Object>>

            int currentCount = entityCounter.incrementAndGet()
            String entityName = "Business Trip ${currentCount} - ${targetState}"

            String user = TestContext.randomUser(testUsersWithApprover.login)
            Map createdEntity = generateEntity(comb, user, currentCount, docTypeList)

            applyWorkflowActions(createdEntity, actionSteps)

            LOG.info('Created BusinessTrip #{} \'{}\' in state \'{}\'.', currentCount, entityName, targetState)
        }
    }

    private static List<String> fetchCodes(String url, String rql = '') {
        return TestContext.withUserAndApp(TestContext.getRandomUserInRole('SS_PMO'), 'gko', () -> {
            List<Map<String, Object>> response = TestHttp.getRql(url, rql)
            response.collect { responseEntry -> responseEntry.code as String }
        })
    }

    private static Map generateEntity(List<Object> comb, String user, int currentCount,
                                      List<String> docTypeList) {
        String meansOfTransportCode = comb[1] as String
        return TestContext.withUserAndApp(user, 'gko') {
            String expectedDmsId = TestHttp.postDms('snapshot/InitDump/emptyDump.json')

            String timeFrom = LocalDateTime.now()
                    .plusDays(currentCount % DEFAULT_DAYS_BACK + 1)
                    .format(DateTimeFormatter.ISO_LOCAL_DATE_TIME)
            String timeTo = LocalDateTime.now()
                    .plusDays(currentCount % DEFAULT_DAYS_FORWARD + 1)
                    .format(DateTimeFormatter.ISO_LOCAL_DATE_TIME)

            Map<String, Object> body = [
                    destinationCity : "City ${currentCount}",
                    meansOfTransport: meansOfTransportCode,
                    foreignTrip     : comb[2],
                    timeFrom        : timeFrom,
                    timeTo          : timeTo,
                    customerName    : "Customer ${currentCount}",
                    commentNote     : [
                            text       : [
                                    content: [
                                            [
                                                    type : 'text',
                                                    value: "Test note - ${System.currentTimeMillis()}",
                                            ],
                                    ],
                            ],
                            attachments: docTypeList[0] ? [
                                    [
                                            docType       : docTypeList[0],
                                            renameFileName: "testFile_${currentCount}.json",
                                            dmsId         : expectedDmsId,
                                    ],
                            ] : [],
                    ],
            ]

            Response project = TestHttp.createEntity(ENTITY_URL, body)
            String entityId = TestHttp.id(project)
            TestHttp.getEntityMap("${ENTITY_URL}${entityId}")
        }
    }

    private static void applyWorkflowActions(Map createdEntity, List<Map<String, Object>> actionSteps) {
        actionSteps.each { stepMap ->
            String actionName = stepMap.action as String
            List<String> stepRoles = stepMap.roles as List<String>

            String execRole = stepRoles[new Random().nextInt(stepRoles.size())]
            List<String> usersInRole = REQUEST_BASE_TEST.entityRolesUsers(createdEntity, [execRole])
            String user = TestContext.randomUser(usersInRole)

            TestContext.withUserAndApp(user, 'gko') {
                TestHttp.updateWorkflowEntity("${ENTITY_URL}${createdEntity.code}", actionName, [:])
            }
        }
    }

}

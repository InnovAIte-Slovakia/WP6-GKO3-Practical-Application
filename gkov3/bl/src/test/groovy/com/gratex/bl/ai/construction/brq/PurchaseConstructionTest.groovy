// Modified by AI Kilo Code 7.4.22-gratex-016, used model deepseek-v4.1-flash: @BeforeAll setup wrapped in TestContext.withUserAndApp (base test init kept outside)
// Modified by AI Kilo Code 7.4.22-gratex-016, used model gti-litellm/deepseek-v4-flash: construction tests grouped into baseUrl-prefix subpackages (iso/pm/brq/common)
// Modified by AI Kilo Code 7.4.22-gratex-016, used model deepseek-v4.1-flash: aligned with current metadata (commentNote, workflow states)
// Modified by AI Kilo Code 7.4.22-gratex-016, used model deepseek-v4.1-flash: approve as the entity's real @approver (division approvers of the requester) instead of a random department user
// Generated/modified by AI, used model `laguna-s-2.1`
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

import java.util.concurrent.ThreadLocalRandom
import java.util.concurrent.atomic.AtomicInteger
import org.slf4j.Logger
import org.slf4j.LoggerFactory

/**
 * Construction test for purchase — keep this Javadoc directly above the class annotation.
 * See the header comment of the skeleton for adaptation instructions; remove it when done.
 */
@CompileStatic
class PurchaseConstructionTest {

    private static final RequestTestBase REQUEST_BASE_TEST = new RequestTestBase()

    private static final String ENTITY_URL = '/brq/purchase/'

    private static final String PROJECT_DOC_TYPE_URL = '/pm/project-doc-type/'
    private static final String PURCHASE_TYPE_URL = '/brq/purchase-type/'

    private static final String ROLE_SS_PMO = 'SS_PMO'
    private static final String APP_GKO = 'gko'

    private static final List<Map<String, Object>> ENTITY_WORKFLOW_STATES = new ArrayList<Map<String, Object>>([
            [state: 'initial', actions: []],
            [state: 'approved', actions: [
                    [action: 'approve', roles: ['@approver'], writableByRole: [:]],
            ]],
            [state: 'rejected', actions: [
                    [action: 'reject', roles: ['@approver'], writableByRole: [:]],
            ]],
            [state: 'canceled', actions: [
                    [action: 'cancel', roles: ['@requester'], writableByRole: [:]],
            ]],
            [state: 'inProgress', actions: [
                    [action: 'approve', roles: ['@approver'], writableByRole: [:]],
                    [action: 'startWork', roles: ['FIN_PPCGMEMBER'], writableByRole: [:]],
            ]],
            [state: 'processed', actions: [
                    [action: 'approve', roles: ['@approver'], writableByRole: [:]],
                    [action: 'startWork', roles: ['FIN_PPCGMEMBER'], writableByRole: [:]],
                    [action: 'process', roles: ['FIN_PPCGMEMBER'], writableByRole: [:]],
            ]],
            [state: 'waiting', actions: [
                    [action: 'approve', roles: ['@approver'], writableByRole: [:]],
                    [action: 'startWork', roles: ['FIN_PPCGMEMBER'], writableByRole: [:]],
                    [action: 'wait', roles: ['FIN_PPCGMEMBER'], writableByRole: [:]],
            ]],
            [state: 'inProgress', actions: [
                    [action: 'approve', roles: ['@approver'], writableByRole: [:]],
                    [action: 'startWork', roles: ['FIN_PPCGMEMBER'], writableByRole: [:]],
                    [action: 'wait', roles: ['FIN_PPCGMEMBER'], writableByRole: [:]],
                    [action: 'backToWork', roles: ['FIN_PPCGMEMBER'], writableByRole: [:]],
            ]],
            [state: 'rejected', actions: [
                    [action: 'approve', roles: ['@approver'], writableByRole: [:]],
                    [action: 'reject', roles: ['FIN_PPCGMEMBER'], writableByRole: [:]],
            ]],
            [state: 'initial', actions: [
                    [action: 'approve', roles: ['@approver'], writableByRole: [:]],
                    [action: 'supplementation', roles: ['FIN_PPCGMEMBER'], writableByRole: [:]],
            ]],
            [state: 'canceled', actions: [
                    [action: 'approve', roles: ['@approver'], writableByRole: [:]],
                    [action: 'cancel', roles: ['@requester'], writableByRole: [:]],
            ]],
    ])

    private static final Logger LOG = LoggerFactory.getLogger(PurchaseConstructionTest)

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
            File snapshotRoot = REQUEST_BASE_TEST.getSnapshotRoot(PurchaseConstructionTest)
            TestSnapshot.exportSql(new File(snapshotRoot, 'purchaseConstructionDump.sql'))
            TestSnapshot.exportJson(new File(snapshotRoot, 'purchaseConstructionDump.json'))
        })
    }

    @Test
    void generateEntities() {
        List<String> approverCodes = REQUEST_BASE_TEST.testUsers()
        List<String> requesterCodes = REQUEST_BASE_TEST.testUsers()
        List<String> solverCodes = REQUEST_BASE_TEST.testUsers()

        List<String> docTypeCodes = fetchCodes(PROJECT_DOC_TYPE_URL, 'limit(1)')
        List<String> purchaseTypeCode = fetchCodes(PURCHASE_TYPE_URL, 'limit(1)')

        String approverCode = approverCodes ? approverCodes.first() : null
        String requesterCode = requesterCodes ? requesterCodes.first() : null
        String solverCode = solverCodes ? solverCodes.first() : null
        String docTypeCode = docTypeCodes ? docTypeCodes.first() : null
        String purchaseType = purchaseTypeCode ? purchaseTypeCode.first() : null

        Map<String, Object> refData = new HashMap<>([
                approverCode: approverCode,
                requesterCode: requesterCode,
                solverCode: solverCode,
                docTypeCode: docTypeCode,
                purchaseType: purchaseType,
        ])

        AtomicInteger entityCounter = new AtomicInteger(0)

        ENTITY_WORKFLOW_STATES.each { wfEntry ->
            Map<String, Object> wfEntryMap = wfEntry as Map<String, Object>
            String targetState = wfEntryMap.state as String
            List<Map<String, Object>> actionSteps = wfEntryMap.actions as List<Map<String, Object>>

            int currentCount = entityCounter.incrementAndGet()

            List<String> usersInRole = REQUEST_BASE_TEST.entityRolesUsers(null, [ROLE_SS_PMO])
            String user = TestContext.randomUser(usersInRole)

            Map<String, Object> body = entityBody(refData)

            Map createdEntity = TestContext.withUserAndApp(user, APP_GKO, () -> {
                Response entity = TestHttp.createEntity(ENTITY_URL, body)
                String entityId = TestHttp.id(entity)
                TestHttp.getEntityMap("${ENTITY_URL}${entityId}")
            })

            // The start rule resolves approvers from the requester's division, and the
            // approvers field is readable only by the requester/approvers. Read the entity
            // in the requester context so the approval is performed by a real @approver.
            List<String> approverLogins = fetchApproverLogins(createdEntity, requesterCode)

            applyWorkflowActions(createdEntity, actionSteps, approverLogins)

            LOG.info("Created Entity #{} in state '{}'.", currentCount, targetState)
        }
    }

    private static Map<String, Object> entityBody(Map<String, Object> refData = [:]) {
        String approverCode = refData.approverCode as String
        String requesterCode = refData.requesterCode as String
        String solverCode = refData.solverCode as String
        String docTypeCode = refData.docTypeCode as String
        String purchaseType = refData.purchaseType as String

        String dmsId = TestContext.withUserAndApp(
                TestContext.getRandomUserInRole(ROLE_SS_PMO), APP_GKO,
                () -> { return TestHttp.postDms('snapshot/InitDump/emptyDump.json') })

        List<Map<String, String>> attachments = []
        if (dmsId && docTypeCode) {
            attachments << ([docType: docTypeCode, dmsId: dmsId, renameFileName: 'purchase_doc'] as Map<String, String>)
        }

        return new LinkedHashMap<String, Object>([
                name: "Purchase_${System.currentTimeMillis()}",
                requester: requesterCode ?: null,
                solver: solverCode ?: null,
                approvers: approverCode ? [approverCode] : [],
                purchaseType: purchaseType ?: null,
                commentNote: [
                        text: [
                                content: [
                                        [type: 'text', value: "Test note - ${System.currentTimeMillis()}"],
                                ],
                        ],
                        attachments: attachments,
                ],
        ])
    }

    /**
     * Resolves the real approvers of the created purchase request. Purchase approvers are
     * the division approvers of the requester (see the workflow "Resolve Approvers" rule),
     * not the approvers of the creating user's department. The approvers field is readable
     * only by the requester and the approvers themselves, therefore the entity is loaded in
     * the requester context.
     */
    private static List<String> fetchApproverLogins(Map createdEntity, String requesterCode) {
        if (!createdEntity || !requesterCode) {
            return []
        }

        List<String> requesterLogins = TestContext.withUserAndApp(
                TestContext.getRandomUserInRole(ROLE_SS_PMO), APP_GKO,
                () -> { TestContext.getUserLoginsFromCodes(new ArrayList<String>([requesterCode])) })
        if (requesterLogins.isEmpty()) {
            return []
        }

        String requesterLogin = requesterLogins.first()
        Map requesterView = TestContext.withUserAndApp(requesterLogin, APP_GKO, () -> {
            TestHttp.getEntityMap("${ENTITY_URL}${createdEntity.code}")
        })

        List<String> approverCodes = new ArrayList<String>()
        Object approversValue = requesterView['approvers']
        if (approversValue instanceof Collection) {
            ((Collection) approversValue).each { Object item ->
                if (item instanceof Map) {
                    Object code = ((Map) item)['code']
                    if (code != null) {
                        approverCodes.add(code.toString())
                    }
                } else if (item != null) {
                    approverCodes.add(item.toString())
                }
            }
        } else if (approversValue != null) {
            approverCodes.add(approversValue.toString())
        }

        if (approverCodes.isEmpty()) {
            return []
        }

        return TestContext.withUserAndApp(
                TestContext.getRandomUserInRole(ROLE_SS_PMO), APP_GKO,
                () -> { TestContext.getUserLoginsFromCodes(approverCodes) })
    }

    private static void applyWorkflowActions(Map createdEntity, List<Map<String, Object>> actionSteps,
                                             List<String> approverLogins) {
        actionSteps.each { stepMap ->
            String actionName = stepMap.action as String
            List<String> stepRoles = stepMap.roles as List<String>
            Map<String, List<String>> writableByRole = stepMap.writableByRole as Map<String, List<String>>

            String execRole = stepRoles[ThreadLocalRandom.current().nextInt(stepRoles.size())]
            List<String> usersInRole
            if (execRole == '@approver') {
                assert !approverLogins.isEmpty() :
                        "No @approver users resolved for ${createdEntity.code} (requester ${createdEntity.requester})"
                usersInRole = approverLogins
            } else {
                usersInRole = REQUEST_BASE_TEST.entityRolesUsers(createdEntity, [execRole])
            }
            String actionUser = TestContext.randomUser(usersInRole)

            TestContext.withUserAndApp(actionUser, APP_GKO, () -> {
                TestHttp.updateWorkflowEntity("${ENTITY_URL}${createdEntity.code}", actionName, [:])

                List<String> newProps = writableByRole?.get(execRole) ?: []
                if (newProps) {
                    Map<String, Object> updateBody = [:]
                    if (newProps.contains('progress')) {
                        updateBody.progress = 0.5
                    }
                    if (updateBody) {
                        TestHttp.updateEntity("${ENTITY_URL}${createdEntity.code}", updateBody)
                    }
                }
            })
        }
    }

    private static List<String> fetchCodes(String url, String rql = '') {
        return TestContext.withUserAndApp(TestContext.getRandomUserInRole(ROLE_SS_PMO), APP_GKO, () -> {
            List<Map<String, Object>> response = TestHttp.getRql(url, rql)
            response.collect { Map<String, Object> entry -> entry.code as String }
        })
    }

}

// Modified by AI Kilo Code 7.4.22-gratex-016, used model gti-litellm/deepseek-v4.1-flash: workflow actions now send the metadata transitionProperty note payload (required on the action context model, e.g. rejectionNote)
// Modified by AI Kilo Code 7.4.22-gratex-016, used model deepseek-v4.1-flash: @BeforeAll setup wrapped in TestContext.withUserAndApp (base test init kept outside)
// Generated/modified by AI Kilo Code 7.4.22-gratex-016, used model gti-litellm/deepseek-v4-flash
// Modified by AI Kilo Code 7.4.22-gratex-016, used model gti-litellm/deepseek-v4-flash: construction tests grouped into baseUrl-prefix subpackages (iso/pm/brq/common)
// Modified by AI Kilo Code 7.4.22-gratex-016, used model deepseek-v4.1-flash: aligned construction body with current metadata
// Modified by AI Kilo Code 7.8.1-gratex-019, used model litellm/deepseek-v4.1-flash: transitionLogs are server-managed
// Modified by AI Kilo Code 7.4.22-gratex-016, used model deepseek-v4.1-flash: refreshed against slaSupport.json (valid workflow paths from slaSupportWorkflow, customerPriority required, project-tag ref, parentItem required by init rule, removed slaTwoStageApprover)
// Modified by AI Kilo Code 7.4.22-gratex-016, used model gti-litellm/deepseek-v4.1-flash: supervisor references slaUserInfo, so resolve it from the SLA user WS for the project's customer company (same fix as IssueConstructionTest)
// Generated/modified by AI Kilo Code 7.8.1-gratex-019, used model gti-litellm/minimax-m2.5: tester/taskType/waitingFor/solverFinderWords/approver/analyst/progress/category are not allowed by createJson/slaSupportRepository.json
// Modified by AI Kilo Code 7.8.1-gratex-019, used model gti-litellm/laguna-s-2.1: added descriptionNote to create body (required by workflow start action)
// Modified by AI Kilo Code 7.8.1-gratex-019, used model gti-litellm/laguna-s-2.1: seed missing PRJ rows in global.pm.projectItem after snapshot reload so parentItem=PRJ resolves during create (copyProjectItem skips PRJ)
// Modified by AI Kilo Code 7.4.22-gratex-016, used model gti-litellm/deepseek-v4.1-flash: supervisor uses the predefined SLA user code customer1 instead of resolving it per company
// Modified by AI Kilo Code 7.4.22-gratex-016, used model gti-litellm/deepseek-v4.1-flash: domainExpert uses the approver project member because the SLA task copies it to task.approver (checkMemberRoleApprover)
// Modified by AI Kilo Code 7.8.1-gratex-019, used model litellm/deepseek-v4.1-flash: deliverService declares required(['limit']); resolve the limit from the parent project (created by LimitConstructionTest when missing) instead of creating one in the SLA test
// Modified by AI Kilo Code 7.8.27-gratex-028, used model gti-litellm/deepseek-v4.1-flash: cloned from SlaSupportConstructionTest; customer-state actions now run as the SLA customer user against the sla3 application
package com.gratex.bl.ai.construction.pm

import com.gratex.bl.ai.construction.pm.project.ProjectConfigurationConstructionSuiteTest
import com.gratex.bl.common.ProjectEntityTestBase
import com.gratex.bl.config.Env
import com.gratex.bl.test.TestContext
import com.gratex.bl.test.TestHttp
import com.gratex.bl.test.TestSnapshot
import groovy.transform.CompileStatic
import io.restassured.response.Response
import org.junit.jupiter.api.AfterAll
import org.junit.jupiter.api.BeforeAll
import org.junit.jupiter.api.Test

import java.time.LocalDate
import java.time.LocalDateTime
import java.util.concurrent.ThreadLocalRandom
import java.util.concurrent.atomic.AtomicInteger
import org.slf4j.Logger
import org.slf4j.LoggerFactory

/**
 * Construction test for slaSupport entity.
 * Creates entities in all reachable workflow states using valid action sequences.
 */
@CompileStatic
class SlaSupportSlaAppConstructionTest {

    private static final ProjectEntityTestBase PROJECT_ENTITY_BASE_TEST = new ProjectEntityTestBase()

    private static final String ENTITY_URL = '/pm/sla-support/'
    private static final String PROJECT_URL = '/pm/project/'
    private static final String PROJECT_PRIORITY_URL = '/pm/project-priority/'
    private static final String PROJECT_MEMBER_URL = '/pm/project-member/'
    private static final String PROJECT_TAG_URL = '/pm/project-tag/'
    private static final String TASK_CATEGORY_URL = '/pm/task-category/'
    private static final String TASK_TYPE_URL = '/pm/task-type/'
    private static final String PROJECT_ENVIRONMENT_URL = '/pm/project-environment/'
    private static final String PROJECT_LOB_URL = '/pm/project-lob/'
    private static final String PROJECT_DOC_TYPE_URL = '/pm/project-doc-type/'
    private static final String CONTROLLING_CATEGORY_URL = '/pm/controlling-category/'
    private static final String CONTROLLING_PROJECT_URL = '/pm/controlling-project/'
    private static final String INVESTMENT_ACTION_URL = '/pm/investment-action/'
    private static final String LIMIT_URL = '/pm/limit/'
    private static final String COMPANY_URL = '/pm/company/'
    private static final String SERVICE_TYPE_URL = '/pm/service-type/'
    private static final String WAIT_REASON_TYPE_URL = '/pm/wait-reason-type/'

    /** Customer SLA user used for actions performed against the sla3 application. */
    private static final String CUSTOMER1 = Env.SLA_USERNAME
    private static final String APP_SLA = 'sla'

    /** Predefined SlaAppUserInfo code used for the supervisor property. */
    private static final String SUPERVISOR_USER_CODE = CUSTOMER1

    /** States where the workflow allows the customer role to act (SlaSupportWorkflow.customerStates). */
    private static final List<String> CUSTOMER_STATES = [
            'rejected',
            'proposalSubmitted',
            'proposalSupervised',
            'appraisalSupervised',
            'serviceDelivered',
            'acceptationProtocolSent',
            'supplementation',
            'cooperation',
            'inTesting',
    ]

    private static final String ROLE_ESB_SLA = 'ESB_SLA'
    private static final String ROLE_IS_SLADIRECTOR = 'IS_SLADIRECTOR'
    private static final String ROLE_IS_SLAHEAD = 'IS_SLAHEAD'
    private static final String ROLE_IS_SLAMEMBER = 'IS_SLAMEMBER'
    private static final String ROLE_SS_PMO = 'SS_PMO'
    private static final String APP_GKO = 'gko'

    private static final List<String> WORKFLOW_ROLES = [
            ROLE_ESB_SLA,
            ROLE_IS_SLADIRECTOR,
            ROLE_IS_SLAMEMBER,
            ROLE_IS_SLAHEAD,
    ]

    // Transition properties per source state and action (slaSupport.json). The source
    // state is part of the key because the same action name may declare different
    // transition properties in different states.
    // GLOBAL keys cover the workflow-level requestCancel/requestFreeze actions, whose
    // action models are built by DslWorkflow.build() and therefore require their notes.
    // requestUnfreeze is still absent: it declares the non-existent requestUnfreezeNote,
    // so its action model contains only _revision and it must be called without a payload.
    private static final Map<String, List<String>> ACTION_TRANSITION_PROPERTIES = new LinkedHashMap<String, List<String>>([
            'registered:reject'                    : ['rejectionNote'],
            'freezeRequested:rejectFreeze'         : ['freezeRejectionNote'],
            'unfreezeRequested:rejectUnfreeze'     : ['unfreezeRejectionNote'],
            'cancelRequested:rejectCancel'         : ['cancelRejectionNote'],
            'proposalInProgress:requestSupplementation': ['supplementationNote'],
            'proposalInProgress:finishProposal': ['proposalNote'],
            'supplementation:provideSupplementation': ['supplementationNote'],
            'frozen:requestUnfreeze'               : ['unfreezeRequestNote'],
            'cooperation:provideCooperation'       : ['cooperationNote'],
            'serviceDelivered:doNotAcceptService'  : ['serviceRejectionNote'],
            'GLOBAL:requestCancel'                 : ['cancelRequestNote'],
            'GLOBAL:requestFreeze'                 : ['freezeRequestNote'],
    ])

    private static final Map<String, Map<String, Object>> ACTION_REQUIRED_PROPERTIES = new LinkedHashMap<String, Map<String, Object>>([
            'solved:toTesting'               : [solutionNote: [text: [content: [[type: 'text', value: 'Construction test solution note']]]]],
            'solved:deliverService'          : [solutionNote: [text: [content: [[type: 'text', value: 'Construction test solution note']]]]],
            'proposalFinished:deliverService': [solutionNote: [text: [content: [[type: 'text', value: 'Construction test solution note']]]]],
    ])

    // Workflow paths from slaSupport.json (slaSupportWorkflow), verified by walking
    // the metadata graph from the 'initial' state. Global requestCancel/requestFreeze
    // actions are blocked by their predicate in initial/canceled/serviceAccepted/
    // cancelRequested/freezeRequested, therefore they are requested after register.
    // slaSupport has no appraisal states (unlike slaChr).
    private static final List<Map<String, Object>> ENTITY_WORKFLOW_STATES = new ArrayList<Map<String, Object>>([
            [state: 'initial', actions: []],
            [state: 'registered', actions: [
                    [action: 'register', roles: WORKFLOW_ROLES, writableByRole: [:]],
            ]],
            [state: 'rejected', actions: [
                    [action: 'register', roles: WORKFLOW_ROLES, writableByRole: [:]],
                    [action: 'reject', roles: WORKFLOW_ROLES, writableByRole: [:]],
            ]],
            // ----- proposal branch -----
            [state: 'proposalInProgress', actions: [
                    [action: 'register', roles: WORKFLOW_ROLES, writableByRole: [:]],
                    [action: 'proposalToProgress', roles: WORKFLOW_ROLES, writableByRole: [:]],
            ]],
            [state: 'proposalInProgress', actions: [
                    [action: 'register', roles: WORKFLOW_ROLES, writableByRole: [:]],
                    [action: 'proposalToProgress', roles: WORKFLOW_ROLES, writableByRole: [:]],
                    [action: 'finishProposal', roles: WORKFLOW_ROLES, writableByRole: [:]],
                    [action: 'submitProposal', roles: WORKFLOW_ROLES, writableByRole: [:]],
                    [action: 'rejectProposal', roles: WORKFLOW_ROLES, writableByRole: [:]],
                    [action: 'backToProposalnProgress', roles: WORKFLOW_ROLES, writableByRole: [:]],
            ]],
            [state: 'supplementation', actions: [
                    [action: 'register', roles: WORKFLOW_ROLES, writableByRole: [:]],
                    [action: 'proposalToProgress', roles: WORKFLOW_ROLES, writableByRole: [:]],
                    [action: 'requestSupplementation', roles: WORKFLOW_ROLES, writableByRole: [:]],
            ]],
            [state: 'proposalFinished', actions: [
                    [action: 'register', roles: WORKFLOW_ROLES, writableByRole: [:]],
                    [action: 'proposalToProgress', roles: WORKFLOW_ROLES, writableByRole: [:]],
                    [action: 'finishProposal', roles: WORKFLOW_ROLES, writableByRole: [:]],
            ]],
            [state: 'proposalSubmitted', actions: [
                    [action: 'register', roles: WORKFLOW_ROLES, writableByRole: [:]],
                    [action: 'proposalToProgress', roles: WORKFLOW_ROLES, writableByRole: [:]],
                    [action: 'finishProposal', roles: WORKFLOW_ROLES, writableByRole: [:]],
                    [action: 'submitProposal', roles: WORKFLOW_ROLES, writableByRole: [:]],
            ]],
            [state: 'proposalRejected', actions: [
                    [action: 'register', roles: WORKFLOW_ROLES, writableByRole: [:]],
                    [action: 'proposalToProgress', roles: WORKFLOW_ROLES, writableByRole: [:]],
                    [action: 'finishProposal', roles: WORKFLOW_ROLES, writableByRole: [:]],
                    [action: 'submitProposal', roles: WORKFLOW_ROLES, writableByRole: [:]],
                    [action: 'rejectProposal', roles: WORKFLOW_ROLES, writableByRole: [:]],
            ]],
            [state: 'proposalAccepted', actions: [
                    [action: 'register', roles: WORKFLOW_ROLES, writableByRole: [:]],
                    [action: 'proposalToProgress', roles: WORKFLOW_ROLES, writableByRole: [:]],
                    [action: 'finishProposal', roles: WORKFLOW_ROLES, writableByRole: [:]],
                    [action: 'submitProposal', roles: WORKFLOW_ROLES, writableByRole: [:]],
                    [action: 'acceptProposal', roles: WORKFLOW_ROLES, writableByRole: [:]],
            ]],
            // ----- solution branch -----
            [state: 'solutionInProgress', actions: [
                    [action: 'register', roles: WORKFLOW_ROLES, writableByRole: [:]],
                    [action: 'solutionToProgress', roles: WORKFLOW_ROLES, writableByRole: [:]],
            ]],
            [state: 'solutionInProgress', actions: [
                    [action: 'register', roles: WORKFLOW_ROLES, writableByRole: [:]],
                    [action: 'solutionToProgress', roles: WORKFLOW_ROLES, writableByRole: [:]],
                    [action: 'requestCooperation', roles: WORKFLOW_ROLES, writableByRole: [:]],
                    [action: 'provideCooperation', roles: WORKFLOW_ROLES, writableByRole: [:]],
            ]],
            [state: 'solutionInProgress', actions: [
                    [action: 'register', roles: WORKFLOW_ROLES, writableByRole: [:]],
                    [action: 'proposalToProgress', roles: WORKFLOW_ROLES, writableByRole: [:]],
                    [action: 'finishProposal', roles: WORKFLOW_ROLES, writableByRole: [:]],
                    [action: 'submitProposal', roles: WORKFLOW_ROLES, writableByRole: [:]],
                    [action: 'acceptProposal', roles: WORKFLOW_ROLES, writableByRole: [:]],
                    [action: 'solutionToProgress', roles: WORKFLOW_ROLES, writableByRole: [:]],
            ]],
            [state: 'cooperation', actions: [
                    [action: 'register', roles: WORKFLOW_ROLES, writableByRole: [:]],
                    [action: 'solutionToProgress', roles: WORKFLOW_ROLES, writableByRole: [:]],
                    [action: 'requestCooperation', roles: WORKFLOW_ROLES, writableByRole: [:]],
            ]],
            [state: 'solved', actions: [
                    [action: 'register', roles: WORKFLOW_ROLES, writableByRole: [:]],
                    [action: 'solutionToProgress', roles: WORKFLOW_ROLES, writableByRole: [:]],
                    [action: 'toSolved', roles: WORKFLOW_ROLES, writableByRole: [:]],
            ]],
            [state: 'inTesting', actions: [
                    [action: 'register', roles: WORKFLOW_ROLES, writableByRole: [:]],
                    [action: 'solutionToProgress', roles: WORKFLOW_ROLES, writableByRole: [:]],
                    [action: 'toSolved', roles: WORKFLOW_ROLES, writableByRole: [:]],
                    [action: 'toTesting', roles: WORKFLOW_ROLES, writableByRole: [:]],
            ]],
            [state: 'inTesting', actions: [
                    [action: 'register', roles: WORKFLOW_ROLES, writableByRole: [:]],
                    [action: 'solutionToProgress', roles: WORKFLOW_ROLES, writableByRole: [:]],
                    [action: 'toSolved', roles: WORKFLOW_ROLES, writableByRole: [:]],
                    [action: 'toTesting', roles: WORKFLOW_ROLES, writableByRole: [:]],
                    [action: 'doNotAcceptTest', roles: WORKFLOW_ROLES, writableByRole: [:]],
                    [action: 'backToTesting', roles: WORKFLOW_ROLES, writableByRole: [:]],
            ]],
            [state: 'testingAccepted', actions: [
                    [action: 'register', roles: WORKFLOW_ROLES, writableByRole: [:]],
                    [action: 'solutionToProgress', roles: WORKFLOW_ROLES, writableByRole: [:]],
                    [action: 'toSolved', roles: WORKFLOW_ROLES, writableByRole: [:]],
                    [action: 'toTesting', roles: WORKFLOW_ROLES, writableByRole: [:]],
                    [action: 'acceptTest', roles: WORKFLOW_ROLES, writableByRole: [:]],
            ]],
            [state: 'testingNotAccepted', actions: [
                    [action: 'register', roles: WORKFLOW_ROLES, writableByRole: [:]],
                    [action: 'solutionToProgress', roles: WORKFLOW_ROLES, writableByRole: [:]],
                    [action: 'toSolved', roles: WORKFLOW_ROLES, writableByRole: [:]],
                    [action: 'toTesting', roles: WORKFLOW_ROLES, writableByRole: [:]],
                    [action: 'doNotAcceptTest', roles: WORKFLOW_ROLES, writableByRole: [:]],
            ]],
            // ----- service delivery branch -----
            [state: 'serviceDelivered', actions: [
                    [action: 'register', roles: WORKFLOW_ROLES, writableByRole: [:]],
                    [action: 'proposalToProgress', roles: WORKFLOW_ROLES, writableByRole: [:]],
                    [action: 'finishProposal', roles: WORKFLOW_ROLES, writableByRole: [:]],
                    [action: 'deliverService', roles: WORKFLOW_ROLES, writableByRole: [:]],
            ]],
            [state: 'serviceDelivered', actions: [
                    [action: 'register', roles: WORKFLOW_ROLES, writableByRole: [:]],
                    [action: 'solutionToProgress', roles: WORKFLOW_ROLES, writableByRole: [:]],
                    [action: 'toSolved', roles: WORKFLOW_ROLES, writableByRole: [:]],
                    [action: 'toTesting', roles: WORKFLOW_ROLES, writableByRole: [:]],
                    [action: 'acceptTest', roles: WORKFLOW_ROLES, writableByRole: [:]],
                    [action: 'deliverService', roles: WORKFLOW_ROLES, writableByRole: [:]],
            ]],
            [state: 'serviceAccepted', actions: [
                    [action: 'register', roles: WORKFLOW_ROLES, writableByRole: [:]],
                    [action: 'proposalToProgress', roles: WORKFLOW_ROLES, writableByRole: [:]],
                    [action: 'finishProposal', roles: WORKFLOW_ROLES, writableByRole: [:]],
                    [action: 'deliverService', roles: WORKFLOW_ROLES, writableByRole: [:]],
                    [action: 'acceptService', roles: WORKFLOW_ROLES, writableByRole: [:]],
            ]],
            [state: 'serviceNotAccepted', actions: [
                    [action: 'register', roles: WORKFLOW_ROLES, writableByRole: [:]],
                    [action: 'proposalToProgress', roles: WORKFLOW_ROLES, writableByRole: [:]],
                    [action: 'finishProposal', roles: WORKFLOW_ROLES, writableByRole: [:]],
                    [action: 'deliverService', roles: WORKFLOW_ROLES, writableByRole: [:]],
                    [action: 'doNotAcceptService', roles: WORKFLOW_ROLES, writableByRole: [:]],
            ]],
            // ----- cancel / freeze sub-processes -----
            [state: 'cancelRequested', actions: [
                    [action: 'register', roles: WORKFLOW_ROLES, writableByRole: [:]],
                    [action: 'requestCancel', roles: WORKFLOW_ROLES, writableByRole: [:]],
            ]],
            [state: 'canceled', actions: [
                    [action: 'register', roles: WORKFLOW_ROLES, writableByRole: [:]],
                    [action: 'requestCancel', roles: WORKFLOW_ROLES, writableByRole: [:]],
                    [action: 'acceptCancel', roles: WORKFLOW_ROLES, writableByRole: [:]],
            ]],
            [state: 'freezeRequested', actions: [
                    [action: 'register', roles: WORKFLOW_ROLES, writableByRole: [:]],
                    [action: 'requestFreeze', roles: WORKFLOW_ROLES, writableByRole: [:]],
            ]],
            [state: 'frozen', actions: [
                    [action: 'register', roles: WORKFLOW_ROLES, writableByRole: [:]],
                    [action: 'requestFreeze', roles: WORKFLOW_ROLES, writableByRole: [:]],
                    [action: 'acceptFreeze', roles: WORKFLOW_ROLES, writableByRole: [:]],
            ]],
            [state: 'freezeRejected', actions: [
                    [action: 'register', roles: WORKFLOW_ROLES, writableByRole: [:]],
                    [action: 'requestFreeze', roles: WORKFLOW_ROLES, writableByRole: [:]],
                    [action: 'rejectFreeze', roles: WORKFLOW_ROLES, writableByRole: [:]],
            ]],
            [state: 'unfreezeRequested', actions: [
                    [action: 'register', roles: WORKFLOW_ROLES, writableByRole: [:]],
                    [action: 'requestFreeze', roles: WORKFLOW_ROLES, writableByRole: [:]],
                    [action: 'acceptFreeze', roles: WORKFLOW_ROLES, writableByRole: [:]],
                    [action: 'requestUnfreeze', roles: WORKFLOW_ROLES, writableByRole: [:]],
            ]],
    ])

    private static final Logger LOG = LoggerFactory.getLogger(SlaSupportSlaAppConstructionTest)

    @BeforeAll
    static void snapshotLoad() {
        PROJECT_ENTITY_BASE_TEST.init()
        TestContext.withUserAndApp(TestContext.getRandomUserInRole(ROLE_ESB_SLA), APP_GKO, () -> {
            File snapshotRoot = PROJECT_ENTITY_BASE_TEST.getSnapshotRoot(ProjectConfigurationConstructionSuiteTest)
            File sqlFile = new File(snapshotRoot, 'projectConfigurationConstructionSuiteDump.sql')
            TestSnapshot.reloadTables(sqlFile)

            TestHttp.post('/cache/release', null, [:])
        })
    }

    @AfterAll
    static void snapshotSave() {
        if (!PROJECT_ENTITY_BASE_TEST.allTestRun()) {
            return
        }
        TestContext.withUserAndApp(TestContext.getRandomUserInRole(ROLE_ESB_SLA), APP_GKO, () -> {
            File snapshotRoot = PROJECT_ENTITY_BASE_TEST.getSnapshotRoot(SlaSupportSlaAppConstructionTest)
            TestSnapshot.exportSql(new File(snapshotRoot, 'slaSupportSlaAppConstructionDump.sql'))
            TestSnapshot.exportJson(new File(snapshotRoot, 'slaSupportSlaAppConstructionDump.json'))
        })
    }

    @Test
    void generateEntities() {
        Map<String, Object> refData = loadRefData()
        AtomicInteger entityCounter = new AtomicInteger(0)

        ENTITY_WORKFLOW_STATES.each { wfEntry ->
            Map<String, Object> wfEntryMap = wfEntry as Map<String, Object>
            String targetState = wfEntryMap.state as String
            List<Map<String, Object>> actionSteps = wfEntryMap.actions as List<Map<String, Object>>

            int currentCount = entityCounter.incrementAndGet()

            List<String> usersInRole = PROJECT_ENTITY_BASE_TEST.entityRolesUsers(null, WORKFLOW_ROLES)
            String user = TestContext.randomUser(usersInRole)

            Map<String, Object> body = entityBody(refData, currentCount)

            Map createdEntity = TestContext.withUserAndApp(user, APP_GKO, () -> {
                Response entity = TestHttp.createEntity(ENTITY_URL, body)
                String entityId = TestHttp.id(entity)
                TestHttp.getEntityMap("${ENTITY_URL}${entityId}")
            })

            applyWorkflowActions(createdEntity, actionSteps)

            LOG.info("Created SlaSupport #{} in state '{}'.", currentCount, targetState)
        }
    }

    private static Map<String, Object> entityBody(Map<String, Object> refData, int currentCount) {
        String customerPriorityCode = refData.customerPriorityCode as String
        if (!customerPriorityCode) {
            throw new IllegalStateException(
                    "Cannot create slaSupport: no project-priority available in the snapshot (customerPriority is required)")
        }

        String limitCode = refData.limitCode as String
        if (!limitCode) {
            throw new IllegalStateException(
                    "Cannot create slaSupport: no limit available in the snapshot for project ${refData.parentItem} " +
                            "(limit is required by the deliverService workflow action)")
        }

        LocalDate nowDate = LocalDate.now()
        LocalDateTime nowDateTime = LocalDateTime.now()

        Map<String, Object> body = new LinkedHashMap<String, Object>()
        putIfNotNull(body, 'parentItem', refData.parentItem)
        body.put('name', "SLA Support ${currentCount} - ${System.nanoTime()}")
        body.put('customerPriority', customerPriorityCode)
        putIfNotNull(body, 'domainExpert', refData.domainExpertCode)
        putIfNotNull(body, 'solver', refData.solverCode)
        putIfNotNull(body, 'supervisor', refData.supervisorCode)
        putIfNotNull(body, 'environment', refData.environmentCode)
        putIfNotNull(body, 'investmentAction', refData.investmentActionCode)
        body.put('limit', limitCode)
        putIfNotNull(body, 'lob', refData.lobCode)
        putIfNotNull(body, 'serviceType', refData.serviceTypeCode)
        putIfNotNull(body, 'subRequesterCompany', refData.subRequesterCompanyCode)
        putIfNotNull(body, 'submitterCompany', refData.submitterCompanyCode)
        // analyst/approver/tester/category/taskType/waitingFor are not allowed by createJson/slaSupportRepository.json

        body.put('acceptationProtocolSigned', nowDate)
        body.put('billingData', billingData(nowDate))
        body.put('billingDate', nowDate)
        body.put('build', 'build-1')
        body.put('buildNumberForDelivery', '1.0.0')
        body.put('customerInternalSlaId', 'CUST-SLA-INT-001')
        body.put('customerSlaId', 'CUST-SLA-001')
        body.put('dueDate', nowDate.plusDays(30))
        body.put('nextStepDate', nowDateTime)
        body.put('priceExcludingVat', 800.0)
        body.put('priceIncludingVat', 1000.0)
        // progress is not allowed by createJson/slaSupportRepository.json
        body.put('proposalPlannedAcceptationDate', nowDateTime)
        body.put('proposalPlannedDate', nowDateTime)
        body.put('ranking', currentCount)
        // duration values are serialized as ISO-8601 strings
        body.put('resolutionTime', 'PT24H')
        body.put('revisedName', 'Revised Name')
        body.put('servicePlannedDate', nowDateTime)
        body.put('solutionDuration', 'PT48H')
        // solverFinderWords is not allowed by createJson/slaSupportRepository.json
        body.put('startDate', nowDate)
        body.put('timeDemand', 'PT10H')

        String dmsId = TestContext.withUserAndApp(
                TestContext.getRandomUserInRole(ROLE_ESB_SLA), APP_GKO,
                () -> { return TestHttp.postDms('snapshot/InitDump/emptyDump.json') })

        List<Map<String, String>> noteAttachments = []
        List<Map<String, String>> revisedDescriptionAttachments = []
        if (dmsId && refData.projectDocTypeCode) {
            Map<String, String> attachment = [docType: refData.projectDocTypeCode as String, dmsId: dmsId]
            noteAttachments.add(attachment)
            revisedDescriptionAttachments.add(attachment)
        }
        body.put('descriptionNote', [attachments: [], text: [content: [[type: 'text', value: 'Description note for construction test']]]])
        body.put('commentNote', [attachments: noteAttachments])
        body.put('revisedDescriptionNote', [attachments: revisedDescriptionAttachments])

        // Nested refs are optional; only send the ones that were resolved, because
        // explicit nulls are rejected by the create JSON schema.
        Map<String, Object> controllingItem = new LinkedHashMap<String, Object>()
        putIfNotNull(controllingItem, 'category', refData.controllingCategoryCode)
        putIfNotNull(controllingItem, 'project', refData.controllingProjectCode)
        putIfNotNull(controllingItem, 'projectTag', refData.projectTagCode)
        if (!controllingItem.isEmpty()) {
            controllingItem.put('weight', 1)
            body.put('controllingItems', [controllingItem])
        }
        if (refData.limitCode != null) {
            body.put('limitItems', [[
                                           limit           : refData.limitCode,
                                           proposalAccepted: nowDateTime,
                                           timeDemand      : 'PT10H',
                                   ] as Map<String, Object>])
        }
        if (refData.projectTagCode != null) {
            body.put('freeTags', [refData.projectTagCode])
        }

        return body
    }

    private static void putIfNotNull(Map<String, Object> target, String key, Object value) {
        if (value != null) {
            target.put(key, value)
        }
    }

    private static Map<String, Object> loadRefData() {
        List<Map<String, Object>> parentProjects = fetchEntities(PROJECT_URL, 'limit(1000)')
        Map<String, Object> parentProject = findCustomerProject(parentProjects)
        String parentItemCode = parentProject?.code as String
        // customerPriority is required and projectPriority has checkConstraintDiff,
        // so pick a priority that belongs to the same project as the slaSupport.
        String customerPriorityCode = firstOrNull(
                fetchCodes(PROJECT_PRIORITY_URL, "project=${parentItemCode}"))
        List<Map<String, Object>> projectMembers = fetchEntities(PROJECT_MEMBER_URL, "project=${parentItemCode}")

        String projectScope = parentItemCode ? "project=${parentItemCode}&limit(1)" : 'limit(1)'

        Map<String, String> codes = fetchFirstCodes([
                controllingCategory : CONTROLLING_CATEGORY_URL,
                controllingProject  : CONTROLLING_PROJECT_URL,
                // freeTags and controllingItems.projectTag both reference the
                // projectTag entity (the former pm/free-tag entity was renamed).
                projectTag          : PROJECT_TAG_URL,
                investmentAction    : INVESTMENT_ACTION_URL,
                projectDocType      : PROJECT_DOC_TYPE_URL,
                // category/taskType/waitingFor are not in createJson schema
                subRequesterCompany : COMPANY_URL,
                submitterCompany    : COMPANY_URL,
        ])
        // environment, lob, serviceType have a checkProjectMatch predicate (see SlaItemInterface
        // and TaskItemInterface): the ref entity's 'project' must match the slaSupport's project.
        codes.putAll(fetchFirstCodes([
                environment         : PROJECT_ENVIRONMENT_URL,
                lob                 : PROJECT_LOB_URL,
                serviceType         : SERVICE_TYPE_URL,
        ], projectScope))

        List<String> testUsers = PROJECT_ENTITY_BASE_TEST.testUsers()
        String fallbackUser = firstOrNull(testUsers)

        // supervisor references slaUserInfo (not a project member): use the predefined
        // SLA user customer1.
        String supervisorCode = SUPERVISOR_USER_CODE

        // analyst/approver/domainExpert/solver/tester reference gkoUserInfo: select a
        // project member by the matching projectMember role flag. The supervisor member is
        // a SlaAppUserInfo and must never be picked for these internal-user properties.
        // domainExpert is copied to the created task's approver (SlaRequestTaskIntegration),
        // and task.approver must be a project approver (checkMemberRoleApprover), so use the
        // approver member.
        // NOTE: analyst/approver/tester/category/taskType/waitingFor are not in createJson schema, so only domainExpert is kept.

        // deliverService declares required(['limit']). Limits are project configuration and
        // an SLA user cannot create them, so the limit must come from the parent project
        // (created by LimitConstructionTest when missing) instead of being created here.
        String limitCode = parentItemCode == null ? null :
                firstOrNull(fetchCodes(LIMIT_URL, "eq(project,${parentItemCode})"))

        return new HashMap<String, Object>([
                parentItem             : parentItemCode,
                customerPriorityCode   : customerPriorityCode,
                domainExpertCode       : randomMemberCodeWithRole(projectMembers, 'approver', testUsers) ?: fallbackUser,
                solverCode             : randomMemberCodeWithRole(projectMembers, 'solver', testUsers) ?: fallbackUser,
                supervisorCode         : supervisorCode,
                controllingCategoryCode: codes['controllingCategory'],
                controllingProjectCode : codes['controllingProject'],
                projectTagCode         : codes['projectTag'],
                environmentCode        : codes['environment'],
                investmentActionCode   : codes['investmentAction'],
                limitCode              : limitCode,
                lobCode                : codes['lob'],
                projectDocTypeCode     : codes['projectDocType'],
                serviceTypeCode        : codes['serviceType'],
                subRequesterCompanyCode: codes['subRequesterCompany'],
                submitterCompanyCode   : codes['submitterCompany'],
        ])
    }

    private static Map<String, Object> findCustomerProject(List<Map<String, Object>> projects) {
        List<Map<String, Object>> members = fetchEntities(PROJECT_MEMBER_URL, 'limit(1000)')
        Set<String> customerProjects = new LinkedHashSet<String>()
        for (Map<String, Object> member : members) {
            if (member == null || member.get('disabled') == Boolean.TRUE) {
                continue
            }
            if (CUSTOMER1 != refCode(member.get('user'))) {
                continue
            }
            String projectCode = refCode(member.get('project'))
            if (projectCode != null) {
                customerProjects.add(projectCode)
            }
        }
        Map<String, Object> project = projects.find { Map<String, Object> candidate ->
            customerProjects.contains(candidate.get('code') as String)
        }
        if (project == null) {
            throw new IllegalStateException("Cannot find a project where ${CUSTOMER1} is a project member")
        }
        return project
    }

    private static String refCode(Object value) {
        if (value instanceof Map) {
            return ((Map) value).get('code') as String
        }
        return value as String
    }

    private static String firstOrNull(List<String> codes) {
        return codes ? codes.first() : null
    }

    private static Map<String, String> fetchFirstCodes(Map<String, String> urlByKey, String rql = 'limit(1)') {
        Map<String, String> result = [:]
        urlByKey.keySet().each { String key ->
            result.put(key, firstOrNull(fetchCodes(urlByKey.get(key), rql)))
        }
        return result
    }

    private static List<Map<String, Object>> billingData(LocalDate nowDate) {
        return [[
                        date               : nowDate,
                        installmentPercent : 50,
                        priceIncludingVat  : 1000.0,
                ] as Map<String, Object>]
    }

    /**
     * Builds the workflow update payload for an action executed in the given source state.
     * Actions declaring transitionProperties in the metadata make those note properties
     * required on the action context model; the note must carry non-empty text because
     * an empty note object is stripped as an empty value before validation.
     */
    private static Map<String, Object> transitionBody(String sourceState, String actionName) {
        Map<String, Object> body = new LinkedHashMap<String, Object>()
        List<String> properties = ACTION_TRANSITION_PROPERTIES.get("${sourceState}:${actionName}".toString())
        if (properties == null) {
            properties = ACTION_TRANSITION_PROPERTIES.get("GLOBAL:${actionName}".toString())
        }
        if (properties != null) {
            properties.each { String property ->
                body.put(property, [
                        text: [
                                content: [[type: 'text', value: "Construction test ${actionName} note"]],
                        ],
                ] as Map<String, Object>)
            }
        }
        Map<String, Object> required = ACTION_REQUIRED_PROPERTIES.get("${sourceState}:${actionName}".toString())
        if (required == null) {
            required = ACTION_REQUIRED_PROPERTIES.get("GLOBAL:${actionName}".toString())
        }
        if (required != null) {
            body.putAll(required)
        }
        return body
    }

    private static String entityStateCode(Map<String, Object> entityMap) {
        Map<String, Object> workflow = entityMap.get('workflow') as Map<String, Object>
        Map<String, Object> state = workflow?.get('state') as Map<String, Object>
        return state?.get('code') as String
    }

    private static void applyWorkflowActions(Map createdEntity, List<Map<String, Object>> actionSteps) {
        actionSteps.each { Map<String, Object> stepMap ->
            String actionName = stepMap.action as String
            List<String> stepRoles = stepMap.roles as List<String>
            Map<String, List<String>> writableByRole = stepMap.writableByRole as Map<String, List<String>>

            String execRole = stepRoles[ThreadLocalRandom.current().nextInt(stepRoles.size())]
            List<String> usersInRole = PROJECT_ENTITY_BASE_TEST.entityRolesUsers(createdEntity, [execRole])
            String actionUser = TestContext.randomUser(usersInRole)

            String entityUrl = "${ENTITY_URL}${createdEntity.code}"
            String sourceState = TestContext.withUserAndApp(actionUser, APP_GKO, () -> {
                return entityStateCode(TestHttp.getEntityMap(entityUrl) as Map<String, Object>)
            })

            if (sourceState in CUSTOMER_STATES) {
                TestContext.withUserAndApp(CUSTOMER1, APP_SLA, () -> {
                    applyWorkflowAction(entityUrl, actionName, execRole, writableByRole)
                })
            } else {
                TestContext.withUserAndApp(actionUser, APP_GKO, () -> {
                    applyWorkflowAction(entityUrl, actionName, execRole, writableByRole)
                })
            }
        }
    }

    private static void applyWorkflowAction(String entityUrl, String actionName,
                                            String execRole, Map<String, List<String>> writableByRole) {
        int maxAttempts = 5
        for (int attempt = 1; attempt <= maxAttempts; attempt++) {
            Map<String, Object> entityMap = TestHttp.getEntityMap(entityUrl) as Map<String, Object>
            Map<String, Object> body = transitionBody(entityStateCode(entityMap), actionName)
            Map<String, Object> revision = entityMap.get('_revision') as Map<String, Object>
            if (revision != null) {
                body.put('_revision', [revisionId: revision.get('revisionId')] as Map<String, Object>)
            }
            Response response = TestHttp.updateWorkflowEntity(entityUrl, actionName, body, [201, 409])
            if (response.getStatusCode() != 201) {
                if (attempt == maxAttempts) {
                    assert false : "Action ${actionName} failed with status ${response.getStatusCode()} after ${maxAttempts} attempts: ${response.asString()}"
                }
                Thread.sleep(50L * attempt)
                continue
            }
            break
        }

        List<String> newProps = writableByRole?.get(execRole) ?: []
        if (newProps) {
            Map<String, Object> updateBody = [:]
            if (newProps.contains('progress')) {
                updateBody.progress = 0.5
            }
            if (updateBody) {
                TestHttp.updateEntity(entityUrl, updateBody)
            }
        }
    }

    private static List<String> fetchCodes(String url, String rql = '') {
        return TestContext.withUserAndApp(TestContext.getRandomUserInRole(ROLE_SS_PMO), APP_GKO, () -> {
            List<Map<String, Object>> response = TestHttp.getRql(url, rql)
            response.collect { Map<String, Object> entry -> entry.code as String }
        })
    }

    private static List<Map<String, Object>> fetchEntities(String url, String rql = '') {
        return TestContext.withUserAndApp(TestContext.getRandomUserInRole(ROLE_SS_PMO), APP_GKO, () -> {
            return TestHttp.getRql(url, rql)
        })
    }

    /**
     * Selects the user code of a random project member that has the given role flag set
     * to true. The user code must be one of the configured GKO test users (project member
     * users can also be SlaAppUserInfo codes, which are not valid for gkoUserInfo refs).
     */
    private static String randomMemberCodeWithRole(List<Map<String, Object>> projectMembers,
                                                   String roleField,
                                                   List<String> validUserCodes) {
        if (projectMembers == null || projectMembers.isEmpty()) {
            return validUserCodes ? validUserCodes.first() : null
        }
        List<String> roleUserCodes = []
        for (Map<String, Object> member : projectMembers) {
            if (member == null || member.get(roleField) != Boolean.TRUE) {
                continue
            }
            Object userObj = member.user
            if (!(userObj instanceof Map)) {
                continue
            }
            Map<String, Object> user = userObj as Map<String, Object>
            String code = user.code as String
            if (code == null || (validUserCodes && !validUserCodes.contains(code))) {
                continue
            }
            roleUserCodes.add(code)
        }
        if (!roleUserCodes.isEmpty()) {
            return roleUserCodes[ThreadLocalRandom.current().nextInt(roleUserCodes.size())]
        }
        return validUserCodes ? validUserCodes.first() : null
    }

}

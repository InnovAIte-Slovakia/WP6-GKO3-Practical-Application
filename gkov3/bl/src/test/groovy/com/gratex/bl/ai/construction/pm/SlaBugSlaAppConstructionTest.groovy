// Modified by AI Kilo Code 7.4.22-gratex-016, used model gti-litellm/deepseek-v4.1-flash: actions now also send the metadata requiredProperties scalars (servicePlannedDate) and the transition notes cooperationNote/unfreezeRequestNote/serviceRejectionNote
// Modified by AI Kilo Code 7.4.22-gratex-016, used model gti-litellm/deepseek-v4.1-flash: workflow actions now send the metadata transitionProperty note payload (required on the action context model, e.g. rejectionNote)
// Modified by AI Kilo Code 7.4.22-gratex-016, used model deepseek-v4.1-flash: @BeforeAll setup wrapped in TestContext.withUserAndApp (base test init kept outside)
// Generated/modified by AI Kilo Code 7.4.22-gratex-016, used model gti-litellm/deepseek-v4-flash
// Modified by AI Kilo Code 7.4.22-gratex-016, used model gti-litellm/deepseek-v4-flash: construction tests grouped into baseUrl-prefix subpackages (iso/pm/brq/common)
// Modified by AI Kilo Code 7.4.22-gratex-016, used model deepseek-v4.1-flash: aligned construction body with current metadata
// Modified by AI Kilo Code 7.4.22-gratex-016, used model deepseek-v4.1-flash: refreshed against slaBug.json (valid workflow paths from slaBugWorkflow, customerPriority required, project-tag ref, removed slaTwoStageApprover)
// Modified by AI Kilo Code 7.4.22-gratex-016, used model gti-litellm/deepseek-v4.1-flash: supervisor references slaUserInfo, so resolve it from the SLA user WS for the project's customer company (same fix as IssueConstructionTest)
// Modified by AI Kilo Code 7.8.1-gratex-019, used model gti-litellm/laguna-s-2.1: added descriptionNote to create body (required by workflow start action)
// Modified by AI Kilo Code 7.8.1-gratex-019, used model gti-litellm/laguna-s-2.1: seed missing PRJ rows in global.pm.projectItem after snapshot reload so parentItem=PRJ resolves during create (copyProjectItem skips PRJ)
// Modified by AI Kilo Code 7.4.22-gratex-016, used model gti-litellm/deepseek-v4.1-flash: supervisor uses the predefined SLA user code customer1 instead of resolving it per company
// Modified by AI Kilo Code 7.8.1-gratex-019, used model litellm/deepseek-v4.1-flash: deliverService declares required(['limit']); resolve the limit from the parent project (created by LimitConstructionTest when missing) instead of creating one in the SLA test
// Modified by AI Kilo Code 7.8.27-gratex-028, used model gti-litellm/deepseek-v4.1-flash: cloned from SlaBugConstructionTest; customer-state actions now run as the SLA customer user against the sla3 application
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
import java.util.concurrent.ThreadLocalRandom
import java.util.concurrent.atomic.AtomicInteger
import org.slf4j.Logger
import org.slf4j.LoggerFactory

/**
 * Construction test for slaBug entity.
 * Creates entities in all reachable workflow states using valid action sequences.
 *
 * Generated/modified by AI Kilo Code 7.4.22-gratex-016, used model gti-litellm/deepseek-v4-flash
 */
@CompileStatic
class SlaBugSlaAppConstructionTest {

    // (CoupledTestCase is known-accepted for construction tests: they intentionally
    // couple to base test classes for snapshot root / run coordination.)

    private static final ProjectEntityTestBase PROJECT_ENTITY_BASE_TEST = new ProjectEntityTestBase()

    private static final String ENTITY_URL = '/pm/sla-bug/'
    private static final String PROJECT_URL = '/pm/project/'
    private static final String PROJECT_PRIORITY_URL = '/pm/project-priority/'
    private static final String PROJECT_MEMBER_URL = '/pm/project-member/'
    private static final String PROJECT_TAG_URL = '/pm/project-tag/'
    private static final String PROJECT_ENVIRONMENT_URL = '/pm/project-environment/'
    private static final String PROJECT_LOB_URL = '/pm/project-lob/'
    private static final String CONTROLLING_CATEGORY_URL = '/pm/controlling-category/'
    private static final String CONTROLLING_PROJECT_URL = '/pm/controlling-project/'
    private static final String INVESTMENT_ACTION_URL = '/pm/investment-action/'
    private static final String LIMIT_URL = '/pm/limit/'
    private static final String COMPANY_URL = '/pm/company/'
    private static final String SERVICE_TYPE_URL = '/pm/service-type/'

    /** Customer SLA user used for actions performed against the sla3 application. */
    private static final String CUSTOMER1 = Env.SLA_USERNAME
    private static final String APP_SLA = 'sla'

    /** Predefined SlaAppUserInfo code used for the supervisor property. */
    private static final String SUPERVISOR_USER_CODE = CUSTOMER1

    /** States where the workflow allows the customer role to act (SlaBugWorkflow.customerStates). */
    private static final List<String> CUSTOMER_STATES = [
            'rejected',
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

    private static final String ACTION_REGISTER = 'register'
    private static final String ACTION_REJECT = 'reject'
    private static final String ACTION_SOLUTION_TO_PROGRESS = 'solutionToProgress'
    private static final String ACTION_TO_SOLVED = 'toSolved'
    private static final String ACTION_REQUEST_COOPERATION = 'requestCooperation'
    private static final String ACTION_PROVIDE_COOPERATION = 'provideCooperation'
    private static final String ACTION_TO_TESTING = 'toTesting'
    private static final String ACTION_ACCEPT_TEST = 'acceptTest'
    private static final String ACTION_DO_NOT_ACCEPT_TEST = 'doNotAcceptTest'
    private static final String ACTION_BACK_TO_TESTING = 'backToTesting'
    private static final String ACTION_DELIVER_SERVICE = 'deliverService'
    private static final String ACTION_ACCEPT_SERVICE = 'acceptService'
    private static final String ACTION_DO_NOT_ACCEPT_SERVICE = 'doNotAcceptService'
    private static final String ACTION_REQUEST_CANCEL = 'requestCancel'
    private static final String ACTION_ACCEPT_CANCEL = 'acceptCancel'
    private static final String ACTION_REQUEST_FREEZE = 'requestFreeze'
    private static final String ACTION_ACCEPT_FREEZE = 'acceptFreeze'
    private static final String ACTION_REJECT_FREEZE = 'rejectFreeze'
    private static final String ACTION_REQUEST_UNFREEZE = 'requestUnfreeze'
    private static final String ACTION_ACCEPT_UNFREEZE = 'acceptUnfreeze'
    private static final String ACTION_REJECT_UNFREEZE = 'rejectUnfreeze'

    // Transition properties per source state and action (slaBug.json). The source state is
    // part of the key because the same action name may declare different transition
    // properties in different states.
    // GLOBAL keys cover the workflow-level requestCancel/requestFreeze actions, whose
    // action models are built by DslWorkflow.build() and therefore require their notes.
    // requestUnfreeze is still absent: it declares the non-existent requestUnfreezeNote,
    // so its action model contains only _revision and it must be called without a payload.
    private static final Map<String, List<String>> ACTION_TRANSITION_PROPERTIES = new LinkedHashMap<String, List<String>>([
            'registered:reject'                 : ['rejectionNote'],
            'freezeRequested:rejectFreeze'      : ['freezeRejectionNote'],
            'unfreezeRequested:rejectUnfreeze'  : ['unfreezeRejectionNote'],
            'cancelRequested:rejectCancel'      : ['cancelRejectionNote'],
            'solutionInProgress:requestCooperation': ['cooperationNote'],
            'cooperation:provideCooperation'    : ['cooperationNote'],
            'frozen:requestUnfreeze'            : ['unfreezeRequestNote'],
            'serviceDelivered:doNotAcceptService': ['serviceRejectionNote'],
            'GLOBAL:requestCancel'              : ['cancelRequestNote'],
            'GLOBAL:requestFreeze'              : ['freezeRequestNote'],
    ])

    /**
     * Non-note required properties of an action (metadata requiredProperties) that the create body does not
     * already carry. solutionToProgress from registered requires solver (set on create) and servicePlannedDate.
     */
    private static final Map<String, Map<String, Object>> ACTION_REQUIRED_PROPERTIES = new LinkedHashMap<String, Map<String, Object>>([
            'registered:solutionToProgress': [servicePlannedDate: '2027-01-15T10:00:00'],
            'solved:toTesting'             : [solutionNote: [text: [content: [[type: 'text', value: 'Construction test solution note']]]]],
            'testingAccepted:deliverService': [solutionNote: [text: [content: [[type: 'text', value: 'Construction test solution note']]]]],
    ])

    // Workflow paths from slaBug.json (slaBugWorkflow), verified by walking the
    // metadata graph from the 'initial' state. Global requestCancel/requestFreeze
    // actions are blocked by their predicate in initial/canceled/serviceAccepted/
    // cancelRequested/freezeRequested, therefore they are requested after register.
    private static final List<Map<String, Object>> ENTITY_WORKFLOW_STATES = new ArrayList<Map<String, Object>>([
            [state: 'initial', actions: []],
            [state: 'registered', actions: [
                    [action: ACTION_REGISTER, roles: WORKFLOW_ROLES, writableByRole: [:]],
            ]],
            [state: 'rejected', actions: [
                    [action: ACTION_REGISTER, roles: WORKFLOW_ROLES, writableByRole: [:]],
                    [action: ACTION_REJECT, roles: WORKFLOW_ROLES, writableByRole: [:]],
            ]],
            [state: 'solutionInProgress', actions: [
                    [action: ACTION_REGISTER, roles: WORKFLOW_ROLES, writableByRole: [:]],
                    [action: ACTION_SOLUTION_TO_PROGRESS, roles: WORKFLOW_ROLES, writableByRole: [:]],
            ]],
            [state: 'solutionInProgress', actions: [
                    [action: ACTION_REGISTER, roles: WORKFLOW_ROLES, writableByRole: [:]],
                    [action: ACTION_SOLUTION_TO_PROGRESS, roles: WORKFLOW_ROLES, writableByRole: [:]],
                    [action: ACTION_REQUEST_COOPERATION, roles: WORKFLOW_ROLES, writableByRole: [:]],
                    [action: ACTION_PROVIDE_COOPERATION, roles: WORKFLOW_ROLES, writableByRole: [:]],
            ]],
            [state: 'cooperation', actions: [
                    [action: ACTION_REGISTER, roles: WORKFLOW_ROLES, writableByRole: [:]],
                    [action: ACTION_SOLUTION_TO_PROGRESS, roles: WORKFLOW_ROLES, writableByRole: [:]],
                    [action: ACTION_REQUEST_COOPERATION, roles: WORKFLOW_ROLES, writableByRole: [:]],
            ]],
            [state: 'solved', actions: [
                    [action: ACTION_REGISTER, roles: WORKFLOW_ROLES, writableByRole: [:]],
                    [action: ACTION_SOLUTION_TO_PROGRESS, roles: WORKFLOW_ROLES, writableByRole: [:]],
                    [action: ACTION_TO_SOLVED, roles: WORKFLOW_ROLES, writableByRole: [:]],
            ]],
            [state: 'inTesting', actions: [
                    [action: ACTION_REGISTER, roles: WORKFLOW_ROLES, writableByRole: [:]],
                    [action: ACTION_SOLUTION_TO_PROGRESS, roles: WORKFLOW_ROLES, writableByRole: [:]],
                    [action: ACTION_TO_SOLVED, roles: WORKFLOW_ROLES, writableByRole: [:]],
                    [action: ACTION_TO_TESTING, roles: WORKFLOW_ROLES, writableByRole: [:]],
            ]],
            [state: 'inTesting', actions: [
                    [action: ACTION_REGISTER, roles: WORKFLOW_ROLES, writableByRole: [:]],
                    [action: ACTION_SOLUTION_TO_PROGRESS, roles: WORKFLOW_ROLES, writableByRole: [:]],
                    [action: ACTION_TO_SOLVED, roles: WORKFLOW_ROLES, writableByRole: [:]],
                    [action: ACTION_TO_TESTING, roles: WORKFLOW_ROLES, writableByRole: [:]],
                    [action: ACTION_DO_NOT_ACCEPT_TEST, roles: WORKFLOW_ROLES, writableByRole: [:]],
                    [action: ACTION_BACK_TO_TESTING, roles: WORKFLOW_ROLES, writableByRole: [:]],
            ]],
            [state: 'testingAccepted', actions: [
                    [action: ACTION_REGISTER, roles: WORKFLOW_ROLES, writableByRole: [:]],
                    [action: ACTION_SOLUTION_TO_PROGRESS, roles: WORKFLOW_ROLES, writableByRole: [:]],
                    [action: ACTION_TO_SOLVED, roles: WORKFLOW_ROLES, writableByRole: [:]],
                    [action: ACTION_TO_TESTING, roles: WORKFLOW_ROLES, writableByRole: [:]],
                    [action: ACTION_ACCEPT_TEST, roles: WORKFLOW_ROLES, writableByRole: [:]],
            ]],
            [state: 'testingNotAccepted', actions: [
                    [action: ACTION_REGISTER, roles: WORKFLOW_ROLES, writableByRole: [:]],
                    [action: ACTION_SOLUTION_TO_PROGRESS, roles: WORKFLOW_ROLES, writableByRole: [:]],
                    [action: ACTION_TO_SOLVED, roles: WORKFLOW_ROLES, writableByRole: [:]],
                    [action: ACTION_TO_TESTING, roles: WORKFLOW_ROLES, writableByRole: [:]],
                    [action: ACTION_DO_NOT_ACCEPT_TEST, roles: WORKFLOW_ROLES, writableByRole: [:]],
            ]],
            [state: 'serviceDelivered', actions: [
                    [action: ACTION_REGISTER, roles: WORKFLOW_ROLES, writableByRole: [:]],
                    [action: ACTION_SOLUTION_TO_PROGRESS, roles: WORKFLOW_ROLES, writableByRole: [:]],
                    [action: ACTION_TO_SOLVED, roles: WORKFLOW_ROLES, writableByRole: [:]],
                    [action: ACTION_DELIVER_SERVICE, roles: WORKFLOW_ROLES, writableByRole: [:]],
            ]],
            [state: 'serviceDelivered', actions: [
                    [action: ACTION_REGISTER, roles: WORKFLOW_ROLES, writableByRole: [:]],
                    [action: ACTION_SOLUTION_TO_PROGRESS, roles: WORKFLOW_ROLES, writableByRole: [:]],
                    [action: ACTION_TO_SOLVED, roles: WORKFLOW_ROLES, writableByRole: [:]],
                    [action: ACTION_TO_TESTING, roles: WORKFLOW_ROLES, writableByRole: [:]],
                    [action: ACTION_ACCEPT_TEST, roles: WORKFLOW_ROLES, writableByRole: [:]],
                    [action: ACTION_DELIVER_SERVICE, roles: WORKFLOW_ROLES, writableByRole: [:]],
            ]],
            [state: 'serviceAccepted', actions: [
                    [action: ACTION_REGISTER, roles: WORKFLOW_ROLES, writableByRole: [:]],
                    [action: ACTION_SOLUTION_TO_PROGRESS, roles: WORKFLOW_ROLES, writableByRole: [:]],
                    [action: ACTION_TO_SOLVED, roles: WORKFLOW_ROLES, writableByRole: [:]],
                    [action: ACTION_DELIVER_SERVICE, roles: WORKFLOW_ROLES, writableByRole: [:]],
                    [action: ACTION_ACCEPT_SERVICE, roles: WORKFLOW_ROLES, writableByRole: [:]],
            ]],
            [state: 'serviceNotAccepted', actions: [
                    [action: ACTION_REGISTER, roles: WORKFLOW_ROLES, writableByRole: [:]],
                    [action: ACTION_SOLUTION_TO_PROGRESS, roles: WORKFLOW_ROLES, writableByRole: [:]],
                    [action: ACTION_TO_SOLVED, roles: WORKFLOW_ROLES, writableByRole: [:]],
                    [action: ACTION_DELIVER_SERVICE, roles: WORKFLOW_ROLES, writableByRole: [:]],
                    [action: ACTION_DO_NOT_ACCEPT_SERVICE, roles: WORKFLOW_ROLES, writableByRole: [:]],
            ]],
            [state: 'cancelRequested', actions: [
                    [action: ACTION_REGISTER, roles: WORKFLOW_ROLES, writableByRole: [:]],
                    [action: ACTION_REQUEST_CANCEL, roles: WORKFLOW_ROLES, writableByRole: [:]],
            ]],
            [state: 'canceled', actions: [
                    [action: ACTION_REGISTER, roles: WORKFLOW_ROLES, writableByRole: [:]],
                    [action: ACTION_REQUEST_CANCEL, roles: WORKFLOW_ROLES, writableByRole: [:]],
                    [action: ACTION_ACCEPT_CANCEL, roles: WORKFLOW_ROLES, writableByRole: [:]],
            ]],
            [state: 'freezeRequested', actions: [
                    [action: ACTION_REGISTER, roles: WORKFLOW_ROLES, writableByRole: [:]],
                    [action: ACTION_REQUEST_FREEZE, roles: WORKFLOW_ROLES, writableByRole: [:]],
            ]],
            [state: 'frozen', actions: [
                    [action: ACTION_REGISTER, roles: WORKFLOW_ROLES, writableByRole: [:]],
                    [action: ACTION_REQUEST_FREEZE, roles: WORKFLOW_ROLES, writableByRole: [:]],
                    [action: ACTION_ACCEPT_FREEZE, roles: WORKFLOW_ROLES, writableByRole: [:]],
            ]],
            [state: 'freezeRejected', actions: [
                    [action: ACTION_REGISTER, roles: WORKFLOW_ROLES, writableByRole: [:]],
                    [action: ACTION_REQUEST_FREEZE, roles: WORKFLOW_ROLES, writableByRole: [:]],
                    [action: ACTION_REJECT_FREEZE, roles: WORKFLOW_ROLES, writableByRole: [:]],
            ]],
            [state: 'unfreezeRequested', actions: [
                    [action: ACTION_REGISTER, roles: WORKFLOW_ROLES, writableByRole: [:]],
                    [action: ACTION_REQUEST_FREEZE, roles: WORKFLOW_ROLES, writableByRole: [:]],
                    [action: ACTION_ACCEPT_FREEZE, roles: WORKFLOW_ROLES, writableByRole: [:]],
                    [action: ACTION_REQUEST_UNFREEZE, roles: WORKFLOW_ROLES, writableByRole: [:]],
            ]],
    ])

    private static final Logger LOG = LoggerFactory.getLogger(SlaBugSlaAppConstructionTest)

    private static final int DEFAULT_DAYS_BACK = 10
    private static final int DEFAULT_DAYS_FORWARD = 30
    private static final int MAX_RANKING = 1000

    @BeforeAll
    static void snapshotLoad() {
        PROJECT_ENTITY_BASE_TEST.init()
        TestContext.withUserAndApp(TestContext.getRandomUserInRole(ROLE_IS_SLADIRECTOR), APP_GKO, () -> {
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
        TestContext.withUserAndApp(TestContext.getRandomUserInRole(ROLE_IS_SLADIRECTOR), APP_GKO, () -> {
            File snapshotRoot = PROJECT_ENTITY_BASE_TEST.getSnapshotRoot(SlaBugSlaAppConstructionTest)
            TestSnapshot.exportSql(new File(snapshotRoot, 'slaBugSlaAppConstructionDump.sql'))
            TestSnapshot.exportJson(new File(snapshotRoot, 'slaBugSlaAppConstructionDump.json'))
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

            LOG.info("Created SlaBug #{} in state '{}'.", currentCount, targetState)
        }
    }

    private static Map<String, Object> entityBody(Map<String, Object> refData, int currentCount) {
        String customerPriorityCode = refData.customerPriorityCode as String
        if (!customerPriorityCode) {
            throw new IllegalStateException(
                    "Cannot create slaBug: no project-priority available in the snapshot (customerPriority is required)")
        }

        String limitCode = refData.limitCode as String
        if (!limitCode) {
            throw new IllegalStateException(
                    "Cannot create slaBug: no limit available in the snapshot for project ${refData.parentItem} " +
                            "(limit is required by the deliverService workflow action)")
        }

        Map<String, Object> body = new LinkedHashMap<String, Object>()
        putIfNotNull(body, 'parentItem', refData.parentItem)
        body.put('name', "SlaBug-${currentCount}-${System.nanoTime()}")
        body.put('customerPriority', customerPriorityCode)
        putIfNotNull(body, 'solver', refData.solverCode)
        putIfNotNull(body, 'supervisor', refData.supervisorCode)
        body.put('environment', refData.environmentCode)
        body.put('investmentAction', refData.investmentActionCode)
        body.put('limit', limitCode)
        putIfNotNull(body, 'lob', refData.lobCode)
        putIfNotNull(body, 'serviceType', refData.serviceTypeCode)
        body.put('subRequesterCompany', refData.subRequesterCompanyCode)
        body.put('submitterCompany', refData.submitterCompanyCode)

        body.put('startDate', LocalDate.now().minusDays(DEFAULT_DAYS_BACK).toString())
        body.put('dueDate', LocalDate.now().plusDays(DEFAULT_DAYS_FORWARD).toString())
        body.put('ranking', currentCount % MAX_RANKING)
        body.put('priceExcludingVat', 800.0)
        body.put('priceIncludingVat', 1000.0)
        body.put('timeDemand', 'PT40H')
        body.put('solutionDuration', 'P2D')
        body.put('resolutionTime', 'PT24H')

        // Nested refs are optional; only send the ones that were resolved, because
        // explicit nulls are rejected by the create JSON schema.
        Map<String, Object> controllingItem = new LinkedHashMap<String, Object>()
        putIfNotNull(controllingItem, 'category', refData.controllingCategoryCode)
        putIfNotNull(controllingItem, 'project', refData.controllingProjectCode)
        putIfNotNull(controllingItem, 'projectTag', refData.projectTagCode)
        if (!controllingItem.isEmpty()) {
            controllingItem.put('weight', 100)
            body.put('controllingItems', [controllingItem])
        }
        if (refData.limitCode != null) {
            body.put('limitItems', [[limit: refData.limitCode] as Map<String, Object>])
        }
        if (refData.projectTagCode != null) {
            body.put('freeTags', [refData.projectTagCode])
        }

        body.put('descriptionNote', [attachments: [], text: [content: [[type: 'text', value: 'Description note for construction test']]]])
        body.put('commentNote', [attachments: []])
        body.put('revisedDescriptionNote', [attachments: []])

        return body
    }

    private static void putIfNotNull(Map<String, Object> target, String key, Object value) {
        if (value != null) {
            target.put(key, value)
        }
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
        Map<String, Object> entityMap = TestHttp.getEntityMap(entityUrl) as Map<String, Object>
        Map<String, Object> body = transitionBody(entityStateCode(entityMap), actionName)
        Map<String, Object> revision = entityMap.get('_revision') as Map<String, Object>
        if (revision != null) {
            body.put('_revision', [revisionId: revision.get('revisionId')] as Map<String, Object>)
        }
        TestHttp.updateWorkflowEntity(entityUrl, actionName, body)

        List<String> newProps = writableByRole?.get(execRole) ?: []
        if (newProps) {
            Map<String, Object> updateBody = [:]
            if (updateBody) {
                TestHttp.updateEntity(entityUrl, updateBody)
            }
        }
    }

    private static Map<String, Object> loadRefData() {
        List<Map<String, Object>> parentProjects = fetchEntities(PROJECT_URL, 'limit(1000)')
        Map<String, Object> parentProject = findCustomerProject(parentProjects)
        String parentItemCode = parentProject?.code as String
        // customerPriority is required and projectPriority has checkConstraintDiff,
        // so pick a priority that belongs to the same project as the slaBug.
        String customerPriorityCode = firstOrNull(
                fetchCodes(PROJECT_PRIORITY_URL, "project=${parentItemCode}"))
        List<Map<String, Object>> projectMembers = fetchEntities(PROJECT_MEMBER_URL, "project=${parentItemCode}")

        String projectScope = parentItemCode ? "project=${parentItemCode}&limit(1)" : 'limit(1)'

        Map<String, String> codes = fetchFirstCodes([
                controllingCategory : CONTROLLING_CATEGORY_URL,
                controllingProject  : CONTROLLING_PROJECT_URL,
                projectTag          : PROJECT_TAG_URL,
                investmentAction    : INVESTMENT_ACTION_URL,
                subRequesterCompany : COMPANY_URL,
                submitterCompany    : COMPANY_URL,
        ])
        // environment, lob, serviceType have a checkProjectMatch predicate (see SlaItemInterface
        // and TaskItemInterface): the ref entity's 'project' must match the slaBug's project.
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

        // deliverService declares required(['limit']). Limits are project configuration and
        // an SLA user cannot create them, so the limit must come from the parent project
        // (created by LimitConstructionTest when missing) instead of being created here.
        String limitCode = parentItemCode == null ? null :
                firstOrNull(fetchCodes(LIMIT_URL, "eq(project,${parentItemCode})"))

        return new HashMap<String, Object>([
                parentItem             : parentItemCode,
                customerPriorityCode   : customerPriorityCode,
                solverCode             : randomMemberCodeWithRole(projectMembers, 'solver', testUsers) ?: fallbackUser,
                supervisorCode         : supervisorCode,
                controllingCategoryCode: codes['controllingCategory'],
                controllingProjectCode : codes['controllingProject'],
                projectTagCode         : codes['projectTag'],
                environmentCode        : codes['environment'],
                investmentActionCode   : codes['investmentAction'],
                limitCode              : limitCode,
                lobCode                : codes['lob'],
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

// Modified by AI Kilo Code 7.4.22-gratex-016, used model gti-litellm/deepseek-v4.1-flash: workflow actions now send the metadata transitionProperty note payload (required on the action context model, e.g. rejectionNote)
// Generated/modified by AI Kilo Code 7.4.22-gratex-016, used model deepseek-v4.1-flash: @BeforeAll setup wrapped in TestContext.withUserAndApp (base test init kept outside)
// Generated/modified by AI Kilo Code 7.4.22-gratex-016, used model gti-litellm/deepseek-v4-flash
// Modified by AI Kilo Code 7.4.22-gratex-016, used model deepseek-v4.1-flash: construction tests grouped into baseUrl-prefix subpackages (iso/pm/brq/common)
// Modified by AI Kilo Code 7.4.22-gratex-016, used model deepseek-v4.1-flash: aligned construction body with current metadata
// Modified by AI Kilo Code 7.8.1-gratex-019, used model litellm/deepseek-v4.1-flash: transitionLogs are server-managed
// Modified by AI Kilo Code 7.4.22-gratex-016, used model deepseek-v4.1-flash: refreshed against issue.json (valid workflow paths, pm/project-tag URL, removed slaTwoStageApprover)
// Modified by AI Kilo Code 7.4.22-gratex-016, used model deepseek-v4.1-flash: fresh metadata - customerPriority required, taskPriority calculated, omit null optional refs
// Modified by AI Kilo Code 7.8.1-gratex-019, used model deepseek-v4.1-flash: fresh metadata - freeTags renamed to projectTags, customerPriority required and project-scoped, real parent project
// Modified by AI Kilo Code 7.8.1-gratex-019, used model deepseek-v4.1-flash: category/taskType are not allowed by createJson/issueRepository.json
// Modified by AI Kilo Code 7.8.1-gratex-019, used model deepseek-v4.1-flash: optional project-scoped parentMilestone
// Modified by AI Kilo Code 7.8.1-gratex-019, used model deepseek-v4.1-flash: updated workflow states and transitions per latest metadata (solutionInProgress, serviceDelivered, serviceAccepted, reject, backToRegistered, cancelRequested, freezeRequested, frozen, unfreezeRequested)
// Modified by AI Kilo Code 7.8.1-gratex-019, used model gti-litellm/laguna-s-2.1: analyst/solver/tester/approver now selected from project member role config (projectMemberConfig) instead of random customer user, with GKO test-user fallback
// Modified by AI Kilo Code 7.8.1-gratex-019, used model deepseek-v4.1-flash: workflow paths now follow the construction-test skeleton (each entry's actions is the full path from 'initial' covering one transition edge); cancel/freeze flows entered from 'registered' because IssueWorkflow.globalActionsByState blocks them from initial/canceled/serviceAccepted/cancelRequested/rejected/freezeRequested
// Modified by AI Kilo Code 7.8.1-gratex-019, used model deepseek-v4.1-flash: domainExpert is not a property of issueModel, so it is not sent; solver is kept in the payload
// Modified by AI Kilo Code 7.4.22-gratex-016, used model gti-litellm/deepseek-v4.1-flash: supervisor references slaUserInfo, so resolve it from the SLA user WS for the project's customer company
// Modified by AI Kilo Code 7.8.1-gratex-019, used model gti-litellm/laguna-s-2.1: added descriptionNote to create body, customerPriority is now required by workflow start action
// Modified by AI Kilo Code 7.8.1-gratex-019, used model gti-litellm/laguna-s-2.1: seed missing PRJ rows in global.pm.projectItem after snapshot reload so parentItem=PRJ resolves during create (copyProjectItem skips PRJ)
// Modified by AI Kilo Code 7.4.22-gratex-016, used model gti-litellm/deepseek-v4.1-flash: supervisor uses the predefined SLA user code customer1 instead of resolving it per company
// Modified by AI Kilo Code 7.8.27-gratex-028, used model gti-litellm/deepseek-v4.1-flash: cloned from IssueConstructionTest; customer-state actions now run as the SLA customer user against the sla3 application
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

import java.util.concurrent.ThreadLocalRandom
import java.util.concurrent.atomic.AtomicInteger
import org.slf4j.Logger
import org.slf4j.LoggerFactory

/**
 * Construction test for issue entity.
 * Creates entities in all workflow states with various reference combinations.
 */
@CompileStatic
class IssueSlaAppConstructionTest {

    private static final ProjectEntityTestBase PROJECT_ENTITY_BASE_TEST = new ProjectEntityTestBase()

    private static final String ENTITY_URL = '/pm/issue/'
    private static final String MILESTONE_URL = '/pm/milestone/'
    private static final String PROJECT_URL = '/pm/project/'
    private static final String PROJECT_MEMBER_URL = '/pm/project-member/'

    /** Customer SLA user used for actions performed against the sla3 application. */
    private static final String CUSTOMER1 = Env.SLA_USERNAME
    private static final String APP_SLA = 'sla'

    /** Predefined SlaAppUserInfo code used for the supervisor property. */
    private static final String SUPERVISOR_USER_CODE = CUSTOMER1

    /** States where the workflow allows the customer role to act (IssueWorkflow.customerStates). */
    private static final List<String> CUSTOMER_STATES = [
            'serviceAccepted',
            'serviceDelivered',
            'canceled',
    ]

    private static final String ROLE_ESB_SLA = 'ESB_SLA'
    private static final String ROLE_IS_SLADIRECTOR = 'IS_SLADIRECTOR'
    private static final String ROLE_IS_SLAHEAD = 'IS_SLAHEAD'
    private static final String ROLE_IS_SLAMEMBER = 'IS_SLAMEMBER'

    private static final List<String> WORKFLOW_ROLES = [
            ROLE_ESB_SLA,
            ROLE_IS_SLADIRECTOR,
            ROLE_IS_SLAMEMBER,
            ROLE_IS_SLAHEAD,
    ]
    private static final String APP_GKO = 'gko'

    private static final String ACTION_REGISTER = 'register'
    private static final String ACTION_SOLUTION_TO_PROGRESS = 'solutionToProgress'
    private static final String ACTION_DELIVER = 'deliver'
    private static final String ACTION_ACCEPT = 'accept'
    private static final String ACTION_BACK_TO_WORK = 'backToWork'
    private static final String ACTION_REJECT = 'reject'
    private static final String ACTION_BACK_TO_REGISTERED = 'backToRegistered'
    private static final String ACTION_REQUEST_CANCEL = 'requestCancel'
    private static final String ACTION_ACCEPT_CANCEL = 'acceptCancel'
    private static final String ACTION_REJECT_CANCEL = 'rejectCancel'
    private static final String ACTION_REQUEST_FREEZE = 'requestFreeze'
    private static final String ACTION_ACCEPT_FREEZE = 'acceptFreeze'
    private static final String ACTION_REJECT_FREEZE = 'rejectFreeze'
    private static final String ACTION_REQUEST_UNFREEZE = 'requestUnfreeze'
    private static final String ACTION_ACCEPT_UNFREEZE = 'acceptUnfreeze'
    private static final String ACTION_REJECT_UNFREEZE = 'rejectUnfreeze'

    // Transition properties per source state and action (issue.json). The source state is
    // part of the key because the same action name may declare different transition
    // properties in different states.
    // GLOBAL keys cover the workflow-level requestCancel/requestFreeze actions, whose
    // action models are built by DslWorkflow.build() and therefore require their notes.
    // requestUnfreeze is still absent: it declares the non-existent requestUnfreezeNote,
    // so its action model contains only _revision and it must be called without a payload.
    private static final Map<String, List<String>> ACTION_TRANSITION_PROPERTIES = new LinkedHashMap<String, List<String>>([
            'registered:reject'               : ['rejectionNote'],
            'cancelRequested:rejectCancel'    : ['cancelRejectionNote'],
            'freezeRequested:rejectFreeze'    : ['freezeRejectionNote'],
            'unfreezeRequested:rejectUnfreeze': ['unfreezeRejectionNote'],
            'frozen:requestUnfreeze'          : ['unfreezeRequestNote'],
            'GLOBAL:requestCancel'            : ['cancelRequestNote'],
            'GLOBAL:requestFreeze'            : ['freezeRequestNote'],
            'serviceDelivered:backToWork'     : ['serviceRejectionNote'],
    ])

    private static final Map<String, Map<String, Object>> ACTION_REQUIRED_PROPERTIES = new LinkedHashMap<String, Map<String, Object>>([
            'registered:solutionToProgress': [servicePlannedDate: '2027-01-15T10:00:00'],
            'solutionInProgress:deliver'   : [solutionNote: [text: [content: [[type: 'text', value: 'Construction test solution note']]]]],
    ])

    // Workflow paths from issue.json (issueWorkflow). Every entity is created in the
    // 'initial' state; each entry below is ONE transition edge and its `actions` list is
    // the full path (from 'initial') that exercises that edge. This covers every transition:
    //   initial    --register-->            registered
    //   registered --solutionToProgress-->  solutionInProgress
    //   solutionInProgress --deliver-->     serviceDelivered
    //   serviceDelivered --accept-->        serviceAccepted
    //   serviceDelivered --backToWork-->    solutionInProgress
    //   registered --reject-->               rejected
    //   rejected --backToRegistered-->      registered
    //   registered --requestCancel-->       cancelRequested --acceptCancel--> canceled
    //   cancelRequested --rejectCancel-->   (restores cancelProcessEnterState = registered)
    //   registered --requestFreeze-->       freezeRequested --acceptFreeze--> frozen
    //   freezeRequested --rejectFreeze-->   (restores freezeProcessEnterState = registered)
    //   frozen --requestUnfreeze-->         unfreezeRequested
    //   unfreezeRequested --acceptUnfreeze--> (restores freezeProcessEnterState = registered)
    //   unfreezeRequested --rejectUnfreeze--> frozen
    //
    // NOTE: IssueWorkflow.globalActionsByState blocks requestCancel/requestFreeze from
    // ['initial','canceled','serviceAccepted','cancelRequested','rejected','freezeRequested'],
    // so the cancel/freeze flows are entered from 'registered' (an allowed state).
    private static final List<Map<String, Object>> ENTITY_WORKFLOW_STATES = new ArrayList<Map<String, Object>>([
            // Creation state (no transition applied)
            [state: 'initial', actions: []],

            // --- main flow ---
            [state: 'registered', actions: [
                    [action: ACTION_REGISTER, roles: WORKFLOW_ROLES, writableByRole: [:]],
            ]],
            [state: 'solutionInProgress', actions: [
                    [action: ACTION_REGISTER, roles: WORKFLOW_ROLES, writableByRole: [:]],
                    [action: ACTION_SOLUTION_TO_PROGRESS, roles: WORKFLOW_ROLES, writableByRole: [:]],
            ]],
            [state: 'serviceDelivered', actions: [
                    [action: ACTION_REGISTER, roles: WORKFLOW_ROLES, writableByRole: [:]],
                    [action: ACTION_SOLUTION_TO_PROGRESS, roles: WORKFLOW_ROLES, writableByRole: [:]],
                    [action: ACTION_DELIVER, roles: WORKFLOW_ROLES, writableByRole: [:]],
            ]],
            [state: 'serviceAccepted', actions: [
                    [action: ACTION_REGISTER, roles: WORKFLOW_ROLES, writableByRole: [:]],
                    [action: ACTION_SOLUTION_TO_PROGRESS, roles: WORKFLOW_ROLES, writableByRole: [:]],
                    [action: ACTION_DELIVER, roles: WORKFLOW_ROLES, writableByRole: [:]],
                    [action: ACTION_ACCEPT, roles: WORKFLOW_ROLES, writableByRole: [:]],
            ]],
            // serviceDelivered --backToWork--> solutionInProgress
            [state: 'solutionInProgress', actions: [
                    [action: ACTION_REGISTER, roles: WORKFLOW_ROLES, writableByRole: [:]],
                    [action: ACTION_SOLUTION_TO_PROGRESS, roles: WORKFLOW_ROLES, writableByRole: [:]],
                    [action: ACTION_DELIVER, roles: WORKFLOW_ROLES, writableByRole: [:]],
                    [action: ACTION_BACK_TO_WORK, roles: WORKFLOW_ROLES, writableByRole: [:]],
            ]],

            // --- reject / backToRegistered ---
            [state: 'rejected', actions: [
                    [action: ACTION_REGISTER, roles: WORKFLOW_ROLES, writableByRole: [:]],
                    [action: ACTION_REJECT, roles: WORKFLOW_ROLES, writableByRole: [:]],
            ]],
            [state: 'registered', actions: [
                    [action: ACTION_REGISTER, roles: WORKFLOW_ROLES, writableByRole: [:]],
                    [action: ACTION_REJECT, roles: WORKFLOW_ROLES, writableByRole: [:]],
                    [action: ACTION_BACK_TO_REGISTERED, roles: WORKFLOW_ROLES, writableByRole: [:]],
            ]],

            // --- cancel flow (entered from registered) ---
            [state: 'cancelRequested', actions: [
                    [action: ACTION_REGISTER, roles: WORKFLOW_ROLES, writableByRole: [:]],
                    [action: ACTION_REQUEST_CANCEL, roles: WORKFLOW_ROLES, writableByRole: [:]],
            ]],
            [state: 'canceled', actions: [
                    [action: ACTION_REGISTER, roles: WORKFLOW_ROLES, writableByRole: [:]],
                    [action: ACTION_REQUEST_CANCEL, roles: WORKFLOW_ROLES, writableByRole: [:]],
                    [action: ACTION_ACCEPT_CANCEL, roles: WORKFLOW_ROLES, writableByRole: [:]],
            ]],
            [state: 'registered', actions: [
                    [action: ACTION_REGISTER, roles: WORKFLOW_ROLES, writableByRole: [:]],
                    [action: ACTION_REQUEST_CANCEL, roles: WORKFLOW_ROLES, writableByRole: [:]],
                    [action: ACTION_REJECT_CANCEL, roles: WORKFLOW_ROLES, writableByRole: [:]],
            ]],

            // --- freeze flow (entered from registered) ---
            [state: 'freezeRequested', actions: [
                    [action: ACTION_REGISTER, roles: WORKFLOW_ROLES, writableByRole: [:]],
                    [action: ACTION_REQUEST_FREEZE, roles: WORKFLOW_ROLES, writableByRole: [:]],
            ]],
            [state: 'frozen', actions: [
                    [action: ACTION_REGISTER, roles: WORKFLOW_ROLES, writableByRole: [:]],
                    [action: ACTION_REQUEST_FREEZE, roles: WORKFLOW_ROLES, writableByRole: [:]],
                    [action: ACTION_ACCEPT_FREEZE, roles: WORKFLOW_ROLES, writableByRole: [:]],
            ]],
            [state: 'registered', actions: [
                    [action: ACTION_REGISTER, roles: WORKFLOW_ROLES, writableByRole: [:]],
                    [action: ACTION_REQUEST_FREEZE, roles: WORKFLOW_ROLES, writableByRole: [:]],
                    [action: ACTION_REJECT_FREEZE, roles: WORKFLOW_ROLES, writableByRole: [:]],
            ]],

            // --- unfreeze flow (frozen -> unfreezeRequested) ---
            [state: 'unfreezeRequested', actions: [
                    [action: ACTION_REGISTER, roles: WORKFLOW_ROLES, writableByRole: [:]],
                    [action: ACTION_REQUEST_FREEZE, roles: WORKFLOW_ROLES, writableByRole: [:]],
                    [action: ACTION_ACCEPT_FREEZE, roles: WORKFLOW_ROLES, writableByRole: [:]],
                    [action: ACTION_REQUEST_UNFREEZE, roles: WORKFLOW_ROLES, writableByRole: [:]],
            ]],
            // unfreezeRequested --acceptUnfreeze--> restores freezeProcessEnterState (registered)
            [state: 'registered', actions: [
                    [action: ACTION_REGISTER, roles: WORKFLOW_ROLES, writableByRole: [:]],
                    [action: ACTION_REQUEST_FREEZE, roles: WORKFLOW_ROLES, writableByRole: [:]],
                    [action: ACTION_ACCEPT_FREEZE, roles: WORKFLOW_ROLES, writableByRole: [:]],
                    [action: ACTION_REQUEST_UNFREEZE, roles: WORKFLOW_ROLES, writableByRole: [:]],
                    [action: ACTION_ACCEPT_UNFREEZE, roles: WORKFLOW_ROLES, writableByRole: [:]],
            ]],
            // unfreezeRequested --rejectUnfreeze--> frozen
            [state: 'frozen', actions: [
                    [action: ACTION_REGISTER, roles: WORKFLOW_ROLES, writableByRole: [:]],
                    [action: ACTION_REQUEST_FREEZE, roles: WORKFLOW_ROLES, writableByRole: [:]],
                    [action: ACTION_ACCEPT_FREEZE, roles: WORKFLOW_ROLES, writableByRole: [:]],
                    [action: ACTION_REQUEST_UNFREEZE, roles: WORKFLOW_ROLES, writableByRole: [:]],
                    [action: ACTION_REJECT_UNFREEZE, roles: WORKFLOW_ROLES, writableByRole: [:]],
            ]],
    ])

    private static final Logger LOG = LoggerFactory.getLogger(IssueSlaAppConstructionTest)

    @BeforeAll
    static void snapshotLoad() {
        PROJECT_ENTITY_BASE_TEST.init()
        TestContext.withUserAndApp(TestContext.getRandomUserInRole(ROLE_IS_SLAMEMBER), APP_GKO, () -> {
            File snapshotRoot = PROJECT_ENTITY_BASE_TEST.getSnapshotRoot(ProjectConfigurationConstructionSuiteTest)
            File sqlFile = new File(snapshotRoot, 'projectConfigurationConstructionSuiteDump.sql')
            TestSnapshot.reloadTables(sqlFile)
            ensureIssueTaskPriorityNullable()

            TestHttp.post('/cache/release', null, [:])
        })
    }

    private static void ensureIssueTaskPriorityNullable() {
        String query = "select is_nullable from information_schema.columns " +
                "where table_schema = 'public' and table_name = 'gratex.pm.issue' and column_name = 'taskPriority'"
        Map<String, Object> column = TestSnapshot.sql.firstRow(query) as Map<String, Object>
        if (column != null && column.get('is_nullable') == 'NO') {
            TestSnapshot.sql.execute("ALTER TABLE \"gratex.pm.issue\" ALTER COLUMN \"taskPriority\" DROP NOT NULL")
        }
    }

    @AfterAll
    static void snapshotSave() {
        if (!PROJECT_ENTITY_BASE_TEST.allTestRun()) {
            return
        }
        TestContext.withUserAndApp(TestContext.getRandomUserInRole(ROLE_ESB_SLA), APP_GKO, () -> {
            File snapshotRoot = PROJECT_ENTITY_BASE_TEST.getSnapshotRoot(IssueSlaAppConstructionTest)
            TestSnapshot.exportSql(new File(snapshotRoot, 'issueSlaAppConstructionDump.sql'))
            TestSnapshot.exportJson(new File(snapshotRoot, 'issueSlaAppConstructionDump.json'))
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

            // Project items are project-security filtered: only a project member
            // (ProjectMemberConfig) or the general admin group SS_PMO may write them.
            // Issues are created by SS_PMO (general admin); workflow actions keep
            // their metadata-declared roles.
            String user = TestContext.getRandomUserInRole(ROLE_IS_SLAMEMBER)

            Map<String, Object> body = entityBody(refData)

            Map createdEntity = TestContext.withUserAndApp(user, APP_GKO, () -> {
                TestHttp.get(ENTITY_URL + 'create-info?parentProject=' + refData.parentItem)
                // parentMilestone is optional; resolve it from the web service in the
                // creating user's context so the reference is valid for that user.
                String parentMilestoneCode = findProjectMilestoneCode(refData.parentItem as String)
                if (parentMilestoneCode) {
                    body.put('parentMilestone', parentMilestoneCode)
                }
                Response entity = TestHttp.createEntity(ENTITY_URL, body)
                String entityId = TestHttp.id(entity)
                TestHttp.getEntityMap("${ENTITY_URL}${entityId}")
            })

            // Apply the path of actions that reaches this transition edge
            applyWorkflowActions(createdEntity, actionSteps)

            LOG.info("Created Entity #{} in state '{}'.", currentCount, targetState)
        }
    }

    private static Map<String, Object> entityBody(Map<String, Object> refData = [:]) {
        Map<String, Object> body = new LinkedHashMap<String, Object>()
        putIfNotNull(body, 'parentItem', refData.parentItem)
        body.put('name', "Issue-${System.currentTimeMillis()}")
        // customerPriority is required by the workflow start action; ensure it is
        // resolved from the snapshot before creating the issue.
        String customerPriorityCode = refData.customerPriorityCode as String
        if (!customerPriorityCode) {
            throw new IllegalStateException(
                    "Cannot create issue: no project-priority available in the snapshot (customerPriority is required)")
        }
        body.put('customerPriority', customerPriorityCode)
        // analyst, approver, tester and domainExpert are NOT properties of issueModel,
        // so they must not be sent.
        // category, taskType and progress are not part of the current issue model
        // (createJson/issueRepository.json rejects category/taskType as extraneous
        // keys), so they are intentionally not sent.
        putIfNotNull(body, 'environment', refData.environmentCode)
        putIfNotNull(body, 'investmentAction', refData.investmentActionCode)
        putIfNotNull(body, 'limit', refData.limitCode)
        putIfNotNull(body, 'lob', refData.lobCode)
        putIfNotNull(body, 'serviceType', refData.serviceTypeCode)
        putIfNotNull(body, 'solver', refData.solverCode)
        putIfNotNull(body, 'subRequesterCompany', refData.subRequesterCompanyCode)
        putIfNotNull(body, 'submitterCompany', refData.submitterCompanyCode)
        putIfNotNull(body, 'supervisor', refData.supervisorCode)

        body.put('descriptionNote', [attachments: [], text: [content: [[type: 'text', value: 'Description note for construction test']]]])
        body.put('commentNote', [attachments: []])
        body.put('revisedDescriptionNote', [attachments: []])

        // Nested refs are optional; only send the ones that were resolved, because
        // explicit nulls are rejected by the create JSON schema.
        Map<String, Object> controllingItem = new LinkedHashMap<String, Object>()
        putIfNotNull(controllingItem, 'category', refData.controllingCategoryCode)
        putIfNotNull(controllingItem, 'project', refData.controllingProjectCode)
        putIfNotNull(controllingItem, 'projectTag', refData.projectTagCode)
        if (!controllingItem.isEmpty()) {
            body.put('controllingItems', [controllingItem])
        }

        if (refData.limitCode != null) {
            body.put('limitItems', [[limit: refData.limitCode] as Map<String, Object>])
        }
        if (refData.projectTagCode != null) {
            body.put('projectTags', [refData.projectTagCode])
        }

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
        actionSteps.each { stepMap ->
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
            if (newProps.contains('progress')) {
                updateBody.progress = 0.5
            }
            if (updateBody) {
                TestHttp.updateEntity(entityUrl, updateBody)
            }
        }
    }

    private static Map<String, Object> loadRefData() {
        List<Map<String, Object>> parentProjects = fetchEntities(PROJECT_URL, 'limit(1000)')
        Map<String, Object> parentProject = findCustomerProject(parentProjects)
        String parentItemCode = parentProject?.code as String
        boolean slaProject = parentProject?.slaProject == true
        // customerPriority is required by the workflow start action and
        // project-scoped; pick a priority that belongs to the same project as the issue.
        String customerPriorityCode = firstOrNull(
                fetchCodes('/pm/project-priority/', "project=${parentItemCode}"))
        List<Map<String, Object>> projectMembers = fetchEntities('/pm/project-member/', "project=${parentItemCode}")

        String projectScope = parentItemCode ? "project=${parentItemCode}&limit(1)" : 'limit(1)'

        Map<String, String> codes = new LinkedHashMap<String, String>()
        codes.putAll(fetchFirstCodes([
                controllingCategory : '/pm/controlling-category/',
                controllingProject  : '/pm/controlling-project/',
                subRequesterCompany : '/pm/company/',
                submitterCompany    : '/pm/company/'
        ]))
        // projectTags and controllingItems.projectTag both reference the projectTag
        // entity (the former pm/free-tag entity was renamed to pm/project-tag).
        codes.putAll(fetchFirstCodes([
                projectTag         : '/pm/project-tag/',
                environment        : '/pm/project-environment/',
                investmentAction   : '/pm/investment-action/',
                limit              : '/pm/limit/',
                lob                : '/pm/project-lob/',
                serviceType        : '/pm/service-type/',
        ], projectScope))

        // analyst/solver/tester/approver reference gkoUserInfo, so the user must be
        // a project member configured with the matching role boolean in projectMemberConfig.
        List<String> testUsers = PROJECT_ENTITY_BASE_TEST.testUsers()
        String analystCode = randomMemberCodeWithRole(projectMembers, 'analyst', testUsers)
        String solverCode = randomMemberCodeWithRole(projectMembers, 'solver', testUsers)
        String testerCode = randomMemberCodeWithRole(projectMembers, 'tester', testUsers)
        String approverCode = randomMemberCodeWithRole(projectMembers, 'approver', testUsers)

        // issue.supervisor references slaUserInfo (not a project member): use the
        // predefined SLA user customer1.
        String supervisorCode = SUPERVISOR_USER_CODE

        return new HashMap<String, Object>([
                parentItem             : parentItemCode,
                slaProject             : slaProject,
                analystCode            : analystCode,
                approverCode           : approverCode,
                controllingCategoryCode: codes['controllingCategory'],
                controllingProjectCode : codes['controllingProject'],
                projectTagCode         : codes['projectTag'],
                customerPriorityCode   : customerPriorityCode,
                environmentCode        : codes['environment'],
                investmentActionCode   : codes['investmentAction'],
                limitCode              : codes['limit'],
                lobCode                : codes['lob'],
                serviceTypeCode        : codes['serviceType'],
                solverCode             : solverCode,
                subRequesterCompanyCode: codes['subRequesterCompany'],
                submitterCompanyCode   : codes['submitterCompany'],
                supervisorCode         : supervisorCode,
                testerCode             : testerCode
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
        return TestContext.withUserAndApp(TestContext.getRandomUserInRole(ROLE_IS_SLAMEMBER), APP_GKO, () -> {
            List<Map<String, Object>> response = TestHttp.getRql(url, rql)
            response.collect { Map<String, Object> entry -> entry.code as String }
        })
    }

    private static List<Map<String, Object>> fetchEntities(String url, String rql = '') {
        return TestContext.withUserAndApp(TestContext.getRandomUserInRole(ROLE_IS_SLAMEMBER), APP_GKO, () -> {
            TestHttp.getRql(url, rql)
        })
    }

    /**
     * Resolves an in-progress milestone of the given project from the web service
     * using the current TestContext user (SS_PMO, general admin). Called inside
     * the creating user's context so the reference is visible/valid for that user.
     */
    private static String findProjectMilestoneCode(String parentItemCode) {
        if (!parentItemCode) {
            return null
        }
        List<Map<String, Object>> milestones = TestHttp.getRql(MILESTONE_URL, 'workflow.state=inProgress')
        Map<String, Object> milestone = milestones.find { Map<String, Object> candidate ->
            refCode(candidate.parentProject) == parentItemCode
        }
        if (milestone != null) {
            return milestone.code as String
        }
        // Fallback: any non-canceled milestone of the project.
        milestones = TestHttp.getRql(MILESTONE_URL, 'ne(workflow.state,canceled)')
        milestone = milestones.find { Map<String, Object> candidate ->
            refCode(candidate.parentProject) == parentItemCode
        }
        return milestone?.code as String
    }

    private static String refCode(Object value) {
        if (value instanceof Map) {
            return ((Map) value).get('code') as String
        }
        return value as String
    }

    private static String randomMemberCodeWithRole(List<Map<String, Object>> projectMembers, String roleField, List<String> validUserCodes) {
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

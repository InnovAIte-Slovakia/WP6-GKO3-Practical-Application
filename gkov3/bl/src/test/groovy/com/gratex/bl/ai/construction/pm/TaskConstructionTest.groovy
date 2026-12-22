// Modified by AI Kilo Code 7.4.22-gratex-016, used model deepseek-v4.1-flash: @BeforeAll setup wrapped in TestContext.withUserAndApp (base test init kept outside)
// Generated/modified by AI Kilo Code 7.4.22-gratex-016, used model gti-litellm/deepseek-v4-flash
// Modified by AI Kilo Code 7.4.22-gratex-016, used model gti-litellm/deepseek-v4-flash: construction tests grouped into baseUrl-prefix subpackages (iso/pm/brq/common)
// Modified by AI Kilo Code 7.4.22-gratex-016, used model deepseek-v4.1-flash: aligned construction body with current metadata
// Modified by AI Kilo Code 7.4.22-gratex-016, used model gti-litellm/deepseek-v4.1-flash: pm/free-tag renamed to pm/project-tag
// Modified by AI Kilo Code 7.8.1-gratex-019, used model deepseek-v4.1-flash: optional project-scoped parentMilestone; freeTags -> projectTags
// Modified by AI Kilo Code 7.4.22-gratex-016, used model gti-litellm/deepseek-v4.1-flash: set workTimeNote (work item) on the update action in inProgress state; always send reasonToWaitNote with wait
// Modified by AI Kilo Code 7.4.22-gratex-016, used model gti-litellm/deepseek-v4.1-flash: send solutionNote + workTimeNote with complete (required solutionNote + calculated work); run complete as the project-member solver
// Modified by AI Kilo Code 7.4.22-gratex-016, used model gti-litellm/deepseek-v4.1-flash: exclude the WS-resolved supervisor from the constant configured project member logins
// Modified by AI Kilo Code 7.8.1-gratex-019, used model gti-litellm/laguna-s-2.1: solver/analyst/approver/tester now selected from project member role config (projectMemberConfig) instead of random customer user, validating against gkoUserInfo testUsers; complete action resolves solver code to login via entityRolesUsers for authentication; separate workTimeNote update sent before every complete action so 'work' is calculated
// Modified by AI Kilo Code 7.8.1-gratex-019, used model gti-litellm/laguna-s-2.1: create tasks as SS_PMO because projectItemRepository parentItem lookup is security-filtered by parentProject (a top-level project has none, so project members cannot resolve it); role refs still come from the target project members
// Modified by AI Kilo Code 7.8.1-gratex-019, used model gti-litellm/laguna-s-2.1: seed missing PRJ rows in global.pm.projectItem from global.pm.project after snapshot reload (copyProjectItem skips PRJ), so parentItem=PRJ resolves during create
// Modified by AI Kilo Code 7.4.22-gratex-016, used model gti-litellm/deepseek-v4.1-flash: workHours is now a duration (ISO-8601, e.g. PT1H)
package com.gratex.bl.ai.construction.pm

import com.gratex.bl.ai.construction.pm.project.ProjectConfigurationConstructionSuiteTest
import com.gratex.bl.ai.construction.pm.project.ProjectMemberConstructionTest
import com.gratex.bl.common.ProjectEntityTestBase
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

import java.time.LocalDate

/**
 * Construction test for task entity.
 * Creates one task per workflow path (covering all reachable workflow states), using a single
 * representative code per reference type (all reference fetches use {@code limit(1)} to keep the
 * run fast), producing a data snapshot for other tests.
 */
@CompileStatic
class TaskConstructionTest {

    // (CoupledTestCase is known-accepted for construction tests: they intentionally
    // couple to base test classes for snapshot root / run coordination.)

    private static final ProjectEntityTestBase PROJECT_ENTITY_BASE_TEST = new ProjectEntityTestBase()

    private static final String TASK_URL = '/pm/task/'
    private static final String TASK_PRIORITY_URL = '/pm/task-priority/'
    private static final String ENVIRONMENT_URL = '/pm/project-environment/'
    private static final String LOB_URL = '/pm/project-lob/'
    private static final String TASK_CATEGORY_URL = '/pm/task-category/'
    private static final String TASK_TYPE_URL = '/pm/task-type/'
    private static final String NOTE_TYPE_URL = '/common/note-type/'
    private static final String CONTROLLING_CATEGORY_URL = '/pm/controlling-category/'
    private static final String CONTROLLING_PROJECT_URL = '/pm/controlling-project/'
    private static final String PROJECT_TAG_URL = '/pm/project-tag/'
    private static final String PROJECT_DOC_TYPE_URL = '/pm/project-doc-type/'
    private static final String PROJECT_MEMBER_URL = '/pm/project-member/'
    private static final String WAIT_REASON_TYPE_URL = '/pm/wait-reason-type/'
    private static final String MILESTONE_URL = '/pm/milestone/'

    // Roles allowed for the create step and the workflow actions (from task metadata).
    private static final List<String> CREATE_ROLES = ['@projectMember', 'SS_PMO']
    private static final List<String> WORKER_ROLES = ['@projectAdmin', '@approver', '@analyst', '@solver']
    private static final List<String> WORKER_TESTER_ROLES = [
            '@projectAdmin', '@approver', '@analyst', '@solver', '@tester',
    ]
    private static final List<String> APPROVE_ROLES = ['@projectAdmin', 'SS_PMO', '@approver', '@analyst', '@tester']
    private static final List<String> CANCEL_ROLES = ['@projectAdmin', 'SS_PMO', '@approver', '@analyst']

    // ------------------------------------------------------------------
    // Typed workflow data (Option A: replaces the deeply nested generic
    // literal so @CompileStatic has no big common-type inference to do).
    // ------------------------------------------------------------------

    /** One workflow transition step: the action name and the roles allowed to execute it. */
    private static final class ActionStep {

        final String action
        final List<String> roles

        ActionStep(String action, List<String> roles) {
            this.action = action
            this.roles = roles
        }

    }

    /** One path through the task workflow: target state + the ordered list of steps to reach it. */
    private static final class WfPath {

        final String state
        final List<ActionStep> actions

        WfPath(String state, List<ActionStep> actions) {
            this.state = state
            this.actions = actions
        }

    }

    /** One cartesian combination: a workflow path plus one code per reference type. */
    private static final class TaskCombo {

        final WfPath wfPath
        final Map<String, String> refs

        TaskCombo(WfPath wfPath, Map<String, String> refs) {
            this.wfPath = wfPath
            this.refs = refs
        }

        static TaskCombo from(List<Object> combo) {
            return new TaskCombo(
                    combo[0] as WfPath,
                    new HashMap<String, String>([
                            'parentItem'          : combo[1] as String,
                            'taskCategory'        : combo[2] as String,
                            'taskType'            : combo[3] as String,
                            'taskPriority'        : combo[4] as String,
                            'environment'         : combo[5] as String,
                            'lob'                 : combo[6] as String,
                            'noteType'            : combo[7] as String,
                            'controllingCategory' : combo[8] as String,
                            'controllingProject'  : combo[9] as String,
                            'projectTag'          : combo[10] as String,
                            'projectDocType'      : combo[11] as String,
                            'parentMilestone'     : combo[12] as String, // marker: non-null means "attach a milestone"
                    ]))
        }

        String getParentItemCode() { return refs['parentItem'] }
        String getTaskCategoryCode() { return refs['taskCategory'] }
        String getTaskTypeCode() { return refs['taskType'] }
        String getTaskPriorityCode() { return refs['taskPriority'] }
        String getEnvironmentCode() { return refs['environment'] }
        String getLobCode() { return refs['lob'] }
        String getNoteTypeCode() { return refs['noteType'] }
        String getControllingCategoryCode() { return refs['controllingCategory'] }
        String getControllingProjectCode() { return refs['controllingProject'] }
        String getProjectTagCode() { return refs['projectTag'] }
        String getProjectDocTypeCode() { return refs['projectDocType'] }
        String getParentMilestoneOption() { return refs['parentMilestone'] }

    }

    // Workflow state paths generated from task metadata via get_workflow_states_actions_with_roles.
    // Each entry: state (target state), actions (list of steps to reach it).
    private static final List<WfPath> TASK_WORKFLOW_STATES = [
            // waiting path 1: startWork → wait → update
            new WfPath('waiting', [
                    new ActionStep('startWork', WORKER_ROLES),
                    new ActionStep('wait', WORKER_ROLES),
                    new ActionStep('update', CREATE_ROLES),
            ]),
            // waiting path 2: wait → update
            new WfPath('waiting', [
                    new ActionStep('wait', WORKER_ROLES),
                    new ActionStep('update', CREATE_ROLES),
            ]),
            // approved path 1: complete → approve
            new WfPath('approved', [
                    new ActionStep('complete', WORKER_ROLES),
                    new ActionStep('approve', APPROVE_ROLES),
            ]),
            // approved path 2: startWork → forTesting → complete → approve
            new WfPath('approved', [
                    new ActionStep('startWork', WORKER_ROLES),
                    new ActionStep('forTesting', WORKER_ROLES),
                    new ActionStep('complete', WORKER_TESTER_ROLES),
                    new ActionStep('approve', APPROVE_ROLES),
            ]),
            // canceled path 1: startWork → cancel
            new WfPath('canceled', [
                    new ActionStep('startWork', WORKER_ROLES),
                    new ActionStep('cancel', CANCEL_ROLES),
            ]),
            // canceled path 2: wait → cancel
            new WfPath('canceled', [
                    new ActionStep('wait', WORKER_ROLES),
                    new ActionStep('cancel', CANCEL_ROLES),
            ]),
            // canceled path 3: cancel (from initial)
            new WfPath('canceled', [
                    new ActionStep('cancel', CANCEL_ROLES),
            ]),
            // canceled path 4: complete → cancel
            new WfPath('canceled', [
                    new ActionStep('complete', WORKER_ROLES),
                    new ActionStep('cancel', CANCEL_ROLES),
            ]),
            // canceled path 5: restartWork → cancel (from approved)
            new WfPath('canceled', [
                    new ActionStep('complete', WORKER_ROLES),
                    new ActionStep('approve', APPROVE_ROLES),
                    new ActionStep('restartWork', WORKER_ROLES),
                    new ActionStep('cancel', CANCEL_ROLES),
            ]),
            // completed path 1: startWork → complete
            new WfPath('completed', [
                    new ActionStep('startWork', WORKER_ROLES),
                    new ActionStep('complete', WORKER_ROLES),
            ]),
            // completed path 2: complete (direct from initial)
            new WfPath('completed', [
                    new ActionStep('complete', WORKER_ROLES),
            ]),
            // completed path 3: forTesting → backToWork → complete
            new WfPath('completed', [
                    new ActionStep('startWork', WORKER_ROLES),
                    new ActionStep('forTesting', WORKER_ROLES),
                    new ActionStep('backToWork', WORKER_TESTER_ROLES),
                    new ActionStep('complete', WORKER_ROLES),
            ]),
            // testing path 1: startWork → forTesting
            new WfPath('testing', [
                    new ActionStep('startWork', WORKER_ROLES),
                    new ActionStep('forTesting', WORKER_ROLES),
            ]),
            // testing path 2: complete → forTesting
            new WfPath('testing', [
                    new ActionStep('complete', WORKER_ROLES),
                    new ActionStep('forTesting', WORKER_ROLES),
            ]),
            // testing path 3: forTesting → update
            new WfPath('testing', [
                    new ActionStep('startWork', WORKER_ROLES),
                    new ActionStep('forTesting', WORKER_ROLES),
                    new ActionStep('update', WORKER_TESTER_ROLES),
            ]),
            // inProgress path 1: cancel → restartWork → update
            new WfPath('inProgress', [
                    new ActionStep('cancel', CANCEL_ROLES),
                    new ActionStep('restartWork', WORKER_ROLES),
                    new ActionStep('update', CREATE_ROLES),
            ]),
            // inProgress path 2: complete → approve → restartWork → update
            new WfPath('inProgress', [
                    new ActionStep('complete', WORKER_ROLES),
                    new ActionStep('approve', APPROVE_ROLES),
                    new ActionStep('restartWork', WORKER_TESTER_ROLES),
                    new ActionStep('update', CREATE_ROLES),
            ]),
            // inProgress path 3: wait → backToWork → update
            new WfPath('inProgress', [
                    new ActionStep('wait', WORKER_ROLES),
                    new ActionStep('backToWork', WORKER_ROLES),
                    new ActionStep('update', CREATE_ROLES),
            ]),
            // inProgress path 4: startWork → update
            new WfPath('inProgress', [
                    new ActionStep('startWork', WORKER_ROLES),
                    new ActionStep('update', CREATE_ROLES),
            ]),
            // inProgress path 5: complete → backToWork → update
            new WfPath('inProgress', [
                    new ActionStep('complete', WORKER_ROLES),
                    new ActionStep('backToWork', WORKER_TESTER_ROLES),
                    new ActionStep('update', CREATE_ROLES),
            ]),
            // inProgress path 6: startWork → backToInitial → startWork → update
            new WfPath('inProgress', [
                    new ActionStep('startWork', WORKER_ROLES),
                    new ActionStep('backToInitial', WORKER_ROLES),
                    new ActionStep('startWork', WORKER_ROLES),
                    new ActionStep('update', CREATE_ROLES),
            ]),
            // initial path 1: startWork → backToInitial
            new WfPath('initial', [
                    new ActionStep('startWork', WORKER_ROLES),
                    new ActionStep('backToInitial', WORKER_ROLES),
            ]),
    ]

    private static final Logger LOG = LoggerFactory.getLogger(TaskConstructionTest)

    private static final Random RANDOM = new Random()

    // Constants for magic numbers
    private static final int DEFAULT_DAYS_BACK = 10
    private static final int DEFAULT_DAYS_FORWARD = 30
    private static final int MAX_RANKING = 1000
    private static final int WEIGHT_MOD = 100

    @BeforeAll
    static void snapshotLoad() {
        PROJECT_ENTITY_BASE_TEST.init()
        TestContext.withUserAndApp(TestContext.getRandomUserInRole('SS_PMO'), 'gko', () -> {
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
        TestContext.withUserAndApp(TestContext.getRandomUserInRole('SS_PMO'), 'gko', () -> {
            File snapshotRoot = PROJECT_ENTITY_BASE_TEST.getSnapshotRoot(TaskConstructionTest)
            TestSnapshot.exportSql(new File(snapshotRoot, 'taskConstructionDump.sql'))
            TestSnapshot.exportJson(new File(snapshotRoot, 'taskConstructionDump.json'))
        })
    }

    @Test
    void generateTaskEntities() {
        RefData refData = fetchRefData()
        List<TaskCombo> combos = allCombinations(refData)

        int currentCount = 0
        for (TaskCombo combo : combos) {
            currentCount++
            runTaskForCombo(refData, combo, currentCount)
        }
    }

    /**
     * Creates a single task entity for one cartesian combination and drives it through
     * the workflow to its target state.
     */
    private static void runTaskForCombo(RefData refData, TaskCombo combo, int currentCount) {
        WfPath wfEntry = combo.wfPath
        String parentItemCode = combo.parentItemCode
        String taskCategoryCode = combo.taskCategoryCode
        String taskTypeCode = combo.taskTypeCode
        String taskPriorityCode = combo.taskPriorityCode
        // environment and lob are not cartesian-product dimensions: pick one of the sampled
        // values round-robin per task so both sampled items are exercised without multiplying
        // the number of created tasks.
        String environmentCode = refData.environmentPool ? refData.environmentPool[currentCount % refData.environmentPool.size()] : null
        String lobCode = refData.lobPool ? refData.lobPool[currentCount % refData.lobPool.size()] : null
        String noteTypeCode = combo.noteTypeCode
        String controllingCategoryCode = combo.controllingCategoryCode
        String controllingProjectCode = combo.controllingProjectCode
        String projectTagCode = combo.projectTagCode
        String projectDocTypeCode = combo.projectDocTypeCode
        // Milestone variant is derived per task (not a cartesian-product dimension) so the
        // product stays one combo per workflow path. Odd tasks get a milestone, even ones do
        // not, keeping both reference variants covered at half the previous task count.
        String parentMilestoneOption = (refData.parentMilestoneAvailable && currentCount % 2 == 1) ? 'project' : null

        String targetState = wfEntry.state
        List<ActionStep> actionSteps = wfEntry.actions

        // Build entity body with all non-calculated properties
        String taskName = "Task ${currentCount} - ${targetState}"
        Map<String, Object> parentMap = refData.parentEntities.find { entry -> entry.code == parentItemCode }
        List<Map<String, Object>> path = parentMap.path as List<Map<String, Object>>
        List<String> parents = [parentItemCode]
        if (path) {
            parents.addAll(path*.parentId as List<String>)
        }
        // Task/issue writes are project-security filtered. The parentItem lookup goes
        // through projectItemRepository, whose extension filters on parentProject, and a
        // top-level project has no parentProject - so a plain project member cannot resolve
        // the project reference (the per-user project cache is also stale after a raw SQL
        // snapshot reload). SS_PMO holds pm#office, which disables that security filter, so
        // creation is executed as SS_PMO (an allowed CREATE_ROLES entry); role references
        // (analyst/solver/tester/approver) still come from the project members.
        List<Map<String, Object>> projectMemberEnts = TestContext.withUserAndApp(
                TestContext.getRandomUserInRole('SS_PMO'), 'gko', () -> {
                    return TestHttp.getRql(PROJECT_MEMBER_URL, "in(project,(${parents.join(',')}))")
                })
        List<Map<String, Object>> targetProjectMembers = TestContext.withUserAndApp(
                TestContext.getRandomUserInRole('SS_PMO'), 'gko', () -> {
                    return TestHttp.getRql(PROJECT_MEMBER_URL, "eq(project,${parentItemCode})")
                })
        List<String> testUsers = PROJECT_ENTITY_BASE_TEST.testUsers()
        String user = TestContext.getRandomUserInRole('SS_PMO')

        Map<String, Object> createdEntity = TestContext.withUserAndApp(user, 'gko') {
            String expectedDmsId = TestHttp.postDms('snapshot/InitDump/emptyDump.json')
            // Prefer members of the target project for role refs; fall back to the
            // ancestor-project member list when the project has no members.
            List<Map<String, Object>> projectMembers = targetProjectMembers ?: projectMemberEnts

            // analyst/solver/tester/approver reference gkoUserInfo, so the user must be
            // a project member configured with the matching role boolean in projectMemberConfig.
            String analystUser = randomMemberCodeWithRole(projectMembers, 'analyst', testUsers)
            String approverUser = randomMemberCodeWithRole(projectMembers, 'approver', testUsers)
            String solverUser = randomMemberCodeWithRole(projectMembers, 'solver', testUsers)
            String testerUser = randomMemberCodeWithRole(projectMembers, 'tester', testUsers)

            Map<String, Object> body = new LinkedHashMap<String, Object>([
                    name: taskName,
                    parentItem: parentItemCode,
                    analyst: analystUser,
                    approver: approverUser,
                    solver: solverUser,
                    tester: testerUser,
                    category: taskCategoryCode,
                    taskType: taskTypeCode,
                    // taskPriority is required - use hardcoded value since the snapshot may not
                    // have taskPriority entities; valid values are "high", "medium", "low", "critical"
                    taskPriority: 'high',
                    environment: environmentCode,
                    lob: lobCode,
                    startDate: LocalDate.now().minusDays(currentCount % DEFAULT_DAYS_BACK + 1).toString(),
                    dueDate: LocalDate.now().plusDays(currentCount % DEFAULT_DAYS_FORWARD + 1).toString(),
                    ranking: currentCount % MAX_RANKING,
                    // referentialRequest: "REF-${currentCount}",
                    commentNote: [
                            text: [
                                    content: [
                                            [type: 'text',
                                             value: "Test report - ${System.currentTimeMillis()}"],
                                    ],
                            ],
                            attachments: expectedDmsId
                                    ? [[docType: projectDocTypeCode, dmsId: expectedDmsId]]
                                    : [],
                    ],
                    controllingItems: [
                            [
                                    category: controllingCategoryCode,
                                    project: controllingProjectCode,
                                    weight: currentCount % WEIGHT_MOD,
                                    projectTag: projectTagCode,
                            ],
                    ],
            ])

            // Conditionally add project tags if a project tag code is available
            if (refData.projectTagCode) {
                body.projectTags = [refData.projectTagCode]
            }
            // parentMilestone is optional; resolve it from the web service in the
            // creating user's context so the reference is valid for that user.
            if (parentMilestoneOption != null) {
                String parentMilestoneCode = findProjectMilestoneCode(parentItemCode)
                if (parentMilestoneCode) {
                    body.parentMilestone = parentMilestoneCode
                }
            }
            Response project = TestHttp.createEntity(TASK_URL, body)
            String entityId = TestHttp.id(project)
            TestHttp.getEntityMap("${TASK_URL}${entityId}")
        }

        // Apply workflow actions to reach the target state.
        // For each action step, use a random role from the step's roles list to execute it.
        applyWorkflowActions(createdEntity, actionSteps, refData.waitReasonCode, targetState)

        LOG.info("Created Task #{} '{}' in state '{}'.", currentCount, taskName, targetState)
    }

    /** Holds all reference data fetched for the cartesian product; code lists are exposed via typed getters. */
    private static final class RefData {

        final List<Map<String, Object>> parentEntities
        final List<String> parentItemCodes
        final Map<String, List<String>> codes
        final String waitReasonCode
        final String projectTagCode
        /**
         * True when the parent project has at least one milestone. Milestones are not a
         * cartesian-product dimension: attaching one to every other task keeps both the
         * "with milestone" and "without milestone" variants covered without doubling the
         * number of created tasks (see runTaskForCombo).
         */
        final boolean parentMilestoneAvailable
        /**
         * Random sample (up to 2) of project environments assigned round-robin to tasks.
         */
        final List<String> environmentPool
        /**
         * Random sample (up to 2) of project Lob assigned round-robin to tasks.
         */
        final List<String> lobPool

        RefData(
                List<Map<String, Object>> parentEntities,
                List<String> parentItemCodes,
                Map<String, List<String>> codes,
                String waitReasonCode,
                String projectTagCode,
                boolean parentMilestoneAvailable,
                List<String> environmentPool,
                List<String> lobPool) {
            this.parentEntities = parentEntities
            this.parentItemCodes = parentItemCodes
            this.codes = codes
            this.waitReasonCode = waitReasonCode
            this.projectTagCode = projectTagCode
            this.parentMilestoneAvailable = parentMilestoneAvailable
            this.environmentPool = environmentPool
            this.lobPool = lobPool
        }

        List<String> getTaskCategoryList() {
            return codes['taskCategory']
        }

        List<String> getTaskTypeList() {
            return codes['taskType']
        }

        List<String> getTaskPriorityList() {
            return codes['taskPriority']
        }

        List<String> getEnvironmentList() {
            return codes['environment']
        }

        List<String> getLobList() {
            return codes['lob']
        }

        List<String> getNoteTypeList() {
            return codes['noteType']
        }

        List<String> getControllingCategoryList() {
            return codes['controllingCategory']
        }

        List<String> getControllingProjectList() {
            return codes['controllingProject']
        }

        List<String> getProjectTagList() {
            return codes['projectTag']
        }

        List<String> getProjectDocTypeList() {
            return codes['projectDocType']
        }

        List<String> getParentMilestoneList() {
            return codes['parentMilestone']
        }

    }

    private static RefData fetchRefData() {
        List<String> taskCategoryCodes = fetchCodes(TASK_CATEGORY_URL, 'limit(1)')
        List<Map<String, Object>> parentEntities = fetchEntities('/pm/project/',
                'limit(1)')
        List<String> parentItemCodes = parentEntities.code as List<String>
        List<String> taskPriorityCodes = fetchCodes(TASK_PRIORITY_URL, 'limit(1)')
        // environment and lob have a checkProjectMatch predicate (see TaskItemInterface):
        // the ref entity's 'project' must be in the task's project path. Fetch them
        // scoped to the parent project so the reference resolves, then keep only a random
        // sample of 2 of each. They are NOT cartesian-product dimensions (see runTaskForCombo):
        // they are assigned per task round-robin, so the sample adds variety without
        // multiplying the number of created tasks.
        List<String> environmentCodes = parentItemCodes
                ? fetchCodes(ENVIRONMENT_URL, "in(project,(${parentItemCodes.first()}))")
                : []
        List<String> lobCodes = parentItemCodes
                ? fetchCodes(LOB_URL, "in(project,(${parentItemCodes.first()}))")
                : []
        List<String> environmentPool = randomSample(environmentCodes, 2)
        List<String> lobPool = randomSample(lobCodes, 2)
        List<String> taskTypeCodes = fetchCodes(TASK_TYPE_URL, 'limit(1)')
        List<String> noteTypeCodes = fetchCodes(NOTE_TYPE_URL, 'limit(1)')
        List<String> controllingCategoryCodes = fetchCodes(CONTROLLING_CATEGORY_URL, 'limit(1)')
        List<String> controllingProjectCodes = fetchCodes(CONTROLLING_PROJECT_URL, 'limit(1)')
        List<String> projectTagCodes = fetchCodes(PROJECT_TAG_URL, 'limit(1)')
        List<String> projectDocTypeCodes = fetchCodes(PROJECT_DOC_TYPE_URL, 'limit(1)')
        List<String> waitReasonCodes = fetchCodes(WAIT_REASON_TYPE_URL, 'limit(1)')
        List<String> milestoneCodes = parentItemCodes
                ? fetchMilestoneCodesForProject(parentItemCodes.first())
                : []
        // parentMilestone is optional and is NOT a cartesian-product dimension: keeping it
        // as a single [null] entry avoids multiplying every workflow path by the milestone
        // variant. runTaskForCombo attaches a milestone to every other task instead, so both
        // "no milestone" and "with milestone" variants stay covered at half the task count.
        boolean parentMilestoneAvailable = !milestoneCodes.isEmpty()
        List<String> parentMilestoneOptions = [null]
        // projectTags and controllingItems.projectTag both reference the projectTag entity
        // (the former pm/free-tag entity was renamed to pm/project-tag).

        // For optional refs, fall back to [null] so the cartesian product still iterates once
        // even when no entities of that type exist in the snapshot.
        // taskPriority is required, so we must have at least one value.
        // environment and lob are single [null] dimensions here; the sampled pools
        // (environmentPool / lobPool) are assigned per task in runTaskForCombo.
        // Explicitly typed map so @CompileStatic matches RefData's Map<String, List<String>>
        // parameter (bare [null] literals would widen it to List<? extends Object>).
        Map<String, List<String>> codes = [
                taskCategory: withNullFallback(taskCategoryCodes),
                taskType: withNullFallback(taskTypeCodes),
                taskPriority: withNullFallback(taskPriorityCodes),
                environment: ([null] as List<String>),
                lob: ([null] as List<String>),
                noteType: withNullFallback(noteTypeCodes),
                controllingCategory: withNullFallback(controllingCategoryCodes),
                controllingProject: withNullFallback(controllingProjectCodes),
                projectTag: withNullFallback(projectTagCodes),
                projectDocType: withNullFallback(projectDocTypeCodes),
                parentMilestone: parentMilestoneOptions,
        ]
        return new RefData(parentEntities, parentItemCodes, codes,
                waitReasonCodes ? waitReasonCodes.first() : null,
                projectTagCodes ? projectTagCodes.first() : null,
                parentMilestoneAvailable,
                environmentPool,
                lobPool)
    }

    /**
     * Returns up to {@code n} randomly selected items from the given codes list.
     * Used to keep only a small, non-deterministic sample of environment / lob values
     * so the construction test exercises some variety without creating excessive data.
     */
    private static List<String> randomSample(List<String> codes, int n) {
        if (codes == null || codes.isEmpty()) {
            return []
        }
        List<String> copy = new ArrayList<String>(codes)
        Collections.shuffle(copy, RANDOM)
        return copy.subList(0, Math.min(n, copy.size())) as List<String>
    }

    /**
     * Returns the code list as-is, or a single-null list when empty, so the cartesian
     * product still iterates once for optional references.
     */
    private static List<String> withNullFallback(List<String> codes) {
        return codes.empty ? [null] : codes
    }

    private static List<TaskCombo> allCombinations(RefData refData) {
        return [
                TASK_WORKFLOW_STATES,
                refData.parentItemCodes,
                refData.taskCategoryList,
                refData.taskTypeList,
                refData.taskPriorityList,
                refData.environmentList,
                refData.lobList,
                refData.noteTypeList,
                refData.controllingCategoryList,
                refData.controllingProjectList,
                refData.projectTagList,
                refData.projectDocTypeList,
                refData.parentMilestoneList,
        ].combinations().collect { List<Object> combo -> TaskCombo.from(combo) }
    }

    private static List<String> fetchMilestoneCodesForProject(String parentItemCode) {
        if (!parentItemCode) {
            return []
        }
        // Let the web service filter by workflow state; do not rely on the
        // response shape of the calculated workflow property.
        List<Map<String, Object>> milestones = fetchEntities(MILESTONE_URL, 'workflow.state=inProgress')
        return milestones.findAll { Map<String, Object> milestone ->
            refCode(milestone.parentProject) == parentItemCode
        }.collect { Map<String, Object> milestone -> milestone.code as String }
    }

    /**
     * Resolves an in-progress milestone of the given project from the web service
     * using the current TestContext user. Called inside the creating user's
     * context so the reference is visible/valid for that user.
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

    /**
     * Selects a user code for the given role from project members whose matching role
     * boolean is set, validating that the user code is a valid gkoUserInfo code (from
     * {@code testUsers()}). Falls back to the first valid test user if no project member
     * matches the role with a valid user code.
     */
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
            return roleUserCodes[RANDOM.nextInt(roleUserCodes.size())]
        }
        return validUserCodes ? validUserCodes.first() : null
    }

    private static void applyWorkflowActions(Map<String, Object> createdEntity,
                                             List<ActionStep> actionSteps,
                                             String waitReasonCode,
                                             String targetState) {
        actionSteps.each { ActionStep step ->
            String actionName = step.action
            List<String> stepRoles = step.roles

            // Pick a random role for this action
            String execRole = stepRoles[RANDOM.nextInt(stepRoles.size())]
            List<String> usersInRole = PROJECT_ENTITY_BASE_TEST.entityRolesUsers(createdEntity, [execRole])
            String user = TestContext.randomUser(usersInRole)

            Map<String, Object> actionData = [:]
            if (actionName == 'wait') {
                if (!waitReasonCode) {
                    throw new IllegalStateException(
                            "Cannot run 'wait' action: no wait-reason-type available in the snapshot")
                }
                actionData.waitingFor = waitReasonCode
                actionData.reasonToWaitNote = [
                        text: [content: [[type: 'text', value: "Waiting reason for ${createdEntity.name}"]]],
                ]
            }
            if (actionName == 'complete') {
                TestContext.withUserAndApp(user, 'gko', () -> {
                    TestHttp.updateEntity(TASK_URL + createdEntity.code,
                            [
  //                                  environment: null, //test remove the environment
                                    workTimeNote: [
                                    text     : [content: [[type: 'text', value: "Work log for ${createdEntity.name}"]]],
                                    workHours: 'PT1H',
                                    workDate : LocalDate.now().toString(),
                            ],
                             solutionNote: [
                                     text: [content: [[type: 'text', value: "Solution for ${createdEntity.name}"]]],
                             ]
                            ])
                })
            }

            TestContext.withUserAndApp(user, 'gko', () -> {
                TestHttp.multiUpdateEntity(TASK_URL, [new TestHttp.MultiUpdateOp(
                        op: TestHttp.MultiOperation.update,
                        id: createdEntity.code,
                        action: actionName,
                        data: actionData,
                )])
            })
        }
    }

    private static List<String> fetchCodes(String url, String rql = '') {
        return TestContext.withUserAndApp(TestContext.getRandomUserInRole('SS_PMO'), 'gko', () -> {
            List<Map<String, Object>> response = TestHttp.getRql(url, rql)
            response.collect { Map<String, Object> entry -> entry.code as String }
        })
    }

    private static List<Map<String, Object>> fetchEntities(String url, String rql = '') {
        return TestContext.withUserAndApp(TestContext.getRandomUserInRole('SS_PMO'), 'gko', () -> {
            return TestHttp.getRql(url, rql)
        })
    }

}

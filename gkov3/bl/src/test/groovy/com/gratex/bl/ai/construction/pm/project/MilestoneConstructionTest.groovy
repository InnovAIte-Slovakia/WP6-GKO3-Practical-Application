// Modified by AI Kilo Code 7.4.22-gratex-016, used model gti-litellm/deepseek-v4.1-flash: estimate workHours/totalWorkHours are now durations (ISO-8601)
// Modified by AI Kilo Code 7.4.22-gratex-016, used model deepseek-v4.1-flash: @BeforeAll setup wrapped in TestContext.withUserAndApp (base test init kept outside)
// Generated/modified by AI Kilo Code 7.4.22-gratex-016, used model gti-litellm/deepseek-v4-flash
// Modified by AI Kilo Code 7.4.22-gratex-016, used model gti-litellm/deepseek-v4-flash: construction tests grouped into baseUrl-prefix subpackages (iso/pm/brq/common)
// Modified by AI Kilo Code 7.4.22-gratex-016, used model deepseek-v4.1-flash: aligned construction body with current metadata
// Modified by AI Kilo Code 7.4.22-gratex-016, used model deepseek-v4.1-flash: parent milestones under a project and use project-member users (a global-role user such as sd.director cannot see projects they are not a member of); load projectMemberConstructionDump so project members exist
// Modified by AI Kilo Code 7.8.1-gratex-019, used model litellm/deepseek-v4.1-flash: resolve the estimate split role scoped to the parent project and create the milestone as a project admin member so the security-filtered projectRole ref is visible
package com.gratex.bl.ai.construction.pm.project

import com.gratex.bl.common.ProjectEntityTestBase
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
 * Construction test for milestone entity.
 *
 * Milestones are non-project project items: the init rule requires a {@code parentItem}, and
 * the project hierarchy allows a milestone to be parented by a project (class type PRJ) or by
 * another milestone (class type MIL). This test creates milestone entities in all workflow
 * states under an in-progress project from the project-member construction dump.
 *
 * Project access is membership based: a user holding a global role (for example
 * {@code sd.director} with IS_SLADIRECTOR) cannot even read a project they are not a member
 * of, so the creating user and the workflow-action users are resolved through
 * {@code @projectMember}/{@code @projectAdmin} for the selected parent project instead of
 * through the global application roles.
 */
@CompileStatic
class MilestoneConstructionTest {

    private static final ProjectEntityTestBase PROJECT_ENTITY_BASE_TEST = new ProjectEntityTestBase()

    private static final String ENTITY_URL = '/pm/milestone/'
    private static final String PROJECT_URL = '/pm/project/'
    private static final String PROJECT_ROLE_URL = '/pm/project-role/'
    private static final String PROJECT_DOC_TYPE_URL = '/pm/project-doc-type/'

    private static final String ROLE_SS_PMO = 'SS_PMO'
    private static final String APP_GKO = 'gko'

    // Milestone write permissions are project-scoped: the creating user must be a project
    // admin member of the parent project so the security-filtered projectRole reference in
    // estimate.split[].role is visible (a plain member may not be able to read project roles,
    // which surfaces as REFERENCE_NOT_FOUND). SS_PMO is only a last-resort fallback.
    private static final List<String> CREATE_ROLES = ['@projectAdmin']
    private static final List<String> ACTION_ROLES = ['@projectAdmin', '@projectMember', ROLE_SS_PMO]

    // Global roles from the milestone controller that are allowed to write the entity.
    private static final List<String> WRITE_ROLES = [
            ROLE_SS_PMO, 'IS_SLADIRECTOR', 'ALL_MEMBER', 'IS_SLAMEMBER', 'IS_SLAHEAD',
    ]

    private static final List<Map<String, Object>> ENTITY_WORKFLOW_STATES = new ArrayList<Map<String, Object>>([
            [state: 'canceled', actions: [
                    [action: 'cancel', roles: ACTION_ROLES],
            ]],
            [state: 'waiting', actions: [
                    [action: 'wait', roles: ACTION_ROLES],
            ]],
            [state: 'completed', actions: [
                    [action: 'complete', roles: ACTION_ROLES],
            ]],
            [state: 'inProgress', actions: [
                    [action: 'wait', roles: ACTION_ROLES],
                    [action: 'backToWork', roles: ACTION_ROLES],
            ]],
            [state: 'inProgress', actions: [
                    [action: 'complete', roles: ACTION_ROLES],
                    [action: 'backToWork', roles: ACTION_ROLES],
            ]],
    ])

    private static final Logger LOG = LoggerFactory.getLogger(MilestoneConstructionTest)

    @BeforeAll
    static void snapshotLoad() {
        PROJECT_ENTITY_BASE_TEST.init()
        TestContext.withUserAndApp(TestContext.getRandomUserInRole(ROLE_SS_PMO), APP_GKO, () -> {
            File snapshotRoot = PROJECT_ENTITY_BASE_TEST.getSnapshotRoot(ProjectMemberConstructionTest)
            File sqlFile = new File(snapshotRoot, 'projectMemberConstructionDump.sql')
            TestSnapshot.reloadTables(sqlFile)

            TestHttp.post('/cache/release', null, [:])
        })
    }

    @AfterAll
    static void snapshotSave() {
        if (!PROJECT_ENTITY_BASE_TEST.allTestRun()) {
            return
        }
        TestContext.withUserAndApp(TestContext.getRandomUserInRole(ROLE_SS_PMO), APP_GKO, () -> {
            File snapshotRoot = PROJECT_ENTITY_BASE_TEST.getSnapshotRoot(MilestoneConstructionTest)
            TestSnapshot.exportSql(new File(snapshotRoot, 'milestoneConstructionDump.sql'))
            TestSnapshot.exportJson(new File(snapshotRoot, 'milestoneConstructionDump.json'))
        })
    }

    @Test
    void generateEntities() {
        List<Map<String, Object>> parentProjects = fetchEntities(PROJECT_URL, 'workflow.state=inProgress&limit(1)')
        if (!parentProjects) {
            parentProjects = fetchEntities(PROJECT_URL, 'limit(1)')
        }
        if (!parentProjects) {
            LOG.warn('No project found in snapshot. Skipping milestone creation.')
            return
        }

        Map<String, Object> parentProject = parentProjects.first()
        String parentItemCode = parentProject.code as String

        // The estimate split role must belong to the same project as the milestone, otherwise
        // the security-scoped reference validation reports REFERENCE_NOT_FOUND. Keep only a
        // role whose project field matches the milestone's parent project.
        List<Map<String, Object>> projectRoles = fetchEntities(PROJECT_ROLE_URL, "eq(project,${parentItemCode})")
        String projectRoleCode = projectRoleCodeFor(projectRoles, parentItemCode)
        List<String> projectDocTypeCodes = fetchCodes(PROJECT_DOC_TYPE_URL, 'limit(1)')

        Map<String, Object> refData = new HashMap<String, Object>([
                projectRoleCode   : projectRoleCode,
                projectDocTypeCode: projectDocTypeCodes ? projectDocTypeCodes.first() : null,
        ])

        AtomicInteger entityCounter = new AtomicInteger(0)

        ENTITY_WORKFLOW_STATES.each { wfEntry ->
            Map<String, Object> wfEntryMap = wfEntry as Map<String, Object>
            String targetState = wfEntryMap.state as String
            List<Map<String, Object>> actionSteps = wfEntryMap.actions as List<Map<String, Object>>

            int currentCount = entityCounter.incrementAndGet()

            String user = TestContext.randomUser(eligibleUsers(parentProject, CREATE_ROLES))

            Map<String, Object> body = entityBody(parentItemCode, refData)

            Map createdEntity = TestContext.withUserAndApp(user, APP_GKO, () -> {
                Response entity = TestHttp.createEntity(ENTITY_URL, body)
                String entityId = TestHttp.id(entity)
                TestHttp.getEntityMap("${ENTITY_URL}${entityId}")
            })

            applyWorkflowActions(createdEntity, actionSteps)

            LOG.info("Created Entity #{} in state '{}' under project '{}'.",
                    currentCount, targetState, parentItemCode)
        }
    }

    private static Map<String, Object> entityBody(String parentItemCode, Map<String, Object> refData = [:]) {
        String projectRoleCode = refData.projectRoleCode as String
        String projectDocTypeCode = refData.projectDocTypeCode as String

        String dmsId = TestContext.withUserAndApp(
                TestContext.getRandomUserInRole(ROLE_SS_PMO), APP_GKO,
                () -> { return TestHttp.postDms('snapshot/InitDump/emptyDump.json') })

        Map<String, Object> body = new LinkedHashMap<String, Object>([
                name        : "Milestone-${System.currentTimeMillis()}",
                parentItem  : parentItemCode,
                startDate   : LocalDate.now(),
                dueDate     : LocalDate.now().plusDays(365),
                commentNote : [
                        attachments: (dmsId && projectDocTypeCode)
                                ? [[docType: projectDocTypeCode, dmsId: dmsId] as Map<String, String>]
                                : [],
                ],
                estimate    : [
                        dueDate        : LocalDate.now().plusDays(365),
                        split          : (projectRoleCode)
                                ? [[role: projectRoleCode, workHours: 'PT8H'] as Map<String, Object>]
                                : [],
                        totalWorkHours : 'PT8H',
                ],
        ])

        return body
    }

    private static void applyWorkflowActions(Map createdEntity, List<Map<String, Object>> actionSteps) {
        actionSteps.each { stepMap ->
            String actionName = stepMap.action as String
            List<String> stepRoles = stepMap.roles as List<String>

            String execRole = stepRoles[ThreadLocalRandom.current().nextInt(stepRoles.size())]
            String actionUser = TestContext.randomUser(eligibleUsers(createdEntity, [execRole]))

            TestContext.withUserAndApp(actionUser, APP_GKO, () -> {
                TestHttp.updateWorkflowEntity("${ENTITY_URL}${createdEntity.code}", actionName, [:])
            })
        }
    }

    /**
     * Resolves users for the given token roles and keeps only those that hold a global
     * milestone write role. This prevents picking a project member that can read the project
     * but cannot write the entity, and prevents picking a global-role user (for example
     * {@code sd.director}) that is not a member of the parent project at all.
     */
    private static List<String> eligibleUsers(Map entity, List<String> roleTokens) {
        Set<String> candidates = new LinkedHashSet<String>()
        roleTokens.each { String role ->
            candidates.addAll(PROJECT_ENTITY_BASE_TEST.entityRolesUsers(entity, [role]))
        }

        Set<String> writeUsers = new LinkedHashSet<String>()
        WRITE_ROLES.each { String role ->
            writeUsers.addAll(PROJECT_ENTITY_BASE_TEST.entityRolesUsers(null, [role]))
        }

        List<String> eligible = new ArrayList<String>(candidates.findAll { String login -> writeUsers.contains(login) })
        if (eligible) {
            return eligible
        }

        // Fall back to the global PM office role, which can administer every project.
        return new ArrayList<String>(
                PROJECT_ENTITY_BASE_TEST.entityRolesUsers(null, [ROLE_SS_PMO]))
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
     * Returns the code of the first project role whose {@code project} ref points to
     * {@code projectCode}, or {@code null} when the project has no such role. This guards
     * against the RQL project filter not being applied and keeps the estimate split role
     * in the same project as the milestone.
     */
    private static String projectRoleCodeFor(List<Map<String, Object>> roles, String projectCode) {
        for (Map<String, Object> role : roles) {
            Object project = role['project']
            String roleProject
            if (project instanceof Map) {
                roleProject = ((Map) project)['code'] as String
            } else {
                roleProject = project as String
            }
            if (roleProject == projectCode) {
                return role['code'] as String
            }
        }
        return null
    }

}

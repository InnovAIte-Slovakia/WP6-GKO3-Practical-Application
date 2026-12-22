// Modified by AI Kilo Code 7.4.22-gratex-016, used model deepseek-v4.1-flash: @BeforeAll setup wrapped in TestContext.withUserAndApp (base test init kept outside)
// Generated/modified by AI Kilo Code 7.4.22-gratex-016, used model gti-litellm/deepseek-v4-flash
package com.gratex.bl.ai.scenario

import static org.junit.jupiter.api.Assertions.assertEquals

import com.gratex.bl.common.ProjectEntityTestBase
import com.gratex.bl.test.TestContext
import com.gratex.bl.test.TestHttp
import com.gratex.bl.test.TestSnapshot
import groovy.transform.CompileStatic
import io.restassured.response.Response
import org.junit.jupiter.api.BeforeAll
import org.junit.jupiter.api.Test
import org.slf4j.Logger
import org.slf4j.LoggerFactory

/**
 * Scenario test: create slaChr and update its properties
 *  1. Create slaChr in initial state
 *  2. Call register action (initial → registered)
 *  3. Set solver on slaChr
 */
@CompileStatic
class SlaChrUpdateProperty {

    private static final ProjectEntityTestBase PROJECT_ENTITY_BASE_TEST = new ProjectEntityTestBase()
    private static final Logger LOG = LoggerFactory.getLogger(SlaChrUpdateProperty)

    private static final String PROJECT_URL = '/pm/project/'
    private static final String PROJECT_MEMBER_URL = '/pm/project-member/'
    private static final String PROJECT_LOB_URL = '/pm/project-lob/'
    private static final String SLA_CHR_URL = '/pm/sla-chr/'

    private static final String ROLE_SS_PMO = 'SS_PMO'
    private static final String ROLE_IS_SLAMEMBER = 'IS_SLAMEMBER'
    private static final String APP_GKO = 'gko'
    private static final String COMMENT_TYPE = 'comment'

    @BeforeAll
    static void snapshotLoad() {
        PROJECT_ENTITY_BASE_TEST.init()
        TestContext.withUserAndApp(TestContext.getRandomUserInRole(ROLE_SS_PMO), APP_GKO, () -> {
            File sqlFile = new File(PROJECT_ENTITY_BASE_TEST.getSnapshotRoot('ProjectMemberConstructionTest'),
                    'projectMemberConstructionDump.sql')
            TestSnapshot.reloadTables(sqlFile)
            TestHttp.post('/cache/release', null, [:])
        })
    }

    @Test
    void slaChrTaskApprovalScenario() {
        // ── Step 1: Find a project from the snapshot ──────────────────────────────
        List<Map<String, Object>> projects = TestContext.withUserAndApp(
                TestContext.getRandomUserInRole(ROLE_SS_PMO), APP_GKO, () -> {
            TestHttp.getRql(PROJECT_URL, null)
        })
        assert !projects.empty, 'No projects found in snapshot – run ProjectEntitiesConstructionTest first'
        String projectCode = projects.first().code as String
        LOG.info('Using project: {}', projectCode)

        // ── Step 2: Resolve project members (solver, domainExpert) ────────────────
        List<Map<String, Object>> projectMembers = TestContext.withUserAndApp(
                TestContext.getRandomUserInRole(ROLE_SS_PMO), APP_GKO, () -> {
            TestHttp.getRql(PROJECT_MEMBER_URL, "eq(project,${projectCode})")
        })
        assert !projectMembers.empty, "No project members found for project ${projectCode}"
        String solverUser = (projectMembers.find { member -> member.solver as boolean }?.user as Map)?.code as String
        // ProjectMember has no domainExpert flag – SLA domain expert is the analyst member
        String domainExpertUser =
                (projectMembers.find { member -> member.analyst as boolean }?.user as Map)?.code as String
        // Fall back to first member if no role-specific user found
        solverUser = solverUser ?: ((projectMembers.first().user as Map)?.code as String)
        domainExpertUser = domainExpertUser ?: ((projectMembers.first().user as Map)?.code as String)
        LOG.info('Resolved solverUser: {}, domainExpertUser: {}', solverUser, domainExpertUser)

        // ── Step 3: Create slaChr (initial state) ─────────────────────────────────
        String slaChrId = TestContext.withUserAndApp(
                TestContext.getRandomUserInRole(ROLE_IS_SLAMEMBER), APP_GKO, () -> {
            Map<String, Object> body = [
                    name        : 'SlaChr Task Scenario Test',
                    parentItem  : projectCode,
                    solver      : solverUser,
                    domainExpert: domainExpertUser,
            ] as Map<String, Object>
            Response response = TestHttp.createEntity(SLA_CHR_URL, body)
            TestHttp.id(response)
        })
        assert slaChrId, 'SlaChr creation failed'
        LOG.info('Created slaChr: {}', slaChrId)

        Map<String, Object> slaChr = TestContext.withUserAndApp(
                TestContext.getRandomUserInRole(ROLE_IS_SLAMEMBER), APP_GKO, () -> {
            TestHttp.getEntityMap("${SLA_CHR_URL}${slaChrId}")
        })
        String slaChrState = ((slaChr.workflow as Map)?.state as Map)?.code as String
        assertEquals('initial', slaChrState, 'SlaChr should be in initial state after creation')

        // ── Step 4: Accept slaChr (register → registered) ────────────────────────
        String lobCode = TestContext.withUserAndApp(
                TestContext.getRandomUserInRole(ROLE_SS_PMO), APP_GKO, () -> {
            List<Map<String, Object>> lobs = TestHttp.getRql(PROJECT_LOB_URL, 'limit(1)')
            assert !lobs.empty, 'No project LOBs found in snapshot'
            lobs.first().code as String
        })
        LOG.info('Using lob: {}', lobCode)
        TestContext.withUserAndApp(TestContext.getRandomUserInRole(ROLE_IS_SLAMEMBER), APP_GKO, () -> {
            Map<String, Object> updateBody = [
                    supervisor            : (projectMembers.first().user as Map)?.code as String,
                    lob                   : lobCode,
                    serviceDescriptionNote: [type: COMMENT_TYPE,
                                             text: [
                                                     content: [
                                                             [type: COMMENT_TYPE, value: 'poznamocka']
                                                     ]
                                             ]],
                    serviceType           : 'SOS',
                    stepsToReproduceNote  : [type: COMMENT_TYPE,
                                             text: [
                                                     content: [
                                                             [type: COMMENT_TYPE, value: 'kroky']
                                                     ]
                                             ]],
            ] as Map<String, Object>
            TestHttp.updateWorkflowEntity("${SLA_CHR_URL}${slaChrId}", 'register', updateBody)
        })
        slaChr = TestContext.withUserAndApp(TestContext.getRandomUserInRole(ROLE_IS_SLAMEMBER), APP_GKO, () -> {
            TestHttp.getEntityMap("${SLA_CHR_URL}${slaChrId}")
        })
        slaChrState = ((slaChr.workflow as Map)?.state as Map)?.code as String
        assertEquals('registered', slaChrState, 'SlaChr should be in registered state after register action')
        LOG.info('SlaChr accepted (registered)')

        // ── Step 5: Set solver on slaChr ──────────────────────────────────────────
        TestContext.withUserAndApp(TestContext.getRandomUserInRole(ROLE_IS_SLAMEMBER), APP_GKO, () -> {
            TestHttp.updateEntity("${SLA_CHR_URL}${slaChrId}", [solver: solverUser])
        })
        slaChr = TestContext.withUserAndApp(TestContext.getRandomUserInRole(ROLE_SS_PMO), APP_GKO, () -> {
            TestHttp.getEntityMap("${SLA_CHR_URL}${slaChrId}")
        })
        String slaChrSolver = (slaChr.solver as Map)?.code as String
        assertEquals(solverUser, slaChrSolver, 'SlaChr solver should be set')
        LOG.info('SlaChr solver set to: {}', solverUser)
    }

}

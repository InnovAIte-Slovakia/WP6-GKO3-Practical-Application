// Modified by AI Kilo Code 7.4.22-gratex-016, used model deepseek-v4.1-flash: @BeforeAll setup wrapped in TestContext.withUserAndApp (base test init kept outside)
// Generated/modified by AI Kilo Code 7.4.22-gratex-016, used model gti-litellm/deepseek-v4-flash
package com.gratex.bl.ai.scenario

import com.gratex.bl.ai.construction.pm.project.ProjectMemberConstructionTest
import com.gratex.bl.common.TestBase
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
 * Scenario test: create slaChr and reach appraisalInProgress state
 *  1. Create slaChr in initial state
 *  2. Call register action → registered state
 *  3. Call appraisalToProgress action → appraisalInProgress state
 */
@CompileStatic
class SlaChrToAppraisalInProgressTest {

    private static final TestBase BASE_TEST = new TestBase()
    private static final Logger LOG = LoggerFactory.getLogger(SlaChrToAppraisalInProgressTest)

    private static final String SLA_CHR_URL = '/pm/sla-chr/'
    private static final String PROJECT_URL = '/pm/project/'
    private static final String PROJ_MEM_URL = '/pm/project-member/'
    private static final String PROJECT_LOB_URL = '/pm/project-lob/'

    @BeforeAll
    static void snapshotLoad() {
        BASE_TEST.init()
        TestContext.withUserAndApp(TestContext.getRandomUserInRole('SS_PMO'), 'gko', () -> {
            File sqlFile = new File(BASE_TEST.getSnapshotRoot(ProjectMemberConstructionTest),
                    'projectMemberConstructionDump.sql')
            TestSnapshot.reloadTables(sqlFile)
            TestHttp.post('/cache/release', null, [:])
        })
    }

    @Test
    void testSlaChrToAppraisalInProgress() {
        List<Map<String, Object>> projects = TestContext.withUserAndApp(
                TestContext.getRandomUserInRole('IS_SLAMEMBER'), 'gko', () -> {
            TestHttp.getRql(PROJECT_URL, 'slaProject=true')
        })
        assert !projects.empty, 'No SLA project found in snapshot'
        String projectCode = projects[0].code as String
        LOG.info('Using project: {}', projectCode)
        List<Map<String, Object>> members = TestContext.withUserAndApp(
                TestContext.getRandomUserInRole('IS_SLAMEMBER'), 'gko', () -> {
            TestHttp.getRql(PROJ_MEM_URL, "project=${projectCode}&select(user.code)")
        })
        List<String> memberCodes = members.collect { member -> (member.user as Map).code as String } as List<String>
        String lobCode = TestContext.withUserAndApp(
                TestContext.getRandomUserInRole('SS_PMO'), 'gko', () -> {
            List<Map<String, Object>> lobs = TestHttp.getRql(PROJECT_LOB_URL, 'limit(1)')
            assert !lobs.empty, 'No project LOBs found in snapshot'
            lobs.first().code as String
        })
        LOG.info('Using lob: {}', lobCode)
        // ── Step 1: Create slaChr in initial state ───────────────────────────────
        Map<String, Object> body = [
                name                  : 'Test SLA Chr - Scenario Test',
                solver                : memberCodes[0],
                domainExpert          : memberCodes[1],
                supervisor            : memberCodes[2],
                lob                   : lobCode,
                parentItem            : projectCode,
        ] as Map<String, Object>
        Response slaChrEntity = TestContext.withUserAndApp(
                TestContext.getRandomUserInRole('IS_SLAMEMBER'), 'gko', () -> {
            TestHttp.createEntity(SLA_CHR_URL, body)
        })
        String slaChrId = TestHttp.id(slaChrEntity)
        // Verify initial state
        Map<String, Object> slaChr = TestContext.withUserAndApp(
                TestContext.getRandomUserInRole('IS_SLAMEMBER'), 'gko', () -> {
            TestHttp.getEntityMap("${SLA_CHR_URL}${slaChrId}")
        })
        assert ((slaChr.workflow as Map)?.state as Map)?.code == 'initial',
                'SlaChr should be in initial state after creation'

        // ── Step 2: Register slaChr (initial → registered) ───────────────────────
        TestContext.withUserAndApp(
                TestContext.getRandomUserInRole('IS_SLAMEMBER'), 'gko', () -> {
            Map<String, Object> updateBody = [
                    serviceDescriptionNote : [type: 'comment',
                                              text: [
                                                      content: [
                                                              [type: 'comment', value: 'poznamocka']
                                                      ]
                                              ]],
                    serviceType: 'SOS',
                    stepsToReproduceNote: [type: 'comment',
                                           text: [
                                                   content: [
                                                           [type: 'comment', value: 'kroky']
                                                   ]
                                           ]],
            ] as Map<String, Object>
            TestHttp.updateWorkflowEntity("${SLA_CHR_URL}${slaChrId}", 'register', updateBody)
        })

        // Verify registered state
        slaChr = TestContext.withUserAndApp(
                TestContext.getRandomUserInRole('IS_SLAMEMBER'), 'gko', () -> {
            TestHttp.getEntityMap("${SLA_CHR_URL}${slaChrId}")
        })
        assert ((slaChr.workflow as Map)?.state as Map)?.code == 'registered',
                'SlaChr should be in registered state after register action'

        // ── Step 3: Move to appraisalInProgress (registered → appraisalInProgress) ─
        TestContext.withUserAndApp(
                TestContext.getRandomUserInRole('IS_SLAMEMBER'), 'gko', () -> {
            TestHttp.updateWorkflowEntity("${SLA_CHR_URL}${slaChrId}", 'appraisalToProgress', [:])
        })

        // Verify appraisalInProgress state
        slaChr = TestContext.withUserAndApp(
                TestContext.getRandomUserInRole('IS_SLAMEMBER'), 'gko', () -> {
            TestHttp.getEntityMap("${SLA_CHR_URL}${slaChrId}")
        })
        assert ((slaChr.workflow as Map)?.state as Map)?.code == 'appraisalInProgress',
                'SlaChr should be in appraisalInProgress state after appraisalToProgress action'

        LOG.info('Successfully created slaChr {} and reached appraisalInProgress state', slaChrId)
    }

}

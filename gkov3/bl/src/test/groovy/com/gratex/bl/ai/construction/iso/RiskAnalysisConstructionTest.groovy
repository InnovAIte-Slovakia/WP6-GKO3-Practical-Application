// Modified by AI Kilo Code 7.4.22-gratex-016, used model deepseek-v4.1-flash: @BeforeAll setup wrapped in TestContext.withUserAndApp (base test init kept outside)
// Generated/modified by AI Kilo Code 7.4.22-gratex-016, used model laguna-s-2.1
// Modified by AI Kilo Code 7.4.22-gratex-016, used model gti-litellm/deepseek-v4-flash: construction tests grouped into baseUrl-prefix subpackages (iso/pm/brq/common)
// Modified by AI Kilo Code 7.4.22-gratex-016, used model gti-litellm/deepseek-v4-flash: entity body aligned with riskAnalysis metadata (note = {text} only, no note type/attachments)
package com.gratex.bl.ai.construction.iso

import com.gratex.bl.common.TestBase
import com.gratex.bl.init.InitDump
import com.gratex.bl.test.TestContext
import com.gratex.bl.test.TestHttp
import com.gratex.bl.test.TestSnapshot
import groovy.transform.CompileStatic
import io.restassured.response.Response
import org.junit.jupiter.api.AfterAll
import org.junit.jupiter.api.BeforeAll
import org.junit.jupiter.api.Test

import java.time.LocalDateTime
import java.util.concurrent.ThreadLocalRandom
import java.util.concurrent.atomic.AtomicInteger
import org.slf4j.Logger
import org.slf4j.LoggerFactory

/**
 * Construction test for RiskAnalysis — keep this Javadoc directly above the class annotation.
 * See the header comment of the skeleton for adaptation instructions; remove it when done.
 */
@CompileStatic
class RiskAnalysisConstructionTest {

    private static final TestBase BASE_TEST = new TestBase()

    private static final String ENTITY_URL = '/iso/risk-analysis/'

    private static final String ROLE_ISO_TEAM = 'ISO_TEAM'
    private static final String APP_GKO = 'gko'
    private static final String ACTION_CLOSE = 'close'

    private static final List<Map<String, Object>> ENTITY_WORKFLOW_STATES = new ArrayList<Map<String, Object>>([
            [state: 'initial', actions: []],
            [state: 'closed', actions: [
                    [action: ACTION_CLOSE, roles: [ROLE_ISO_TEAM], writableByRole: [:]],
            ]],
    ])

    private static final Logger LOG = LoggerFactory.getLogger(RiskAnalysisConstructionTest)

    @BeforeAll
    static void snapshotLoad() {
        BASE_TEST.init()
        TestContext.withUserAndApp(TestContext.getRandomUserInRole(ROLE_ISO_TEAM), APP_GKO, () -> {
            File sqlFile = new File(BASE_TEST.getSnapshotRoot(InitDump), 'emptyDump.sql')
            TestSnapshot.reloadTables(sqlFile)

            TestHttp.post('/cache/release', null, [:])
        })
    }

    @AfterAll
    static void snapshotSave() {
        if (!BASE_TEST.allTestRun()) {
            return
        }
        TestContext.withUserAndApp(TestContext.getRandomUserInRole(ROLE_ISO_TEAM), APP_GKO, () -> {
            File snapshotRoot = BASE_TEST.getSnapshotRoot(RiskAnalysisConstructionTest)
            TestSnapshot.exportSql(new File(snapshotRoot, 'riskAnalysisConstructionDump.sql'))
            TestSnapshot.exportJson(new File(snapshotRoot, 'riskAnalysisConstructionDump.json'))
        })
    }

    @Test
    void generateEntities() {
        List<String> impactScoreCodes = fetchCodes('/iso/risk-impact-score/', 'limit(1)')
        List<String> probabilityScoreCodes = fetchCodes('/iso/risk-probability-score/', 'limit(1)')
        List<String> riskCodes = fetchCodes('/iso/risk/', 'limit(1)')
        List<String> riskScoreCodes = fetchCodes('/iso/risk-score/', 'limit(1)')
        List<String> riskStrategyCodes = fetchCodes('/iso/risk-strategy/', 'limit(1)')

        String impactScoreCode = impactScoreCodes ? impactScoreCodes.first() : null
        String probabilityScoreCode = probabilityScoreCodes ? probabilityScoreCodes.first() : null
        String riskCode = riskCodes ? riskCodes.first() : null
        String riskScoreCode = riskScoreCodes ? riskScoreCodes.first() : null
        String riskStrategyCode = riskStrategyCodes ? riskStrategyCodes.first() : null

        Map<String, Object> refData = new HashMap<String, Object>([
                impactScoreCode    : impactScoreCode,
                probabilityScoreCode: probabilityScoreCode,
                riskCode           : riskCode,
                riskScoreCode      : riskScoreCode,
                riskStrategyCode   : riskStrategyCode,
        ])

        AtomicInteger entityCounter = new AtomicInteger(0)

        ENTITY_WORKFLOW_STATES.each { wfEntry ->
            Map<String, Object> wfEntryMap = wfEntry as Map<String, Object>
            String targetState = wfEntryMap.state as String
            List<Map<String, Object>> actionSteps = wfEntryMap.actions as List<Map<String, Object>>

            int currentCount = entityCounter.incrementAndGet()

            List<String> usersInRole = BASE_TEST.entityRolesUsers(null, [ROLE_ISO_TEAM])
            String user = TestContext.randomUser(usersInRole)

            Map<String, Object> body = entityBody(refData)

            Map createdEntity = TestContext.withUserAndApp(user, APP_GKO, () -> {
                Response entity = TestHttp.createEntity(ENTITY_URL, body)
                String entityId = TestHttp.id(entity)
                TestHttp.getEntityMap("${ENTITY_URL}${entityId}")
            })

            applyWorkflowActions(createdEntity, actionSteps)

            LOG.info("Created Entity #{} in state '{}'.", currentCount, targetState)
        }
    }

    private static Map<String, Object> entityBody(Map<String, Object> refData = [:]) {
        String impactScoreCode = refData.impactScoreCode as String
        String probabilityScoreCode = refData.probabilityScoreCode as String
        String riskCode = refData.riskCode as String
        String riskScoreCode = refData.riskScoreCode as String
        String riskStrategyCode = refData.riskStrategyCode as String

        List<Map<String, Object>> risks = []
        if (riskCode) {
            Map<String, Object> riskEntry = new LinkedHashMap<String, Object>([
                    code             : 'RISK-' + ThreadLocalRandom.current().nextInt(1000),
                    risk             : riskCode,
                    impactScore      : impactScoreCode,
                    probabilityScore : probabilityScoreCode,
                    score            : riskScoreCode,
                    strategy         : riskStrategyCode,
            ])
            risks << riskEntry
        }

        return new LinkedHashMap<String, Object>([
                name       : 'Risk Analysis ' + ThreadLocalRandom.current().nextInt(10000),
                validFrom  : LocalDateTime.now(),
                note       : [
                        text: [
                                content: [
                                        [type: 'text', value: "Test note - ${System.currentTimeMillis()}"],
                                ],
                        ],
                ],
                risks      : risks,
        ])
    }

    private static void applyWorkflowActions(Map createdEntity, List<Map<String, Object>> actionSteps) {
        actionSteps.each { stepMap ->
            String actionName = stepMap.action as String
            List<String> stepRoles = stepMap.roles as List<String>
            Map<String, List<String>> writableByRole = stepMap.writableByRole as Map<String, List<String>>

            String execRole = stepRoles[ThreadLocalRandom.current().nextInt(stepRoles.size())]
            List<String> usersInRole = BASE_TEST.entityRolesUsers(createdEntity, [execRole])
            String actionUser = TestContext.randomUser(usersInRole)

            TestContext.withUserAndApp(actionUser, APP_GKO, () -> {
                TestHttp.updateWorkflowEntity("${ENTITY_URL}${createdEntity.code}", actionName, [:])

                List<String> newProps = writableByRole?.get(execRole) ?: []
                if (newProps) {
                    Map<String, Object> updateBody = [:]
                    if (updateBody) {
                        TestHttp.updateEntity("${ENTITY_URL}${createdEntity.code}", updateBody)
                    }
                }
            })
        }
    }

    private static List<String> fetchCodes(String url, String rql = '') {
        return TestContext.withUserAndApp(TestContext.getRandomUserInRole(ROLE_ISO_TEAM), APP_GKO, () -> {
            List<Map<String, Object>> response = TestHttp.getRql(url, rql)
            response.collect { Map<String, Object> entry -> entry.code as String }
        })
    }

}

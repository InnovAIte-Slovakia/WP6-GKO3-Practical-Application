// Modified by AI Kilo Code 7.4.22-gratex-016, used model deepseek-v4.1-flash: @BeforeAll setup wrapped in TestContext.withUserAndApp (base test init kept outside)
// Generated/modified by AI Kilo Code 7.4.22-gratex-016, used model gti-litellm/deepseek-v4-flash
// Modified by AI Kilo Code 7.4.22-gratex-016, used model gti-litellm/deepseek-v4-flash: construction tests grouped into baseUrl-prefix subpackages (iso/pm/brq/common)
// Modified by AI Kilo Code 7.4.22-gratex-016, used model gti-litellm/deepseek-v4-flash: entity body aligned with resultingAction metadata (description/note/solution = {text} only, no type/attachments)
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

import java.util.concurrent.ThreadLocalRandom
import java.util.concurrent.atomic.AtomicInteger
import org.slf4j.Logger
import org.slf4j.LoggerFactory

/**
 * Construction test for ResultingAction entity.
 * Creates entities in all workflow states using all available reference data.
 */
@CompileStatic
class ResultingActionConstructionTest {

    private static final TestBase BASE_TEST = new TestBase()

    private static final String ENTITY_URL = '/iso/resulting-action/'

    private static final String ROLE_ISO_TEAM = 'ISO_TEAM'
    private static final String APP_GKO = 'gko'

    private static final List<Map<String, Object>> ENTITY_WORKFLOW_STATES = new ArrayList<Map<String, Object>>([
            [state: 'initial', actions: []],
            [state: 'approved', actions: [
                    [action: 'approve', roles: [ROLE_ISO_TEAM], writableByRole: [:]],
            ]],
            [state: 'inProgress', actions: [
                    [action: 'approve', roles: [ROLE_ISO_TEAM], writableByRole: [:]],
                    [action: 'setToProgess', roles: [ROLE_ISO_TEAM], writableByRole: [:]],
            ]],
            [state: 'inProgress', actions: [
                    [action: 'approve', roles: [ROLE_ISO_TEAM], writableByRole: [:]],
                    [action: 'setToProgess', roles: [ROLE_ISO_TEAM], writableByRole: [:]],
                    [action: 'reviewTheEffectiveness', roles: [ROLE_ISO_TEAM], writableByRole: [:]],
                    [action: 'reprocess', roles: [ROLE_ISO_TEAM], writableByRole: [:]],
            ]],
            [state: 'effectivenessReview', actions: [
                    [action: 'approve', roles: [ROLE_ISO_TEAM], writableByRole: [:]],
                    [action: 'setToProgess', roles: [ROLE_ISO_TEAM], writableByRole: [:]],
                    [action: 'reviewTheEffectiveness', roles: [ROLE_ISO_TEAM], writableByRole: [:]],
            ]],
            [state: 'closed', actions: [
                    [action: 'approve', roles: [ROLE_ISO_TEAM], writableByRole: [:]],
                    [action: 'setToProgess', roles: [ROLE_ISO_TEAM], writableByRole: [:]],
                    [action: 'reviewTheEffectiveness', roles: [ROLE_ISO_TEAM], writableByRole: [:]],
                    [action: 'close', roles: [ROLE_ISO_TEAM], writableByRole: [:]],
            ]],
            [state: 'canceled', actions: [
                    [action: 'approve', roles: [ROLE_ISO_TEAM], writableByRole: [:]],
                    [action: 'cancel', roles: [ROLE_ISO_TEAM], writableByRole: [:]],
            ]],
            [state: 'canceled', actions: [
                    [action: 'approve', roles: [ROLE_ISO_TEAM], writableByRole: [:]],
                    [action: 'setToProgess', roles: [ROLE_ISO_TEAM], writableByRole: [:]],
                    [action: 'cancel', roles: [ROLE_ISO_TEAM], writableByRole: [:]],
            ]],
            [state: 'canceled', actions: [
                    [action: 'cancel', roles: [ROLE_ISO_TEAM], writableByRole: [:]],
            ]],
            [state: 'canceled', actions: [
                    [action: 'approve', roles: [ROLE_ISO_TEAM], writableByRole: [:]],
                    [action: 'setToProgess', roles: [ROLE_ISO_TEAM], writableByRole: [:]],
                    [action: 'reviewTheEffectiveness', roles: [ROLE_ISO_TEAM], writableByRole: [:]],
                    [action: 'cancel', roles: [ROLE_ISO_TEAM], writableByRole: [:]],
            ]],
    ])

    private static final Logger LOG = LoggerFactory.getLogger(ResultingActionConstructionTest)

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
            File snapshotRoot = BASE_TEST.getSnapshotRoot(ResultingActionConstructionTest)
            TestSnapshot.exportSql(new File(snapshotRoot, 'entityConstructionDump.sql'))
            TestSnapshot.exportJson(new File(snapshotRoot, 'entityConstructionDump.json'))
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
        return new LinkedHashMap<String, Object>([
                name: "Resulting Action ${System.currentTimeMillis()}",
                type: refData.typeCode ?: null,
                source: refData.sourceCode ?: null,
                finding: refData.findingCode ?: null,
                incident: refData.incidentCode ?: null,
                opportunity: refData.opportunityCode ?: null,
                opportunityManagementPlan: refData.opportunityManagementPlanCode ?: null,
                riskManagementPlan: refData.riskManagementPlanCode ?: null,
                riskMeasure: refData.riskMeasureCode ?: null,
                actionApprovedBy: refData.actionApprovedByCode ?: null,
                proposalCreator: refData.proposalCreatorCode ?: null,
                solver: refData.solverCode ?: null,
                solutionCheckedBy: refData.solutionCheckedByCode ?: null,
                description: [
                        text: [
                                content: [
                                        [type: 'text', value: "Test note (description) - ${System.currentTimeMillis()}"],
                                ],
                        ],
                ],
                note: [
                        text: [
                                content: [
                                        [type: 'text', value: "Test note (note) - ${System.currentTimeMillis()}"],
                                ],
                        ],
                ],
                solution: [
                        text: [
                                content: [
                                        [type: 'text', value: "Test note (solution) - ${System.currentTimeMillis()}"],
                                ],
                        ],
                ],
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

    private static Map<String, Object> loadRefData() {
        Map<String, String> codes = fetchFirstCodes([
                finding                   : '/iso/finding/',
                incident                  : '/iso/incident/',
                opportunity               : '/iso/opportunity/',
                opportunityManagementPlan : '/iso/opportunity-management-plan/',
                riskManagementPlan        : '/iso/risk-management-plan/',
                riskMeasure               : '/iso/risk-measure/',
                source                    : '/iso/source/',
                type                      : '/iso/resulting-action-type/',
        ])

        String defaultUserCode = firstOrNull(BASE_TEST.testUsers())

        return new HashMap<String, Object>([
                actionApprovedByCode         : defaultUserCode,
                findingCode                  : codes['finding'],
                incidentCode                 : codes['incident'],
                opportunityCode              : codes['opportunity'],
                opportunityManagementPlanCode: codes['opportunityManagementPlan'],
                proposalCreatorCode          : defaultUserCode,
                riskManagementPlanCode       : codes['riskManagementPlan'],
                riskMeasureCode              : codes['riskMeasure'],
                solutionCheckedByCode        : defaultUserCode,
                solverCode                   : defaultUserCode,
                sourceCode                   : codes['source'],
                typeCode                     : codes['type'],
        ])
    }

    private static String firstOrNull(List<String> codes) {
        return codes ? codes.first() : null
    }

    private static Map<String, String> fetchFirstCodes(Map<String, String> urlByKey) {
        Map<String, String> result = [:]
        urlByKey.keySet().each { String key ->
            result.put(key, firstOrNull(fetchCodes(urlByKey.get(key), 'limit(1)')))
        }
        return result
    }

    private static List<String> fetchCodes(String url, String rql = '') {
        return TestContext.withUserAndApp(TestContext.getRandomUserInRole(ROLE_ISO_TEAM), APP_GKO, () -> {
            List<Map<String, Object>> response = TestHttp.getRql(url, rql)
            response.collect { Map<String, Object> entry -> entry.code as String }
        })
    }

}

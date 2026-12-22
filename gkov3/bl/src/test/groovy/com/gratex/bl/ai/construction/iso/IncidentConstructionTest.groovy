// Modified by AI Kilo Code 7.4.22-gratex-016, used model deepseek-v4.1-flash: @BeforeAll setup wrapped in TestContext.withUserAndApp (base test init kept outside)
// Generated/modified by AI Kilo Code 7.4.22-gratex-016, used model gti-litellm/minimax-m2.5
// Modified by AI Kilo Code 7.4.22-gratex-016, used model gti-litellm/deepseek-v4-flash: construction tests grouped into baseUrl-prefix subpackages (iso/pm/brq/common)
// Modified by AI Kilo Code 7.4.22-gratex-016, used model gti-litellm/deepseek-v4-flash: entity body aligned with incident metadata (note = {text} only, no note type/attachments)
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
 * Construction test for Incident entity - creates entities in all workflow states
 * (initial, analysed, closed) with various reference property combinations.
 */
@CompileStatic
class IncidentConstructionTest {

    private static final TestBase BASE_TEST = new TestBase()

    private static final String ENTITY_URL = '/iso/incident/'
    private static final String IMPORTANCE_URL = '/iso/importance/'
    private static final String INCIDENT_CATEGORY_URL = '/iso/incident-category/'
    private static final String SOURCE_URL = '/iso/source/'
    private static final String TYPE_OF_INCIDENT_URL = '/iso/type-of-incident/'

    private static final String ROLE_ISO_TEAM = 'ISO_TEAM'
    private static final String APP_GKO = 'gko'

    private static final List<Map<String, Object>> ENTITY_WORKFLOW_STATES = new ArrayList<Map<String, Object>>([
            [state: 'initial', actions: []],
            [state: 'analysed', actions: [
                    [action: 'analyse', roles: [ROLE_ISO_TEAM], writableByRole: [:]],
            ]],
            [state: 'closed', actions: [
                    [action: 'analyse', roles: [ROLE_ISO_TEAM], writableByRole: [:]],
                    [action: 'close', roles: [ROLE_ISO_TEAM], writableByRole: [:]],
            ]],
    ])

    private static final Logger LOG = LoggerFactory.getLogger(IncidentConstructionTest)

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
            File snapshotRoot = BASE_TEST.getSnapshotRoot(IncidentConstructionTest)
            TestSnapshot.exportSql(new File(snapshotRoot, 'incidentConstructionDump.sql'))
            TestSnapshot.exportJson(new File(snapshotRoot, 'incidentConstructionDump.json'))
        })
    }

    @Test
    void generateEntities() {
        List<String> importanceCodes = fetchCodes(IMPORTANCE_URL, 'limit(1)')
        List<String> incidentCategoryCodes = fetchCodes(INCIDENT_CATEGORY_URL, 'limit(1)')
        List<String> sourceCodes = fetchCodes(SOURCE_URL, 'limit(1)')
        List<String> typeOfIncidentCodes = fetchCodes(TYPE_OF_INCIDENT_URL, 'limit(1)')
        List<String> ownerCodes = BASE_TEST.testUsers()

        Map<String, Object> refData = new HashMap<>([
                importanceCode       : importanceCodes ? importanceCodes.first() : null,
                incidentCategoryCode : incidentCategoryCodes ? incidentCategoryCodes.first() : null,
                sourceCode           : sourceCodes ? sourceCodes.first() : null,
                typeOfIncidentCode   : typeOfIncidentCodes ? typeOfIncidentCodes.first() : null,
                ownerCode            : ownerCodes ? ownerCodes.first() : null,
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
        return new LinkedHashMap<String, Object>([
                name             : "Incident-${System.currentTimeMillis()}",
                dateOfIncident   : LocalDateTime.now(),
                accidentEnd      : LocalDateTime.now().plusDays(365),
                place            : 'Test Place',
                reason           : 'Test Reason',
                transitionToNormal : LocalDateTime.now().plusDays(250),
                importance       : refData.importanceCode ?: null,
                incidentCategory : refData.incidentCategoryCode ?: null,
                source           : refData.sourceCode ?: null,
                typeOfIncident   : refData.typeOfIncidentCode ?: null,
                owner            : refData.ownerCode ?: null,
                note             : [
                        text: [
                                content: [
                                        [type: 'text', value: "Test note - ${System.currentTimeMillis()}"],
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
        return TestContext.withUserAndApp(TestContext.getRandomUserInRole(ROLE_ISO_TEAM), APP_GKO, () -> {
            List<Map<String, Object>> response = TestHttp.getRql(url, rql)
            response.collect { Map<String, Object> entry -> entry.code as String }
        })
    }

}

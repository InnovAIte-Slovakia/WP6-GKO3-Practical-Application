// Modified by AI Kilo Code 7.4.22-gratex-016, used model deepseek-v4.1-flash: @BeforeAll setup wrapped in TestContext.withUserAndApp (base test init kept outside)
// Generated/modified by AI Kilo Code 7.4.22-gratex-016, used model gti-litellm/deepseek-v4-flash
// Modified by AI Kilo Code 7.4.22-gratex-016, used model gti-litellm/deepseek-v4-flash: construction tests grouped into baseUrl-prefix subpackages (iso/pm/brq/common)
// Modified by AI Kilo Code 7.4.22-gratex-016, used model gti-litellm/deepseek-v4-flash: entity body aligned with finding metadata (note = {text} only, no note type/attachments)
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
 * Construction test for finding — keep this Javadoc directly above the class annotation.
 * See the header comment of the skeleton for adaptation instructions; remove it when done.
 */
@CompileStatic
class FindingConstructionTest {

    private static final TestBase BASE_TEST = new TestBase()

    private static final String ENTITY_URL = '/iso/finding/'

    private static final String AUDIT_URL = '/iso/audit/'

    private static final String ROLE_ISO_TEAM = 'ISO_TEAM'
    private static final String APP_GKO = 'gko'

    private static final List<Map<String, Object>> ENTITY_WORKFLOW_STATES = new ArrayList<Map<String, Object>>([
            [state: 'initial', actions: []],
            [state: 'active', actions: [
                    [action: 'activate', roles: [ROLE_ISO_TEAM], writableByRole: [:]],
            ]],
            [state: 'inactive', actions: [
                    [action: 'activate', roles: [ROLE_ISO_TEAM], writableByRole: [:]],
                    [action: 'deactivate', roles: [ROLE_ISO_TEAM], writableByRole: [:]],
            ]],
    ])

    private static final Logger LOG = LoggerFactory.getLogger(FindingConstructionTest)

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
            File snapshotRoot = BASE_TEST.getSnapshotRoot(FindingConstructionTest)
            TestSnapshot.exportSql(new File(snapshotRoot, 'findingConstructionDump.sql'))
            TestSnapshot.exportJson(new File(snapshotRoot, 'findingConstructionDump.json'))
        })
    }

    @Test
    void generateEntities() {
        List<String> auditCodes = fetchCodes(AUDIT_URL, 'limit(1)')
        List<String> userInfoCodes = BASE_TEST.testUsers()

        String auditCode = auditCodes ? auditCodes.first() : null
        String solverCode = userInfoCodes ? userInfoCodes.first() : null

        Map<String, Object> refData = new HashMap<>([
                auditCode     : auditCode,
                solverCode    : solverCode,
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
        String auditCode = refData.auditCode as String
        String solverCode = refData.solverCode as String

        return new LinkedHashMap<String, Object>([
                audit       : auditCode ?: null,
                name        : "Finding-${System.currentTimeMillis()}",
                note        : [
                        text: [
                                content: [
                                        [type: 'text', value: "Test note - ${System.currentTimeMillis()}"],
                                ],
                        ],
                ],
                solver      : solverCode ?: null,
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

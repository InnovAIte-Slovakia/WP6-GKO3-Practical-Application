// Modified by AI Kilo Code 7.4.22-gratex-016, used model deepseek-v4.1-flash: @BeforeAll setup wrapped in TestContext.withUserAndApp (base test init kept outside)
// Modified by AI Kilo Code 7.4.22-gratex-016, used model gti-litellm/deepseek-v4-flash: construction tests grouped into baseUrl-prefix subpackages (iso/pm/brq/common)
// Modified by AI Kilo Code 7.4.22-gratex-016, used model gti-litellm/deepseek-v4-flash: entity body aligned with audit metadata (schedule/report/certificate = {text} only, no note type/attachments)
// Generated/modified by AI, used model `laguna-s-2.1`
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
 * Construction test for audit — keep this Javadoc directly above the class annotation.
 * See the header comment of the skeleton for adaptation instructions; remove it when done.
 */
@CompileStatic
class AuditConstructionTest {

    private static final TestBase BASE_TEST = new TestBase()

    private static final String ENTITY_URL = '/iso/audit/'

    private static final String AUDIT_TYPE_URL = '/iso/audit-type/'
    private static final String AUDITED_STANDARDS_URL = '/iso/audited-standards/'

    private static final String ROLE_ISO_TEAM = 'ISO_TEAM'
    private static final String APP_GKO = 'gko'

    private static final List<Map<String, Object>> ENTITY_WORKFLOW_STATES = new ArrayList<Map<String, Object>>([
            [state: 'initial', actions: []],
            [state: 'approved', actions: [
                    [action: 'approve', roles: [ROLE_ISO_TEAM], writableByRole: [:]],
            ]],
            [state: 'canceled', actions: [
                    [action: 'approve', roles: [ROLE_ISO_TEAM], writableByRole: [:]],
                    [action: 'cancel', roles: [ROLE_ISO_TEAM], writableByRole: [:]],
            ]],
            [state: 'canceled', actions: [
                    [action: 'cancel', roles: [ROLE_ISO_TEAM], writableByRole: [:]],
            ]],
            [state: 'closed', actions: [
                    [action: 'approve', roles: [ROLE_ISO_TEAM], writableByRole: [:]],
                    [action: 'close', roles: [ROLE_ISO_TEAM], writableByRole: [:]],
            ]],
    ])

    private static final Logger LOG = LoggerFactory.getLogger(AuditConstructionTest)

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
            File snapshotRoot = BASE_TEST.getSnapshotRoot(AuditConstructionTest)
            TestSnapshot.exportSql(new File(snapshotRoot, 'auditConstructionDump.sql'))
            TestSnapshot.exportJson(new File(snapshotRoot, 'auditConstructionDump.json'))
        })
    }

    @Test
    void generateEntities() {
        List<String> auditTypeCodes = fetchCodes(AUDIT_TYPE_URL, 'limit(1)')
        List<String> auditedStandardsCodes = fetchCodes(AUDITED_STANDARDS_URL, 'limit(1)')
        List<String> userInfoCodes = BASE_TEST.testUsers()

        String auditTypeCode = auditTypeCodes ? auditTypeCodes.first() : null
        String auditedStandardsCode = auditedStandardsCodes ? auditedStandardsCodes.first() : null
        String leaderCode = userInfoCodes ? userInfoCodes.first() : null
        String processOwnerCode = userInfoCodes ? userInfoCodes.first() : null
        String teamMemberCode = userInfoCodes ? userInfoCodes.first() : null

        Map<String, Object> refData = new HashMap<>([
                auditTypeCode       : auditTypeCode,
                auditedStandardsCode: auditedStandardsCode,
                leaderCode          : leaderCode,
                processOwnerCode    : processOwnerCode,
                teamMemberCode      : teamMemberCode,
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
        String auditTypeCode = refData.auditTypeCode as String
        String auditedStandardsCode = refData.auditedStandardsCode as String
        String leaderCode = refData.leaderCode as String
        String processOwnerCode = refData.processOwnerCode as String
        String teamMemberCode = refData.teamMemberCode as String

        String noteText = "Test note - ${System.currentTimeMillis()}"

        return new LinkedHashMap<String, Object>([
                auditType         : auditTypeCode ?: null,
                auditedStandards  : auditedStandardsCode ?: null,
                auditors          : leaderCode ?: null,
                certificate       : [
                        text: [
                                content: [
                                        [type: 'text', value: "${noteText} (certificate)"],
                                ],
                        ],
                ],
                leader            : leaderCode ?: null,
                name              : "Audit-${System.currentTimeMillis()}",
                plannedEnd        : LocalDateTime.now().plusDays(30),
                plannedStart      : LocalDateTime.now(),
                processOwners     : processOwnerCode ? [processOwnerCode] : [],
                report            : [
                        text: [
                                content: [
                                        [type: 'text', value: "${noteText} (report)"],
                                ],
                        ],
                ],
                schedule          : [
                        text: [
                                content: [
                                        [type: 'text', value: "${noteText} (schedule)"],
                                ],
                        ],
                ],
                team              : teamMemberCode ? [teamMemberCode] : [],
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

// Generated/modified by AI, used model `laguna-s-2.1`
package com.gratex.bl.ai.construction.brq

import com.gratex.bl.common.RequestTestBase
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
 * Construction test for leave — keep this Javadoc directly above the class annotation.
 * See the header comment of the skeleton for adaptation instructions; remove it when done.
 */
@CompileStatic
class LeaveConstructionTest {

    private static final RequestTestBase REQUEST_BASE_TEST = new RequestTestBase()

    private static final String ENTITY_URL = '/brq/leave/'

    private static final String TEST_ROLE = 'ALL_MEMBER'
    private static final String TEST_APP = 'app'

    private static final List<Map<String, Object>> ENTITY_WORKFLOW_STATES = new ArrayList<Map<String, Object>>([
            [state: 'initial', actions: []],
            [state: 'inProgress', actions: [
                    [action: 'startWork', roles: ['SS_PMO'], writableByRole: [:]],
            ]],
            [state: 'approvedByPMO', actions: [
                    [action: 'startWork', roles: ['SS_PMO'], writableByRole: [:]],
                    [action: 'approve', roles: ['SS_PMO'], writableByRole: [:]],
            ]],
            [state: 'approved', actions: [
                    [action: 'approve', roles: ['SS_PMO', '@approver'], writableByRole: [:]],
            ]],
            [state: 'rejected', actions: [
                    [action: 'approve', roles: ['SS_PMO', '@approver'], writableByRole: [:]],
                    [action: 'reject', roles: ['SS_PMO', '@approver'], writableByRole: [:]],
            ]],
            [state: 'canceled', actions: [
                    [action: 'approve', roles: ['SS_PMO', '@approver'], writableByRole: [:]],
                    [action: 'cancel', roles: ['SS_PMO', '@approver'], writableByRole: [:]],
            ]],
    ])

    private static final Logger LOG = LoggerFactory.getLogger(LeaveConstructionTest)

    @BeforeAll
    static void snapshotLoad() {
        REQUEST_BASE_TEST.init()
        TestContext.withUserAndApp(TestContext.getRandomUserInRole(TEST_ROLE), TEST_APP, () -> {
            File snapshotRoot = REQUEST_BASE_TEST.getSnapshotRoot(LeaveConstructionTest)
            File sqlFile = new File(snapshotRoot, 'leaveConstructionDump.sql')
            TestSnapshot.reloadTables(sqlFile)

            TestHttp.post('/cache/release', null, [:])
        })
    }

    @AfterAll
    static void snapshotSave() {
        if (!REQUEST_BASE_TEST.allTestRun()) {
            return
        }
        TestContext.withUserAndApp(TestContext.getRandomUserInRole(TEST_ROLE), TEST_APP, () -> {
            File snapshotRoot = REQUEST_BASE_TEST.getSnapshotRoot(LeaveConstructionTest)
            TestSnapshot.exportSql(new File(snapshotRoot, 'leaveConstructionDump.sql'))
        })
    }

    @Test
    void generateEntities() {
        List<String> approverCodes = REQUEST_BASE_TEST.testUsers()
        List<String> deputyCodes = REQUEST_BASE_TEST.testUsers()
        List<String> requesterCodes = REQUEST_BASE_TEST.testUsers()

        List<String> approverList = approverCodes ?: [null]
        List<String> deputyList = deputyCodes ?: [null]
        List<String> requesterList = requesterCodes ?: [null]

        Map<String, Object> refData = new HashMap<>([
                approverCode: approverList.first(),
                deputyCode: deputyList.first(),
                requesterCode: requesterList.first(),
        ])

        AtomicInteger entityCounter = new AtomicInteger(0)

        ENTITY_WORKFLOW_STATES.each { wfEntry ->
            Map<String, Object> wfEntryMap = wfEntry as Map<String, Object>
            String targetState = wfEntryMap.state as String
            List<Map<String, Object>> actionSteps = wfEntryMap.actions as List<Map<String, Object>>

            int currentCount = entityCounter.incrementAndGet()

            List<String> usersInRole = REQUEST_BASE_TEST.entityRolesUsers(null, [TEST_ROLE])
            String user = TestContext.randomUser(usersInRole)

            Map<String, Object> body = entityBody(refData)

            Map createdEntity = TestContext.withUserAndApp(user, TEST_APP, () -> {
                Response entity = TestHttp.createEntity(ENTITY_URL, body)
                String entityId = TestHttp.id(entity)
                TestHttp.getEntityMap("${ENTITY_URL}${entityId}")
            })

            applyWorkflowActions(createdEntity, actionSteps)

            LOG.info("Created Entity #{} in state '{}'.", currentCount, targetState)
        }
    }

    /**
     * Composes the creation body for one entity. Set ALL properties here — required
     * identifier (name), every metadata-required property (often REFERENCES, e.g.
     * project.customer is a required ref to /pm/company/), and any entity-specific fields
     * (parentItem, startDate, dueDate, ranking, note). This keeps the whole body readable
     * in a single location, even for entities with many properties.
     *
     * CAUTION: a bare variable that is not a method parameter (e.g. referring to refData inside
     * a method that does not declare it) does NOT resolve under @CompileStatic and breaks the
     * build — so every fetched reference is read from the threaded refData parameter.
     */
    private static Map<String, Object> entityBody(Map<String, Object> refData = [:]) {
        LocalDate dateFrom = LocalDate.now().plusDays(1)
        LocalDate dateTo = LocalDate.now().plusDays(5)

        List<String> approverCode = refData.approverCode as List<String>
        List<String> deputyCode = refData.deputyCode as List<String>
        List<String> requesterCode = refData.requesterCode as List<String>

        return new LinkedHashMap<String, Object>([
                dateFrom: dateFrom,
                dateTo: dateTo,
                approvers: approverCode ?: null,
                deputies: deputyCode ?: null,
                requester: requesterCode ?: null,
                firstHalfDay: true,
                lastHalfDay: false,
        ])
    }

    /**
     * Applies the workflow action steps needed to reach the target state. For each action step,
     * picks a random role from the step's roles list to execute it, then sends an update payload
     * with any writable properties for that role. Extracted to keep generateEntities() small.
     */
    private static void applyWorkflowActions(Map createdEntity, List<Map<String, Object>> actionSteps) {
        actionSteps.each { stepMap ->
            String actionName = stepMap.action as String
            List<String> stepRoles = stepMap.roles as List<String>
            Map<String, List<String>> writableByRole = stepMap.writableByRole as Map<String, List<String>>

            String execRole = stepRoles[ThreadLocalRandom.current().nextInt(stepRoles.size())]
            List<String> usersInRole = REQUEST_BASE_TEST.entityRolesUsers(createdEntity, [execRole])
            String actionUser = TestContext.randomUser(usersInRole)

            TestContext.withUserAndApp(actionUser, TEST_APP, () -> {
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

}

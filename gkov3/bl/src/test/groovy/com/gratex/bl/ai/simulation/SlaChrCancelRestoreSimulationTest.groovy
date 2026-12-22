// Generated/modified by AI Kilo Code 7.4.22-gratex-016, used model gti-litellm/deepseek-v4.1-flash
package com.gratex.bl.ai.simulation

import static org.junit.jupiter.api.Assertions.assertEquals

import com.gratex.bl.common.ProjectEntityTestBase
import com.gratex.bl.test.TestContext
import com.gratex.bl.test.TestHttp
import com.gratex.bl.test.TestSnapshot
import groovy.transform.CompileStatic
import org.junit.jupiter.api.BeforeAll
import org.junit.jupiter.api.DisplayName
import org.junit.jupiter.api.Test
import org.slf4j.Logger
import org.slf4j.LoggerFactory

/**
 * Issue simulation: slaChr cancel sub-process round trip.
 *
 * Sequence under test (for every slaChr of the SlaChrConstructionTest dump that
 * allows a cancellation request):
 *
 *   state X --requestCancel--> cancelRequested --rejectCancel--> state X
 *
 * Expected behavior: {@code requestCancel} remembers the state it was started from
 * (cancelProcessEnterState) and {@code rejectCancel} restores exactly that state,
 * i.e. the slaChr ends where requestCancel started.
 *
 * Generated/modified by AI Kilo Code 7.4.22-gratex-016, used model gti-litellm/deepseek-v4.1-flash
 */
@CompileStatic
class SlaChrCancelRestoreSimulationTest {

    private static final ProjectEntityTestBase BASE_TEST = new ProjectEntityTestBase()
    private static final Logger LOG = LoggerFactory.getLogger(SlaChrCancelRestoreSimulationTest)

    private static final String ENTITY_URL = '/pm/sla-chr/'
    private static final String APP = 'gko'
    private static final String ROLE_IS_SLAMEMBER = 'IS_SLAMEMBER'

    // SlaChrWorkflow.globalActionsByState blocks requestCancel from these states, so the
    // dump entities sitting in them cannot start the cancel sub-process and are skipped.
    private static final List<String> CANCEL_BLOCKED_STATES = [
            'initial',
            'canceled',
            'serviceAccepted',
            'rejected',
            'cancelRequested',
            'freezeRequested',
    ]

    @BeforeAll
    static void loadSnapshot() {
        BASE_TEST.init()
        TestContext.withUserAndApp(TestContext.getRandomUserInRole(ROLE_IS_SLAMEMBER), APP, () -> {
            File sqlFile = new File(BASE_TEST.getSnapshotRoot('SlaChrConstructionTest'),
                    'slaChrConstructionDump.sql')
            TestSnapshot.reloadTables(sqlFile)
            TestHttp.post('/cache/release', null, [:])
        })
    }

    @Test
    @DisplayName('requestCancel -> rejectCancel restores the slaChr to the state where requestCancel started')
    void testRejectCancelRestoresOriginalState() {
        String user = TestContext.getRandomUserInRole(ROLE_IS_SLAMEMBER)
        LOG.info('Running cancel round-trip simulation as user {}', user)

        TestContext.withUserAndApp(user, APP, () -> {
            List<Map<String, Object>> entities = TestHttp.getRql(ENTITY_URL, 'limit(100)')
            List<Map<String, Object>> cancelableEntities = new ArrayList<Map<String, Object>>()
            for (Map<String, Object> entity : entities) {
                String state = stateCode(entity)
                if (state != null && !CANCEL_BLOCKED_STATES.contains(state)) {
                    cancelableEntities.add(entity)
                }
            }
            assert !cancelableEntities.isEmpty(),
                    'No slaChr allowing requestCancel found in the SlaChrConstructionTest dump'

            LOG.info('Simulating requestCancel -> rejectCancel on {} slaChr entities',
                    cancelableEntities.size())

            for (Map<String, Object> entity : cancelableEntities) {
                simulateCancelRoundTrip(entity.code as String)
            }
        })
    }

    private static void simulateCancelRoundTrip(String code) {
        String location = "${ENTITY_URL}${code}"

        Map<String, Object> before = TestHttp.getEntityMap(location)
        String originalState = stateCode(before)
        LOG.info('[{}] starting in state {}', code, originalState)

        TestHttp.updateWorkflowEntity(location, 'requestCancel',
                noteBody('cancelRequestNote', "Simulation request cancel note for ${code}"))
        Map<String, Object> requested = TestHttp.getEntityMap(location)
        String requestedState = stateCode(requested)
        assertEquals('cancelRequested', requestedState,
                "requestCancel should move slaChr ${code} to cancelRequested")
        LOG.info('[{}] requestCancel moved to {} (remembered pre-cancel state {})',
                code, requestedState, requested.get('cancelProcessEnterState'))

        TestHttp.updateWorkflowEntity(location, 'rejectCancel',
                noteBody('cancelRejectionNote', "Simulation reject cancel note for ${code}"))
        Map<String, Object> restored = TestHttp.getEntityMap(location)
        String restoredState = stateCode(restored)

        assertEquals(originalState, restoredState,
                "BUG: rejectCancel must return slaChr ${code} to the state where requestCancel " +
                        "started (${originalState}) but it ended in ${restoredState}")
        assert !restored.get('cancelProcessEnterState'),
                "cancelProcessEnterState must be cleared after rejectCancel for slaChr ${code}"
        LOG.info('[{}] rejectCancel restored state {}', code, restoredState)
    }

    private static Map<String, Object> noteBody(String property, String text) {
        Map<String, Object> body = new LinkedHashMap<String, Object>()
        body.put(property, [
                text: [
                        content: [[type: 'text', value: text]],
                ],
        ] as Map<String, Object>)
        return body
    }

    private static String stateCode(Map<String, Object> entity) {
        Object workflow = entity.get('workflow')
        if (!(workflow instanceof Map)) {
            return null
        }
        Object state = ((Map) workflow).get('state')
        if (!(state instanceof Map)) {
            return null
        }
        return ((Map) state).get('code') as String
    }
}

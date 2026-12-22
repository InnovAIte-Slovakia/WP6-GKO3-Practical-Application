// Generated/modified by AI Kilo Code 7.8.27, used model litellm/deepseek-v4.1-flash
package com.gratex.bl.ai.scenario

import com.gratex.bl.common.TestBase
import com.gratex.bl.init.InitDump
import com.gratex.bl.test.TestContext
import com.gratex.bl.test.TestHttp
import com.gratex.bl.test.TestSnapshot
import groovy.transform.CompileStatic
import io.restassured.response.Response
import org.junit.jupiter.api.BeforeAll
import org.junit.jupiter.api.Test
import org.slf4j.Logger
import org.slf4j.LoggerFactory

import static org.junit.jupiter.api.Assertions.assertEquals
import static org.junit.jupiter.api.Assertions.assertFalse
import static org.junit.jupiter.api.Assertions.assertNotNull
import static org.junit.jupiter.api.Assertions.assertTrue

/**
 * Scenario test for the SD approver resolution of purchase requests.
 *
 * When the requester belongs to division SD, active users with the IS_ITSGDIRECTOR or
 * IS_ITSG_HEAD role are added to the approvers and can approve the request. Requesters from
 * other divisions do not get these approvers and the IS role user cannot approve their request.
 */
@CompileStatic
class PurchaseSdApproversScenarioTest extends TestBase {

    private static final Logger LOG = LoggerFactory.getLogger(PurchaseSdApproversScenarioTest)

    private static final String APP = 'gko'
    private static final String SYSTEM_USER = 'ss.pmo'
    private static final String SD_USER = 'ss.pmo'
    private static final String SBD_USER = 'bdm.head'
    private static final String IS_ROLE_USER = 'is.itsgdirector'

    private static final String PURCHASE_URL = '/brq/purchase/'
    private static final String PURCHASE_TYPE_URL = '/brq/purchase-type/'

    @BeforeAll
    static void snapshotLoad() {
        init()
        TestContext.withUserAndApp(SYSTEM_USER, APP, () -> {
            File sqlFile = new File(getSnapshotRoot(InitDump), 'emptyDump.sql')
            TestSnapshot.reloadTables(sqlFile)
            TestHttp.post('/cache/release', null, [:])
        })
    }

    @Test
    void sdRequesterGetsIsRoleApproversAndTheyCanApprove() {
        String roleUserCode = userCode(IS_ROLE_USER)
        assertNotNull(roleUserCode, "No user code found for ${IS_ROLE_USER}")

        String entityId = createPurchase(SD_USER)
        Map<String, Object> created = readAs(SD_USER, entityId)
        List<String> approverCodes = refCodes(created.approvers)

        assertTrue(approverCodes.contains(roleUserCode),
                "SD purchase approvers ${approverCodes} must contain IS role user ${roleUserCode}")
        LOG.info('SD purchase {} approvers: {}', entityId, approverCodes)

        TestContext.withUserAndApp(IS_ROLE_USER, APP, () -> {
            TestHttp.updateWorkflowEntity(PURCHASE_URL + entityId, 'approve', [:])
        })

        Map<String, Object> approved = readAs(SD_USER, entityId)
        assertEquals('approved', stateOf(approved), 'SD purchase must be approved by the IS role user')
        LOG.info('Approved SD purchase {} as {}', entityId, IS_ROLE_USER)
    }

    @Test
    void nonSdRequesterDoesNotGetIsRoleApprovers() {
        String roleUserCode = userCode(IS_ROLE_USER)
        assertNotNull(roleUserCode, "No user code found for ${IS_ROLE_USER}")

        String entityId = createPurchase(SBD_USER)
        Map<String, Object> created = readAs(SBD_USER, entityId)
        List<String> approverCodes = refCodes(created.approvers)

        assertFalse(approverCodes.contains(roleUserCode),
                "Non-SD purchase approvers ${approverCodes} must not contain IS role user ${roleUserCode}")
        LOG.info('Non-SD purchase {} approvers: {}', entityId, approverCodes)

        TestContext.withUserAndApp(IS_ROLE_USER, APP, () -> {
            TestHttp.updateWorkflowEntity(PURCHASE_URL + entityId, 'approve', [:], 403)
        })
    }

    private static String createPurchase(String requesterLogin) {
        String purchaseType = firstCode(PURCHASE_TYPE_URL)

        Map<String, Object> body = [
                name        : "SD purchase test ${System.currentTimeMillis()}",
                purchaseType: purchaseType,
                approvers   : [],
        ] as Map<String, Object>

        String entityId = TestContext.withUserAndApp(requesterLogin, APP, () -> {
            Response response = TestHttp.createEntity(PURCHASE_URL, body)
            return TestHttp.id(response)
        })
        assertNotNull(entityId, 'Purchase creation failed')
        return entityId
    }

    private static Map<String, Object> readAs(String login, String entityId) {
        return TestContext.withUserAndApp(login, APP, () -> {
            TestHttp.getEntityMap(PURCHASE_URL + entityId)
        })
    }

    private static String userCode(String login) {
        List<String> codes = TestContext.withUserAndApp(login, APP, () -> {
            TestContext.getUserCodes([login])
        })
        assertTrue(codes && !codes.isEmpty(), "No user code found for ${login}")
        return codes.first()
    }

    private static String firstCode(String url) {
        return TestContext.withUserAndApp(SYSTEM_USER, APP, () -> {
            List<Map<String, Object>> entities = TestHttp.getRql(url, 'limit(1)')
            return entities ? entities.first().code as String : null
        })
    }

    private static String stateOf(Map<String, Object> entity) {
        return ((entity.workflow as Map)?.state as Map)?.code as String
    }

    private static List<String> refCodes(Object value) {
        if (!(value instanceof Collection)) {
            return []
        }
        return ((Collection) value)
                .collect { Object item -> refCode(item) }
                .findAll { String code -> code != null } as List<String>
    }

    private static String refCode(Object value) {
        if (value instanceof Map) {
            return (value as Map).get('code') as String
        }
        return value == null ? null : value.toString()
    }
}

// Modified by AI Kilo Code 7.4.22-gratex-016, used model deepseek-v4.1-flash: @BeforeAll setup wrapped in TestContext.withUserAndApp (base test init kept outside)
// Generated/modified by AI Kilo Code 7.4.22-gratex-016, used model laguna-s-2.1
// Modified by AI Kilo Code 7.4.22-gratex-016, used model gti-litellm/deepseek-v4-flash: construction tests grouped into baseUrl-prefix subpackages (iso/pm/brq/common)
// Modified by AI Kilo Code 7.4.22-gratex-016, used model deepseek-v4.1-flash: fixed null storeType handling
// Modified by AI Kilo Code 7.4.22-gratex-016, used model deepseek-v4.1-flash: use the real approver/administrator designated by the store type instead of leaving them unset
package com.gratex.bl.ai.construction.brq

import com.gratex.bl.common.RequestTestBase
import com.gratex.bl.init.InitDump
import com.gratex.bl.test.TestContext
import com.gratex.bl.test.TestHttp
import com.gratex.bl.test.TestSnapshot
import groovy.transform.CompileStatic
import io.restassured.response.Response
import org.junit.jupiter.api.AfterAll
import org.junit.jupiter.api.BeforeAll
import org.junit.jupiter.api.Test

import java.util.concurrent.atomic.AtomicInteger
import org.slf4j.Logger
import org.slf4j.LoggerFactory

/**
 * Construction test for informationStore.
 * Creates informationStore entities with various storeType references.
 */
@CompileStatic
class InformationStoreConstructionTest {

    private static final RequestTestBase REQUEST_BASE_TEST = new RequestTestBase()

    private static final String ENTITY_URL = '/brq/information-store/'
    private static final String STORE_TYPE_URL = '/brq/information-store-type/'

    private static final String ROLE_SS_PMO = 'SS_PMO'
    private static final String APP_GKO = 'gko'

    private static final Logger LOG = LoggerFactory.getLogger(InformationStoreConstructionTest)

    @BeforeAll
    static void snapshotLoad() {
        REQUEST_BASE_TEST.init()
        TestContext.withUserAndApp(TestContext.getRandomUserInRole(ROLE_SS_PMO), APP_GKO, () -> {
            File sqlFile = new File(REQUEST_BASE_TEST.getSnapshotRoot(InitDump), 'emptyDump.sql')
            TestSnapshot.reloadTables(sqlFile)

            TestHttp.post('/cache/release', null, [:])
        })
    }

    @AfterAll
    static void snapshotSave() {
        if (!REQUEST_BASE_TEST.allTestRun()) {
            return
        }
        TestContext.withUserAndApp(TestContext.getRandomUserInRole(ROLE_SS_PMO), APP_GKO, () -> {
            File snapshotRoot = REQUEST_BASE_TEST.getSnapshotRoot(InformationStoreConstructionTest)
            TestSnapshot.exportSql(new File(snapshotRoot, 'informationStoreConstructionDump.sql'))
            TestSnapshot.exportJson(new File(snapshotRoot, 'informationStoreConstructionDump.json'))
        })
    }

    @Test
    void generateEntities() {
        List<Map<String, Object>> storeTypeEntities = fetchEntities(STORE_TYPE_URL)

        List<Map<String, Object>> storeTypeList = storeTypeEntities.empty
                ? new ArrayList<Map<String, Object>>([new LinkedHashMap<String, Object>([code: null])])
                : storeTypeEntities

        List<String> createRoles = [ROLE_SS_PMO]

        AtomicInteger entityCounter = new AtomicInteger(0)

        storeTypeList.each { storeTypeEntity ->
            Map<String, Object> storeType = storeTypeEntity as Map<String, Object>
            int currentCount = entityCounter.incrementAndGet()

            List<String> usersInRole = REQUEST_BASE_TEST.entityRolesUsers(null, createRoles)
            String user = TestContext.randomUser(usersInRole)

            Map<String, Object> body = entityBody(storeType)

            TestContext.withUserAndApp(user, APP_GKO, () -> {
                Response entity = TestHttp.createEntity(ENTITY_URL, body)
                String entityId = TestHttp.id(entity)
                TestHttp.getEntityMap("${ENTITY_URL}${entityId}")
            })

            LOG.info("Created InformationStore #{} for storeType '{}' (approver '{}', administrator '{}').",
                    currentCount, storeType['code'], body.approver, body.administrator)
        }
    }

    private static Map<String, Object> entityBody(Map<String, Object> storeType) {
        String storeTypeCode = storeType['code'] as String
        // The store type designates who approves and administers stores of that category;
        // copy those real contacts instead of leaving the store without them.
        String approver = storeType['approver'] as String
        String administrator = storeType['administrator'] as String

        return new LinkedHashMap<String, Object>([
                name         : "InformationStore_${System.currentTimeMillis()}",
                storeType    : storeTypeCode ?: null,
                approver     : approver ?: null,
                administrator: administrator ?: null,
                disabled     : Boolean.TRUE,
        ])
    }

    private static List<Map<String, Object>> fetchEntities(String url, String rql = '') {
        return TestContext.withUserAndApp(TestContext.getRandomUserInRole(ROLE_SS_PMO), APP_GKO, () -> {
            TestHttp.getRql(url, rql)
        })
    }

}

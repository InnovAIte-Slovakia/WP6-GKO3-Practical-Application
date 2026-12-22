// Modified by AI Kilo Code 7.4.22-gratex-016, used model deepseek-v4.1-flash: @BeforeAll setup wrapped in TestContext.withUserAndApp (base test init kept outside)
// Modified by AI Kilo Code 7.4.22-gratex-016, used model gti-litellm/deepseek-v4-flash: construction tests grouped into baseUrl-prefix subpackages (iso/pm/brq/common)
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

import java.util.concurrent.atomic.AtomicInteger
import org.slf4j.Logger
import org.slf4j.LoggerFactory

/**
 * Construction test for InformationStoreType — keep this Javadoc directly above the class annotation.
 * See the header comment of the skeleton for adaptation instructions; remove it when done.
 */
@CompileStatic
class InformationStoreTypeConstructionTest {

    private static final RequestTestBase REQUEST_BASE_TEST = new RequestTestBase()

    private static final String ENTITY_URL = '/brq/information-store-type/'

    private static final String APP_GKO = 'gko'
    private static final String ROLE_SS_PMO = 'SS_PMO'

    private static final Logger LOG = LoggerFactory.getLogger(InformationStoreTypeConstructionTest)

    @BeforeAll
    static void snapshotLoad() {
        REQUEST_BASE_TEST.init()
        TestContext.withUserAndApp(TestContext.getRandomUserInRole(ROLE_SS_PMO), APP_GKO, () -> {
            File snapshotRoot = REQUEST_BASE_TEST.getSnapshotRoot(InformationStoreTypeConstructionTest)
            File sqlFile = new File(snapshotRoot, 'informationStoreTypeConstructionDump.sql')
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
            File snapshotRoot = REQUEST_BASE_TEST.getSnapshotRoot(InformationStoreTypeConstructionTest)
            TestSnapshot.exportSql(new File(snapshotRoot, 'informationStoreTypeConstructionDump.sql'))
            TestSnapshot.exportJson(new File(snapshotRoot, 'informationStoreTypeConstructionDump.json'))
        })
    }

    @Test
    void generateEntities() {
        // administrator and approver are plain string fields (not ref to userInfo)
        // according to metadata - they are just type: string, required: true
        String administratorValue = "admin-${System.currentTimeMillis()}"
        String approverValue = "approver-${System.currentTimeMillis()}"

        AtomicInteger entityCounter = new AtomicInteger(0)

        int currentCount = entityCounter.incrementAndGet()

        List<String> usersInRole = REQUEST_BASE_TEST.entityRolesUsers(null, [ROLE_SS_PMO])
        String user = TestContext.randomUser(usersInRole)

        Map<String, Object> body = entityBody(administratorValue, approverValue)

        TestContext.withUserAndApp(user, APP_GKO, () -> {
            Response entity = TestHttp.createEntity(ENTITY_URL, body)
            String entityId = TestHttp.id(entity)
            TestHttp.getEntityMap("${ENTITY_URL}${entityId}")
        })

        LOG.info("Created InformationStoreType #{} with code '{}'.", currentCount, body.code)
    }

    private static Map<String, Object> entityBody(String administrator, String approver) {
        return new LinkedHashMap<String, Object>([
                administrator     : administrator,
                approver          : approver,
                name              : "Information Store Type ${System.currentTimeMillis()}",
                disabled          : false,
                projectRequired   : false,
        ])
    }

}

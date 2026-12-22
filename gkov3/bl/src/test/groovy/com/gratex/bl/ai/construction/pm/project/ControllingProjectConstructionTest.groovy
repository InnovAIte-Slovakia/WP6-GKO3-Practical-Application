// Modified by AI Kilo Code 7.4.22-gratex-016, used model deepseek-v4.1-flash: @BeforeAll setup wrapped in TestContext.withUserAndApp (base test init kept outside)
// Generated/modified by AI Kilo Code 7.4.22-gratex-016, used model laguna-s-2.1
// Modified by AI Kilo Code 7.4.22-gratex-016, used model gti-litellm/deepseek-v4-flash: construction tests grouped into baseUrl-prefix subpackages (iso/pm/brq/common)
package com.gratex.bl.ai.construction.pm.project

import com.gratex.bl.common.ProjectEntityTestBase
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
 * Construction test for ControllingProject entity.
 * Creates a controlling project lookup entry used for financial cost allocation and reporting.
 */
@CompileStatic
class ControllingProjectConstructionTest {

    private static final ProjectEntityTestBase PROJECT_ENTITY_BASE_TEST = new ProjectEntityTestBase()

    private static final String ENTITY_URL = '/pm/controlling-project/'

    private static final String ROLE_FIN_PPCGHEAD = 'FIN_PPCGHEAD'
    private static final String APP_GKO = 'gko'

    private static final Logger LOG = LoggerFactory.getLogger(ControllingProjectConstructionTest)

    @BeforeAll
    static void snapshotLoad() {
        PROJECT_ENTITY_BASE_TEST.init()
        TestContext.withUserAndApp(TestContext.getRandomUserInRole(ROLE_FIN_PPCGHEAD), APP_GKO, () -> {
            File sqlFile = new File(PROJECT_ENTITY_BASE_TEST.getSnapshotRoot(InitDump), 'emptyDump.sql')
            TestSnapshot.reloadTables(sqlFile)

            TestHttp.post('/cache/release', null, [:])
        })
    }

    @AfterAll
    static void snapshotSave() {
        if (!PROJECT_ENTITY_BASE_TEST.allTestRun()) {
            return
        }
        TestContext.withUserAndApp(TestContext.getRandomUserInRole(ROLE_FIN_PPCGHEAD), APP_GKO, () -> {
            File snapshotRoot = PROJECT_ENTITY_BASE_TEST.getSnapshotRoot(ControllingProjectConstructionTest)
            TestSnapshot.exportSql(new File(snapshotRoot, 'controllingProjectConstructionDump.sql'))
            TestSnapshot.exportJson(new File(snapshotRoot, 'controllingProjectConstructionDump.json'))
        })
    }

    @Test
    void generateEntities() {
        List<String> createRoles = [ROLE_FIN_PPCGHEAD]

        AtomicInteger entityCounter = new AtomicInteger(0)

        List<String> usersInRole = PROJECT_ENTITY_BASE_TEST.entityRolesUsers(null, createRoles)
        String user = TestContext.randomUser(usersInRole)

        Map<String, Object> body = entityBody()

        int currentCount = entityCounter.incrementAndGet()

        Map createdEntity = TestContext.withUserAndApp(user, APP_GKO, () -> {
            Response entity = TestHttp.createEntity(ENTITY_URL, body)
            String entityId = TestHttp.id(entity)
            TestHttp.getEntityMap("${ENTITY_URL}${entityId}")
        })

        LOG.info("Created ControllingProject #{} '{}'.", currentCount, createdEntity.name)
    }

    /**
     * Composes the creation body for one ControllingProject entity.
     * The entity has two writable properties: name (required) and disabled (optional, defaults to false).
     */
    private static Map<String, Object> entityBody() {
        return new LinkedHashMap<String, Object>([
                name: "Controlling Project ${System.currentTimeMillis()}",
                disabled: false,
        ])
    }

}

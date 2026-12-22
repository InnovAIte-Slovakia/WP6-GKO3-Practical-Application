// Modified by AI Kilo Code 7.4.22-gratex-016, used model deepseek-v4.1-flash: @BeforeAll setup wrapped in TestContext.withUserAndApp (base test init kept outside)
// Generated/modified by AI Kilo Code 7.4.22-gratex-016, used model gti-litellm/deepseek-v4-flash
// Modified by AI Kilo Code 7.4.22-gratex-016, used model gti-litellm/deepseek-v4-flash: construction tests grouped into baseUrl-prefix subpackages (iso/pm/brq/common)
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

import java.util.concurrent.atomic.AtomicInteger
import org.slf4j.Logger
import org.slf4j.LoggerFactory

/**
 * Construction test for ProgramName — keep this Javadoc directly above the class annotation.
 * See the header comment of the skeleton for adaptation instructions; remove it when done.
 */
@CompileStatic
class ProgramNameConstructionTest {

    // Known-accepted for construction tests: they intentionally couple to base test classes
    // and only construct data.

    private static final TestBase BASE_TEST = new TestBase()

    private static final String ENTITY_URL = '/iso/program-name/'

    private static final String EDUCATION_PROGRAM_URL = '/iso/education-program/'

    private static final String ROLE_ISO_TEAM = 'ISO_TEAM'
    private static final String APP_GKO = 'gko'

    private static final Logger LOG = LoggerFactory.getLogger(ProgramNameConstructionTest)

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
            File snapshotRoot = BASE_TEST.getSnapshotRoot(ProgramNameConstructionTest)
            TestSnapshot.exportSql(new File(snapshotRoot, 'programNameConstructionDump.sql'))
            TestSnapshot.exportJson(new File(snapshotRoot, 'programNameConstructionDump.json'))
        })
    }

    @Test
    void generateEntities() {
        List<String> educationProgramCodes = fetchCodes(EDUCATION_PROGRAM_URL, 'limit(1)')
        String educationProgramCode = educationProgramCodes ? educationProgramCodes.first() : null

        Map<String, Object> refData = new HashMap<>([
                educationProgramCode: educationProgramCode,
        ])

        AtomicInteger entityCounter = new AtomicInteger(0)

        int currentCount = entityCounter.incrementAndGet()

        List<String> usersInRole = BASE_TEST.entityRolesUsers(null, [ROLE_ISO_TEAM])
        String user = TestContext.randomUser(usersInRole)

        Map<String, Object> body = entityBody(refData)

        TestContext.withUserAndApp(user, APP_GKO, () -> {
            Response entity = TestHttp.createEntity(ENTITY_URL, body)
            String entityId = TestHttp.id(entity)
            TestHttp.getEntityMap("${ENTITY_URL}${entityId}")
        })

        LOG.info("Created Entity #{} in state 'initial'.", currentCount)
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
        return new LinkedHashMap<String, Object>([
                name             : "ProgramName-${System.currentTimeMillis()}",
                disabled         : false,
                educationProgram : refData.educationProgramCode ?: null,
        ])
    }

    private static List<String> fetchCodes(String url, String rql = '') {
        return TestContext.withUserAndApp(TestContext.getRandomUserInRole(ROLE_ISO_TEAM), APP_GKO, () -> {
            List<Map<String, Object>> response = TestHttp.getRql(url, rql)
            response.collect { Map<String, Object> entry -> entry.code as String }
        })
    }

}

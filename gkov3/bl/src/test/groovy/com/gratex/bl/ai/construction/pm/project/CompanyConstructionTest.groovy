// Modified by AI Kilo Code 7.4.22-gratex-016, used model deepseek-v4.1-flash: @BeforeAll setup wrapped in TestContext.withUserAndApp (base test init kept outside)
// Generated/modified by AI Kilo Code 7.4.22-gratex-016, used model laguna-s-2.1
// Modified by AI Kilo Code 7.4.22-gratex-016, used model gti-litellm/deepseek-v4-flash: companies come from the empty dump (application data), no seeding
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

import org.slf4j.Logger
import org.slf4j.LoggerFactory

/**
 * Construction test for the 'company' entity (/pm/company/).
 *
 * The company entity is a simple PM entity with no workflow and no reference
 * properties beyond the framework fields. The 'code' property is auto-generated
 * by the 'Generate Id' init rule (which uses the COM class-type prefix followed
 * by a sequential number). Only 'name' is required; 'disabled' is optional
 * (defaults to false).
 *
 * This test creates 10 company entities with alternating 'disabled' values
 * and exports the resulting snapshot (companyConstructionDump) so that
 * downstream tests — e.g. ProjectConstructionTest — can seed company data.
 *
 * Generated/modified by AI Kilo Code 7.4.22-gratex-016, used model laguna-s-2.1
 */
@CompileStatic
class CompanyConstructionTest {

    // (CoupledTestCase and JUnitTestMethodWithoutAssert are known-accepted for
    // construction tests: they intentionally couple to base test classes and
    // only construct data.)

    private static final ProjectEntityTestBase PROJECT_ENTITY_BASE_TEST = new ProjectEntityTestBase()

    private static final String ENTITY_URL = '/pm/company/'

    private static final String ROLE_SS_PMO = 'SS_PMO'
    private static final String APP_GKO = 'gko'

    private static final int COMPANY_COUNT = 10

    private static final Logger LOG = LoggerFactory.getLogger(CompanyConstructionTest)

    @BeforeAll
    static void snapshotLoad() {
        PROJECT_ENTITY_BASE_TEST.init()
        TestContext.withUserAndApp(TestContext.getRandomUserInRole(ROLE_SS_PMO), APP_GKO, () -> {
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
        TestContext.withUserAndApp(TestContext.getRandomUserInRole(ROLE_SS_PMO), APP_GKO, () -> {
            File snapshotRoot = PROJECT_ENTITY_BASE_TEST.getSnapshotRoot(CompanyConstructionTest)
            TestSnapshot.exportSql(new File(snapshotRoot, 'companyConstructionDump.sql'))
            TestSnapshot.exportJson(new File(snapshotRoot, 'companyConstructionDump.json'))
        })
    }

    @Test
    void generateEntities() {
        List<String> createRoles = [ROLE_SS_PMO]
        List<String> usersInRole = PROJECT_ENTITY_BASE_TEST.entityRolesUsers(null, createRoles)
        String user = TestContext.randomUser(usersInRole)

        for (int i = 1; i <= COMPANY_COUNT; i++) {
            String entityName = "Company ${i}"
            boolean disabled = (i>COMPANY_COUNT-2)
            //TODO: some companies can be disabled. But only one, maybe the last
            Map<String, Object> body = new LinkedHashMap<String, Object>([
                    name: entityName,
                    disabled: disabled
            ])

            TestContext.withUserAndApp(user, APP_GKO, () -> {
                Response entity = TestHttp.createEntity(ENTITY_URL, body)
                String entityId = TestHttp.id(entity)
                TestHttp.getEntityMap("${ENTITY_URL}${entityId}")
            })

            LOG.info("Created Company '{}', disabled={}.", entityName, disabled)
        }
    }

}

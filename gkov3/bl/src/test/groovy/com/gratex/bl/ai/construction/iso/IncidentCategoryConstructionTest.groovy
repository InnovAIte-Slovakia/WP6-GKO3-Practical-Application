// Modified by AI Kilo Code 7.4.22-gratex-016, used model deepseek-v4.1-flash: @BeforeAll setup wrapped in TestContext.withUserAndApp (base test init kept outside)
// Generated/modified by AI Kilo Code 7.4.22-gratex-016, used model gti-litellm/deepseek-v4-flash
// Modified by AI Kilo Code 7.4.22-gratex-016, used model gti-litellm/deepseek-v4-flash: construction tests grouped into baseUrl-prefix subpackages (iso/pm/brq/common)
package com.gratex.bl.ai.construction.iso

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
import org.slf4j.Logger
import org.slf4j.LoggerFactory

/**
 * Construction test for incidentCategory entity.
 *
 * IncidentCategory is a simple enum/lookup entity (GkoEnumEntity) with no workflow.
 * It has properties: name (required, localized string), disabled (boolean, default false).
 * Roles: ISO_TEAM for read and write.
 *
 * Generated/modified by AI Kilo Code 7.4.22-gratex-016, used model gti-litellm/deepseek-v4-flash
 */
@CompileStatic
class IncidentCategoryConstructionTest {

    // (CoupledTestCase is known-accepted for construction tests: they intentionally
    // couple to base test classes for snapshot root / run coordination.)

    private static final RequestTestBase REQUEST_BASE_TEST = new RequestTestBase()

    private static final String ENTITY_URL = '/iso/incident-category/'

    private static final Logger LOG = LoggerFactory.getLogger(IncidentCategoryConstructionTest)

    @BeforeAll
    static void snapshotLoad() {
        REQUEST_BASE_TEST.init()
        TestContext.withUserAndApp(TestContext.getRandomUserInRole('ISO_TEAM'), 'gko', () -> {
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
        TestContext.withUserAndApp(TestContext.getRandomUserInRole('ISO_TEAM'), 'gko', () -> {
            File snapshotRoot = REQUEST_BASE_TEST.getSnapshotRoot(IncidentCategoryConstructionTest)
            TestSnapshot.exportSql(new File(snapshotRoot, 'incidentCategoryConstructionDump.sql'))
            TestSnapshot.exportJson(new File(snapshotRoot, 'incidentCategoryConstructionDump.json'))
        })
    }

    @Test
    void generateEntities() {
        List<String> createRoles = ['ISO_TEAM']

        int entityCounter = 0

        // Create entities with all combinations of disabled (true/false)
        // and various names to cover reasonable real-world data
        [true, false].each { boolean disabledValue ->
            [
                    'Physical security',
                    'Personal security',
                    'Technological security',
                    'Environmental security',
                    'Information security',
                    'Organizational security',
                    'Health and Safety',
                    'Compliance / Legal',
                    'Business continuity',
                    'Other',
            ].each { String categoryName ->
                entityCounter++

                List<String> usersInRole = REQUEST_BASE_TEST.entityRolesUsers(null, createRoles)
                String user = TestContext.randomUser(usersInRole)

                Map createdEntity = TestContext.withUserAndApp(user, 'gko') {
                    Map<String, Object> body = new HashMap<>([
                            name: categoryName + ' (Construction)',
                            disabled: disabledValue,
                    ])

                    Response response = TestHttp.createEntity(ENTITY_URL, body)
                    String entityId = TestHttp.id(response)
                    TestHttp.getEntityMap("${ENTITY_URL}${entityId}")
                }

                // Update the entity with a modified name
                List<String> updateUsers = REQUEST_BASE_TEST.entityRolesUsers(createdEntity, createRoles)
                String updateUser = TestContext.randomUser(updateUsers)

                TestContext.withUserAndApp(updateUser, 'gko') {
                    Map<String, Object> updateBody = new HashMap<>([
                            name: categoryName + ' (Updated Construction)',
                            disabled: disabledValue,
                    ])
                    TestHttp.updateEntity("${ENTITY_URL}${createdEntity.code}", updateBody)
                    TestHttp.getEntityMap("${ENTITY_URL}${createdEntity.code}")
                }

                LOG.info(
                        'Created and updated IncidentCategory #{} \'{}\' with disabled={}.',
                        entityCounter,
                        createdEntity.code,
                        disabledValue)
            }
        }
    }

}

// Modified by AI Kilo Code 7.4.22-gratex-016, used model google/claude-sonnet-5-5: creates the service types sla-bridge sends for the routing projects with explicit codes <project>-<serviceType>
// Modified by AI Kilo Code 7.4.22-gratex-016, used model deepseek-v4.1-flash: @BeforeAll setup wrapped in TestContext.withUserAndApp (base test init kept outside)
// Generated/modified by AI, used model `laguna-s-2.1`
package com.gratex.bl.ai.construction

import com.gratex.bl.ai.construction.pm.project.ProjectEnvironmentConstructionTest
import com.gratex.bl.common.ProjectEntityTestBase
import com.gratex.bl.config.SlaBridgeRoutingConfig
import com.gratex.bl.config.SlaBridgeRoutingConfig.RoutingProject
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
 * Construction test for ServiceType — keep this Javadoc directly above the class annotation.
 * See the header comment of the skeleton for adaptation instructions; remove it when done.
 */
@CompileStatic
class ServiceTypeConstructionTest {

    private static final ProjectEntityTestBase PROJECT_ENTITY_BASE_TEST = new ProjectEntityTestBase()

    private static final String ENTITY_URL = '/pm/service-type/'
    private static final String CATEGORY_URL = '/pm/service-category/'
    private static final String PROJECT_URL = '/pm/project/'
    private static final String TASK_TYPE_URL = '/pm/task-type/'

    private static final String ROLE_IS_SLAMEMBER = 'IS_SLAMEMBER'
    private static final String APP_GKO = 'gko'

    private static final Logger LOG = LoggerFactory.getLogger(ServiceTypeConstructionTest)

    @BeforeAll
    static void snapshotLoad() {
        PROJECT_ENTITY_BASE_TEST.init()
        TestContext.withUserAndApp(TestContext.getRandomUserInRole(ROLE_IS_SLAMEMBER), APP_GKO, () -> {
            // Load from the previous test's (ProjectEnvironmentConstructionTest) snapshot directory
            File snapshotRoot = PROJECT_ENTITY_BASE_TEST.getSnapshotRoot(ProjectEnvironmentConstructionTest)
            File sqlFile = new File(snapshotRoot, 'projectEnvironmentConstructionDump.sql')
            TestSnapshot.reloadTables(sqlFile)

            TestHttp.post('/cache/release', null, [:])
        })
    }

    @AfterAll
    static void snapshotSave() {
        if (!PROJECT_ENTITY_BASE_TEST.allTestRun()) {
            return
        }
        TestContext.withUserAndApp(TestContext.getRandomUserInRole(ROLE_IS_SLAMEMBER), APP_GKO, () -> {
            File snapshotRoot = PROJECT_ENTITY_BASE_TEST.getSnapshotRoot(ServiceTypeConstructionTest)
            TestSnapshot.exportSql(new File(snapshotRoot, 'serviceTypeConstructionDump.sql'))
            TestSnapshot.exportJson(new File(snapshotRoot, 'serviceTypeConstructionDump.json'))
        })
    }

    @Test
    void generateEntities() {
        List<String> categoryCodes = fetchCodes(CATEGORY_URL, 'limit(1)')
        List<String> projectCodes = fetchCodes(PROJECT_URL, 'limit(1)')
        List<String> taskTypeCodes = fetchCodes(TASK_TYPE_URL, 'limit(1)')

        String categoryCode = categoryCodes ? categoryCodes.first() : null
        String projectCode = projectCodes ? projectCodes.first() : null
        String taskTypeCode = taskTypeCodes ? taskTypeCodes.first() : null

        Map<String, Object> refData = new HashMap<>([
                categoryCode: categoryCode,
                projectCode: projectCode,
                taskTypeCode: taskTypeCode,
        ])

        AtomicInteger entityCounter = new AtomicInteger(0)

        int currentCount = entityCounter.incrementAndGet()

        List<String> usersInRole = PROJECT_ENTITY_BASE_TEST.entityRolesUsers(null, [ROLE_IS_SLAMEMBER])
        String user = TestContext.randomUser(usersInRole)

        Map<String, Object> body = entityBody(refData)

        Map createdEntity = TestContext.withUserAndApp(user, APP_GKO, () -> {
            Response entity = TestHttp.createEntity(ENTITY_URL, body)
            String entityId = TestHttp.id(entity)
            TestHttp.getEntityMap("${ENTITY_URL}${entityId}")
        })

        LOG.info("Created Entity #{} in state 'initial'.", currentCount)

        createRoutingServiceTypes(refData, entityCounter)
    }

    /**
     * Creates the service types that sla-bridge sends for the routing projects, with the explicit code
     * {@code <project>-<serviceType>} (the bridge scopes every service type code with the project code).
     *
     * Generated/modified by AI Kilo Code 7.4.22-gratex-016, used model google/claude-sonnet-5-5
     */
    private static void createRoutingServiceTypes(Map<String, Object> refData, AtomicInteger entityCounter) {
        List<String> existingProjects = fetchCodes(PROJECT_URL)
        List<String> usersInRole = PROJECT_ENTITY_BASE_TEST.entityRolesUsers(null, [ROLE_IS_SLAMEMBER])
        String user = TestContext.randomUser(usersInRole)

        SlaBridgeRoutingConfig.PROJECTS.each { RoutingProject routing ->
            if (!existingProjects.contains(routing.code)) {
                LOG.warn("Routing project '{}' is not in the snapshot, its service types are skipped.", routing.code)
                return
            }
            routing.serviceTypes.each { String serviceType ->
                Map<String, Object> body = new LinkedHashMap<String, Object>([
                        code    : routing.scopedServiceType(serviceType),
                        name    : serviceType,
                        project : routing.code,
                        disabled: false,
                ])

                TestContext.withUserAndApp(user, APP_GKO, () -> {
                    Response entity = TestHttp.createEntity(ENTITY_URL, body)
                    String entityId = TestHttp.id(entity)
                    assert entityId == routing.scopedServiceType(serviceType)
                    TestHttp.getEntityMap("${ENTITY_URL}${entityId}")
                })

                LOG.info("Created Entity #{} service type '{}' for routing project '{}'.",
                        entityCounter.incrementAndGet(), body.code, routing.code)
            }
        }
    }

    private static Map<String, Object> entityBody(Map<String, Object> refData = [:]) {
        return new LinkedHashMap<String, Object>([
                name     : "ServiceType-${System.currentTimeMillis()}",
                project  : refData.projectCode ?: null,
                category : refData.categoryCode ?: null,
                taskType : refData.taskTypeCode ?: null,
                disabled : false,
        ])
    }

    private static List<String> fetchCodes(String url, String rql = '') {
        return TestContext.withUserAndApp(TestContext.getRandomUserInRole(ROLE_IS_SLAMEMBER), APP_GKO, () -> {
            List<Map<String, Object>> response = TestHttp.getRql(url, rql)
            response.collect { Map<String, Object> entry -> entry.code as String }
        })
    }

}

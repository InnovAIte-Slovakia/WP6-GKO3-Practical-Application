// Modified by AI Kilo Code 7.4.22-gratex-016, used model gti-litellm/deepseek-v4.1-flash: estimate workHours/totalWorkHours are now durations (ISO-8601)
// Modified by AI Kilo Code 7.4.22-gratex-016, used model deepseek-v4.1-flash: @BeforeAll setup wrapped in TestContext.withUserAndApp (base test init kept outside)
// Generated/modified by AI Kilo Code 7.4.22-gratex-016, used model gti-litellm/deepseek-v4-flash
// Modified by AI Kilo Code 7.4.22-gratex-016, used model gti-litellm/deepseek-v4-flash: construction tests grouped into baseUrl-prefix subpackages (iso/pm/brq/common)
// Modified by AI Kilo Code 7.4.22-gratex-016, used model deepseek-v4.1-flash: aligned construction body with current metadata
// Modified by AI Kilo Code 7.4.22-gratex-016, used model google/claude-sonnet-5-5: creates the fixed-code routing projects (INSYS_SK, SYSD_CUSTD, ...) for the sla-bridge integration tests
package com.gratex.bl.ai.construction.pm.project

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

import java.util.concurrent.ThreadLocalRandom
import java.util.concurrent.atomic.AtomicInteger
import org.slf4j.Logger
import org.slf4j.LoggerFactory

/**
 * Construction test for project — keep this Javadoc directly above the class annotation.
 * See the header comment of the skeleton for adaptation instructions; remove it when done.
 */
@CompileStatic
class ProjectConstructionTest {

    private static final ProjectEntityTestBase PROJECT_ENTITY_BASE_TEST = new ProjectEntityTestBase()

    private static final String ENTITY_URL = '/pm/project/'

    private static final String APPLICATION_FEATURE_URL = '/common/application-feature/'
    private static final String CURRENCY_ENUM_URL = '/common/currency-enum/'
    private static final String COMPANY_URL = '/pm/company/'
    private static final String PROJECT_ROLE_URL = '/pm/project-role/'
    private static final String PROJECT_DOC_TYPE_URL = '/pm/project-doc-type/'

    private static final String ROLE_SS_PMO = 'SS_PMO'
    private static final String APP_GKO = 'gko'

    private static final List<Map<String, Object>> ENTITY_WORKFLOW_STATES = new ArrayList<Map<String, Object>>([
            [state: 'inProgress', actions: []],
            [state: 'supported', actions: [
                    [action: 'toSupported', roles: [ROLE_SS_PMO], writableByRole: [:]],
            ]],
            [state: 'closed', actions: [
                    [action: 'close', roles: [ROLE_SS_PMO], writableByRole: [:]],
            ]],
            [state: 'closed', actions: [
                    [action: 'toSupported', roles: [ROLE_SS_PMO], writableByRole: [:]],
                    [action: 'close', roles: [ROLE_SS_PMO], writableByRole: [:]],
            ]],
    ])

    private static final Logger LOG = LoggerFactory.getLogger(ProjectConstructionTest)

    @BeforeAll
    static void snapshotLoad() {
        PROJECT_ENTITY_BASE_TEST.init()
        TestContext.withUserAndApp(TestContext.getRandomUserInRole(ROLE_SS_PMO), APP_GKO, () -> {
            File snapshotRoot = PROJECT_ENTITY_BASE_TEST.getSnapshotRoot(CompanyConstructionTest)
            File sqlFile = new File(snapshotRoot, 'companyConstructionDump.sql')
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
            File snapshotRoot = PROJECT_ENTITY_BASE_TEST.getSnapshotRoot(ProjectConstructionTest)
            TestSnapshot.exportSql(new File(snapshotRoot, 'projectConstructionDump.sql'))
            TestSnapshot.exportJson(new File(snapshotRoot, 'projectConstructionDump.json'))
        })
    }

    @Test
    void generateEntities() {
        List<String> applicationFeatureCodes = fetchCodes(APPLICATION_FEATURE_URL, 'limit(1)')
        List<String> currencyCodes = fetchCodes(CURRENCY_ENUM_URL, 'limit(1)')
        List<String> customerCodes = fetchCodes(COMPANY_URL, 'limit(1)')
        List<String> projectRoleCodes = fetchCodes(PROJECT_ROLE_URL, 'limit(1)')
        List<String> projectDocTypeCodes = fetchCodes(PROJECT_DOC_TYPE_URL, 'limit(1)')
        List<String> providerCompanyCodes = fetchCodes(COMPANY_URL, 'limit(1)')
        List<String> supervisorCodes = PROJECT_ENTITY_BASE_TEST.testUsers()

        Map<String, Object> refData = new HashMap<>([
                applicationFeatureCode: applicationFeatureCodes ? applicationFeatureCodes.first() : null,
                currencyCode: currencyCodes ? currencyCodes.first() : null,
                customerCode: customerCodes ? customerCodes.first() : null,
                projectRoleCode: projectRoleCodes ? projectRoleCodes.first() : null,
                projectDocTypeCode: projectDocTypeCodes ? projectDocTypeCodes.first() : null,
                providerCompanyCode: providerCompanyCodes ? providerCompanyCodes.first() : null,
                supervisorCode: supervisorCodes ? supervisorCodes.first() : null,
        ])

        AtomicInteger entityCounter = new AtomicInteger(0)

        ENTITY_WORKFLOW_STATES.each { wfEntry ->
            Map<String, Object> wfEntryMap = wfEntry as Map<String, Object>
            String targetState = wfEntryMap.state as String
            List<Map<String, Object>> actionSteps = wfEntryMap.actions as List<Map<String, Object>>

            int currentCount = entityCounter.incrementAndGet()
            boolean slaProject = currentCount % 2 != 0

            List<String> usersInRole = PROJECT_ENTITY_BASE_TEST.entityRolesUsers(null, [ROLE_SS_PMO])
            String user = TestContext.randomUser(usersInRole)

            Map<String, Object> body = entityBody(refData, slaProject)

            Map createdEntity = TestContext.withUserAndApp(user, APP_GKO, () -> {
                Response entity = TestHttp.createEntity(ENTITY_URL, body)
                String entityId = TestHttp.id(entity)
                TestHttp.getEntityMap("${ENTITY_URL}${entityId}")
            })

            applyWorkflowActions(createdEntity, actionSteps)

            LOG.info("Created Entity #{} in state '{}'.", currentCount, targetState)
        }

        createRoutingProjects(refData)
    }

    /**
     * Creates one SLA project per {@link SlaBridgeRoutingConfig#PROJECTS} entry with the fixed legacy project code
     * (INSYS_SK, SYSD_CUSTD, ...), the customer and the provider company that sla-bridge routes by. They are ordinary
     * inProgress SLA projects, so the following construction steps (tags, priorities, roles, members, limits)
     * configure them like every other project.
     *
     * Generated/modified by AI Kilo Code 7.4.22-gratex-016, used model google/claude-sonnet-5-5
     */
    private static void createRoutingProjects(Map<String, Object> refData) {
        List<String> usersInRole = PROJECT_ENTITY_BASE_TEST.entityRolesUsers(null, [ROLE_SS_PMO])
        String user = TestContext.randomUser(usersInRole)

        SlaBridgeRoutingConfig.PROJECTS.each { RoutingProject routing ->
            Map<String, Object> body = entityBody(refData, true)
            body.put('code', routing.code)
            body.put('name', routing.name)
            body.put('customer', routing.customer)
            body.put('providerCompany', routing.providerCompany)
            if (routing.customerProjectId != null) {
                // CUSTB NewCase finds the project by customerProjectId (AffectedConfigurationItem)
                body.put('customerProjectId', routing.customerProjectId)
            }

            TestContext.withUserAndApp(user, APP_GKO, () -> {
                Response entity = TestHttp.createEntity(ENTITY_URL, body)
                String entityId = TestHttp.id(entity)
                assert entityId == routing.code : "project code was not kept: expected ${routing.code}, got ${entityId}"
                TestHttp.getEntityMap("${ENTITY_URL}${entityId}")
            })

            LOG.info("Created routing project '{}' (customer {}, provider {}, system {}).",
                    routing.code, routing.customer, routing.providerCompany, routing.system)
        }
    }

    private static Map<String, Object> entityBody(Map<String, Object> refData = [:], boolean slaProject = false) {
        String customerCode = refData.customerCode as String
        String currencyCode = refData.currencyCode as String
        String applicationFeatureCode = refData.applicationFeatureCode as String
        String projectRoleCode = refData.projectRoleCode as String
        String projectDocTypeCode = refData.projectDocTypeCode as String
        String providerCompanyCode = refData.providerCompanyCode as String
        String supervisorCode = refData.supervisorCode as String

        String dmsId = TestContext.withUserAndApp(
                TestContext.getRandomUserInRole(ROLE_SS_PMO), APP_GKO,
                () -> { return TestHttp.postDms('snapshot/InitDump/emptyDump.json') }) as String

        return new LinkedHashMap<String, Object>([
                customer: customerCode,
                name: "Project-${System.currentTimeMillis()}",
                currency: currencyCode,
                applicationFeatures: applicationFeatureCode ? [applicationFeatureCode] : [],
                businessHours: [from: '08:00:00', to: '17:00:00'],
                customerProjectId: "CP-${System.currentTimeMillis()}",
                dueDate: '2026-12-31',
                estimate: [
                        dueDate: '2026-12-31',
                        split: projectRoleCode ? [[role: projectRoleCode, workHours: 'PT40H']] : [],
                        totalWorkHours: 'PT40H',
                ],
                commentNote: [
                        attachments: (dmsId && projectDocTypeCode)
                                ? [[docType: projectDocTypeCode, dmsId: dmsId] as Map<String, String>]
                                : [],
                ],
                parentItem: null,
                priceExcludingVat: 1000.0,
                projectStart: '2026-01-01',
                providerCompany: providerCompanyCode,
                slaProject: slaProject,
                startDate: '2026-01-01',
                supervisor: supervisorCode,
                vatTax: 20,
        ])
    }

    private static void applyWorkflowActions(Map createdEntity, List<Map<String, Object>> actionSteps) {
        actionSteps.each { stepMap ->
            String actionName = stepMap.action as String
            List<String> stepRoles = stepMap.roles as List<String>
            Map<String, List<String>> writableByRole = stepMap.writableByRole as Map<String, List<String>>

            String execRole = stepRoles[ThreadLocalRandom.current().nextInt(stepRoles.size())]
            List<String> usersInRole = PROJECT_ENTITY_BASE_TEST.entityRolesUsers(createdEntity, [execRole])
            String actionUser = TestContext.randomUser(usersInRole)

            TestContext.withUserAndApp(actionUser, APP_GKO, () -> {
                TestHttp.updateWorkflowEntity("${ENTITY_URL}${createdEntity.code}", actionName, [:])

                List<String> newProps = writableByRole?.get(execRole) ?: []
                if (newProps) {
                    Map<String, Object> updateBody = [:]
                    if (newProps.contains('progress')) {
                        updateBody.progress = 0.5
                    }
                    if (updateBody) {
                        TestHttp.updateEntity("${ENTITY_URL}${createdEntity.code}", updateBody)
                    }
                }
            })
        }
    }

    private static List<String> fetchCodes(String url, String rql = '') {
        return TestContext.withUserAndApp(TestContext.getRandomUserInRole(ROLE_SS_PMO), APP_GKO, () -> {
            List<Map<String, Object>> response = TestHttp.getRql(url, rql)
            response.collect { Map<String, Object> entry -> entry.code as String }
        })
    }

}

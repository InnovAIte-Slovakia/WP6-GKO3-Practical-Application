// Modified by AI Kilo Code 7.4.22-gratex-016, used model deepseek-v4.1-flash: @BeforeAll setup wrapped in TestContext.withUserAndApp (base test init kept outside)
// Modified by AI Kilo Code 7.4.22-gratex-016, used model gti-litellm/deepseek-v4-flash: construction tests grouped into baseUrl-prefix subpackages (iso/pm/brq/common)
// Modified by AI Kilo Code 7.4.22-gratex-016, used model deepseek-v4.1-flash: aligned with current metadata (commentNote, int distance, workflow states)
package com.gratex.bl.ai.construction.brq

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

import java.time.LocalDateTime
import java.util.concurrent.atomic.AtomicInteger
import org.slf4j.Logger
import org.slf4j.LoggerFactory

/**
 * Construction test for businessTripCar entity.
 *
 * Generated/modified by AI RooCode 3.51.1, used model minimax-m2.5
 * Modified by AI Kilo Code 7.4.22-gratex-016, used model gti-litellm/deepseek-v4-flash
 */
@CompileStatic
class BusinessTripCarConstructionTest {

    private static final TestBase BASE_TEST = new TestBase()

    private static final String BUSINESS_TRIP_CAR_URL = '/brq/business-trip-car/'
    private static final String PROJECT_DOC_TYPE_URL = '/pm/project-doc-type/'

    // Workflow states and the sequence of actions needed to reach each state from 'initial'.
    // 'cancel' is only available in 'initial' (not in 'approved') per businessTripCar.json.
    private static final List<List<String>> BUSINESS_TRIP_CAR_WORKFLOW_ACTIONS = new ArrayList<List<String>>([
            ['update'],
            ['approve', 'update'],
            ['reject'],
            ['approve', 'reject'],
            ['approve', 'realize', 'update'],
            ['approve', 'realize', 'supplementation'],
            ['cancel'],
    ])

    private static final List<String> BUSINESS_TRIP_CAR_NAMES = [
            'Business Trip to Bratislava',
            'Client Meeting in Prague',
            'Conference Attendance - Vienna',
            'Supplier Visit - Budapest',
            'Training Session - Berlin',
            'Project Kickoff Meeting',
            'Sales Presentation',
            'Technical Consultation',
            'Quality Audit Visit',
            'Maintenance Service Call',
    ]

    private static final Logger LOG = LoggerFactory.getLogger(BusinessTripCarConstructionTest)

    @BeforeAll
    static void snapshotLoad() {
        BASE_TEST.init()
        TestContext.withUserAndApp(TestContext.getRandomUserInRole('SS_PMO'), 'gko', () -> {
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
        TestContext.withUserAndApp(TestContext.getRandomUserInRole('SS_PMO'), 'gko', () -> {
            File snapshotRoot = BASE_TEST.getSnapshotRoot(BusinessTripCarConstructionTest)
            TestSnapshot.exportSql(new File(snapshotRoot, 'businessTripCarConstructionDump.sql'))
            TestSnapshot.exportJson(new File(snapshotRoot, 'businessTripCarConstructionDump.json'))
        })
    }

    @Test
    void generateBusinessTripCarEntities() {
        String projectDocTypeId = fetchCodes(PROJECT_DOC_TYPE_URL)[0]
//        List<String> userIds = BASE_TEST.testUsers()

        AtomicInteger tripCounter = new AtomicInteger(0)

        BUSINESS_TRIP_CAR_WORKFLOW_ACTIONS.each { actions ->
            int currentCount = tripCounter.incrementAndGet()
            String tripName = BUSINESS_TRIP_CAR_NAMES[(currentCount - 1) % BUSINESS_TRIP_CAR_NAMES.size()]
            String entityId = ''
            TestContext.withUserAndApp('sd.sdsmember', 'gko', () -> {
                String expectedDmsId = TestHttp.postDms('snapshot/AbsenceConstructionTest/absenceConstructionDump.json')

                // Build the entity body – all non-calculated, non-internal properties filled
                Map<String, Serializable> body = [
                        destinationCity     : "City ${currentCount}".toString(),
                        destinationStreet   : "Street ${currentCount}".toString(),
                        timeFrom            : LocalDateTime.now().plusDays(1).toString(),
                        timeTo              : LocalDateTime.now().plusDays(2).toString(),
                        distance            : 150,
                        registrationNumber  : "BA-${String.format('%05d', currentCount)}",
                        foreignTrip         : currentCount % 2 == 0,
                        initialOdometerValue: 10000,
                        finalOdometerValue  : 10150,
                        customerName        : "Customer ${currentCount}",
                        //                        requester       : userId,
                        //                        passengers      : [userId],
                        //                        approvers       : [userId],
                        commentNote         : [
                                text       : [
                                        content: [
                                                [
                                                        type : 'text',
                                                        value: "Test note - ${System.currentTimeMillis()}",
                                                ],
                                        ],
                                ],
                                attachments: (expectedDmsId ? [[docType: projectDocTypeId, dmsId: expectedDmsId]] : []),
                        ],
                ]

                // Create the businessTripCar entity
                Response createResponse = TestHttp.createEntity(BUSINESS_TRIP_CAR_URL, body)
                entityId = TestHttp.id(createResponse)
            })
            // Apply workflow actions to reach the target state
            actions.each { action ->
                TestContext.withUserAndApp('ss.pmo', 'gko') {
                    if (action.toString() == 'update') {
                        Map<String, String> body = [destinationCity: "City ${currentCount}-updated".toString()]
                        TestHttp.updateEntity("${BUSINESS_TRIP_CAR_URL}${entityId}", body)
                    } else {
                        TestHttp.updateWorkflowEntity("${BUSINESS_TRIP_CAR_URL}${entityId}", action.toString(), [:])
                    }
                }
            }

//                        if ( context.state == 'sdpInProgress' && context.action == 'toInProgress') {
//                            //sub process complete sdp task
//                        }

            LOG.info('Created BusinessTripCar #{} {}.', currentCount, tripName)
        }
    }

    private static List<String> fetchCodes(String url) {
        List<String> codes = []
        TestContext.withUserAndApp(TestContext.getRandomUserInRole('SS_PMO'), 'gko', () -> {
            List<Map<String, Object>> response = TestHttp.getRql(url, '')
            response.each { responseEntry ->
                codes.add(responseEntry.code as String)
            }
        })
        return codes
    }

}

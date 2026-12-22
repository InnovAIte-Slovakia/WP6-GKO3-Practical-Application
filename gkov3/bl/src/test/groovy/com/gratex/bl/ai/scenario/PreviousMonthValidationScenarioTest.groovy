// Generated/modified by AI Kilo Code 7.8.1-gratex-019, used model litellm/deepseek-v4.1-flash
package com.gratex.bl.ai.scenario

import com.gratex.bl.common.TestBase
import com.gratex.bl.init.InitDump
import com.gratex.bl.test.TestContext
import com.gratex.bl.test.TestHttp
import com.gratex.bl.test.TestSnapshot
import groovy.transform.CompileStatic
import io.restassured.response.Response
import org.junit.jupiter.api.Assumptions
import org.junit.jupiter.api.BeforeAll
import org.junit.jupiter.api.Test
import org.slf4j.Logger
import org.slf4j.LoggerFactory

import java.time.LocalDate

import static org.junit.jupiter.api.Assertions.assertEquals
import static org.junit.jupiter.api.Assertions.assertTrue

/**
 * Scenario tests for entering leaves and absences into the previous month (gko2 rules adopted to gko3).
 *
 * Rules under test (both entities, only on creation or in the initial state):
 *  - twomonthsback: the start date may not be earlier than the first day of the previous month.
 *    Home office absences (absenceType HO) are exempt; not exempt by the skip token.
 *  - previousmonth: a start date in the previous month is accepted only while the number of working
 *    days from the first day of the current month up to today is at most 2.
 *    Home office absences (absenceType HO) are exempt; not exempt by the skip token.
 *
 * Working days are counted from the Google calendar (holiday calendar is not used yet).
 * The expected previous-month outcome is therefore derived from the application itself: a probe
 * leave from the first day of the current month to today exposes its workingDays.
 */
@CompileStatic
class PreviousMonthValidationScenarioTest {

    private static final Logger LOG = LoggerFactory.getLogger(PreviousMonthValidationScenarioTest)

    private static final TestBase BASE_TEST = new TestBase()

    private static final String LEAVE_URL = '/brq/leave/'
    private static final String ABSENCE_URL = '/brq/absence/'
    private static final String ABSENCE_TYPE_URL = '/brq/absence-type/'

    /** Ordinary user. */
    private static final String USER = 'ic.member'

    private static final String HOME_OFFICE = 'HO'

    @BeforeAll
    static void setupTest() {
        BASE_TEST.init()
        TestContext.withUserAndApp(TestContext.getRandomUserInRole('SS_PMO'), 'gko', () -> {
            File sqlFile = new File(BASE_TEST.getSnapshotRoot(InitDump), 'emptyDump.sql')
            TestSnapshot.reloadTables(sqlFile)
            TestHttp.post('/cache/release', null, [:] as Map<String, Object>)
        })
    }

    // ---------------------------------------------------------------------------------------------
    // Leave
    // ---------------------------------------------------------------------------------------------

    @Test
    void leaveInCurrentMonthIsAccepted() {
        LocalDate today = LocalDate.now()
        TestContext.withUserAndApp(USER, 'gko', () -> {
            Response response = TestHttp.createEntity(LEAVE_URL, leaveBody(today, today))
            String id = TestHttp.id(response)
            Map entity = TestHttp.getEntityMap(LEAVE_URL + id)
            Map state = (entity.workflow as Map)?.state as Map
            assertEquals('initial', state?.code)
        })
    }

    @Test
    void leaveTwoMonthsBackIsRejected() {
        LocalDate boundary = firstDayOfPreviousMonth()
        LocalDate dateFrom = boundary.minusDays(1)
        TestContext.withUserAndApp(USER, 'gko', () -> {
            Response response = TestHttp.createEntity(LEAVE_URL, leaveBody(dateFrom, dateFrom), 400)
            assertDateError(response, dateFrom, boundary, true)
        })
    }

    @Test
    void leavePreviousMonthFollowsWorkingDayRule() {
        LocalDate dateFrom = lastDayOfPreviousMonth()
        TestContext.withUserAndApp(USER, 'gko', () -> {
            int workingDaysIntoMonth = workingDaysIntoCurrentMonth()
            LOG.info('Working days from first day of current month to today: {}', workingDaysIntoMonth)

            if (workingDaysIntoMonth <= 2) {
                TestHttp.createEntity(LEAVE_URL, leaveBody(dateFrom, dateFrom))
            } else {
                Response response = TestHttp.createEntity(LEAVE_URL, leaveBody(dateFrom, dateFrom), 400)
                assertDateError(response, dateFrom, firstDayOfPreviousMonth(), false)
            }
        })
    }

    @Test
    void leaveUpdateInInitialIsValidated() {
        LocalDate today = LocalDate.now()
        LocalDate dateFrom = firstDayOfPreviousMonth().minusDays(1)
        TestContext.withUserAndApp(USER, 'gko', () -> {
            String id = TestHttp.id(TestHttp.createEntity(LEAVE_URL, leaveBody(today, today)))
            String location = LEAVE_URL + id
            Response response = TestHttp.updateWorkflowEntity(location, 'update', [
                    dateFrom: dateFrom.toString(),
                    dateTo  : dateFrom.toString(),
            ] as Map<String, Serializable>, 400)
            assertDateError(response, dateFrom, firstDayOfPreviousMonth(), true)
        })
    }

    // ---------------------------------------------------------------------------------------------
    // Absence
    // ---------------------------------------------------------------------------------------------

    @Test
    void absenceInCurrentMonthIsAccepted() {
        String absenceType = absenceTypeCodes().find { String code -> code != HOME_OFFICE }
        Assumptions.assumeTrue(absenceType != null, 'No non-HO absence type in the environment')
        LocalDate today = LocalDate.now()
        TestContext.withUserAndApp(USER, 'gko', () -> {
            TestHttp.createEntity(ABSENCE_URL, absenceBody(absenceType, today))
        })
    }

    @Test
    void absenceTwoMonthsBackIsRejected() {
        String absenceType = absenceTypeCodes().find { String code -> code != HOME_OFFICE }
        Assumptions.assumeTrue(absenceType != null, 'No non-HO absence type in the environment')
        LocalDate boundary = firstDayOfPreviousMonth()
        LocalDate dateFrom = boundary.minusDays(1)
        TestContext.withUserAndApp(USER, 'gko', () -> {
            Response response = TestHttp.createEntity(ABSENCE_URL, absenceBody(absenceType, dateFrom), 400)
            assertDateError(response, dateFrom, boundary, true)
        })
    }

    @Test
    void absenceHomeOfficeTwoMonthsBackIsExempt() {
        Assumptions.assumeTrue(absenceTypeCodes().contains(HOME_OFFICE), 'No HO absence type in the environment')
        LocalDate dateFrom = firstDayOfPreviousMonth().minusDays(1)
        TestContext.withUserAndApp(USER, 'gko', () -> {
            TestHttp.createEntity(ABSENCE_URL, absenceBody(HOME_OFFICE, dateFrom))
        })
    }

    @Test
    void absencePreviousMonthFollowsWorkingDayRule() {
        String absenceType = absenceTypeCodes().find { String code -> code != HOME_OFFICE }
        Assumptions.assumeTrue(absenceType != null, 'No non-HO absence type in the environment')
        LocalDate dateFrom = lastDayOfPreviousMonth()
        TestContext.withUserAndApp(USER, 'gko', () -> {
            int workingDaysIntoMonth = workingDaysIntoCurrentMonth()
            if (workingDaysIntoMonth <= 2) {
                TestHttp.createEntity(ABSENCE_URL, absenceBody(absenceType, dateFrom))
            } else {
                Response response = TestHttp.createEntity(ABSENCE_URL, absenceBody(absenceType, dateFrom), 400)
                assertDateError(response, dateFrom, firstDayOfPreviousMonth(), false)
            }
        })
    }

    // ---------------------------------------------------------------------------------------------
    // Helpers
    // ---------------------------------------------------------------------------------------------

    private static LocalDate firstDayOfPreviousMonth() {
        LocalDate.now().withDayOfMonth(1).minusMonths(1)
    }

    private static LocalDate lastDayOfPreviousMonth() {
        LocalDate.now().withDayOfMonth(1).minusDays(1)
    }

    /**
     * Creates a leave from the first day of the current month to today and reads its calculated
     * workingDays, i.e. the same value the rule compares against the limit of 2.
     */
    private static int workingDaysIntoCurrentMonth() {
        LocalDate today = LocalDate.now()
        LocalDate monthStart = today.withDayOfMonth(1)
        String id = TestHttp.id(TestHttp.createEntity(LEAVE_URL, leaveBody(monthStart, today)))
        Map entity = TestHttp.getEntityMap(LEAVE_URL + id)
        Number workingDays = entity.workingDays as Number
        assertTrue(workingDays != null, 'workingDays must be calculated for the probe leave')
        return workingDays.intValue()
    }

    private static Map<String, Object> leaveBody(LocalDate dateFrom, LocalDate dateTo) {
        return [
                dateFrom: dateFrom.toString(),
                dateTo  : dateTo.toString(),
        ] as Map<String, Object>
    }

    private static Map<String, Object> absenceBody(String absenceType, LocalDate date) {
        return [
                absenceType: absenceType,
                timeFrom   : date.toString() + 'T08:30:00',
                timeTo     : date.toString() + 'T17:30:00',
                // HO, Privat and CourseAttendance require a comment note
                commentNote: [
                        text: [
                                content: [
                                        [type: 'text', value: 'Previous month validation scenario'],
                                ],
                        ],
                ],
        ] as Map<String, Object>
    }

    private static List<String> absenceTypeCodes() {
        List<String> codes = []
        TestContext.withUserAndApp(TestContext.getRandomUserInRole('SS_PMO'), 'gko', () -> {
            List<Map<String, Object>> types = TestHttp.getRql(ABSENCE_TYPE_URL, '')
            types.each { Map<String, Object> type -> codes.add(type.code as String) }
        })
        return codes
    }

    /**
     * Asserts a 400 model validation error whose reason mentions {@code dateFrom}.
     * When {@code expectsBoundary} is true, the reason must also mention the first day of the
     * previous month (twomonthsback); otherwise it must not (previousmonth).
     */
    private static void assertDateError(Response response, LocalDate dateFrom, LocalDate boundary,
                                        boolean expectsBoundary) {
        assertEquals(400, response.statusCode(), 'Date must be rejected with HTTP 400')
        Map body = response.body().as(Map)

        List<String> messages = reasons(body)
        assertTrue(messages.any { String m -> m != null && m.contains(dateFrom.toString()) },
                "Validation reason must mention the rejected date ${dateFrom}: ${messages}")
        if (expectsBoundary) {
            assertTrue(messages.any { String m -> m != null && m.contains(boundary.toString()) },
                    "twomonthsback reason must mention the earliest allowed date ${boundary}: ${messages}")
        } else {
            assertTrue(messages.every { String m -> m == null || !m.contains(boundary.toString()) },
                    "previousmonth reason must not mention the earliest allowed date ${boundary}: ${messages}")
        }
    }

    private static List<String> reasons(Map body) {
        Map hints = body.hints as Map
        List reasons = hints?.reasons as List
        if (reasons) {
            return reasons.collect { Object r -> r instanceof Map ? (r as Map).message as String : r as String }
        }
        List all = body.allMessages as List
        if (all) {
            return all.collect { Object m -> m as String }
        }
        return [body.message as String]
    }
}

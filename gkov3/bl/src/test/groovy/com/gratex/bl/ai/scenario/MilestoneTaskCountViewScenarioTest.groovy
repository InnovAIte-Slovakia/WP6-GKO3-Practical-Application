// Generated/modified by AI Kilo Code 7.8.27, used model deepseek-v4.1-flash
package com.gratex.bl.ai.scenario

import com.gratex.bl.ai.construction.pm.TaskConstructionTest
import com.gratex.bl.common.ProjectEntityTestBase
import com.gratex.bl.test.AbstractBaseTest
import com.gratex.bl.test.TestContext
import com.gratex.bl.test.TestHttp
import com.gratex.bl.test.TestSnapshot
import groovy.transform.CompileStatic
import org.junit.jupiter.api.BeforeAll
import org.junit.jupiter.api.Test

import static org.junit.jupiter.api.Assertions.assertEquals
import static org.junit.jupiter.api.Assertions.assertNotNull

@CompileStatic
class MilestoneTaskCountViewScenarioTest {

    @Delegate
    static ProjectEntityTestBase PROJECT_ENTITY_BASE_TEST = new ProjectEntityTestBase()

    private static final String APP = 'gko'
    private static final String PROJECT_CODE = 'PRJ-26-00012001'
    private static final String EMPTY_PROJECT_CODE = 'PRJ-26-00012002'
    private static final String URL = '/pm/milestone-task-count/'

    @BeforeAll
    static void snapshotLoad() {
        PROJECT_ENTITY_BASE_TEST.init()
        TestContext.withUserAndApp(TestContext.getRandomUserInRole('SS_PMO'), APP, () -> {
            File sqlFile = new File(AbstractBaseTest.getSnapshotRoot(TaskConstructionTest), 'taskConstructionDump2.sql')
            TestSnapshot.reloadTables(sqlFile)
            TestHttp.post('/cache/release', null, [:])
        })
    }

    @Test
    void returnsEveryMilestoneWithStateCounts() {
        List<Map<String, Object>> rows = fetch("eq(parentProject,${PROJECT_CODE})&sort(name)")

        assertEquals(5, rows.size())

        Map<String, Object> counted = byCode(rows, 'MIL-26-00003704')
        assertNotNull(counted)
        assertEquals('inProgress', stateCode(counted))
        assertEquals('In Progress', stateName(counted))
        assertEquals(22, number(counted.get('total')))
        assertEquals(1, stateCount(counted, 'initial'))
        assertEquals(6, stateCount(counted, 'inProgress'))
        assertEquals(2, stateCount(counted, 'waiting'))
        assertEquals(3, stateCount(counted, 'completed'))
        assertEquals(3, stateCount(counted, 'testing'))
        assertEquals(2, stateCount(counted, 'approved'))
        assertEquals(5, stateCount(counted, 'canceled'))
        assertEquals('state', stateColorPalette(counted, 'initial'))
        assertEquals('yellow-700', stateColorId(counted, 'initial'))
        assertEquals('orange-700', stateColorId(counted, 'inProgress'))
        assertEquals('gray-600', stateColorId(counted, 'canceled'))
        assertEquals('Yellow 700', stateColorCode(counted, 'initial').get('name'))
        assertEquals('#FBC02D', stateColorCode(counted, 'initial').get('color'))

        Map<String, Object> empty = byCode(rows, 'MIL-26-00003701')
        assertNotNull(empty)
        assertEquals('canceled', stateCode(empty))
        assertEquals('Canceled', stateName(empty))
        assertEquals(0, number(empty.get('total')))
        assertEquals(0, stateCount(empty, 'inProgress'))
    }

    @Test
    void filtersByMilestoneState() {
        List<Map<String, Object>> rows = fetch("eq(parentProject,${PROJECT_CODE})&eq(state,inProgress)&sort(name)")

        assertEquals(2, rows.size())
        assertEquals('MIL-26-00003704', rows[0].get('code'))
        assertEquals('MIL-26-00003705', rows[1].get('code'))
    }

    @Test
    void filtersByTaskStateCount() {
        List<Map<String, Object>> rows = fetch("eq(parentProject,${PROJECT_CODE})&gt(inProgress.count,0)")

        assertEquals(1, rows.size())
        assertEquals('MIL-26-00003704', rows[0].get('code'))
    }

    @Test
    void combinesCountFilterWithSort() {
        List<Map<String, Object>> rows = fetch(
                "eq(parentProject,${PROJECT_CODE})&and(gt(inProgress.count,0),eq(state,inProgress))&sort(-total)")

        assertEquals(1, rows.size())
        assertEquals('MIL-26-00003704', rows[0].get('code'))
        assertEquals(22, number(rows[0].get('total')))
    }

    @Test
    void sortsByTotalDescending() {
        List<Map<String, Object>> rows = fetch("eq(parentProject,${PROJECT_CODE})&sort(-total)")

        assertEquals(5, rows.size())
        assertEquals('MIL-26-00003704', rows[0].get('code'))
        assertEquals(22, number(rows[0].get('total')))
    }

    @Test
    void doesNotMixProjects() {
        List<Map<String, Object>> rows = fetch("eq(parentProject,${EMPTY_PROJECT_CODE})")

        assertEquals(0, rows.size())
    }

    private static List<Map<String, Object>> fetch(String rql) {
        return TestContext.withUserAndApp(TestContext.getRandomUserInRole('SS_PMO'), APP, () -> {
            return TestHttp.getRql(URL, rql)
        })
    }

    private static Map<String, Object> byCode(List<Map<String, Object>> rows, String code) {
        return rows.find { Map<String, Object> row -> row.get('code') == code }
    }

    private static int number(Object value) {
        return ((Number) value).intValue()
    }

    private static int stateCount(Map<String, Object> row, String state) {
        return number(stateObject(row, state).get('count'))
    }

    private static String stateColorPalette(Map<String, Object> row, String state) {
        return (String) stateObject(row, state).get('colorPalette')
    }

    private static String stateColorId(Map<String, Object> row, String state) {
        return (String) stateObject(row, state).get('colorId')
    }

    private static Map<String, Object> stateColorCode(Map<String, Object> row, String state) {
        return (Map<String, Object>) stateObject(row, state).get('colorCode')
    }

    private static Map<String, Object> stateObject(Map<String, Object> row, String state) {
        return (Map<String, Object>) row.get(state)
    }

    private static String stateCode(Map<String, Object> row) {
        return (String) ((Map<String, Object>) row.get('state')).get('code')
    }

    private static String stateName(Map<String, Object> row) {
        return (String) ((Map<String, Object>) row.get('state')).get('name')
    }
}

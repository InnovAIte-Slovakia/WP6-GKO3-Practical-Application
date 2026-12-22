// Modified by AI Kilo Code 7.4.22-gratex-016, used model deepseek-v4.1-flash: @BeforeAll setup wrapped in TestContext.withUserAndApp (base test init kept outside)
package com.gratex.bl.ai.scenario

import com.gratex.bl.common.ProjectEntityTestBase
import com.gratex.bl.test.AbstractBaseTest
import com.gratex.bl.test.TestContext
import com.gratex.bl.test.TestHttp
import com.gratex.bl.test.TestSnapshot
import groovy.transform.CompileStatic
import io.restassured.response.Response
import org.junit.jupiter.api.BeforeAll
import org.junit.jupiter.api.Test

/**
 * Scenario test that creates a task and updates its solution twice.
 */
@CompileStatic
class TaskUpdateSolution {

    private static final String APP = 'gko'
    private static final String TASK_URL = '/pm/task/'

    @Delegate
    static ProjectEntityTestBase projectEntityBaseTest = new ProjectEntityTestBase()

    @BeforeAll
    static void snapshotLoad() {
        projectEntityBaseTest.init()
        TestContext.withUserAndApp(TestContext.getRandomUserInRole('SS_PMO'), APP, () -> {
            File sqlFile = new File(
                AbstractBaseTest.getSnapshotRoot('ProjectEntitiesConstructionTest'),
                'projectEntitiesConstructionDump.sql')
            TestSnapshot.reloadTables(sqlFile)
            TestHttp.post('/cache/release', null, [:])
        })
    }

    @Test
    void taskUpdateSolution() {
        Map<String, Object> body = [
            name: 'task to update',
            taskPriority: 'critical',
            parentItem: 'PRJ-26-00000001',
        ] as Map<String, Object>
        TestContext.withUserAndApp('ss.pmo', APP, () -> {
            Response entity = TestHttp.createEntity(TASK_URL, body)
            Map<String, Object> updateBody = [
                solution: [
                    text: [
                        content: [
                            [ // type: noteTypeCode,
                              value: "Test task solution - ${System.currentTimeMillis()}"]
                        ]
                    ]
                ]
            ] as Map<String, Object>
            String id = TestHttp.id(entity)
            TestHttp.updateEntity(TASK_URL + id, updateBody)
            updateBody = [
                solution: [
                    text: [
                        content: [
                            [
                                noteType: 'comment',
                                value: 'Changed solution']
                        ]
                    ]
                ]
            ] as Map<String, Object>
            TestHttp.updateEntity(TASK_URL + id, updateBody)
        })
    }

}

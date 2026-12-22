// Modified by AI Kilo Code 7.4.22-gratex-016, used model deepseek-v4.1-flash: @BeforeAll setup wrapped in TestContext.withUserAndApp (base test init kept outside)
package com.gratex.bl.ai.simulation

import com.gratex.bl.common.ProjectEntityTestBase
import com.gratex.bl.test.TestContext
import com.gratex.bl.test.TestHttp
import com.gratex.bl.test.TestSnapshot
import groovy.transform.CompileStatic
import io.restassured.response.Response
import org.junit.jupiter.api.BeforeAll
import org.junit.jupiter.api.Test

/**
 * Scenario test verifying that a task update with a negative progress is rejected.
 */
@CompileStatic
class TaskUpdateNegativeProgress {

    @Delegate
    static ProjectEntityTestBase projectEntityTestBase = new ProjectEntityTestBase()

    private static final String APP = 'gko'
    private static final String ROLE_SS_PMO = 'SS_PMO'
    private static final String LIMIT_ONE = 'limit(1)'
    private static final String TASK_URL = '/pm/task/'
    private static final String TASK_PRIO_URL = '/pm/task-priority/'

    @BeforeAll
    static void loadSnapshot() {
        projectEntityTestBase.init()
        TestContext.withUserAndApp(TestContext.getRandomUserInRole(ROLE_SS_PMO), APP, () -> {
            File sqlFile = new File(
                projectEntityTestBase.getSnapshotRoot('ProjectEntitiesConstructionTest'),
                'projectEntitiesConstructionDump.sql')
            TestSnapshot.reloadTables(sqlFile)
            TestHttp.post('/cache/release', null, [:])
        })
    }

    @Test
    void taskWithNegativeProgress() {
        TestContext.withUserAndApp(TestContext.getRandomUserInRole(ROLE_SS_PMO), APP, () -> {
            Map<String, Object> priority = TestHttp.getRql(TASK_PRIO_URL, LIMIT_ONE)[0]
            Map<String, Object> parent = TestHttp.getRql('/pm/project/', LIMIT_ONE)[0]
            Map<String, Object> body = [
                name : 'Task update negative progress',
                taskPriority : priority.code,
                parentItem: parent.code,
                solver: 'sd-sqaghead',
            ]
            Response task = TestHttp.createEntity(TASK_URL, body)
            String taskCode = TestHttp.id(task)
            TestHttp.updateWorkflowEntity("${TASK_URL}${taskCode}", 'startWork', [:])
            TestHttp.updateEntity("${TASK_URL}${taskCode}", [progress: -1.5], 400)
        })
    }

}

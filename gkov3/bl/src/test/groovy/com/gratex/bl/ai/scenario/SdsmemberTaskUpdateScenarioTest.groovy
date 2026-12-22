// Generated/modified by AI Kilo Code 7.4.22-gratex-016, used model gti-litellm/deepseek-v4.1-flash
package com.gratex.bl.ai.scenario

import com.gratex.bl.common.ProjectEntityTestBase
import com.gratex.bl.test.TestContext
import com.gratex.bl.test.TestHttp
import groovy.transform.CompileStatic
import org.junit.jupiter.api.BeforeAll
import org.junit.jupiter.api.Test

import static com.gratex.bl.test.TestHttp.createEntity
import static com.gratex.bl.test.TestHttp.getRql
import static com.gratex.bl.test.TestHttp.updateWorkflowEntity

/**
 * Literal rewrite of the captured browser request PUT /pm/task/TSK-26-00014172
 * made by user sd.sdsmember. The task is expected to exist in the migrated database;
 * no snapshot is loaded and no data is prepared.
 */
@CompileStatic
class SdsmemberTaskUpdateScenarioTest {

    private static final ProjectEntityTestBase PROJECT_ENTITY_BASE_TEST = new ProjectEntityTestBase()

    private static final String APP = 'gko'
    private static final String USER = 'ss.pmo'

    @BeforeAll
    static void initEnv() {
        PROJECT_ENTITY_BASE_TEST.init()
    }

    @Test
    void createTask() {
        TestContext.withUserAndApp(USER, APP, () -> {
            createEntity('/pm/task/', [

                        "name": "sd sdsmember test task",
                        "parentMilestone": "MIL-26-000480",

                        "solver": null,
                        "dueDate": "2026-11-30",
                        "taskPriority":  "high",

                        "tester": null,
                        "approver": null,
                        "analyst": null,
                        "taskType": "impl",
                        "startDate": null,
                        "ranking": 5,
                        "waitingFor": null,
                        "environment": null,
                        "progress": null,
                        "category": null,
                        "lob": null,
                        "projectTags": [],
                        "descriptionNote": [
                        "text": [
                            "content": [
                                    [
                                        "value": "werwer wewer"
                                    ]
                            ]
                        ]],

                        "parentItem": "GKOv3"

            ] as Map<String, Object>)
        })
    }


    @Test
    void updateTask() {
        TestContext.withUserAndApp(USER, APP, () -> {
            updateWorkflowEntity('/pm/task/TSK-26-00014542', 'update', """
{
"workTimeNote":{"text":{"content":[{"value":"test v2"}]},"attachments":[],
"workDate":"2026-12-17","workHours":"PT5H","user":{"code":"employee13"}}

}
""")
        })
    }

    @Test
    void testCommunication() {
        TestContext.withUserAndApp(USER, APP, () -> {
            getRql('/pm/work-communication-item/', 'eq(entityId,TSK-26-00014541)')
        })
    }


}

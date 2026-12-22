// Generated/modified by AI Kilo Code 7.4.22-gratex-016, used model gti-litellm/deepseek-v4.1-flash
package com.gratex.bl.ai.scenario

import com.gratex.bl.common.ProjectEntityTestBase
import com.gratex.bl.test.TestContext
import com.gratex.bl.test.TestHttp
import groovy.transform.CompileStatic
import org.junit.jupiter.api.BeforeAll
import org.junit.jupiter.api.Test

/**
 * Literal rewrite of the captured browser request PUT /pm/task/TSK-26-00014172
 * made by user sd.sdsmember. The task is expected to exist in the migrated database;
 * no snapshot is loaded and no data is prepared.
 */
@CompileStatic
class CreateInfoScenarioTest {

    private static final ProjectEntityTestBase PROJECT_ENTITY_BASE_TEST = new ProjectEntityTestBase()

    private static final String APP = 'gko'
    private static final String USER = 'ss.pmo'

    @BeforeAll
    static void initEnv() {
        PROJECT_ENTITY_BASE_TEST.init()
    }

    @Test
    void getCreateInfo() {
        TestContext.withUserAndApp(USER, APP, () -> {
            def result = TestHttp.get('/brq/data-access/create-info')
        })
    }
}

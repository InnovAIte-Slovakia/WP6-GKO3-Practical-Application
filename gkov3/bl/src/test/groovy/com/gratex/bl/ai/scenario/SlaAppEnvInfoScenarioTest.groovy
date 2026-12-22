// Generated/modified by AI Kilo Code 7.4.22-gratex-016, used model gti-litellm/deepseek-v4.1-flash
package com.gratex.bl.ai.scenario

import com.gratex.bl.common.ProjectEntityTestBase
import com.gratex.bl.common.TestBase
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
class SlaAppEnvInfoScenarioTest {

    private static final String APP = 'sla'
    private static final String USER = 'customer1'

    @BeforeAll
    static void initEnv() {
        new TestBase().init()
    }

    @Test
    void environmentInfo() {
        TestContext.withUserAndApp(USER, APP, () -> {
            TestHttp.get('/environment/info')
        })
    }
}

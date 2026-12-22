// Modified by AI Kilo Code 7.4.22-gratex-016, used model deepseek-v4.1-flash: @BeforeAll setup wrapped in TestContext.withUserAndApp (base test init kept outside)
package com.gratex.bl.ai.scenario

import com.gratex.bl.ai.construction.pm.TaskConstructionTest
import com.gratex.bl.common.ProjectEntityTestBase
import com.gratex.bl.test.TestContext
import com.gratex.bl.test.TestHttp
import com.gratex.bl.test.TestSnapshot
import groovy.transform.CompileStatic
import org.junit.jupiter.api.BeforeAll
import org.junit.jupiter.api.Test
import org.slf4j.Logger
import org.slf4j.LoggerFactory

/**
 * Scenario test resolving task role memberships (tester, solver, approver, analyst,
 * project member) through ProjectEntityTestBase and logging them per task.
 */
@CompileStatic
class TaskWithUser {

    private static final Logger LOG = LoggerFactory.getLogger(TaskWithUser)

    private static final ProjectEntityTestBase PROJECT_ENTITY_BASE_TEST = new ProjectEntityTestBase()

    private static final String TASK_URL = '/pm/task/'
    private static final String USER = 'sd.head'
    private static final String APP = 'gko'

    @BeforeAll
    public static void initEnv() {
        PROJECT_ENTITY_BASE_TEST.init()
        TestContext.withUserAndApp(TestContext.getRandomUserInRole('SS_PMO'), APP, () -> {
            File sqlFile = new File(PROJECT_ENTITY_BASE_TEST.getSnapshotRoot(TaskConstructionTest),
                    'taskConstructionDump2.sql')
            TestSnapshot.reloadTables(sqlFile)
            TestHttp.post('/cache/release', null, [:])
        })
    }

    @Test
    void test() {
        TestContext.withUserAndApp(USER, APP, () -> {
            // Fetch tasks from the app instead of hardcoding codes
            // Generated/modified by AI Kilo Code 7.4.22-gratex-016, used model glm-5.3-flash
            List<Map<String, Object>> tasks = TestHttp.getRql(TASK_URL, '')
            tasks.each { entity ->
                printTaskRoles(entity)
            }
        })
    }

    private static void printTaskRoles(Map<String, Object> entity) {
        List<String> testers = PROJECT_ENTITY_BASE_TEST.entityRolesUsers(entity, ['@tester'])
        List<String> solver = PROJECT_ENTITY_BASE_TEST.entityRolesUsers(entity, ['@solver'])
        List<String> approver = PROJECT_ENTITY_BASE_TEST.entityRolesUsers(entity, ['@approver'])
        List<String> analyst = PROJECT_ENTITY_BASE_TEST.entityRolesUsers(entity, ['@analyst'])
        List<String> projMem = PROJECT_ENTITY_BASE_TEST.entityRolesUsers(entity, ['@projectMember'])
        LOG.info('TASK {} | Testers: {} | solvers: {} | approver: {} | analyst: {} | projMem: {}',
                entity.code, testers, solver, approver, analyst, projMem)
        LOG.info('--------------------------------------------------------------')
    }

}

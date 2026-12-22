package com.gratex.bl.init

import com.gratex.bl.common.TestBase
import com.gratex.bl.test.TestContext
import com.gratex.bl.test.TestHttp
import com.gratex.bl.test.TestSnapshot
import groovy.transform.CompileStatic
import org.junit.jupiter.api.Test

/**
 * Generated/modified by AI Kilo Code 7.4.22-gratex-016, used model deepseek-v4-flash
 */
@CompileStatic
class MigrationDump {

    private static final TestBase BASE_TEST = new TestBase()

    @Test
    void exportMigrationDump() {
        // Initialize the test context
        BASE_TEST.init()

        // Authenticate and warm up caches
        TestContext.withUserAndApp('ss.pmo', 'gko', () -> {
            TestHttp.post('/cache/release', null, [:])
        })

        // Resolve the snapshot root directory
        File snapshotRoot = BASE_TEST.getSnapshotRoot('MigrationDump')

        // Define output files
        File sqlFile = new File(snapshotRoot, 'migrationDump.sql')
        File jsonFile = new File(snapshotRoot, 'migrationDump.json')

        // Export the current database state
        TestSnapshot.exportSql(sqlFile)
        TestSnapshot.exportJson(jsonFile)
    }

}

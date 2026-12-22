// Generated/modified by AI Kilo Code 7.4.22-gratex-016, used model deepseek-v4.1-flash
// Modified by AI Kilo Code 7.4.22-gratex-016, used model deepseek-v4.1-flash: appended limit, investmentAction and milestone as the last ordered steps
// Modified by AI Kilo Code 7.4.22-gratex-016, used model deepseek-v4.1-flash: added nextStepDateConfig before milestone (milestone stays the suite snapshot source)
// Modified by AI Kilo Code 7.4.22-gratex-016, used model gti-litellm/deepseek-v4.1-flash: added SlaAppUserInfo (one SLA user per company) before ProjectMember, which resolves its supervisor from those SLA users; milestone stays the suite snapshot source
// Modified by AI Kilo Code 7.4.22-gratex-016, used model gti-litellm/deepseek-v4.1-flash: removed the SlaAppUserInfo construction step; ProjectMember now loads the ProjectRole snapshot directly
// Modified by AI Kilo Code 7.8.1-gratex-019, used model litellm/deepseek-v4.1-flash: Limit now runs last on top of the Milestone snapshot so the suite snapshot carries the project limit required by SLA deliverService
package com.gratex.bl.ai.construction.pm.project

import com.gratex.bl.ai.construction.ServiceTypeConstructionTest
import com.gratex.bl.test.AbstractBaseTest
import groovy.transform.CompileStatic
import org.junit.jupiter.api.AfterAll
import org.junit.jupiter.api.Assumptions
import org.junit.jupiter.api.DisplayName
import org.junit.jupiter.api.MethodOrderer
import org.junit.jupiter.api.Order
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.TestMethodOrder
import org.junit.platform.launcher.Launcher
import org.junit.platform.launcher.LauncherDiscoveryRequest
import org.junit.platform.launcher.core.LauncherDiscoveryRequestBuilder
import org.junit.platform.launcher.core.LauncherFactory
import org.junit.platform.launcher.listeners.SummaryGeneratingListener
import org.junit.platform.launcher.listeners.TestExecutionSummary
import org.slf4j.Logger
import org.slf4j.LoggerFactory

import java.nio.file.Files
import java.nio.file.StandardCopyOption
import java.util.Locale

import static org.junit.jupiter.api.Assertions.fail
import static org.junit.platform.engine.discovery.DiscoverySelectors.selectClass

/**
 * Ordered construction suite for the PM project-configuration entities in this package.
 *
 * The construction tests are coupled through the snapshots they load and export. Each test
 * reloads the dump produced by a prerequisite test in {@code @BeforeAll} and exports its own
 * dump in {@code @AfterAll}, so the prerequisite must run to completion first:
 *
 * <pre>
 * ControllingProject  (independent, emptyDump)
 * Company             (independent, emptyDump)
 *   +- Project        (loads companyConstructionDump)
 *        +- ProjectTag             (loads projectConstructionDump)
 *        +- ProjectEnvironment     (loads projectConstructionDump)
 *             +- ServiceType       (loads projectConstructionDump)
 *             +- ProjectLob        (loads projectEnvironmentConstructionDump)
 *                  +- ProjectPriority  (loads projectLobConstructionDump)
 *                       +- ProjectRole (loads projectPriorityConstructionDump)
 *                            +- ProjectMember (loads projectRoleConstructionDump)
 *                                 +- InvestmentAction (loads projectMemberConstructionDump)
 *                                 +- NextStepDateConfig (loads projectMemberConstructionDump)
 *                                 +- Milestone (loads projectMemberConstructionDump)
 *                                 +- Limit (loads milestoneConstructionDump, runs last)
 * </pre>
 *
 * Confirmed load order after the FreeTag removal:
 * <ul>
 *   <li>strictly consecutive: Company -&gt; Project -&gt; ProjectEnvironment -&gt; ServiceType
 *       -&gt; ProjectLob -&gt; ProjectPriority -&gt; ProjectRole -&gt; ProjectMember</li>
 *   <li>ProjectMember loads the ProjectRole snapshot and resolves its supervisor member from
 *       the SlaAppUserInfo web service of the project's customer company. Its exported dump
 *       therefore also contains the resolved SLA user references, so the later branches
 *       inherit them</li>
 *   <li>InvestmentAction, NextStepDateConfig and Milestone load the ProjectMember snapshot
 *       (branches reached after ProjectMember)</li>
 *   <li>Limit loads the Milestone snapshot and runs last, so the suite snapshot carries both
 *       the milestones and the project limit required by the SLA deliverService action</li>
 *   <li>ProjectTag loads the Project snapshot (a branch, but an earlier step)</li>
 *   <li>Limit is the last step, so its dump is the suite snapshot source</li>
 *   <li>ControllingProject is independent (emptyDump)</li>
 * </ul>
 *
 * After the last step the suite copies that step's exported dump to
 * {@code ProjectConfigurationConstructionSuiteTest/projectConfigurationConstructionSuiteDump.*},
 * so the suite snapshot always matches the snapshot of the last executed construction test.
 * Adding a new ordered step at the end automatically becomes the source of the suite snapshot.
 *
 * The tests are executed through the JUnit Platform Launcher from ordered methods so that the
 * declared sequence is guaranteed (the JUnit Suite Engine does not guarantee @SelectClasses
 * order). A failed step aborts all dependent steps via an assumption.
 *
 * Run only this suite with:
 * {@code ./gradlew :bl-gko:test --tests "com.gratex.bl.ai.construction.pm.project.ProjectConfigurationConstructionSuiteTest"}
 *
 * Generated/modified by AI Kilo Code 7.4.22-gratex-016, used model deepseek-v4.1-flash
 */
@CompileStatic
@TestMethodOrder(MethodOrderer.OrderAnnotation)
@DisplayName('PM project configuration construction suite')
class ProjectConfigurationConstructionSuiteTest {

    private static final Logger LOG = LoggerFactory.getLogger(ProjectConfigurationConstructionSuiteTest)

    private static boolean previousStepFailed = false

    private static Class<?> lastExecutedStep = null

    @Test
    @Order(1)
    void controllingProjectConstruction() {
        runStep(ControllingProjectConstructionTest)
    }

    @Test
    @Order(2)
    void companyConstruction() {
        runStep(CompanyConstructionTest)
    }

    @Test
    @Order(3)
    void projectConstruction() {
        runStep(ProjectConstructionTest)
    }

    @Test
    @Order(4)
    void projectTagConstruction() {
        runStep(ProjectTagConstructionTest)
    }

    @Test
    @Order(5)
    void projectEnvironmentConstruction() {
        runStep(ProjectEnvironmentConstructionTest)
    }

    @Test
    @Order(6)
    void serviceTypeConstruction() {
        runStep(ServiceTypeConstructionTest)
    }

    @Test
    @Order(8)
    void projectLobConstruction() {
        runStep(ProjectLobConstructionTest)
    }

    @Test
    @Order(9)
    void projectPriorityConstruction() {
        runStep(ProjectPriorityConstructionTest)
    }

    @Test
    @Order(10)
    void projectRoleConstruction() {
        runStep(ProjectRoleConstructionTest)
    }

    @Test
    @Order(12)
    void projectMemberConstruction() {
        runStep(ProjectMemberConstructionTest)
    }

    @Test
    @Order(14)
    void investmentActionConstruction() {
        runStep(InvestmentActionConstructionTest)
    }

    @Test
    @Order(15)
    void nextStepDateConfigConstruction() {
        runStep(NextStepDateConfigConstructionTest)
    }

    @Test
    @Order(16)
    void milestoneConstruction() {
        runStep(MilestoneConstructionTest)
    }

    @Test
    @Order(17)
    void limitConstruction() {
        runStep(LimitConstructionTest)
    }

    /**
     * Executes one construction test as an isolated JUnit Platform test run and fails the
     * current suite step when the executed test does not complete successfully.
     *
     * @param testClass construction test class to execute
     */
    private static void runStep(Class<?> testClass) {
        Assumptions.assumeFalse(previousStepFailed,
                "Skipped because a previous construction step failed")

        // Construction dumps are exported only when allTestRun() is true. The counters in
        // AbstractBaseTest are JVM-wide, so reset them to guarantee the export for this step
        // even when the suite runs together with other tests in the same Gradle worker.
        AbstractBaseTest.testCounter.set(0L)
        AbstractBaseTest.totalTestCount = 0L

        LauncherDiscoveryRequest request = LauncherDiscoveryRequestBuilder.request()
                .selectors(selectClass(testClass))
                .build()

        Launcher launcher = LauncherFactory.create()
        SummaryGeneratingListener listener = new SummaryGeneratingListener()
        launcher.execute(request, listener)

        TestExecutionSummary summary = listener.getSummary()
        if (summary.getTestsFoundCount() == 0L) {
            previousStepFailed = true
            fail("No tests discovered for ${testClass.name}")
        }

        for (TestExecutionSummary.Failure failure : summary.getFailures()) {
            LOG.error("Construction step '{}' failed.", testClass.simpleName, failure.getException())
        }

        if (summary.getTestsFailedCount() > 0L || summary.getTestsSucceededCount() == 0L) {
            previousStepFailed = true
            fail("Construction step ${testClass.simpleName} failed " +
                    "(found=${summary.getTestsFoundCount()}, " +
                    "succeeded=${summary.getTestsSucceededCount()}, " +
                    "failed=${summary.getTestsFailedCount()}, " +
                    "aborted=${summary.getTestsAbortedCount()})")
        }

        lastExecutedStep = testClass
        LOG.info("Construction step '{}' finished: {} test(s) succeeded.",
                testClass.simpleName, summary.getTestsSucceededCount())
    }

    /**
     * Exports the suite snapshot as a byte-for-byte copy of the dump produced by the last
     * successfully executed construction step. This keeps the suite snapshot correct when new
     * construction tests are appended to the ordered suite.
     */
    @AfterAll
    static void exportSuiteSnapshot() {
        if (previousStepFailed) {
            LOG.warn('Skipping suite snapshot because a construction step failed.')
            return
        }
        if (lastExecutedStep == null) {
            LOG.warn('Skipping suite snapshot because no construction step was executed.')
            return
        }

        File sourceRoot = AbstractBaseTest.getSnapshotRoot(lastExecutedStep)
        String dumpBaseName = dumpBaseName(lastExecutedStep)
        File sourceSql = new File(sourceRoot, "${dumpBaseName}.sql")
        File sourceJson = new File(sourceRoot, "${dumpBaseName}.json")

        File suiteRoot = AbstractBaseTest.getSnapshotRoot(ProjectConfigurationConstructionSuiteTest)
        if (!suiteRoot.exists() && !suiteRoot.mkdirs()) {
            throw new IllegalStateException("Cannot create suite snapshot directory: ${suiteRoot}")
        }

        copySnapshot(sourceSql, new File(suiteRoot, 'projectConfigurationConstructionSuiteDump.sql'))
        copySnapshot(sourceJson, new File(suiteRoot, 'projectConfigurationConstructionSuiteDump.json'))

        LOG.info("Exported suite snapshot from last step '{}'.", lastExecutedStep.simpleName)
    }

    private static void copySnapshot(File source, File target) {
        if (!source.isFile()) {
            throw new IllegalStateException(
                    "Last construction step did not export its snapshot: ${source}")
        }
        Files.copy(source.toPath(), target.toPath(), StandardCopyOption.REPLACE_EXISTING)
    }

    /**
     * Derives the dump file base name from a construction test class name, e.g.
     * {@code ProjectMemberConstructionTest -> projectMemberConstructionDump}.
     */
    private static String dumpBaseName(Class<?> testClass) {
        String entityName = testClass.getSimpleName().replace('ConstructionTest', '')
        return entityName.substring(0, 1).toLowerCase(Locale.ROOT) +
                entityName.substring(1) + 'ConstructionDump'
    }
}

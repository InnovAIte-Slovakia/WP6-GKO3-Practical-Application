// Generated/modified by AI Kilo Code 7.8.40, used model litellm/google/claude-sonnet-5-5
package com.gratex.bl.ai.scenario

import com.gratex.bl.common.ProjectEntityTestBase
import com.gratex.bl.init.InitDump
import com.gratex.bl.test.AbstractBaseTest
import com.gratex.bl.test.TestContext
import com.gratex.bl.test.TestHttp
import com.gratex.bl.test.TestSnapshot
import groovy.transform.CompileStatic
import io.restassured.response.Response
import org.junit.jupiter.api.BeforeAll
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test

import static org.junit.jupiter.api.Assertions.assertEquals
import static org.junit.jupiter.api.Assertions.assertFalse
import static org.junit.jupiter.api.Assertions.assertNotNull
import static org.junit.jupiter.api.Assertions.assertTrue

/**
 * End-to-end scenario of the allowed set on a real database and a running application.
 *
 * <p>Covers the facts the unit tests cannot prove:</p>
 * <ul>
 *   <li>{@code GET /notification/allowed-set} returns exactly the items of the profile, all on,
 *   when the user has no override,</li>
 *   <li>a user may switch an allowed item off with an override, and the item shows as off,</li>
 *   <li>an override that removes an item the profile does not allow is refused on save.</li>
 * </ul>
 *
 * <p>Generated/modified by AI Kilo Code 7.8.40, used model litellm/google/claude-sonnet-5-5</p>
 */
@CompileStatic
class NotificationAllowedSetScenarioTest {

    @Delegate
    static ProjectEntityTestBase projectEntityBaseTest = new ProjectEntityTestBase()

    static final String PROFILE_URL = '/common/notification-profile-task/'
    static final String OVERRIDE_URL = '/common/notification-override/'
    static final String ALLOWED_SET_URL = '/notification/allowed-set'

    /** Fixed login with the {@code pm#office} token, same as the other notification scenarios. */
    static final String ACTOR = 'ss.pmo'

    @BeforeAll
    static void snapshotLoad() {
        projectEntityBaseTest.init()
        TestContext.withUserAndApp(ACTOR, 'gko', () -> {
            File sqlFile = new File(AbstractBaseTest.getSnapshotRoot(InitDump), 'emptyDump.sql')
            TestSnapshot.reloadTables(sqlFile)
            TestHttp.post('/cache/release', null, [:])
        })
    }

    /** Removes profiles and overrides left by an earlier method so each test sees only its own. */
    @BeforeEach
    void cleanNotificationTables() {
        TestSnapshot.sql.execute('DELETE FROM "public"."global.common.notificationOverride"')
        TestSnapshot.sql.execute('DELETE FROM "public"."global.common.notificationProfileTask"')
    }

    @Test
    void allowedSetListsExactlyTheProfileItemsAllOnWithoutOverride() {
        String profileCode = createProfile('Allowed set base', [
                states     : ['inProgress', 'testing'],
                transitions: [],
                fields     : ['TSK.taskPriority'],
        ])

        Map view = allowedSet(profileCode)

        assertEquals(profileCode, view.profile as String)
        List<Map> items = (List<Map>) view.items
        assertEquals(['inProgress', 'testing', 'TSK.taskPriority'], items.collect { it.code as String })
        assertTrue(items.every { it.enabled == true }, "every item should be on: ${items}")
        assertEquals(null, view.overrideCode)
    }

    @Test
    void userRemovesAllowedStateAndItShowsOff() {
        String profileCode = createProfile('Allowed set remove', [
                states: ['inProgress', 'testing'],
                fields: ['TSK.taskPriority'],
        ])
        createOverride(profileCode, [removeStates: ['testing']])

        Map view = allowedSet(profileCode)

        List<Map> items = (List<Map>) view.items
        Map testing = items.find { it.code == 'testing' }
        Map inProgress = items.find { it.code == 'inProgress' }
        assertNotNull(testing, 'the allowed state must stay in the list')
        assertFalse(testing.enabled as boolean, 'the removed state must show as off')
        assertTrue(inProgress.enabled as boolean, 'the other state stays on')
        assertNotNull(view.overrideCode, 'the override the user made must be reported')
    }

    @Test
    void overrideRemovingItemNotAllowedByProfileIsRefused() {
        String profileCode = createProfile('Allowed set refuse', [
                states: ['inProgress'],
                fields: ['TSK.taskPriority'],
        ])

        TestContext.withUserAndApp(ACTOR, 'gko', () -> {
            Response response = TestHttp.post(OVERRIDE_URL, null, [
                    name        : 'Allowed set refused override',
                    subjectType : 'USER',
                    profileType : 'notificationProfileTask',
                    profile     : profileCode,
                    removeStates: ['canceled'],
            ] as Map<String, Object>)
            assertEquals(400, response.statusCode(),
                    "override removing a state the profile does not allow must be refused: ${response.asString()}")
        })
    }

    // ------------------------------------------------------------------
    // Helpers
    // ------------------------------------------------------------------

    private static Map allowedSet(String profileCode) {
        return TestContext.withUserAndApp(ACTOR, 'gko', () -> {
            Response response = TestHttp.get("${ALLOWED_SET_URL}?profile=${profileCode}".toString())
            response.as(Map) as Map
        })
    }

    private static String createProfile(String name, Map<String, Object> body) {
        return TestContext.withUserAndApp(ACTOR, 'gko', () -> {
            Map<String, Object> payload = new LinkedHashMap<>()
            payload.put('name', name)
            payload.putAll(body)
            TestHttp.id(TestHttp.createEntity(PROFILE_URL, payload))
        })
    }

    private static void createOverride(String profileCode, Map<String, Object> body) {
        TestContext.withUserAndApp(ACTOR, 'gko', () -> {
            Map<String, Object> payload = new LinkedHashMap<>()
            payload.put('name', 'Allowed set override')
            payload.put('subjectType', 'USER')
            payload.put('profileType', 'notificationProfileTask')
            payload.put('profile', profileCode)
            payload.putAll(body)
            Response response = TestHttp.createEntity(OVERRIDE_URL, payload)
            assertNotNull(TestHttp.id(response), 'override creation failed')
        })
    }
}

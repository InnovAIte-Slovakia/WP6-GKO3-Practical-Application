package com.gratex.bl.common

import com.gratex.bl.config.EnvironmentConfig
import com.gratex.bl.test.AbstractBaseTest
import com.gratex.bl.test.TestContext

// Generated/modified by AI Kilo Code 7.4.22-gratex-016, used model gti-litellm/deepseek-v4-flash

/**
 * Base test class providing utilities for working with project-connected entities (pm-prefix URLs).
 *
 * This class provides methods for:
 * - Resolving parent projects from entity path hierarchy
 * - Getting test user codes
 * - Finding users in roles (both entity-specific and global application roles)
 *
 * All methods work with entities that have pm-prefix URLs (project-connected entities like task, bug, issue, etc.)
 */
class TestBase extends AbstractBaseTest {
    static void init() {
        TestContext.init(new EnvironmentConfig())
    }

    TestBase() {
        init()
    }

    /**
     * Returns a list of all test user codes.
     *
     * @return list of user codes available in the test environment
     */
    static List<String> testUsers() {
        return TestContext.withUserAndApp(TestContext.getRandomUserInRole('SS_PMO'), 'gko', {
            TestContext.getUserCodes(TestContext.getUserLogins())
        })
    }

    /**
     * Collects user codes from a field value that may be a String, Map, or List.
     *
     * @param fieldValue the field value to extract codes from
     * @param collectedCodes the collection to add codes to
     */
    protected static void collectUserCodes(Object fieldValue, Collection<String> collectedCodes) {
        if (fieldValue instanceof String) {
            collectedCodes.add(fieldValue as String)
        } else if (fieldValue instanceof Map) {
            String code = (fieldValue as Map)['code'] as String
            if (code) collectedCodes.add(code)
        } else if (fieldValue instanceof List) {
            (fieldValue as List).each { item ->
                collectUserCodes(item, collectedCodes)
            }
        }
    }

    /**
     * Resolves a user code from a value that may be a Map or String.
     *
     * @param value the value to resolve (Map with 'code' field or String)
     * @return the user code or null if not found
     */
    protected static String resolveUserCode(Object value) {
        if (value instanceof Map) return (value as Map)['code'] as String
        if (value instanceof String) return value as String
        return null
    }

    /**
     * Returns users that have the specified roles.
     *
     * This method handles both entity-specific roles (prefixed with @) and
     * global application roles. Subclasses should override this method to handle
     * entity-specific roles (those starting with @).
     *
     * For roles that don't start with @, this method retrieves users from the
     * global application roles using TestContext.getUsersInRole().
     *
     * @param entity the entity map (may be null for global roles only)
     * @param roles list of role names (e.g., ['@requester', '@approver', 'SS_PMO'])
     * @return list of user logins that have the specified roles
     */
    List<String> entityRolesUsers(Map entity, List<String> roles) {
        // Logins collected directly from getUsersInRole (already logins)
        Set<String> collectedLogins = new LinkedHashSet<>()

        for (String role : roles) {
            if (!role.startsWith('@')) {
                // Global application role (e.g. SS_PMO) — getUsersInRole returns logins
                List<String> logins = TestContext.getUsersInRole(role)
                collectedLogins.addAll(logins)
            }
        }

        return TestContext.configuredUserLogins(collectedLogins)
    }
}

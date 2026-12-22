// Generated/modified by AI Kilo Code 7.8.40, used model litellm/google/claude-sonnet-5-5
package com.gratex.bl.ai.notifications

import com.gratex.bl.gko.notification.NotificationAllowedSet
import groovy.transform.CompileStatic
import org.junit.jupiter.api.Test

import static org.junit.jupiter.api.Assertions.assertEquals
import static org.junit.jupiter.api.Assertions.assertFalse
import static org.junit.jupiter.api.Assertions.assertTrue

/**
 * Tests of the allowed set: what the user sees as allowed and on, and that an override may only
 * remove items the profile (or, for a general override, the profile type) allows.
 */
@CompileStatic
class NotificationAllowedSetTest {

    private static final Map PROFILE = [
            code: 'NPR-TSK-1', states: ['testing', 'approved'], transitions: ['wf-a-b'], fields: ['TSK.taskPriority'],
    ] as Map

    private static final Map OTHER_PROFILE = [
            code: 'NPR-TSK-2', states: ['canceled'], transitions: [], fields: ['TSK.name'],
    ] as Map

    @Test
    void itemsListEveryAllowedItemAndMarkRemovedOnesOff() {
        Map override = [removeStates: ['testing'], removeFields: ['TSK.taskPriority']] as Map
        List<NotificationAllowedSet.Item> items = NotificationAllowedSet.items(PROFILE, override)

        assertEquals(['testing', 'approved', 'wf-a-b', 'TSK.taskPriority'], items.collect { it.code })
        assertEquals([false, true, true, false], items.collect { it.enabled })
        assertEquals(['state', 'state', 'transition', 'field'], items.collect { it.kind })
    }

    @Test
    void withoutOverrideEveryAllowedItemIsOn() {
        List<NotificationAllowedSet.Item> items = NotificationAllowedSet.items(PROFILE, null)
        assertTrue(items.every { it.enabled })
        assertEquals(4, items.size())
    }

    @Test
    void nullProfileGivesNoItems() {
        assertTrue(NotificationAllowedSet.items(null, [removeStates: ['x']] as Map).isEmpty())
    }

    @Test
    void removingAllowedItemsIsValid() {
        Map override = [removeStates: ['testing'], removeTransitions: ['wf-a-b'], removeFields: ['TSK.taskPriority']] as Map
        assertTrue(NotificationAllowedSet.validateSubset([PROFILE], override).isEmpty())
    }

    @Test
    void removingItemNotAllowedByTheProfileIsRefused() {
        Map override = [removeStates: ['approved', 'closed'], removeFields: ['TSK.name']] as Map
        List<String> problems = NotificationAllowedSet.validateSubset([PROFILE], override)

        assertEquals(2, problems.size())
        assertTrue(problems[0].contains("'closed'"))
        assertTrue(problems[1].contains("'TSK.name'"))
    }

    @Test
    void generalOverrideIsCheckedAgainstTheUnionOfTheTypeProfiles() {
        // 'canceled' is allowed by the second profile of the same type, so a general override may remove it
        Map override = [removeStates: ['canceled']] as Map
        assertTrue(NotificationAllowedSet.validateSubset([PROFILE, OTHER_PROFILE], override).isEmpty())

        // and a specific override of PROFILE may not
        assertFalse(NotificationAllowedSet.validateSubset([PROFILE], override).isEmpty())
    }

    @Test
    void overrideWithoutRemovalsHasNothingToCheck() {
        assertTrue(NotificationAllowedSet.validateSubset([PROFILE], [muted: true] as Map).isEmpty())
        assertTrue(NotificationAllowedSet.validateSubset([], null).isEmpty())
    }
}

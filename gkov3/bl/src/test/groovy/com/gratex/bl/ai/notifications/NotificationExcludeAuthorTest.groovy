// Generated/modified by AI Kilo Code 7.8.40, used model litellm/google/claude-sonnet-5-5
package com.gratex.bl.ai.notifications

import com.gratex.bl.gko.notification.NotificationRecipientFilter
import groovy.transform.CompileStatic
import org.junit.jupiter.api.Test

import static org.junit.jupiter.api.Assertions.assertEquals
import static org.junit.jupiter.api.Assertions.assertFalse
import static org.junit.jupiter.api.Assertions.assertTrue

/**
 * Unit tests of the author exclusion and of the recipient list clean-up.
 *
 * Rules: by default the author of a change is not notified about it; the profile may change that,
 * and a user's override wins over the profile; when the change has no author (batch, cron) nobody
 * is excluded.
 */
@CompileStatic
class NotificationExcludeAuthorTest {

    // ---- the setting -------------------------------------------------

    @Test
    void defaultIsToExcludeTheAuthor() {
        assertTrue(NotificationRecipientFilter.excludeAuthor(null, null))
    }

    @Test
    void profileSettingIsUsedWhenThereIsNoOverride() {
        assertFalse(NotificationRecipientFilter.excludeAuthor(false, null))
        assertTrue(NotificationRecipientFilter.excludeAuthor(true, null))
    }

    @Test
    void overrideWinsOverTheProfile() {
        assertFalse(NotificationRecipientFilter.excludeAuthor(true, false))
        assertTrue(NotificationRecipientFilter.excludeAuthor(false, true))
    }

    @Test
    void overrideWinsOverTheDefault() {
        assertFalse(NotificationRecipientFilter.excludeAuthor(null, false))
    }

    @Test
    void settingGivenAsTextIsHonoured() {
        assertFalse(NotificationRecipientFilter.excludeAuthor('false', null))
        assertTrue(NotificationRecipientFilter.excludeAuthor('true', null))
    }

    // ---- applying it -------------------------------------------------

    @Test
    void authorIsRemovedWhenExcluded() {
        List<String> result = NotificationRecipientFilter.apply(['jano', 'anna', 'peter'], 'anna', true)

        assertEquals(['jano', 'peter'], result)
    }

    @Test
    void authorIsKeptWhenNotExcluded() {
        List<String> result = NotificationRecipientFilter.apply(['jano', 'anna'], 'anna', false)

        assertEquals(['jano', 'anna'], result)
    }

    @Test
    void noAuthorMeansNobodyIsExcluded() {
        // batch, cron and event processing run without a user
        List<String> result = NotificationRecipientFilter.apply(['jano', 'anna'], null, true)

        assertEquals(['jano', 'anna'], result)
    }

    @Test
    void authorComparisonIgnoresCaseAndSurroundingSpaces() {
        List<String> result = NotificationRecipientFilter.apply(['Jano ', 'ANNA', 'peter'], ' anna', true)

        assertEquals(['Jano', 'peter'], result)
    }

    @Test
    void authorWhoIsTheOnlyRecipientLeavesAnEmptyList() {
        assertTrue(NotificationRecipientFilter.apply(['anna'], 'anna', true).isEmpty())
    }

    @Test
    void emailAddressIsNotMatchedAgainstAUserCode() {
        // codes are resolved to addresses later; a literal address must survive the exclusion
        List<String> result = NotificationRecipientFilter.apply(['anna@example.org', 'jano'], 'anna', true)

        assertEquals(['anna@example.org', 'jano'], result)
    }

    // ---- clean-up ----------------------------------------------------

    @Test
    void duplicatesAreRemovedKeepingTheFirstAndTheOrder() {
        List<String> result = NotificationRecipientFilter.apply(['jano', 'anna', 'JANO', 'jano', 'peter'], null, false)

        assertEquals(['jano', 'anna', 'peter'], result)
    }

    @Test
    void emptyAndNullEntriesAreDropped() {
        List<String> result = NotificationRecipientFilter.apply(['jano', null, '', '   ', 'anna'], null, false)

        assertEquals(['jano', 'anna'], result)
    }

    @Test
    void nullInputGivesAnEmptyList() {
        assertTrue(NotificationRecipientFilter.apply(null, 'anna', true).isEmpty())
    }

    @Test
    void inputIsNotModified() {
        List<String> input = ['jano', 'anna', 'anna']

        NotificationRecipientFilter.apply(input, 'anna', true)

        assertEquals(['jano', 'anna', 'anna'], input)
    }
}

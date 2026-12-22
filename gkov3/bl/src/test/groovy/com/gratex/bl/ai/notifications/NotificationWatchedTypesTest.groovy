// Generated/modified by AI Kilo Code 7.8.40, used model litellm/google/claude-sonnet-5-5
package com.gratex.bl.ai.notifications

import com.gratex.bl.gko.notification.NotificationWatchedTypes
import groovy.transform.CompileStatic
import org.junit.jupiter.api.Test

import static org.junit.jupiter.api.Assertions.assertFalse
import static org.junit.jupiter.api.Assertions.assertTrue

/**
 * Unit tests of the cost gate: is any enabled profile able to apply to a class type, so that the
 * collector has to build the snapshot of the transition at all.
 */
@CompileStatic
class NotificationWatchedTypesTest {

    private static final String PROP = NotificationWatchedTypes.CLASS_TYPES_PROPERTY

    @Test
    void noProfilesMeansNothingIsWatched() {
        assertFalse(NotificationWatchedTypes.isWatched('TSK', []))
        assertFalse(NotificationWatchedTypes.isWatched('TSK', null))
    }

    @Test
    void profileOfTheSameClassTypeWatchesIt() {
        List<Map> profiles = [[(PROP): ['TSK']]]

        assertTrue(NotificationWatchedTypes.isWatched('TSK', profiles))
    }

    @Test
    void profileOfAnotherClassTypeDoesNotWatchIt() {
        List<Map> profiles = [[(PROP): ['PRJ']]]

        assertFalse(NotificationWatchedTypes.isWatched('TSK', profiles))
    }

    @Test
    void oneMatchingProfileAmongManyIsEnough() {
        List<Map> profiles = [[(PROP): ['PRJ']], [(PROP): ['ISU']], [(PROP): ['TSK']]]

        assertTrue(NotificationWatchedTypes.isWatched('TSK', profiles))
    }

    @Test
    void profileCoveringSeveralClassTypes() {
        List<Map> profiles = [[(PROP): ['ISU', 'SBUG', 'SCHR', 'SSUP']]]

        assertTrue(NotificationWatchedTypes.isWatched('SCHR', profiles))
        assertFalse(NotificationWatchedTypes.isWatched('TSK', profiles))
    }

    @Test
    void disabledProfileDoesNotWatch() {
        List<Map> profiles = [[(PROP): ['TSK'], disabled: true]]

        assertFalse(NotificationWatchedTypes.isWatched('TSK', profiles))
    }

    @Test
    void profileThatDoesNotSayWhatItIsForIsTreatedAsWatchingEverything() {
        // a transition must not be lost because a profile lacks the class type property
        List<Map> profiles = [[code: 'NPR-X']]

        assertTrue(NotificationWatchedTypes.isWatched('TSK', profiles))
    }

    @Test
    void unknownClassTypeIsAlwaysWatched() {
        // a failed class type lookup must never drop a transition
        assertTrue(NotificationWatchedTypes.isWatched(null, []))
        assertTrue(NotificationWatchedTypes.isWatched(null, [[(PROP): ['PRJ']]]))
    }

    @Test
    void nullProfileEntryIsIgnored() {
        List<Map> profiles = [null, [(PROP): ['TSK']]]

        assertTrue(NotificationWatchedTypes.isWatched('TSK', profiles))
    }
}

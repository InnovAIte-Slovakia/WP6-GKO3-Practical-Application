// Generated/modified by AI Kilo Code 7.8.40, used model litellm/google/claude-sonnet-5-5
package com.gratex.bl.ai.notifications

import com.gratex.bl.gko.notification.NotificationProfileCache
import groovy.transform.CompileStatic
import org.junit.jupiter.api.Test

import java.util.concurrent.atomic.AtomicInteger
import java.util.concurrent.atomic.AtomicLong
import java.util.function.LongSupplier
import java.util.function.Supplier

import static org.junit.jupiter.api.Assertions.assertEquals
import static org.junit.jupiter.api.Assertions.assertSame
import static org.junit.jupiter.api.Assertions.assertThrows
import static org.junit.jupiter.api.Assertions.assertTrue

/**
 * Unit tests of the profile snapshot cache. Time and the loader are injected so no sleeping,
 * no database and no Spring is needed.
 */
@CompileStatic
class NotificationProfileCacheTest {

    private final AtomicInteger loads = new AtomicInteger()
    private final AtomicLong now = new AtomicLong(1_000L)
    private List<Map> source = [[code: 'A']]
    private boolean failing

    private NotificationProfileCache cache(long maxAge = 60_000L) {
        Supplier<List<Map>> loader = {
            loads.incrementAndGet()
            if (failing) {
                throw new IllegalStateException('database down')
            }
            return new ArrayList<Map>(source)
        } as Supplier<List<Map>>
        return new NotificationProfileCache(loader, maxAge, { now.get() } as LongSupplier)
    }

    @Test
    void secondCallDoesNotReload() {
        NotificationProfileCache cache = cache()

        cache.get()
        cache.get()
        cache.get()

        assertEquals(1, loads.get())
    }

    @Test
    void invalidateForcesReload() {
        NotificationProfileCache cache = cache()
        cache.get()
        source = [[code: 'A'], [code: 'B']]

        cache.invalidate()
        List<Map> reloaded = cache.get()

        assertEquals(2, loads.get())
        assertEquals(2, reloaded.size())
    }

    @Test
    void snapshotOlderThanMaxAgeIsReloaded() {
        NotificationProfileCache cache = cache(5_000L)
        cache.get()

        now.addAndGet(4_999L)
        cache.get()
        assertEquals(1, loads.get(), 'a snapshot younger than the max age must be served')

        now.addAndGet(1L)
        cache.get()
        assertEquals(2, loads.get(), 'a snapshot as old as the max age must be reloaded')
    }

    @Test
    void returnedListCannotBeModified() {
        List<Map> profiles = cache().get()

        assertThrows(UnsupportedOperationException) { profiles.add([code: 'X']) }
    }

    @Test
    void callerModifyingTheLoaderResultDoesNotChangeTheSnapshot() {
        List<Map> loaded = [[code: 'A']]
        NotificationProfileCache cache = new NotificationProfileCache(
                { loaded } as Supplier<List<Map>>, 60_000L, { now.get() } as LongSupplier)

        List<Map> first = cache.get()
        loaded.add([code: 'LATE'])

        assertEquals(1, first.size())
        assertEquals(1, cache.get().size())
    }

    @Test
    void failedReloadKeepsServingTheStaleSnapshot() {
        NotificationProfileCache cache = cache(1_000L)
        List<Map> good = cache.get()

        now.addAndGet(2_000L)
        failing = true
        List<Map> served = cache.get()

        assertSame(good, served)
        assertEquals(2, loads.get(), 'the reload must have been attempted')
    }

    @Test
    void failureWithoutAnySnapshotIsPropagated() {
        failing = true
        NotificationProfileCache cache = cache()

        assertThrows(IllegalStateException) { cache.get() }
    }

    @Test
    void recoversAfterAFailure() {
        failing = true
        NotificationProfileCache cache = cache()
        assertThrows(IllegalStateException) { cache.get() }

        failing = false
        List<Map> profiles = cache.get()

        assertEquals(1, profiles.size())
    }

    @Test
    void nullFromLoaderIsAnEmptyList() {
        NotificationProfileCache cache = new NotificationProfileCache(
                { null } as Supplier<List<Map>>, 60_000L, { now.get() } as LongSupplier)

        assertTrue(cache.get().isEmpty())
    }

    @Test
    void invalidateBeforeFirstLoadIsHarmless() {
        NotificationProfileCache cache = cache()

        cache.invalidate()

        assertEquals(1, cache.get().size())
        assertEquals(1, loads.get())
    }

    @Test
    void invalidArgumentsAreRejected() {
        assertThrows(IllegalArgumentException) { new NotificationProfileCache(null) }
        assertThrows(IllegalArgumentException) {
            new NotificationProfileCache({ [] } as Supplier<List<Map>>, 0L, { 0L } as LongSupplier)
        }
    }

    @Test
    void concurrentReadersLoadOnlyOnce() {
        NotificationProfileCache cache = cache()
        List<Thread> threads = (1..8).collect {
            new Thread({ cache.get() } as Runnable)
        }

        threads*.start()
        threads*.join()

        assertEquals(1, loads.get())
    }
}

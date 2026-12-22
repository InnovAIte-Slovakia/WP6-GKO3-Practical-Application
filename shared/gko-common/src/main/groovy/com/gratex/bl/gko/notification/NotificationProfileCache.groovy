// Generated/modified by AI Kilo Code 7.8.40, used model litellm/google/claude-sonnet-5-5
package com.gratex.bl.gko.notification

import groovy.transform.CompileStatic

import java.util.function.LongSupplier
import java.util.function.Supplier

/**
 * Snapshot cache of notification profiles.
 *
 * <p>The collector used to read every profile from the database on every flush, that is for every
 * request that applied a transition. This cache keeps one immutable snapshot and reloads it only
 * when it was explicitly invalidated or when it is older than {@code maxAgeMillis}. The age limit
 * is a safety net for the case a profile is changed by another application instance that cannot
 * call {@link #invalidate()} here.</p>
 *
 * <p>The cache is independent of Spring: the loader and the clock are injected, so it can be
 * tested without any container. A failing loader never discards a good snapshot: the previous
 * snapshot is kept and the failure is reported to the caller only when there is nothing to serve.</p>
 *
 * <p>Generated/modified by AI Kilo Code 7.8.40, used model litellm/google/claude-sonnet-5-5</p>
 */
@CompileStatic
class NotificationProfileCache {

    /** Default safety-net age of a snapshot. */
    static final long DEFAULT_MAX_AGE_MILLIS = 60_000L

    private final Supplier<List<Map>> loader
    private final LongSupplier clock
    private final long maxAgeMillis

    private volatile Snapshot snapshot

    private static final class Snapshot {
        final List<Map> profiles
        final long loadedAt

        Snapshot(List<Map> profiles, long loadedAt) {
            this.profiles = profiles
            this.loadedAt = loadedAt
        }
    }

    NotificationProfileCache(Supplier<List<Map>> loader) {
        this(loader, DEFAULT_MAX_AGE_MILLIS, { System.currentTimeMillis() } as LongSupplier)
    }

    NotificationProfileCache(Supplier<List<Map>> loader, long maxAgeMillis, LongSupplier clock) {
        if (loader == null) {
            throw new IllegalArgumentException('loader must not be null')
        }
        if (maxAgeMillis <= 0) {
            throw new IllegalArgumentException('maxAgeMillis must be positive')
        }
        this.loader = loader
        this.maxAgeMillis = maxAgeMillis
        this.clock = clock
    }

    /**
     * @return the current immutable list of profiles; reloads when invalidated or too old
     */
    List<Map> get() {
        Snapshot current = snapshot
        long now = clock.asLong
        if (current != null && now - current.loadedAt < maxAgeMillis) {
            return current.profiles
        }
        return reload(now, current)
    }

    /**
     * Drops the snapshot so the next {@link #get()} reloads. Safe to call from any thread and
     * from a save rule of a profile model.
     */
    void invalidate() {
        snapshot = null
    }

    private synchronized List<Map> reload(long now, Snapshot seenBefore) {
        // another thread may have reloaded while this one waited for the lock
        Snapshot current = snapshot
        if (current != null && current != seenBefore && now - current.loadedAt < maxAgeMillis) {
            return current.profiles
        }
        try {
            List<Map> loaded = loader.get()
            List<Map> copy = Collections.unmodifiableList(new ArrayList<Map>(loaded == null ? [] : loaded))
            snapshot = new Snapshot(copy, now)
            return copy
        } catch (RuntimeException error) {
            // keep serving the stale snapshot rather than breaking every request
            if (seenBefore != null) {
                return seenBefore.profiles
            }
            throw error
        }
    }
}

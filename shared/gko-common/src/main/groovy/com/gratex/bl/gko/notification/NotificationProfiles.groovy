// Generated/modified by AI Kilo Code 7.8.40, used model litellm/google/claude-sonnet-5-5
package com.gratex.bl.gko.notification

import com.gratex.bl.interfaces.persistence.EntityRepository
import com.gratex.bl.object.MapExt
import groovy.transform.CompileStatic
import org.slf4j.Logger
import org.slf4j.LoggerFactory
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.context.ApplicationContext
import org.springframework.stereotype.Component

import java.util.function.Supplier

/**
 * Cached access to all notification profiles.
 *
 * <p>Owns the {@link NotificationProfileCache} so that both the collector (read) and the profile
 * models (invalidate on save) reach the same snapshot. The profiles live in one repository per
 * document type; the repositories are those of the registered {@link NotificationProfileType}s.
 * Each loaded profile is tagged with {@code _profileKey}, the configuration key of the repository it
 * came from, and with {@code _classTypes}, the class types its type covers. The collector uses
 * {@code _classTypes} to skip documents no profile can apply to ({@link NotificationWatchedTypes}).</p>
 *
 * <p>The component has no hard dependency on any profile repository, it resolves them lazily and
 * reports a missing one once at error level. An application that does not define a profile
 * repository (for example an application the notifications were not enabled for) therefore
 * starts normally and simply has no profiles.</p>
 *
 * <p>Generated/modified by AI Kilo Code 7.8.40, used model litellm/google/claude-sonnet-5-5</p>
 */
@CompileStatic
@Component
class NotificationProfiles {

    private static final Logger log = LoggerFactory.getLogger(NotificationProfiles)

    /** Name of the property the loader adds to every profile: the repository configuration key. */
    static final String PROFILE_KEY_PROPERTY = '_profileKey'

    @Autowired
    ApplicationContext applicationContext

    @Autowired
    NotificationProfileTypeRegistry typeRegistry

    private final NotificationBeanResolver beans = new NotificationBeanResolver()

    private volatile NotificationProfileCache cache

    private volatile NotificationProfileCache overrideCache

    /**
     * @return immutable list of profiles; reloaded when invalidated or older than the safety-net age
     */
    List<Map> all() {
        return cache().get()
    }

    /**
     * @return the overrides of the given users for one profile type, keyed by user code; a user without an
     *         override has no entry. Served from a snapshot cache of all overrides, like the profiles.
     */
    Map<String, Collection<Map>> overridesOf(Collection<String> users, String profileType) {
        Map<String, Collection<Map>> result = new LinkedHashMap<>()
        if (users == null || users.isEmpty()) {
            return result
        }
        for (Map override : overrideCache().get()) {
            String subject = NotificationSupport.stringValue(override.get('subject'))
            if (subject == null || !users.contains(subject)) {
                continue
            }
            if (profileType != null && NotificationSupport.stringValue(override.get('profileType')) != profileType) {
                continue
            }
            result.computeIfAbsent(subject) { String key -> new ArrayList<Map>() }.add(override)
        }
        return result
    }

    /**
     * @return the profiles an override applies to: the one profile with the given code, or every
     *         profile of the profile type when the code is empty; read on behalf of the system
     */
    List<Map> profilesFor(String profileType, String profileCode) {
        List<Map> result = new ArrayList<>()
        for (Map profile : all()) {
            if (profileType != null && NotificationSupport.stringValue(profile.get(PROFILE_KEY_PROPERTY)) != profileType) {
                continue
            }
            if (profileCode != null && !profileCode.trim().isEmpty() && NotificationSupport.stringValue(profile.get('code')) != profileCode.trim()) {
                continue
            }
            result.add(profile)
        }
        return result
    }

    /**
     * Drops the cached snapshot. Called from the save rule of a profile model so a change is
     * visible to the next request without waiting for the safety-net age.
     */
    void invalidate() {
        NotificationProfileCache current = cache
        if (current != null) {
            current.invalidate()
        }
        NotificationProfileCache overrides = overrideCache
        if (overrides != null) {
            overrides.invalidate()
        }
    }

    /** Drops only the cached overrides; called from the save rule of the override model. */
    void invalidateOverrides() {
        NotificationProfileCache overrides = overrideCache
        if (overrides != null) {
            overrides.invalidate()
        }
    }

    private NotificationProfileCache overrideCache() {
        NotificationProfileCache current = overrideCache
        if (current == null) {
            synchronized (this) {
                current = overrideCache
                if (current == null) {
                    current = new NotificationProfileCache({ loadOverrides() } as Supplier<List<Map>>)
                    overrideCache = current
                }
            }
        }
        return current
    }

    private List<Map> loadOverrides() {
        EntityRepository repository =
                beans.required(applicationContext, NotificationBeans.repositoryBean(NotificationOverrideModel.KEY)) as EntityRepository
        if (repository == null) {
            return []
        }
        // read on behalf of the system: the repository extension would show only the current user's overrides
        List<Map> result = new ArrayList<>()
        for (MapExt override : repository.find().securityFilter(false).toArray()) {
            result.add(new LinkedHashMap<String, Object>(override))
        }
        return result
    }

    private NotificationProfileCache cache() {
        NotificationProfileCache current = cache
        if (current == null) {
            synchronized (this) {
                current = cache
                if (current == null) {
                    current = new NotificationProfileCache({ load() } as Supplier<List<Map>>)
                    cache = current
                }
            }
        }
        return current
    }

    private List<Map> load() {
        List<Map> result = new ArrayList<>()
        List<NotificationProfileType> types = typeRegistry.all()
        for (NotificationProfileType type : types) {
            EntityRepository repository =
                    beans.required(applicationContext, NotificationBeans.repositoryBean(type.profileKey)) as EntityRepository
            if (repository == null) {
                continue
            }
            // the collector reads the profiles on behalf of the system, not of the current user
            for (MapExt profile : repository.find().securityFilter(false).toArray()) {
                Map copy = new LinkedHashMap<String, Object>(profile)
                copy.put(PROFILE_KEY_PROPERTY, type.profileKey)
                copy.put(NotificationWatchedTypes.CLASS_TYPES_PROPERTY, new ArrayList<String>(type.classTypes))
                result.add(copy)
            }
        }
        log.debug('Loaded {} notification profile(s) from {} repositories', result.size(), types.size())
        return result
    }
}

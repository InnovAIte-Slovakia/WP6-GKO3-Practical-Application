// Generated/modified by AI Kilo Code 7.8.40, used model litellm/google/claude-sonnet-5-5
package com.gratex.bl.gko.notification

import groovy.transform.CompileStatic
import org.slf4j.Logger
import org.slf4j.LoggerFactory
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.context.ApplicationContext
import org.springframework.stereotype.Component

/**
 * Finds the profile types that apply to an event.
 *
 * <p>The types are the Spring beans that implement {@link NotificationProfileType}. They are
 * looked up lazily on first use, not at startup, so the registry has no dependency on any model and
 * an application that has none simply has no types.</p>
 *
 * <p>Two types may cover the same class type. Then <b>all</b> of them apply to an event and their
 * recipients are united by the caller. {@link #typesFor} returns the types whose class types cover
 * the event and whose {@code verify} accepted it; a {@code verify} that throws counts as a
 * rejection, never as an error for the caller.</p>
 *
 * <p>Generated/modified by AI Kilo Code 7.8.40, used model litellm/google/claude-sonnet-5-5</p>
 */
@CompileStatic
@Component
class NotificationProfileTypeRegistry {

    private static final Logger log = LoggerFactory.getLogger(NotificationProfileTypeRegistry)

    @Autowired
    ApplicationContext applicationContext

    private volatile List<NotificationProfileType> types

    /** Used by tests to supply the types without a Spring context. */
    NotificationProfileTypeRegistry withTypes(Collection<NotificationProfileType> fixed) {
        this.types = Collections.unmodifiableList(new ArrayList<NotificationProfileType>(fixed))
        return this
    }

    /**
     * @return every registered type, ordered by profile key so the order is stable
     */
    List<NotificationProfileType> all() {
        List<NotificationProfileType> current = types
        if (current == null) {
            synchronized (this) {
                current = types
                if (current == null) {
                    current = discover()
                    types = current
                }
            }
        }
        return current
    }

    /**
     * @return profile repository keys of all registered types
     */
    List<String> profileKeys() {
        return all().collect { NotificationProfileType type -> type.profileKey }
    }

    /**
     * @return profile repository key of every type to the class types it covers; used to check that a
     *         profile code belongs to a profile type without a second, hand written list
     */
    Map<String, Collection<String>> classTypesByKey() {
        Map<String, Collection<String>> result = new LinkedHashMap<>()
        for (NotificationProfileType type : all()) {
            result.put(type.profileKey, new ArrayList<String>(type.classTypes))
        }
        return result
    }

    /**
     * @param event what happened
     * @return the types that cover the event's class type and whose {@code verify} accepted it
     */
    List<NotificationProfileType> typesFor(NotificationEvent event) {
        List<NotificationProfileType> result = new ArrayList<>()
        if (event == null || event.classType == null) {
            return result
        }
        for (NotificationProfileType type : all()) {
            if (!covers(type, event.classType)) {
                continue
            }
            boolean accepted
            try {
                accepted = type.verify(event)
            } catch (Throwable error) {
                log.error('Notification type {} failed in verify for document {}: {}: {}',
                        type.getClass().simpleName, event.documentId, error.getClass().simpleName, error.message)
                accepted = false
            }
            if (accepted) {
                result.add(type)
            }
        }
        return result
    }

    /**
     * @return {@code true} when the type covers the class type
     */
    static boolean covers(NotificationProfileType type, String classType) {
        Set<String> classTypes = type.classTypes
        return classType != null && classTypes != null && classTypes.contains(classType)
    }

    private List<NotificationProfileType> discover() {
        if (applicationContext == null) {
            return Collections.<NotificationProfileType> emptyList()
        }
        Map<String, NotificationProfileType> beans = applicationContext.getBeansOfType(NotificationProfileType)
        List<NotificationProfileType> found = new ArrayList<NotificationProfileType>(beans.values())
        found.sort { NotificationProfileType a, NotificationProfileType b -> a.profileKey <=> b.profileKey }

        Set<String> keys = new HashSet<>()
        for (NotificationProfileType type : found) {
            if (!keys.add(type.profileKey)) {
                throw new IllegalStateException(
                        "Two notification profile types use the profile key '${type.profileKey}'")
            }
            if (type.classTypes == null || type.classTypes.isEmpty()) {
                throw new IllegalStateException(
                        "Notification profile type ${type.getClass().simpleName} covers no class type")
            }
        }
        log.info('Notification profile types: {}', found.collect { NotificationProfileType t -> t.profileKey })
        return Collections.unmodifiableList(found)
    }
}

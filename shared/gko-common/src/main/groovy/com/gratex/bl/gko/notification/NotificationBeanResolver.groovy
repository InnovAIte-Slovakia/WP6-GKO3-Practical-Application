// Generated/modified by AI Kilo Code 7.8.40, used model litellm/google/claude-sonnet-5-5
package com.gratex.bl.gko.notification

import groovy.transform.CompileStatic
import org.slf4j.Logger
import org.slf4j.LoggerFactory
import org.springframework.context.ApplicationContext

import java.util.concurrent.ConcurrentHashMap
import java.util.function.Consumer

/**
 * Looks up Spring beans for the notification subsystem and distinguishes two cases the old
 * {@code beanOrNull} treated alike.
 *
 * <ul>
 *   <li>{@link #optional} returns {@code null} silently when the bean is missing.</li>
 *   <li>{@link #required} returns {@code null} too, but reports the missing bean once per bean
 *   name at error level. The previous code swallowed the lookup failure silently, which hid a
 *   bean name mismatch that made the whole subsystem a no-op.</li>
 * </ul>
 *
 * <p>The error is reported once per bean name, not on every call: the collector runs on every
 * request and the dispatcher on every cron tick, so repeating it would flood the log.</p>
 *
 * <p>Generated/modified by AI Kilo Code 7.8.40, used model litellm/google/claude-sonnet-5-5</p>
 */
@CompileStatic
class NotificationBeanResolver {

    private static final Logger log = LoggerFactory.getLogger(NotificationBeanResolver)

    private final Set<String> reported = ConcurrentHashMap.newKeySet()
    private final Consumer<String> reporter

    NotificationBeanResolver() {
        this({ String message -> log.error(message) } as Consumer<String>)
    }

    /**
     * @param reporter receives the error message; injected so a test can count reports
     */
    NotificationBeanResolver(Consumer<String> reporter) {
        this.reporter = reporter
    }

    /**
     * @return the bean or {@code null} when it does not exist; never reports
     */
    Object optional(ApplicationContext context, String beanName) {
        try {
            return context != null && context.containsBean(beanName) ? context.getBean(beanName) : null
        } catch (Throwable ignored) {
            return null
        }
    }

    /**
     * @return the bean or {@code null}; when {@code null}, the missing bean is reported once
     */
    Object required(ApplicationContext context, String beanName) {
        Object bean = null
        String problem = null
        try {
            if (context == null) {
                problem = 'application context is not available'
            } else if (!context.containsBean(beanName)) {
                problem = 'bean is not defined'
            } else {
                bean = context.getBean(beanName)
            }
        } catch (Throwable error) {
            problem = 'bean cannot be created: ' + error.getClass().simpleName + ': ' + error.message
        }
        if (bean == null && reported.add(beanName)) {
            String message = "Required notification bean '${beanName}' is unavailable (${problem}); " +
                    'notifications that depend on it are skipped'
            reporter.accept(message)
        }
        return bean
    }

    /**
     * @return names already reported as missing; for tests and diagnostics
     */
    Set<String> reportedMissing() {
        return Collections.unmodifiableSet(new LinkedHashSet<String>(reported))
    }
}

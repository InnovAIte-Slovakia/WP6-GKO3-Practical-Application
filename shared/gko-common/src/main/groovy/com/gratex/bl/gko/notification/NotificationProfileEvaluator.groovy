// Generated/modified by AI Kilo Code 7.8.40, used model litellm/google/claude-sonnet-5-5
package com.gratex.bl.gko.notification

import groovy.transform.CompileStatic
import org.slf4j.Logger
import org.slf4j.LoggerFactory

import java.util.function.Consumer

/**
 * Applies the developer written functions of a profile type to one event and one profile, and
 * protects the caller from them.
 *
 * <p>The functions are arbitrary code written by developers. A function that throws must never
 * break the transaction of the user whose action produced the event, so every call is wrapped:
 * the exception is logged at error level and replaced by a safe result.</p>
 * <ul>
 *   <li>{@code verify} or {@code condition} throws: treated as {@code false}, nobody is notified.</li>
 *   <li>{@code recipients} throws: the static recipients configured on the profile are used.</li>
 * </ul>
 *
 * <p>There is deliberately <b>no time limit</b> on a function: a slow function is the developer's
 * problem. Only exceptions are handled here.</p>
 *
 * <p>Generated/modified by AI Kilo Code 7.8.40, used model litellm/google/claude-sonnet-5-5</p>
 */
@CompileStatic
class NotificationProfileEvaluator {

    private static final Logger log = LoggerFactory.getLogger(NotificationProfileEvaluator)

    /** Result of evaluating one profile for one event. */
    static class Outcome {
        /** {@code false} when {@code verify} or {@code condition} rejected the event or failed */
        final boolean notify
        /** final recipients, user codes, logins or e-mail addresses; empty when {@link #notify} is false */
        final List<String> recipients
        /** why the event was rejected, or {@code null} when it was accepted */
        final String rejectedBy

        Outcome(boolean notify, List<String> recipients, String rejectedBy) {
            this.notify = notify
            this.recipients = Collections.unmodifiableList(new ArrayList<String>(recipients))
            this.rejectedBy = rejectedBy
        }
    }

    private final Consumer<String> errorSink

    NotificationProfileEvaluator() {
        this({ String message -> log.error(message) } as Consumer<String>)
    }

    /**
     * @param errorSink receives one message for each function failure; injected so tests can read it
     */
    NotificationProfileEvaluator(Consumer<String> errorSink) {
        this.errorSink = errorSink
    }

    /**
     * Evaluates {@code verify}, {@code condition} and {@code recipients}, in this order, stopping at
     * the first rejection so a later function is not called for an event an earlier one refused.
     *
     * @param type             profile type that owns the functions
     * @param profile          profile record, as stored
     * @param event            what happened
     * @param staticRecipients recipients configured on the profile; may be {@code null}
     * @return the outcome; never {@code null}
     */
    Outcome evaluate(NotificationProfileType type, Map profile, NotificationEvent event, Collection<String> staticRecipients) {
        List<String> staticList = staticRecipients == null ? new ArrayList<String>() : new ArrayList<String>(staticRecipients)

        Boolean verified = guard(type, profile, 'verify') { type.verify(event) }
        if (verified != Boolean.TRUE) {
            return new Outcome(false, [], 'verify')
        }

        Boolean accepted = guard(type, profile, 'condition') { type.condition(event, profile) }
        if (accepted != Boolean.TRUE) {
            return new Outcome(false, [], 'condition')
        }

        List<String> recipients = staticList
        try {
            Collection<String> computed = type.recipients(event, profile, Collections.unmodifiableList(staticList))
            recipients = computed == null ? new ArrayList<String>() : new ArrayList<String>(computed)
        } catch (Throwable error) {
            report(type, profile, 'recipients', error)
            recipients = staticList
        }
        return new Outcome(true, recipients, null)
    }

    /**
     * Runs a boolean function; a failure is reported and answered with {@code false}.
     */
    private Boolean guard(NotificationProfileType type, Map profile, String function, Closure<Boolean> call) {
        try {
            return call.call()
        } catch (Throwable error) {
            report(type, profile, function, error)
            return Boolean.FALSE
        }
    }

    private void report(NotificationProfileType type, Map profile, String function, Throwable error) {
        String message = "Notification function ${type.getClass().simpleName}.${function} failed for profile " +
                "${profile?.get('code')}: ${error.getClass().simpleName}: ${error.message}"
        errorSink.accept(message)
        log.debug('Notification function failure details', error)
    }
}

// Generated/modified by AI Kilo Code 7.8.40, used model litellm/google/claude-sonnet-5-5
package com.gratex.bl.gko.notification

import groovy.transform.CompileStatic

/**
 * The developer written part of a notification profile model.
 *
 * <p>Every typed profile model (task, project, issue, ...) implements this interface and
 * declares in plain methods <b>which documents</b> it covers and <b>how</b> its profiles decide.
 * The methods are ordinary methods of a Spring bean, not DSL rules: they receive a
 * {@link NotificationEvent}, return a value, and are called by the collector, never by the
 * framework. They must have no side effects, because the same event can be evaluated more than
 * once (the asynchronous evaluator, the dry-run).</p>
 *
 * <p>A function must not throw. If it does, the collector catches the exception and the
 * transaction of the user is never affected: a failing {@link #verify} or {@link #condition}
 * means "do not notify", a failing {@link #recipients} falls back to the static recipients.</p>
 *
 * <p>Generated/modified by AI Kilo Code 7.8.40, used model litellm/google/claude-sonnet-5-5</p>
 */
@CompileStatic
interface NotificationProfileType {

    /**
     * @return configuration key of the profile repository of this type; it names the bean
     *         {@code <key>Repository} (see {@link NotificationBeans})
     */
    String getProfileKey()

    /**
     * @return class types of the documents this type covers, e.g. {@code ['TSK']}; used as a cheap
     *         pre-filter, for dropdowns and for validation. Never empty.
     */
    Set<String> getClassTypes()

    /**
     * Optional refinement of {@link #getClassTypes()}, called once per event and type. The
     * default accepts every event of a covered class type. Example of an override: the type
     * applies to tasks, but only to tasks of certain projects.
     *
     * @return {@code true} when this type applies to the event
     */
    boolean verify(NotificationEvent event)

    /**
     * Decides, for one profile that matched on its triggers, whether the event is worth a
     * notification. Called once per event and profile, only after the cheap data driven filters.
     * The default accepts everything. Example: notify only when the priority became critical.
     *
     * @param profile the profile record, as stored
     * @return {@code true} to notify
     */
    boolean condition(NotificationEvent event, Map profile)

    /**
     * Computes the final recipients of one profile for one event. The static recipients the
     * administrator entered in the user interface are the input; the function may add, remove or
     * replace any of them. Recipients are user codes, logins or e-mail addresses. An empty result
     * means nobody is notified.
     *
     * <p>Read repositories only with {@code securityFilter(false)} and read the author from
     * {@link NotificationEvent#user}, never from a transaction context: the function may run in a
     * thread that has no current user.</p>
     *
     * @param staticRecipients recipients configured on the profile; never {@code null}
     * @return the final recipients; may be empty; may be {@code null}, which means empty
     */
    Collection<String> recipients(NotificationEvent event, Map profile, Collection<String> staticRecipients)
}

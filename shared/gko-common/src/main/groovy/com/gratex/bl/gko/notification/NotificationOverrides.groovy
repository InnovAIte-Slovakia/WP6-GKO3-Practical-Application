// Generated/modified by AI Kilo Code 7.8.40, used model litellm/google/claude-sonnet-5-5
package com.gratex.bl.gko.notification

import groovy.transform.CompileStatic

/**
 * Applies the users' overrides to the recipients a profile function produced, for one event.
 *
 * <p>The circle of recipients is decided by the developer written {@code recipients} function. This
 * class only removes people from that circle and decides for each remaining person how they
 * receive the notification. <b>It never adds a recipient</b>: an override exists for a user who is
 * in the list, and an override of a user who is not in the list has no effect at all. That keeps
 * an override from becoming a way around the rule that decides who may be told about a document.</p>
 *
 * <p>Overrides belong to users, and a recipient may be a user code, a login or an e-mail address.
 * Only a recipient that is a user code can have an override; an e-mail address entered as a static
 * recipient never has one and always receives the notification as the profile says.</p>
 *
 * <p>Generated/modified by AI Kilo Code 7.8.40, used model litellm/google/claude-sonnet-5-5</p>
 */
@CompileStatic
final class NotificationOverrides {

    /** One recipient after the overrides were applied. */
    static class Recipient {
        final String recipient
        final NotificationEffectiveProfile.Result settings

        Recipient(String recipient, NotificationEffectiveProfile.Result settings) {
            this.recipient = recipient
            this.settings = settings
        }
    }

    private NotificationOverrides() {
    }

    /**
     * @param profile        the profile that matched
     * @param event          what happened
     * @param recipients     recipients produced by the profile function; user codes, logins or e-mail addresses
     * @param overridesByUser the overrides of the recipients, keyed by user code; may be {@code null}
     * @return the recipients who still receive the notification, in the order given, each with the
     *         settings that apply to them; never {@code null}. A recipient is dropped when muted,
     *         when restricted to another project, or when the override does not leave a trigger that
     *         matches the event.
     */
    static List<Recipient> apply(Map profile, NotificationEvent event, Collection<String> recipients,
                                 Map<String, Collection<Map>> overridesByUser) {
        List<Recipient> result = new ArrayList<>()
        if (recipients == null) {
            return result
        }
        for (String recipient : recipients) {
            if (recipient == null) {
                continue
            }
            Collection<Map> overrides = overridesByUser == null ? null : overridesByUser.get(recipient)
            NotificationEffectiveProfile.Result settings = NotificationEffectiveProfile.apply(profile, overrides, event?.projectCodes)
            if (!settings.receives()) {
                continue
            }
            if (!stillTriggered(settings, event)) {
                continue
            }
            result.add(new Recipient(recipient, settings))
        }
        return result
    }

    /**
     * A user who removed some triggers may no longer be interested in this event. The event still
     * counts when the profile had no trigger removed for this user, or when a remaining trigger
     * matches it.
     */
    static boolean stillTriggered(NotificationEffectiveProfile.Result settings, NotificationEvent event) {
        if (event == null) {
            return false
        }
        NotificationMatcher.Facts facts = new NotificationMatcher.Facts()
        facts.targetState = event.targetState
        facts.classType = event.classType
        facts.transition = event.workflowId != null && event.sourceState != null && event.action != null
                ? event.workflowId + '-' + event.sourceState + '-' + event.action : null
        facts.changedFields = event.changedFields == null ? [] : new ArrayList<String>(event.changedFields.keySet())

        Map reduced = [
                states     : settings.states,
                transitions: settings.transitions,
                fields     : settings.fields.collect { String f -> f },
        ] as Map
        return NotificationMatcher.match(reduced, facts).matched
    }
}

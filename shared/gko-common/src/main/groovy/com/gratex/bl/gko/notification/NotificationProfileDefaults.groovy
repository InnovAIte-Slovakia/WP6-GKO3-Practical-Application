// Generated/modified by AI Kilo Code 7.8.40, used model litellm/google/claude-sonnet-5-5
package com.gratex.bl.gko.notification

import groovy.transform.CompileStatic

/**
 * Default behaviour of the profile functions, mixed into every typed profile model so a model
 * overrides only what it needs: {@code verify} and {@code condition} accept everything,
 * {@code recipients} returns the static recipients unchanged.
 *
 * <p>Generated/modified by AI Kilo Code 7.8.40, used model litellm/google/claude-sonnet-5-5</p>
 */
@CompileStatic
trait NotificationProfileDefaults {

    boolean verify(NotificationEvent event) {
        return true
    }

    boolean condition(NotificationEvent event, Map profile) {
        return true
    }

    Collection<String> recipients(NotificationEvent event, Map profile, Collection<String> staticRecipients) {
        return staticRecipients
    }
}

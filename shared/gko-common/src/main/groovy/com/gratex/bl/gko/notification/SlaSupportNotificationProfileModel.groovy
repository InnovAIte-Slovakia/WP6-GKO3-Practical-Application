// Generated/modified by AI Kilo Code 7.8.40, used model litellm/google/claude-sonnet-5-5
package com.gratex.bl.gko.notification

import groovy.transform.CompileStatic
import org.springframework.stereotype.Component

/**
 * Notification profile of SLA support request documents (class type {@code SSUP}).
 *
 * <p>Everything common to the SLA item profiles is inherited from
 * {@link SlaItemNotificationProfileInterface}; the developer refines {@code verify},
 * {@code condition} and {@code recipients} here when SLA support request documents need their own behaviour.</p>
 *
 * <p>Generated/modified by AI Kilo Code 7.8.40, used model litellm/google/claude-sonnet-5-5</p>
 */
@CompileStatic
@Component
class SlaSupportNotificationProfileModel extends SlaItemNotificationProfileInterface {

    /** Configuration key of the profile repository; names the bean {@code notificationProfileSlaSupportRepository}. */
    static final String PROFILE_KEY = 'notificationProfileSlaSupport'

    @Override
    String getProfileKey() {
        return PROFILE_KEY
    }

    @Override
    String getTypeCode() {
        return 'SSUP'
    }

    @Override
    String getModelName() {
        return 'SLA Support Notification Profile'
    }
}

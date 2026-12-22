// Generated/modified by AI Kilo Code 7.8.40, used model litellm/google/claude-sonnet-5-5
package com.gratex.bl.gko.notification

import groovy.transform.CompileStatic
import org.springframework.stereotype.Component

/**
 * Notification profile of SLA change request documents (class type {@code SCHR}).
 *
 * <p>Everything common to the SLA item profiles is inherited from
 * {@link SlaItemNotificationProfileInterface}; the developer refines {@code verify},
 * {@code condition} and {@code recipients} here when SLA change request documents need their own behaviour.</p>
 *
 * <p>Generated/modified by AI Kilo Code 7.8.40, used model litellm/google/claude-sonnet-5-5</p>
 */
@CompileStatic
@Component
class SlaChrNotificationProfileModel extends SlaItemNotificationProfileInterface {

    /** Configuration key of the profile repository; names the bean {@code notificationProfileSlaChrRepository}. */
    static final String PROFILE_KEY = 'notificationProfileSlaChr'

    @Override
    String getProfileKey() {
        return PROFILE_KEY
    }

    @Override
    String getTypeCode() {
        return 'SCHR'
    }

    @Override
    String getModelName() {
        return 'SLA Change Request Notification Profile'
    }
}

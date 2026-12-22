// Generated/modified by AI Kilo Code 7.8.40, used model litellm/google/claude-sonnet-5-5
package com.gratex.bl.gko.notification

import groovy.transform.CompileStatic
import org.springframework.stereotype.Component

/**
 * Notification profile of issue documents (class type {@code ISU}).
 *
 * <p>Everything common to the SLA item profiles is inherited from
 * {@link SlaItemNotificationProfileInterface}; the developer refines {@code verify},
 * {@code condition} and {@code recipients} here when issue documents need their own behaviour.</p>
 *
 * <p>Generated/modified by AI Kilo Code 7.8.40, used model litellm/google/claude-sonnet-5-5</p>
 */
@CompileStatic
@Component
class IssueNotificationProfileModel extends SlaItemNotificationProfileInterface {

    /** Configuration key of the profile repository; names the bean {@code notificationProfileIssueRepository}. */
    static final String PROFILE_KEY = 'notificationProfileIssue'

    @Override
    String getProfileKey() {
        return PROFILE_KEY
    }

    @Override
    String getTypeCode() {
        return 'ISU'
    }

    @Override
    String getModelName() {
        return 'Issue Notification Profile'
    }
}

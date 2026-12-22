// Generated/modified by AI Kilo Code 7.8.40, used model litellm/google/claude-sonnet-5-5
package com.gratex.bl.gko.notification

import com.gratex.bl.interfaces.TransactionContext
import com.gratex.bl.repository.CoreEntityRepositoryExtension
import com.gratex.bl.interfaces.security.PermissionService
import com.mongodb.client.model.Filters
import groovy.transform.CompileStatic
import org.bson.conversions.Bson
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.stereotype.Component

/**
 * Security filter of the override repository: a user sees and changes only their own overrides.
 *
 * <p>An office user ({@code pm#office}) sees all of them, to be able to help a user and to find an
 * override that is the reason someone does not get a notification. When there is no current user
 * (batch, the notification evaluator) the filter does not restrict, because such code reads the
 * overrides on behalf of the system and passes {@code securityFilter(false)} anyway.</p>
 *
 * <p>Generated/modified by AI Kilo Code 7.8.40, used model litellm/google/claude-sonnet-5-5</p>
 */
@CompileStatic
@Component
class NotificationOverrideRepositoryExtension extends CoreEntityRepositoryExtension {

    @Autowired
    PermissionService permissionService

    @Override
    Bson securityFilter(TransactionContext tctx) {
        String currentUser = tctx.currentUser
        if (currentUser == null) {
            return null
        }
        if (permissionService.hasPrivilege('pm#office')) {
            return null
        }
        return Filters.eq('subject', currentUser)
    }
}

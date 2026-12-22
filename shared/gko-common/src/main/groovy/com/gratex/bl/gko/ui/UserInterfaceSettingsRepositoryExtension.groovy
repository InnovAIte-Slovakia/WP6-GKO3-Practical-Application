// Generated/modified by AI Kilo Code 7.8.27, used model litellm/deepseek-v4.1-flash
package com.gratex.bl.gko.ui

import com.gratex.bl.interfaces.TransactionContext
import com.gratex.bl.repository.CoreEntityRepositoryExtension
import com.mongodb.client.model.Filters
import groovy.transform.CompileStatic
import org.bson.conversions.Bson
import org.springframework.stereotype.Component

@CompileStatic
@Component
class UserInterfaceSettingsRepositoryExtension extends CoreEntityRepositoryExtension {

    @Override
    Bson securityFilter(TransactionContext tctx) {
        String currentUser = tctx.currentUser
        if (currentUser == null)
            return null
        return Filters.eq('user', currentUser)
    }
}

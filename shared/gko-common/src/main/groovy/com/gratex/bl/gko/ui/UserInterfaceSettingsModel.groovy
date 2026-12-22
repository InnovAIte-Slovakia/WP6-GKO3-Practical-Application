// Generated/modified by AI Kilo Code 7.8.27, used model litellm/deepseek-v4.1-flash
package com.gratex.bl.gko.ui

import com.gratex.bl.interfaces.persistence.EntityRepository
import com.gratex.bl.interfaces.security.UserInfoRepository
import com.gratex.bl.model.CoreEntity
import com.gratex.bl.model.EntityModel
import groovy.transform.CompileStatic
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.stereotype.Component

import static com.gratex.bl.dsl.DslFactory.from
import static com.gratex.bl.dsl.DslFactory.function
import static com.gratex.bl.dsl.DslFactory.index
import static com.gratex.bl.dsl.DslFactory.json
import static com.gratex.bl.dsl.DslFactory.object
import static com.gratex.bl.dsl.DslFactory.objectId
import static com.gratex.bl.dsl.DslFactory.string

@CompileStatic
@Component
class UserInterfaceSettingsModel extends EntityModel {

    @Autowired
    UserInfoRepository userInfoRepository

    @Override
    def init() {
        from(
                object([
                        id : objectId().generated().entityId().createIndex(true),
                        code: string().required(),
                        user : string().ref(userInfoRepository).required().calculated(),
                        settings : json()
                ])
        ).json(false)
                .createIndex(index(['code','user']).unique())
                .initRule(function('setCurrentUser')
                        .name('Set Current User')
                        .description('Sets the owner of the settings to the currently logged-in user. The field is server-managed and cannot be supplied by the client.'), ctx -> {
                    String currentUser = ctx.transactionContext.currentUser
                    if (currentUser != null)
                        ctx.entityMap.user = currentUser
                })
                .saveRule(function('enforceCurrentUser')
                        .name('Enforce Current User')
                        .description('Ensures the owner of the settings is always the currently logged-in user, preventing writes of settings belonging to another user.'), ctx -> {
                    String currentUser = ctx.transactionContext.currentUser
                    if (currentUser != null)
                        ctx.entityMap.user = currentUser
                })
    }
}

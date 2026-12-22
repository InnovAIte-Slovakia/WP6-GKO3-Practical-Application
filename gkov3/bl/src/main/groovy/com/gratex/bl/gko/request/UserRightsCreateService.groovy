// Generated/modified by AI Kilo Code 7.8.27, used model litellm/deepseek-v4.1-flash
package com.gratex.bl.gko.request

import com.gratex.bl.dsl.DslCopyFlag
import com.gratex.bl.interfaces.EntityContext
import com.gratex.bl.interfaces.service.EntityService
import com.gratex.bl.interfaces.service.FindOptions
import com.gratex.bl.interfaces.service.GetOptions
import com.gratex.bl.interfaces.service.PostOptions
import com.gratex.bl.object.MapExt
import com.gratex.bl.service.JsonSchemaPostService
import com.gratex.bl.service.JsonService
import com.mongodb.client.model.Filters
import groovy.transform.CompileStatic
import org.springframework.beans.factory.InitializingBean
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.beans.factory.annotation.Qualifier
import org.springframework.stereotype.Component

/**
 * POST endpoint that creates a user rights request, including the split to additional
 * requesters performed by {@link UserRightsModel}, and returns every user rights request
 * that was created by the call.
 */
@CompileStatic
@Component
class UserRightsCreateService extends JsonSchemaPostService implements InitializingBean {

    @Autowired
    UserRightsModel userRightsModel

    @Autowired
    @Qualifier('userRightsService')
    EntityService userRightsService

    @Override
    void afterPropertiesSet() throws Exception {
        postMethods = [
                'create': new PostOptions(
                        request    : userRightsModel.model.copy(DslCopyFlag.Properties),
                        response   : userRightsModel.model,
                        description: 'Creates a user rights request and returns every user rights request created by the split across requesters',
                        closure    : (ct) -> {
                            EntityContext ctx = (EntityContext) ct
                            MapExt original = userRightsService.create(ctx.entityMap)
                            String rootCode = original?.get('code') as String

                            if (rootCode == null) {
                                return [original]
                            }

                            return userRightsService.findRql(new FindOptions(serverFilter: Filters.eq('userRightGroup', rootCode)))
                        })
        ]
    }

    /**
     * Entity input rules must not run on the calculation request. The request is validated
     * by its JSON schema and all rules (split, comment handling, ...) are executed by the
     * user rights service during create, where the repository is available.
     */
    @Override
    void applyModelClosures(EntityContext ctx) {
    }

    /**
     * The created user rights requests are read through the standard read pipeline, so they
     * are already transformed and their references resolved here.
     */
    @Override
    MapExt applyOneEntity(Map map, JsonService.EnumResolverContext resolverCtx, PostOptions models, GetOptions options) {
        return map instanceof MapExt ? (MapExt) map : MapExt.create(models.response, map)
    }
}

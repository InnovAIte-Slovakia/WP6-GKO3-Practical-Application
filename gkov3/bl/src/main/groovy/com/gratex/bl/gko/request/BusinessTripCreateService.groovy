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
 * POST endpoint that creates a business trip request, including the split to additional
 * requesters performed by {@link BusinessTripModel}, and returns every business trip
 * request that was created by the call.
 */
@CompileStatic
@Component
class BusinessTripCreateService extends JsonSchemaPostService implements InitializingBean {

    @Autowired
    BusinessTripModel businessTripModel

    @Autowired
    @Qualifier('businessTripService')
    EntityService businessTripService

    @Override
    void afterPropertiesSet() throws Exception {
        postMethods = [
                'create': new PostOptions(
                        request    : businessTripModel.model.copy(DslCopyFlag.Properties),
                        response   : businessTripModel.model,
                        description: 'Creates a business trip request and returns every business trip request created by the split across requesters',
                        closure    : (ct) -> {
                            EntityContext ctx = (EntityContext) ct
                            MapExt original = businessTripService.create(ctx.entityMap)
                            String rootCode = original?.get('code') as String

                            if (rootCode == null) {
                                return [original]
                            }

                            return businessTripService.findRql(new FindOptions(serverFilter: Filters.eq('businessTripGroup', rootCode)))
                        })
        ]
    }

    /**
     * Entity input rules must not run on the calculation request. The request is validated
     * by its JSON schema and all rules (split, ...) are executed by the business trip service
     * during create, where the repository is available.
     */
    @Override
    void applyModelClosures(EntityContext ctx) {
    }

    /**
     * The created business trip requests are read through the standard read pipeline, so they
     * are already transformed and their references resolved here.
     */
    @Override
    MapExt applyOneEntity(Map map, JsonService.EnumResolverContext resolverCtx, PostOptions models, GetOptions options) {
        return map instanceof MapExt ? (MapExt) map : MapExt.create(models.response, map)
    }
}

package com.gratex.bl.extension

import com.gratex.bl.dsl.DslObject
import com.gratex.bl.model.EntityModel
import com.gratex.bl.model.EntityModelExtension
import com.gratex.bl.model.EventInterface

import groovy.transform.CompileStatic
import org.springframework.stereotype.Component

import static com.gratex.bl.dsl.DslFactory.*

//@Component
@CompileStatic
class EventInterfaceExtension implements EntityModelExtension {

    @Override
    Iterable<Class<? extends EntityModel>> applyTo() {
        [EventInterface]
    }

    @Override
    void afterInit(DslObject model ) throws Exception {

        Map userId = [
                userId : string(),
        ]

        model.pathItems('_events').asObject().properties( userId)    .initRule("setCurrentUser", ctx -> {
            ctx.valueMap.userId = ctx.transactionContext.currentUser
        })


    }
}

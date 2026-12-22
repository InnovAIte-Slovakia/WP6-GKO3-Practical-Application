package com.gratex.bl.security

import com.gratex.bl.dsl.DslObject
import com.gratex.bl.gko.ClassType
import com.gratex.bl.interfaces.persistence.EntityRepository
import com.gratex.bl.utils.GkoUtils
import groovy.transform.CompileStatic
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.stereotype.Component

import static com.gratex.bl.dsl.DslFactory.*

@Component
@CompileStatic
class  SlaAppUserInfo extends AppUserInfo implements ClassType {

    @Autowired
    EntityRepository expertCategoryRepository

    @Autowired
    EntityRepository expertLevelRepository

    @Override
    def init() {
        DslObject base = ((DslObject) super.init()).exclude(['internal'])

        from(base,
                object([
                        phone                  : string(),
                        levels                 : array(object([
                                category: string().ref(expertCategoryRepository),
                                level   : string().ref(expertLevelRepository)
                        ]))
                ])).json(false).initRule(function('generateId')
                .name('Generate Id')
                .description('''Generates a unique entity code for the request by calling GkoUtils.generateEntityCode with the class type discriminator of the target entity (e.g. LE, BTR, DAR).
The code is written to the entity map and serves as the human-readable identifier for the request.'''), ctx -> {
            String classType = ((ClassType) ctx.repository.modelBean).classType
            Map map = (Map) ctx.entity
            if ( !map.code )
                map.code = GkoUtils.generateEntityCode(ctx, classType)
        })
    }


    @Override
    String getClassType() {
        return "SUSR"
    }
}
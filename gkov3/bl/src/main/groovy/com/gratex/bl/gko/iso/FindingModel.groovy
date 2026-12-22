package com.gratex.bl.gko.iso

import com.gratex.bl.gko.ClassType
import com.gratex.bl.interfaces.persistence.EntityRepository
import com.gratex.bl.interfaces.security.UserInfoRepository
import com.gratex.bl.model.EntityModel
import com.gratex.bl.utils.GkoUtils
import groovy.transform.CompileStatic
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.stereotype.Component

import static com.gratex.bl.dsl.DslFactory.*

/**
 * ISO Finding (FIND) - created from Audit.
 */
@CompileStatic
@Component
//Z fingingu vznika automaticky RACT, vyplnit co poznam, ostatne polia su prazdne
class FindingModel extends EntityModel implements ClassType {

    @Autowired
    IsoDocumentInterface isoDocumentInterface

    @Autowired(required = false)
    EntityRepository auditRepository

    @Autowired(required = false)
    UserInfoRepository userInfoRepository

    @Autowired(required = false)
    EntityRepository sourceRepository

    @Override
    def init() {
        from(
                isoDocumentInterface.model,
                object([
                        audit      : string().ref(auditRepository),
                        solver     : string().ref(userInfoRepository),
                ])
        ).json(false)
                .initRule('generateId', ctx -> {
                    Map map = (Map) ctx.entity
                    map.code = GkoUtils.generateEntityCode(ctx, getClassType())
                })
    }

    @Override
    String getClassType() { 'FIND' }
}

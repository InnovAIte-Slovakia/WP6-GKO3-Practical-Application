package com.gratex.bl.gko.iso

import com.gratex.bl.gko.ClassType
import com.gratex.bl.model.EntityModel
import com.gratex.bl.utils.GkoUtils
import groovy.transform.CompileStatic
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.stereotype.Component

import static com.gratex.bl.dsl.DslFactory.*

/**
 * ISO Suspected Incident (SINC).
 * Legacy Java source: com.gratex.bl.gko.gratex.iso.domain.model.SuspectedIncident
 */
@CompileStatic
@Component
class SuspectedIncidentModel extends EntityModel implements ClassType {

    @Autowired
    IsoDocumentInterface isoDocumentInterface

    @Override
    def init() {
        from(
                isoDocumentInterface.model,
                object([
                        //description : noteModel.model,
                        place: string(),
                        when : dateTime(),
                ])
        ).json(false)
                .initRule('generateId', ctx -> {
                    Map map = (Map) ctx.entity
                    map.code = GkoUtils.generateEntityCode(ctx, getClassType())
                })
    }

    @Override
    String getClassType() { 'SINC' }
}

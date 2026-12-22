// Generated/modified by AI Kilo Code 7.8.1-gratex-019, used model litellm/deepseek-v4.1-flash
package com.gratex.bl.gko.iso

import com.gratex.bl.gko.ClassType
import com.gratex.bl.gko.GkoEnumEntity
import com.gratex.bl.model.EntityModel
import groovy.transform.CompileStatic
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.stereotype.Component

import static com.gratex.bl.dsl.DslFactory.from
import static com.gratex.bl.dsl.DslFactory.object

@CompileStatic
@Component
class AuditTypeModel extends EntityModel implements ClassType {

    @Autowired
    GkoEnumEntity gkoEnumEntity

    @Override
    def init() {
        from(gkoEnumEntity.model, object([:]))
                .json(false)
    }

    @Override
    String getClassType() { 'AT' } 

    /*List<? extends Map> data() {[
            [
                "code": "CERT",
                "name": "Certification"
            ],
            [
                "code": "RECERT",
                "name": "Re-certification"
            ],
            [
                "code": "SURV",
                "name": "Surveillance"
            ],
            [
                "code": "EXTRA",
                "name": "Extraordinary"
            ]
    ]}*/
}

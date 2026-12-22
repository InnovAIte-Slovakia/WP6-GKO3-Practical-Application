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
class ProcessModel extends EntityModel implements ClassType {

    @Autowired
    GkoEnumEntity gkoEnumEntity

    @Override
    def init() {
        from(gkoEnumEntity.model, object([:]))
                .json(false)
    }

    @Override
    String getClassType() { 'PRO' }

    /*
    List<? extends Map> data() {
        [
                [
                        "code": "V01-2",
                        "name": "Integrated management system",
                ], [
                        "code": "V01-3",
                        "name": "Quality management system",
                ], [
                        "code": "V02",
                        "name": "Environmental management system",
                ], [
                        "code": "V03",
                        "name": "Health and safety management",
                ], [
                        "code": "V03-1",
                        "name": "Information security management system",
                ], [
                        "code": "V03-2",
                        "name": "IT Service management system",
                ], [
                        "code": "V03-3",
                        "name": "Software quality requirements and evalution",
                ], [
                        "code": "V03-3",
                        "name": "Customer satisfaction - Quality management",
                ]
        ]
    }*/

}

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
class IncidentCategoryModel extends EntityModel implements ClassType {

    @Autowired
    GkoEnumEntity gkoEnumEntity

    @Override
    def init() {
        from(gkoEnumEntity.model, object([:]))
                .json(false)
    }

    @Override
    String getClassType() { 'ICT' }

    /*List<? extends Map> data() {[
            [
                    "code" : "PHY",
                    "name" : "Physical security"
            ],
            [
                    "code" : "PER",
                    "name" : "Personal security"
            ],
            [
                    "code" : "TEC",
                    "name" : "Technological security"
            ],
            [
                    "code" : "ENV",
                    "name" : "Environmental security"
            ],
            [
                    "code" : "INF",
                    "name" : "Information security"
            ],
            [
                    "code" : "ORG",
                    "name" : "Organizational security"
            ],
            [
                    "code" : "HSE",
                    "name" : "Health and Safety"
            ],
            [
                    "code" : "COM",
                    "name" : "Compliance / Legal"
            ],
            [
                    "code" : "BUS",
                    "name" : "Business continuity"
            ],
            [
                    "code" : "OTH",
                    "name" : "Other"
            ]
    ]}*/
}

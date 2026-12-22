// Generated/modified by AI Kilo Code 7.8.1-gratex-019, used model litellm/deepseek-v4.1-flash
package com.gratex.bl.gko

import com.gratex.bl.model.EntityModel
import groovy.transform.CompileStatic
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.stereotype.Component


import static com.gratex.bl.dsl.DslFactory.*

@CompileStatic
@Component
/**
 * Represents implementation task during the implementation phase, delivery will be the application build
 */
class TaskCategoryModel extends EntityModel {

    @Autowired
    GkoEnumEntity gkoEnumEntity

    @Override
    def init() {
        from(gkoEnumEntity.model,
                object([
                        :
                ]).name('Task Category').description('Lookup table grouping tasks by domain (e.g. Software, Infrastructure, Marketing, Service Delivery)')
        ).json(false)
    }

    List<? extends Map> data() {
        [

                [
                        "code": "software",
                        "name": "Software"
                ],
                [
                        "code": "infrastructure",
                        "name": "Infrastructure"
                ],
                [
                        "code": "marketing",
                        "name": "Marketing"
                ],
                [
                        "code": "serviceDelivery",
                        "name": "Service Delivery"
                ]

        ]
    }
}

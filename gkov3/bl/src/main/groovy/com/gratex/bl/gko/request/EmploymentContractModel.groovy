// Generated/modified by AI Kilo Code 7.8.1-gratex-019, used model litellm/deepseek-v4.1-flash
package com.gratex.bl.gko.request

import com.gratex.bl.gko.GkoEnumEntity
import com.gratex.bl.model.EntityModel
import groovy.transform.CompileStatic
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.stereotype.Component


import static com.gratex.bl.dsl.DslFactory.*

@CompileStatic
@Component
class EmploymentContractModel extends EntityModel {
    @Autowired
    GkoEnumEntity gkoEnumEntity

    @Override
    def init() { from(gkoEnumEntity.model, object([:]).name('Employment Contract').description('Lookup table of employment contract types used when creating a new employment request (e.g. indefinite period, fixed-term)')).json(false) }
}

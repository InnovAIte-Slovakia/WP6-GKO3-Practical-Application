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
class TrialPeriodModel extends EntityModel {
    @Autowired
    GkoEnumEntity gkoEnumEntity

    @Override
    def init() {
        from(
                gkoEnumEntity.model,
                object([:]).name('Trial Period').description('Lookup table of trial period durations applicable to new employment contracts (e.g. 1 month, 3 months, 6 months)'))
                .json(false)
    }
}

// Generated/modified by AI Kilo Code 7.8.1-gratex-019, used model litellm/deepseek-v4.1-flash
package com.gratex.bl.gko

import com.gratex.bl.model.EntityModel
import groovy.transform.CompileStatic
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.stereotype.Component

import static com.gratex.bl.dsl.DslFactory.*

@CompileStatic
@Component
class ChrStatusModel extends EntityModel {

    @Autowired
    GkoEnumEntity gkoEnumEntity

    @Override
    def init() {
        from ( gkoEnumEntity.model,
                object([
                        :
                ]).name('CHR Status').description('Lookup table of possible lifecycle statuses for SLA Change Request items')
        ).json(false)
    }
}

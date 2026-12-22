// Generated/modified by AI Kilo Code 7.8.1-gratex-019, used model litellm/deepseek-v4.1-flash
package com.gratex.bl.gko.request

import com.gratex.bl.gko.GkoEnumEntity
import com.gratex.bl.model.EntityModel
import groovy.transform.CompileStatic
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.stereotype.Component

import static com.gratex.bl.dsl.DslFactory.from
import static com.gratex.bl.dsl.DslFactory.object

@CompileStatic
@Component
class DataSystemModel extends EntityModel {

    @Autowired
    GkoEnumEntity gkoEnumEntity

    @Override
    def init() {
        from(gkoEnumEntity.model,
                object([
                        :
                ]).name('Data System').description('Lookup table of insurance-company data systems for which data access can be requested (e.g. SYS_A, SYS_B, SYS_C and related environments)')
        ).json(false)
    }

}

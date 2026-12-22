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
class EmploymentPositionModel extends EntityModel {
    @Autowired GkoEnumEntity gkoEnumEntity
    @Override def init() { from(gkoEnumEntity.model, object([:]).name('Employment Position')
            .description('Lookup table of job positions that can be assigned to a new employee as part of an employment request')).json(false) }
}

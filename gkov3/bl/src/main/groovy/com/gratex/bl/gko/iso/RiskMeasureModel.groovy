// Generated/modified by AI Kilo Code 7.8.1-gratex-019, used model litellm/deepseek-v4.1-flash
package com.gratex.bl.gko.iso

import com.gratex.bl.gko.GkoEnumEntity
import com.gratex.bl.interfaces.persistence.EntityRepository
import com.gratex.bl.model.EntityModel
import groovy.transform.CompileStatic
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.context.annotation.Lazy
import org.springframework.stereotype.Component

import static com.gratex.bl.dsl.DslFactory.from

@CompileStatic
@Component
class RiskMeasureModel extends EntityModel {

    @Autowired
    GkoEnumEntity gkoEnumEntity

    @Autowired @Lazy
    EntityRepository riskRepository

    @Override
    def init() {
        from ( gkoEnumEntity.model).json(false)
    }
}
package com.gratex.bl.gko.iso

import com.gratex.bl.gko.GkoEnumEntity
import com.gratex.bl.model.EntityModel
import groovy.transform.CompileStatic
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.stereotype.Component

import static com.gratex.bl.dsl.DslFactory.decimal
import static com.gratex.bl.dsl.DslFactory.from
import static com.gratex.bl.dsl.DslFactory.object

@CompileStatic
@Component
class RiskProbabilityScoreModel extends EntityModel {

    @Autowired
    GkoEnumEntity gkoEnumEntity

    @Override
    def init() {
        from ( gkoEnumEntity.model,
                object([
                        value: decimal().minimum(0.2).maximum(1)
                ])
        ).json(false)
    }
}

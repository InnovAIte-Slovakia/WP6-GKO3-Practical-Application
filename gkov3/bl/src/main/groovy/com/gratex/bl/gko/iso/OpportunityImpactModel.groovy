package com.gratex.bl.gko.iso

import com.gratex.bl.gko.GkoEnumEntity
import com.gratex.bl.interfaces.persistence.EntityRepository
import com.gratex.bl.model.EntityModel
import groovy.transform.CompileStatic
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.stereotype.Component

import static com.gratex.bl.dsl.DslFactory.array
import static com.gratex.bl.dsl.DslFactory.from
import static com.gratex.bl.dsl.DslFactory.object
import static com.gratex.bl.dsl.DslFactory.string

@CompileStatic
@Component
class OpportunityImpactModel extends EntityModel {

    @Autowired
    GkoEnumEntity gkoEnumEntity

    @Autowired
    EntityRepository opportunityImpactTypeRepository

    @Override
    def init() {
        from ( gkoEnumEntity.model,
                object([
                        types : array(string().ref(opportunityImpactTypeRepository))
                ])
        ).json(false)
    }
}


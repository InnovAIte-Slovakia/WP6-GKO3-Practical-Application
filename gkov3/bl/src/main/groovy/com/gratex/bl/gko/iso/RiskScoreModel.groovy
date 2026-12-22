package com.gratex.bl.gko.iso

import com.gratex.bl.gko.GkoEnumEntity
import com.gratex.bl.interfaces.persistence.EntityRepository
import com.gratex.bl.model.EntityModel
import groovy.transform.CompileStatic
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.stereotype.Component

import static com.gratex.bl.dsl.DslFactory.*

@CompileStatic
@Component
class RiskScoreModel extends EntityModel {

    @Autowired
    GkoEnumEntity gkoEnumEntity

    @Autowired
    EntityRepository riskProbabilityScoreRepository

    @Autowired
    EntityRepository riskImpactScoreRepository

    @Override
    def init() {
        from ( gkoEnumEntity.model,
                object([
                        riskProbability: string().ref(riskProbabilityScoreRepository),
                        riskImpact: string().ref(riskImpactScoreRepository),
                        value: int32()
                ])
        ).json(false)
    }
}

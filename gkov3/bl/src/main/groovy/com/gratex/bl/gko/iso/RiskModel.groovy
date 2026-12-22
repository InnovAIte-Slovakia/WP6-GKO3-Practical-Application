package com.gratex.bl.gko.iso

import com.gratex.bl.gko.GkoEnumEntity
import com.gratex.bl.interfaces.persistence.EntityRepository
import com.gratex.bl.interfaces.security.UserInfoRepository
import com.gratex.bl.model.EntityModel
import groovy.transform.CompileStatic
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.stereotype.Component

import static com.gratex.bl.dsl.DslFactory.*

@CompileStatic
@Component
class RiskModel extends EntityModel {

    @Autowired
    GkoEnumEntity gkoEnumEntity

    @Autowired
    UserInfoRepository userInfoRepository

    @Autowired
    EntityRepository riskThreatRepository

    @Autowired
    EntityRepository riskAssetRepository

    @Autowired
    EntityRepository riskMeasureRepository

    @Autowired
    EntityRepository riskVulnerabilityRepository

    @Autowired
    EntityRepository riskImpactRepository

    @Autowired
    EntityRepository riskTypeRepository

    @Override
    def init() {
        from ( gkoEnumEntity.model,
                object([
                        owner : string().ref(userInfoRepository),
                        assets: array(string().ref(riskAssetRepository)),
                        threats: array(string().ref(riskThreatRepository)),
                        vulnerabilities: array(string().ref(riskVulnerabilityRepository)),
                        measures: array(string().ref(riskMeasureRepository)),
                        impacts: array(string().ref(riskImpactRepository)),
                        riskType: string().ref(riskTypeRepository)
                ])
        ).json(false)
    }
}

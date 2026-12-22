package com.gratex.bl.gko.iso

import com.gratex.bl.gko.CommentField
import com.gratex.bl.gko.CommentModel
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
class RiskAssetModel extends EntityModel implements CommentField {

    @Autowired
    GkoEnumEntity gkoEnumEntity

    @Autowired
    CommentModel commentModel

    @Autowired
    UserInfoRepository userInfoRepository

    @Autowired
    EntityRepository riskAssetCategoryRepository

    @Autowired
    EntityRepository riskAssetCriticalityRepository

    @Override
    def init() {
        from(gkoEnumEntity.model, object([
                asset   : array(string()),
                category    : string().ref(riskAssetCategoryRepository),
                description : string(),
                owner       : string().ref(userInfoRepository),
                criticality : string().ref(riskAssetCriticalityRepository)
        ])).json(false)
    }
}

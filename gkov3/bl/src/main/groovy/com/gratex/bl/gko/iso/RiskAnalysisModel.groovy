// Generated/modified by AI Kilo Code 7.8.1-gratex-019, used model litellm/deepseek-v4.1-flash
package com.gratex.bl.gko.iso

import com.gratex.bl.gko.ClassType
import com.gratex.bl.interfaces.persistence.EntityRepository
import com.gratex.bl.model.EntityModel
import com.gratex.bl.utils.GkoUtils
import com.gratex.bl.workflow.model.WorkflowInterface
import groovy.transform.CompileStatic
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.context.annotation.Lazy
import org.springframework.stereotype.Component

import static com.gratex.bl.dsl.DslFactory.*

/** new */
@CompileStatic
@Component
class RiskAnalysisModel extends EntityModel implements ClassType {

    @Lazy @Autowired
    IsoDocumentInterface isoDocumentInterface

    @Lazy @Autowired
    EntityModel coreEntity

    @Lazy @Autowired
    WorkflowInterface workflowInterface

    @Lazy @Autowired
    EntityRepository riskProbabilityScoreRepository

    @Lazy @Autowired
    EntityRepository riskImpactScoreRepository

    @Lazy @Autowired
    EntityRepository riskScoreRepository

    @Lazy @Autowired
    EntityRepository riskStrategyRepository

    @Lazy @Autowired
    EntityRepository riskRepository

    @Lazy
    @Autowired
    EntityRepository riskMeasureRepository

    @Lazy @Autowired
    EntityRepository resultingActionRepository

    @Lazy @Autowired
    EntityRepository riskAnalysisRepository

    @Override
    def init() {
        from(isoDocumentInterface.model,
                coreEntity.model, workflowInterface.model,
                object([
                        validFrom : date(),
                        risks : array (
                                object(
                                        riskAnalysisId    : string().parentRef().parentIdName('code'),
                                        id                : objectId().generated().itemId().required(),
                                        risk              : string().ref(riskRepository),
                                        probabilityScore  : string().ref(riskProbabilityScoreRepository),
                                        impactScore       : string().ref(riskImpactScoreRepository),
                                        score             : string().ref(riskScoreRepository),
                                        lastScore         : string().ref(riskScoreRepository),
                                        strategy          : string().ref(riskStrategyRepository),
                                ).json(false).sub(collection('risk' ))
                        )
                ])
        ).json(false)
                .initRule('generateId', ctx -> {
                    Map map = (Map) ctx.entity
                    map.code = GkoUtils.generateEntityCode(ctx, getClassType())
                })
    }

    @Override
    String getClassType() { 'RANA' }
}

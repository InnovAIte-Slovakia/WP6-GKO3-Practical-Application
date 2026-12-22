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

//new
@CompileStatic
@Component
class OpportunityAnalysisModel extends EntityModel implements ClassType {

    @Lazy @Autowired
    IsoDocumentInterface isoDocumentInterface

    @Lazy @Autowired
    EntityModel coreEntity

    @Lazy @Autowired
    WorkflowInterface workflowInterface

    @Lazy @Autowired
    EntityRepository riskProbabilityScoreRepository

    @Lazy @Autowired
    EntityRepository opportunityImpactScoreRepository

    @Lazy @Autowired
    EntityRepository opportunityScoreRepository

    @Lazy @Autowired
    EntityRepository opportunityStrategyRepository

    @Lazy @Autowired
    EntityRepository opportunityRepository

    @Lazy @Autowired
    EntityRepository resultingActionRepository

    @Lazy @Autowired
    EntityRepository opportunityAnalysisRepository

    @Override
    def init() {
        from(isoDocumentInterface.model,
                coreEntity.model, workflowInterface.model,
                object([
                        validFrom : date(),
                        opportunities : array (
                                object(
                                        opportunityAnalysisId : string().parentRef().parentIdName('code'),
                                        id                    : objectId().generated().itemId().required(),
                                        opportunity           : string().ref(opportunityRepository),
                                        probabilityScore      : string().ref(riskProbabilityScoreRepository),
                                        impactScore           : string().ref(opportunityImpactScoreRepository),
                                        score                 : string().ref(opportunityScoreRepository),
                                        lastScore             : string().ref(opportunityScoreRepository),
                                        strategy              : string().ref(opportunityStrategyRepository),
                                ).json(false).sub(collection('opportunity' ))
                        ),

                ])
        ).json(false)
                .initRule('generateId', ctx -> {
                    Map map = (Map) ctx.entity
                    map.code = GkoUtils.generateEntityCode(ctx, getClassType())
                })
    }

    @Override
    String getClassType() { 'OANA' }
}

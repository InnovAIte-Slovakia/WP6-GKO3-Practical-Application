package com.gratex.bl.gko.iso

import com.gratex.bl.interfaces.EntityContext
import com.gratex.bl.interfaces.service.EntityService
import com.gratex.bl.model.WorkflowModel
import groovy.transform.CompileStatic
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.context.annotation.Lazy
import org.springframework.stereotype.Component

import static com.gratex.bl.dsl.DslFactory.*
import com.gratex.bl.gko.Dictionary

@CompileStatic
@Component
class OpportunityAnalysisWorkflow extends WorkflowModel {

    @Lazy @Autowired
    RiskAnalysisModel opportunityAnalysisModel

    @Lazy @Autowired
    EntityService opportunityManagementPlanService

    @Override
    def init() {
        return workflow()
                .name('OpportunityAnalysis')
                .start(action()
                        .state('initial')
                )
                .model(opportunityAnalysisModel.model)
                .states([
                initial: state().name(Dictionary.get('opportunityAnalysisWorkflow.initial')).color('state', 'yellow-700').actions([
                        update: action().internal().model(opportunityAnalysisModel.model),
                        close: action().state('closed')
                ]),
                closed: state().name(Dictionary.get('opportunityAnalysisWorkflow.closed')).color('state', 'light-blue-400').actions([
                        update: action().internal().model(opportunityAnalysisModel.model)
                ])
                ])
    }
}


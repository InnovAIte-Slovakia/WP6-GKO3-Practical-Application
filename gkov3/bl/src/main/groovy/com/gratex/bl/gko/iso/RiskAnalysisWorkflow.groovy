// Generated/modified by AI Kilo Code 7.8.1-gratex-019, used model litellm/deepseek-v4.1-flash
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
class RiskAnalysisWorkflow extends WorkflowModel {

    @Lazy @Autowired
    RiskAnalysisModel riskAnalysisModel

    @Lazy @Autowired
    EntityService riskManagementPlanService

    @Override
    def init() {
        return workflow()
                .name('RiskAnalysis')
                .start(action()
                        .state('initial')
                )
                .model(riskAnalysisModel.model)
                .states([
                initial: state().name(Dictionary.get('riskAnalysisWorkflow.initial')).color('state', 'yellow-700').actions([
                        update: action().internal().model(riskAnalysisModel.model),
                        close: action().state('closed')
                ]),
                closed: state().name(Dictionary.get('riskAnalysisWorkflow.closed')).color('state', 'light-blue-400').actions([
                        update: action().internal().model(riskAnalysisModel.model)
                ])
                ])
    }
}

/* ORIG : {
  "code": "riskAnalysisProcess",
  "transitions": [
    {
      "action": "create",
      "defaultCreate": true,
      "to": "initial"
    },
    {
      "action": "close",
      "from": [
        "initial"
      ],
      "to": "closed"
    }
  ]
} */

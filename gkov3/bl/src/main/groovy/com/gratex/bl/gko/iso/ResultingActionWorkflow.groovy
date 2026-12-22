// Generated/modified by AI Kilo Code 7.8.1-gratex-019, used model litellm/deepseek-v4.1-flash
package com.gratex.bl.gko.iso

import com.gratex.bl.model.WorkflowModel
import groovy.transform.CompileStatic
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.stereotype.Component

import static com.gratex.bl.dsl.DslFactory.*
import com.gratex.bl.gko.Dictionary

@CompileStatic
@Component
class ResultingActionWorkflow extends WorkflowModel {

    @Autowired
    ResultingActionModel resultingActionModel

    @Override
    def init() {
        return workflow()
                .name('ResultingAction')
                .start(action().state('initial'))
                .model(resultingActionModel.model)
                .states([
                initial: state().name(Dictionary.get('resultingActionWorkflow.initial')).color('state', 'yellow-700').actions([
                        update: action().internal().model(resultingActionModel.model),
                        approve: action().state('approved'),
                        cancel: action().state('canceled')
                ]),
                approved: state().name(Dictionary.get('resultingActionWorkflow.approved')).color('state', 'green-600').actions([
                        update: action().internal().model(resultingActionModel.model),
                        cancel: action().state('canceled'),
                        setToProgess: action().state('inProgress')
                ]),
                canceled: state().name(Dictionary.get('resultingActionWorkflow.canceled')).color('state', 'gray-600').actions([
                        update: action().internal().model(resultingActionModel.model)
                ]),
                inProgress: state().name(Dictionary.get('resultingActionWorkflow.inProgress')).color('state', 'orange-700').actions([
                        update: action().internal().model(resultingActionModel.model),
                        cancel: action().state('canceled'),
                        reviewTheEffectiveness: action().state('effectivenessReview')
                ]),
                effectivenessReview: state().name(Dictionary.get('resultingActionWorkflow.effectivenessReview')).color('state', 'indigo-400').actions([
                        update: action().internal().model(resultingActionModel.model),
                        cancel: action().state('canceled'),
                        reprocess: action().state('inProgress'),
                        close: action().state('closed')
                ]),
                closed: state().name(Dictionary.get('resultingActionWorkflow.closed')).color('state', 'light-blue-400').actions([
                        update: action().internal().model(resultingActionModel.model)
                ])
                ])
    }
}

/* ORIG : {
  "code": "resultingActionProcess",
  "transitions": [
    {
      "action": "create",
      "defaultCreate": true,
      "to": "initial"
    },
    {
      "action": "approve",
      "from": [
        "initial"
      ],
      "to": "approved"
    },
    {
      "action": "cancel",
      "from": [
        "initial"
      ],
      "to": "canceled"
    },
    {
      "action": "cancel",
      "from": [
        "approved"
      ],
      "to": "canceled"
    },
    {
      "action": "cancel",
      "from": [
        "inProgress"
      ],
      "to": "canceled"
    },
    {
      "action": "cancel",
      "from": [
        "effectivenessReview"
      ],
      "to": "canceled"
    },
    {
      "action": "setToProgess",
      "from": [
        "approved"
      ],
      "to": "inProgress"
    },
    {
      "action": "reviewTheEffectiveness",
      "from": [
        "inProgress"
      ],
      "to": "effectivenessReview"
    },
    {
      "action": "reprocess",
      "from": [
        "effectivenessReview"
      ],
      "to": "inProgress"
    },
    {
      "action": "close",
      "from": [
        "effectivenessReview"
      ],
      "to": "closed"
    }
  ]
} */

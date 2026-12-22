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
class SuspectedIncidentWorkflow extends WorkflowModel {

    @Autowired
    SuspectedIncidentModel suspectedIncidentModel

    @Override
    def init() {
        return workflow()
                .name('SuspectedIncident')
                .start(action().state('initial'))
                .model(suspectedIncidentModel.model)
                .states([
                initial: state().name(Dictionary.get('suspectedIncidentWorkflow.initial')).color('state', 'yellow-700').actions([
                        update: action().internal().model(suspectedIncidentModel.model),
                        approve: action().state('approved'),
                        reject: action().state('rejected')
                ]),
                approved: state().name(Dictionary.get('suspectedIncidentWorkflow.approved')).color('state', 'green-600').actions([
                        update: action().internal().model(suspectedIncidentModel.model)
                ]),
                rejected: state().name(Dictionary.get('suspectedIncidentWorkflow.rejected')).color('state', 'red-400').actions([
                        update: action().internal().model(suspectedIncidentModel.model)
                ])
                ])
    }
}

/* ORIG : {
  "code": "suspectedIncidentProcess",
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
      "action": "reject",
      "from": [
        "initial"
      ],
      "to": "rejected"
    }
  ]
} */

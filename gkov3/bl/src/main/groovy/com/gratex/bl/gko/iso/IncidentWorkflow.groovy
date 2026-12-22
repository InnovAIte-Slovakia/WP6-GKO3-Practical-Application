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
class IncidentWorkflow extends WorkflowModel {

    @Autowired
    IncidentModel incidentModel

    @Override
    def init() {
        return workflow()
                .name('Incident')
                .start(action().state('initial'))
                .model(incidentModel.model)
                .states([
                initial: state().name(Dictionary.get('incidentWorkflow.initial')).color('state', 'yellow-700').actions([
                        update: action().internal().model(incidentModel.model),
                        analyse: action().state('analysed')
                ]),
                analysed: state().name(Dictionary.get('incidentWorkflow.analysed')).color('state', 'green-600').actions([
                        update: action().internal().model(incidentModel.model),
                        close: action().state('closed')
                ]),
                closed: state().name(Dictionary.get('incidentWorkflow.closed')).color('state', 'light-blue-400').actions([
                        update: action().internal().model(incidentModel.model)
                ])
                ])
    }
}

/* ORIG : {
  "code": "incidentProcess",
  "transitions": [
    {
      "action": "create",
      "defaultCreate": true,
      "to": "initial"
    },
    {
      "action": "analyse",
      "from": [
        "initial"
      ],
      "to": "analysed"
    },
    {
      "action": "close",
      "from": [
        "analysed"
      ],
      "to": "closed"
    }
  ]
} */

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
class IsmDocumentWorkflow extends WorkflowModel {

    @Autowired
    IsmDocumentModel ismDocumentModel

    @Override
    def init() {
        return workflow()
                .name('IsmDocument')
                .start(action().state('initial'))
                .model(ismDocumentModel.model)
                .states([
                initial: state().name(Dictionary.get('ismDocumentWorkflow.initial')).color('state', 'yellow-700').actions([
                        update: action().internal().model(ismDocumentModel.model),
                        approve: action().state('approved')
                ]),
                approved: state().name(Dictionary.get('ismDocumentWorkflow.approved')).color('state', 'green-600').actions([
                        update: action().internal().model(ismDocumentModel.model),
                        edition: action().state('editioned')
                ]),
                editioned: state().name(Dictionary.get('ismDocumentWorkflow.editioned')).color('state', 'orange-700').actions([
                        update: action().internal().model(ismDocumentModel.model),
                        expire: action().state('expired')
                ]),
                expired: state().name(Dictionary.get('ismDocumentWorkflow.expired')).color('state', 'deep-orange-700').actions([
                        update: action().internal().model(ismDocumentModel.model)
                ])
                ])
    }
}

/* ORIG : {
  "code": "ismDocumentProcess",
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
      "action": "edition",
      "from": [
        "approved"
      ],
      "to": "editioned"
    },
    {
      "action": "expire",
      "from": [
        "editioned"
      ],
      "to": "expired"
    }
  ]
} */

// Generated/modified by AI Kilo Code 7.8.1-gratex-019, used model litellm/deepseek-v4.1-flash
package com.gratex.bl.gko.iso

import com.gratex.bl.exception.FrameworkException
import com.gratex.bl.exception.code.ApplicationExceptions
import com.gratex.bl.interfaces.persistence.EntityRepository
import com.gratex.bl.model.WorkflowModel
import com.gratex.bl.object.MapExt
import com.mongodb.client.model.Filters
import groovy.transform.CompileStatic
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.stereotype.Component

import static com.gratex.bl.dsl.DslFactory.*
import com.gratex.bl.gko.Dictionary

@CompileStatic
@Component
class InactivateWorkflow extends WorkflowModel {

    @Autowired
    FindingModel inactivateModel

    @Autowired(required = false)
    EntityRepository resultingActionRepository

    @Override
    def init() {
        return workflow()
                .name('Inactivate')
                .start(action().state('initial'))
                .model(inactivateModel.model)
                .states([
                initial: state().name(Dictionary.get('inactivateWorkflow.initial')).color('state', 'yellow-700').actions([
                        update: action().internal().model(inactivateModel.model),
                        activate: action().state('active')
                ]),
                active: state().name(Dictionary.get('inactivateWorkflow.active')).color('state', 'green-600').actions([
                        update: action().internal().model(inactivateModel.model),
                        deactivate: action().state('inactive')
                                .rule(function('requireClosedResultingActions')
                                        .name('Require Closed Resulting Actions')
                                        .description('''\
Finishing a finding is allowed only when all Resulting Actions (RACT) linked to the finding are in the canceled or
closed state. Otherwise the transition is rejected with HTTP 400 and the offending Resulting Action codes.'''), { ctx ->
                                    String findingCode = (String) ctx.valueMap.get('code')
                                    if (!findingCode || resultingActionRepository == null) {
                                        return
                                    }

                                    List<MapExt> openActions = resultingActionRepository.find(Filters.and(
                                            Filters.eq('finding', findingCode),
                                            Filters.nin('workflow.state', ['canceled', 'closed'])))
                                            .securityFilter(false)
                                            .toArray()

                                    if (openActions) {
                                        String codes = openActions.collect { MapExt ra -> ra.string('code') }.join(', ')
                                        throw new FrameworkException(ApplicationExceptions.INTERNAL_VALIDATION_ERROR, null, null,
                                                "Finding cannot be finished because the following Resulting Actions are not canceled or closed: $codes")
                                    }
                                })
                ]),
                inactive: state().name(Dictionary.get('inactivateWorkflow.inactive')).color('state', 'gray-600').actions([
                        update: action().internal().model(inactivateModel.model)
                ])
                ])
    }
}

/* ORIG : {
  "code": "inactivateProcess",
  "transitions": [
    {
      "action": "create",
      "defaultCreate": true,
      "to": "initial"
    },
    {
      "action": "activate",
      "from": [
        "initial"
      ],
      "to": "active"
    },
    {
      "action": "deactivate",
      "from": [
        "active"
      ],
      "to": "inactive"
    }
  ]
} */

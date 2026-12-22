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
class AuditWorkflow extends WorkflowModel {

    @Autowired
    AuditModel auditModel

    @Autowired(required = false)
    EntityRepository findingRepository

    @Override
    def init() { 
        return workflow()
                .name('Audit')
                .start(action().state('initial'))
                .model(auditModel.model)
                .states([
                initial: state().name(Dictionary.get('auditWorkflow.initial')).color('state', 'yellow-700').actions([
                        update: action().internal().model(auditModel.model),
                        approve: action().state('approved'),
                        cancel: action().state('canceled')
                ]),
                approved: state().name(Dictionary.get('auditWorkflow.approved')).color('state', 'green-600').actions([
                        update: action().internal().model(auditModel.model),
                        cancel: action().state('canceled'),
                        close: action().state('closed')
                                .rule(function('requireInactiveFindings')
                                        .name('Require Inactive Findings')
                                        .description('''\
Closing an audit is allowed only when all Findings linked to the audit are in the inactive state. Otherwise the
transition is rejected with HTTP 400 and the offending Finding codes.'''), { ctx ->
                                    String auditCode = (String) ctx.valueMap.get('code')
                                    if (!auditCode || findingRepository == null) {
                                        return
                                    }

                                    List<MapExt> openFindings = findingRepository.find(Filters.and(
                                            Filters.eq('audit', auditCode),
                                            Filters.ne('workflow.state', 'inactive')))
                                            .securityFilter(false)
                                            .toArray()

                                    if (openFindings) {
                                        String codes = openFindings.collect { MapExt finding -> finding.string('code') }.join(', ')
                                        throw new FrameworkException(ApplicationExceptions.INTERNAL_VALIDATION_ERROR, null, null,
                                                "Audit cannot be closed because the following Findings are not inactive: $codes")
                                    }
                                })
                ]),
                canceled: state().name(Dictionary.get('auditWorkflow.canceled')).color('state', 'gray-600').actions([
                        update: action().internal().model(auditModel.model)
                ]),
                closed: state().name(Dictionary.get('auditWorkflow.closed')).color('state', 'light-blue-400').actions([
                        update: action().internal().model(auditModel.model)
                ])
                ])
    }
}

/* ORIG : {
  "code": "auditProcess",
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
      "action": "close",
      "from": [
        "approved"
      ],
      "to": "closed"
    }
  ]
} */

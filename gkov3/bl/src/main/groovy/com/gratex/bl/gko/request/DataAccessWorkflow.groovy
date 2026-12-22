// Generated/modified by AI Kilo Code 7.8.1-gratex-019, used model litellm/deepseek-v4.1-flash
package com.gratex.bl.gko.request

import com.gratex.bl.model.WorkflowModel
import groovy.transform.CompileStatic
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.stereotype.Component

import com.gratex.bl.gko.Dictionary
import static com.gratex.bl.dsl.DslFactory.*

@CompileStatic
@Component
class DataAccessWorkflow extends WorkflowModel {

    @Autowired
    DataAccessModel darModel

    @Autowired
    ApproverResolver approverResolver

    @Override
    def init() {
        Set<String> allEditableFields = darModel.model.getEditableProperties()

        def workflow = workflow()
                .name('Dar')
                .description('Manages the lifecycle of a Data Access Request (DAR) from initial submission through PMO approval and dispatch to the insurer for rights provisioning')
                .start(action()
                        .name('Start')
                        .description('Entry point of the DAR workflow; routes the request directly to the initial state awaiting review')
                        .state('initial')
                        .rule(function('approvers')
                                .name('Resolve Approvers')
                                .description('Looks up the department-level approvers for the requester and assigns them to the approvers field for the initial review step'), ctx -> {
                            ctx.valueMap.approvers = approverResolver.getDepartmentApprovers(ctx.valueMap.requester)
                        }))

                .model(darModel.model)
                .states([
                initial: state()
                        .name(Dictionary.get('dataAccessWorkflow.initial'))
                        .description('Request has been submitted and is awaiting PMO review; it can be updated, approved, or canceled from this state')
                        .color('state', 'yellow-700')
                        .actions([
                        update: action().internal().model(darModel.model).allow(['@requester', '@approver', 'pm#office'])
                                .name('Update')
                                .description('Allows editing of the data access request details while in the initial state'),
                        approve: action().state('approved').allow(['@approver', 'pm#office'])
                                .name('Approve')
                                .description('PMO approves the data access request and advances it to the approved state, ready for dispatch to the insurer'),
                        cancel: action().state('canceled').allow(['@requester', '@approver', 'pm#office'])
                                .name('Cancel')
                                .description('Withdraws the data access request and moves it to the canceled state')
                ]),
                approved: state()
                        .name(Dictionary.get('dataAccessWorkflow.approved'))
                        .description('Request has been approved by PMO; it will be included in the daily automated report sent to the insurer and can be explicitly dispatched or canceled')
                        .color('state', 'green-600')
                        .actions([
                        update: action().internal().model(darModel.model).allow(['@approver', 'pm#office'])
                                .name('Update')
                                .description('Allows editing of the approved data access request before it is sent to the insurer'),
                        send: action().state('sent').allow(['@approver', 'pm#office'])//ToDO - automat bude kto, aku rolu mat ?
                                .denyWriteAll(allEditableFields),
                        cancel: action().state('canceled').allow(['@requester', '@approver', 'pm#office'])
                                .name('Cancel')
                                .description('Revokes the approval and withdraws the data access request before it reaches the insurer')
                ]),
                canceled: state()
                        .name(Dictionary.get('dataAccessWorkflow.canceled'))
                        .description('The data access request has been withdrawn; minor updates are still allowed for record-keeping')
                        .color('state', 'gray-600')
                        .actions([
                        update: action().internal().model(darModel.model).allow(['@requester', '@approver', 'pm#office'])
                                .name('Update')
                                .description('Allows minor edits to the canceled data access request for administrative purposes')
                ]),
                sent: state()
                        .name(Dictionary.get('dataAccessWorkflow.sent'))
                        .description('The data access request has been dispatched to the insurer; the insurer will provision the requested access rights accordingly')
                        .color('state', 'light-blue-400')
                        .actions([
                        update: action().internal().model(darModel.model).allow(['@requester', '@approver', 'pm#office'])
                                .name('Update')
                                .description('Allows minor corrections to the sent data access request record after dispatch')
                ])
                ])


        Set<String> commentNoteField = ['commentNote'] as Set<String>

        Map<String, Map<String, List>> writeRules = ([
                initial : [
                        update: [
                                [allEditableFields, ['@requester', '@approver', 'pm#office']]
                        ],
                        approve: [[allEditableFields, ['pm#office']]],
                        cancel: [[commentNoteField, ['@requester', 'pm#office']]]
                ],
                approved: [
                        update: [
                                [allEditableFields, ['@approver']]
                        ],
                        cancel: [[commentNoteField, ['@requester', 'pm#office']]]
                ],
                canceled: [
                        update: [[commentNoteField, ['@requester', '@approver', 'pm#office']]]
                ],
                sent: [
                        update: [[commentNoteField, ['@requester', '@approver', 'pm#office']]]
                ],
        ] as Map<String, Map<String, List>>)

        writeRules.each { String stateName, Map<String, List> stateActions ->
            def state = workflow.states[stateName]
            stateActions.each { String actionName, List writes ->
                def action = state?.actions?.get(actionName)
                writes.each { write ->
                    List writeSpec = write as List
                    action?.allowWrite(writeSpec[0] as Collection<String>, writeSpec[1] as List<String>)
                }
            }
        }

        return workflow
    }
}

/* ORIG : {
  "code": "darProcess",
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
      "action": "send",
      "from": [
        "approved"
      ],
      "to": "sent"
    },
    {
      "action": "cancel",
      "from": [
        "approved"
      ],
      "to": "canceled"
    }
  ]
} */

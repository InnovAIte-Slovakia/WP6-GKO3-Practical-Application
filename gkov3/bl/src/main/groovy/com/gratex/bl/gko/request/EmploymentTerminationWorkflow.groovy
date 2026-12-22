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
class EmploymentTerminationWorkflow extends WorkflowModel {

    @Autowired
    EmploymentTerminationModel employmentTerminationModel

    @Autowired
    ApproverResolver approverResolver

    @Override
    def init() {
        def workflow = workflow()
                .name('EmploymentTermination')
                .description('Manages the lifecycle of an employee contract termination request from initial submission through approval to final processing')
                .start(action()
                        .name('Start')
                        .description('Entry point of the termination workflow; resolves the division approvers for the requester and routes the request to the initial state')
                        .state('initial')
                        .rule(function('approvers')
                                .name('Resolve Approvers')
                                .description('Looks up the division-level approvers for the requester and assigns them to the approvers field so that the correct users receive approval tasks'), ctx -> {
                            ctx.valueMap.approvers = approverResolver.getDivisionApprovers(ctx.valueMap.requester)
                        }))
                .model(employmentTerminationModel.model)
                .states([
                initial: state()
                        .name(Dictionary.get('employmentTerminationWorkflow.initial'))
                        .description('Request has been submitted and is awaiting review; the requester or approver can update or cancel it, or an approver can approve it')
                        .color('state', 'yellow-700')
                        .actions([
                        update: action().internal().model(employmentTerminationModel.model).allow(['@requester', '@approver', 'pm#office', 'employment#write'])
                                .name('Update')
                                .description('Allows editing of the termination request fields while in the initial state'),
                        cancel: action().state('canceled').allow(['@requester', '@approver', 'pm#office', 'employment#write'])
                                .name('Cancel')
                                .description('Withdraws the termination request and moves it to the canceled state'),
                        approve: action().state('approved').allow(['@approver'])
                                .name('Approve')
                                .description('Approves the termination request and advances it to the approved state, ready for final processing')
                ]),
                canceled: state()
                        .name(Dictionary.get('employmentTerminationWorkflow.canceled'))
                        .description('The termination request has been withdrawn; only minor updates are still allowed')
                        .color('state', 'gray-600')
                        .actions([
                        update: action().internal().model(employmentTerminationModel.model).allow(['@requester', 'pm#office', 'employment#write'])
                                .name('Update')
                                .description('Allows minor edits to the canceled termination request for record-keeping purposes')
                ]),
                approved: state()
                        .name(Dictionary.get('employmentTerminationWorkflow.approved'))
                        .description('Request has been approved and is awaiting final processing by HR or administration')
                        .color('state', 'green-600')
                        .actions([
                        update: action().internal().model(employmentTerminationModel.model).allow(['pm#office', 'employment#write'])
                                .name('Update')
                                .description('Allows editing of the approved termination request before it is processed'),
                        cancel: action().state('canceled').allow(['@requester', 'pm#office', '@approver', 'employment#write'])
                                .name('Cancel')
                                .description('Revokes the approval and moves the request back to the canceled state'),
                ])
                ])

        Set<String> allEditableFields = employmentTerminationModel.model.getEditableProperties()
        Set<String> standardEditableFields = allEditableFields - 'requester'
        Set<String> commentNoteField = ['commentNote'] as Set<String>

        def all = ['@approver', '@requester', 'pm#office', 'employment#write']

        Map<String, Map<String, List>> writeRules = ([
                initial: [
                        update: [[standardEditableFields, all]],
                        cancel: [[commentNoteField, all]],
                        approve: [[commentNoteField, all]]
                ],
                canceled: [
                        update: [[commentNoteField, all]]
                ],
                approved: [
                        update: [[standardEditableFields, ['employment#write', 'pm#office', '@approver']]],
                        cancel: [[commentNoteField, all]]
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
  "code": "employmentTerminationProcess",
  "transitions": [
    {
      "action": "create",
      "defaultCreate": true,
      "to": "initial"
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
      "action": "approve",
      "from": [
        "initial"
      ],
      "to": "approved"
    },
    {
      "action": "process",
      "from": [
        "approved"
      ],
      "to": "processed"
    }
  ]
} */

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
class LeaveWorkflow extends WorkflowModel {

    @Autowired
    LeaveModel leaveModel

    @Autowired
    ApproverResolver approverResolver

    @Override
    def init() {
        Set<String> allEditableFields = leaveModel.model.getEditableProperties()
        Set<String> standardEditableFields = allEditableFields - 'requester'
        Set<String> commentNoteField = ['commentNote'] as Set<String>

        def workflow = workflow()
                .name('Leave')
                .description('Manages the lifecycle of an employee leave request for non-SD division employees, routing through approver review to approved or rejected state')
                .start(action()
                        .name('Start')
                        .description('Entry point of the leave workflow; applies only to non-SD divisions; resolves approvers and routes the request to the initial state')
                        .state('initial')
                        .allowWrite(allEditableFields, ['pm#office', 'employment#write'])
                        .allowWriteAll(standardEditableFields)
                        .predicate(function('isDefault')
                                .name('Is Default Division')
                                .description('Returns true when the requester\'s division is not SD, routing the request through this standard leave workflow instead of the SD-specific variant'), { ctx ->
                            ctx.valueMap?.division != 'SD'
                        })
                        .rule(function('approvers')
                                .name('Resolve Approvers')
                                .description('Looks up the approvers for the requester (using the general approver resolver) and assigns them to the approvers field for review'), ctx -> {
                            ctx.valueMap.approvers = approverResolver.getApprovers(ctx.valueMap.requester)
                        })
                )
                .serviceModel(leaveModel.model)
                .states([
                        initial         : state()
                                .name(Dictionary.get('leaveWorkflow.initial'))
                                .description('Leave request has been submitted and is awaiting review; the requester or approver can update or cancel it, or an approver can approve or reject it')
                                .color('state', 'yellow-700')
                                .actions([
                                update : action().internal().model(leaveModel.model).allow(['@requester', '@approver', 'pm#office'])
                                        .name('Update')
                                        .description('Allows the requester or approver to edit the leave request details while in the initial state'),
                                cancel : action().state('canceled').allow(['@requester', '@approver', 'pm#office'])
                                        .name('Cancel')
                                        .description('Withdraws the leave request and moves it to the canceled state; permitted for both the requester and the approver'),

                                reject : action().state('rejected').allow(['@approver', 'pm#office'])
                                        .name('Reject')
                                        .description('Declines the leave request and moves it to the rejected state'),
                                approve: action().state('approved').allow(['@approver', 'pm#office'])
                                        .name('Approve')
                                        .description('Approves the leave request and advances it to the approved state')
                        ]),
                        rejected        : state()
                                .name(Dictionary.get('leaveWorkflow.rejected'))
                                .description('The leave request has been declined; the approver may still make minor edits for documentation')
                                .color('state', 'red-400')
                                .actions([
                                update: action().internal().model(leaveModel.model).allow(['@approver', 'pm#office'])
                                        .name('Update')
                                        .description('Allows the approver to make minor edits to the rejected leave record for administrative purposes')
                        ]),
                        approved: state()
                                .name(Dictionary.get('leaveWorkflow.approved'))
                                .description('Leave request has been approved; it can still be canceled or rejected by an approver if circumstances change')
                                .color('state', 'green-600')
                                .actions([
                                update : action().internal().model(leaveModel.model).allow(['@approver', 'pm#office'])
                                        .name('Update')
                                        .description('Allows the approver to edit the approved leave request for administrative corrections'),
                                cancel : action().state('canceled').allow(['@approver', 'pm#office'])
                                        .name('Cancel')
                                        .description('Revokes the approval and moves the leave request to the canceled state'),
                                reject: action().state('rejected').allow(['@approver', 'pm#office'])
                                        .name('Reject')
                                        .description('Revokes the approval and moves the leave request to the rejected state'),
                        ]),
                        canceled        : state()
                                .name(Dictionary.get('leaveWorkflow.canceled'))
                                .description('The leave request has been withdrawn; the approver may still make minor edits for record-keeping')
                                .color('state', 'gray-600')
                                .actions([
                                update: action().internal().model(leaveModel.model).allow(['@approver', 'pm#office', '@requester'])
                                        .name('Update')
                                        .description('Allows the approver to make minor corrections to the canceled leave record'),
                ])
                ])

        def approverOffice = ['@approver', 'pm#office']
        def requesterOffice = ['@requester', 'pm#office']

        Map<String, Map<String, List>> writeRules = ([
                initial : [
                        update: [[allEditableFields, ['pm#office']],
                                 [standardEditableFields, ['@requester', '@approver']]],
                        cancel: [[commentNoteField, requesterOffice]],
                        reject: [[commentNoteField, approverOffice]]
                ],
                approved: [
                        update: [[standardEditableFields, ['pm#office']],
                                 [commentNoteField, ['@requester', '@approver']]],
                        cancel: [[commentNoteField, requesterOffice]],
                        reject: [[commentNoteField, approverOffice]]
                ],
                rejected: [
                        update: [[commentNoteField, approverOffice]]
                ],
                canceled: [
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
  "code": "leaveProcess",
  "transitions": [
    {
      "action": "create",
      "defaultCreate": true,
      "to": "initial"
    },
    {
      "action": "reject",
      "from": [
        "initial"
      ],
      "to": "rejected"
    },
    {
      "action": "reject",
      "from": [
        "approvedByLeader"
      ],
      "to": "rejected"
    },
    {
      "action": "approve",
      "from": [
        "initial"
      ],
      "to": "approvedByLeader"
    },
    {
      "action": "approve",
      "from": [
        "approvedByLeader"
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
        "approvedByLeader"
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
      "action": "process",
      "from": [
        "approved"
      ],
      "to": "processed"
    }
  ]
} */

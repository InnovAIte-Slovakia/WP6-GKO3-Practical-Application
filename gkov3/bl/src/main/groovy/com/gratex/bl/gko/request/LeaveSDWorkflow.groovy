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
class LeaveSDWorkflow extends WorkflowModel {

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
                .name('LeaveProcessSD')
                .description('''Manages the lifecycle of a leave request for employees in the SD division.
Unlike the standard leave workflow, it routes through an intermediate in-progress state with department-level approvers,
then requires a second approval by division-level (PMO) approvers before final approval.''')
                .start(action()
                        .name('Start')
                        .description('Entry point of the SD leave workflow; applies only to SD division employees; resolves department approvers and routes the request to the initial state')
                        .state('initial')
                        .allowWrite(allEditableFields, ['pm#office', 'employment#write'])
                        .allowWriteAll(standardEditableFields)
                        .predicate(function('isSD')
                                .name('Is SD Division')
                                .description('Returns true when the requester\'s division is SD, routing the leave request through this SD-specific workflow instead of the standard leave workflow'), { ctx ->
                            ctx.valueMap?.division == 'SD'
                        })
                        .rule(function('approvers')
                                .name('Resolve Approvers')
                                .description('Looks up the department-level approvers for the requester and assigns them to the approvers field for the initial review step'), ctx -> {
                            ctx.valueMap.approvers = approverResolver.getDepartmentApprovers(ctx.valueMap.requester)
                        }))
                .model(leaveModel.model)
                .states([
                        initial         : state()
                                .name(Dictionary.get('leaveSDWorkflow.initial'))
                                .description('Leave request has been submitted and is awaiting department-level review; the requester or approver can update or cancel it, or the approver can reject or start processing it')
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
                                        .description('Declines the leave request at the initial stage and moves it to the rejected state'),
                                startWork: action().state('inProgress').allow(['pm#office'])
                                        .name('Start Work')
                                        .description('Department approver begins processing the leave request and advances it to the in-progress state for further review'),
                        ]),
                        rejected        : state()
                                .name(Dictionary.get('leaveSDWorkflow.rejected'))
                                .description('The leave request has been declined; the approver may still make minor edits for documentation purposes')
                                .color('state', 'red-400')
                                .actions([
                                update: action().internal().model(leaveModel.model).allow(['@approver', 'pm#office'])
                                        .name('Update')
                                        .description('Allows the approver to make minor edits to the rejected leave record for administrative or audit purposes')
                        ]),
                        inProgress: state()
                                .name(Dictionary.get('leaveSDWorkflow.inProgress'))
                                .description('Leave request is being processed by the department approver; it can be rejected, canceled, or forwarded for PMO division-level approval')
                                .color('state', 'orange-700')
                                .actions([
                                update: action().internal().model(leaveModel.model).allow(['pm#office'])
                                        .name('Update')
                                        .description('Allows the approver to edit the leave request while it is being processed'),
                                reject: action().state('rejected').allow(['pm#office'])
                                        .name('Reject')
                                        .description('Declines the leave request during processing and moves it to the rejected state'),
                                cancel: action().state('canceled').allow(['pm#office'])
                                        .name('Cancel')
                                        .description('Withdraws the leave request during processing and moves it to the canceled state'),
                                approve: action().state('approvedByPMO').allow(['pm#office'])
                                        .name('Approve By PMO')
                                        .description('Department approver forwards the request for PMO division-level approval; switches the approvers to division-level contacts for the next review step')
                                        .rule(function('approvers')
                                                .name('Resolve Division Approvers')
                                                .description('Replaces the current approvers with division-level approvers (PMO) for the requester, enabling the second-stage approval by the appropriate division authority'), ctx -> {
                                            ctx.valueMap.approvers = approverResolver.getDivisionApprovers(ctx.valueMap.requester)
                                        }),
                        ]),
                        approvedByPMO: state()
                                .name(Dictionary.get('leaveSDWorkflow.approvedByPMO'))
                                .description('Leave request has been forwarded to and is awaiting final approval by the PMO division authority; it can be rejected, canceled, or finally approved')
                                .color('state', 'light-blue-400')
                                .actions([
                                update : action().internal().model(leaveModel.model).allow(['@approver', 'pm#office'])
                                        .name('Update')
                                        .description('Allows the PMO approver to edit the leave request before making a final decision'),
                                reject : action().state('rejected').allow(['@approver', 'pm#office'])
                                        .name('Reject')
                                        .description('PMO approver declines the leave request and moves it to the rejected state'),
                                cancel : action().state('canceled').allow(['@requester', 'pm#office'])
                                        .name('Cancel')
                                        .description('PMO approver withdraws the leave request and moves it to the canceled state'),
                                approve: action().state('approved').allow(['@approver', 'pm#office'])
                                        .name('Approve')
                                        .description('PMO approver grants final approval and advances the leave request to the approved state')
                        ]),
                        approved   : state()
                                .name(Dictionary.get('leaveSDWorkflow.approved'))
                                .description('Leave request has received full approval from both department and PMO levels; it can still be rejected or canceled by the approver')
                                .color('state', 'green-600')
                                .actions([
                                update : action().internal().model(leaveModel.model).allow(['@approver', 'pm#office'])
                                        .name('Update')
                                        .description('Allows the approver to make administrative corrections to the fully approved leave record'),
                                reject : action().state('rejected').allow(['@approver', 'pm#office'])
                                        .name('Reject')
                                        .description('Revokes the full approval and moves the leave request to the rejected state'),
                                cancel : action().state('canceled').allow(['pm#office'])
                                        .name('Cancel')
                                        .description('Revokes the full approval and withdraws the leave request to the canceled state'),
                        ]),
                        canceled        : state()
                                .name(Dictionary.get('leaveSDWorkflow.canceled'))
                                .description('The leave request has been withdrawn; the approver may still make minor edits for record-keeping')
                                .color('state', 'gray-600')
                                .actions([
                                update: action().internal().model(leaveModel.model).allow(['@requester', '@approver', 'pm#office'])
                                        .name('Update')
                                        .description('Allows the approver to make minor corrections to the canceled leave record for administrative purposes')
                ])
                ])

        def approverOffice = ['@approver', 'pm#office']
        def requesterOffice = ['@requester', 'pm#office']

        Map<String, Map<String, List>> writeRules = ([
                initial      : [
                        update: [[allEditableFields, ['pm#office']],
                                 [standardEditableFields, ['@requester', '@approver']]]
                ],
                inProgress   : [
                        update: [[standardEditableFields, ['pm#office']]]
                ],
                rejected     : [
                        update: [[commentNoteField, approverOffice]]
                ],
                canceled     : [
                        update: [[commentNoteField, ['@requester', '@approver', 'pm#office']]]
                ],
                approvedByPMO: [
                        update : [[allEditableFields, ['pm#office']], [commentNoteField, ['@approver']]],
                        reject : [[commentNoteField, approverOffice]],
                        cancel : [[commentNoteField, requesterOffice]],
                        approve: [[commentNoteField, approverOffice]]
                ],
                approved     : [
                        update : [[allEditableFields, ['pm#office']], [commentNoteField, ['@approver']]],
                        reject : [[commentNoteField, approverOffice]],
                        cancel : [[commentNoteField, requesterOffice]]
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
  "code": "leaveProcessSD",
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
        "inProgress"
      ],
      "to": "rejected"
    },
    {
      "action": "reject",
      "from": [
        "approvedByPBO"
      ],
      "to": "rejected"
    },
    {
      "action": "startWork",
      "from": [
        "initial"
      ],
      "to": "inProgress"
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
        "inProgress"
      ],
      "to": "canceled"
    },
    {
      "action": "cancel",
      "from": [
        "approvedByPBO"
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
        "inProgress"
      ],
      "to": "approvedByPBO"
    },
    {
      "action": "approve",
      "from": [
        "approvedByPBO"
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

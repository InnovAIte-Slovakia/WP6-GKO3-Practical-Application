// Generated/modified by AI Kilo Code 7.8.40, used model litellm/google/claude-haiku-5-5
package com.gratex.bl.gko.request

import com.gratex.bl.model.WorkflowModel
import groovy.transform.CompileStatic
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.stereotype.Component

import com.gratex.bl.gko.Dictionary
import static com.gratex.bl.dsl.DslFactory.*

@CompileStatic
@Component
class AbsenceWorkflow extends WorkflowModel {

    @Autowired
    AbsenceModel absenceModel

    @Autowired
    ApproverResolver approverResolver

    @Override
    def init() {
        Set<String> allEditableFields = absenceModel.model.getEditableProperties()
        Set<String> standardEditableFields = allEditableFields - 'requester'
        Set<String> commentNoteField = ['commentNote'] as Set<String>

        def workflow = workflow()
                .name('Absence')
                .description('Manages the lifecycle of an employee absence request from initial submission through approval or rejection by a department approver')
                .start(action()
                        .name('Start')
                        .description('Entry point of the absence workflow; resolves the department approvers for the requester and routes the request to the initial state')
                        .state('initial')
                        .allowWrite(allEditableFields, ['pm#office', 'employment#write'])
                        .allowWriteAll(standardEditableFields)
                        .required(ctx -> {
                            def absenceType = ctx.entityMap['absenceType']
                            ["HO", "Privat", "CourseAttendance"].contains(absenceType) ? ["commentNote"] : null
                        })
                        .rule(function('approvers')
                                .name('Resolve Approvers')
                                .description('Looks up the department-level approvers for the requester and assigns them to the approvers field so that the correct users can review the absence request'), ctx -> {
                            ctx.valueMap.approvers = approverResolver.getDepartmentApprovers(ctx.valueMap.requester)
                        }))
                .model(absenceModel.model)
                .states([
                initial: state()
                        .name(Dictionary.get('absenceWorkflow.initial'))
                        .description('Absence request has been submitted and is awaiting review; the requester or approver can update it, or an approver can approve or reject it')
                        .color('state', 'yellow-700')
                        .actions([
                        update: action().internal().model(absenceModel.model).allow(['@requester', '@approver', 'pm#office'])
                                .name('Update')
                                .description('Allows the requester or approver to edit the absence request details while in the initial state'),
                        approve: action().state('approved').allow(['@approver', 'pm#office'])
                                .name('Approve')
                                .description('Approves the absence request and advances it to the approved state'),
                        reject: action().state('rejected').allow(['@approver', 'pm#office'])
                                .name('Reject')
                                .description('Declines the absence request and moves it to the rejected state'),
                        cancel: action().state('canceled').allow(['@requester', 'pm#office'])
                                .name('Cancel')
                                .description('Cancels the absence request and moves it to the canceled state, by requester')
                ]),
                approved: state()
                        .name(Dictionary.get('absenceWorkflow.approved'))
                        .description('Absence request has been approved; the approver can still reject it if circumstances change')
                        .color('state', 'green-600')
                        .actions([
                        update: action().internal().model(absenceModel.model).allow(['@requester', '@approver', 'pm#office'])
                                .name('Update')
                                .description('Allows the approver to edit the approved absence request for administrative corrections'),
                        reject: action().state('rejected').allow(['@approver', 'pm#office'])
                                .name('Reject')
                                .description('Revokes the approval and moves the absence request to the rejected state')
                ]),
                rejected: state()
                        .name(Dictionary.get('absenceWorkflow.rejected'))
                        .description('Absence request has been declined; the approver may still make minor edits for documentation purposes')
                        .color('state', 'red-400')
                        .actions([
                        update: action().internal().model(absenceModel.model).allow(['@approver', 'pm#office'])
                                .name('Update')
                                .description('Allows the approver to make minor edits to the rejected absence record for administrative or audit purposes'),
                ]),
                 canceled: state()
                         .name(Dictionary.get('absenceWorkflow.canceled'))
                         .description('Absence request has been canceled')
                         .color('state', 'gray-600')
                         .actions([
                                 update: action().internal().model(absenceModel.model).allow(['@requester', '@approver', 'pm#office'])
                                         .name('Update')
                                         .description('Allows the requester, approver or PMO to add a comment note to the canceled absence request'),
                        ])
                ])

        def approverOffice = ['@approver', 'pm#office']
        def requesterOffice = ['@requester', 'pm#office']

        Map<String, Map<String, List>> writeRules = ([
                initial : [
                        update: [
                                 [allEditableFields, ['pm#office', 'employment#write']],
                                 [standardEditableFields, ['@requester', '@approver']]
                                ],
                        cancel: [[commentNoteField, requesterOffice]],
                        reject: [[commentNoteField, approverOffice]]
                ],
                approved: [
                        update: [
                                  [standardEditableFields, ['pm#office']],
                                  [commentNoteField, ['@requester', '@approver']]
                                ],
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
  "code": "absenceProcess",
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
    },
    {
      "action": "reject",
      "from": [
        "approved"
      ],
      "to": "rejected"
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

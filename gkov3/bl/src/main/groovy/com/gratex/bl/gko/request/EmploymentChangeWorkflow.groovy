// Generated/modified by AI Kilo, used model litellm/google/claude-sonnet-4-6
package com.gratex.bl.gko.request

import com.gratex.bl.dsl.DslAction
import com.gratex.bl.gko.Dictionary
import com.gratex.bl.model.WorkflowModel
import groovy.transform.CompileStatic
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.stereotype.Component

import static com.gratex.bl.dsl.DslFactory.*

@CompileStatic
@Component
class EmploymentChangeWorkflow extends WorkflowModel {

    @Autowired
    EmploymentChangeModel employmentChangeModel

    @Autowired
    ApproverResolver approverResolver

    @Override
    def init() {
        def workflow = workflow()
                .name('Employment Change')
                .description('Manages the lifecycle of a employee change contract request from initial submission through approval or rejection')
                .start(action()
                        .name('Start')
                        .description('Entry point of the employment change workflow; resolves the approvers from the department selected on the request and routes the request to the initial state')
                        .state('initial')
                        .rule(function('approvers')
                                .name('Resolve Approvers')
                                .description('Looks up the approvers configured on the department selected on the employment change request and assigns them to the approvers field so that the correct users are notified for review'), ctx -> {
                            ctx.valueMap.approvers = approverResolver.getApproversForDivision(ctx.valueMap.department)
                        }))
                .model(employmentChangeModel.model)
                .states([
                initial: state()
                        .name(Dictionary.get('employmentChangeWorkflow.initial'))
                        .description('Request has been submitted and is awaiting review; it can be updated, canceled, rejected, or approved from this state')
                        .color('state', 'yellow-700')
                        .actions([
                        update: action().internal().model(employmentChangeModel.model).allow(['@requester', '@approver', 'pm#office', 'employment#write'])
                                .name('Update')
                                .description('Allows editing of the employment request fields while in the initial state'),
                        cancel: action().state('canceled').allow(['@requester', 'pm#office', 'employment#write'])
                                .name('Cancel')
                                .description('Withdraws the employment request and moves it to the canceled state'),
                        reject: action().state('rejected').allow(['@approver', 'pm#office'])
                                .name('Reject')
                                .description('Declines the employment request and moves it to the rejected state'),
                        approve: action().state('approved').allow(['@approver'])
                                .name('Approve')
                                .description('Approves the employment request and advances it to the approved state, confirming the onboarding plan')
                ]),
                canceled: state()
                        .name(Dictionary.get('employmentChangeWorkflow.canceled'))
                        .description('The employment request has been withdrawn; minor updates are still permitted for record-keeping')
                        .color('state', 'gray-600')
                        .actions([
                        update: action().internal().model(employmentChangeModel.model).allow(['@requester', 'pm#office', 'employment#write'])
                                .name('Update')
                                .description('Allows minor edits to the canceled employment request for administrative purposes')
                ]),
                approved: state()
                        .name(Dictionary.get('employmentChangeWorkflow.approved'))
                        .description('The onboarding request has been approved; it can still be canceled or updated before the employee starts')
                        .color('state', 'green-600')
                        .actions([
                        update: action().internal().model(employmentChangeModel.model).allow(['pm#office', 'employment#write'])
                                .name('Update')
                                .description('Allows editing of the approved employment request before the employee\'s start date'),
                        cancel: action().state('canceled').allow(['@requester', 'pm#office', '@approver', 'employment#write'])
                                .name('Cancel')
                                .description('Revokes the approval and moves the request to the canceled state')
                ]),
                rejected: state()
                        .name(Dictionary.get('employmentChangeWorkflow.rejected'))
                        .description('The employment request has been declined; minor updates are allowed for documentation or clarification')
                        .color('state', 'red-400')
                        .actions([
                        update: action().internal().model(employmentChangeModel.model).allow(['pm#office', '@approver', 'employment#write'])
                                .name('Update')
                                .description('Allows minor edits to the rejected employment request for administrative or audit purposes')
                ])
                ])

        Set<String> allEditableFields = employmentChangeModel.model.getEditableProperties()
        Set<String> standardEditableFields = allEditableFields - 'requester'
        Set<String> commentNoteField = ['commentNote'] as Set<String>

        def approverOffice = ['@approver', 'pm#office']
        def requesterOffice = ['@requester', 'pm#office']
        def approverRequesterOffice = ['@approver', '@requester', 'pm#office']
        def all = ['@approver', '@requester', 'pm#office', 'employment#write']

        Map<String, Map<String, List>> writeRules = ([
                initial: [
                        update: [
                                 [allEditableFields, ['employment#write', 'pm#office']],
                                 [standardEditableFields, ['@requester', '@approver']]
                                ],
                        cancel: [
                                 [commentNoteField, approverRequesterOffice]
                                ],
                        reject: [[commentNoteField, approverOffice]],
                        approve: [[commentNoteField, approverOffice]]
                ],
                canceled: [
                        update: [[commentNoteField, requesterOffice]]
                ],
                approved: [
                        update: [
                                  [standardEditableFields, ['employment#write', 'pm#office']],
                                  [commentNoteField, ['@approver']]
                                ],
                        cancel: [[commentNoteField, all]]
                ],
                rejected: [
                        update: [
                                [commentNoteField, ['pm#office', '@approver', 'employment#write']]
                                ]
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
  "code": "employmentProcess",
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
      "action": "reject",
      "from": [
        "initial"
      ],
      "to": "rejected"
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

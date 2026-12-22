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
class EmploymentWorkflow extends WorkflowModel {

    @Autowired
    EmploymentModel employmentModel

    @Autowired
    ApproverResolver approverResolver

    @Override
    def init() {
        return workflow()
                .name('Employment')
                .description('Manages the lifecycle of a new employee onboarding request from initial submission through approval or rejection')
                .start(action()
                        .name('Start')
                        .description('Entry point of the employment workflow; resolves the division approvers for the requester and routes the request to the initial state')
                        .state('initial')
                        .rule(function('approvers')
                                .name('Resolve Approvers')
                                .description('Looks up the division-level approvers for the requester and assigns them to the approvers field so that the correct users are notified for review'), ctx -> {
                            ctx.valueMap.approvers = approverResolver.getApproversForDivision(ctx.valueMap.department)
                        }))
                .model(employmentModel.model)
                .states([
                initial: state()
                        .name(Dictionary.get('employmentWorkflow.initial'))
                        .description('Request has been submitted and is awaiting review; it can be updated, canceled, rejected, or approved from this state')
                        .color('state', 'yellow-700')
                        .actions([
                        update: action().internal().model(employmentModel.model).allow(['@requester', 'pm#office'])
                                .name('Update')
                                .description('Allows editing of the employment request fields while in the initial state'),
                        cancel: action().state('canceled').allow(['@requester', 'pm#office'])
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
                        .name(Dictionary.get('employmentWorkflow.canceled'))
                        .description('The employment request has been withdrawn; minor updates are still permitted for record-keeping')
                        .color('state', 'gray-600')
                        .actions([
                        update: action().internal().model(employmentModel.model).allow(['@requester', 'pm#office'])
                                .name('Update')
                                .description('Allows minor edits to the canceled employment request for administrative purposes')
                ]),
                approved: state()
                        .name(Dictionary.get('employmentWorkflow.approved'))
                        .description('The onboarding request has been approved; it can still be canceled or updated before the employee starts')
                        .color('state', 'green-600')
                        .actions([
                        update: action().internal().model(employmentModel.model).allow(['@requester', 'pm#office'])
                                .name('Update')
                                .description('Allows editing of the approved employment request before the employee\'s start date'),
                        cancel: action().state('canceled').allow(['@requester', 'pm#office'])
                                .name('Cancel')
                                .description('Revokes the approval and moves the request to the canceled state')
                ]),
                rejected: state()
                        .name(Dictionary.get('employmentWorkflow.rejected'))
                        .description('The employment request has been declined; minor updates are allowed for documentation or clarification')
                        .color('state', 'red-400')
                        .actions([
                        update: action().internal().model(employmentModel.model).allow(['@requester', 'pm#office'])
                                .name('Update')
                                .description('Allows minor edits to the rejected employment request for administrative or audit purposes')
                ])
                ])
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

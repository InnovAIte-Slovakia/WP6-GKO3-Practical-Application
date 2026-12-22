// Generated/modified by AI Kilo Code 7.8.27, used model litellm/deepseek-v4.1-flash
package com.gratex.bl.gko.request

import com.gratex.bl.interfaces.EntityContext
import com.gratex.bl.model.WorkflowModel
import groovy.transform.CompileStatic
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.stereotype.Component
import com.gratex.bl.dsl.DslModelItem
import com.gratex.bl.dsl.DslObject

import com.gratex.bl.gko.Dictionary
import static com.gratex.bl.dsl.DslFactory.*

@CompileStatic
@Component
class BusinessTripWorkflow extends WorkflowModel {

    @Autowired
    BusinessTripModel businessTripModel

    @Autowired
    BusinessTripCarModel businessTripCarModel

    @Autowired
    ApproverResolver approverResolver

    @Override
    def init() {

        def workflow = workflow()
                .name('BusinessTrip')
                .description('Manages the lifecycle of a business trip request from initial submission through approval, realization (with actual dates), and optional supplementation back to the approved state')
                .start(action()
                        .name('Start')
                        .description('Entry point of the business trip workflow; resolves the division approvers for the requester and routes the request to the initial state')
                        .state('initial')
                        .rule(function('approvers')
                                .name('Resolve Approvers'), ctx -> {
                            ctx.valueMap.approvers = approverResolver.getDepartmentApprovers(ctx.valueMap.requester)
                        }))
                .serviceModel(businessTripCarModel.model)
                .states([
                initial: state()
                        .name(Dictionary.get('businessTripWorkflow.initial'))
                        .description('Business trip request has been submitted and is awaiting review; the requester or approver can update it, or an approver can approve or reject it')
                        .color('state', 'yellow-700')
                        .actions([
                        update: action().internal().model(businessTripCarModel.model).allow(['@requester', '@approver', 'pm#office'])
                                .name('Update')
                                .description('Allows the requester or approver to edit the trip details while in the initial state'),
                        approve: action().state('approved').allow(['@approver', 'pm#office'])
                                .name('Approve')
                                .description('Approves the business trip request and advances it to the approved state'),
                        reject: action().state('rejected').allow(['@approver', 'pm#office'])
                                .name('Reject')
                                .description('Declines the business trip request and moves it to the rejected state'),
                        cancel : action().state('canceled').allow(['@requester', '@approver', 'pm#office'])
                                .name('Cancel')
                                .description('Withdraws the leave request and moves it to the canceled state; permitted for both the requester and the approver'),
                ]),
                approved: state()
                        .name(Dictionary.get('businessTripWorkflow.approved'))
                        .description('Trip has been approved; the approver can reject it, or confirm it as realized once the actual travel dates are known')
                        .color('state', 'green-600')
                        .actions([
                        update: action().internal().model(businessTripCarModel.model).allow(['@approver', 'pm#office'])
                                .name('Update')
                                .description('Allows the approver to edit the approved business trip request before it is realized'),
                        reject: action().state('rejected').allow(['@approver', 'pm#office'])
                                .name('Reject')
                                .description('Revokes the approval and moves the business trip request to the rejected state'),
                        realize: action().state('realized').allow(['@requester', 'pm#office'])
                                .allowWrite(['commentNote'],  ['@requester', 'pm#office'])
                                .name('Realize')
                        .rule('setDefaultRealDates', ctx -> {
                            if ( !ctx.entityMap.dateFromReal)
                                ctx.entityMap.dateFromReal = ctx.entityMap.timeFrom
                            if ( !ctx.entityMap.dateToReal)
                                ctx.entityMap.dateToReal = ctx.entityMap.timeTo
                        })
                                .description('Confirms the trip has taken place; transitions the request to the realized state where actual departure and return times must be provided; company-car trips additionally require both odometer readings')
                ]),
                rejected: state()
                        .name(Dictionary.get('businessTripWorkflow.rejected'))
                        .description('The business trip request has been declined; the approver may still make minor edits for administrative purposes')
                        .color('state', 'red-400')
                        .actions([
                        update: action().internal().model(businessTripCarModel.model).allow(['@approver', 'pm#office'])
                                .name('Update')
                                .description('Allows the approver to make minor corrections to the rejected business trip record'),
                ]),
                realized: state()
                        .name(Dictionary.get('businessTripWorkflow.realized'))
                        .description('The business trip has taken place; actual departure and return date-times are required; the approver can send it back for supplementation if needed')
                        .color('state', 'green-800')
                        .actions([
                        update: action().internal().model(businessTripCarModel.model).allow(['@requester', 'pm#office'])
                                .name('Update')
                                .description('Allows the approver to fill in or correct the actual travel dates (dateFromReal, dateToReal) in the realized state'),
                        supplementation: action().state('approved').allow(['@approver', 'pm#office'])
                                .name('Supplementation')
                                .description('Sends the realized trip back to the approved state for additional corrections or clarifications before finalization'),
                ]),
                canceled        : state()
                        .name(Dictionary.get('businessTripWorkflow.canceled'))
                        .description('The business trip request has been withdrawn; the approver may still make minor edits for record-keeping')
                        .color('state', 'gray-600')
                        .actions([
                                update: action().internal().model(businessTripCarModel.model).allow(['@approver', 'pm#office'])
                                        .name('Update')
                                        .description('Allows the approver to make minor corrections to the canceled leave record for administrative purposes')
                        ])
                ])

        Set<String> allEditableFields = businessTripCarModel.model.getEditableProperties()
        Set<String> commentNoteField = ['commentNote'] as Set<String>

        def approverOffice = ['@approver', 'pm#office']
        def requesterOffice = ['@requester', 'pm#office']

        Map<String, Map<String, List>> writeRules = ([
                approved: [
                        update: [[allEditableFields, ['pm#office']],
                                 [commentNoteField, ['@approver']]],
                        reject: [[commentNoteField, approverOffice]]
                ],
                rejected: [
                        update: [[commentNoteField, approverOffice]]
                ],
                canceled: [
                        update: [[commentNoteField, requesterOffice]]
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
  "code": "businessTripProcess",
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
      "action": "realize",
      "from": [
        "approved"
      ],
      "to": "realized"
    },
    {
      "action": "process",
      "from": [
        "realized"
      ],
      "to": "processed"
    },
    {
      "action": "supplementation",
      "from": [
        "realized"
      ],
      "to": "approved"
    }
  ]
} */

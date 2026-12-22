// Generated/modified by AI Kilo Code 7.8.27, used model litellm/deepseek-v4.1-flash
package com.gratex.bl.gko.request

import com.gratex.bl.interfaces.EntityContext
import com.gratex.bl.interfaces.persistence.EntityRepository
import com.gratex.bl.interfaces.security.UserInfoRepository
import com.gratex.bl.model.WorkflowModel
import com.gratex.bl.object.MapExt
import com.mongodb.client.model.Filters
import groovy.transform.CompileStatic
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.stereotype.Component

import com.gratex.bl.gko.Dictionary
import static com.gratex.bl.dsl.DslFactory.*

@CompileStatic
@Component
class PurchaseWorkflow extends WorkflowModel {

    @Autowired
    PurchaseModel purchaseModel


    @Autowired
    ApproverResolver approverResolver

    @Autowired
    UserInfoRepository userInfoRepository

    private static final String DIVISION_SD = 'SD'
    private static final List<String> SD_APPROVER_ROLES = ['IS_ITSGDIRECTOR', 'IS_ITSG_HEAD']

    @Override
    def init() {
        def workflow = workflow()
                .name('Purchase')
                .description('Manages the lifecycle of a purchase request from initial submission through approval, solver assignment, active work, and completion or waiting states')
                .start(action()
                        .name('Start')
                        .description('Entry point of the purchase workflow; resolves the division approvers for the requester, adds the IS director/head approvers for SD requesters, and routes the request to the initial state')
                        .state('initial')
                        .denyWriteAll(['solver'])
                        .rule(function('approvers')
                                .name('Resolve Approvers')
                                .description('Looks up the division-level approvers for the requester and assigns them to the approvers field. When the requester belongs to division SD, all active users with the IS_ITSGDIRECTOR or IS_ITSG_HEAD role are added as well.'), ctx -> {
                            ctx.valueMap.approvers = resolveApprovers(ctx)
                        }))
                .model(purchaseModel.model)
                .states([
                initial: state()
                        .name(Dictionary.get('purchaseWorkflow.initial'))
                        .description('Request has been submitted and is awaiting review by an approver; the requester or approver can update it, or an approver can approve or reject it')
                        .color('state', 'yellow-700')
                        .actions([
                        update: action().internal().model(purchaseModel.model).allow(['@requester', '@approver'])
                                .name('Update')
                                .description('Allows the requester or approver to edit the purchase request details while in the initial state'),
                        approve: action().state('approved').allow(['@approver'])
                                .name('Approve')
                                .description('Approves the purchase request, advancing it to the approved state where a solver can take it over'),
                        reject: action().state('rejected').allow(['@approver'])
                                .name('Reject')
                                .description('Declines the purchase request in the initial state and moves it to the rejected state'),
                        cancel: action().state('canceled').allow(['@requester'])
                                .name('Cancel')
                                .description('Cancels the absence request and moves it to the canceled state, by requester')
                ]),
                approved: state()
                        .name(Dictionary.get('purchaseWorkflow.approved'))
                        .description('Request has been approved and is waiting for the solver to start work; the solver can reject, request supplementation, or begin processing it')
                        .color('state', 'green-600')
                        .actions([
                        update: action().internal().model(purchaseModel.model).allow(['purchase#office'])
                                .name('Update')
                                .description('Allows the solver to edit purchase request details in the approved state'),
                        reject: action().state('rejected').allow(['@approver', 'purchase#office'])
                                .name('Reject')
                                .description('Solver rejects the approved purchase request and moves it to the rejected state'),
                        cancel: action().state('canceled').allow(['@requester'])
                                .name('Cancel')
                                .description('Cancels the absence request and moves it to the canceled state, by requester'),
                        supplementation: action().state('initial').allow(['purchase#office'])
                                .name('Supplementation')
                                .description('Solver sends the request back to initial state requesting additional information or corrections from the requester'),
                        startWork: action().state('inProgress').allow(['purchase#office'])
                                .required(['solver'])
                                .name('Start Work')
                                .description('Solver begins active work on the purchase request and moves it to the in-progress state'),
                ]),
                rejected: state()
                        .name(Dictionary.get('purchaseWorkflow.rejected'))
                        .description('The purchase request has been declined; the solver or approver may still make minor edits for documentation purposes')
                        .color('state', 'red-400')
                        .actions([
                        update: action().internal().model(purchaseModel.model).allow(['@approver', '@requester', 'purchase#office'])
                                .name('Update')
                                .description('Allows the solver or approver to edit the rejected purchase request for administrative or audit purposes'),
                ]),
                inProgress: state()
                        .name(Dictionary.get('purchaseWorkflow.inProgress'))
                        .description('The solver is actively working on the purchase; it can be processed to completion, put on hold, or rejected if issues arise')
                        .color('state', 'orange-700')
                        .actions([
                        update: action().internal().model(purchaseModel.model).allow(['purchase#office'])
                                .name('Update')
                                .description('Allows the solver to update purchase details while actively working on it'),
                        reject: action().state('rejected').allow(['purchase#office'])
                                .name('Reject')
                                .description('Solver rejects the in-progress purchase request and moves it to the rejected state'),
                        process: action().state('processed').allow(['purchase#office'])
                                .name('Process')
                                .description('Solver marks the purchase as fully fulfilled and moves it to the processed state'),
                        wait: action().state('waiting').allow(['purchase#office'])
                                .name('Wait')
                                .description('Solver puts the purchase request on hold while waiting for external input or resources'),
                ]),
                processed: state()
                        .name(Dictionary.get('purchaseWorkflow.processed'))
                        .description('The purchase has been fulfilled; minor updates are still allowed for record correction by the solver')
                        .color('state', 'light-blue-400')
                        .actions([
                        update: action().internal().model(purchaseModel.model).allow(['purchase#office'])
                                .name('Update')
                                .description('Allows the solver to make minor corrections to the processed purchase record'),
                ]),
                waiting: state()
                        .name(Dictionary.get('purchaseWorkflow.waiting'))
                        .description('The purchase is on hold pending external input; the solver can update it or resume active work when ready')
                        .color('state', 'deep-orange-700')
                        .actions([
                        update: action().internal().model(purchaseModel.model).allow(['purchase#office'])
                                .name('Update')
                                .description('Allows the solver to update the waiting purchase request while it is on hold'),
                        backToWork: action().state('inProgress').allow(['purchase#office'])
                                .name('Back To Work')
                                .description('Resumes active processing of the purchase request and moves it back to the in-progress state')
                ]),
                canceled: state()
                        .name(Dictionary.get('purchaseWorkflow.canceled'))
                        .color('state', 'gray-600')
                        .actions([
                                update: action().internal().model(purchaseModel.model).allow(['purchase#office']),
                        ])
                ])

        Set<String> allEditableFields = purchaseModel.model.getEditableProperties()
        Set<String> standardEditableFields = allEditableFields - 'solver'

        Set<String> commentNoteField = ['commentNote'] as Set<String>
        Set<String> solverField = ['solver'] as Set<String>

        Map<String, Map<String, List>> writeRules = ([
                initial : [
                        update: [
                                [standardEditableFields, ['@requester', '@approver']]
                        ],
                        approve: [[commentNoteField, ['@approver']]],
                        cancel: [[commentNoteField, ['@requester']]],
                        reject: [[commentNoteField, ['@approver']]]
                ],
                approved: [
                        update: [
                                [standardEditableFields, ['@approver', 'purchase#office']]
                        ],
                        reject: [[commentNoteField, ['@approver', 'purchase#office']]],
                        cancel: [[commentNoteField, ['@requester']]],
                        supplementation: [[commentNoteField, ['purchase#office']]],
                        startWork: [[commentNoteField, ['purchase#office']], [solverField, ['purchase#office']]]
                ],
                rejected: [
                        update: [[commentNoteField, ['@approver', '@requester', 'purchase#office']]]
                ],
                inProgress: [
                        update: [
                                [standardEditableFields, ['purchase#office']]
                        ],
                        reject: [[commentNoteField, ['purchase#office']]],
                        process: [[commentNoteField, ['purchase#office']]],
                        wait: [[commentNoteField, ['purchase#office']]]
                ],
                processed: [
                        update: [[commentNoteField, ['purchase#office']]]
                ],
                waiting: [
                        update: [[commentNoteField, ['purchase#office']]],
                        backToWork: [[commentNoteField, ['purchase#office']]]
                ],
                canceled: [
                        update: [[commentNoteField, ['purchase#office']]]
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

    private List<String> resolveApprovers(EntityContext ctx) {
        String requester = ctx.valueMap.string('requester')
        List<String> approvers = new ArrayList<>(approverResolver.getDivisionApprovers(requester))

        if (DIVISION_SD.equalsIgnoreCase(requesterDivision(ctx))) {
            List<MapExt> roleApprovers = userInfoRepository.find(
                    Filters.and(
                            Filters.in('roles', SD_APPROVER_ROLES),
                            Filters.eq('workflow.state', 'active')))
                    .cache(false)
                    .securityFilter(false)
                    .toArray()

            roleApprovers.each { MapExt user ->
                String code = user.get('code') as String
                if (code && !approvers.contains(code)) {
                    approvers.add(code)
                }
            }
        }

        return approvers
    }

    private String requesterDivision(EntityContext ctx) {
        String requester = ctx.valueMap.string('requester')
        if (requester) {
            MapExt user = userInfoRepository.getByEntityId(requester)
            String division = user?.get('division') as String
            if (division) {
                return division
            }
        }
        return ctx.valueMap.string('division')
    }
}

/* ORIG : {
  "code": "purchaseProcess",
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
      "action": "reject",
      "from": [
        "inProgress"
      ],
      "to": "rejected"
    },
    {
      "action": "supplementation",
      "from": [
        "approved"
      ],
      "to": "initial"
    },
    {
      "action": "startWork",
      "from": [
        "approved"
      ],
      "to": "inProgress"
    },
    {
      "action": "process",
      "from": [
        "inProgress"
      ],
      "to": "processed"
    },
    {
      "action": "wait",
      "from": [
        "inProgress"
      ],
      "to": "waiting"
    },
    {
      "action": "backToWork",
      "from": [
        "waiting"
      ],
      "to": "inProgress"
    }
  ]
} */

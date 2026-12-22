// Modified by AI Kilo Code 7.4.22-gratex-016, used model gti-litellm/deepseek-v4.1-flash: requestUnfreeze transition property renamed to unfreezeRequestNote (the declared name does not exist in the model)
// Generated/modified by AI Kilo, used model litellm/google/claude-sonnet-4-6
package com.gratex.bl.gko

import com.gratex.bl.dsl.DslAction
import com.gratex.bl.dsl.DslWorkflow
import com.gratex.bl.model.WorkflowModel
import groovy.transform.CompileStatic
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.stereotype.Component

import static com.gratex.bl.dsl.DslFactory.*

@CompileStatic
@Component
class IssueWorkflow extends WorkflowModel {

    static final def globalActionsByState = [
            cancelProcess          : ['initial', 'canceled', 'serviceAccepted', 'cancelRequested', 'rejected', 'freezeRequested'] as String[],
            freezeProcess: ['initial', 'canceled', 'serviceAccepted', 'cancelRequested', 'rejected', 'freezeRequested'] as String[],
    ]

    static Map getGlobalActions() {
        return [
                requestCancel: action().state('cancelRequested').allow(['sla#office', '@projectAdmin','sla#customer'])
                        .transition(['cancelRequestNote'])
                        .name('Request Cancel')
                        .description('Initiates a cancellation request if the current state allows it; routes to the cancelRequested state')
                        .predicate(function('cancelProcess')
                                .name('Can Request Cancel')
                                .description('Returns true when the current state allows a cancellation request; excludes states already in a cancel or freeze process'),
                                ctx -> !(ctx.workflow.state in globalActionsByState['cancelProcess']))
                        .rule(function('cancelProcessEnterStateSave')
                                .name('Save Cancel Entry State')
                                .description('Saves the current workflow state to cancelProcessEnterState so it can be restored if the cancellation is rejected'),
                                ctx -> ctx.entity.cancelProcessEnterState = ctx.workflow.state),
                requestFreeze: action().state('freezeRequested').allow(['sla#office', '@projectAdmin','sla#customer'])
                        .transition(['freezeRequestNote'])
                        .name('Request Freeze')
                        .description('Initiates a freeze request if the current state allows it; routes to the freezeRequested state')
                        .predicate(function('freezeProcess')
                                .name('Can Request Freeze')
                                .description('Returns true when the current state allows a freeze request; excludes states already in a cancel or freeze process'),
                                ctx -> !(ctx.workflow.state in globalActionsByState['freezeProcess']))
                        .rule(function('freezeProcessEnterStateSave')
                                .name('Save Freeze Entry State')
                                .description('Saves the current workflow state to freezeProcessEnterState so it can be restored if the freeze is rejected'),
                                ctx -> ctx.entity.freezeProcessEnterState = ctx.workflow.state),
        ]
    }

    @Autowired
    IssueModel issueModel

    @Override
    def init() {
        DslWorkflow wf = workflow()
                .name('Issue')
                .description('Manages the lifecycle of a project issue from initial submission through registration, resolution, delivery, and customer acceptance')
                .start(action()
                        .required(['lob','customerPriority', 'serviceType', 'descriptionNote'])
                        .name('Start')
                        .description('Entry point; creates the issue and routes it to the initial state awaiting triage')
                        .state('initial'))
                .serviceModel(issueModel.model)
                .actions(globalActions)
                .states([
                        initial   : state()
                                .name(Dictionary.get('issueWorkflow.initial'))
                                .description('Issue submitted and awaiting triage; it can be registered, canceled, or updated')
                                .color('state', 'yellow-700')
                                .actions([
                                update  : action().internal()
                                        .name('Update')
                                        .description('Edit issue details in the initial state'),
                                register: action().state('registered')
                                        .name('Register')
                                        .description('SLA office registers the issue, validates required fields, and advances it to the registered state'),
                        ]),
                        registered: state()
                                .name(Dictionary.get('issueWorkflow.registered'))
                                .description('Issue registered and enriched; an approver can start work or cancel it')
                                .color('state', 'amber-700')
                                .actions([
                                update : action().internal()
                                        .name('Update')
                                        .description('Edit issue details in the registered state'),
                                solutionToProgress: action().state('solutionInProgress').required(['solver', 'servicePlannedDate'])
                                        .name('Solution To Progress')
                                        .description('Approve the issue and begin active resolution work'),
                                reject: action().state('rejected').transition(['rejectionNote'])
                                        .name('Reject')
                                        .description('Reject the support request as out of scope or not actionable'),
                        ]),
                        solutionInProgress: state()  //renamed from inProgress
                                .name(Dictionary.get('issueWorkflow.inProgress'))
                                .description('Issue is being actively resolved by the assigned team')
                                .color('state', 'orange-700')
                                .actions([
                                update : action().internal()
                                        .name('Update')
                                        .description('Edit issue details while resolution is in progress'),
                                deliver: action().state('serviceDelivered').required(['solutionNote'])
                                        .name('Deliver')
                                        .description('Resolution complete; deliver the result to the customer for acceptance'),
                        ]),
                        serviceDelivered : state() //renamed from delivered
                                .name(Dictionary.get('issueWorkflow.delivered'))
                                .description('Resolution delivered to the customer; awaiting acceptance or rejection')
                                .color('state', 'light-blue-400')
                                .actions([
                                update    : action().internal()
                                        .name('Update')
                                        .description('Edit issue details after delivery'),
                                accept    : action().state('serviceAccepted')
                                        .name('Accept')
                                        .description('Customer accepts the delivered resolution; the issue is closed as accepted'),
                                backToWork: action().state('solutionInProgress').transition(['serviceRejectionNote'])
                                        .name('Back To Work')
                                        .description('Customer rejects the delivery and returns the issue to active resolution'),
                        ]),
                        serviceAccepted  : state()  //renamed from accepted
                                .name(Dictionary.get('issueWorkflow.accepted'))
                                .description('Resolution accepted by the customer; the issue is fully closed')
                                .color('state', 'green-600')
                                .actions([
                                update: action().internal()
                                        .name('Update')
                                        .description('Allow minor corrections to the accepted issue record'),
                        ]),

                        cancelRequested   : state()
                                .name(Dictionary.get('issueWorkflow.cancelRequested'))
                                .description('Cancellation has been requested; awaiting customer or SLA office decision')
                                .color('state', 'blue-gray-400')
                                .actions([
                                        update      : action()
                                                .name('Update')
                                                .description('Edit support request details while a cancellation request is pending'),
                                        acceptCancel: action().state('canceled')
                                                .name('Accept Cancel')
                                                .description('Accept the cancellation; the support request transitions to the canceled state'),
                                        rejectCancel: action().state('').transition(['cancelRejectionNote'])
                                                .name('Reject Cancel')
                                                .description('Reject the cancellation, restoring the support request to its prior state')
                                                .rule(function('cancelProcessEnterStateRestore')
                                                        .name('Restore Cancel Entry State')
                                                        .description('Restores the workflow state to the saved pre-cancel entry state and clears the stored state'), ctx -> {
                                                    ctx.workflow.targetState ( ctx.entity.string('cancelProcessEnterState'))
                                                    ctx.entity.cancelProcessEnterState = null
                                                }),
                                ]),
                        freezeRequested   : state()
                                .name(Dictionary.get('issueWorkflow.freezeRequested'))
                                .description('Freeze of the support request has been requested; awaiting acceptance or rejection')
                                .color('state', 'blue-gray-600')
                                .actions([
                                        update         : action()
                                                .name('Update')
                                                .description('Edit support request details while a freeze request is pending'),
                                        acceptFreeze   : action().state('frozen')
                                                .name('Accept Freeze')
                                                .description('Accept the freeze request; the support request is frozen and no active work proceeds'),
                                        rejectFreeze : action().transition(['freezeRejectionNote'])
                                                .name('Reject Freeze')
                                                .description('Reject the freeze request; the support request transitions to the freeze rejected state')
                                                .rule(function('freezeProcessEnterStateRestore')
                                                        .name('Restore Freeze Entry State')
                                                        .description('Restores the workflow state to the saved pre-freeze entry state and clears the stored state'), ctx -> {
                                                    ctx.workflow.targetState ( ctx.entity.string('freezeProcessEnterState'))
                                                    ctx.entity.freezeProcessEnterState = null
                                                }),
                                ]),
                        frozen            : state()
                                .name(Dictionary.get('issueWorkflow.frozen'))
                                .description('Support request is frozen; no active work proceeds until an unfreeze is requested and accepted')
                                .color('state', 'blue-gray-800')
                                .actions([
                                        update          : action()
                                                .name('Update')
                                                .description('Edit support request details while it is frozen'),
                                        requestUnfreeze: action().state('unfreezeRequested').transition(['unfreezeRequestNote'])
                                                .name('Request Unfreeze')
                                                .description('Request that the frozen support request be unfrozen'),
                                ]),
                        unfreezeRequested : state()
                                .name(Dictionary.get('issueWorkflow.unfreezeRequested'))
                                .description('Unfreeze of the frozen support request has been requested; awaiting decision')
                                .color('state', 'indigo-900')
                                .actions([
                                        update          : action()
                                                .name('Update')
                                                .description('Edit support request details while an unfreeze request is pending'),
                                        acceptUnfreeze   : action().state('frozen')
                                                .name('Accept Freeze')
                                                .description('Accept the freeze request; the support request is frozen and no active work proceeds')
                                                .rule(function('freezeProcessEnterStateRestore')
                                                        .name('Restore Freeze Entry State')
                                                        .description('Restores the workflow state to the saved pre-freeze entry state and clears the stored state'), ctx -> {
                                                    ctx.workflow.targetState ( ctx.entity.string('freezeProcessEnterState'))
                                                    ctx.entity.freezeProcessEnterState = null
                                                }),
                                        rejectUnfreeze : action().state('frozen').transition(['unfreezeRejectionNote'])
                                                .name('Reject Freeze')
                                                .description('Reject the freeze request; the support request transitions to the freeze rejected state'),
                                ]),
                        rejected: state()
                                .name(Dictionary.get('issueWorkflow.rejected'))
                                .description('Support request was rejected; it can be returned to registered for re-evaluation')
                                .color('state', 'red-400')
                                .actions([
                                        update            : action()
                                                .name('Update')
                                                .description('Edit support request details after rejection'),
                                        backToRegistered: action().state('registered')
                                                .name('Back To Registered')
                                                .description('Return the rejected support request to the registered state for re-evaluation'),
                                ]),
                        canceled  : state()
                                .name(Dictionary.get('issueWorkflow.canceled'))
                                .description('Issue has been canceled; minor updates are still permitted for record-keeping')
                                .color('state', 'gray-600')
                                .actions([
                                update: action().internal()
                                        .name('Update')
                                        .description('Allow minor edits to the canceled issue record for administrative purposes'),
                ])

                ])


        List<String> customerStates = ['serviceAccepted',
                                       'serviceDelivered',
                                       'canceled',
                              ]

        List<String> transitionProps = [
                'supplementationNote',
                'rejectionNote', 'serviceRejectionNote',
                'serviceAcceptationNote',
                'cancelRequestNote',
                'freezeRequestNote',
                'unfreezeRequestNote',
                'cancelRejectionNote',
                'freezeRejectionNote',
                'unfreezeRejectionNote',
                'cancelAcceptationNote',
                'freezeAcceptationNote',
                'unfreezeAcceptationNote'
        ]

        //white list by customerAttrs.docx (bold attributes)
        List<String> customerWriteProps = [
                'customerSlaId',
                'name',
                'customerPriority',
                'lob',
                'investmentAction',
                'projectTags',
                'unfreezePlannedDate',
                'supervisor',
                'referentialRequest',
                'businessPriority',
                'stepsToReproduceNote',
                'descriptionNote',

        ]

        //editable except transition actions
        Set<String> editable = wf.serviceModel.getEditableProperties()
        editable.removeAll(transitionProps)

        wf.start.allowWrite(customerWriteProps,['sla#customer'] )
        wf.start.allowWrite(editable,[ 'sla#office', '@projectAdmin' ] )

        for ( entry in wf.states ) {

            for ( actionEntry in entry.value.actions) {

                DslAction action = actionEntry.value
                action.allow(['sla#office', '@projectAdmin'])

                if ( entry.key in customerStates )
                    action.allow([ 'sla#customer'])
            }

            DslAction action = entry.value.actions.get('update')
            if (!action)
                continue

            action.internal().model(wf.serviceModel)

            if ( entry.key in customerStates)
                action.allowWrite(customerWriteProps,['sla#customer'] )

            action.allowWrite(editable,[ 'sla#office', '@projectAdmin' ] )

            if ( entry.key == 'serviceDelivered')
                action.allowWrite(['serviceAcceptationNote'],[ 'sla#office', '@projectAdmin', 'sla#customer' ] )

            if ( entry.key == 'unfreezeRequested')
                action.allowWrite(['unfreezeAcceptationNote'],[ 'sla#office', '@projectAdmin', 'sla#customer' ] )

            if ( entry.key == 'freezeRequested')
                action.allowWrite(['freezeAcceptationNote'],[ 'sla#office', '@projectAdmin', 'sla#customer' ] )

            if ( entry.key == 'cancelRequested')
                action.allowWrite(['cancelAcceptationNote'],[ 'sla#office', '@projectAdmin', 'sla#customer' ] )

        }

        return wf
    }

}


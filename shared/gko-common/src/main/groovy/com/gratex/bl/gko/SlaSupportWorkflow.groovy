// O6: finishProposal carries the note property so the SDP attachment is saved at finish (mapped to Jira SDP_ at finish). Modified by AI Kilo Code 7.8.27-gratex-028, used model gti-litellm/deepseek-v4.1-flash
// Modified by AI Kilo Code 7.4.22-gratex-016, used model gti-litellm/deepseek-v4.1-flash: requestUnfreeze transition property renamed to unfreezeRequestNote (the declared name does not exist in the model)
// Generated/modified by AI Kilo, used model litellm/google/claude-sonnet-4-6
package com.gratex.bl.gko

import com.gratex.bl.dsl.DslAction
import com.gratex.bl.dsl.DslWorkflow
import com.gratex.bl.interfaces.security.UserInfoRepository
import com.gratex.bl.model.EntityModel
import groovy.transform.CompileStatic
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.stereotype.Component

import static com.gratex.bl.dsl.DslFactory.*

@CompileStatic
@Component
class SlaSupportWorkflow extends SlaRequestTaskIntegration {
    @Autowired
    UserInfoRepository userInfoRepository

    static final def globalActionsByState = [
            cancelProcess          : ['initial', 'canceled', 'serviceAccepted', 'rejected', 'cancelRequested', 'freezeRequested'] as String[],
            freezeProcess: ['initial', 'canceled', 'serviceAccepted', 'rejected', 'cancelRequested', 'freezeRequested'] as String[],
    ]

    static Map getGlobalActions() {
        return [
                requestCancel: action().state('cancelRequested').allow(['sla#office', '@projectAdmin','sla#customer'])
                        .transition(['cancelRequestNote'])
                        .name('Request Cancel')
                        .description('Initiates a cancellation request if the current state allows it; routes to the cancelRequested state')
                        .predicate(function('cancelProcess')
                                .name('Can Request Cancel')
                                .description('Returns true when the current state allows a cancellation request; excludes states already in a cancel or freeze process'), ctx -> !(ctx.workflow.state in globalActionsByState['cancelProcess']))
                        .rule(function('cancelProcessEnterStateSave')
                                .name('Save Cancel Entry State')
                                .description('Saves the current workflow state to cancelProcessEnterState so it can be restored if the cancellation is rejected'), ctx -> ctx.entity.cancelProcessEnterState = ctx.workflow.state),
                requestFreeze: action().state('freezeRequested').allow(['sla#office', '@projectAdmin','sla#customer'])
                        .transition(['freezeRequestNote'])
                        .name('Request Freeze')
                        .description('Initiates a freeze request if the current state allows it; routes to the freezeRequested state')
                        .predicate(function('freezeProcess')
                                .name('Can Request Freeze')
                                .description('Returns true when the current state allows a freeze request; excludes states already in a cancel or freeze process'), ctx -> !(ctx.workflow.state in globalActionsByState['freezeProcess']))
                        .rule(function('freezeProcessEnterStateSave')
                                .name('Save Freeze Entry State')
                                .description('Saves the current workflow state to freezeProcessEnterState so it can be restored if the freeze is rejected'), ctx -> ctx.entity.freezeProcessEnterState = ctx.workflow.state),
        ]
    }

    @Autowired
    EntityModel slaSupportModel

    @Override
    Object init() {

        DslWorkflow wf = workflow()
                .name("SupportProcess")
                .description('Manages the full SLA Support Request lifecycle including optional proposal, customer acceptance, implementation, testing, and service delivery; supports cancel and freeze sub-processes')
                .start(action()
                        .required(['lob','customerPriority', 'serviceType', 'descriptionNote'])
                        .name('Start')
                        .description('Entry point; creates the SLA support request and routes it to the initial state awaiting registration')
                        .state("initial"))
                .serviceModel(slaSupportModel.model)
                .actions(globalActions)
                .states([
                        initial: state()
                                .name(Dictionary.get('slaSupportWorkflow.initial'))
                                .description('Support request created by the customer; awaiting registration and triage by the SLA office')
                                .color('state', 'yellow-700')
                                .actions([
                                update  : action().internal()
                                        .name('Update')
                                        .description('Edit support request details before registration'),
                                register: action().state('registered')
                                        .name('Register')
                                        .description('SLA office registers the support request, assigns required fields, and advances it to the registered state'),
                        ]),
                        registered: state()
                                .name(Dictionary.get('slaSupportWorkflow.registered'))
                                .description('Support request registered; the SLA office can proceed with proposal, direct implementation, or reject it')
                                .color('state', 'amber-700')
                                .actions([
                                update            : action()
                                        .name('Update')
                                        .description('Edit registered support request details'),
                                proposalToProgress: action().state('proposalInProgress').required(['solver', 'domainExpert', 'proposalPlannedDate'])
                                        .name('Proposal To Progress')
                                        .description('Start the proposal phase for the support request')
                                        .rule(function('createSdpTask')
                                                .name('Create SDP Task')
                                                .description('Creates an sdp task (type: sdp) linked to this CHR item to track the effort sdp work'), ctx -> {
                                            createTask(ctx, 'sdp')
                                            createTaskIfNotExists(ctx, 'impl')
                                        }),
                                solutionToProgress: action().state('solutionInProgress').required(['solver','domainExpert', 'servicePlannedDate'])
                                        .name('Solution To Progress')
                                        .description('Begin implementation directly, creating an implementation task for tracking')
                                        .rule(function('createImplTask')
                                                .name('Create Implementation Task')
                                                .description('Creates an implementation task (type: impl) linked to this support request to track the resolution work'), ctx ->
                                                createTaskIfNotExists(ctx, 'impl')),
                                reject: action().state('rejected').transition(['rejectionNote'])
                                        .name('Reject')
                                        .description('Reject the support request as out of scope or not actionable'),
                        ]),
                        cancelRequested   : state()
                                .name(Dictionary.get('slaSupportWorkflow.cancelRequested'))
                                .description('Cancellation has been requested; awaiting customer or SLA office decision')
                                .color('state', 'blue-gray-400')
                                .actions([
                                        update      : action()
                                                .name('Update')
                                                .description('Edit support request details while a cancellation request is pending'),
                                        acceptCancel: action().state('canceled')
                                                .name('Accept Cancel')
                                                .description('Accept the cancellation; the support request transitions to the canceled state')
                                                .rule(function('cancelOpenedTasks')
                                                .name('Cancel Opened Tasks')
                                                .description('Cancel all opened tasks related to sla request.'), ctx -> {
                                            cancelTask(ctx)
                                        }),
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
                                .name(Dictionary.get('slaSupportWorkflow.freezeRequested'))
                                .description('Freeze of the support request has been requested; awaiting acceptance or rejection')
                                .color('state', 'blue-gray-600')
                                .actions([
                                        update         : action()
                                                .name('Update')
                                                .description('Edit support request details while a freeze request is pending'),
                                        acceptFreeze   : action().state('frozen')
                                                .name('Accept Freeze')
                                                .description('Accept the freeze request; the support request is frozen and no active work proceeds')
                                                .rule(function('cancelOpenedTasks')
                                                        .name('Cancel Opened Tasks')
                                                        .description('Cancel all opened tasks related to sla request.'), ctx -> {
                                                    cancelTask(ctx)
                                                }),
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
                                .name(Dictionary.get('slaSupportWorkflow.frozen'))
                                .description('Support request is frozen; no active work proceeds until an unfreeze is requested and accepted')
                                .color('state', 'blue-gray-800')
                                .actions([
                                        update          : action()
                                                .name('Update')
                                                .description('Edit support request details while it is frozen'),
                                        requestUnfreeze: action().state('unfreezeRequested').transition(['unfreezeRequestNote'])
                                                .name('Request Unfreeze')
                                                .description('Request that the frozen support request be unfrozen')
                                                .rule(function('reopenCanceledTasks')
                                                .name('Reopen Canceled Tasks')
                                                .description('Reopen all canceled tasks related to sla request.'), ctx -> {
                                                    unfreezeTask(ctx)
                                        }),
                                ]),
                        unfreezeRequested : state()
                                .name(Dictionary.get('slaSupportWorkflow.unfreezeRequested'))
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
                                .name(Dictionary.get('slaSupportWorkflow.rejected'))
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
                        proposalInProgress: state()
                                .name(Dictionary.get('slaSupportWorkflow.proposalInProgress'))
                                .description('The SLA team is preparing a proposal for the support request; may request supplementation from the customer')
                                .color('state', 'light-blue-400')
                                .actions([
                                update            : action()
                                        .name('Update')
                                        .description('Edit support request details while the proposal is being prepared'),
                                finishProposal: action().state('proposalFinished').transition(['proposalNote'])
                                        .name('Finish Proposal')
                                        .description('Mark the proposal draft as finished, ready for final review and submission'),
                                requestSupplementation: action().state('supplementation').transition(['supplementationNote'])
                                        .name('Request Supplementation')
                                        .description('Request additional information from the customer needed to complete the proposal'),
                        ]),
                        supplementation: state()
                                .name(Dictionary.get('slaSupportWorkflow.supplementation'))
                                .description('Waiting for the customer to provide additional information requested during proposal preparation')
                                .color('state', 'purple-800')
                                .actions([
                                update            : action()
                                        .name('Update')
                                        .description('Edit support request details while supplementation is awaited'),
                                provideSupplementation: action().state('proposalInProgress').transition(['supplementationNote'])
                                        .name('Provide Supplementation')
                                        .description('Customer has provided the requested additional information; resume proposal preparation'),
                                //backToRegistered: action().state('registered')
                        ]),
                        proposalFinished: state()
                                .name(Dictionary.get('slaSupportWorkflow.proposalFinished'))
                                .description('Proposal draft complete; it can be submitted to the customer, delivered directly, or returned for revision')
                                .color('state', 'orange-700')
                                .actions([
                                update            : action()
                                        .name('Update')
                                        .description('Edit support request details after the proposal is finished'),
                                submitProposal: action().state('proposalSubmitted')
                                        .name('Submit Proposal')
                                        .description('Submit the finished proposal to the customer for acceptance or rejection'),
                                backToProposalInProgress: action().state('proposalInProgress')
                                        .name('Back To Proposal In Progress')
                                        .description('Return the finished proposal to in-progress for further revision'),
                                deliverService: action().state('serviceDelivered').required(['limit','solutionNote'])
                                        .name('Deliver Service')
                                        .description('Deliver the service directly from the proposal finished state'),
                        ]),
                        proposalSubmitted: state()
                                .name(Dictionary.get('slaSupportWorkflow.proposalSubmitted'))
                                .description('Proposal submitted to the customer; awaiting acceptance or rejection')
                                .color('state', 'lime-600')
                                .actions([
                                update            : action()
                                        .name('Update')
                                        .description('Edit support request details while the proposal awaits customer decision'),
                                acceptProposal: action().state('proposalAccepted')
                                        .name('Accept Proposal')
                                        .description('Customer accepts the proposal; the support request advances to proposal accepted'),
                                rejectProposal: action().state('proposalRejected')
                                        .name('Reject Proposal')
                                        .description('Customer rejects the proposal; it returns for revision'),
                        ]),
                        //twoStageAcceptation: state().actions([
                        //        update            : action(),
                        //        twoStageAcceptProposal: action().state('proposalAccepted'),
                        //        rejectProposal: action().state('proposalRejected')
                        //]),
                        proposalAccepted: state()
                                .name(Dictionary.get('slaSupportWorkflow.proposalAccepted'))
                                .description('Customer accepted the proposal; the SLA office can begin implementation work')
                                .color('state', 'teal-400')
                                .actions([
                                update            : action()
                                        .name('Update')
                                        .description('Edit support request details after proposal acceptance'),
                                solutionToProgress: action().state('solutionInProgress').required(['solver', 'servicePlannedDate'])
                                        .name('Solution To Progress')
                                        .description('Begin implementation work on the accepted support request'),
                        ]),
                        proposalRejected: state()
                                .name(Dictionary.get('slaSupportWorkflow.proposalRejected'))
                                .description('Customer rejected the proposal; it can be revised and resubmitted')
                                .color('state', 'pink-900')
                                .actions([
                                update            : action()
                                        .name('Update')
                                        .description('Edit support request details after proposal rejection'),
                        //        toReview: action().state('proposalInReview'),
                                submitProposal: action().state('proposalSubmitted')
                                        .name('Submit Proposal')
                                        .description('Resubmit the revised proposal to the customer'),
                                backToProposalnProgress: action().state('proposalInProgress')
                                        .name('Back To Proposal In Progress')
                                        .description('Return the rejected proposal to in-progress for revision'),
                        ]),
                        solutionInProgress: state()
                                .name(Dictionary.get('slaSupportWorkflow.solutionInProgress'))
                                .description('Implementation of the support resolution is actively in progress')
                                .color('state', 'lime-700')
                                .actions([
                                update            : action()
                                        .name('Update')
                                        .description('Edit support request details while implementation is in progress'),
                                toSolved: action().state('solved')
                                        .name('To Solved')
                                        .description('Mark the implementation as complete and advance to the solved state'),
                                requestCooperation: action().state('cooperation')
                                        .name('Request Cooperation')
                                        .description('Request input or data from the customer needed to complete the implementation'),
                        ]),
                        cooperation: state()
                                .name(Dictionary.get('slaSupportWorkflow.cooperation'))
                                .description('Waiting for the customer to provide input or data needed to continue implementation')
                                .color('state', 'brown-700')
                                .actions([
                                update            : action()
                                        .name('Update')
                                        .description('Edit support request details while waiting for customer cooperation'),
                                provideCooperation: action().state('solutionInProgress')
                                        .transition(['cooperationNote'])
                                        .name('Provide Cooperation')
                                        .description('Customer has provided the requested input; resume active implementation work')
                                        .rule('taskBackToProgress', ctx-> {
                                            backToWork(ctx)
                                        }),
                                //backToRegistered: action().state('registered')
                        ]),
                        solved: state()
                                .name(Dictionary.get('slaSupportWorkflow.solved'))
                                .description('Implementation complete; ready for testing or direct service delivery')
                                .color('state', 'green-600')
                                .actions([
                                update            : action()
                                        .name('Update')
                                        .description('Edit support request details in the solved state'),
                                toTesting: action().state('inTesting').required(['solutionNote'])
                                        .name('To Testing')
                                        .description('Hand the solution off to the tester for formal verification'),
                                deliverService: action().state('serviceDelivered').required(['limit','solutionNote'])
                                        .name('Deliver Service')
                                        .description('Deliver the solution directly to the customer without a separate testing phase'),
                                backToSolutionInProgress: action().state('solutionInProgress')
                                        .name('Back To Solution In Progress')
                                        .description('Return to active implementation if additional changes are needed')
                                        .rule(function('reopenImplTask')
                                                .name('Reopen Implementation Task')
                                                .description('Reopens an implementation task (type: impl) linked to this CHR item to track the effort implementation work'), ctx ->
                                                reopenTask(ctx, 'impl')),
                        ]),
                        inTesting: state()
                                .name(Dictionary.get('slaSupportWorkflow.inTesting'))
                                .description('Solution is being tested by the customer or a dedicated tester')
                                .color('state', 'blue-900')
                                .actions([
                                update            : action()
                                        .name('Update')
                                        .description('Edit support request details while under testing'),
                                acceptTest: action().state('testingAccepted')
                                        .name('Accept Test')
                                        .description('Testing passed; advance to testing accepted, ready for service delivery'),
                                doNotAcceptTest: action().state('testingNotAccepted')
                                        .name('Do Not Accept Test')
                                        .description('Testing failed; the implementation must be revised'),
                        ]),
                        testingAccepted: state()
                                .name(Dictionary.get('slaSupportWorkflow.testingAccepted'))
                                .description('Testing passed; the solution is ready for formal service delivery')
                                .color('state', 'green-800')
                                .actions([
                                update            : action()
                                        .name('Update')
                                        .description('Edit support request details after testing acceptance'),
                                deliverService: action().state('serviceDelivered').required(['limit'])
                                        .name('Deliver Service')
                                        .description('Deliver the tested solution to the customer for formal acceptance'),
                                //backToTesting: action().state('inTesting')
                        ]),
                        serviceDelivered: state()
                                .name(Dictionary.get('slaSupportWorkflow.serviceDelivered'))
                                .description('Solution delivered to the customer; awaiting formal acceptance or rejection')
                                .color('state', 'cyan-400')
                                .actions([
                                update            : action()
                                        .name('Update')
                                        .description('Edit support request details after service delivery'),
                                acceptService: action().state('serviceAccepted')
                                        .name('Accept Service')
                                        .description('Customer formally accepts the delivered solution; the support request is closed'),
                                doNotAcceptService: action().state('serviceNotAccepted').transition(['serviceRejectionNote'])
                                        .name('Do Not Accept Service')
                                        .description('Customer rejects the delivered service; the solution must be revised'),
                        ]),
                        testingNotAccepted: state()
                                .name(Dictionary.get('slaSupportWorkflow.testingNotAccepted'))
                                .description('Testing failed; the implementation must be revised before re-delivery')
                                .color('state', 'pink-300')
                                .actions([
                                update            : action()
                                        .name('Update')
                                        .description('Edit support request details after testing rejection'),
                                solutionToProgress: action().state('solutionInProgress')
                                        .name('Solution To Progress')
                                        .description('Return to active implementation to address testing failures')
                                        .rule(function('reopenImplTask')
                                                .name('Reopen Implementation Task')
                                                .description('Reopens an implementation task (type: impl) linked to this CHR item to track the effort implementation work'), ctx ->
                                                reopenTask(ctx, 'impl')),
                                backToTesting: action().state('inTesting')
                                        .name('Back To Testing')
                                        .description('Return to the testing state without restarting implementation'),
                        ]),
                        serviceNotAccepted: state()
                                .name(Dictionary.get('slaSupportWorkflow.serviceNotAccepted'))
                                .description('Customer rejected the delivered service; the implementation must be revised')
                                .color('state', 'pink-600')
                                .actions([
                                update            : action()
                                        .name('Update')
                                        .description('Edit support request details after service rejection'),
                                solutionToProgress: action().state('solutionInProgress')
                                        .name('Solution To Progress')
                                        .description('Return to active implementation to address the customer\'s rejection')
                                        .rule(function('reopenImplTask')
                                                .name('Reopen Implementation Task')
                                                .description('Reopens an implementation task (type: impl) linked to this CHR item to track the effort implementation work'), ctx ->
                                                reopenTask(ctx, 'impl')),
                                backToServiceDelivered: action().state('serviceDelivered')
                                        .name('Back To Service Delivered')
                                        .description('Return to the service delivered state without restarting implementation'),
                        ]),
                        serviceAccepted: state()
                                .name(Dictionary.get('slaSupportWorkflow.serviceAccepted'))
                                .description('Customer formally accepted the delivered service; the support request is fully closed')
                                .color('state', 'light-green-400')
                                .actions([
                                update            : action()
                                        .name('Update')
                                        .description('Allow minor corrections to the accepted support request record'),
                                //ADD RULE: len pre rolu slaOffice
                                reopen: action().state('serviceNotAccepted')
                                        .name('Reopen')
                                        .description('Reopen the accepted support request if issues are discovered after acceptance'),
                        ]),
                        canceled: state()
                                .name(Dictionary.get('slaSupportWorkflow.canceled'))
                                .description('Support request has been canceled; it can be reopened to restore the prior workflow state')
                                .color('state', 'gray-600')
                                .actions([
                                //ADD RULE: len pre rolu slaOffice
                                // state('') bude stav, z ktoreho bol kliknuty cancelRequest
                                reopen: action().state('')
                                        .name('Reopen')
                                        .description('Reopen the canceled support request, restoring the workflow state to where the cancellation was requested')
                                        .rule(function('cancelProcessEnterStateRestore')
                                                .name('Restore Cancel Entry State')
                                                .description('Restores the workflow state to the saved pre-cancel entry state and clears the stored state'), ctx -> {
                                            ctx.workflow.targetState ( ctx.entity.string('freezeProcessEnterState'))
                                            ctx.entity.cancelProcessEnterState = null
                                        }),
                        ])
                ])

        List<String> customerStates = ['rejected',
                                       'proposalSubmitted',
                                       'proposalSupervised',
                                       'appraisalSupervised',
                                       'serviceDelivered',
                                       'acceptationProtocolSent',
                                       'supplementation',
                                       'cooperation',
                                       'inTesting']
        List<String> salesStates = [ 'proposalInReview']

        List<String> transitionProps = [
                'proposalNote','salesReturnNote','proposalReturnNote','supplementationNote',
                'rejectionNote', 'cooperationNote', 'serviceRejectionNote',
                'acceptationNote','serviceAcceptationNote',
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
                if ( entry.key in salesStates && actionEntry.key != 'update')
                    action.allow([ '@projectSales'])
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

            if ( entry.key in [ 'proposalSubmitted'])
                action.allowWrite(['acceptationNote'],[ 'sla#office', '@projectAdmin' , 'sla#customer'] )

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

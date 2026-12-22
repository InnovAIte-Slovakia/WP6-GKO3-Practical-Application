// Modified by AI Kilo Code 7.4.22-gratex-016, used model gti-litellm/deepseek-v4.1-flash: requestUnfreeze transition property renamed to unfreezeRequestNote (the declared name does not exist in the model)
// O6: finishProposal/appraisalFinish carry the note property so attachments are saved at finish (mapped to Jira Appraisal_/SDP_ at finish). Modified by AI Kilo Code 7.8.27-gratex-028, used model gti-litellm/deepseek-v4.1-flash
// Generated/modified by AI Kilo, used model litellm/google/claude-sonnet-4-6
// Modified by AI Kilo Code 7.4.22-gratex-016, used model gti-litellm/deepseek-v4.1-flash: customerWriteProps populated from the bold attributes in customerAttrs.docx
package com.gratex.bl.gko

import com.gratex.bl.dsl.DslAction
import com.gratex.bl.dsl.DslWorkflow
import com.gratex.bl.interfaces.persistence.EntityRepository
import com.gratex.bl.interfaces.security.UserInfoRepository
import com.gratex.bl.model.EntityModel
import groovy.transform.CompileStatic
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.stereotype.Component

import static com.gratex.bl.dsl.DslFactory.*

@CompileStatic
@Component
class SlaChrWorkflow extends SlaRequestTaskIntegration {
    @Autowired
    UserInfoRepository userInfoRepository

    @Autowired
    EntityRepository projectItemPathRepository

    static final def globalActionsByState = [
            cancelProcess          : ['initial', 'canceled', 'serviceAccepted', 'rejected', 'cancelRequested', 'freezeRequested'] as String[],
            freezeProcess: ['initial', 'canceled', 'serviceAccepted', 'rejected', 'cancelRequested', 'freezeRequested'] as String[],
    ]

    private static Map getGlobalActions() {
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
    EntityModel slaChrModel

    @Override
    Object init() {

        DslWorkflow wf = workflow()
                .name("SlaChr")
                .description('Manages the full SLA Change Request lifecycle including optional appraisal, proposal negotiation, implementation, testing, and service delivery; supports cancel and freeze sub-processes')
                .start(action().allow(['sla#office', '@projectAdmin','sla#customer'])
                        .required(['lob','customerPriority', 'serviceType', 'descriptionNote'])
                        .name('Start')
                        .description('Entry point; creates the SLA change request and routes it to the initial state awaiting registration')
                        .state("initial"))
                .serviceModel(slaChrModel.model)
                .actions(globalActions)
                .states([
                        initial: state()
                                .name(Dictionary.get('slaChrWorkflow.initial'))
                                .description('SLA change request created; awaiting registration and initial validation by the SLA office')
                                .color('state', 'yellow-700')
                                .actions([
                                update  : action().internal()
                                        .name('Update')
                                        .description('Edit change request details before registration'),
                                register: action().state('registered') 
                                        .name('Register')
                                        .description('Register the change request, assign required fields, and advance it to the registered state'),
                        ]),
                        registered: state()
                                .name(Dictionary.get('slaChrWorkflow.registered'))
                                .description('Change request registered; the SLA office can proceed with appraisal, proposal, solution, or reject it')
                                .color('state', 'amber-700')
                                .actions([
                                update            : action() 
                                        .name('Update')
                                        .description('Edit registered change request details'),
                                reject: action().state('rejected').transition(['rejectionNote'])
                                        .name('Reject')
                                        .description('Reject the change request as out of scope or invalid'),
                                proposalToProgress: action().state('proposalInProgress').required(['solver', 'domainExpert', 'proposalPlannedDate'])
                                        .name('Proposal To Progress')
                                        .description('Start the proposal (SDP) phase directly, skipping the appraisal step')
                                        .rule(function('createSdpTask')
                                                .name('Create SDP Task')
                                                .description('Creates an sdp task (type: sdp) linked to this CHR item to track the effort sdp work'), ctx -> {
                                            createTask(ctx, 'sdp')
                                            createTaskIfNotExists(ctx, 'impl')
                                        }),
                                solutionToProgress: action().state('solutionInProgress').required(['solver','domainExpert', 'servicePlannedDate'])
                                        .name('Solution To Progress')
                                        .description('Begin implementation directly, skipping appraisal and proposal phases')
                                        .rule(function('createImplTask')
                                                .name('Create Implementation Task')
                                                .description('Creates an implementation task (type: impl) linked to this CHR item to track the effort implementation work'), ctx ->
                                                createTaskIfNotExists(ctx, 'impl')),
                                appraisalToProgress: action().state('appraisalInProgress').required(['domainExpert'])
                                        .name('Appraisal To Progress')
                                        .description('Begin the effort estimation (appraisal) phase, creating an appraisal task for tracking')
                                        .rule(function('createAppraisalTask')
                                                .name('Create Appraisal Task')
                                                .description('Creates an appraisal estimation task (type: appraisal) linked to this CHR item to track the effort estimation work'), ctx ->
                                                createTask(ctx, 'appraisal')),
                        ]),
                        cancelRequested   : state()
                                .name(Dictionary.get('slaChrWorkflow.cancelRequested'))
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
                                                    ctx.workflow.targetState(ctx.entity.string('cancelProcessEnterState'))
                                                    ctx.entity.cancelProcessEnterState = null
                                                }),
                                ]),
                        freezeRequested   : state()
                                .name(Dictionary.get('slaChrWorkflow.freezeRequested'))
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
                                                    ctx.workflow.targetState(ctx.entity.string('freezeProcessEnterState'))
                                                    ctx.entity.freezeProcessEnterState = null
                                                }),
                                ]),
                        frozen            : state()
                                .name(Dictionary.get('slaChrWorkflow.frozen'))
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
                                .name(Dictionary.get('slaChrWorkflow.unfreezeRequested'))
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
                                                     ctx.workflow.targetState(ctx.entity.string('freezeProcessEnterState'))
                                                    ctx.entity.freezeProcessEnterState = null
                                                }),
                                        rejectUnfreeze : action().state('frozen').transition(['unfreezeRejectionNote'])
                                                .name('Reject Freeze')
                                                .description('Reject the freeze request; the support request transitions to the freeze rejected state'),
                                ]),
                        rejected: state()
                                .name(Dictionary.get('slaChrWorkflow.rejected'))
                                .description('Change request was rejected; it can be returned to registered for re-evaluation')
                                .color('state', 'red-400')
                                .actions([
                                update            : action()
                                        .name('Update')
                                        .description('Edit change request details after rejection'),
                                backToRegistered: action().state('registered')
                                        .name('Back To Registered')
                                        .description('Return the rejected change request to the registered state for re-evaluation'),
                        ]),
                        proposalInProgress: state()
                                .name(Dictionary.get('slaChrWorkflow.proposalInProgress'))
                                .description('The SLA team is preparing the proposal (SDP) for the customer; may request supplementation')
                                .color('state', 'light-blue-400')
                                .actions([
                                update            : action() 
                                        .name('Update')
                                        .description('Edit change request details while the proposal is being prepared'),
                                finishProposal: action().state('proposalFinished').transition(['proposalNote'])
                                        .name('Finish Proposal')
                                        .description('Mark the proposal draft as finished and ready for final review before submission'),
                                requestSupplementation: action().state('supplementation').transition(['supplementationNote'])
                                        .name('Request Supplementation')
                                        .description('Request additional information from the customer needed to complete the proposal'),
                        ]),
                        supplementation: state()
                                .name(Dictionary.get('slaChrWorkflow.supplementation'))
                                .description('Waiting for the customer to provide additional information requested during proposal preparation')
                                .color('state', 'purple-800')
                                .actions([
                                update            : action()
                                        .name('Update')
                                        .description('Edit change request details while supplementation is awaited'),
                                provideSupplementation: action().state('proposalInProgress').transition(['supplementationNote'])
                                        .name('Provide Supplementation')
                                        .description('Customer has provided the requested additional information; resume proposal preparation'),
                        ]),
                        proposalFinished: state()
                                .name(Dictionary.get('slaChrWorkflow.proposalFinished'))
                                .description('Proposal draft is complete; it can be submitted to the customer, delivered directly, or returned for revision')
                                .color('state', 'orange-700')
                                .actions([
                                update            : action() 
                                        .name('Update')
                                        .description('Edit change request details after the proposal is finished'),
                                submitProposal: action().state('proposalSubmitted')
                                        .name('Submit Proposal')
                                        .description('Submit the finished proposal to the customer for acceptance or rejection'),
                                backToProposalInProgress: action().state('proposalInProgress').transition(['salesReturnNote'])
                                        .name('Back To Proposal In Progress')
                                        .description('Return the finished proposal to in-progress for further revision'),
                                deliverService: action().state('serviceDelivered') .required(['limit', 'solutionNote'])
                                        .name('Deliver Service')
                                        .description('Deliver the service directly from the proposal finished state'),
                        ]),
                        proposalSubmitted: state()
                                .name(Dictionary.get('slaChrWorkflow.proposalSubmitted'))
                                .description('Proposal submitted to the customer; awaiting acceptance or rejection')
                                .color('state', 'lime-600')
                                .actions([
                                update            : action()
                                        .name('Update')
                                        .description('Edit change request details while the proposal is awaiting customer decision'),
                                acceptProposal: action().state('proposalAccepted')
                                        .name('Accept Proposal')
                                        .description('Customer accepts the proposal; the change request advances to proposal accepted'),
                                rejectProposal: action().state('proposalRejected').transition(['proposalReturnNote'])
                                        .name('Reject Proposal')
                                        .description('Customer rejects the proposal; the proposal task is reopened for revision')
                                        .rule(function('reopenProposalTask')
                                                .name('Reopen Proposal Task')
                                                .description('Reopens the SDP proposal task associated with this CHR item, returning it to initial state for revision after proposal rejection'), ctx -> reopenTask(ctx, 'sdp')),
                        ]),
                        proposalAccepted: state()
                                .name(Dictionary.get('slaChrWorkflow.proposalAccepted'))
                                .description('Customer accepted the proposal; the SLA office can begin implementation work')
                                .color('state', 'teal-400')
                                .actions([
                                update            : action() 
                                        .name('Update')
                                        .description('Edit change request details after proposal acceptance'),
                                solutionToProgress: action().state('solutionInProgress').required(['solver', 'servicePlannedDate'])
                                        .name('Solution To Progress')
                                        .description('Begin implementation work on the accepted change request'),
                        ]),
                        proposalRejected: state()
                                .name(Dictionary.get('slaChrWorkflow.proposalRejected'))
                                .description('Customer rejected the proposal; it can be revised and resubmitted or returned to in-progress')
                                .color('state', 'pink-900')
                                .actions([
                                update            : action() 
                                        .name('Update')
                                        .description('Edit change request details after proposal rejection'),
                                submitProposal: action().state('proposalSubmitted') 
                                        .name('Submit Proposal')
                                        .description('Resubmit the revised proposal to the customer'),
                                backToProposalnProgress: action().state('proposalInProgress') 
                                        .name('Back To Proposal In Progress')
                                        .description('Return the rejected proposal to in-progress for further revision'),
                        ]),
                        appraisalInProgress: state()
                                .name(Dictionary.get('slaChrWorkflow.appraisalInProgress'))
                                .description('The SLA team is performing effort estimation (appraisal) for this change request')
                                .color('state', 'indigo-400')
                                .actions([
                                update            : action() 
                                        .name('Update')
                                        .description('Edit change request details while the appraisal is in progress'),
                                appraisalFinish: action().state('appraisalFinished').transition(['appraisalNote'])
                                        .name('Appraisal Finish')
                                        .description('Mark the appraisal as finished, ready for review before submission'),
                                requestSupplementation: action().state('supplementationAppraisal').transition(['supplementationNote'])
                                        .name('Request Supplementation')
                                        .description('Request additional information from the customer needed to complete the appraisal'),
                        ]),
                        appraisalFinished: state()
                                .name(Dictionary.get('slaChrWorkflow.appraisalFinished'))
                                .description('Effort estimation complete; the appraisal can be submitted to the customer or returned for revision')
                                .color('state', 'brown-900')
                                .actions([
                                update            : action() 
                                        .name('Update')
                                        .description('Edit change request details after appraisal is finished'),
                                submitAppraisal: action().state('appraisalSubmitted')
                                        .name('Submit Appraisal')
                                        .description('Submit the finished appraisal to the customer for review and acceptance'),
                                backToAppraisalInProgress: action().state('appraisalInProgress').transition(['salesReturnNote'])
                                        .name('Back To Appraisal In Progress')
                                        .description('Return the appraisal to in-progress for further revision'),
                        ]),
                        appraisalSubmitted: state()
                                .name(Dictionary.get('slaChrWorkflow.appraisalSubmitted'))
                                .description('Appraisal submitted to the customer; awaiting acceptance or rejection')
                                .color('state', 'brown-400')
                                .actions([
                                update            : action()
                                        .name('Update')
                                        .description('Edit change request details while the appraisal awaits customer decision'),
                                acceptAppraisal: action().state('appraisalAccepted')
                                        .name('Accept Appraisal')
                                        .description('Customer accepts the appraisal; proposal and implementation tasks are created automatically')
                                        .rule(function('createProposalAndImplTasks')
                                                .name('Create Proposal And Implementation Tasks')
                                                .description('Creates an SDP proposal task and an implementation realisation task linked to this CHR after appraisal acceptance'), ctx -> {
                                            createTask(ctx, 'sdp')
                                            createTaskIfNotExists(ctx, 'impl')
                                        }),
                                rejectAppraisal: action().state('appraisalRejected')
                                        .name('Reject Appraisal')
                                        .description('Customer rejects the appraisal; the appraisal task is reopened for revision')
                                        .rule(function('reopenAppraisalTask')
                                                .name('Reopen Appraisal Task')
                                                .description('Reopens the appraisal task for revision after the customer rejects the submitted appraisal'), ctx -> reopenTask(ctx, 'appraisal')),
                         ]),
                         appraisalAccepted: state()
                                .name(Dictionary.get('slaChrWorkflow.appraisalAccepted'))
                                .description('Customer accepted the appraisal; the SLA office can proceed to the proposal phase')
                                .color('state', 'cyan-800')
                                .actions([
                                update            : action() 
                                        .name('Update')
                                        .description('Edit change request details after appraisal acceptance'),
                                proposalToProgress: action().state('proposalInProgress').required([ 'proposalPlannedDate'])
                                        .name('Proposal To Progress')
                                        .description('Begin the proposal preparation phase following appraisal acceptance'),
                        ]),
                        appraisalRejected: state()
                                .name(Dictionary.get('slaChrWorkflow.appraisalRejected'))
                                .description('Customer rejected the appraisal; it can be revised and resubmitted')
                                .color('state', 'deep-orange-700')
                                .actions([
                                update            : action() 
                                        .name('Update')
                                        .description('Edit change request details after appraisal rejection'),
                                backToAppraisalInProgress: action().state('appraisalInProgress') 
                                        .name('Back To Appraisal In Progress')
                                        .description('Return the rejected appraisal to in-progress for revision'),
                                submitAppraisal: action().state('appraisalSubmitted') 
                                        .name('Submit Appraisal')
                                        .description('Resubmit the revised appraisal to the customer'),
                        ]),
                        supplementationAppraisal: state()
                                .name(Dictionary.get('slaChrWorkflow.supplementationAppraisal'))
                                .description('Waiting for the customer to provide additional information needed to complete the appraisal')
                                .color('state', 'purple-400')
                                .actions([
                                update            : action()
                                        .name('Update')
                                        .description('Edit change request details while appraisal supplementation is awaited'),
                                provideSupplementation: action().state('appraisalInProgress').transition(['supplementationNote'])
                                        .name('Provide Supplementation')
                                        .description('Customer has provided the requested information; resume appraisal work'),
                        ]),
                        solutionInProgress: state()
                                .name(Dictionary.get('slaChrWorkflow.solutionInProgress'))
                                .description('Implementation of the change request is actively in progress by the assigned solver')
                                .color('state', 'lime-700')
                                .actions([
                                update            : action() 
                                        .name('Update')
                                        .description('Edit change request details while implementation is in progress'),
                                toSolved: action().state('solved') 
                                        .name('To Solved')
                                        .description('Mark the implementation as complete and advance the change request to the solved state'),
                                requestCooperation: action().state('cooperation').transition(['cooperationNote'])
                                        .name('Request Cooperation')
                                        .description('Request input or data from the customer needed to complete the implementation'),
                        ]),
                        cooperation: state()
                                .name(Dictionary.get('slaChrWorkflow.cooperation'))
                                .description('Waiting for the customer to provide input or data needed to continue implementation')
                                .color('state', 'brown-700')
                                .actions([
                                update            : action()
                                        .name('Update')
                                        .description('Edit change request details while waiting for customer cooperation'),
                                provideCooperation: action().state('solutionInProgress').transition(['cooperationNote'])
                                        .name('Provide Cooperation')
                                        .description('Customer has provided the requested input; resume active implementation work')
                                .rule('taskBackToProgress', ctx-> {
                                    backToWork(ctx)
                                }),
                        ]),
                        solved: state()
                                .name(Dictionary.get('slaChrWorkflow.solved'))
                                .description('Implementation complete; ready for testing or direct service delivery')
                                .color('state', 'green-600')
                                .actions([
                                update            : action() 
                                        .name('Update')
                                        .description('Edit change request details in the solved state'),
                                toTesting: action().state('inTesting').required(['solutionNote'])
                                        .name('To Testing')
                                        .description('Hand the implemented solution off to the tester for formal verification'),
                                deliverService: action().state('serviceDelivered').required(['limit', 'solutionNote'])
                                        .name('Deliver Service')
                                        .description('Deliver the solution directly to the customer without a separate testing phase'),
                                backToSolutionInProgress: action().state('solutionInProgress') 
                                        .name('Back To Solution In Progress')
                                        .description('Return the change request to active implementation if additional changes are needed')
                                        .rule(function('reopenImplTask')
                                                .name('Reopen Implementation Task')
                                                .description('Reopens an implementation task (type: impl) linked to this CHR item to track the effort implementation work'), ctx ->
                                                reopenTask(ctx, 'impl')),
                        ]),
                        inTesting: state()
                                .name(Dictionary.get('slaChrWorkflow.inTesting'))
                                .description('Solution is being tested by the customer or a dedicated tester')
                                .color('state', 'blue-900')
                                .actions([
                                update            : action()
                                        .name('Update')
                                        .description('Edit change request details while it is under testing'),
                                acceptTest: action().state('testingAccepted')
                                        .name('Accept Test')
                                        .description('Testing passed; advance to testing accepted, ready for service delivery'),
                                doNotAcceptTest: action().state('testingNotAccepted').transition(['serviceRejectionNote'])
                                        .name('Do Not Accept Test')
                                        .description('Testing failed; the implementation must be revised'),
                        ]),
                        testingAccepted: state()
                                .name(Dictionary.get('slaChrWorkflow.testingAccepted'))
                                .description('Testing passed; the solution is ready for formal service delivery')
                                .color('state', 'green-800')
                                .actions([
                                update            : action() 
                                        .name('Update')
                                        .description('Edit change request details after testing acceptance'),
                                deliverService: action().state('serviceDelivered') .required(['limit'])
                                        .name('Deliver Service')
                                        .description('Deliver the tested solution to the customer for formal acceptance'),
                        ]),
                        serviceDelivered: state()
                                .name(Dictionary.get('slaChrWorkflow.serviceDelivered'))
                                .description('Solution delivered to the customer; awaiting formal acceptance or rejection')
                                .color('state', 'cyan-400')
                                .actions([
                                update            : action()
                                        .name('Update')
                                        .description('Edit change request details after service delivery'),
                                acceptService: action().state('serviceAccepted')
                                        .name('Accept Service')
                                        .description('Customer formally accepts the delivered solution; the change request is closed'),
                                doNotAcceptService: action().state('serviceNotAccepted').transition(['serviceRejectionNote'])
                                        .name('Do Not Accept Service')
                                        .description('Customer rejects the service delivery; the implementation task is reopened for revision')
                                        .rule(function('reopenImplTask')
                                                .name('Reopen Implementation Task')
                                                .description('Reopens the implementation task when the customer does not accept the delivered service, returning it to initial state for revision'), ctx -> reopenTask(ctx, 'impl')),
                        ]),
                        testingNotAccepted: state()
                                .name(Dictionary.get('slaChrWorkflow.testingNotAccepted'))
                                .description('Testing failed; the implementation must be revised before re-delivery')
                                .color('state', 'pink-300')
                                .actions([
                                update            : action() 
                                        .name('Update')
                                        .description('Edit change request details after testing rejection'),
                                solutionToProgress: action().state('solutionInProgress') 
                                        .name('Solution To Progress')
                                        .description('Return the change request to active implementation to address testing failures')
                                        .rule(function('reopenImplTask')
                                                .name('Reopen Implementation Task')
                                                .description('Reopens an implementation task (type: impl) linked to this CHR item to track the effort implementation work'), ctx ->
                                                reopenTask(ctx, 'impl')),
                                backToTesting: action().state('inTesting') 
                                        .name('Back To Testing')
                                        .description('Return the change request to the testing state without restarting implementation'),
                        ]),
                        serviceNotAccepted: state()
                                .name(Dictionary.get('slaChrWorkflow.serviceNotAccepted'))
                                .description('Customer rejected the delivered service; the implementation must be revised')
                                .color('state', 'pink-600')
                                .actions([
                                update            : action() 
                                        .name('Update')
                                        .description('Edit change request details after service rejection'),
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
                                .name(Dictionary.get('slaChrWorkflow.serviceAccepted'))
                                .description('Customer formally accepted the delivered service; the change request is fully closed')
                                .color('state', 'light-green-400')
                                .actions([
                                update            : action() 
                                        .name('Update')
                                        .description('Allow minor corrections to the accepted change request record'),
                                //ADD RULE: len pre rolu slaOffice
                                reopen: action().state('serviceNotAccepted')
                                        .name('Reopen')
                                        .description('Reopen the accepted change request if issues are discovered after acceptance'),
                        ]),
                        canceled          : state()
                                .name(Dictionary.get('slaChrWorkflow.canceled'))
                                .description('Change request has been canceled; it can be reopened to restore the prior workflow state')
                                .color('state', 'gray-600')
                                .actions([
                                //ADD RULE: len pre rolu slaOffice
                                // state('') bude stav, z ktoreho bol kliknuty cancelRequest
                                //treba vratit do stavu v ktorom bol zavolany cancelRequested
                                reopen: action().state('')
                                        .name('Reopen')
                                        .description('Reopen the canceled change request, restoring the workflow state to where the cancellation was requested')
                                        .rule(function('cancelProcessEnterStateRestore')
                                                .name('Restore Cancel Entry State')
                                                .description('Restores the workflow state to the saved pre-cancel entry state and clears the stored state'), ctx -> {
                                            ctx.workflow.targetState ( ctx.entity.string('cancelProcessEnterState'))
                                            ctx.entity.cancelProcessEnterState = null
                                        }) ,
                        ])
                ])


        List<String> customerStates = ['rejected',
                                       'proposalSubmitted',
                                       'proposalSupervised',
                                       'appraisalSubmitted',
                                       'appraisalSupervised',
                                       'serviceDelivered',
                                       'acceptationProtocolSent',
                                       'supplementation',
                                       'cooperation',
                                       'inTesting']
        List<String> salesStates = ['appraisalInReview', 'proposalInReview']

        List<String> transitionProps = [
                'proposalNote','salesReturnNote','proposalReturnNote','supplementationNote','appraisalNote',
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

            if ( entry.key in [ 'proposalSubmitted', 'appraisalSubmitted'])
                action.allowWrite(['acceptationNote'],[ 'sla#office', '@projectAdmin', 'sla#customer' ] )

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

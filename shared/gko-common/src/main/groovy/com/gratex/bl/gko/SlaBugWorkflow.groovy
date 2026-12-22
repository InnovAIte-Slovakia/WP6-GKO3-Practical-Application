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
class SlaBugWorkflow extends SlaRequestTaskIntegration {
    @Autowired
    UserInfoRepository userInfoRepository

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
                                .description('Returns true when the current state allows a cancellation request; excludes states already in a cancel or freeze process'), ctx -> !(ctx.workflow.state in globalActionsByState['cancelProcess']))
                        .rule(function('cancelProcessEnterStateSave')
                                .name('Save Cancel Entry State')
                                .description('Saves the current workflow state to cancelProcessEnterState so it can be restored if the cancellation is rejected'), ctx ->
                                ctx.entity.cancelProcessEnterState = ctx.workflow.state),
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
    EntityModel slaBugModel

    @Override
    Object init() {

        DslWorkflow wf = workflow()
                .name("Bug")
                .description('Manages the full SLA Bug lifecycle from initial customer submission through registration, solution development, testing, and final customer service acceptance; supports cancel and freeze sub-processes')
                .start(action()
                        .required(['lob','customerPriority', 'serviceType', 'descriptionNote'])
                        .name('Start')
                        .description('Entry point; creates the SLA bug and routes it to the initial state awaiting registration by the SLA office')
                        .state("initial"))
                .serviceModel(slaBugModel.model)
                .actions(globalActions)
                .states([
                        initial           : state()
                                .name(Dictionary.get('slaBugWorkflow.initial'))
                                .description('SLA bug created by the customer; awaiting registration and validation by the SLA office')
                                .color('state', 'yellow-700')
                                .actions([
                                update  : action().internal()
                                        .name('Update')
                                        .description('Edit bug details in the initial state before registration'),
                                register: action().state('registered')
                                        .name('Register')
                                        .description('SLA office registers the bug, assigns required fields (solver, priority, service type), and advances it to the registered state'),
                        ]),
                        registered        : state()
                                .name(Dictionary.get('slaBugWorkflow.registered'))
                                .description('Bug registered and enriched with solver, priority, and service type; ready for solution work to begin')
                                .color('state', 'amber-700')
                                .actions([
                                update            : action()
                                        .name('Update')
                                        .description('Edit registered bug details'),
                                solutionToProgress: action().state('solutionInProgress').required(['solver', 'servicePlannedDate'])
                                        .name('Solution To Progress')
                                        .description('Begin solution work on the bug, creating an implementation task for tracking the fix')
                                        .rule(function('createImplTask')
                                                .name('Create Implementation Task')
                                                .description('Creates an implementation task (type: impl) linked to this SLA bug to track the technical fix work'), ctx ->
                                                createTaskIfNotExists(ctx, 'impl')),
                                reject            : action().state('rejected').transition(['rejectionNote'])
                                        .name('Reject')
                                        .description('Reject the bug as invalid, out of scope, or a duplicate'),
                        ]),
                        cancelRequested   : state()
                                .name(Dictionary.get('slaBugWorkflow.cancelRequested'))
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
                                .name(Dictionary.get('slaBugWorkflow.freezeRequested'))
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
                                .name(Dictionary.get('slaBugWorkflow.frozen'))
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
                                .name(Dictionary.get('slaBugWorkflow.unfreezeRequested'))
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
                        rejected          : state()
                                .name(Dictionary.get('slaBugWorkflow.rejected'))
                                .description('Bug was rejected as invalid or out of scope; can be sent back to registered for re-evaluation')
                                .color('state', 'red-400')
                                .actions([
                                update          : action()
                                        .name('Update')
                                        .description('Edit bug details after rejection'),
                                backToRegistered: action().state('registered')
                                        .name('Back To Registered')
                                        .description('Return the rejected bug to the registered state for re-evaluation or correction'),
                        ]),
                        solutionInProgress: state()
                                .name(Dictionary.get('slaBugWorkflow.solutionInProgress'))
                                .description('The technical solution is being developed by the assigned solver')
                                .color('state', 'lime-700')
                                .actions([
                                update            : action().internal().model(slaBugModel.model)
                                        .name('Update')
                                        .description('Edit bug details while solution work is in progress'),
                                toSolved          : action().state('solved')
                                        .name('To Solved')
                                        .description('Mark the solution as complete and advance the bug to the solved state'),
                                requestCooperation: action().state('cooperation')
                                        .transition(['cooperationNote'])
                                        .name('Request Cooperation')
                                        .description('Request input or data from the customer needed to complete the solution'),
                        ]),
                        cooperation       : state()
                                .name(Dictionary.get('slaBugWorkflow.cooperation'))
                                .description('Waiting for the customer to provide input or data needed to continue the solution')
                                .color('state', 'brown-700')
                                .actions([
                                update            : action().internal().model(slaBugModel.model).allow(['sla#customer', 'sla#write', '@projectAdmin'])
                                        .name('Update')
                                        .description('Edit bug details while waiting for customer cooperation'),
                                provideCooperation: action().state('solutionInProgress').allow(['sla#customer', 'sla#write', '@projectAdmin'])
                                        .transition(['cooperationNote'])
                                        .name('Provide Cooperation')
                                        .description('Customer has provided the requested input; resume active solution work')
                                        .rule('taskBackToProgress', ctx-> {
                                            backToWork(ctx)
                                        }),
                        ]),
                        solved            : state()
                                .name(Dictionary.get('slaBugWorkflow.solved'))
                                .description('Solution implemented; ready for testing or direct service delivery to the customer')
                                .color('state', 'green-600')
                                .actions([
                                update                  : action().internal().model(slaBugModel.model)
                                        .name('Update')
                                        .description('Edit bug details in the solved state'),
                                toTesting               : action().state('inTesting').required(['solutionNote'])
                                        .name('To Testing')
                                        .description('Hand the solution off to the tester for formal verification'),
                                deliverService          : action().state('serviceDelivered')
                                        .name('Deliver Service')
                                        .description('Deliver the solution directly to the customer without a separate testing phase'),
                                backToSolutionInProgress: action().state('solutionInProgress')
                                        .name('Back To Solution In Progress')
                                        .description('Return the bug to active development if additional changes are needed after review')
                                        .rule(function('reopenImplTask')
                                                .name('Reopen Implementation Task')
                                                .description('Reopens an implementation task (type: impl) linked to this CHR item to track the effort implementation work'), ctx ->
                                                reopenTask(ctx, 'impl')),
                        ]),
                        inTesting         : state()
                                .name(Dictionary.get('slaBugWorkflow.inTesting'))
                                .description('Solution is being tested by the customer or a dedicated tester')
                                .color('state', 'blue-900')
                                .actions([
                                update         : action().internal().model(slaBugModel.model)
                                        .name('Update')
                                        .description('Edit bug details while it is under testing'),
                                acceptTest     : action().state('testingAccepted')
                                        .name('Accept Test')
                                        .description('Testing passed; the bug advances to the testing accepted state ready for service delivery'),
                                doNotAcceptTest: action().state('testingNotAccepted')
                                        .name('Do Not Accept Test')
                                        .description('Testing failed; the bug moves to testing not accepted for further development'),
                        ]),
                        testingAccepted   : state()
                                .name(Dictionary.get('slaBugWorkflow.testingAccepted'))
                                .description('Testing passed; the solution is ready for formal service delivery to the customer')
                                .color('state', 'green-800')
                                .actions([
                                update        : action().internal().model(slaBugModel.model)
                                        .name('Update')
                                        .description('Edit bug details after testing acceptance'),
                                deliverService: action().state('serviceDelivered').required(['limit','solutionNote'])
                                        .name('Deliver Service')
                                        .description('Deliver the tested solution to the customer for formal acceptance'),
                                //backToTesting : action().state('inTesting'),
                        ]),
                        serviceDelivered  : state()
                                .name(Dictionary.get('slaBugWorkflow.serviceDelivered'))
                                .description('Solution delivered to the customer; awaiting formal acceptance or rejection')
                                .color('state', 'cyan-400')
                                .actions([
                                update            : action().internal().model(slaBugModel.model)
                                        .name('Update')
                                        .description('Edit bug details after service delivery'),
                                acceptService     : action().state('serviceAccepted')
                                        .name('Accept Service')
                                        .description('Customer formally accepts the delivered solution; the bug is closed as service accepted'),
                                doNotAcceptService: action().state('serviceNotAccepted').transition(['serviceRejectionNote'])
                                        .name('Do Not Accept Service')
                                        .description('Customer rejects the delivered service; the solution must be revised'),
                        ]),
                        testingNotAccepted: state()
                                .name(Dictionary.get('slaBugWorkflow.testingNotAccepted'))
                                .description('Testing failed; the solution must be revised before it can be re-delivered')
                                .color('state', 'pink-300')
                                .actions([
                                update            : action().internal().model(slaBugModel.model).allow(['sla#write','@projectAdmin'])
                                        .name('Update')
                                        .description('Edit bug details after testing rejection'),
                                solutionToProgress: action().state('solutionInProgress')
                                        .name('Solution To Progress')
                                        .description('Return the bug to active development to address the testing failures')
                                        .rule(function('reopenImplTask')
                                                .name('Reopen Implementation Task')
                                                .description('Reopens an implementation task (type: impl) linked to this CHR item to track the effort implementation work'), ctx ->
                                                reopenTask(ctx, 'impl')),
                                backToTesting     : action().state('inTesting')
                                        .name('Back To Testing')
                                        .description('Return the bug to the testing state without going back to development'),
                        ]),
                        serviceNotAccepted: state()
                                .name(Dictionary.get('slaBugWorkflow.serviceNotAccepted'))
                                .description('Customer rejected the delivered service; the solution must be revised and re-delivered')
                                .color('state', 'pink-600')
                                .actions([
                                update                : action().internal().model(slaBugModel.model)
                                        .name('Update')
                                        .description('Edit bug details after service rejection'),
                                solutionToProgress    : action().state('solutionInProgress')
                                        .name('Solution To Progress')
                                        .description('Return the bug to active development to address the customer\'s rejection')
                                        .rule(function('reopenImplTask')
                                                .name('Reopen Implementation Task')
                                                .description('Reopens an implementation task (type: impl) linked to this CHR item to track the effort implementation work'), ctx ->
                                                reopenTask(ctx, 'impl')),
                                backToServiceDelivered: action().state('serviceDelivered')
                                        .name('Back To Service Delivered')
                                        .description('Return the bug to the service delivered state without restarting development'),
                        ]),
                        serviceAccepted   : state()
                                .name(Dictionary.get('slaBugWorkflow.serviceAccepted'))
                                .description('Customer formally accepted the delivered service; the bug is fully closed')
                                .color('state', 'light-green-400')
                                .actions([
                                update: action().internal().model(slaBugModel.model)
                                        .name('Update')
                                        .description('Allow minor corrections to the accepted bug record'),
                                //ADD RULE: len pre rolu slaOffice
                                reopen: action().state('serviceNotAccepted').allow(["sla#write"])
                                        .name('Reopen')
                                        .description('Reopen the accepted bug if new issues are discovered after acceptance'),
                        ]),
                        canceled          : state()
                                .name(Dictionary.get('slaBugWorkflow.canceled'))
                                .description('Bug has been canceled; it can be reopened to restore the prior workflow state if needed')
                                .color('state', 'gray-600')
                                .actions([
                                //ADD RULE: len pre rolu slaOffice
                                // state('') bude stav, z ktoreho bol kliknuty cancelRequest
                                //treba vratit do stavu v ktorom bol zavolany cancelRequested
                                reopen: action().state('')
                                        .name('Reopen')
                                        .description('Reopen the canceled bug, restoring the workflow state to where the cancellation was originally requested')
                                        .rule(function('cancelProcessEnterStateRestore')
                                                .name('Restore Cancel Entry State')
                                                .description('Restores the workflow state to the saved pre-cancel entry state and clears the stored state'), ctx -> {
                                            ctx.workflow.targetState ( ctx.entity.string('cancelProcessEnterState'))
                                            ctx.entity.cancelProcessEnterState = null
                                        }),
                        ])
                ])



        List<String> customerStates = ['rejected',
                                       'serviceDelivered',
                                       'acceptationProtocolSent',
                                       'supplementation',
                                       'cooperation',
                                       'inTesting']

        List<String> transitionProps = [
                'supplementationNote',
                'rejectionNote', 'cooperationNote', 'serviceRejectionNote',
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

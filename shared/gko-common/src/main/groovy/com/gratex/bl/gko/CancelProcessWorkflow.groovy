// Generated/modified by AI Kilo, used model litellm/google/claude-sonnet-4-6
package com.gratex.bl.gko


import com.gratex.bl.workflow.model.SubWorkflowInterface
import groovy.transform.CompileStatic
import org.springframework.beans.factory.annotation.Autowired

import static com.gratex.bl.dsl.DslFactory.*

@CompileStatic
//@Component
class CancelProcessWorkflow extends SubWorkflowInterface {
    @Autowired
    SlaItemInterface slaItemInterface

    @Override
    def init() {
        return workflow()
                .name('cancelProcess')
                .description('Sub-workflow managing the cancellation approval process; entered when a cancellation is requested from any eligible SLA item state')
                .start(action()
                        .name('Start')
                        .description('Entry point; initiated when a cancel is requested; routes to the cancel requested state')
                        .state('cancelRequested'))
                .model(slaItemInterface.model)
                .states([
                        cancelRequested: state()
                                .name(Dictionary.get('cancelProcessWorkflow.cancelRequested'))
                                .description('Cancellation has been requested and is awaiting customer or SLA office decision to accept or reject')
                                .color('state', 'orange-700')
                                .actions([
                                acceptCancel: action().state('cancelAccepted')
                                        .name('Accept Cancel')
                                        .description('Accept the cancellation request; the SLA item transitions to the cancel accepted state'),
                                rejectCancel: action().state('cancelRejected')
                                        .name('Reject Cancel')
                                        .description('Reject the cancellation request; the SLA item transitions to the cancel rejected state and resumes its prior lifecycle')
                        ]),

                        cancelAccepted: state()
                                .name(Dictionary.get('cancelProcessWorkflow.cancelAccepted'))
                                .description('Cancellation request has been accepted; the SLA item is now in a canceled state')
                                .color('state', 'green-600')
                                .actions([:]),
                        cancelRejected: state()
                                .name(Dictionary.get('cancelProcessWorkflow.cancelRejected'))
                                .description('Cancellation request has been rejected; the SLA item returns to its previous workflow state')
                                .color('state', 'red-400')
                                .actions([:])
                ])
    }
}

// Generated/modified by AI Kilo Code 7.8.1-gratex-019, used model litellm/deepseek-v4.1-flash
package com.gratex.bl.gko

import groovy.transform.CompileStatic
import org.springframework.stereotype.Component

/**
 * Maps internal SLA workflow states to the external (customer-facing) state codes.
 *
 * Legacy source: sla2/BL/upm2-script/src/install/mongo/data/sla/mt/SlaRequestState.js
 * (field externalCode). States that no longer exist in the new workflows are intentionally
 * not mapped; unknown states fall back to their internal code.
 */
@CompileStatic
@Component
class SlaExternalStateResolver {

    private static final Map<String, String> EXTERNAL_STATE = [
            initial                 : 'registered',
            registered              : 'registered',
            rejected                : 'rejected',
            solved                  : 'solutionInProgress',
            solutionInProgress      : 'solutionInProgress',
            serviceNotAccepted      : 'solutionInProgress',
            inTesting               : 'solutionInProgress',
            testingAccepted         : 'solutionInProgress',
            testingNotAccepted      : 'solutionInProgress',
            proposalInProgress      : 'proposalInProgress',
            proposalRejected        : 'proposalInProgress',
            proposalFinished        : 'proposalInProgress',
            proposalSubmitted       : 'proposalSubmitted',
            proposalAccepted        : 'proposalAccepted',
            appraisalInProgress     : 'appraisalInProgress',
            appraisalRejected       : 'appraisalInProgress',
            appraisalFinished       : 'appraisalInProgress',
            appraisalSubmitted      : 'appraisalSubmitted',
            appraisalAccepted       : 'appraisalAccepted',
            serviceDelivered        : 'serviceDelivered',
            serviceAccepted         : 'serviceAccepted',
            supplementation         : 'supplementation',
            supplementationAppraisal: 'supplementation',
            cooperation             : 'cooperation',
            frozen                  : 'frozen',
            freezeRequested         : 'freezeRequested',
            unfreezeRequested       : 'unfreezeRequested',
            freezeRejected          : 'freezeRejected',
            cancelRequested         : 'cancelRequested',
            canceled                : 'canceled',
    ].asImmutable()

    String resolve(String internalState) {
        if (internalState == null)
            return null

        return EXTERNAL_STATE.get(internalState) ?: internalState
    }
}

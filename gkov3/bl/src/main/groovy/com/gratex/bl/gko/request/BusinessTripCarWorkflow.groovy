// Generated/modified by AI Kilo Code 7.8.27, used model litellm/deepseek-v4.1-flash
package com.gratex.bl.gko.request

import com.gratex.bl.dsl.DslAction
import com.gratex.bl.dsl.DslObject
import com.gratex.bl.dsl.DslWorkflow
import groovy.transform.CompileStatic
import org.springframework.stereotype.Component

import static com.gratex.bl.dsl.DslFactory.*

/**
 * Workflow for company-car business trips (BTRC).
 *
 * Reuses the shared business trip workflow but declares the odometer readings as transition
 * properties of the realize action, so clients can ask for them when the trip is being closed.
 * The values stay optional during creation and approval.
 */
@CompileStatic
@Component
class BusinessTripCarWorkflow extends BusinessTripWorkflow {

    @Override
    def init() {
        DslWorkflow workflow = (DslWorkflow) super.init()

        // transition properties are resolved from the service model, so it has to contain the car fields
        workflow.serviceModel(businessTripCarModel.model)

        DslAction realize = workflow.states['approved'].actions['realize']
        realize.transition(['initialOdometerValue', 'finalOdometerValue'])
                .allowWrite(['initialOdometerValue', 'finalOdometerValue'],  ['@requester', 'pm#office'])

        return workflow
    }
}

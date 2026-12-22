// Generated/modified by AI Kilo Code 7.4.22-gratex-016, used model gti-litellm/deepseek-v4.1-flash
package com.gratex.bl.sla.bridge

import groovy.transform.CompileStatic
import org.slf4j.Logger
import org.slf4j.LoggerFactory
import org.springframework.stereotype.Component

/**
 * Operational alerting of the SLA bridge event delivery (monitoring, incident platform, mail). Called when the
 * delivery of an event cannot be repeated (the bridge answered 400/403) and when the last allowed attempt failed.
 * <p>
 * Replace the body of {@link #alert} when the real channel is known; the call sites already pass everything needed.
 */
@CompileStatic
@Component
class SlaBridgeAlert {

    private static final Logger LOGGER = LoggerFactory.getLogger(SlaBridgeAlert)

    void alert(String message, SlaBridgeEvent event, Integer status, Throwable cause) {
        // TODO: send the alert to the monitoring / incident platform
        LOGGER.error("[SLA-BRIDGE-ALERT] {} (eventId={}, entity={}, action={}, http={})",
                message, event?.eventId, event?.entityId, event?.action, status, cause)
    }
}

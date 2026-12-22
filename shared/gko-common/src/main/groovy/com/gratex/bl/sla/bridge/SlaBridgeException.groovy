// Generated/modified by AI Kilo Code 7.4.22-gratex-016, used model google/claude-sonnet-5-5
package com.gratex.bl.sla.bridge

import groovy.transform.CompileStatic

/**
 * Delivery of an event to sla-bridge failed. Thrown from the event handler, so the event is retried.
 */
@CompileStatic
class SlaBridgeException extends RuntimeException {

    /** Http status of the response, null when the bridge was not reached. */
    final Integer status

    SlaBridgeException(String message, Integer status = null, Throwable cause = null) {
        super(message, cause)
        this.status = status
    }
}

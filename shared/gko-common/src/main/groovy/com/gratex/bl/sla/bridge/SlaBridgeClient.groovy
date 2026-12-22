// Generated/modified by AI Kilo Code 7.4.22-gratex-016, used model google/claude-sonnet-5-5
package com.gratex.bl.sla.bridge

import groovy.transform.CompileStatic

/**
 * Client of the sla-bridge application. Delivers one change event of an SLA / task item to the bridge.
 * <p>
 * The contract is a single call: {@code POST {bridge.url}} (for example {@code https://host/sla/events}) with
 * a JSON body built by {@link SlaBridgeEventHandler}, see {@link SlaBridgeEvent}.
 * Implementations must throw on any failure (network error, non 2xx status) so the event stays queued
 * and is retried by the event service.
 */
@CompileStatic
interface SlaBridgeClient {

    /**
     * @return true when the bridge url is configured. When false {@link #send} does nothing.
     */
    boolean isConfigured()

    /**
     * Sends the event to the bridge and waits for the response.
     * @throws SlaBridgeException when the bridge could not be reached or answered with a non 2xx status
     */
    void send(SlaBridgeEvent event) throws SlaBridgeException

}

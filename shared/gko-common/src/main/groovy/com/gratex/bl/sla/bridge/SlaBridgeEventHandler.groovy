// Modified by AI Kilo Code 7.4.22-gratex-016, used model gti-litellm/deepseek-v4.1-flash: resilience - 400/403 blocked+alert, other failures retried sla.bridge.retry.max x sla.bridge.retry.delay with alert on the last attempt
// Generated/modified by AI Kilo Code 7.4.22-gratex-016, used model google/claude-sonnet-5-5
package com.gratex.bl.sla.bridge

import com.gratex.bl.interfaces.EntityContext
import com.gratex.bl.interfaces.events.RepositoryEventHandler
import com.gratex.bl.object.MapExt
import groovy.transform.CompileStatic
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.beans.factory.annotation.Value
import org.springframework.stereotype.Component

import java.time.Duration

/**
 * Handles the {@code slaBridgeEventHandler} events created by {@code TaskItemInterface.createSlaBridgeEvent}
 * and delivers them to the sla-bridge application through {@link SlaBridgeClient}.
 * <p>
 * Failure of the delivery throws {@link SlaBridgeException}, the event stays queued and is retried. The retry
 * policy follows the bridge's answer: 400/403 are permanent (no retry), any other status and a transport failure is
 * retried {@code sla.bridge.retry.max} times with {@code sla.bridge.retry.delay} seconds between the attempts.
 * {@link SlaBridgeAlert} is called for a permanent error and when the last attempt failed. Events of one entity are
 * delivered in order ({@link #isOrdered()}).
 */
@CompileStatic
@Component
class SlaBridgeEventHandler implements RepositoryEventHandler  {

    @Autowired
    SlaBridgeClient slaBridgeClient

    @Autowired
    SlaBridgeAlert slaBridgeAlert

    /** total number of delivery attempts of one event (1 attempt + retries) */
    @Value('${sla.bridge.retry.max:10}')
    int retryMax

    /** pause between two attempts in seconds; the retry time grows linearly with the attempt number (see reportEventError) */
    @Value('${sla.bridge.retry.delay:300}')
    long retryDelaySeconds

    @Override
    void eval(MapExt event, EntityContext ctx) {
        Map params = (Map) event.get('parameters')
        MapExt entity = ctx.entityMap

        // the retry policy of the event service is configured by these two fields of the event, override whatever the
        // event was created with (old events carry maxRetryCount=5)
        int retryCount = event.int32('retryCount') ?: 0
        event.maxRetryCount = retryMax
        event.nextRetryDelay = Duration.ofSeconds(retryDelaySeconds)

        SlaBridgeEvent payload = new SlaBridgeEvent(
                eventId: event.get('eventId')?.toString(),
                classType: params?.get('classType'),
                entityId: ctx.repository.entityId(entity)?.toString(),
                diff: (Map) params?.get('diff'),
                action: params?.get('action'),
                created: (Boolean) params?.get('created'),
                user: params?.get('user'),
                entity: (Map) params?.get('entity'),
                before: (Map) params?.get('before'),
                project: (Map) params?.get('project')
        )

        try {
            slaBridgeClient.send(payload)
        } catch (SlaBridgeException e) {
            Integer status = e.status
            if (SlaBridgeRetryPolicy.shouldStop(status, retryCount, retryMax)) {
                String alertMessage = SlaBridgeRetryPolicy.alertMessage(status, retryCount, retryMax)
                slaBridgeAlert.alert(alertMessage, payload, status, e)
                // the next attempt would fail the same way - stop the retry of this event
                ctx.repository.reportEventError(event,e,ctx.transactionContext)
                event.blocked = true
            }
            throw e
        }
    }

    @Override
    boolean isAsync() {
        return true
    }

}

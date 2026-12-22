// Generated/modified by AI Kilo Code 7.8.40, used model litellm/deepseek-v4.1-flash
package com.gratex.bl.gko.notification

import com.gratex.bl.object.MapExt
import groovy.transform.CompileStatic

import java.time.Instant

/**
 * Builds the debug-table copy of an outbox record: exactly what would have been sent by e-mail,
 * plus the target {@code users} before e-mail resolution.
 *
 * <p>The {@code code} of the debug row is left to the model's init rule; the caller only supplies
 * the mirrored outbox record and the configured sender. The record is built even when
 * {@code recipients} is empty, so a notification aimed at a user without an e-mail address still
 * lands in the debug table.</p>
 *
 * <p>Generated/modified by AI Kilo Code 7.8.40, used model litellm/deepseek-v4.1-flash</p>
 */
@CompileStatic
final class NotificationDebugRecord {

    private NotificationDebugRecord() {
    }

    /**
     * @param outbox the outbox record to mirror
     * @param mailFrom the sender that would have been used for the e-mail
     * @return a map ready for {@code notificationDebugService.create(...)}
     */
    static Map<String, Object> build(MapExt outbox, String mailFrom) {
        Map<String, Object> debug = new LinkedHashMap<>()
        debug.outboxCode = NotificationSupport.stringValue(outbox.get('code'))
        debug.created = Instant.now().toString()
        debug.mailFrom = mailFrom
        debug.users = NotificationSupport.stringList(outbox.get('users'))
        debug.recipients = NotificationSupport.stringList(outbox.get('recipients'))
        debug.subject = NotificationSupport.stringValue(outbox.get('subject'))
        debug.text = NotificationSupport.stringValue(outbox.get('text'))
        debug.profile = NotificationSupport.stringValue(outbox.get('profile'))
        debug.entityId = NotificationSupport.stringValue(outbox.get('entityId'))
        debug.workflowId = NotificationSupport.stringValue(outbox.get('workflowId'))
        debug.action = NotificationSupport.stringValue(outbox.get('action'))
        debug.sourceState = NotificationSupport.stringValue(outbox.get('sourceState'))
        debug.targetState = NotificationSupport.stringValue(outbox.get('targetState'))
        debug.outcome = NotificationSupport.stringValue(outbox.get('outcome'))
        debug.grouping = NotificationSupport.stringValue(outbox.get('grouping'))
        debug.transactionId = NotificationSupport.stringValue(outbox.get('transactionId'))
        debug.payload = outbox.get('payload')
        return debug
    }
}

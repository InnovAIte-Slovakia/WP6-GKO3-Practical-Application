// Generated/modified by AI Kilo Code 7.8.40, used model litellm/deepseek-v4.1-flash
package com.gratex.bl.ai.notifications

import com.gratex.bl.gko.notification.NotificationDebugRecord
import com.gratex.bl.object.MapExt
import org.junit.jupiter.api.Test

import static org.junit.jupiter.api.Assertions.assertEquals
import static org.junit.jupiter.api.Assertions.assertNull

/**
 * The debug row must mirror exactly what would have been sent by e-mail, plus the target users
 * before e-mail resolution. A record aimed at users without an address still gets a debug row with
 * the user identifiers and an empty recipient list.
 */
class NotificationDebugRecordTest {

    private static MapExt outbox(Map<String, Object> values) {
        MapExt map = new MapExt(null)
        values.each { String key, Object value -> map.put(key, value) }
        return map
    }

    @Test
    void copiesTheRenderedEmailAndTheTargetUsers() {
        Map payload = [transitions: [[action: 'startWork']]] as Map<String, Object>

        Map<String, Object> debug = NotificationDebugRecord.build(outbox([
                code         : 'NOB-1',
                users        : ['jano', 'adam@example.com'],
                recipients   : ['adam@example.com'],
                subject      : '[SUCCESS] startWork initial -> inProgress',
                text         : 'Document TSK-1 workflow taskWorkflow: startWork',
                profile      : 'NPR-TSK-1',
                entityId     : 'TSK-1',
                workflowId   : 'taskWorkflow',
                action       : 'startWork',
                sourceState  : 'initial',
                targetState  : 'inProgress',
                outcome      : 'SUCCESS',
                grouping     : 'PER_TRANSACTION',
                transactionId: 'TXN-1',
                payload      : payload,
        ]), 'noreply@example.com')

        assertEquals('NOB-1', debug.outboxCode)
        assertEquals(['jano', 'adam@example.com'], debug.users)
        assertEquals(['adam@example.com'], debug.recipients)
        assertEquals('[SUCCESS] startWork initial -> inProgress', debug.subject)
        assertEquals('Document TSK-1 workflow taskWorkflow: startWork', debug.text)
        assertEquals('NPR-TSK-1', debug.profile)
        assertEquals('TSK-1', debug.entityId)
        assertEquals('taskWorkflow', debug.workflowId)
        assertEquals('startWork', debug.action)
        assertEquals('initial', debug.sourceState)
        assertEquals('inProgress', debug.targetState)
        assertEquals('SUCCESS', debug.outcome)
        assertEquals('PER_TRANSACTION', debug.grouping)
        assertEquals('TXN-1', debug.transactionId)
        assertEquals('noreply@example.com', debug.mailFrom)
        assertEquals(payload, debug.payload)
        assertEquals(true, debug.created != null && !((String) debug.created).isEmpty())
    }

    @Test
    void storesTheRecordEvenWhenNoRecipientHasAnEmail() {
        Map<String, Object> debug = NotificationDebugRecord.build(outbox([
                code      : 'NOB-2',
                users     : ['no-such-user'],
                recipients: [],
                subject   : 'subject',
                text      : 'text',
        ]), null)

        assertEquals(['no-such-user'], debug.users)
        assertEquals([], debug.recipients)
        assertEquals('subject', debug.subject)
        assertEquals('text', debug.text)
        assertNull(debug.mailFrom)
    }

    @Test
    void missingFieldsBecomeEmptyOrNullInsteadOfFailing() {
        Map<String, Object> debug = NotificationDebugRecord.build(outbox([code: 'NOB-3']), null)

        assertEquals([], debug.users)
        assertEquals([], debug.recipients)
        assertNull(debug.subject)
        assertNull(debug.text)
        assertNull(debug.profile)
        assertNull(debug.entityId)
    }
}

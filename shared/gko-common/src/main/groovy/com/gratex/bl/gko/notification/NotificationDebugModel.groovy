// Generated/modified by AI Kilo Code 7.8.40, used model litellm/deepseek-v4.1-flash
package com.gratex.bl.gko.notification

import com.gratex.bl.model.EntityModel
import groovy.transform.CompileStatic
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.stereotype.Component

import static com.gratex.bl.dsl.DslFactory.array
import static com.gratex.bl.dsl.DslFactory.from
import static com.gratex.bl.dsl.DslFactory.object
import static com.gratex.bl.dsl.DslFactory.string

/**
 * Debug sink of the notification subsystem. When the global delivery mode is DEBUG, the dispatcher
 * writes one row here instead of sending an e-mail; the row holds exactly what would have been sent
 * (subject, text, recipients, sender) plus the target users, so a tester can verify notifications
 * without owning any mailbox.
 *
 * <p>The {@code users} field keeps the recipient identifiers before e-mail resolution (user codes,
 * logins or e-mail addresses), so a record is stored even when no recipient has an e-mail address
 * and {@code recipients} stays empty.</p>
 *
 * <p>Generated/modified by AI Kilo Code 7.8.40, used model litellm/deepseek-v4.1-flash</p>
 */
@CompileStatic
@Component
class NotificationDebugModel extends EntityModel {

    @Autowired
    EntityModel coreEntity

    @Override
    def init() {
        from(coreEntity.model, object([
                outboxCode   : string().required().createIndex()
                        .name('Outbox code')
                        .description('Code of the outbox record this debug entry mirrors.'),
                created      : string()
                        .name('Created')
                        .description('Creation timestamp in ISO-8601 form.'),
                mailFrom     : string()
                        .name('Mail from')
                        .description('Sender that would have been used for the e-mail.'),
                users        : array(string())
                        .name('Users')
                        .description('Recipient identifiers (user codes, logins or e-mail addresses) before e-mail resolution.'),
                recipients   : array(string())
                        .name('Recipients')
                        .description('Resolved e-mail recipients; empty when no user has an address.'),
                subject      : string().maxLength(1000)
                        .name('Subject')
                        .description('Rendered e-mail subject.'),
                text         : string().maxLength(20000)
                        .name('Text')
                        .description('Rendered e-mail body.'),
                profile      : string()
                        .name('Profile')
                        .description('Notification profile that matched the transitions.'),
                entityId     : string()
                        .name('Entity id')
                        .description('Root document entity id.'),
                workflowId   : string()
                        .name('Workflow id')
                        .description('Workflow whose transition produced the record.'),
                action       : string()
                        .name('Action')
                        .description('First action of the grouped transitions.'),
                sourceState  : string()
                        .name('Source state')
                        .description('First source state of the grouped transitions.'),
                targetState  : string()
                        .name('Target state')
                        .description('Last target state of the grouped transitions.'),
                outcome      : string()
                        .name('Outcome')
                        .description('Overall outcome of the grouped transitions.'),
                grouping     : string()
                        .name('Grouping')
                        .description('Grouping strategy used to build the record.'),
                transactionId: string()
                        .name('Transaction id')
                        .description('Transaction in which the transitions were applied.'),
                payload      : object().additionalProperties()
                        .name('Payload')
                        .description('Sanitized snapshot of the grouped transitions and collected fields.'),
        ]).name('Notification Debug')
                .description('Debug sink of the notification subsystem: exactly what would have been sent by e-mail, without sending it.')
        ).json(false)
                .initRule('generateId', ctx -> {
                    Map map = (Map) ctx.entity
                    if (!map.code)
                        map.code = 'NDB-' + UUID.randomUUID().toString().replace('-', '').substring(0, 20)
                })
    }
}

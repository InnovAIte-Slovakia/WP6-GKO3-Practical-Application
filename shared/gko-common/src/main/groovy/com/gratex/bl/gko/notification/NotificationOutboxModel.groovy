// Generated/modified by AI Kilo Code 7.8.32, used model litellm/deepseek-v4.1-flash
package com.gratex.bl.gko.notification

import com.gratex.bl.model.EntityModel
import groovy.transform.CompileStatic
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.stereotype.Component

import static com.gratex.bl.dsl.DslFactory.*

/**
 * Persistent notification outbox. The collector writes PENDING records when an execution scope
 * closes; the asynchronous dispatcher sends them by e-mail and updates their status.
 *
 * <p>Generated/modified by AI Kilo Code 7.8.32, used model
 * litellm/deepseek-v4.1-flash</p>
 */
@CompileStatic
@Component
class NotificationOutboxModel extends EntityModel {

    @Autowired
    EntityModel coreEntity


    @Override
    def init() {
        from(coreEntity.model, object([
                status        : string().required().defaultValue('PENDING')
                        .enumValues(['PENDING', 'SENT', 'FAILED', 'SKIPPED', 'DEBUG'])
                        .createIndex()
                        .name('Status')
                        .description('Delivery status of the notification.'),
                transactionId : string().createIndex()
                        .name('Transaction id')
                        .description('Transaction in which the transitions were applied.'),
                entityId      : string().createIndex()
                        .name('Entity id')
                        .description('Root document entity id.'),
                workflowId    : string()
                        .name('Workflow id')
                        .description('Workflow whose transition produced the record.'),
                profile       : string().createIndex()
                        .name('Profile')
                        .description('Notification profile that matched the transitions.'),
                grouping      : string()
                        .name('Grouping')
                        .description('Grouping strategy used to build the record.'),
                outcome       : string().createIndex()
                        .enumValues(['SUCCESS', 'FAILURE'])
                        .name('Outcome')
                        .description('Overall outcome of the grouped transitions.'),
                action        : string()
                        .name('Action')
                        .description('First action of the grouped transitions.'),
                sourceState   : string()
                        .name('Source state')
                        .description('First source state of the grouped transitions.'),
                targetState   : string()
                        .name('Target state')
                        .description('Last target state of the grouped transitions.'),
                errorCode     : string()
                        .name('Error code')
                        .description('Error code of the first failure.'),
                errorMessage  : string().maxLength(4000)
                        .name('Error message')
                        .description('Error message of the first failure.'),
                attemptCount  : int32().defaultValue(0)
                        .name('Attempt count')
                        .description('Number of grouped transitions.'),
                recipients    : array(string())
                        .name('Recipients')
                        .description('Resolved e-mail recipients.'),
                users         : array(string())
                        .name('Users')
                        .description('Recipient identifiers (user codes, logins or e-mail addresses) before e-mail resolution.'),
                subject       : string().maxLength(1000)
                        .name('Subject')
                        .description('Rendered e-mail subject.'),
                text          : string().maxLength(20000)
                        .name('Text')
                        .description('Rendered e-mail body.'),
                payload       : object().additionalProperties()
                        .name('Payload')
                        .description('Sanitized snapshot of the grouped transitions and collected fields.'),
                created       : string()
                        .name('Created')
                        .description('Creation timestamp in ISO-8601 form.'),
                sent          : string()
                        .name('Sent')
                        .description('Delivery timestamp in ISO-8601 form.'),
                deliveryError : string().maxLength(4000)
                        .name('Delivery error')
                        .description('Last delivery error, if any.'),
        ]).name('Notification Outbox')
                .description('Outbox of document notifications produced by workflow transitions')
        ).json(false)
                .initRule('generateId', ctx -> {
                    Map map = (Map) ctx.entity
                    if (!map.code) {
                        map.code = 'NOB-' + UUID.randomUUID().toString().replace('-', '').substring(0, 20)
                    }
                })
    }
}

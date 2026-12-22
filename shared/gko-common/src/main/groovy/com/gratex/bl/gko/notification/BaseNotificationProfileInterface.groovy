// Generated/modified by AI Kilo Code 7.8.40, used model litellm/google/claude-sonnet-5-5
package com.gratex.bl.gko.notification

import com.gratex.bl.model.EnumEntity
import com.gratex.bl.model.EntityModel
import groovy.transform.CompileStatic
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.stereotype.Component

import static com.gratex.bl.dsl.DslFactory.*

/**
 * Common fields of every notification profile. It is a building block, not a collection: the typed
 * profile models (task, project, issue, ...) compose it with {@code from(...)} and each is stored
 * in its own collection.
 *
 * <p>A profile has three triggers: {@code states}, {@code transitions} and {@code fields}. The
 * profile reacts when at least one of them matches. A profile with no trigger reacts to nothing;
 * an empty list is never a wildcard.</p>
 *
 * <p>The class type is deliberately not a field: it is fixed by the typed model that composes this
 * interface (see {@link NotificationProfileType#getClassTypes()}).</p>
 *
 * <p>Generated/modified by AI Kilo Code 7.8.40, used model litellm/google/claude-sonnet-5-5</p>
 */
@CompileStatic
@Component
class BaseNotificationProfileInterface extends EntityModel {

    @Autowired
    EnumEntity enumEntity

    @Override
    def init() {
        from(enumEntity.model, object([
                disabled         : bool().defaultValue(false)
                        .name('Disabled')
                        .description('Switches the profile off: it never matches and never notifies'),
                states           : array(string())
                        .name('States')
                        .description('Reacts when a document enters one of these states. Empty: this trigger is not used.'),
                transitions      : array(string())
                        .name('Transitions')
                        .description('Reacts when one of these workflow transitions is applied. Empty: this trigger is not used.'),
                fields           : array(string())
                        .name('Fields')
                        .description('Reacts when one of these fields changes. Empty: this trigger is not used.'),
                recipients       : array(string())
                        .name('Recipients')
                        .description('Static recipients: user codes, logins or e-mail addresses. The profile function of the document type may add, remove or replace them.'),
                notifyOnSuccess  : bool().defaultValue(true)
                        .name('Notify on success')
                        .description('Notify about successfully applied transitions.'),
                notifyOnFailure  : bool().defaultValue(false)
                        .name('Notify on failure')
                        .description('Notify about rejected or rolled back transitions.'),
                excludeAuthor    : bool().defaultValue(true)
                        .name('Exclude author')
                        .description('Do not notify the user who made the change about their own change.'),
        ]).name('Notification Profile')
                .description('Common settings of a notification profile'))
                .json(false)
    }
}

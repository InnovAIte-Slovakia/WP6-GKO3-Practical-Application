// Generated/modified by AI Kilo Code 7.8.32, used model litellm/deepseek-v4.1-flash
package com.gratex.bl.gko.notification

import com.gratex.bl.interfaces.EntityContext
import com.gratex.bl.interfaces.notification.DocumentNotificationCollector
import com.gratex.bl.interfaces.workflow.WorkflowInstance
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty
import org.springframework.stereotype.Component

/**
 * No-op collector used when notification collection is explicitly disabled. It exists so that
 * shared models can always autowire the collector, even in environments without a functional
 * implementation.
 *
 * <p>Generated/modified by AI Kilo Code 7.8.32, used model
 * litellm/deepseek-v4.1-flash</p>
 */
@Component
@ConditionalOnProperty(name = 'notification.collector.mode', havingValue = 'none')
class NoOpDocumentNotificationCollector implements DocumentNotificationCollector {

    @Override
    boolean isActive() {
        return false
    }

    @Override
    void onTransitionApplied(WorkflowInstance workflow, EntityContext context) {
    }

    @Override
    void onTransitionRejected(WorkflowInstance workflow, EntityContext context, Throwable error) {
    }

    @Override
    void onTransitionRejected(EntityContext context, String workflowId, String action, Throwable error) {
    }

    @Override
    void addField(String name, Object value) {
    }

    @Override
    void addChangedField(String name, Object value) {
    }

    @Override
    void addRecipient(String recipient) {
    }

    @Override
    void addTag(String tag) {
    }

    @Override
    void addNote(String note) {
    }

    @Override
    void put(String key, Object value) {
    }

    @Override
    Object get(String key) {
        return null
    }

    @Override
    void suppress() {
    }

    @Override
    boolean isSuppressed() {
        return false
    }

    @Override
    Map<String, Object> snapshot() {
        return Collections.emptyMap()
    }

    @Override
    void flush() {
    }
}

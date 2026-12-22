// Generated/modified by AI Kilo Code 7.8.32, used model litellm/deepseek-v4.1-flash
package com.gratex.bl.gko.notification

import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty
import org.springframework.stereotype.Component

/**
 * Default, functional collector available to both GKO and SLA applications. It becomes an
 * effective no-op when no notification profiles are configured.
 *
 * <p>Generated/modified by AI Kilo Code 7.8.32, used model
 * litellm/deepseek-v4.1-flash</p>
 */
@Component
@ConditionalOnProperty(name = 'notification.collector.mode', havingValue = 'default', matchIfMissing = true)
class DefaultDocumentNotificationCollector extends AbstractDocumentNotificationCollector {
}

// Generated/modified by AI Kilo Code 7.8.32, used model litellm/deepseek-v4.1-flash
package com.gratex.bl.gko.notification

import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty
import org.springframework.context.annotation.Primary
import org.springframework.stereotype.Component

/**
 * GKO-specific primary collector. Behaviour is inherited from the shared implementation; the
 * primary marker makes it win over the default fallback bean in the GKO application while the
 * SLA application keeps using the shared fallback.
 *
 * <p>Generated/modified by AI Kilo Code 7.8.32, used model
 * litellm/deepseek-v4.1-flash</p>
 */
@Component
@Primary
@ConditionalOnProperty(name = 'notification.collector.mode', havingValue = 'default', matchIfMissing = true)
class GkoDocumentNotificationCollector extends AbstractDocumentNotificationCollector {
}

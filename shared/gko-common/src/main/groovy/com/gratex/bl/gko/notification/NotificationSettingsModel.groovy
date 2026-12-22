// Generated/modified by AI Kilo Code 7.8.40, used model litellm/deepseek-v4.1-flash
package com.gratex.bl.gko.notification

import com.gratex.bl.model.EntityModel
import groovy.transform.CompileStatic
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.stereotype.Component

import static com.gratex.bl.dsl.DslFactory.from
import static com.gratex.bl.dsl.DslFactory.object
import static com.gratex.bl.dsl.DslFactory.string

/**
 * Global settings of the notification subsystem. A single row identified by the fixed code
 * {@value #SETTINGS_CODE} controls where notifications are delivered.
 *
 * <p>{@code deliveryMode=EMAIL} (default) sends the outbox records by e-mail as before.
 * {@code deliveryMode=DEBUG} does not send anything: the dispatcher stores exactly what would have
 * been sent into the notification debug table instead. The mode is read by the dispatcher on every
 * dispatch batch, so a change made through the REST controller or directly in the database takes
 * effect without an application restart.</p>
 *
 * <p>Generated/modified by AI Kilo Code 7.8.40, used model litellm/deepseek-v4.1-flash</p>
 */
@CompileStatic
@Component
class NotificationSettingsModel extends EntityModel {

    /** Fixed entity id of the single settings row. */
    static final String SETTINGS_CODE = 'notification-settings'

    /** Send notifications by e-mail (default). */
    static final String DELIVERY_MODE_EMAIL = 'EMAIL'

    /** Do not send e-mail; store the notification in the debug table instead. */
    static final String DELIVERY_MODE_DEBUG = 'DEBUG'

    @Autowired
    EntityModel coreEntity

    @Override
    def init() {
        from(coreEntity.model, object([
                deliveryMode: string().required().defaultValue(DELIVERY_MODE_EMAIL)
                        .enumValues([DELIVERY_MODE_EMAIL, DELIVERY_MODE_DEBUG])
                        .name('Delivery mode')
                        .description('Where the notifications are delivered. EMAIL sends them by e-mail; ' +
                                'DEBUG stores them in the notification debug table instead of sending.')
        ]).name('Notification Settings')
                .description('Global settings of the notification subsystem, a single row identified by the code notification-settings.')
        ).json(false)
                .initRule('fixedCode', ctx -> {
                    Map map = (Map) ctx.entity
                    if (!map.get('code'))
                        map.put('code', SETTINGS_CODE)
                })
    }
}

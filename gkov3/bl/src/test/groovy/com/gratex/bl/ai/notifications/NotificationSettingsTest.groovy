// Generated/modified by AI Kilo Code 7.8.40, used model litellm/deepseek-v4.1-flash
package com.gratex.bl.ai.notifications

import com.gratex.bl.gko.notification.NotificationSettingsModel
import org.junit.jupiter.api.Test

import static org.junit.jupiter.api.Assertions.assertEquals
import static org.junit.jupiter.api.Assertions.assertNotEquals

/**
 * The global notification settings are a single row with a fixed code and one delivery mode field.
 */
class NotificationSettingsTest {

    @Test
    void theSingleRowHasAFixedCode() {
        assertEquals('notification-settings', NotificationSettingsModel.SETTINGS_CODE)
    }

    @Test
    void deliveryModeHasTheTwoExpectedValuesAndDistinct() {
        assertEquals('EMAIL', NotificationSettingsModel.DELIVERY_MODE_EMAIL)
        assertEquals('DEBUG', NotificationSettingsModel.DELIVERY_MODE_DEBUG)
        assertNotEquals(NotificationSettingsModel.DELIVERY_MODE_EMAIL, NotificationSettingsModel.DELIVERY_MODE_DEBUG)
    }
}

// Generated/modified by AI Kilo Code 7.8.40, used model litellm/deepseek-v4.1-flash
package com.gratex.bl.ai.notifications

import com.gratex.bl.gko.notification.NotificationOutboxDispatcher
import com.gratex.bl.gko.notification.NotificationSettingsModel
import com.gratex.bl.interfaces.persistence.EntityFinder
import com.gratex.bl.interfaces.persistence.EntityRepository
import com.gratex.bl.interfaces.service.EntityService
import com.gratex.bl.object.MapExt
import org.bson.conversions.Bson
import org.junit.jupiter.api.Test

import java.lang.reflect.InvocationHandler
import java.lang.reflect.Method
import java.lang.reflect.Proxy

import static org.junit.jupiter.api.Assertions.assertEquals

/**
 * Delivery sink selection of the dispatcher: in DEBUG mode the record is stored in the debug table
 * and never sent by e-mail; in EMAIL mode the record is sent and never stored in the debug table.
 * The settings reader is also covered here with a stand-in repository.
 */
class NotificationOutboxDispatcherTest {

    // ---- test double that observes the branch decisions ------------------------

    private static class BranchDispatcher extends NotificationOutboxDispatcher {
        int debugStored = 0
        int emailDispatched = 0
        List<String> statusLog = []

        @Override
        protected void storeDebugRecord(MapExt record) {
            debugStored++
        }

        @Override
        protected void dispatchEmailRecord(EntityService service, MapExt record) {
            emailDispatched++
        }

        @Override
        protected void updateStatus(EntityService service, Object id, String status, String error) {
            statusLog.add(String.valueOf(id) + '=' + status)
        }
    }

    private static class SettingsDispatcher extends NotificationOutboxDispatcher {
        EntityRepository repository

        @Override
        protected EntityRepository settingsRepository() {
            return repository
        }

        String readMode() {
            return deliveryMode()
        }
    }

    private static MapExt outbox(String code) {
        MapExt map = new MapExt(null)
        map.put('code', code)
        return map
    }

    private static MapExt settingsRow(String deliveryMode) {
        MapExt map = new MapExt(null)
        if (deliveryMode != null)
            map.put('deliveryMode', deliveryMode)
        return map
    }

    private static EntityRepository settingsRepository(MapExt row) {
        EntityFinder finder = (EntityFinder) Proxy.newProxyInstance(
                NotificationOutboxDispatcherTest.classLoader, [EntityFinder] as Class[],
                { Object proxy, Method method, Object[] args ->
                    switch (method.name) {
                        case 'securityFilter':
                        case 'cache':
                            return proxy
                        case 'first':
                            return row
                        case 'toArray':
                            return row == null ? [] : [row]
                        default:
                            throw new UnsupportedOperationException('finder.' + method.name)
                    }
                } as InvocationHandler)
        return (EntityRepository) Proxy.newProxyInstance(
                NotificationOutboxDispatcherTest.classLoader, [EntityRepository] as Class[],
                { Object proxy, Method method, Object[] args ->
                    if (method.name == 'find' && args != null && args.length >= 1 && args[0] instanceof Bson)
                        return finder
                    throw new UnsupportedOperationException('repository.' + method.name)
                } as InvocationHandler)
    }

    // ---- delivery mode reading ---------------------------------------------------

    @Test
    void deliveryModeReadsTheSettingsRow() {
        SettingsDispatcher dispatcher = new SettingsDispatcher()
        dispatcher.repository = settingsRepository(settingsRow('DEBUG'))
        assertEquals(NotificationSettingsModel.DELIVERY_MODE_DEBUG, dispatcher.readMode())

        dispatcher.repository = settingsRepository(settingsRow('EMAIL'))
        assertEquals(NotificationSettingsModel.DELIVERY_MODE_EMAIL, dispatcher.readMode())
    }

    @Test
    void deliveryModeDefaultsToEmailWhenTheRowOrTheRepositoryIsMissing() {
        SettingsDispatcher dispatcher = new SettingsDispatcher()
        dispatcher.repository = settingsRepository(null)
        assertEquals(NotificationSettingsModel.DELIVERY_MODE_EMAIL, dispatcher.readMode())

        dispatcher.repository = null
        assertEquals(NotificationSettingsModel.DELIVERY_MODE_EMAIL, dispatcher.readMode())
    }

    // ---- the branch --------------------------------------------------------------

    @Test
    void debugModeStoresTheRecordAndDoesNotSendEmail() {
        BranchDispatcher dispatcher = new BranchDispatcher()
        MapExt record = outbox('NOB-1')

        dispatcher.dispatchRecord(null, record, NotificationSettingsModel.DELIVERY_MODE_DEBUG)

        assertEquals(1, dispatcher.debugStored, 'the record must be stored in the debug table')
        assertEquals(0, dispatcher.emailDispatched, 'no e-mail may be sent in debug mode')
        assertEquals(['NOB-1=DEBUG'], dispatcher.statusLog)
    }

    @Test
    void emailModeSendsTheRecordAndDoesNotStoreDebug() {
        BranchDispatcher dispatcher = new BranchDispatcher()
        MapExt record = outbox('NOB-2')

        dispatcher.dispatchRecord(null, record, NotificationSettingsModel.DELIVERY_MODE_EMAIL)

        assertEquals(0, dispatcher.debugStored, 'no debug record in e-mail mode')
        assertEquals(1, dispatcher.emailDispatched, 'the record must be sent by e-mail')
        assertEquals([], dispatcher.statusLog)
    }
}

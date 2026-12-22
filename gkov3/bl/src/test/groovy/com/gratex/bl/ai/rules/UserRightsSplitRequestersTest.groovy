// Generated/modified by AI Kilo Code 7.8.27, used model litellm/deepseek-v4.1-flash
package com.gratex.bl.ai.rules

import com.gratex.bl.gko.request.PurchaseModel
import com.gratex.bl.gko.request.UserRightsModel
import com.gratex.bl.interfaces.RuleContext
import com.gratex.bl.interfaces.service.EntityService
import com.gratex.bl.object.MapExt
import groovy.transform.CompileStatic
import org.junit.jupiter.api.Test

import java.lang.reflect.InvocationHandler
import java.lang.reflect.Method
import java.lang.reflect.Proxy

import static org.junit.jupiter.api.Assertions.assertEquals
import static org.junit.jupiter.api.Assertions.assertFalse
import static org.junit.jupiter.api.Assertions.assertNull
import static org.junit.jupiter.api.Assertions.assertTrue

/**
 * Unit tests for the split of a user rights request across multiple requesters.
 *
 * When requesters is filled, one user rights request must exist for every requester;
 * the original request is assigned to one of them and copies are created for the rest.
 * When requesters is empty, the original request stays assigned to the requester.
 */
@CompileStatic
class UserRightsSplitRequestersTest {

    @Test
    void createsOneRequestPerRequesterAndReassignsOriginal() {
        MapExt value = map([
                code          : 'UR-1',
                requesters    : ['u1', 'u2', 'u2'],
                requester     : null,
                storeType     : 'ST',
                store         : 'S',
                rightsType    : 'RT',
                validTo       : '2026-12-31',
                solver        : 'solver',
                administrators: ['admin'],
        ])
        List<Map> created = []

        split(value, true, created)

        assertEquals('u1', value.get('requester'))
        assertEquals('UR-1', value.get('userRightGroup'),
                'Original user rights must carry its own code as the split group')
        assertNull(value.get('requesters'))
        assertEquals(1, created.size())
        assertEquals('u2', created.first().get('requester'))
        assertEquals('UR-1', created.first().get('userRightGroup'))
        assertEquals('ST', created.first().get('storeType'))
        assertEquals('S', created.first().get('store'))
        assertEquals('RT', created.first().get('rightsType'))
        assertEquals('2026-12-31', created.first().get('validTo'))
        assertEquals('solver', created.first().get('solver'))
        assertEquals(['admin'], created.first().get('administrators'))
    }

    @Test
    void keepsOriginalRequesterWhenPresentInRequesters() {
        MapExt value = map([requesters: ['u1', 'u2'], requester: 'u2'])
        List<Map> created = []

        split(value, true, created)

        assertEquals('u2', value.get('requester'))
        assertNull(value.get('requesters'))
        assertEquals(1, created.size())
        assertEquals('u1', created.first().get('requester'))
    }

    @Test
    void createsNothingWhenRequestersIsEmpty() {
        MapExt value = map([requesters: [], requester: 'u1'])
        List<Map> created = []

        split(value, true, created)

        assertEquals('u1', value.get('requester'))
        assertNull(value.get('requesters'))
        assertTrue(created.isEmpty(), 'No split request must be created when requesters is empty')
    }

    @Test
    void doesNotSplitOnUpdate() {
        MapExt value = map([requesters: ['u1', 'u2'], requester: 'creator'])
        List<Map> created = []

        split(value, false, created)

        assertEquals('creator', value.get('requester'))
        assertEquals(['u1', 'u2'], value.get('requesters'))
        assertTrue(created.isEmpty(), 'Splitting must run only on create')
    }

    @Test
    void splitBehaviourMatchesPurchase() {
        List<Map> purchaseCreated = []
        MapExt purchaseValue = map([
                code        : 'PUR-1',
                requesters  : ['u2', 'u1', 'u2'],
                requester   : 'u1',
                name        : 'Purchase',
                dueDate     : '2026-12-31',
                solver      : 'solver',
                purchaseType: 'PT',
        ])
        purchaseSplit(purchaseValue, purchaseCreated)

        List<Map> userRightsCreated = []
        MapExt userRightsValue = map([
                code          : 'UR-1',
                requesters    : ['u2', 'u1', 'u2'],
                requester     : 'u1',
                dueDate       : '2026-12-31',
                solver        : 'solver',
                storeType     : 'ST',
                store         : 'S',
                rightsType    : 'RT',
                administrators: ['admin'],
        ])
        split(userRightsValue, true, userRightsCreated)

        assertNull(purchaseValue.get('requesters'))
        assertNull(userRightsValue.get('requesters'))
        assertEquals('PUR-1', purchaseValue.get('purchaseGroup'),
                'Original purchase must carry its own code as the split group')
        assertEquals('UR-1', userRightsValue.get('userRightGroup'),
                'Original user rights must carry its own code as the split group')
        assertEquals(purchaseValue.get('requester'), userRightsValue.get('requester'))
        assertEquals(purchaseCreated.size(), userRightsCreated.size())
        assertEquals(
                purchaseCreated.collect { Map child -> child.get('requester') },
                userRightsCreated.collect { Map child -> child.get('requester') })
        assertEquals('PUR-1', purchaseCreated.first().get('purchaseGroup'))
        assertEquals('UR-1', userRightsCreated.first().get('userRightGroup'))
        assertFalse(userRightsCreated.first().containsKey('purchaseGroup'),
                'UR uses its own userRightGroup instead of purchaseGroup')
    }

    @Test
    void purchaseWithoutRequestersGetsItsOwnGroupCode() {
        MapExt value = map([
                code        : 'PUR-2',
                requesters  : [],
                requester   : 'u1',
                name        : 'Purchase',
                dueDate     : '2026-12-31',
                solver      : 'solver',
                purchaseType: 'PT',
        ])
        List<Map> created = []

        purchaseSplit(value, created)

        assertEquals('PUR-2', value.get('purchaseGroup'),
                'Purchase created without requesters must carry its own code as the split group')
        assertTrue(created.isEmpty(), 'No split request must be created when requesters is empty')
    }

    @Test
    void userRightsWithoutRequestersGetsItsOwnGroupCode() {
        MapExt value = map([
                code          : 'UR-2',
                requesters    : [],
                requester     : 'u1',
                storeType     : 'ST',
                store         : 'S',
                rightsType    : 'RT',
                validTo       : '2026-12-31',
                solver        : 'solver',
                administrators: ['admin'],
        ])
        List<Map> created = []

        split(value, true, created)

        assertEquals('UR-2', value.get('userRightGroup'),
                'User rights created without requesters must carry its own code as the split group')
        assertTrue(created.isEmpty(), 'No split request must be created when requesters is empty')
    }

    private static void split(MapExt value, boolean isNew, List<Map> created) {
        Method method = UserRightsModel.getDeclaredMethod('split', RuleContext)
        method.accessible = true
        method.invoke(null, context(value, isNew, created))
    }

    private static void purchaseSplit(MapExt value, List<Map> created) {
        Method method = PurchaseModel.getDeclaredMethod('split', RuleContext)
        method.accessible = true
        method.invoke(null, context(value, true, created))
    }

    private static RuleContext context(MapExt value, boolean isNew, List<Map> created) {
        EntityService service = (EntityService) Proxy.newProxyInstance(
                UserRightsSplitRequestersTest.classLoader,
                [EntityService] as Class[],
                { Object proxy, Method method, Object[] args ->
                    if (method.name == 'create') {
                        created.add((Map) args[0])
                        return new MapExt(null)
                    }
                    throw new UnsupportedOperationException("Unexpected service call: ${method.name}")
                } as InvocationHandler)

        return (RuleContext) Proxy.newProxyInstance(
                UserRightsSplitRequestersTest.classLoader,
                [RuleContext] as Class[],
                { Object proxy, Method method, Object[] args ->
                    switch (method.name) {
                        case 'isNew':
                            return isNew
                        case 'getValueMap':
                            return value
                        case 'getService':
                            return service
                        default:
                            throw new UnsupportedOperationException("Unexpected context call: ${method.name}")
                    }
                } as InvocationHandler)
    }

    private static MapExt map(Map<String, Object> entries) {
        MapExt map = new MapExt(null)
        entries.each { String key, Object value -> map.put(key, value) }
        return map
    }
}

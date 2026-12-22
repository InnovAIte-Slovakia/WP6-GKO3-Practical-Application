// Generated/modified by AI Kilo Code 7.8.27, used model litellm/deepseek-v4.1-flash
package com.gratex.bl.ai.rules

import com.gratex.bl.gko.request.RequestItemInterface
import com.gratex.bl.interfaces.EntityContext
import com.gratex.bl.interfaces.TransactionContext
import com.gratex.bl.object.MapExt
import groovy.transform.CompileStatic
import org.junit.jupiter.api.Test

import java.lang.reflect.InvocationHandler
import java.lang.reflect.Method
import java.lang.reflect.Proxy

import static org.junit.jupiter.api.Assertions.assertEquals
import static org.junit.jupiter.api.Assertions.assertNull

/**
 * Unit tests for the shared request defaults rule.
 *
 * Explicitly provided department/division must never be overwritten by the current user's
 * profile; otherwise an employment request would silently change the department chosen by
 * the requester.
 */
@CompileStatic
class RequestItemCalculateDefaultsTest {

    private static final Method CALCULATE =
            accessible(RequestItemInterface.getDeclaredMethod('calculateRequestDefaults', EntityContext))

    @Test
    void keepsExplicitlyProvidedDepartmentAndDivision() {
        MapExt entity = toMapExt([department: 'SBD_BDG', division: 'SBD', requester: 'user-1'])
        MapExt result = calculate(entity, 'SD', 'SD_SDG', 'user-2')

        assertEquals('SBD_BDG', result.get('department'))
        assertEquals('SBD', result.get('division'))
        assertEquals('user-1', result.get('requester'))
    }

    @Test
    void fillsMissingValuesFromCurrentUser() {
        MapExt entity = toMapExt([:])
        MapExt result = calculate(entity, 'SD', 'SD_SDG', 'user-2')

        assertEquals('SD_SDG', result.get('department'))
        assertEquals('SD', result.get('division'))
        assertEquals('user-2', result.get('requester'))
    }

    @Test
    void keepsProvidedRequesterAndFillsDepartmentOnly() {
        MapExt entity = toMapExt([department: 'SBD_BDG', requester: 'user-1'])
        MapExt result = calculate(entity, 'SD', 'SD_SDG', 'user-2')

        assertEquals('SBD_BDG', result.get('department'))
        assertEquals('SD', result.get('division'))
        assertEquals('user-1', result.get('requester'))
    }

    @Test
    void leavesEmptyRequesterNullWhenNoCurrentUser() {
        MapExt entity = toMapExt([:])
        MapExt result = calculate(entity, 'SD', 'SD_SDG', null)

        assertNull(result.get('requester'))
    }

    private static MapExt calculate(MapExt entity, String currentDivision, String currentDepartment, String currentUser) {
        MapExt currentUserInfo = toMapExt([division: currentDivision, department: currentDepartment])
        EntityContext ctx = context(entity, currentUser, currentUserInfo)
        CALCULATE.invoke(null, ctx)
        return entity
    }

    private static EntityContext context(MapExt entity, String currentUser, MapExt currentUserInfo) {
        TransactionContext transactionContext = (TransactionContext) Proxy.newProxyInstance(
                RequestItemCalculateDefaultsTest.classLoader,
                [TransactionContext] as Class[],
                { Object proxy, Method method, Object[] args ->
                    switch (method.name) {
                        case 'getCurrentUser':
                            return currentUser
                        case 'getCurrentUserInfo':
                            return currentUserInfo
                        default:
                            throw new UnsupportedOperationException("Unexpected transaction context call: ${method.name}")
                    }
                } as InvocationHandler)

        return (EntityContext) Proxy.newProxyInstance(
                RequestItemCalculateDefaultsTest.classLoader,
                [EntityContext] as Class[],
                { Object proxy, Method method, Object[] args ->
                    switch (method.name) {
                        case 'getEntity':
                            return entity
                        case 'getTransactionContext':
                            return transactionContext
                        default:
                            throw new UnsupportedOperationException("Unexpected entity context call: ${method.name}")
                    }
                } as InvocationHandler)
    }

    private static Method accessible(Method method) {
        method.accessible = true
        return method
    }

    private static MapExt toMapExt(Map<String, Object> entries) {
        MapExt map = new MapExt(null)
        entries.each { String key, Object value -> map.put(key, value) }
        return map
    }
}

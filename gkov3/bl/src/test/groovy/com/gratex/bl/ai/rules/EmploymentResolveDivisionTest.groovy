// Generated/modified by AI Kilo Code 7.8.27, used model litellm/deepseek-v4.1-flash
package com.gratex.bl.ai.rules

import com.gratex.bl.gko.request.EmploymentModel
import com.gratex.bl.interfaces.EntityContext
import com.gratex.bl.interfaces.persistence.EntityRepository
import com.gratex.bl.object.MapExt
import groovy.transform.CompileStatic
import org.junit.jupiter.api.Test

import java.lang.reflect.InvocationHandler
import java.lang.reflect.Method
import java.lang.reflect.Proxy

import static org.junit.jupiter.api.Assertions.assertEquals

/**
 * Unit tests for the employment division resolution.
 *
 * The division of an employment request must match the department selected on input,
 * so that approvers and reporting are derived from the correct department/division.
 */
@CompileStatic
class EmploymentResolveDivisionTest {

    private static final Method RESOLVE_DIVISION =
            accessible(EmploymentModel.getDeclaredMethod('resolveDivision', EntityContext))

    @Test
    void derivesDivisionFromSelectedDepartment() {
        MapExt entity = toMapExt([department: 'SBD_BDG', division: 'SD'])
        EmploymentModel model = model('SBD')

        RESOLVE_DIVISION.invoke(model, context(entity))

        assertEquals('SBD', entity.get('division'))
        assertEquals('SBD_BDG', entity.get('department'))
    }

    @Test
    void keepsDivisionWhenDepartmentIsUnknown() {
        MapExt entity = toMapExt([department: 'UNKNOWN', division: 'SD'])
        EmploymentModel model = model(null)

        RESOLVE_DIVISION.invoke(model, context(entity))

        assertEquals('SD', entity.get('division'))
        assertEquals('UNKNOWN', entity.get('department'))
    }

    @Test
    void keepsDivisionWhenDepartmentIsMissing() {
        MapExt entity = toMapExt([division: 'SD'])
        EmploymentModel model = model('SBD')

        RESOLVE_DIVISION.invoke(model, context(entity))

        assertEquals('SD', entity.get('division'))
    }

    @Test
    void acceptsDepartmentAsReferenceMap() {
        MapExt entity = toMapExt([department: [code: 'SBD_BDG'], division: 'SD'])
        EmploymentModel model = model('SBD')

        RESOLVE_DIVISION.invoke(model, context(entity))

        assertEquals('SBD', entity.get('division'))
    }

    private static EmploymentModel model(String divisionCode) {
        EmploymentModel model = new EmploymentModel()
        model.departmentRepository = departmentRepository(divisionCode)
        return model
    }

    private static EntityRepository departmentRepository(String divisionCode) {
        return (EntityRepository) Proxy.newProxyInstance(
                EmploymentResolveDivisionTest.classLoader,
                [EntityRepository] as Class[],
                { Object proxy, Method method, Object[] args ->
                    if (method.name == 'getByEntityId' && args?.length == 1) {
                        if (divisionCode == null) {
                            return null
                        }
                        return toMapExt([division: [code: divisionCode]])
                    }
                    throw new UnsupportedOperationException("Unexpected department repository call: ${method.name}")
                } as InvocationHandler)
    }

    private static EntityContext context(MapExt entity) {
        return (EntityContext) Proxy.newProxyInstance(
                EmploymentResolveDivisionTest.classLoader,
                [EntityContext] as Class[],
                { Object proxy, Method method, Object[] args ->
                    if (method.name == 'getValueMap') {
                        return entity
                    }
                    throw new UnsupportedOperationException("Unexpected entity context call: ${method.name}")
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

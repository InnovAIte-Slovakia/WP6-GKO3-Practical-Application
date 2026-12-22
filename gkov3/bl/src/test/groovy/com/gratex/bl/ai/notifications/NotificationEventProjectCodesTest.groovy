// Generated/modified by AI Kilo Code 7.8.40, used model litellm/google/claude-sonnet-5-5
package com.gratex.bl.ai.notifications

import com.gratex.bl.gko.notification.NotificationEvent
import com.gratex.bl.gko.security.UserProjectSecurity
import com.gratex.bl.interfaces.EntityContext
import com.gratex.bl.gko.ClassType
import com.gratex.bl.interfaces.persistence.EntityRepository
import com.gratex.bl.model.EntityModel
import com.gratex.bl.object.ListExt
import com.gratex.bl.object.MapExt
import com.gratex.bl.dsl.DslObject
import groovy.transform.CompileStatic
import org.junit.jupiter.api.Test

import java.lang.reflect.InvocationHandler
import java.lang.reflect.Method
import java.lang.reflect.Proxy

import static org.junit.jupiter.api.Assertions.assertEquals
import static org.junit.jupiter.api.Assertions.assertTrue

/**
 * Unit tests of the project code rule: the codes of the projects a document belongs to.
 *
 * The rule must equal {@code UserProjectSecurity.parentProjectCodes}, because the people notified
 * about a document must be the people who can see it. One test runs both implementations over the
 * same data to keep them from drifting apart.
 */
@CompileStatic
class NotificationEventProjectCodesTest {

    private static List<Map<String, Object>> path(List<List<String>> items) {
        return items.collect { List<String> item ->
            [classType: item[0], parentId: item[1]] as Map<String, Object>
        }
    }

    @Test
    void taskCollectsEveryProjectOfItsPath() {
        List<Map<String, Object>> path = path([['PRJ', 'ROOT'], ['PRJ', 'CHILD'], ['TSK', 'TSK-1']])

        assertEquals(['ROOT', 'CHILD'], NotificationEvent.projectCodesOf(path, 'TSK', 'TSK-2'))
    }

    @Test
    void nonProjectItemsOfThePathAreIgnored() {
        List<Map<String, Object>> path = path([['TSK', 'TSK-1'], ['MIL', 'MIL-1'], ['SBUG', 'SBUG-1']])

        assertTrue(NotificationEvent.projectCodesOf(path, 'TSK', 'TSK-2').isEmpty())
    }

    @Test
    void projectAddsItsOwnCode() {
        List<Map<String, Object>> path = path([['PRJ', 'ROOT']])

        assertEquals(['ROOT', 'CHILD'], NotificationEvent.projectCodesOf(path, 'PRJ', 'CHILD'))
    }

    @Test
    void nonProjectDoesNotAddItsOwnCode() {
        assertTrue(NotificationEvent.projectCodesOf([], 'TSK', 'TSK-2').isEmpty())
    }

    @Test
    void duplicatesAreRemovedAndPathOrderIsKept() {
        List<Map<String, Object>> path = path([['PRJ', 'A'], ['PRJ', 'B'], ['PRJ', 'A']])

        assertEquals(['A', 'B'], NotificationEvent.projectCodesOf(path, 'TSK', 'TSK-2'))
    }

    @Test
    void projectWhoseCodeIsAlreadyInThePathIsNotDuplicated() {
        List<Map<String, Object>> path = path([['PRJ', 'ROOT'], ['PRJ', 'SELF']])

        assertEquals(['ROOT', 'SELF'], NotificationEvent.projectCodesOf(path, 'PRJ', 'SELF'))
    }

    @Test
    void missingOrMalformedPathYieldsNoCodes() {
        assertTrue(NotificationEvent.projectCodesOf(null, 'TSK', 'TSK-1').isEmpty())
        assertTrue(NotificationEvent.projectCodesOf('not a list', 'TSK', 'TSK-1').isEmpty())
        assertTrue(NotificationEvent.projectCodesOf(['x', null, [:]], 'TSK', 'TSK-1').isEmpty())
    }

    @Test
    void pathItemWithoutParentIdIsSkipped() {
        List<Map<String, Object>> path = [[classType: 'PRJ'] as Map<String, Object>]

        assertTrue(NotificationEvent.projectCodesOf(path, 'TSK', 'TSK-1').isEmpty())
    }

    @Test
    void projectWithoutCodeAddsNothing() {
        assertTrue(NotificationEvent.projectCodesOf([], 'PRJ', null).isEmpty())
    }

    @Test
    void sameResultAsTheSecurityRule() {
        List<Map<String, Object>> pathItems = path([['PRJ', 'ROOT'], ['TSK', 'TSK-1'], ['PRJ', 'CHILD']])
        for (String classType : ['TSK', 'PRJ', 'SBUG']) {
            MapExt entity = new MapExt(null)
            entity.put('code', 'SELF')
            // the security rule reads the path as a ListExt of MapExt, as the model builds it
            ListExt<MapExt> pathList = new ListExt<MapExt>((DslObject) null)
            pathItems.each { Map<String, Object> item ->
                MapExt map = new MapExt(null)
                item.each { String key, Object value -> map.put(key, value) }
                pathList.add(map)
            }
            entity.put('path', pathList)
            EntityContext ctx = context(entity, classType)

            Set<String> security = UserProjectSecurity.parentProjectCodes(ctx)
            List<String> notification = NotificationEvent.projectCodesOf(pathItems, classType, 'SELF')

            assertEquals(security as List, notification, "class type ${classType}")
        }
    }

    /**
     * Minimal model of a document type. {@code EntityRepository.getModelBean()} returns the concrete
     * {@link EntityModel} class, so a dynamic proxy cannot stand in for it.
     */
    private static class TestModel extends EntityModel implements ClassType {
        private final String type

        TestModel(String type) {
            this.type = type
        }

        @Override
        String getClassType() {
            return type
        }

        @Override
        def init() {
            return null
        }
    }

    private static EntityContext context(MapExt entity, String classType) {
        EntityModel modelBean = new TestModel(classType)
        EntityRepository repository = (EntityRepository) Proxy.newProxyInstance(
                NotificationEventProjectCodesTest.classLoader, [EntityRepository] as Class[],
                { Object proxy, Method method, Object[] args ->
                    if (method.name == 'getModelBean') {
                        return modelBean
                    }
                    throw new UnsupportedOperationException(method.name)
                } as InvocationHandler)
        return (EntityContext) Proxy.newProxyInstance(
                NotificationEventProjectCodesTest.classLoader, [EntityContext] as Class[],
                { Object proxy, Method method, Object[] args ->
                    switch (method.name) {
                        case 'getEntityMap': return entity
                        case 'getRepository': return repository
                        default: throw new UnsupportedOperationException(method.name)
                    }
                } as InvocationHandler)
    }
}

// Generated/modified by AI Kilo Code 7.8.40, used model litellm/deepseek-v4.1-flash
package com.gratex.bl.ai.rules

import com.gratex.bl.dsl.DslFactory
import com.gratex.bl.dsl.DslObject
import com.gratex.bl.dsl.DslRuleType
import com.gratex.bl.gko.request.BusinessTripCarModel
import com.gratex.bl.gko.request.RequestItemInterface
import com.gratex.bl.interfaces.RuleContext
import com.gratex.bl.interfaces.service.EntityService
import com.gratex.bl.object.MapExt
import com.gratex.bl.utils.Pair
import org.junit.jupiter.api.Test

import java.lang.reflect.InvocationHandler
import java.lang.reflect.Method
import java.lang.reflect.Proxy
import java.util.function.Consumer

import static org.junit.jupiter.api.Assertions.assertEquals

/**
 * Regression test for the model wiring of the BTRC passenger split.
 *
 * The inherited splitRequesters input rule is declared in {@link com.gratex.bl.gko.request.BusinessTripModel}
 * and calls {@code split(ctx)}. Because rule closures keep their owner, building the BTRC model from
 * the shared businessTripModel bean binds the closure to that base bean and dispatches to
 * {@code BusinessTripModel.split} instead of the {@code BusinessTripCarModel} override. The BTRC
 * then never creates the Company Car business trips for its passengers.
 *
 * The test builds the BTRC model the same way Spring does and invokes the inherited input rule to
 * assert that the car-specific split is the one that runs.
 */
class BusinessTripCarSplitRuleWiringTest {

    @Test
    void inheritedSplitRuleDispatchesToCarSplit() {
        List<Map> created = []

        BusinessTripCarModel car = new BusinessTripCarModel()
        car.requestItemInterface = requestItemInterface()
        car.businessTripService = service(created)

        DslObject model = (DslObject) car.init()

        Map rules = model.getRules(DslRuleType.inputRule)
        Pair rule = (Pair) rules.get('Split Requesters')
        Consumer<RuleContext> split = (Consumer<RuleContext>) rule.right()
        split.accept(context(created))

        assertEquals(2, created.size(),
                'The inherited splitRequesters rule must dispatch to BusinessTripCarModel.split and create one BTR per passenger')
        assertEquals(['p2', 'p3'] as Set, created.collect { Map map -> map.get('requester') } as Set,
                'Every created BTR must be assigned to a passenger, not to the base requesters field')
    }

    private static RequestItemInterface requestItemInterface() {
        RequestItemInterface requestItemInterface = new RequestItemInterface()
        requestItemInterface.dslModelItem = DslFactory.object([:])
        return requestItemInterface
    }

    private static RuleContext context(List<Map> created) {
        MapExt value = map([
                code           : null,
                requester      : 'p1',
                passengers     : ['p1', 'p2', 'p3'],
                timeFrom       : '2027-01-01T08:00:00',
                timeTo         : '2027-01-02T18:00:00',
                destinationCity: 'Bratislava',
                customerName   : null,
                foreignTrip    : false,
        ])

        return (RuleContext) Proxy.newProxyInstance(
                BusinessTripCarSplitRuleWiringTest.classLoader,
                [RuleContext] as Class[],
                { Object proxy, Method method, Object[] args ->
                    switch (method.name) {
                        case 'getValueMap':
                            return value
                        case 'getOriginalValueMap':
                            return null
                        case 'isNew':
                            return true
                        case 'getService':
                            return service(created)
                        default:
                            throw new UnsupportedOperationException("Unexpected context call: ${method.name}")
                    }
                } as InvocationHandler)
    }

    private static EntityService service(List<Map> created) {
        return (EntityService) Proxy.newProxyInstance(
                BusinessTripCarSplitRuleWiringTest.classLoader,
                [EntityService] as Class[],
                { Object proxy, Method method, Object[] args ->
                    if (method.name == 'create') {
                        created.add(new LinkedHashMap((Map) args[0]))
                        return new MapExt(null)
                    }
                    throw new UnsupportedOperationException("Unexpected service call: ${method.name}")
                } as InvocationHandler)
    }

    private static MapExt map(Map<String, Object> entries) {
        MapExt map = new MapExt(null)
        entries.each { String key, Object value -> map.put(key, value) }
        return map
    }
}

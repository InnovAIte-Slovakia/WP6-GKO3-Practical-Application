// Generated/modified by AI Kilo Code 7.4.22-gratex-016, used model google/claude-sonnet-5-5
package com.gratex.bl.sla.bridge

import com.gratex.bl.interfaces.RuleContext
import com.gratex.bl.object.MapExt
import com.gratex.bl.util.MapDiffUtils
import com.gratex.bl.util.ObjectTraverse
import groovy.transform.CompileStatic

import java.time.temporal.TemporalAccessor
import java.time.temporal.TemporalAmount

/**
 * Builds the parameters of the {@code slaBridgeEventHandler} event: everything the sla-bridge needs to decide which
 * customer calls follow from one save, in plain JSON friendly structures (the event is persisted and sent as json).
 * <ul>
 *   <li>{@code diff} - only the changed properties with their NEW values (the entity model, forward diff)</li>
 *   <li>{@code action} - the workflow action that caused the save (null for a plain update)</li>
 *   <li>{@code created} - true when the entity was created by this save</li>
 *   <li>{@code user} - the user who made the change, so the bridge can ignore the changes it made itself</li>
 *   <li>{@code entity} / {@code before} - values of the properties the bridge needs for decisions even when they did
 *       not change ({@link #CONTEXT_PROPERTIES}), after and before the save</li>
 *   <li>{@code project} - the parent project data the routing depends on</li>
 * </ul>
 */
@CompileStatic
class SlaBridgeEventParams {

    /** Properties copied to {@code entity} and {@code before}; changed or not. */
    static final List<String> CONTEXT_PROPERTIES = [
            'parentProject', 'customerInternalSlaId', 'customerSlaId', 'submitterCompany', 'subRequesterCompany',
            'customerPriority', 'timeDemand', 'buildNumberForDelivery', 'solver', 'projectTags', 'waitingFor',
            'parentSlaRequest', 'workflow.state'
    ]

    static Map<String, Object> build(RuleContext ctx, MapExt project, String classType) {
        MapExt diff = MapDiffUtils.diff(ctx.entity, ctx.originalEntity, MapDiffUtils.DiffMode.PERMISSION)

        Map<String, Object> params = new LinkedHashMap<>()
        params.put('classType', classType)
        params.put('action', ctx.workflow?.action)
        params.put('created', ctx.isNew())
        params.put('user', ctx.transactionContext.currentUser)
        params.put('diff', sanitize(diff))
        params.put('entity', pick(ctx.entityMap))
        params.put('before', ctx.isNew() ? null : pick(ctx.originalEntity))
        params.put('project', [
                code              : project.get('code'),
                providerCompany   : project.get('providerCompany'),
                customer          : project.get('customer'),
                applicationFeatures: sanitize(project.get('applicationFeatures'))
        ])
        return params
    }

    private static Map<String, Object> pick(MapExt entity) {
        if (entity == null)
            return null
        Map<String, Object> result = new LinkedHashMap<>()
        for (String path : CONTEXT_PROPERTIES) {
            Object value = entity.getAt(path)
            if (value != null)
                result.put(path, sanitize(value))
        }
        return result
    }

    /**
     * Copy of the value made of plain maps, lists and scalars. The removal marker of the diff becomes null (the bridge
     * sees "property was cleared"), java.time values become ISO strings.
     */
    static Object sanitize(Object value) {
        if (value == null || ObjectTraverse.ReturnValue.REMOVE.is(value))
            return null
        if (value instanceof Map) {
            Map<String, Object> copy = new LinkedHashMap<>()
            ((Map<?, ?>) value).each { k, v -> copy.put(String.valueOf(k), sanitize(v)) }
            return copy
        }
        if (value instanceof Collection) {
            return ((Collection<?>) value).collect { sanitize(it) }
        }
        if (value instanceof TemporalAccessor || value instanceof TemporalAmount || value instanceof Date)
            return value.toString()
        return value
    }
}

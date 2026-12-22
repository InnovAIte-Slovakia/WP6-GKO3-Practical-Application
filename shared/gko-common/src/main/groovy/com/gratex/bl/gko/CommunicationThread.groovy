// Generated/modified by AI Kilo Code 7.8.1-gratex-019, used model litellm/deepseek-v4.1-flash
package com.gratex.bl.gko

import com.gratex.bl.application.ApplicationEnvironment
import com.gratex.bl.interfaces.RuleContext
import com.gratex.bl.interfaces.persistence.EntityRepository
import com.gratex.bl.object.ListExt
import com.gratex.bl.object.MapExt
import com.mongodb.client.model.Filters
import groovy.transform.CompileStatic

@CompileStatic
trait CommunicationThread {

    static final List<String> ALLOWED_PARENT_CLASS_TYPES = ['CMNT', 'WIT']
    static final int MAX_THREAD_DEPTH = 100

    Object normalizeParentId(Object parentId) {
        if (parentId instanceof Map)
            parentId = ((Map) parentId).get('code')
        if (parentId instanceof String && ((String) parentId).isBlank())
            return null
        return parentId
    }

    String directParentCode(MapExt entity) {
        if (entity == null)
            return null
        ListExt<MapExt> path = entity.list('path')
        if (path == null)
            return entity.string('parentItem')
        MapExt directParent = path.find { MapExt item -> item.bool('directParent') == Boolean.TRUE }
        return directParent != null ? directParent.string('parentId') : entity.string('parentItem')
    }

    void validateParentCommunication(RuleContext ctx, String entityId, Object parentId, String ownCode = null) {
        Object normalizedParentId = normalizeParentId(parentId)
        if (entityId == null || normalizedParentId == null)
            return

        String parentCode = normalizedParentId.toString()
        EntityRepository feedRepository = ApplicationEnvironment.applicationContext.getBean('workCommunicationItemRepository', EntityRepository)
        MapExt parent = feedRepository.find(Filters.eq('code', parentCode)).first()
        if (parent == null) {
            ctx.error("Parent feed item ${parentCode} does not exist")
            return
        }

        String parentClassType = parent.string('classType')
        if (!ALLOWED_PARENT_CLASS_TYPES.contains(parentClassType)) {
            ctx.error("Parent feed item ${parentCode} must be a communication or work item")
            return
        }

        String parentEntityId = parent.string('entityId')
        if (parentEntityId != entityId) {
            ctx.error("Parent feed item ${parentCode} does not belong to entity ${entityId}")
            return
        }

        if (ownCode == null)
            return

        if (parentCode == ownCode) {
            ctx.error("Feed item ${ownCode} cannot reply to itself")
            return
        }

        Set<String> visited = new HashSet<>()
        String current = parent.string('parentId')
        int depth = 0
        while (current != null && depth++ < MAX_THREAD_DEPTH) {
            if (current == ownCode) {
                ctx.error("Parent feed item ${parentCode} would create a cycle")
                return
            }
            if (!visited.add(current))
                return
            MapExt ancestor = feedRepository.find(Filters.eq('code', current)).first()
            if (ancestor == null)
                return
            current = ancestor.string('parentId')
        }
    }
}

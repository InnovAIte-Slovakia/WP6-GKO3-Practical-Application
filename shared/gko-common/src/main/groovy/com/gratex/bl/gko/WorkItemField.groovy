// Generated/modified by AI Kilo Code 7.8.1-gratex-019, used model litellm/deepseek-v4.1-flash
package com.gratex.bl.gko

import com.gratex.bl.application.ApplicationEnvironment
import com.gratex.bl.dsl.DslModelItem
import com.gratex.bl.dsl.DslObject
import com.gratex.bl.dsl.DslProperty
import com.gratex.bl.interfaces.RuleContext
import com.gratex.bl.interfaces.service.EntityService
import com.gratex.bl.object.MapExt
import groovy.transform.CompileStatic

import static com.gratex.bl.dsl.DslFactory.*

@CompileStatic
trait WorkItemField extends CommunicationThread {

    abstract WorkItemModel getWorkItemModel()

    DslObject workItemField(String type, String name = null, String description = null) {
        DslObject base = from(
                getWorkItemModel().model.include(['workDate', 'workHours', 'parentId', 'user']),
                getWorkItemModel().model.pathObject('note').include(['text', 'type', 'attachments'])
        )

        WorkItemField self = this
        DslObject field = base
                .override('type',   prop ->
                    ((DslProperty) prop).defaultValue(type)
                )
                .persistent(false)
                .inputRule(function('saveWorkItem'), ctx -> {
                    self.saveWorkItem(ctx, type)
                })

        if (name != null)
            field = field.name(name)
        if (description != null)
            field = field.description(description)

        return field
    }

    void saveWorkItem(RuleContext ctx, String type) {
        Map value = (Map) ctx.valueMap
        if (value == null)
            return

        Object text = value.text
        if (text == null)
            return

        MapExt root = (MapExt) (ctx.rootEntity ?: ctx.entity)
        Object eid = ctx.repository.entityId(root)
        String entityId = eid != null ? eid.toString() : null

        EntityService workItemService = ApplicationEnvironment.applicationContext.getBean('workItemService', EntityService)

        Map noteMap = [text: text, type: type]
        if (value.attachments != null)
            noteMap.attachments = NoteAttachmentUtils.copyForNewNote(value.attachments)

        Map<String, Object> workItem = [
                parentItem: entityId,
                note      : noteMap
        ] as Map<String, Object>

        Object user = value.user
        if (user != null)
            workItem.user = user
        Object workDate = value.workDate
        if (workDate != null)
            workItem.workDate = workDate
        Object workHours = value.workHours
        if (workHours != null)
            workItem.workHours = workHours

        Object parentId = normalizeParentId(value.parentId)
        if (parentId != null) {
            validateParentCommunication(ctx, entityId, parentId)
            workItem.parentId = parentId
        }

        workItemService.create(workItem)
    }
}

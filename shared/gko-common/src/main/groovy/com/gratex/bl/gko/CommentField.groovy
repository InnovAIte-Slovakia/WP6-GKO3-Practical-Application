// Generated/modified by AI Kilo Code 7.8.32, used model litellm/deepseek-v4.1-flash
package com.gratex.bl.gko

import com.gratex.bl.application.ApplicationEnvironment
import com.gratex.bl.dsl.DslModelItem
import com.gratex.bl.dsl.DslObject
import com.gratex.bl.dsl.DslProperty
import com.gratex.bl.interfaces.RuleContext
import com.gratex.bl.interfaces.persistence.EntityRepository
import com.gratex.bl.interfaces.service.EntityService
import com.gratex.bl.model.EntityModel
import com.gratex.bl.object.MapExt
import com.gratex.bl.util.FastUtils
import com.mongodb.client.model.Filters
import groovy.transform.CompileStatic

import static com.gratex.bl.dsl.DslFactory.*

@CompileStatic
trait CommentField {

    abstract CommentModel getCommentModel()

    DslModelItem commentField(String type, String name = null, String description = null) {
        DslObject base = getCommentModel().model.pathObject('note')
                .include(['text', 'type', 'attachments'])
                .extend(getCommentModel().model.include(['parentId']).objectProperties)

        CommentField self = this
        DslObject field = base
                .override('type', prop ->
                    ((DslProperty) prop).defaultValue(type)
                )
                .persistent(false)
                .inputRule(function('saveComment'), ctx -> {
                    self.saveComment(ctx, type)
                })

        if (name != null)
            field = field.name(name)
        if (description != null)
            field = field.description(description)

        return field
    }

    DslModelItem historyCommentField(String type, String name = null, String description = null) {
        DslObject field = (DslObject) commentField(type, name, description)

        CommentField self = this
        field.inputRules.remove('saveComment')
        field.inputRule(function('saveHistoryComment'), ctx -> {
            self.saveHistoryComment(ctx, type)
        })

        return field
    }

    void saveHistoryComment(RuleContext ctx, String type) {
        Map value = (Map) ctx.valueMap
        if (value == null)
            return

        Object text = value.text
        if (text == null)
            return

        MapExt root = (MapExt) (ctx.rootEntity ?: ctx.entity)
        Object eid = ctx.repository.entityId(root)
        String entityId = eid != null ? eid.toString() : null
        Object parentId = normalizeParentId(value.parentId)

        EntityService commentService = ApplicationEnvironment.applicationContext.getBean('commentService', EntityService)
        EntityRepository commentRepository = commentService.repository

        validateParentComment(ctx, commentRepository, entityId, parentId)

        MapExt existing = null
        if (entityId != null) {
            existing = commentRepository.find(Filters.and(
                    Filters.eq('entityId', entityId),
                    Filters.eq('note.type', type)
            )).first()
        }

        MapExt existingNote = existing != null ? existing.map('note') : null
        if (existingNote != null
                && FastUtils.equal(existingNote.get('text'), text)
                && NoteAttachmentUtils.sameDmsIds(existingNote.get('attachments'), value.attachments)) {
            return
        }

        if (existing != null) {
            commentService.update(existing, ectx -> {
                MapExt note = ectx.entityMap.makeMap('note')
                note.type = type + 'History'
            })
        }

        Map noteMap = [text: text, type: type]
        if (value.attachments != null)
            noteMap.attachments = NoteAttachmentUtils.copyForNewNote(value.attachments)

        String classType = null
        EntityModel modelBean = ctx.repository.modelBean
        if (modelBean instanceof ClassType)
            classType = ((ClassType) modelBean).getClassType()

        Map comment = [
                entityId       : entityId,
                note           : noteMap,
                entityClassType: classType,
                parentId       : parentId
        ]
        commentService.create(comment)
    }

    void resolveCommentField(RuleContext ctx, String fieldId, String type) {
        MapExt root =  ctx.entityMap
        Object eid = ctx.repository.entityId(root)
        String entityId = eid != null ? eid.toString() : null
        if (entityId == null)
            return

        EntityService commentService = ApplicationEnvironment.applicationContext.getBean('commentService', EntityService)
        EntityRepository commentRepository = commentService.repository

        MapExt record = commentRepository.find(Filters.and(
                Filters.eq('entityId', entityId),
                Filters.eq('note.type', type)
        )).limit(1).first()

        if (record != null) {
            MapExt note = (MapExt) record.note
            Map<String, Object> resolved = [
                    type: note != null ? (note.string('type') ?: type) : type,
                    text: note != null ? note.get('text') : null
            ] as Map<String, Object>
            if (note != null && note.get('attachments') != null)
                resolved.put('attachments', note.get('attachments'))
            ctx.entityMap[fieldId] = resolved
        }
    }

    void saveComment(RuleContext ctx, String type) {
        Map value = (Map) ctx.valueMap
        if (value == null)
            return

        Object text = value.text
        if (text == null)
            return

        MapExt root = (MapExt) (ctx.rootEntity ?: ctx.entity)
        Object eid = ctx.repository.entityId(root)
        String entityId = eid != null ? eid.toString() : null
        Object parentId = normalizeParentId(value.parentId)

        EntityService commentService = ApplicationEnvironment.applicationContext.getBean('commentService', EntityService)
        EntityRepository commentRepository = commentService.repository

        validateParentComment(ctx, commentRepository, entityId, parentId)

        Map noteMap = [text: text, type: type, attachments: value.attachments]
        if (value.attachments != null)
            noteMap.attachments = NoteAttachmentUtils.copyForNewNote(value.attachments)

        String classType = null
        EntityModel modelBean = ctx.repository.modelBean
        if (modelBean instanceof ClassType)
            classType = ((ClassType) modelBean).getClassType()

        Map comment = [
                entityId      : entityId,
                note          : noteMap,
                entityClassType: classType,
                parentId      : parentId
        ]
        commentService.create(comment)
    }

    private Object normalizeParentId(Object parentId) {
        if (parentId instanceof Map) {
            Map parentMap = (Map) parentId
            parentId = parentMap.get('commentId') ?: parentMap.get('code')
        }
        if (parentId instanceof String && ((String) parentId).isBlank())
            return null
        return parentId
    }

    private void validateParentComment(RuleContext ctx, EntityRepository commentRepository,
                                       String entityId, Object parentId) {
        if (entityId == null || parentId == null)
            return

        MapExt parent
        try {
            parent = commentRepository.getByEntityId(parentId)
        } catch (IllegalArgumentException ignored) {
            ctx.error("Parent comment ${parentId} is not a valid comment id")
            return
        }

        if (parent == null) {
            ctx.error("Parent comment ${parentId} does not exist")
            return
        }

        String parentEntityId = parent.string('entityId')
        if (parentEntityId != entityId)
            ctx.error("Parent comment ${parentId} does not belong to entity ${entityId}")
    }
}

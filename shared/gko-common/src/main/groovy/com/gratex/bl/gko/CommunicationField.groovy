// Generated/modified by AI Kilo Code 7.8.32, used model litellm/deepseek-v4.1-flash
package com.gratex.bl.gko

import com.gratex.bl.application.ApplicationEnvironment
import com.gratex.bl.context.ReadContext
import com.gratex.bl.dsl.DslModelItem
import com.gratex.bl.dsl.DslObject
import com.gratex.bl.dsl.DslProperty
import com.gratex.bl.interfaces.EntityContext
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
trait CommunicationField extends CommunicationThread {

    abstract CommunicationModel getCommunicationModel()

    DslModelItem communicationField(String type, String name = null, String description = null) {
        DslObject base = getCommunicationModel().model.pathObject('note')
                .include(['text', 'type', 'attachments'])
                .extend(getCommunicationModel().model.include(['parentId']).objectProperties)

        CommunicationField self = this
        DslObject field = base
                .override('type',  prop ->
                    ((DslProperty) prop).defaultValue(type)
                )
                .persistent(false)
                .inputRule(function('saveCommunicationField'), ctx -> {
                    self.saveCommunication(ctx, type)
                })

        if (name != null)
            field = field.name(name)
        if (description != null)
            field = field.description(description)

        return field
    }

    DslModelItem historyCommunicationField(String type, String name = null, String description = null) {
        DslObject field = (DslObject) communicationField(type, name, description)

        CommunicationField self = this
        field.inputRules.remove('saveCommunicationField')
        field.inputRule(function('saveHistoryCommunicationField'), ctx -> {
            self.saveHistoryCommunication(ctx, type)
        })
        return field
    }

    void saveHistoryCommunication(RuleContext ctx, String type) {
        Map value = (Map) ctx.valueMap
        if (value == null)
            return

        Object text = value.text
        if (text == null)
            return

        MapExt root = ctx.entityMap
        Object eid = ctx.repository.entityId(root)
        String entityId = eid != null ? eid.toString() : null
        Object parentId = normalizeParentId(value.parentId)

        EntityService communicationService = ApplicationEnvironment.applicationContext.getBean('communicationService', EntityService)
        EntityRepository communicationRepository = communicationService.repository

        validateParentCommunication(ctx, entityId, parentId)

        MapExt existing = null
        if (entityId != null) {
            existing = communicationRepository.find(Filters.and(
                    Filters.elemMatch('path', Filters.and(
                            Filters.eq('parentId', entityId),
                            Filters.eq('directParent', true)
                    )),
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
            communicationService.update(existing, ectx -> {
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

        Map communication = [
                parentItem     : entityId,
                note           : noteMap,
                entityClassType: classType,
                parentId       : parentId
        ]
        communicationService.create(communication)
    }

    void saveCommunication(RuleContext ctx, String type) {
        Map value = (Map) ctx.valueMap
        if (value == null)
            return

        Object text = value.text
        if (text == null)
            return

        MapExt root =  ctx.entityMap
        Object eid = ctx.repository.entityId(root)
        String entityId = eid != null ? eid.toString() : null
        Object parentId = normalizeParentId(value.parentId)

        EntityService communicationService = ApplicationEnvironment.applicationContext.getBean('communicationService', EntityService)

        validateParentCommunication(ctx, entityId, parentId)

        Map noteMap = [text: text, type: type]
        if (value.attachments != null)
            noteMap.attachments = NoteAttachmentUtils.copyForNewNote(value.attachments)

        String classType = null
        EntityModel modelBean = ctx.repository.modelBean
        if (modelBean instanceof ClassType)
            classType = ((ClassType) modelBean).getClassType()

        Map communication = [
                parentItem     : entityId,
                note           : noteMap,
                entityClassType: classType,
                parentId       : parentId
        ]
        communicationService.create(communication)
    }

    void resolveCommunicationField(EntityContext ctx, String fieldId) {
        String type = fieldId.substring( 0, fieldId.length() - 4)
        MapExt root = ctx.entityMap
        Object eid = ctx.repository.entityId(root)
        String entityId = eid != null ? eid.toString() : null
        if (entityId == null)
            return

        EntityService communicationService = ApplicationEnvironment.applicationContext.getBean('communicationService', EntityService)
        EntityRepository communicationRepository = communicationService.repository

        MapExt record = communicationRepository.find(Filters.and(
                Filters.elemMatch('path', Filters.and(
                        Filters.eq( 'parentId', entityId),
                        Filters.eq( 'directParent', true))),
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
}

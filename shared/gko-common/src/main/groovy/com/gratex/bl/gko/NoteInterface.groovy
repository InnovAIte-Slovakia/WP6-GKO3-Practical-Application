// Generated/modified by AI Kilo, used model litellm/google/claude-sonnet-4-6
package com.gratex.bl.gko

import com.gratex.bl.interfaces.persistence.EntityRepository
import com.gratex.bl.model.EntityModel
import groovy.transform.CompileStatic
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.stereotype.Component

import static com.gratex.bl.dsl.DslFactory.*

@CompileStatic
@Component
class NoteInterface extends EntityModel {
    @Autowired
    DocFile docFile

    @Autowired
    EntityRepository noteTypeRepository

    @Override
    def init() {
        from(
                object([
                        noteId       : objectId().generated().itemId()
                                .name('Note Id')
                                .description('System-generated unique identifier for this note entry'),
                        text         : json()
                                .name('Text')
                                .description('Rich-text content of this note stored as a structured object (list of content blocks)'),
                        textSearch   : string().internal().calculated().maxLength(4000)
                                .name('Text Search')
                                .description('Flattened plain-text version of the note content, maintained automatically for full-text search indexing'),
                        attachments  : array (
                                from(
                                        docFile.model
                                ).json(false).sub(collection('global.doc.file' ).global(true))
                        ),
                        type         : string().ref(noteTypeRepository).defaultValue('comment').calculated()
                                .name('Type')
                                .description('Classification of this note (e.g. description, comment, solution) defining its purpose and visibility')
                ]).name('Note').description('Rich-text note embedded in project and SLA entities, supporting typed content, full-text search indexing, and automatic history archiving')
        )
        .inputRule(function('extractTextSearch')
                .name('Compute Text Search')
                .description("Extracts plain text from the 'text' JSON field into 'textSearch' for full-text search indexing. Runs whenever 'text' changes."), ctx -> {
            if (!ctx.isChanged('text'))
                return

            def textJson = ctx.valueMap?.text
            if (textJson == null) {
                ctx.valueMap.textSearch = null
                return
            }

            try {
                def content = ((Map) textJson)?.content
                if (content instanceof List) {
                    def parts = ((List) content)
                            .findAll { it instanceof Map && ((Map) it).type == 'text' }
                            .collect { ((Map) it).value as String }
                            .findAll { it }
                    ctx.valueMap.textSearch = parts ? parts.join(' ') : null
                } else {
                    ctx.valueMap.textSearch = null
                }
            } catch (Throwable ignored) {
                ctx.valueMap.textSearch = null
            }
        })
    }

}

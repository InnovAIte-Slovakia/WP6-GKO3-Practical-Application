// Generated/modified by AI Kilo, used model litellm/google/claude-sonnet-4-6
package com.gratex.bl.gko

import com.gratex.bl.interfaces.persistence.EntityRepository
import com.gratex.bl.model.Entity
import com.gratex.bl.model.EntityModel
import groovy.transform.CompileStatic
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.context.annotation.Lazy
import org.springframework.stereotype.Component
import com.gratex.bl.model.EventInterface

import static com.gratex.bl.dsl.DslFactory.*

@CompileStatic
@Component
class CommentModel extends EntityModel implements ClassType {
    @Autowired
    Entity entity

    @Autowired
    NoteInterface noteInterface

    @Autowired
    EventInterface eventInterface

    @Autowired
    @Lazy
    EntityRepository projectItemRepository

    @Autowired
    @Lazy
    EntityRepository requestItemRepository

    @Autowired
    @Lazy
    EntityRepository isoItemRepository

    @Override
    def init() {
        from(
                entity.model,
                eventInterface.model,
                object([
                        commentId       : objectId().generated().entityId().createIndex(true)// .itemId(),
                                .name('Comment Id')
                                .description('System-generated unique identifier for this comment record (primary key)'),
                        note             : noteInterface.model
                                .name('Note')
                                .description('The note content snapshot archived by this comment, including text and type'),
                        entityId         : string().required().parentRef().parentIdName('code').calculated()
                                .name('Entity Id')
                                .description('Identifier of the parent entity (project item, request item, or ISO item) this comment belongs to'),
                        entityClassType : string().calculated()
                            .name('Entity Class Type')
                            .description("Class type of the entity this comment belongs to (e.g. PRJ, TSK, BUG, SBUG, BRQ, AUD)"),
                        parentId : objectId()   // reference to parent comment (for replies)
                                .name('Parent Comment Id')
                                .description('Reference to the parent comment when this entry is a reply in a threaded discussion'),
                ]),
        ).json(false)
    }

    @Override
    String getClassType() { 'CMT' }
}

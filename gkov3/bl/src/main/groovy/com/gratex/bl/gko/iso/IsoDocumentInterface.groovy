package com.gratex.bl.gko.iso

import com.gratex.bl.dsl.DslObject
import com.gratex.bl.gko.CommentField
import com.gratex.bl.gko.CommentModel
import com.gratex.bl.gko.MigrationInterface
import com.gratex.bl.gko.NoteInterface
import com.gratex.bl.interfaces.persistence.EntityRepository
import com.gratex.bl.model.BaseHistoryStructure
import com.gratex.bl.model.EntityModel
import com.gratex.bl.model.EventInterface
import com.gratex.bl.workflow.model.WorkflowInterface
import groovy.transform.CompileStatic
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.context.annotation.Lazy
import org.springframework.stereotype.Component

import static com.gratex.bl.dsl.DslFactory.*

/**
 * Base interface for ISO-related documents (Audit, Finding, Incident, ISM Document, Resulting Action, ...).
 *
 * Old ISO project used IsoDocument -> GkoBasicDocument with name/comments/source.
 * In the new GKO DSL we keep a minimal common shape and let concrete models extend it.
 */
@CompileStatic
@Component
class IsoDocumentInterface extends EntityModel implements CommentField {

    @Autowired
    EntityModel coreEntity

    @Autowired
    WorkflowInterface workflowInterface

    @Autowired
    NoteInterface noteModel

    @Autowired(required = false)
    EntityRepository sourceRepository

    @Autowired
    EventInterface eventInterface

    @Autowired
    MigrationInterface migrationInterface

    @Autowired
    CommentModel commentModel

    @Autowired
    BaseHistoryStructure baseHistoryStructure

    @Autowired @Lazy
    EntityRepository entitiesStatesRepository

    DslObject historyModel() {
        DslObject eh = baseHistoryStructure.historyStructure().json(false)
        eh.properties([
                state : string().ref(entitiesStatesRepository,false)
        ])
        //overwriting global history object to use sub collection
        eh.sub ( collection('history').global(false).lazyLoad())
    }

    @Override
    def init() {
        def base = object([
                _history : array(historyModel()).skipHistory().calculated().internal()
                        .projectionExclude() //optimization for lists where only adding to tail is allowed
                        .framework(),
                name            : string().resolve(),
                descriptionNote : historyCommentField('description', 'Description', 'Free-text note attached to this project entity, previous values are archived as history'),
                commentNote: commentField('comment', 'Comment', 'Free-text note attached to this project entity')
        ])

        from(eventInterface.model, coreEntity.model, workflowInterface.model, migrationInterface.model, base)
                .json(false)
                .readRule(function('resolveFields'), ctx -> {
                    if (!ctx.isFind()) {
                        resolveCommentField(ctx, 'descriptionNote', 'description')
                    }
                })
    }
}

// Generated/modified by AI Kilo Code 7.4.22-gratex-016, used model google/claude-sonnet-5-5
package com.gratex.bl.gko

import com.gratex.bl.context.ReadContext
import com.gratex.bl.dsl.DslObject
import com.gratex.bl.gko.security.UserProjectSecurity
import com.gratex.bl.gko.security.UserProjectSecurityCache
import com.gratex.bl.gko.validation.DateValidationUtils
import com.gratex.bl.interfaces.EntityContext
import com.gratex.bl.interfaces.persistence.EntityRepository
import com.gratex.bl.model.BaseHistoryStructure
import com.gratex.bl.model.EntityModel
import com.gratex.bl.model.HistoryInterface
import com.gratex.bl.object.ListExt
import com.gratex.bl.object.MapExt
import com.gratex.bl.workflow.model.WorkflowInterface
import groovy.transform.CompileStatic
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.context.annotation.Lazy
import org.springframework.stereotype.Component

import static com.gratex.bl.dsl.DslFactory.*

@CompileStatic
@Component
class ProjectEntityInterface extends EntityModel implements CommunicationField {

    @Autowired
    BaseHistoryStructure baseHistoryStructure

    @Autowired
    MigrationInterface migrationInterface

    @Autowired
    WorkflowInterface workflowInterface

    @Autowired
    ProjectItemInterface projectItemInterface

    @Autowired
    CommunicationModel communicationModel

    @Lazy @Autowired
    EntityRepository projectRepository

    @Autowired @Lazy
    UserProjectSecurityCache userProjectSecurityCache

    @Autowired @Lazy
    EntityRepository entitiesStatesRepository


//
//    Collection<MapExt> getParentProjects(EntityContext ctx) {
//        Collection<String> projectCodes = ProjectItemInterface.projectsFromPath(ctx)
//        Collection<MapExt> projects = projectCodes ? projectRepository.getByEntityIds (projectCodes) : []
//
//        String classType = ((ClassTypeHierarchy) ctx.repository.modelBean).getClassType()
//        if (classType == 'PRJ')
//            projects.add(ctx.entityMap)
//
//        return projects
//    }

    DslObject historyModel() {
        DslObject eh = baseHistoryStructure.historyStructure().json(false)
        eh.properties([
                state : string().ref(entitiesStatesRepository,false),
                parentProject : string().ref(projectRepository,false).parentRef()
        ])
        //overwriting global history object to use sub collection
        eh.sub ( collection('history').global(false).lazyLoad())
    }

    @Override
    def init() {
        from( workflowInterface.model, projectItemInterface.model, migrationInterface.model,
                object([
                        _history : array(historyModel()).skipHistory().calculated().internal()
                                .projectionExclude() //optimization for lists where only adding to tail is allowed
                                .framework(),
                        startDate : date().description("Planned start date of the project entity"),
                        dueDate   : date().description("Planned due date by which the project entity should be completed").createIndex(),
                        commentNote: communicationField('comment', 'Comment', 'Free-text note attached to this project entity'),
                        descriptionNote : historyCommunicationField('description', 'Description')
                ])
        ).json(false).description("Base interface for all project entity types (tasks, bugs, etc.), composing workflow, project item, and migration models with date fields and project membership token predicates")
                .inputRule(function('validateDateRange').description('Validates that date fields are within reasonable range (not too far in future or past)'), ctx -> {
                    DateValidationUtils.validateDateRangePerField(ctx, [
                        startDate: [maxYearsInFuture: 5, minYearsBack: 5]
                    ])
                })
                .inputRule(function('validateDueDateAfterStartDate').description('Validates that dueDate is not before startDate'), ctx -> {
                    DateValidationUtils.validateDueDateAfterStartDate(ctx, 'startDate', 'dueDate')
                })
                .tokenPredicate(function('@projectMember').description("Token predicate that grants access when the current user is a member of any parent project in the entity's path hierarchy"),ctx -> {
            // check solver

            userProjectSecurityCache.isCurrentUserMember(ctx)
        }).tokenPredicate(function('@projectAdmin').description("Token predicate that grants access when the current user is an admin member of any parent project in the entity's path hierarchy"),ctx -> {
            // check solver

            userProjectSecurityCache.hasCurrentUserRole(ctx, UserProjectSecurity.ADMIN)
        }).tokenPredicate(function('@projectApprover').description("Token predicate that grants access when the current user is an approver member of any parent project in the entity's path hierarchy"),ctx -> {
            userProjectSecurityCache.hasCurrentUserRole(ctx, UserProjectSecurity.APPROVER)
        }).tokenPredicate(function('@rankingEditor').description("Token predicate that grants access when the current user is an admin, approver, or analyst member of any parent project in the entity's path hierarchy"),ctx -> {
            userProjectSecurityCache.hasCurrentUserAnyRole(ctx, UserProjectSecurity.ADMIN, UserProjectSecurity.APPROVER, UserProjectSecurity.ANALYST)
        }).readRule('readAllHistoryCommunicationField', ctx -> {
            if (!ctx.isFind()) {
                for (entry in ctx.repository.model().objectProperties) {
                    if (entry.key.endsWith('Note')) {
                        DslObject noteModel = entry.value.asObject()
                        if (noteModel.inputRules.containsKey('saveHistoryCommunicationField')) {
                            resolveCommunicationField(ctx, entry.key)
                        }

                    }
                }
            }
        })
    }
}

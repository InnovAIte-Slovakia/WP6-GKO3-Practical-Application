// Generated/modified by AI Kilo Code 7.8.27, used model litellm/deepseek-v4.1-flash
package com.gratex.bl.gko

import com.gratex.bl.dsl.DslCopyFlag
import com.gratex.bl.dsl.DslObject
import com.gratex.bl.interfaces.persistence.EntityRepository
import com.gratex.bl.model.EntityModel
import groovy.transform.CompileStatic
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.context.annotation.Lazy
import org.springframework.stereotype.Component

import static com.gratex.bl.dsl.DslFactory.*

/**
 * Model with common attributes of all project items. Serves as a common read only/calculated data source when query is needed across project items of different types.
 */
@CompileStatic
@Component
class ProjectItemModel extends EntityModel {

    @Autowired @Lazy
    ProjectItemInterface projectItemInterface

    @Autowired @Lazy
    EntityRepository allEntitiesStatesRepository

    @Override
    def init() {
        DslObject result = from(projectItemInterface.model.override('name', prop -> prop.required(false)),
                object([
                        classType: string().required()
                            .description("The class type discriminator identifying the kind of project item (e.g. PRJ for project, TSK for task, BUG for bug, MIL for milestone)."),

                        startDate : date()
                            .description("The planned start date of the project item."),
                        dueDate   : date()
                            .description("The planned due (deadline) date of the project item."),

                        workflow : object([
                                context   : string().ref(allEntitiesStatesRepository)
                                        .name('Workflow State Context')
                                        .description('Stored <workflowId>-<state> code resolved against the AllEntitiesStates catalogue, providing the exact workflow state name and color'),
                                workflowId: string()
                                        .name('Workflow Id')
                                        .description('Identifier of the workflow the project item is currently running in'),
                                state     : string()
                                        .name('Workflow State')
                                        .description('Current workflow state of the project item')
                        ]).name('Workflow')
                                .description('Current workflow identification and state of the project item')
                ])
        ).json(false)
                .description("Read-only cross-type model exposing common attributes of all project hierarchy items. Used for queries that span multiple project item types (projects, tasks, bugs, milestones). Init and save rules are cleared - this model is not used for write operations.")

        result = result.include([
                '_meta',
                '_revision',
                'code',
                'name',
                'work.totalWorkHours',
                'parentProject',
                'parentMilestone',
                'parentSlaRequest',
                'classType',
                'startDate',
                'dueDate',
                'workflow'
        ]).json(false)

        result.initRules?.clear()
        result.inputRules?.clear()
        result.saveRules?.clear()

        result.properties([
                'path' : array( projectItemInterface.model.pathItems('path').asObject().copy(DslCopyFlag.Properties)
                        .sub(collection('project.item.path').global().view() )),
        ])

        return result
    }
}

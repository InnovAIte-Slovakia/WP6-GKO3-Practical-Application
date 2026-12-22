// Generated/modified by AI Kilo, used model litellm/google/claude-sonnet-4-6
package com.gratex.bl.gko


import com.gratex.bl.CommonValidationExceptions
import com.gratex.bl.exception.FrameworkException
import com.gratex.bl.interfaces.EntityContext
import com.gratex.bl.interfaces.persistence.EntityRepository
import com.gratex.bl.model.WorkflowModel
import com.gratex.bl.object.MapExt
import com.mongodb.client.model.Filters
import groovy.transform.CompileStatic
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.stereotype.Component

import static com.gratex.bl.dsl.DslFactory.*

@CompileStatic
@Component
class ProjectWorkflow extends WorkflowModel {

    @Autowired
    ProjectModel projectModel

    @Autowired(required = false)
    EntityRepository taskRepository

    static final List<String> OPEN_TASK_STATES = ['initial', 'inProgress', 'testing']

    static final String REQUIRE_NO_OPEN_TASKS_DESCRIPTION = '''\
A project can be closed only when none of its tasks is in the initial, inProgress or testing state.
Otherwise the transition is rejected with HTTP 400 and the codes of the open tasks.'''

    void checkNoOpenTasks(EntityContext ctx) {
        String projectCode = (String) ctx.valueMap.get('code')
        if (!projectCode || taskRepository == null) {
            return
        }

        List<MapExt> openTasks = taskRepository.find(Filters.and(
                Filters.eq('parentProject', projectCode),
                Filters.in('workflow.state', OPEN_TASK_STATES)))
                .securityFilter(false)
                .toArray()

        if (openTasks) {
            String codes = openTasks.collect { MapExt task -> task.string('code') }.join(', ')
            throw new FrameworkException(CommonValidationExceptions.PROJECT_HAS_OPEN_TASKS, null, null, codes)
        }
    }

    @Override
    def init() {
        return workflow()
                .name('Project')
                .description('Manages the lifecycle of a project from active development through a supported maintenance phase to closure')
                .start(action()
                        .name('Start')
                        .description('Entry point; creates the project and immediately places it in the in-progress state')
                        .state('inProgress'))
                .model(projectModel.model)
                .states([
                inProgress: state()
                        .name(Dictionary.get('projectWorkflow.inProgress'))
                        .description('Active development phase; tasks and SLA items are being actively worked on')
                        .color('state', 'orange-700')
                        .actions([
                        update    : action().internal().model(projectModel.model)
                                .name('Update')
                                .description('Update project details'),
                        toSupported: action().state('supported')
                                .name('To Supported')
                                .description('Transition the project to the supported maintenance phase'),
                        close     : action().state('closed')
                                .name('Close')
                                .description('Close the project permanently')
                                .rule(function('requireNoOpenTasks')
                                        .name('Require No Open Tasks')
                                        .description(REQUIRE_NO_OPEN_TASKS_DESCRIPTION), { EntityContext ctx ->
                                    checkNoOpenTasks(ctx)
                                })
                ]),
                supported: state()
                        .name(Dictionary.get('projectWorkflow.supported'))
                        .description('Project is in a maintenance/support phase after initial delivery')
                        .color('state', 'deep-orange-700')
                        .actions([
                        update: action().internal().model(projectModel.model)
                                .name('Update')
                                .description('Update project details in supported state'),
                        close : action().state('closed')
                                .name('Close')
                                .description('Close the project')
                                .rule(function('requireNoOpenTasks')
                                        .name('Require No Open Tasks')
                                        .description(REQUIRE_NO_OPEN_TASKS_DESCRIPTION), { EntityContext ctx ->
                                    checkNoOpenTasks(ctx)
                                })
                ]),
                closed: state()
                        .name(Dictionary.get('projectWorkflow.closed'))
                        .description('Project is closed; no further active work is planned')
                        .color('state', 'light-blue-400')
                        .actions([
                        update: action().internal().model(projectModel.model)
                                .name('Update')
                                .description('Allow minor corrections to the closed project record')
                ])
                ])
    }
}

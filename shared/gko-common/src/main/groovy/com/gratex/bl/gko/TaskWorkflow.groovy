// Generated/modified by AI Kilo Code 7.8.40, used model litellm/google/claude-haiku-5-5
package com.gratex.bl.gko

import com.gratex.bl.dsl.DslAction
import com.gratex.bl.dsl.DslObject
import com.gratex.bl.dsl.DslProperty
import com.gratex.bl.dsl.DslWorkflow
import com.gratex.bl.gko.security.UserProjectSecurityCache
import com.gratex.bl.interfaces.EntityContext
import com.gratex.bl.interfaces.http.JsonSchemaGenerator
import com.gratex.bl.interfaces.persistence.EntityRepository
import com.gratex.bl.interfaces.service.EntityService
import com.gratex.bl.interfaces.service.UpdateOptions
import com.gratex.bl.model.WorkflowModel
import com.gratex.bl.object.MapExt
import groovy.transform.CompileStatic
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.context.annotation.Lazy
import org.springframework.stereotype.Component
import org.springframework.util.Assert

import static com.gratex.bl.dsl.DslFactory.*

@CompileStatic
@Component
class TaskWorkflow extends WorkflowModel {
    @Autowired
    TaskModel taskModel

    @Autowired @Lazy
    EntityRepository projectItemRepository

    @Autowired @Lazy
    UserProjectSecurityCache userProjectSecurityCache
//
//    DslObject waitingModel() {
//        return from(taskModel.model.include(['waitingFor', 'reasonToWaitNote', '_revision']).override('waitingFor',  prop ->
//                (prop as DslProperty).required()
//        ), object(['waitingFor' : string().required()]))
//                .json(false).schemaType(JsonSchemaGenerator.SchemaType.create)
//    }

    void setDefaultSolver(EntityContext ctx) {
        if ( ctx.entityMap.containsKey('solver')) {
            return
        }
        String user = ctx.transactionContext.currentUser
        if (userProjectSecurityCache.isMember(ctx, user)) {
            ctx.entityMap.solver = user
        }
    }

    @Override
    def init() {
     //   DslObject waitingForModel = waitingModel()

        DslWorkflow workflow = workflow()
                .name('Task')
                .description('Manages the full task lifecycle from initial creation through in-progress work, optional testing and approval, waiting, and cancellation states, with role-based access control')
                .start(action().model(taskModel.model)
                        .name('Start')
                        .description('Entry point; creates the task and places it in the initial state awaiting a solver to start work')
                        .state("initial").allow(['@projectMember', 'pm#office' ])
                        .denyWriteAll( ['waitingFor', 'progress','reasonToWaitNote']),
                )
                .serviceModel(taskModel.model)
                .states([
                        initial   : state()
                                .name(Dictionary.get('taskWorkflow.initial'))
                                .description('Task created and assigned; waiting for a solver to start work')
                                .color('state', 'yellow-700')
                                .actions([
                                        update   : action().internal().model(taskModel.model)
                                                .name('Update')
                                                .description('Edit task details in the initial state'),
                                        startWork: action().state('inProgress')
                                                .allow(['@solver', '@approver', '@analyst', '@projectAdmin', 'pm#office' ])
                                                .name('Start Work')

                                                .description('Solver begins active work on the task; if no solver is set, the current user is assigned automatically')
                                                .rule(function('defaultSolver')
                                                        .name('Set Default Solver')
                                                        .description('If no solver is explicitly set on the task, assigns the current user as the solver provided they are a member of the parent project'), ctx -> {
                                                    setDefaultSolver(ctx)
                                                }),
                                        cancel   : action().state('canceled').allow(['@approver', '@analyst', '@projectAdmin', 'pm#office' ])
                                                .name('Cancel')
                                                .description('Cancel the task from the initial state'),
                                        complete : action().state('completed')
                                                .optional(['workTimeNote'])
                                                .required(['solutionNote', 'work', 'approver'])
                                                .allow(['@solver', '@approver', '@analyst', '@projectAdmin', 'pm#office' ])
                                                .name('Complete')
                                                .description('Mark the task as completed directly from the initial state without starting active work')
                                                .rule(function('setCompleted')
                                                        .name('Set Completed')
                                                        .description('Sets the task progress field to 1.0 (100%) when the task is marked as completed'), ctx -> {
                                                    ctx.entityMap.progress = 1G
                                                    setDefaultSolver(ctx)
                                                }),
                                        wait     : action().state('waiting')
                                                .transition(['waitingFor', 'reasonToWaitNote'])
                                                .allow(['@solver', '@approver', '@analyst', '@projectAdmin', 'pm#office' ])
                                                .name('Wait')
                                                .description('Block the task and record a reason for waiting; requires the waitingFor field to be filled and allows the reason to be entered in reasonToWaitNote'),
                                ]),
                        inProgress: state()
                                .name(Dictionary.get('taskWorkflow.inProgress'))
                                .description('Solver is actively working on the task')
                                .color('state', 'orange-700')
                                .actions([
                                        update       : action().internal().model(taskModel.model)
                                                .name('Update')
                                                .description('Edit task details while the task is in progress'),
                                        forTesting   : action().state('testing')
                                                .required(['tester'])
                                                .allow(['@solver', '@approver', '@analyst', '@projectAdmin', 'pm#office' ])
                                                .name('For Testing')
                                                .description('Hand the completed work off to the tester for review'),
                                        complete     : action().state('completed')
                                                .optional(['workTimeNote'])
                                                .required(['solutionNote','work','approver'])
                                                .allow(['@solver', '@approver', '@analyst', '@projectAdmin', 'pm#office' ])
                                                .name('Complete')

                                                .description('Mark the task as completed and set progress to 100%')
                                                .rule(function('setCompleted')
                                                        .name('Set Completed')
                                                        .description('Sets the task progress field to 1.0 (100%) when the task is marked as completed'), ctx -> {
                                                    ctx.entityMap.progress = 1G
                                                }),
                                        wait         : action().state('waiting')
                                                .transition(['waitingFor', 'reasonToWaitNote'])
                                                .allow(['@solver', '@approver', '@analyst', '@projectAdmin', 'pm#office' ])
                                                .name('Wait')
                                                .description('Block the task and record a reason for waiting; requires the waitingFor field to be filled and allows the reason to be entered in reasonToWaitNote'),
                                        backToInitial: action().state('initial').allow(['@solver', '@approver', '@analyst', '@projectAdmin', 'pm#office' ])
                                                .name('Back To Initial')
                                                .description('Return the task to the initial state, for example if it was started prematurely'),
                                        cancel       : action().state('canceled').allow(['@approver', '@analyst', '@projectAdmin', 'pm#office' ])
                                                .name('Cancel')
                                                .description('Cancel the task while it is in progress'),
                                ]),
                        waiting   : state()
                                .name(Dictionary.get('taskWorkflow.waiting'))
                                .description('Task is blocked and waiting for an external dependency or input before work can resume')
                                .color('state', 'deep-orange-700')
                                .actions([
                                update   : action().internal().model(taskModel.model)
                                        .name('Update')
                                        .description('Edit task details while it is in the waiting state'),
                                backToWork: action().state('inProgress').allow(['@solver', '@approver', '@analyst', '@projectAdmin', 'pm#office' ])
                                        .name('Back To Work')
                                        .description('Resume active work on the task; clears the waitingFor field')
                                        .rule(function('defaultSolver')
                                                .name('Set Default Solver')
                                                .description('If no solver is explicitly set on the task, assigns the current user as the solver provided they are a member of the parent project'), ctx -> {
                                            setDefaultSolver(ctx)
                                        })
                                        .rule(function('clearWaitingFor')
                                                .name('Clear Waiting For')
                                                .description('Removes the waitingFor field from the task entity when the task resumes active work from the waiting state'), ctx -> ctx.entityMap.remove('waitingFor')),
                                cancel    : action().state('canceled').allow(['@approver', '@analyst', '@projectAdmin', 'pm#office' ])
                                        .name('Cancel')
                                        .description('Cancel the task while it is blocked in the waiting state'),
                        ]),
                        completed : state()
                                .name(Dictionary.get('taskWorkflow.completed'))
                                .description('Solver has completed the work; awaiting tester review or approver sign-off')
                                .color('state', 'light-blue-400')
                                .actions([
                                update    : action().internal().model(taskModel.model)
                                        .name('Update')
                                        .description('Edit task details in the completed state')
                                        .denyWriteAll( ['progress']),
                                forTesting: action().state('testing').required(['tester'])
                                        .allow(['@solver', '@approver', '@analyst', '@projectAdmin', 'pm#office' ])
                                        .name('For Testing')
                                        .description('Send the completed task to the tester for formal review'),
                                backToWork: action().state('inProgress').allow(['@tester', '@solver', '@approver', '@analyst', '@projectAdmin', 'pm#office' ])
                                        .name('Back To Work')
                                        .description('Return the task to in-progress for further work, for example after a review reveals additional changes are needed'),
                                approve   : action().state('approved').allow(['@tester', '@approver', '@analyst', '@projectAdmin', 'pm#office' ])
                                        .name('Approve')
                                        .description('Approve the completed task, confirming the work meets acceptance criteria').rule('syncSlaItem', ctx -> {
                                    String taskType = ctx.entityMap.string('taskType')
                                    if ( ctx.entityMap.parentSlaRequest && taskType in ['sdp','impl','appraisal']) {

                                        MapExt slaItem = projectItemRepository.getByEntityId(ctx.entityMap.parentSlaRequest)
                                        Assert.notNull(slaItem, 'Sla item is empty')
                                        EntityService service = ProjectItemInterface.getServiceByClassType(slaItem.string('classType'))
                                        MapExt slaRequest = service.repository.getByEntityId(slaItem.code)
                                        Assert.notNull(slaRequest, 'Sla request is empty')

                                        ctx.transactionContext.withUser(null, user -> {
                                            if (taskType == 'impl' && slaRequest.string('workflow.state') == 'solutionInProgress')
                                                service.update(slaRequest, new UpdateOptions('toSolved'))

                                            if (taskType == 'sdp' && slaRequest.string('workflow.state') == 'proposalInProgress')
                                                service.update(slaRequest, new UpdateOptions('finishProposal'))

                                            if (taskType == 'appraisal' && slaRequest.string('workflow.state') == 'appraisalInProgress')
                                                service.update(slaRequest, new UpdateOptions('appraisalFinish'))
                                        })
                                    }
                                }),
                                cancel    : action().state('canceled').allow(['@approver', '@analyst', '@projectAdmin', 'pm#office' ])
                                        .name('Cancel')
                                        .description('Cancel the task'),
                        ]),
                        testing  : state()
                                .name(Dictionary.get('taskWorkflow.testing'))
                                .description('Task is under active testing by the designated tester')
                                .color('state', 'teal-400')
                                .actions([
                                update   : action().internal().model(taskModel.model)
                                        .name('Update')
                                        .description('Edit task details while it is under testing')
                                        .denyWriteAll( ['progress']),
                                backToWork: action().state('inProgress').allow(['@tester', '@solver', '@approver', '@analyst', '@projectAdmin', 'pm#office' ])
                                        .name('Back To Work')
                                        .description('Return the task to in-progress after testing reveals defects or incomplete work'),
                                complete : action().state('completed')
                                        .optional(['workTimeNote'])
                                        .required(['solutionNote','approver','work'])
                                        .allow(['@tester', '@solver', '@approver', '@analyst', '@projectAdmin', 'pm#office' ])
                                        .name('Complete')
                                        .description('Mark the task as completed after successful testing')
                                        .rule(function('setCompleted')
                                                .name('Set Completed')
                                                .description('Sets the task progress field to 1.0 (100%) when the task is marked as completed'), ctx -> {
                                            ctx.entityMap.progress = 1G
                                        }),
                                cancel    : action().state('canceled').allow(['@approver', '@analyst', '@projectAdmin', 'pm#office' ])
                                        .name('Cancel')
                                        .description('Cancel the task'),
                        ]),
                        approved  : state()
                                .name(Dictionary.get('taskWorkflow.approved'))
                                .description('Task has been approved after testing; the work is fully accepted')
                                .color('state', 'green-600')
                                .actions([
                                update   : action().internal().model(taskModel.model)
                                        .name('Update')
                                        .description('Edit task details in the approved state'),
                                restartWork: action().state('inProgress').allow(['@tester', '@solver', '@approver', '@analyst', '@projectAdmin', 'pm#office' ])
                                        .name('Restart Work')
                                        .description('Reopen the approved task and return it to in-progress if new issues are discovered'),
                        ]),
                        canceled  : state()
                                .name(Dictionary.get('taskWorkflow.canceled'))
                                .description('Task has been canceled; it can be restarted by the solver or approver if needed')
                                .color('state', 'gray-600')
                                .actions([
                                update   : action().internal().model(taskModel.model)
                                                .name('Update')
                                                .description('Edit task details in the approved state'),
                                restartWork: action().state('inProgress').allow(['@solver', '@approver', '@analyst', '@projectAdmin', 'pm#office' ])
                                        .name('Restart Work')
                                        .description('Reopen the canceled task and resume active work'),
                        ])
                ])


        List<String> specialAccess = ['solver', 'tester', 'analyst', 'approver','taskPriority','ranking', 'dueDate', 'parentMilestone']
        List<String> transitionProps = ['waitingFor','reasonToWaitNote']
        Set<String> editable = taskModel.model.getEditableProperties()
        editable.removeAll(transitionProps)
        editable.removeAll(specialAccess)
        editable.removeAll(['controllingItems'])

        for ( entry in workflow.states ) {
            DslAction action = entry.value.actions.get('update')
            if (!action)
                continue

            if ( !(entry.key in ['canceled', 'approved']))
                    action
                        .allowWrite(['customerInternalSlaId'],
                                    ['@projectAdmin', 'pm#office'] )
                        .allowWrite(specialAccess,
                                ['@projectAdmin', '@projectApprover', '@approver', '@analyst', 'pm#office'] )
                        .allowWrite(editable,
                                ['@projectMember', 'pm#office' ] )
                        .allowWrite(['solver', 'tester'], ['@solver'] )
                        .allowWrite([ 'tester'], ['@tester'] )
                        .denyWrite( ['parentItem', 'taskType','customerInternalSlaId','taskPriority'], ['@slaRequestTask'])
            else {
                if (action)  action.allowWrite(['commentNote'], ['@projectMember', 'pm#office' ])
                // Project admins may change the milestone of an approved/canceled task
                if (action && entry.key == 'approved')  action.allowWrite(['parentMilestone'], ['@projectAdmin'])
            }

            action.allowWrite(['controllingItems'], [ 'pm#controlling', 'pm#office'])
        }

        return workflow
    }

}


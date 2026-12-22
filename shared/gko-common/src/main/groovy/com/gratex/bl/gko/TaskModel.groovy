// Generated/modified by AI Kilo Code 7.4.22-gratex-016, used model google/claude-sonnet-5-5
package com.gratex.bl.gko

import com.gratex.bl.gko.security.UserProjectSecurity
import com.gratex.bl.gko.security.UserProjectSecurityCache
import com.gratex.bl.interfaces.persistence.EntityRepository
import com.gratex.bl.model.EntityModel
import groovy.transform.CompileStatic
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.context.annotation.Lazy
import org.springframework.stereotype.Component

import static com.gratex.bl.dsl.DslFactory.*

@CompileStatic
@Component
class TaskModel extends EntityModel implements ClassTypeHierarchy, CommunicationField, WorkItemField {

    @Autowired
    TaskItemInterface taskItemInterface

    @Autowired
    CommunicationModel communicationModel

    @Autowired
    WorkItemModel workItemModel

    @Autowired
    EntityRepository projectPriorityRepository, taskPriorityRepository,taskCategoryRepository,taskTypeRepository, waitReasonTypeRepository

    @Autowired
    EntityRepository gkoUserInfoRepository

    @Autowired @Lazy
    UserProjectSecurityCache userProjectSecurityCache

    @Override
    def init() {
        from(taskItemInterface.model,
                object(
                        approver             : string().ref(reference(gkoUserInfoRepository)
                                .predicate('checkMemberRoleApprover', ctx ->{
                            return userProjectSecurityCache.hasRole(ctx, ctx.getRefEntityId(), UserProjectSecurity.APPROVER) ||
                                    userProjectSecurityCache.hasRole(ctx, ctx.getRefEntityId(), UserProjectSecurity.ADMIN)
                        })).createIndex()
                                .description("User responsible for approving the task. References the user info code table."),
                        tester               : string().ref(reference(gkoUserInfoRepository)
                                .predicate('checkProjectMember', ctx -> {
                                    return userProjectSecurityCache.isMember(ctx, ctx.getRefEntityId())
                                })).createIndex()
                                .description("User responsible for testing the task. References the user info code table."),
                        solver               : string().ref(reference(gkoUserInfoRepository)
                                .predicate('checkProjectMember', ctx -> {
                                    return userProjectSecurityCache.isMember(ctx, ctx.getRefEntityId())
                                })).createIndex()
                                .description("User responsible for solving/implementing the task. References the user info code table."),
                        analyst               : string().ref(reference(gkoUserInfoRepository)
                                .predicate('checkProjectMember', ctx -> {
                                    return userProjectSecurityCache.isMember(ctx, ctx.getRefEntityId())
                                })).createIndex()
                                .description("User responsible for analysing the task requirements. References the user info code table."),
                        taskType             : string().ref(taskTypeRepository).required()
                                .description("The type of the task (e.g. feature, bug, change request). References the task type code table."),
                        progress: decimal().minimum(0).maximum(1)
                                .description("Completion progress of the task expressed as percentage fraction"),
                        category             : string().ref(taskCategoryRepository)
                                .description("The category grouping this task belongs to. References the task category code table."),

                        taskPriority             : string().ref(taskPriorityRepository).required()
                                .description("Internal priority of the task as defined by the project team. References the project priority code table."),
                        customerSlaId                    : string().calculated()
                                .description("External SLA identifier assigned by the customer for cross-referencing with the customer's own tracking system."),

                        customerNote    : communicationField('customerCommunication', 'Customer'),
                        testCaseNote    : historyCommunicationField('testCase', 'Test Case'),
                        reasonToWaitNote: communicationField('reasonToWait', 'Reason to Wait'),
                        waitingFor           : string().ref(waitReasonTypeRepository)
                                .description("Reason why the task is currently blocked or waiting. References the wait reason type code table."),
                        commitNote      : workItemField('commit', 'Commit'),
                        workTimeNote    : workItemField('workTime', 'Work Time'),

                ).name('Task')
                        .description('Represents a unit of work in the project hierarchy (classType TSK), capturing implementation, testing, and analysis assignments with note fields for note, customer, solution, and test case')
                        .defaultValues {ctx-> {
                            ctx.entity.put("taskPriority", "high")
                            ctx.entity.put("taskType", "impl")
                        }}

        ).json(false)
        .tokenPredicate(function('@slaRequestTask'), ctx -> {
            return ctx.original.parentSlaRequest != null
        })
                .tokenPredicate(function('@solver').description("Evaluates to true when the currently authenticated user is the solver assigned to this task."), ctx -> {
                    ctx.entityMap.solver == ctx.transactionContext.currentUser
                })
                .tokenPredicate(function('@approver').description("Evaluates to true when the currently authenticated user is the approver assigned to this task."), ctx -> {
                    ctx.entityMap.approver == ctx.transactionContext.currentUser
                })
                .tokenPredicate(function('@tester').description("Evaluates to true when the currently authenticated user is the tester assigned to this task."), ctx -> {
                    ctx.entityMap.tester == ctx.transactionContext.currentUser
                })
                .tokenPredicate(function('@analyst').description("Evaluates to true when the currently authenticated user is the analyst assigned to this task."), ctx -> {
                    ctx.entityMap.analyst == ctx.transactionContext.currentUser
                })
                .inputRule(function('checkProjectMembers').description('''Task assignees must be members of the parent project
'''), ctx -> {
                    Map<String, String> assignmentFields = [
                            approver: 'Approver',
                            tester  : 'Tester',
                            solver  : 'Solver',
                            analyst : 'Analyst'
                    ]

                    assignmentFields.each { String field, String label ->
                        String user = ctx.entityMap.string(field)
                        if (user != null && !userProjectSecurityCache.isMember(ctx, user))
                            ctx.error("${label} must be a project member")
                    }
                })
    }

    @Override
    String getClassType() {
        return 'TSK'
    }

    @Override
    List<String> getParentClassTypes() {
        return ['TSK', 'PRJ', 'SBUG', 'SCHR', 'SSUP']
    }
}
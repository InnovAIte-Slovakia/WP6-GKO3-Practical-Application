package com.gratex.bl.gko

import com.gratex.bl.interfaces.EntityContext
import com.gratex.bl.interfaces.persistence.EntityRepository
import com.gratex.bl.interfaces.service.EntityService
import com.gratex.bl.interfaces.service.UpdateOptions
import com.gratex.bl.model.WorkflowModel
import com.gratex.bl.object.MapExt
import com.mongodb.client.model.Filters
import com.mongodb.client.model.Sorts
import groovy.transform.CompileStatic
import org.springframework.beans.factory.annotation.Autowired

@CompileStatic
abstract class SlaRequestTaskIntegration extends WorkflowModel {

    @Autowired
    EntityRepository projectRepository, projectPriorityRepository

    @Autowired
    EntityService taskService

    protected void createTask(EntityContext ctx, String taskType) {

        MapExt project = projectRepository.getByEntityId(ctx.entityMap.parentProject)

        if ( ((List<String>)project.get('applicationFeatures') )?.contains('gko-task-synchro-off'))
            return

        ctx.transactionContext.withUser(null, user -> {
            String slaCode = ctx.entity.code
            String customerPriority = ctx.entityMap.customerPriority
            MapExt priority = projectPriorityRepository.getByEntityId(customerPriority)
            boolean isImplTask = taskType == 'impl'
            Map task = [
                    name        :  ctx.entity.name,
                    parentMilestone        :  ctx.entity.parentMilestone,
                    solver      :  isImplTask?ctx.entity.solver:ctx.entity.domainExpert,
                    approver      :  isImplTask?ctx.entity.domainExpert:null,
                    customerSlaId      :  ctx.entity.customerSlaId,
                    parentItem  : slaCode,
                    taskType    : taskType,
                    taskPriority: priority?.taskPriority,  //calculate taskPriority from customerPriority
                    descriptionNote        : ctx.entity.descriptionNote
            ]
            taskService.create(task)
        })

    }


    protected void createTaskIfNotExists(EntityContext ctx, String taskType) {
        String slaCode = ctx.entity.code
        MapExt task = taskService.repository.find(Filters.and(
                Filters.eq('parentSlaRequest', slaCode),
                Filters.exists('customerSlaId',true),
                Filters.eq('taskType', taskType)
        )).sort (Sorts.descending('_revision.created.date')).trackChanges(true).first()
        if ( task == null)
            createTask(ctx, taskType )

    }

    protected void reopenTask(EntityContext ctx, String taskType) {
        ctx.transactionContext.withUser(null, user -> {
            String slaCode = ctx.entity.code
            MapExt task = taskService.repository.find(Filters.and(
                    Filters.eq('parentSlaRequest', slaCode),
                    Filters.exists('customerSlaId',true),
                    Filters.eq('taskType', taskType),
                    Filters.eq('workflow.state', 'approved'),
            )).sort (Sorts.descending('_revision.created.date')).trackChanges(true).first()
            if (task != null) {
                taskService.update(task, new UpdateOptions('restartWork'))
            }

        })
    }

    protected void backToWork(EntityContext ctx) {
        ctx.transactionContext.withUser(null, user -> {
            String slaCode = ctx.entity.code
            List<MapExt> tasks = taskService.repository.find(Filters.and(
                    Filters.eq('parentSlaRequest', slaCode),
                    Filters.exists('customerSlaId',true),
                    Filters.eq('workflow.state', 'waiting'),
            )).trackChanges(true).toArray()
            for ( task in tasks ) {
                taskService.update(task, new UpdateOptions('backToWork'))
            }

        })
    }


    protected void cancelTask(EntityContext ctx) {
        ctx.transactionContext.withUser(null, user -> {
            String slaCode = ctx.entity.code
            List<MapExt> tasks = taskService.repository.find(Filters.and(
                    Filters.eq('parentSlaRequest', slaCode),
                    Filters.exists('customerSlaId',true),
                    Filters.in('workflow.state', ['initial','completed','inProgress', 'waiting', 'testing']),
            )).trackChanges(true).toArray()
            for ( task in tasks ) {
                taskService.update(task, new UpdateOptions('cancel'))
            }

        })
    }

    protected void unfreezeTask(EntityContext ctx) {
        ctx.transactionContext.withUser(null, user -> {
            String slaCode = ctx.entity.code
            List<MapExt> tasks = taskService.repository.find(Filters.and(
                    Filters.eq('parentSlaRequest', slaCode),
                    Filters.exists('customerSlaId',true),
                    Filters.eq('workflow.state', 'canceled'),
            )).trackChanges(true).toArray()
            for ( task in tasks ) {
                taskService.update(task, new UpdateOptions('restartWork'))
            }

        })
    }
}

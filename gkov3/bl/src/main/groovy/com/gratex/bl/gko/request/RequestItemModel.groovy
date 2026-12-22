package com.gratex.bl.gko.request

import com.gratex.bl.dsl.DslObject
import com.gratex.bl.gko.Dictionary
import com.gratex.bl.gko.GkoColorEnumEntity
import com.gratex.bl.interfaces.persistence.EntityRepository
import com.gratex.bl.model.EntityModel
import com.gratex.bl.object.MapExt
import groovy.transform.CompileStatic
import org.slf4j.Logger
import org.slf4j.LoggerFactory
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.context.annotation.Lazy
import org.springframework.stereotype.Component

import static com.gratex.bl.dsl.DslFactory.*

/**
 * Model with common attributes of all project items. Serves as a common read only/calculated data source when query is needed across project items of different types.
 */
@CompileStatic
@Component
class RequestItemModel extends EntityModel {
    @Autowired
    @Lazy
    RequestItemInterface requestItemInterface

    @Autowired
    @Lazy
    EntityRepository allEntitiesStatesRepository

    @Override
    def init() {
        DslObject result = from(requestItemInterface.model,
                object([
                        classType: string().required()
                                .name('Class Type')
                                .description('Discriminator code identifying the concrete request type (e.g. LE for Leave, BTR for Business Trip, DAR for Data Access Request)'),
                        name     : string().resolve()
                                .name('Name')
                                .description('Short descriptive name of the item or service to be purchased'),
                        startDate: date()
                                .name('Start Date')
                                .description('Date when the request becomes effective or the associated activity begins'),
                        dueDate  : date()
                                .name('Due Date')
                                .description('Target completion or resolution date for the request'),
                        timeFrom : dateTime(),
                        timeTo   : dateTime(),
                        workflow : object([
                                context   : string().required().ref(allEntitiesStatesRepository)
                                        .name('Workflow State Context')
                                        .description('Stored <workflowId>-<state> code resolved against the AllEntitiesStates catalogue, providing the exact workflow state name and color'),
                                workflowId: string().required()
                                        .name('Workflow Id')
                                        .description('Identifier of the workflow the request is currently running in (e.g. businessTripWorkflow)'),
                                state     : string().required()
                                        .name('Workflow State')
                                        .description('Current workflow state of the request (e.g. inProgress, rejected, canceled)')
                        ]).name('Workflow')
                                .description('Current workflow identification and state of the request')

                ]).name('Request Item').description('Unified read-only view across all request types; provides common attributes (code, name, state, dates, class type) for cross-type querying without init or save rule side-effects')
        ).json(false)

        result = result.include([
                '_meta',
                '_revision',
                'code',
                'name',
                'classType',
                'startDate',
                'dueDate',
                'timeFrom',
                'timeTo',
                'workflow',
                'requester',
                'division',
                'department',
                'approvers',
        ]).json(false)

        if (result.initRules != null)
            result.initRules.clear()
        if (result.inputRules != null)
            result.inputRules.clear()
        if (result.saveRules != null)
            result.saveRules.clear()

        return result
    }


}

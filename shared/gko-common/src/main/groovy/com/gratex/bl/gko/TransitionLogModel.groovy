// Generated/modified by AI Kilo Code 7.8.1-gratex-019, used model litellm/deepseek-v4.1-flash
package com.gratex.bl.gko

import com.gratex.bl.model.EntityModel
import groovy.transform.CompileStatic
import org.springframework.stereotype.Component

import static com.gratex.bl.dsl.DslFactory.*

@CompileStatic
@Component
class TransitionLogModel extends EntityModel {

    @Override
    def init() {
        object([
                // Parent SLA item this log entry belongs to. Required because transition logs are
                // persisted in a separate <slaItem>.transitionLog sub-collection.
                slaItemId: string().parentRef().parentIdName('code')
                        .name('SLA Item Id')
                        .description('Code of the SLA item to which this transition log entry belongs'),
                // Stable identity of the log entry. Without an item id the diff/merge machinery
                // treats every entry as a new item and pushes whole-list copies into Mongo, which
                // multiplies the log on every update.
                id: objectId().generated().itemId()
                        .name('Id')
                        .description('Unique identifier of this transition log entry'),
                // NOTE: Migration of legacy TransitionLog creation info. NextStepDateService sorts
                // transition logs by "created" for the "previous" calculation mode. Logs migrated
                // from the legacy system may have created = null and keep their original order.
                created: dateTime().calculated()
                        .name('Created')
                        .description('Date and time when this transition log entry was created'),
                createdBy: string().calculated()
                        .name('Created By')
                        .description('User code that performed the transition'),

                //ToDo: v starom gko su action a state ciselniky, momentalne neviem co s tym, zatial je to string
                action: string()
                        .name('Action')
                        .description('The workflow action that triggered this state transition'),

                overstep: bool()
                        .name('Is Overstep')
                        .description('Indicates whether this transition exceeded the SLA response time limit'),
                public: bool()
                        .name('Is Public')
                        .description('Indicates whether this transition log entry is visible to the customer'),

                // @CodeTable(State.class) -> string
                oldState: string()
                        .name('Old State')
                        .description('The workflow state before this transition'),
                newState: string()
                        .name('New State')
                        .description('The workflow state after this transition'),

                oldStateExternal: string()
                        .name('Old State External')
                        .description('The external (customer-facing) state label before this transition'),
                newStateExternal: string()
                        .name('New State External')
                        .description('The external (customer-facing) state label after this transition'),

                nextStepDate: dateTime()
                        .name('Next Step Date')
                        .description('Planned date and time for the next expected action following this transition'),

                overstepTime: string()
                        .name('Overstep Time')
                        .description('Duration by which the SLA response time was exceeded, if applicable')
        ]).name('Transition Log')
                .description('Records a single workflow state transition on an SLA item, capturing the action taken, old and new states (both internal and external), whether the SLA time limit was overstepped, and the next planned step date')
    }
}

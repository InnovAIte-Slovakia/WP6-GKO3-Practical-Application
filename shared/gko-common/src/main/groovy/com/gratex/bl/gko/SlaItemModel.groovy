// Generated/modified by AI Kilo Code 7.8.27, used model litellm/deepseek-v4.1-flash
// Modified by AI Kilo Code 7.4.22-gratex-016, used model google/claude-sonnet-5-5: slaItem view exposes customerInternalSlaId (sla-bridge looks items up by it)
// Modified by AI Kilo Code 7.8.40, used model litellm/deepseek-v4.1-flash: businessPriority uses a plain ref (no checkProjectMatch) because the shared slaItem has no path
package com.gratex.bl.gko


import com.gratex.bl.interfaces.persistence.EntityRepository
import com.gratex.bl.model.EntityModel
import com.gratex.bl.dsl.DslObject
import groovy.transform.CompileStatic
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.context.annotation.Lazy
import org.springframework.stereotype.Component

import static com.gratex.bl.dsl.DslFactory.*

/**
 * Read-only cross-type model of all SLA items (SCHR, SBUG, SSUP, ISU).
 * The global.pm.slaItem record is kept in sync by the SlaItemInterface.copySlaItem save rule.
 * Persistent columns of this model must match the global.pm.slaItem columns exactly - the
 * framework reconciles model and relation columns by name.
 */
@CompileStatic
@Component
class SlaItemModel extends EntityModel {

    @Autowired
    SlaItemInterface slaItemInterface

    @Autowired @Lazy
    EntityRepository allEntitiesStatesRepository, companyRepository, limitRepository, projectLobRepository, serviceTypeRepository, businessPriorityRepository

    @Override
    def init() {
        DslObject result = from(
                slaItemInterface.model,
                object([
                        name                : string().required().resolve(true)
                                .description('Name of the SLA item'),
                        activeCompany : string().ref(companyRepository),
                        limit     : string().ref(limitRepository)
                                .description("Reference to the SLA limit applicable to this item. References the limit code table."),
                        serviceType     : string().ref(serviceTypeRepository)
                                .description("Reference to the SLA service type applicable to this item. References the limit code table."),
                        businessPriority: string().ref(businessPriorityRepository)
                                .description("Reference to the SLA business priority applicable to this item. References the business priority code table."),
                        lob                  : string().ref(projectLobRepository)
                                .description("Line of business this task is associated with. References the project line-of-business code table."),
                        parentProject       : string().calculated().ref('projectRepository', false)
                                .description('Project owning this SLA item'),
                        parentMilestone     : string().calculated().ref('milestoneRepository', false)
                                .description('Milestone owning this SLA item'),
                        parentSlaRequest    : string().calculated().ref('projectItemRepository', false)
                                .description('Parent SLA request of this SLA item'),
                        startDate           : date()
                                .description('Planned start date of this SLA item'),
                        dueDate             : date()
                                .description('Planned due date of this SLA item'),
                        customerInternalSlaId: string()
                                .description('Internal SLA identifier used by the sla-bridge integration app (the id in the customer system, e.g. the Jira key). The bridge finds the SLA item by it. Copied from the concrete SLA type.'),
                        classType           : string().required()
                                .description('Discriminator of the concrete SLA type (SCHR, SBUG, SSUP, ISU)'),
                        workflow            : object([
                                context   : string().ref(allEntitiesStatesRepository)
                                        .name('Workflow State Context')
                                        .description('Stored <workflowId>-<state> code resolved against the AllEntitiesStates catalogue, providing the exact workflow state name and color'),
                                workflowId: string()
                                        .name('Workflow Id')
                                        .description('Identifier of the workflow the SLA item is currently running in'),
                                state     : string()
                                        .name('Workflow State')
                                        .description('Current workflow state of the SLA item')
                        ]).name('Workflow')
                                .description('Current workflow identification and state of the SLA item')
                ])
        ).json(false)
                .description('Read-only cross-type model exposing common attributes of all SLA items (change requests, bugs, support requests, issues). Used for queries that span multiple SLA item types. Init and save rules are cleared - this model is not used for write operations.')

        result = result.include([
                '_meta',
                '_revision',
                'code',
                'name',
                'parentProject',
                'parentMilestone',
                'parentSlaRequest',
                'startDate',
                'dueDate',
                'customerSlaId',
                'customerInternalSlaId',
                'businessPriority',
                'serviceType',
                'externalState',
                'nextStepDate',
                'supervisor',
                'solver',
                'classType',
                'workflow',
                'activeCompany',
                'lob',
                'limit'
        ]).json(false)

        if (result.initRules != null)
            result.initRules.clear()

        if (result.inputRules != null)
            result.inputRules.clear()

        if (result.saveRules != null)
            result.saveRules.clear()

        result

        return result
    }
}

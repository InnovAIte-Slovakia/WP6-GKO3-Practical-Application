// Generated/modified by AI Kilo Code 7.4.22-gratex-016, used model gti-litellm/deepseek-v4.1-flash
package com.gratex.bl.gko

import com.gratex.bl.gko.security.UserProjectSecurity
import com.gratex.bl.interfaces.persistence.EntityRepository
import com.gratex.bl.model.EntityModel
import groovy.transform.CompileStatic
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.stereotype.Component

import static com.gratex.bl.dsl.DslFactory.*

@CompileStatic
@Component
class ProjectItemEstimateInterface extends EntityModel {

    @Autowired
    EntityRepository projectRoleRepository

    @Override
    def init() {
//extension for all kind of tasks
        object([
                estimate: object( [
                        totalWorkHours     : duration().required()
                            .description("Total estimated work duration for this project item, aggregated across all role splits."),
                        dueDate : date()
                            .description("The estimated due date by which this project item is expected to be completed."),
                        split : array( object ([
                                estimateSplitId   : int64().generated().itemId().required()
                                        .description("System-generated unique identifier for this path entry row."),
                                code : string().required().parentRef()
                                    .description("Code of the parent project item this estimate split belongs to."),
                                role : string().ref(reference(projectRoleRepository).predicate('checkProjectMatch', ctx -> {
                                    return ctx.getRefEntity().string('project') == ctx.entityMap.string('parentProject')
                                }))
                                    .description("Project role this estimate split is allocated to. Acts as the item identifier within the split array. References the project role code table."),
                                workHours     : duration().required()
                                    .description("Estimated work duration allocated to this role within the estimate split."),
                        ]).sub(collection( 'project.item.estimate').global()).json(false)
                            .createIndex(index(['code','role']).unique(true).applicationUniqueCheck(true))
                        )
                            .description("List of estimated work hour allocations broken down by project role for this project item.")

                ]).description("Estimate data for this project item, capturing total estimated hours, expected due date, and per-role hour breakdown.")
        ]).description("Extension interface adding estimation fields to all task-based project items. Provides total estimated work hours, an estimated due date, and a per-role work hour split.")
    }
}

// Generated/modified by AI Kilo, used model litellm/google/claude-sonnet-4-6
package com.gratex.bl.gko

import com.gratex.bl.interfaces.persistence.EntityRepository
import com.gratex.bl.model.EntityModel
import groovy.transform.CompileStatic
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.stereotype.Component

import static com.gratex.bl.dsl.DslFactory.*


@CompileStatic
@Component
class MilestoneModel extends EntityModel implements ClassTypeHierarchy {

    @Autowired
    ProjectEntityInterface projectEntityInterface

    @Autowired
    ProjectItemEstimateInterface projectItemEstimateInterface

    @Autowired
    EntityRepository projectEnvironmentRepository

    @Override
    String getClassType() {
        return 'MIL'
    }

    @Override
    List<String> getParentClassTypes() {
        return ['MIL', 'PRJ']
    }

    @Override
    def init() {
        from(projectEntityInterface.model, projectItemEstimateInterface.model,
                object([
                        environmentDeployment          : string().ref(reference(projectEnvironmentRepository).predicate('checkProjectMatch', ctx -> {
                            return ctx.getRefEntity().string('project') in ProjectItemInterface.projectsFromPath(ctx)
                        }))
                                .description("The current environment where the milestone is deployed (e.g. DEV, TEST, PROD). References the project environment code table."),
                ])
        ).override ('parentMilestone', item -> item.calculated())
                .json(false).name('Milestone').description('Represents a key project milestone grouping tasks and SLA items for delivery in a defined timeframe')

    }
}

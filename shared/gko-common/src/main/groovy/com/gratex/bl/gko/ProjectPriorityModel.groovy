// Generated/modified by AI Kilo Code 7.8.1-gratex-019, used model litellm/deepseek-v4.1-flash
package com.gratex.bl.gko

import com.gratex.bl.interfaces.persistence.EntityRepository
import com.gratex.bl.model.EntityModel
import groovy.transform.CompileStatic
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.stereotype.Component

import static com.gratex.bl.dsl.DslFactory.*


@CompileStatic
@Component
/**
 * Priorita urcena zakaznikom (pre sla). Zakaznik moze mat rozne urciene priority
 */
class ProjectPriorityModel extends EntityModel implements ClassType {

    @Autowired
    GkoEnumEntity gkoEnumEntity

    @Autowired
    EntityRepository projectRepository

    @Autowired
    EntityRepository taskPriorityRepository

    @Autowired
    MigrationSlaInterface migrationSlaInterface

    @Override
    def init() {
        from ( gkoEnumEntity.model, migrationSlaInterface.model,
                object([
                        project : string().ref(projectRepository).required()
                                .name('Project')
                                .description('Project this priority belongs to'),
                        isDefault: bool()
                                .name('Is Default')
                                .description('Default priority when none is provided by the customer'),
                        sortValue: string()
                                .name('Sort Value')
                                .description('Ordering value for displaying priorities in lists and selection dropdowns'),
                        customerPriority: string().required()
                                .name('Customer Priority')
                                .description('Priority label used by the customer to classify the urgency of SLA items'),
                        taskPriority : string().required().ref(taskPriorityRepository).resolve()
                                .name('Task Priority')
                                .description('Internal task priority this customer priority maps to for scheduling purposes'),
                ]).name('Project Priority').description('Customer-defined priority level for SLA items on a project, mapping the customer label to an internal task priority')
        ).json(false)
                .initRule(function('generateId')
                        .name('Generate Id')
                        .description('Generates project priority code from project code and customer priority'), ctx -> {
                    Map map = (Map) ctx.entity
                    if (!map.project || !map.customerPriority) {
                        throw new IllegalStateException("Project and customerPriority are required for code generation")
                    }
                    map.code = "${map.project}-${map.customerPriority}"
                })
    }

    @Override
    String getClassType() {
        return "PRJR"
    }
}

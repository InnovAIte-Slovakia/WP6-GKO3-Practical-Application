// Generated/modified by AI Kilo Code 7.8.1-gratex-019, used model litellm/deepseek-v4.1-flash
package com.gratex.bl.gko

import com.gratex.bl.interfaces.persistence.EntityRepository
import com.gratex.bl.model.EntityModel
import com.gratex.bl.utils.GkoUtils
import groovy.transform.CompileStatic
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.stereotype.Component

import static com.gratex.bl.dsl.DslFactory.*

@CompileStatic
@Component
class ServiceTypeModel extends EntityModel implements ClassTypeHierarchy {

    @Autowired
    EntityRepository serviceCategoryRepository

    @Autowired
    GkoEnumEntity gkoEnumEntity

    @Autowired
    EntityRepository projectRepository

    @Autowired
    EntityRepository taskTypeRepository

    @Override
    def init() {
        from(gkoEnumEntity.model,
                object([
                        code: string().dbRequired().entityId().createIndex(true).regexp ( '^[a-zA-Z0-9_-]+$')
                                .name("Entity Id")
                                .description("Unique entity identifier (primary key)"),
                        category: string().ref(serviceCategoryRepository)
                                .name('Service Category')
                                .description('The service category this type belongs to (e.g. BUG, CHR, ENH, SUP)'),
                        project: string().ref(projectRepository).required()
                                .name('Projects')
                                .description('List of projects for which this service type is configured'),
                        taskType: string().ref(taskTypeRepository)
                                .name('Task Type')
                                .description('The default task type to use when automatically creating tasks for SLA items of this service type'),
                ]).name('Service Type')
                        .description('Defines a service type configuration for an SLA project, linking a service category to specific projects and a default task type for automated task creation')
        ).json(false)
                .initRule(function('generateId')
                        .name('Generate Id')
                        .description('Generates a unique service type code with prefix SERT using GkoUtils.generateEntityCode, assigning the result to the code field on the entity map'), ctx -> {
                    Map map = (Map) ctx.entity
                    if ( map.code == null )
                        map.code = GkoUtils.generateEntityCode(ctx, getClassType())
                })
    }

    @Override
    String getClassType() {
        return 'SERT'
    }

    @Override
    List<String> getParentClassTypes() {
        return ['PRJ']
    }
}

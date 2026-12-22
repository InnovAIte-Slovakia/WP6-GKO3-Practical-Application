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
/**
 * Lookup table of controlling projects used for financial cost allocation and reporting
 */
class ControllingProjectModel extends EntityModel implements ClassType {

    @Autowired
    GkoEnumEntity gkoEnumEntity

    @Autowired
    EntityRepository projectRepository

    @Autowired
    EntityRepository projectPartsRepository

    @Override
    def init() {
        from ( gkoEnumEntity.model,
                object([
                        projects : array(string().ref(projectRepository))
                                .name('Projects')
                                .description('Projects for which this controlling project is used for cost allocation'),
                        projectParts : array(object([
                                project: string().ref(projectRepository)
                                        .name('Project')
                                        .description('Project to which this project-part exception applies'),
                                part: string().ref(projectPartsRepository)
                                        .name('Project Part')
                                        .description('Project part (PRJPART) to which this exception applies'),
                        ]))
                                .name('Project Parts')
                                .description('Project-part-specific exceptions for cost allocation by this controlling project'),
                ]).name('Controlling Project').description('Lookup table of controlling projects used for financial cost allocation and reporting')
        ).json(false)
                .initRule(function('generateId')
                .name('Generate Id')
                .description('Generates a sequential entity code with the CPRJ class type prefix for new controlling projects'), ctx -> {
            ((Map) ctx.entity).code = GkoUtils.generateEntityCode(ctx, getClassType())
        })
    }

    @Override
    String getClassType() { 'CPRJ' }
}

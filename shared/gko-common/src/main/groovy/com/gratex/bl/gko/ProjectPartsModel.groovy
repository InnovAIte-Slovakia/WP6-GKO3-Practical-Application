// Generated/modified by AI Kilo, used model litellm/google/claude-sonnet-4-6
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
class ProjectPartsModel extends EntityModel implements ClassType {

    @Autowired
    GkoEnumEntity gkoEnumEntity

    @Autowired
    EntityRepository projectRepository

    @Override
    def init() {
        from(gkoEnumEntity.model,
                object([
                        projects : array(string().ref(projectRepository))
                                .name('Projects')
                                .description('Additional related projects associated with this project part'),
                ]).name('Project Parts').description('Represents a named logical sub-grouping within a project hierarchy (classType PPR), optionally linking to multiple related projects')).json(false)
                .initRule(function('generateId')
                        .name('Generate Id')
                        .description('Generates a unique project parts code with prefix PPR using GkoUtils.generateEntityCode'), ctx -> {
                    ((Map) ctx.entity).code = GkoUtils.generateEntityCode(ctx, getClassType())
                })
    }


    @Override
    String getClassType() { 'PRJPART' }
}

// Generated/modified by AI Kilo Code 7.8.1-gratex-019, used model litellm/deepseek-v4.1-flash
package com.gratex.bl.gko

import com.gratex.bl.interfaces.persistence.EntityRepository
import com.gratex.bl.model.EntityModel
import com.gratex.bl.utils.GkoUtils
import groovy.transform.CompileStatic
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.context.annotation.Lazy
import org.springframework.stereotype.Component

import static com.gratex.bl.dsl.DslFactory.*


@CompileStatic
@Component
/**
 * Represents implementation task during the implementation phase, delivery will be the application build
 */
class ProjectTagModel extends EntityModel {

    @Autowired
    GkoEnumEntity gkoEnumEntity

    @Autowired @Lazy
    EntityRepository projectRepository

    @Override
    def init() {
        from ( gkoEnumEntity.model,
                object([
                        project : string().required().ref(projectRepository)
                                .name('Project')
                                .description('The project this tag belongs to')
                ]).name('Project Tag').description('A classification tag scoped to a specific project, used to label tasks and SLA items')
        ).json(false)
                .initRule(function('generateId')
                        .name('Generate Id')
                        .description('Generates a unique tag code with prefix PRJT using GkoUtils.generateEntityCode when no explicit code is provided'), ctx-> {
            Map entity = (Map) ctx.entity
            if (entity.code == null)
                entity.code = GkoUtils.generateEntityCode(ctx, 'PRJT')
        })
    }
}

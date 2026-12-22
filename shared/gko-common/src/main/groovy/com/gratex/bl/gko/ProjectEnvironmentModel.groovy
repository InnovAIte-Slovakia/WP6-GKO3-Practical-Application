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
 * Represents implementation task during the implementation phase, delivery will be the application build
 */
class ProjectEnvironmentModel extends EntityModel {

    @Autowired
    GkoEnumEntity gkoEnumEntity

    @Autowired
    EntityRepository projectRepository

    @Autowired
    ProjectModel projectModel

    @Override
    def init() {
        from ( gkoEnumEntity.model,
                object([
                        project : string().required().ref(projectRepository)
                                .name('Project')
                                .description('The project this environment belongs to')
                ]).name('Project Environment').description('Defines a deployment environment (e.g. DEV, TEST, PROD) scoped to a specific project')
        ).json(false)
                .initRule(function('generateId')
                        .name('Generate Id')
                        .description('Generates a unique environment code with prefix PRJE using GkoUtils.generateEntityCode'), ctx-> {
            ((Map) ctx.entity).code = GkoUtils.generateEntityCode(ctx, 'PRJE')
        })
                .inputValidation('checkWritePermissions', ctx -> {
                    projectModel.checkWritePermissionsPmo(ctx)
                })
    }
}

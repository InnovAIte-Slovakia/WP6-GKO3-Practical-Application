// Generated/modified by AI Kilo Code 7.8.1-gratex-019, used model litellm/deepseek-v4.1-flash
package com.gratex.bl.gko

import com.gratex.bl.interfaces.persistence.EntityRepository
import com.gratex.bl.interfaces.security.UserInfoRepository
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
class ProjectLobModel extends EntityModel implements ClassType {

    @Autowired
    GkoEnumEntity gkoEnumEntity

    @Autowired
    EntityRepository projectRepository

    @Autowired
    UserInfoRepository userInfoRepository

    @Autowired
    MigrationInterface migrationInterface

    @Autowired
    MigrationSlaInterface migrationSlaInterface

    @Autowired @Lazy
    ProjectModel projectModel

    @Override
    def init() {
        from ( gkoEnumEntity.model,
                migrationInterface.model,
                migrationSlaInterface.model,
                object([
                        code: string().dbRequired().entityId().createIndex(true).regexp ( '^[a-zA-Z0-9_-]+$')
                                .name("Entity Id")
                                .description("Unique entity identifier (primary key)"),
                        project : string().required().ref(projectRepository).createCacheIndex()
                                .name('Projects')
                                .description('Projects this line of business is associated with'),
                        domainExpert: string().ref(userInfoRepository)
                                .name('Domain Expert')
                                .description('User designated as the domain expert for this line of business')
                ]).name('Project Line of Business').description('Defines a business domain associated with one or more projects, with an optional domain expert')
        ).json(false)
                .initRule(function('generateId')
                        .name('Generate Id')
                        .description('Generates a unique LOB code with prefix PRJL using GkoUtils.generateEntityCode'), ctx-> {
                    Map map = (Map) ctx.entity
                    if ( map.code == null )
                        map.code = GkoUtils.generateEntityCode(ctx, getClassType())
        })
                .inputValidation('checkWritePermissions', ctx -> {
                    projectModel.checkWritePermissionsPmo(ctx)
                })
    }

    @Override
    String getClassType() {
        return 'PRJL'
    }
}

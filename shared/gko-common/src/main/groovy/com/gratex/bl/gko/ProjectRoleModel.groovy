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
 * Kvoly ocenovaniu. Zakaznik nadefinuje zoznam projektovych roli, ktore budu na projekte a nasledne sluzia kvoly vypocitaniu ceny. Na nic ine to nesluzi
 */
class ProjectRoleModel extends EntityModel {

    @Autowired
    GkoEnumEntity gkoEnumEntity

    @Autowired
    @Lazy
    EntityRepository projectRepository

    @Autowired @Lazy
    ProjectModel projectModel

    @Autowired
    @Lazy
    EntityRepository expertCategoryRepository

    @Autowired
    @Lazy
    EntityRepository expertLevelRepository

    @Autowired
    @Lazy
    EntityRepository currencyEnumRepository

    @Override
    def init() {
        from(gkoEnumEntity.model,
                object([
                        project: string().required().ref(projectRepository).createCacheIndex()
                                .name('Project')
                                .description('The project this role is scoped to'),
                        category        : string().ref(expertCategoryRepository)
                                .name('Expert Category')
                                .description('The expert category (e.g. developer, analyst) for this pricing tier'),
                        currency: string().ref(currencyEnumRepository),
                        level           : string().ref(expertLevelRepository)
                                .name('Expert Level')
                                .description('The seniority level (e.g. junior, senior) within the expert category'),
                        price           : decimal()
                                .name('Price')
                                .description('The hourly or daily rate for this expert category and level combination')
                ]).name('Project Role').description('Defines a billable role on a project used for work hour estimation and price calculation')
        ).json(false)
                .initRule(function('generateId')
                        .name('Generate Id')
                        .description('Generates a unique role code with prefix PRL using GkoUtils.generateEntityCode'), ctx -> {
                    Map map = (Map) ctx.entity
                    map.code = GkoUtils.generateEntityCode(ctx, 'PRL')
                })
                .inputValidation('checkWritePermissions', ctx -> {
                    projectModel.checkWritePermissionsPmo(ctx)
                })

    }
}

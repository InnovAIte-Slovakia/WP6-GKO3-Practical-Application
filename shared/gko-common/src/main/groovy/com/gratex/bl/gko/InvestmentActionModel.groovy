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
class InvestmentActionModel extends EntityModel implements ClassType {

    @Autowired
    GkoEnumEntity gkoEnumEntity

    @Autowired
    EntityRepository projectRepository

    @Override
    def init() {
        from(gkoEnumEntity.model,
                object([
                        project: string().ref(projectRepository).createCacheIndex().required()
                                .name('Project')
                                .description('Project to which this SLA limit applies; each limit record references exactly one project')
                ]).name('Investment Action').description('Lookup table of investment actions used for financial classification and reporting of SLA items')
        ).json(false)
                .initRule(function('generateId')
                        .name('Generate Id')
                        .description('Generates a unique investment action code with prefix INVA using GkoUtils.generateEntityCode'), ctx -> {
                    Map map = (Map) ctx.entity
                    map.code = GkoUtils.generateEntityCode(ctx, getClassType())
                })
    }

    @Override
    String getClassType() {
        return 'INVA'
    }
}

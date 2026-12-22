// Generated/modified by AI Kilo Code 7.8.1-gratex-019, used model litellm/deepseek-v4.1-flash
package com.gratex.bl.gko

import com.gratex.bl.interfaces.persistence.EntityRepository
import com.gratex.bl.model.EntityModel
import com.gratex.bl.object.MapExt
import com.gratex.bl.utils.GkoUtils
import groovy.transform.CompileStatic
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.stereotype.Component

import static com.gratex.bl.dsl.DslFactory.*

@CompileStatic
@Component
class LimitModel extends EntityModel  implements ClassType {

    @Autowired
    GkoEnumEntity gkoEnumEntity

    @Autowired
    EntityRepository projectRepository

    @Autowired
    EntityRepository currencyEnumRepository

    @Override
    def init() {
        def retVal = from(gkoEnumEntity.model,
                object([
                        priceExcludingVat: decimal()
                                .name('Price Excluding VAT')
                                .description('The contracted price for this SLA limit excluding value-added tax, used for billing calculations'),
                        project: string().ref(projectRepository).createCacheIndex().required()
                                .name('Project')
                                .description('Project to which this SLA limit applies; each limit record references exactly one project'),
                        currency: string().ref(currencyEnumRepository).calculated()
                                .name('Currency')
                                .description('Currency of the limit price, derived from the assigned project and kept in sync on every save')
                ]).name('Limit')
                        .description('Defines an SLA contractual limit (e.g. maximum hours, maximum number of items) applicable to a project or service type')
        ).json(false)
        .initRule(function('generateId')
                .name('Generate Id')
                .description('Generates a unique limit code with the LIMI prefix using GkoUtils.generateEntityCode, ensuring every limit record has a distinct identifier'), ctx -> {
            ((Map) ctx.entity).code = GkoUtils.generateEntityCode(ctx, getClassType())
        })
        .saveRule(function('resolveCurrency')
                .name('Resolve Currency')
                .description('Derives the limit currency from the assigned project currency, so the price is always expressed in the project currency as in the legacy Currency value object'), ctx -> {
            MapExt entity = ctx.entityMap
            String projectCode = entity.string('project')
            if (projectCode == null) {
                entity.put('currency', null)
                return
            }

            MapExt project = projectRepository.getByEntityId(projectCode)
            entity.put('currency', project == null ? null : project.string('currency'))
        })

        return retVal
    }

    @Override
    String getClassType() {
        return "LIMI"
    }
}

// Generated/modified by AI Kilo Code 7.8.27, used model litellm/deepseek-v4.1-flash
package com.gratex.bl.gko.request

import com.gratex.bl.gko.ClassType
import com.gratex.bl.gko.GkoEnumEntity
import com.gratex.bl.interfaces.persistence.EntityRepository
import com.gratex.bl.model.EntityModel
import com.gratex.bl.utils.GkoUtils
import groovy.transform.CompileStatic
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.stereotype.Component

import static com.gratex.bl.dsl.DslFactory.*

@CompileStatic
@Component
class InformationStoreTypeModel extends EntityModel implements ClassType {

    @Autowired
    GkoEnumEntity gkoEnumEntity

    @Autowired
    EntityRepository gkoUserInfoRepository

    @Override
    def init() {
        from(gkoEnumEntity.model, object([
                administrators   : array(string().ref(gkoUserInfoRepository)).required()
                        .name('Administrator')
                        .description('Username or identifier of the person responsible for administering this information store type'),
                approvers        : array(string().ref(gkoUserInfoRepository)).required()
                        .name('Approver')
                        .description('Username or identifier of the person authorized to approve user rights requests for this store type'),
                projectRequired : bool()
                        .name('Project Required')
                        .description('Indicates whether a project reference is mandatory when requesting access to stores of this type')
        ])
                .initRule(function('generateId')
                        .name('Generate Id')
                        .description('Generates a unique limit code with the LIMI prefix using GkoUtils.generateEntityCode, ensuring every limit record has a distinct identifier'), ctx -> {
                    String code = ctx.entity.string('code')
                    if ( code == null)
                        ctx.entity.code = GkoUtils.generateEntityCode(ctx, getClassType())
                })
                .name('Information Store Type').description('Defines a category of information store, specifying the designated administrator and approver and whether project association is required for access requests')).json(false)
    }


    @Override
    String getClassType() { 'IST' }
}

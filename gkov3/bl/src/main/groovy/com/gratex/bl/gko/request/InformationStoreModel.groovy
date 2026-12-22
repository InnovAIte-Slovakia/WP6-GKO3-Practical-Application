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
class InformationStoreModel extends EntityModel implements ClassType{

    @Autowired
    GkoEnumEntity gkoEnumEntity

    @Autowired
    EntityRepository informationStoreTypeRepository

    @Override
    def init() {
        from(gkoEnumEntity.model,
                object([
                        storeType    : string().ref(informationStoreTypeRepository).required()
                                .name('Store Type')
                                .description('Category of this information store; determines who administers and approves access requests for it')
                ])        .initRule(function('generateId')
                        .name('Generate Id')
                        .description('Generates a unique limit code with the LIMI prefix using GkoUtils.generateEntityCode, ensuring every limit record has a distinct identifier'), ctx -> {
                    ((Map) ctx.entity).code = GkoUtils.generateEntityCode(ctx, getClassType())
                }).name('Information Store').description('Represents a concrete information store (e.g. a specific database or application) categorized by its store type, with dedicated approver and administrator contacts')).json(false)
    }


    @Override
    String getClassType() { 'IS' }
}

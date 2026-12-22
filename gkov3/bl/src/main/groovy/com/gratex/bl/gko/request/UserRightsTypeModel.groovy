// Generated/modified by AI Kilo Code 7.8.1-gratex-019, used model litellm/deepseek-v4.1-flash
package com.gratex.bl.gko.request

import com.gratex.bl.gko.GkoEnumEntity
import com.gratex.bl.interfaces.persistence.EntityRepository
import com.gratex.bl.model.EntityModel
import groovy.transform.CompileStatic
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.stereotype.Component

import static com.gratex.bl.dsl.DslFactory.*

@CompileStatic
@Component
class UserRightsTypeModel extends EntityModel {

    @Autowired
    GkoEnumEntity gkoEnumEntity

    @Autowired
    EntityRepository informationStoreTypeRepository

    @Autowired
    EntityRepository informationStoreRepository

    @Override
    def init() {
        from(gkoEnumEntity.model,
                object([
                storeType: string().ref(informationStoreTypeRepository).required()
                        .name('Store Type')
                        .description('Information store type to which this rights type applies; scopes the rights level to a particular category of store'),
                store: string().ref(informationStoreRepository)
                        .name('Store')
                        .description('Specific information store instance for which this rights type is defined; optional, allows per-store rights specialization'),
        ]).name('User Rights Type').description('Defines a named level or role of access rights for an information store type, optionally scoped to a specific store instance')).json(false)
    }
}

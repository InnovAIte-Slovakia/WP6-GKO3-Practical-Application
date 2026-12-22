// Generated/modified by AI Kilo Code 7.8.1-gratex-019, used model litellm/deepseek-v4.1-flash
package com.gratex.bl.gko.request

import com.gratex.bl.gko.GkoEnumEntity
import com.gratex.bl.model.EntityModel
import groovy.transform.CompileStatic
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.stereotype.Component

import static com.gratex.bl.dsl.DslFactory.from
import static com.gratex.bl.dsl.DslFactory.object

@CompileStatic
@Component
class DataAccessTypeModel extends EntityModel {

    @Autowired
    GkoEnumEntity gkoEnumEntity

    @Override
    def init() {
        from(gkoEnumEntity.model,
                object([
                        :
                ]).name('Data Access Type').description('Lookup table specifying the type of resource to which data access is requested (e.g. Application, Database, System, Discoverer, Other)')
        ).json(false)
    }

    /*List<? extends Map> data() {
        [[
             code: 'Application',
             name: {
                 en: 'Application'
             }
         ], [
             code: 'Database',
             name: {
                 en: 'Database'
             }
             ], [
             code: 'System',
             name: {
                 en: 'System'
             }
             ], [
             code: 'Other',
             name: {
                 en: 'Other'
             }
         ], [
             code: 'Discoverer',
             name: {
                 en: 'Discoverer'
             }
         ]]
    }*/
}

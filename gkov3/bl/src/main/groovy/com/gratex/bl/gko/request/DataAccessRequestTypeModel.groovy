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
class DataAccessRequestTypeModel extends EntityModel {

    @Autowired
    GkoEnumEntity gkoEnumEntity

    @Override
    def init() {
        from(gkoEnumEntity.model,
                object([
                        :
                ]).name('Data Access Request Type').description('Lookup table classifying the nature of a data access request (e.g. UZA, DI, Data Check, Operation Support)')
        ).json(false)
    }

    /*List<? extends Map> data() {
        [[
                 code: 'uza',
                 name: {
                     en: 'UZA'
                 }
         ],
         [
                 code: 'di',
                 name: {
                     en: 'DI'
                 }
         ],
         [
                 code: 'dataCheck',
                 name: {
                     en: 'Data Check'
                 }
         ],
         [
                 code: 'operationSupport',
                 name: {
                     en: 'Operation Support'
                 }
         ]]
    }*/
}

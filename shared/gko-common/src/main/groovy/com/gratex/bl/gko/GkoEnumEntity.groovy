// Generated/modified by AI Kilo Code 7.8.1-gratex-019, used model litellm/deepseek-v4.1-flash
package com.gratex.bl.gko

import com.gratex.bl.model.EntityModel
import com.gratex.bl.model.EnumEntity
import groovy.transform.CompileStatic
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.stereotype.Component

import static com.gratex.bl.dsl.DslFactory.*

@CompileStatic
@Component
class GkoEnumEntity extends EntityModel {

    @Autowired
    EnumEntity enumEntity
    
    @Autowired
    MigrationInterface migrationInterface

    @Autowired
    MigrationSlaInterface migrationSlaInterface

    @Override
    def init() {
        from ( migrationInterface.model, migrationSlaInterface.model, enumEntity.model,
                object([
                      disabled  : bool().defaultValue(false)
                              .name('Disabled')
                              .description('Indicates this enum/lookup entry is disabled and should not be offered for selection in the UI or API'),
                ])
        )
    }
}

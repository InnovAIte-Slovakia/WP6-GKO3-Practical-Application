// Generated/modified by AI Kilo, used model litellm/google/claude-sonnet-4-6
package com.gratex.bl.gko


import com.gratex.bl.model.EntityModel
import com.gratex.bl.model.EnumEntity
import groovy.transform.CompileStatic
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.stereotype.Component

import static com.gratex.bl.dsl.DslFactory.*


@CompileStatic
@Component
class ApplicationFeatureModel extends EntityModel {

    @Autowired
    EnumEntity enumEntity

    @Autowired
    MigrationInterface migrationInterface

    @Autowired
    MigrationSlaInterface migrationSlaInterface

    @Override
    def init() {
        from(enumEntity.model, migrationInterface.model, migrationSlaInterface.model).json(false)
    }
}

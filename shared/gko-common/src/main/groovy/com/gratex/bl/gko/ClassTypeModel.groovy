// Generated/modified by AI Kilo, used model litellm/google/claude-sonnet-4-6
package com.gratex.bl.gko

import com.gratex.bl.model.EntityModel
import groovy.transform.CompileStatic
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.stereotype.Component

import static com.gratex.bl.dsl.DslFactory.*


@CompileStatic
@Component
/**
 * Represents implementation task during the implementation phase, delivery will be the application build
 */
class ClassTypeModel extends EntityModel {

    @Autowired
    GkoEnumEntity gkoEnumEntity

    @Override
    def init() {
        from ( gkoEnumEntity.model,
                object([
                        module : string().required()
                ]).name('Class Type').description('Lookup table of entity class type codes used to distinguish project item types (e.g. PRJ, TSK, BUG, MIL)')
        )
    }
}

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
class WorkingHoursModel extends EntityModel {

    @Autowired
    GkoEnumEntity gkoEnumEntity

    @Override
    def init() {
        from ( gkoEnumEntity.model,
                object([
                        workRatio  : decimal()
                                .name('Work Ratio')
                                .description('Fractional ratio of working hours relative to full-time (1.0 = full-time, 0.5 = half-time)')
                ]).name('Working Hours').description('Lookup table of working hours arrangements (e.g. full-time, part-time) with a ratio factor for capacity calculations')
        ).json(false)
    }
}

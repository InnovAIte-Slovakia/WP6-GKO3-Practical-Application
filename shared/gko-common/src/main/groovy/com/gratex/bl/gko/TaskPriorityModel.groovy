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
 * Priorita, ktorou sa riadime interne v ramcy nasich gko taskov. ProjectPriority je priorita urcena zakaznikom (pre sla).
 */
class TaskPriorityModel extends EntityModel {

    @Autowired
    GkoColorEnumEntity gkoColorEnumEntity

    @Autowired
    MigrationSlaInterface migrationSlaInterface

    @Override
    def init() {
        from ( gkoColorEnumEntity.model, migrationSlaInterface.model,
                object([
                        sortValue: string()
                                .name('Sort Value')
                                .description('Ordering value for sorting priorities from highest to lowest urgency')
                ]).name('Task Priority').description('Internal task priority level used by the project team; separate from customer-facing project priorities')
        ).json(false)
    }
}

// Generated/modified by AI Kilo, used model litellm/google/claude-sonnet-4-6
package com.gratex.bl.gko


import com.gratex.bl.model.EntityModel
import groovy.transform.CompileStatic
import org.springframework.stereotype.Component

import static com.gratex.bl.dsl.DslFactory.*

@CompileStatic
@Component
class MigrationInterface extends EntityModel {
    @Override
    def init() {
        from(
                object([
                        _migration: json().internal()
                                .name('Migration')
                                .description('Raw JSON payload from the legacy system import, stored internally and not exposed through the public API'),
                        _migrationFiltered: json().internal()
                                .name('Migration Filtered')
                                .description('Filtered subset of the migration payload after processing, retaining only fields relevant to the target entity structure'),
                ]).name('Migration').description('Interface providing migration-related metadata fields for tracking data imported from legacy systems')
        )
    }

}

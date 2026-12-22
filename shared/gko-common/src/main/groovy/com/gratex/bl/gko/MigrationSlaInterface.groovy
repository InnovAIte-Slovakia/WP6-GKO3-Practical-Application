// Generated/modified by AI Kilo, used model litellm/google/claude-sonnet-4-6
package com.gratex.bl.gko


import com.gratex.bl.model.EntityModel
import groovy.transform.CompileStatic
import org.springframework.stereotype.Component

import static com.gratex.bl.dsl.DslFactory.*

@CompileStatic
@Component
class MigrationSlaInterface extends EntityModel {
    @Override
    def init() {
        from(
                object([
                        _migrationSla: json().internal()
                                .name('Migration SLA')
                                .description('Raw JSON payload from the legacy SLA system import, stored internally and not exposed through the public API'),
                ]).name('Migration SLA').description('Interface providing SLA-specific migration metadata fields for tracking SLA data imported from legacy systems')
        )
    }

}

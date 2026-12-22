// Generated/modified by AI Kilo, used model litellm/google/claude-sonnet-4-6
package com.gratex.bl.gko

import com.gratex.bl.interfaces.persistence.EntityRepository
import com.gratex.bl.interfaces.security.UserInfoRepository
import com.gratex.bl.model.EntityModel
import groovy.transform.CompileStatic
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.stereotype.Component
import org.springframework.context.annotation.Lazy

import static com.gratex.bl.dsl.DslFactory.*

@CompileStatic
@Component
class DivisionModel extends EntityModel implements ClassType {

    @Autowired
    GkoEnumEntity gkoEnumEntity

    @Autowired
    @Lazy
    UserInfoRepository userInfoRepository

    @Autowired
    MigrationInterface migrationInterface

    @Autowired
    MigrationSlaInterface migrationSlaInterface

    @Override
    def init() {
        from(gkoEnumEntity.model,
                migrationInterface.model,
                migrationSlaInterface.model,
                object([
                        code: string().required().entityId().createIndex(true)
                                .name('Code')
                                .description('Unique division code used as the primary identifier and entity ID'),
                        approvers: array(string().ref(userInfoRepository))
                                .name('Approvers')
                                .description('List of users authorised to approve requests at the division level'),
                ]).name('Division').description('Lookup table of company divisions used for organisational structure and approver resolution')
        ).json(false)
    }

    @Override
    String getClassType() { 'DIV' }
}

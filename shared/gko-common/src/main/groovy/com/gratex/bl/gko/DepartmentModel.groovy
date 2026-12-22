// Generated/modified by AI Kilo, used model litellm/google/claude-sonnet-4-6
package com.gratex.bl.gko

import com.gratex.bl.interfaces.persistence.EntityRepository
import com.gratex.bl.interfaces.security.UserInfoRepository
import com.gratex.bl.model.EntityModel
import groovy.transform.CompileStatic
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.context.annotation.Lazy
import org.springframework.stereotype.Component

import static com.gratex.bl.dsl.DslFactory.*


@CompileStatic
@Component
class DepartmentModel extends EntityModel implements ClassType {

    @Autowired
    GkoEnumEntity gkoEnumEntity

    @Autowired
    @Lazy
    UserInfoRepository userInfoRepository

    @Autowired
    EntityRepository divisionRepository

    @Override
    def init() {
        from(gkoEnumEntity.model,
                object([
                        code: string().required().entityId().createIndex(true)
                                .name('Code')
                                .description('Unique department code used as the primary identifier and entity ID'),
                        division: string().ref(divisionRepository)
                                .name('Division')
                                .description('The company division this department belongs to'),
                        approvers: array(string().ref(userInfoRepository))
                                .name('Approvers')
                                .description('List of users authorised to approve requests originating from this department'),
                ]).name('Department').description('Lookup table of company departments used for organisational structure and request routing')
        ).json(false)
    }

    @Override
    String getClassType() { 'DEP' }
}

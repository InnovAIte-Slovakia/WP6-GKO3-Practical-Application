// Generated/modified by AI Kilo Code 7.8.1-gratex-019, used model litellm/deepseek-v4.1-flash
package com.gratex.bl.gko.iso

import com.gratex.bl.gko.ClassType
import com.gratex.bl.gko.GkoEnumEntity
import com.gratex.bl.interfaces.persistence.EntityRepository
import com.gratex.bl.model.EntityModel
import com.gratex.bl.utils.GkoUtils
import groovy.transform.CompileStatic
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.stereotype.Component

import static com.gratex.bl.dsl.DslFactory.*

@CompileStatic
@Component
class ProgramNameModel extends EntityModel implements ClassType {

    @Autowired
    GkoEnumEntity gkoEnumEntity

    @Autowired(required = false)
    EntityRepository educationProgramRepository

    @Override
    def init() {
        from(
                gkoEnumEntity.model,
                object([
                        educationProgram: string().ref(educationProgramRepository)
                ])
        ).json(false)
                .initRule('generateId', ctx -> {
                    Map map = (Map) ctx.entity
                    map.code = GkoUtils.generateEntityCode(ctx, getClassType())
                })
    }

    @Override
    String getClassType() { 'PN' }
}

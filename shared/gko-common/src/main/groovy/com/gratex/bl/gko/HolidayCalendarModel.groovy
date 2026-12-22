// Generated/modified by AI Kilo Code, used model litellm/deepseek-v4.1-flash
package com.gratex.bl.gko

import com.gratex.bl.interfaces.persistence.EntityRepository
import com.gratex.bl.model.EntityModel
import com.gratex.bl.utils.GkoUtils
import groovy.transform.CompileStatic
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.stereotype.Component

import static com.gratex.bl.dsl.DslFactory.*

@CompileStatic
@Component
class HolidayCalendarModel extends EntityModel implements ClassType {

    @Autowired
    GkoEnumEntity gkoEnumEntity

    @Override
    def init() {
          from(gkoEnumEntity.model,
                                object([
                                        googleCalendarCodes  : array(string()).required(),
                                        default:            bool().required().defaultValue(false)

                                ]).name('Holiday Calendar').description('Lookup table of holiday calendar that holds reference to Google Calendar used to compute business days')
        ).json(false)
                .initRule('generateId', ctx -> {
                    Map map = (Map) ctx.entity
                    if ( !map.code)
                        map.code = GkoUtils.generateEntityCode(ctx, getClassType())
                })
    }

    @Override
    String getClassType() { 'CAL' }
}

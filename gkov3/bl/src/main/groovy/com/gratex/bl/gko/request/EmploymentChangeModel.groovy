// Generated/modified by AI Kilo Code 7.8.27, used model litellm/deepseek-v4.1-flash
// Modified by AI Kilo Code 7.4.22-gratex-016, used model deepseek-v4.1-flash: implement RequestItemDates
package com.gratex.bl.gko.request

import com.gratex.bl.gko.ClassType
import com.gratex.bl.interfaces.EntityContext
import com.gratex.bl.interfaces.TransactionContext
import com.gratex.bl.interfaces.persistence.EntityRepository
import com.gratex.bl.model.EntityModel
import com.gratex.bl.object.MapExt
import groovy.transform.CompileStatic
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.stereotype.Component


import static com.gratex.bl.dsl.DslFactory.*

@CompileStatic
@Component
class EmploymentChangeModel extends EntityModel implements ClassType, RequestItemDates {
    @Autowired
    RequestItemInterface requestItemInterface

    @Autowired
    EntityRepository departmentRepository

    @Autowired
    EntityRepository workingHoursRepository

    @Autowired
    EntityRepository gkoUserInfoRepository

    @Override
    def init() {
        from(
                requestItemInterface.model,
                object([
                        department  : string().ref(departmentRepository).required()
                                .name('Department')
                                .description('New department to which the employee is being transferred as part of the employment change'),
                        dateFrom    : date().required()
                                .name('Date From')
                                .description('Effective date from which the employment change (department, working hours, or team leader) takes effect'),
                        workingHours: string().ref(workingHoursRepository).required()
                                .name('Working Hours')
                                .description('New working hours arrangement for the employee after the change (e.g. full-time, part-time)'),
                        teamLeader  : string().ref(gkoUserInfoRepository).required()
                                .name('Team Leader')
                                .description('Username or name of the new direct team leader to whom the employee will report after the change')
                ]).name('Employment Change').description('Represents a request to modify an existing employee\'s working conditions, such as a change of department, working hours arrangement, or team leader')
        ).inputRule(function('resolveDivision')
                .name('Resolve Division')
                .description('Derives the division from the department whenever the department is provided on create or changed on update, so the stored division always matches the requested department'), ctx -> {
                    resolveDivision(ctx)
                })
                .inputRule(function('validateTeamLeaderRole')
                        .name('Validate Team Leader Role')
                        .description('Verifies that the user selected as team leader has the GTI_TEAMLEADER role assigned whenever the teamLeader field is provided'), ctx -> {
                            requestItemInterface.validateTeamLeaderRole(ctx)
                        })
                .json(false)
    }

    private void resolveDivision(EntityContext ctx) {
        Map map = ctx.valueMap
        if (!map.containsKey('department')) {
            return
        }

        String departmentCode = refCode(map.department)
        if (!departmentCode) {
            return
        }

        def department = departmentRepository.getByEntityId(departmentCode)
        String divisionCode = refCode(department?.get('division'))
        if (divisionCode) {
            map.division = divisionCode
        }
    }

    private static String refCode(Object value) {
        if (value instanceof Map) {
            return (value as Map).get('code') as String
        }
        return value as String
    }

    @Override
    Map<String, Object> resolveRequestItemDates(MapExt map, TransactionContext tctx) {
        return [
            startDate: map.get('dateFrom'),
            dueDate  : null,
            timeFrom: tctx.getLocalDateTime(map.date('dateFrom')),
            timeTo  : tctx.getLocalDateTime(map.date('dateFrom').plusDays(1))
        ]
    }

    @Override
    String getClassType() { 'EMPC' }
}

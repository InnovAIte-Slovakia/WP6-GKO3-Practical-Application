// Generated/modified by AI Kilo Code 7.8.27, used model litellm/deepseek-v4.1-flash
package com.gratex.bl.gko.request

import com.gratex.bl.gko.ClassType
import com.gratex.bl.interfaces.EntityContext
import com.gratex.bl.interfaces.TransactionContext
import com.gratex.bl.interfaces.persistence.EntityRepository
import com.gratex.bl.interfaces.security.UserInfoRepository
import com.gratex.bl.model.EntityModel
import com.gratex.bl.object.MapExt
import groovy.transform.CompileStatic
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.stereotype.Component

import java.time.LocalDate
import java.time.LocalDateTime
import java.time.LocalTime

import static com.gratex.bl.dsl.DslFactory.*

//ToDo - vo vsetkych stavoch aby vedeli editovat ss_pmo, fin_hrmghead, fin_hrmgdirector
//
@CompileStatic
@Component
class EmploymentModel extends EntityModel implements ClassType, RequestItemDates {
    @Autowired
    RequestItemInterface requestItemInterface

    @Autowired
    EntityRepository departmentRepository

    @Autowired
    EntityRepository employmentPositionRepository

    @Autowired
    EntityRepository employmentContractRepository

    @Autowired
    EntityRepository workingHoursRepository

    @Autowired
    EntityRepository trialPeriodRepository

    @Autowired
    EntityRepository computerTypeRepository

    @Autowired
    UserInfoRepository userInfoRepository

    @Override
    def init() {
        from(
                requestItemInterface.model.override('requester', prop ->
                        prop.asProperty().calculated()),
                object([
                        name              : string().required()
                                .name('Name')
                                .description('Full name of the new employee being onboarded'),
                        department        : string().ref(departmentRepository).required()
                                .name('Department')
                                .description('Department to which the new employee will be assigned'),
                        employmentPosition: string().ref(employmentPositionRepository).required()
                                .name('Employment Position')
                                .description('Job position or role that the new employee will hold'),
                        dateFrom          : date().required()
                                .name('Date From')
                                .description('Start date of the employment contract; the first working day of the new employee'),
                        dateTo            : date()
                                .name('Date To')
                                .description('End date of the employment contract; left empty for indefinite-period contracts'),
                        employmentContract: string().ref(employmentContractRepository).required()
                                .name('Employment Contract')
                                .description('Type of employment contract offered to the new employee (e.g. indefinite period, fixed-term)'),
                        workingHours      : string().ref(workingHoursRepository).required()
                                .name('Working Hours')
                                .description('Working hours arrangement for the new employee (e.g. full-time, part-time)'),
                        trialPeriod       : string().ref(trialPeriodRepository).required()
                                .name('Trial Period')
                                .description('Duration of the probationary period agreed for this employment (e.g. 1 month, 3 months, 6 months)'),
                        teamLeader        : string().ref(userInfoRepository)
                                .name('Team Leader')
                                .description('Username or name of the direct team leader to whom the new employee will report'),
                        computerType      : string().ref(computerTypeRepository)
                                .name('Computer Type')
                                .description('Hardware configuration of the computer to be provisioned for the new employee')
                ]).name('Employment').description('Represents a new employee onboarding request, capturing the position, department, contract terms, working hours, trial period, team lead, and required computer hardware')
        ).initRule(function('currentRequester')
                .name('Current Requester')
                .description('Sets the requester to the currently logged-in user; the field is read-only and cannot be supplied by the client'), ctx -> {
                    Map map = (Map) ctx.entity
                    map.requester = ctx.transactionContext.currentUser
                })
                .inputRule(function('resolveDivision')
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
        LocalDate dateTo = map.date('dateTo')
        return [
            startDate: map.get('dateFrom'),
            dueDate  : map.get('dateTo'),
            timeFrom: tctx.getLocalDateTime(map.date('dateFrom')),
            timeTo  : tctx.getLocalDateTime(dateTo ? dateTo.plusDays(1) : null)
        ]
    }

    @Override
    String getClassType() { 'EMP' }
}

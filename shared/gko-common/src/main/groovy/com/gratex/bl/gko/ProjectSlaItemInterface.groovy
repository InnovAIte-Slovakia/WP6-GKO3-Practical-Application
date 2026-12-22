// Generated/modified by AI Kilo, used model litellm/google/claude-sonnet-4-6
package com.gratex.bl.gko

import com.gratex.bl.interfaces.persistence.EntityRepository
import com.gratex.bl.interfaces.security.UserInfoRepository
import com.gratex.bl.model.EntityModel
import groovy.transform.CompileStatic
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.context.annotation.Lazy
import org.springframework.stereotype.Component

import java.time.LocalTime

import static com.gratex.bl.dsl.DslFactory.*

@CompileStatic
@Component
class ProjectSlaItemInterface extends EntityModel {

    @Autowired
    UserInfoRepository userInfoRepository

    @Autowired @Lazy
    EntityRepository currencyEnumRepository, holidayCalendarRepository,
            projectLobRepository,
                     projectPriorityRepository,
                     serviceTypeRepository

    @Override
    def init() {
        object([
                //slaProjectItems: object([
                //NEPOUZITE NA SLA
//                        analysts                           : array(string().ref(userInfoRepository))
//                            .description("User assigned as analyst for this SLA project. References the user info code table."),
                currency          : string().ref(currencyEnumRepository)
                        .name('Currency')
                        .description("Currency used for pricing and financial calculations on this SLA project. References the currency enum code table."),
                //Migration -> solver
//                        developers                         : array(string().ref(userInfoRepository))
//                            .description("User assigned as developer for this SLA project. References the user info code table."),
                //NEPOUZITE NA SLA
                //infrastructureSolvers              : array(string().ref(userInfoRepository))
                //    .description("User responsible for infrastructure-related tasks on this SLA project. References the user info code table."),

                //ToDo ? Som admin ?
                //officeUsers                        : array(string().ref(userInfoRepository))
                //    .description("Office user assigned to this SLA project. References the user info code table."),
                //Migration -> admin
//                        projectManagers                    : array(string().ref(userInfoRepository))
//                            .description("User assigned as project manager for this SLA project. References the user info code table."),
                //NEPOUZITE NA SLA
//                        subcontractorUsers                 : array(string().ref(userInfoRepository))
//                            .description("Subcontractor user assigned to this SLA project. References the user info code table."),
                supervisor        : string().ref(userInfoRepository)
                        .name('Supervisor')
                        .description("User assigned as supervisor for this SLA project. References the user info code table."),
                //NEPOUZITE NA SLA
//                        sla2StageApprovers                 : array(string().ref(userInfoRepository))
//                            .description("User designated as the second-stage approver in the SLA approval workflow. References the user info code table."),
//                        testers                            : array(string().ref(userInfoRepository))
//                            .description("User assigned as tester for this SLA project. References the user info code table."),
                "vatTax"          : int32().minimum(0).maximum(100)
                        .name('VAT Tax')
                        .description("VAT tax rate applicable to this SLA project, expressed as a percentage between 0 and 100."),
//                        salesUsers                         : array(string().ref(userInfoRepository))
//                            .description("Sales user assigned to this SLA project. References the user info code table."),
                customerProjectId : string()
                        .name('Customer Project Id')
                        .description("External project identifier assigned by the customer, used for cross-referencing with the customer's own systems."),
                priceExcludingVat : decimal().minimum(0)
                        .name('Price Excluding VAT')
                        .description("Contract price for this SLA project excluding VAT, expressed in the project's currency."),
                businessHours     : object([
                        from: time().required()
                                .name('From')
                                .description('Start time of business hours (inclusive)'),
                        to  : time().required()
                                .name('To')
                                .description('End time of business hours (exclusive)'),
                ]).name('Business Hours'),
                "holidayCalendar"  : string().ref(holidayCalendarRepository)
                        .description("The customer holiday calendar. If not specified, the default calendar country is selected"),
                projectStart      : date()
                        .name('Project Start')
                        .description('The official start date of the SLA project contract'),

                defaultLob        : string().ref(projectLobRepository),
                defaultPriority   : string().ref(projectPriorityRepository),
                defaultServiceType: string().ref(serviceTypeRepository),

                //]).description("SLA-specific project configuration including assigned team members by role, pricing, VAT rate, currency, and customer project reference.")
        ]).description("Extension interface adding SLA project configuration fields to a project entity. Captures role assignments (analysts, developers, testers, managers, etc.), financial settings (price, VAT, currency), and SLA workflow settings.")
                .inputValidation(function('businessHoursInterval')
                        .name('Validate Business Hours Interval')
                        .description('Validates that the business hours from time is strictly before the to time; raises an error when from >= to'), ctx -> {
                    if (ctx.entityMap.businessHours) {
                        LocalTime from = ctx.entityMap.time('businessHours.from')
                        LocalTime to = ctx.entityMap.time('businessHours.to')
                        if (from >= to)
                            ctx.error('business hours from must be less than to')
                    }
                })
    }
}
/*
analysts, developers, infrastructureSolvers, officeUsers, projectManagers, subcontractorUsers, subcontractorUsers, supervisors, sla2StageApprovers, testers, salesUsers

applicationFeatures -- ignored for now, if someone will miss it, we reimplement it. ->a colleague idea :D

module.exports.projectInput = extend({
	analysts : list(0, undefined, codeTable),
	applicationFeatures : list(0, undefined, codeTable),
	businessHours : list(1, undefined, businessHoursInput),
	calendars : list(1, undefined, codeTable),
	code : entityId.withPattern('^[a-zA-Z0-9_.-]+$'),
	company : codeTable,
	currency : codeTable,
	customerProjectId : stringN,
	developers : list(0, undefined, codeTable),
	infrastructureSolvers : list(0, undefined, codeTable),
	mail : stringN,
	name : localizedString,
	officeUsers : list(0, undefined, codeTable),
	parentProject : codeTableN,
	pathToRepos : stringN,
	priceExcludingVat : decimalN,
	projectEnd : dateN,
	projectManagers : list(0, undefined, codeTable),
	projectStart : date,
	providerCompany : codeTable,
	salesUsers : list(0, undefined, codeTable),
	storage : codeTable,
	subcontractorUsers : list(0, undefined, codeTable),
	supervisors : list(0, undefined, codeTable),
	testers : list(0, undefined, codeTable),
	type : codeTableN.withPattern('^[a-zA-Z0-9_.-]+$'),
	vatTax : integer.withMin(0).withMax(100)
}, editableCodeTableDefinitions.editableCodeTableInput);
*/

// Generated/modified by AI Kilo Code, used model litellm/deepseek-v4.1-flash
// Modified by AI Kilo Code 7.8.27, used model litellm/deepseek-v4.1-flash: added the named `calculation` property (nextBusinessDayEnd) replacing legacy scripts
package com.gratex.bl.gko

import com.gratex.bl.interfaces.persistence.EntityRepository
import com.gratex.bl.model.EntityModel
import com.gratex.bl.utils.GkoUtils
import groovy.transform.CompileStatic
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.stereotype.Component

import static com.gratex.bl.dsl.DslFactory.*

/**
 * Migration of the legacy SLA "NextStepDateConfig" (classType NSDC).
 *
 * Legacy source:
 *   /home/user/workspace/sla/BL/upm2-app/src/main/java/com/gratex/bl/gkoslamt/sla/mt/domain/model/NextStepDateConfig.java
 *   /home/user/workspace/sla/BL/upm2-app/src/main/java/com/gratex/bl/gkoslamt/sla/mt/domain/model/NextStepDateConfigItem.java
 *   collection: sla.mt.nextstepdateconfig (predecessor: sla.mt.nextstephours)
 *
 * NOTES / OPEN POINTS (to be resolved by the team):
 *  - Legacy config had a workflow state (createProcess/NSDC). The new code tables are plain CRUD,
 *    therefore there is no "state" field here; "disabled" comes from GkoEnumEntity.
 *  - Legacy filters actions/fromStates/toStates/property referenced global Action/State/Property code tables.
 *    The new application has per-workflow state enums and no global Action/Property code tables yet,
 *    so these fields are stored as string arrays. Validation against the concrete workflow must be
 *    added later (see NextStepDateService / NextStepDateWorkflowExtension).
 *  - Legacy allowed "script" (a Groovy script resource). Scripts are NOT executed by the new
 *    runtime (security/architecture risk). The supported legacy script behaviour is exposed as
 *    the named `calculation` property instead (currently: nextBusinessDayEnd).
 *  - IMPORTANT: The legacy configuration is HOURS based (hours / cumulatedHours). There is no
 *    "nextStepDays" model in the legacy code. If the business now requires a DAYS unit, add a
 *    `days` field and define whether it means calendar days or business days (and rounding).
 *  - Data is NOT seeded here on purpose. A writable code table with data() would become read-only
 *    (CoreEnumFullCacheRepository ignores DB data when modelBean.data() returns non-null).
 *    Existing rows must be migrated from Mongo (sla.mt.nextstepdateconfig) or inserted through the API.
 */
@CompileStatic
@Component
class NextStepDateConfigModel extends EntityModel  implements ClassType{

    @Autowired
    GkoEnumEntity gkoEnumEntity

    @Autowired
    EntityRepository projectRepository

    @Autowired
    EntityRepository serviceTypeRepository

    @Autowired
    EntityRepository projectPriorityRepository

    @Override
    def init() {
        from(gkoEnumEntity.model,
                object([
                        project       : string().ref(projectRepository).required()
                                .name('Projects')
                                .description('Projects (and their descendants) for which this configuration applies'),
                        actions       : array(string())
                                .name('Actions')
                                .description('Workflow action names this item applies to; empty means all actions'),
                        fromStates    : array(string())
                                .name('From States')
                                .description('Source workflow states this item applies to; empty means all states'),
                        toStates      : array(string())
                                .name('To States')
                                .description('Target workflow states this item applies to; empty means all states'),
                        serviceTypes  : array(string().ref(serviceTypeRepository))
                                .name('Service Types')
                                .description('SLA service types this item applies to; empty means all service types'),
                        priorities    : array(string().ref(projectPriorityRepository))
                                .name('Priorities')
                                .description('Customer/business priorities this item applies to; empty means all priorities'),
                        hours         : int32()
                                .name('Hours')
                                .description('Number of business hours to add to the current transaction time'),
                        cumulatedHours: int32()
                                .name('Cumulated Hours')
                                .description('Number of business hours to add on top of the remaining business time until the current next step date'),
                        property      : string()
                                .name('Property')
                                .description('Name of a date/time property on the SLA item to use as the next step date (rounded up to minute)'),
                        calculation   : string()
                                .name('Calculation')
                                .description('Named calculation applied to the transaction time. Supported value: nextBusinessDayEnd (end of the next business day, skipping non-working days and holidays)'),
                        unset         : bool().defaultValue(false)
                                .name('Unset')
                                .description('Clears the next step date'),
                        previous      : bool().defaultValue(false)
                                .name('Set Previous')
                                .description('Recomputes the next step date from the latest previous transition that is not configured with "previous"'),
                        businessHours : bool().defaultValue(false)
                                .name('Calculated for Business Hours')
                                .description('Calculated within customer Business Hours time only'),
                        critical24x7  : bool().defaultValue(false)
                                .name('Critical Incidents handled 24x7')
                                .description('Critical Incidents handled 24x7'),

//                                script: string().maxLength(1024)
//                                        .name('Script')
//                                        .description('Legacy Groovy script resource returning a LocalDateTime. DEPRECATED - prefer a named rule/function'),

                ]).name('Next Step Date Config')
                        .description('Defines how the next step date is calculated on SLA workflow transitions (migrated from legacy SLA NextStepDateConfig / NSDC)')
        ).json(false)
                .initRule(function('generateId')
                        .name('Generate Id')
                        .description('Generates a unique limit code with the LIMI prefix using GkoUtils.generateEntityCode, ensuring every limit record has a distinct identifier'), ctx -> {
                    ((Map) ctx.entity).code = GkoUtils.generateEntityCode(ctx, getClassType())
                })
                .inputValidation(function('validateItemCalculationSources')
                        .name('Validate Item Calculation Sources')
                        .description('Ensures every item has at least one calculation source and that property/unset/previous are mutually exclusive'), ctx -> {
                    // NOTE: The legacy implementation allowed hours + cumulatedHours + script to be combined
                    // (they were applied sequentially, script last). The new model replaces the script with
                    // the named `calculation` and keeps hours/cumulatedHours combinable. At least one
                    // source is required.


                    Map item = (Map) ctx.entityMap
                    int controlSources = 0
                    if (item.get('property') != null)
                        controlSources++
                    if (item.get('unset') == Boolean.TRUE)
                        controlSources++
                    if (item.get('previous') == Boolean.TRUE)
                        controlSources++

                    int calculationSources = 0
                    if (item.get('hours') != null)
                        calculationSources++
                    if (item.get('cumulatedHours') != null)
                        calculationSources++

                    String calculation = ((String) item.get('calculation'))?.trim()
                    if (calculation != null && calculation.isEmpty())
                        calculation = null
                    if (calculation != null)
                        calculationSources++

                    Set<String> supportedCalculations = ['nextBusinessDayEnd'] as Set<String>
                    if (calculation != null && !supportedCalculations.contains(calculation))
                        ctx.error("Next step date config item: unsupported calculation '${calculation}'; supported values: ${supportedCalculations.join(', ')}")

                    if (controlSources > 1)
                        ctx.error("Next step date config item: only one of property/unset/previous may be set")

                    Number hours = (Number) item.get('hours')
                    Number cumulatedHours = (Number) item.get('cumulatedHours')
                    if (hours != null && hours.intValue() < 0)
                        ctx.error("Next step date config item: hours must not be negative")
                    if (cumulatedHours != null && cumulatedHours.intValue() < 0)
                        ctx.error("Next step date config item: cumulatedHours must not be negative")

                    // property is an alternative calculation source; unset/previous are control sources
                    if (item.get('property') == null && calculationSources == 0 && controlSources == 0)
                        ctx.error("Next step date config item: at least one calculation source (hours, cumulatedHours, calculation, property, unset or previous) is required")

                })
    }

    @Override
    String getClassType() {
        return "NSDC"
    }
}

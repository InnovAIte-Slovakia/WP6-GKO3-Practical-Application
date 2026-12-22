// Generated/modified by AI Kilo, used model litellm/google/claude-sonnet-4-6
package com.gratex.bl.gko

import com.gratex.bl.interfaces.persistence.EntityRepository
import com.gratex.bl.model.EntityModel
import com.gratex.bl.utils.GkoUtils
import groovy.transform.CompileStatic
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.stereotype.Component

import static com.gratex.bl.dsl.DslFactory.*

@CompileStatic
//@Component
class ContractModel extends EntityModel implements ClassType {

    @Autowired
    GkoEnumEntity gkoEnumEntity

    @Autowired
    MigrationInterface migrationInterface

    @Autowired
    MigrationSlaInterface migrationSlaInterface

    @Autowired
    EntityRepository projectRepository

    @Override
    def init() {
        from(gkoEnumEntity.model,
                migrationInterface.model,
                migrationSlaInterface.model,
                object([
                        projects : array(string().ref(projectRepository))
                                .name('Projects')
                                .description('List of project references covered by this contract'),
                        contractValidity: object([
                                start: date()
                                        .name('Start')
                                        .description('Start date from which this contract is effective'),
                                end  : date()
                                        .name('End')
                                        .description('End date after which this contract expires'),
                        ]).name('Contract Validity').description('Date range defining the period during which this contract is active'),
                        limits          : array(object([
                                code      : string()
                                        .name('Code')
                                        .description('Internal code identifying this service limit entry'),
                                name      : string()/*.localized()*/
                                        .name('Name')
                                        .description('Display name of this service limit, optionally localised'),
                                manhours  : decimal()
                                        .name('Manhours')
                                        .description('Maximum number of man-hours allocated for this service limit'),
                                serviceType: array(string())
                                        .name('Service Type')
                                        .description('List of service type codes to which this limit applies'),
                        ]))
                                .name('Limits')
                                .description('List of man-hour limits per service type defined in this contract'),
                        servicePrices   : array(object([
                                code : string()
                                        .name('Code')
                                        .description('Internal code identifying this service price entry'),
                                name : string()/*.localized()*/
                                        .name('Name')
                                        .description('Display name of the service being priced, optionally localised'),
                                price: object([
                                        junior: decimal()
                                                .name('Junior')
                                                .description('Hourly rate for a junior-level consultant on this service'),
                                        senior: decimal()
                                                .name('Senior')
                                                .description('Hourly rate for a senior-level consultant on this service'),
                                        expert: decimal()
                                                .name('Expert')
                                                .description('Hourly rate for an expert-level consultant on this service'),
                                ]).name('Price').description('Tiered pricing structure by consultant seniority for this service'),
                        ]))
                                .name('Service Prices')
                                .description('List of service types with their tiered pricing rates defined in this contract'),
                ]).name('Contract').description('Represents a business contract linking a customer company to a project, defining the contractual terms and billing basis')).json(false)
                .initRule(function('generateId')
                        .name('Generate Id')
                        .description('Generates a sequential entity code for the contract using the CONTRACT class type prefix and stores it on the entity map'), ctx -> {
                    ((Map) ctx.entity).code = GkoUtils.generateEntityCode(ctx, getClassType())
                })
    }


    @Override
    String getClassType() { 'CONTRACT' }
}

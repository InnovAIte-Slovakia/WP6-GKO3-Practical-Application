// Generated/modified by AI Kilo Code 7.8.1-gratex-019, used model litellm/deepseek-v4.1-flash
package com.gratex.bl.gko

import com.gratex.bl.model.EntityModel
import com.gratex.bl.utils.GkoUtils
import com.gratex.bl.workflow.model.WorkflowInterface
import groovy.transform.CompileStatic
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.stereotype.Component

import static com.gratex.bl.dsl.DslFactory.from
import static com.gratex.bl.dsl.DslFactory.function

@CompileStatic
@Component
/**
 * Represents implementation task during the implementation phase, delivery will be the application build
 */
class CompanyModel extends EntityModel implements ClassType {

    @Autowired
    GkoEnumEntity gkoEnumEntity

    @Autowired
    WorkflowInterface workflowInterface

    @Autowired
    MigrationInterface migrationInterface

    @Autowired
    MigrationSlaInterface migrationSlaInterface

    @Override
    def init() {
        def retVal = from(gkoEnumEntity.model,
                migrationInterface.model,
                migrationSlaInterface.model,).json(false)
                .initRule(function('generateId')
                        .name('Generate Id')
                        .description('Generates a sequential entity code for the company using the COM class type prefix and stores it on the entity map'), ctx -> {
                    String code = ctx.entity.string('code')
                    if ( code == null)
                        ctx.entity.code = GkoUtils.generateEntityCode(ctx, getClassType())
                })

        return retVal
    }

    @Override
    String getClassType() { 'COM' }
}

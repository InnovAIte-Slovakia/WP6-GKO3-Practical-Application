// Generated/modified by AI Kilo, used model litellm/google/claude-sonnet-4-6
package com.gratex.bl.gko.request

import com.gratex.bl.gko.ClassType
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
class EmploymentTerminationModel extends EntityModel implements ClassType, RequestItemDates {
    @Autowired
    RequestItemInterface requestItemInterface

    @Autowired
    EntityRepository reasonToTerminationRepository

    @Override
    def init() {
        from(
                requestItemInterface.model,
                object([
                        dateTo : date().required()
                                .name('Date To')
                                .description('Last working day of the employee; the date on which the employment contract ends'),
                        reasonToTermination : string().ref(reasonToTerminationRepository)/*.required()*/
                ]).name('Employment Termination').description('Represents a request to terminate an employee\'s contract, capturing the last working day and routing through an approval and processing workflow')
        ).json(false)
    }

    @Override
    Map<String, Object> resolveRequestItemDates(MapExt map, TransactionContext tctx) {
        return [
            startDate: null,
            dueDate  : map.get('dateTo'),
            timeFrom: null,
            timeTo  : tctx.getLocalDateTime(map.date('dateTo').plusDays(1))
        ]
    }

    @Override
    String getClassType() { 'ETR' }
}

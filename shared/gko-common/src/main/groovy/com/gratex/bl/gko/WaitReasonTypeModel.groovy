// Generated/modified by AI Kilo Code 7.8.1-gratex-019, used model litellm/deepseek-v4.1-flash
package com.gratex.bl.gko

import com.gratex.bl.model.EntityModel
import groovy.transform.CompileStatic
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.stereotype.Component

import static com.gratex.bl.dsl.DslFactory.*

@CompileStatic
@Component
class WaitReasonTypeModel extends EntityModel {

    @Autowired
    GkoEnumEntity gkoEnumEntity

    @Override
    def init() {
        from(gkoEnumEntity.model,
                object([
                        :
                ]).name('Wait Reason Type').description('Lookup table of reasons why a task or SLA item is blocked or waiting (e.g. Customer, Specification, Other Task)')
        ).json(false)
    }

    /*List<? extends Map> data() {
        [
                [
                        "code"    : "CUST",
                        "name"    : "Customer",
                        "internal": false
                ],
                [
                        "code"    : "SPEC",
                        "name"    : "Internal Specification",
                        "internal": true
                ],
                [
                        "code"    : "TASK",
                        "name"    : "Other Task on Project",
                        "internal": true
                ],
                [
                        "code"    : "TIME",
                        "name"    : "Time Resource",
                        "internal": true
                ],
                [
                        "code"    : "CANCEL",
                        "name"    : "Request for Cancellation in SLA2",
                        "internal": false
                ],
                [
                        "code"    : "TEST",
                        "name"    : "For Testing",
                        "internal": false
                ]
        ]
    }*/
}

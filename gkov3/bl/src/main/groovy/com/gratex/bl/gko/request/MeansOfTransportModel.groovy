// Generated/modified by AI Kilo Code 7.8.1-gratex-019, used model litellm/deepseek-v4.1-flash
package com.gratex.bl.gko.request

import com.gratex.bl.gko.GkoEnumEntity
import com.gratex.bl.model.EntityModel
import groovy.transform.CompileStatic
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.stereotype.Component

import static com.gratex.bl.dsl.DslFactory.from
import static com.gratex.bl.dsl.DslFactory.object

@CompileStatic
@Component
class MeansOfTransportModel extends EntityModel {

    @Autowired
    GkoEnumEntity gkoEnumEntity

    @Override
    def init() {
        from(gkoEnumEntity.model,
                object([
                        :
                ]).name('Means Of Transport').description('Lookup table of available means of transport for business trips (e.g. company car, plane, bus, train)')
        ).json(false)
    }

    /*List<? extends Map> data() {
        [
                [
                        code: "CAR",
                        name: "Company car"
                ],
                [
                        code: "PLN",
                        name: "Plane"
                ],
                [
                        code: "BUS",
                        name: "Bus"
                ],
                [
                        code: "TRN",
                        name: "Train"
                ]
        ]
    }*/
}

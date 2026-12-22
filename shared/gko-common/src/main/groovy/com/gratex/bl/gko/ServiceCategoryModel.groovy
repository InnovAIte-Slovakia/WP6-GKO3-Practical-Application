// Generated/modified by AI Kilo Code 7.8.1-gratex-019, used model litellm/deepseek-v4.1-flash
package com.gratex.bl.gko

import com.gratex.bl.model.EntityModel
import groovy.transform.CompileStatic
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.stereotype.Component

import static com.gratex.bl.dsl.DslFactory.from
import static com.gratex.bl.dsl.DslFactory.object

@CompileStatic
@Component
class ServiceCategoryModel extends EntityModel {

    @Autowired
    GkoEnumEntity gkoEnumEntity

    @Override
    def init() {
        from(gkoEnumEntity.model,
                object([
                        :
                ]).name('Service Category').description('Lookup table of SLA service categories classifying the nature of an SLA item (BUG, CHR, ENH, SUP)')
        ).json(false)
    }

    List<? extends Map> data() {
        [
                [
                        code: "BUG",
                        name: {
                            en: "BUG"
                        }
                ],
                [
                        code: "CHR",
                        name: {
                            en: "CHR"
                        }
                ],
                [
                        code: "ENH",
                        name: {
                            en: "ENH"
                        }
                ],
                [
                        code: "SUP",
                        name: {
                            en: "SUP"
                        }
                ]
        ]
    }
}

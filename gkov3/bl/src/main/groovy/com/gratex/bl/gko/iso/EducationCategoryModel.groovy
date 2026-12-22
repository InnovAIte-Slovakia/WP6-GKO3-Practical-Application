// Generated/modified by AI Kilo Code 7.8.1-gratex-019, used model litellm/deepseek-v4.1-flash
package com.gratex.bl.gko.iso

import com.gratex.bl.gko.GkoEnumEntity
import com.gratex.bl.model.EnumEntity
import groovy.transform.CompileStatic
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.stereotype.Component

import static com.gratex.bl.dsl.DslFactory.*

@CompileStatic
@Component
class EducationCategoryModel extends EnumEntity {

    @Autowired
    GkoEnumEntity gkoEnumEntity

    @Override
    def init() {
        from(gkoEnumEntity.model, object([:])).json(false)
    }

    List<? extends Map> data() {
        [
                [
                        code: "001",
                        name: [
                                en: "Certificate"
                        ]
                ],
                [
                        code: "002",
                        name: [
                                en: "Exam"
                        ]
                ],
                [
                        code: "003",
                        name: [
                                en: "Trainings/Workshops"
                        ]
                ],
                [
                        code: "004",
                        name: [
                                en: "Conferences/Seminars"
                        ]
                ],
                [
                        code: "005",
                        name: [
                                en: "Others"
                        ]
                ]
        ]
    }
}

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
class AbsenceTypeModel extends EntityModel {

    @Autowired
    GkoEnumEntity gkoEnumEntity

    @Override
    def init() {
        from(gkoEnumEntity.model,
                object([
                        :
                ]).name('Absence Type').description('Lookup table of absence categories that employees can report (e.g. Home Office, Private Absence, Doctor, Sick Leave, Course Attendance)')
        ).json(false)
    }

    /*List<? extends Map> data() {
        [
                [
                        code: "HO",
                        name: {
                            en: "Home Office"
                        }
                ],
                [
                        code: "Privat",
                        name: {
                            en: "Private Absence"
                        }
                ],
                [
                        code: "Doctor",
                        name: {
                            en: "Doctor"
                        }
                ],
                [
                        code: "DoctorAcc",
                        name: {
                            en: "Doctor Accompaniment"
                        }
                ],
                [
                        code: "FamMemTreat",
                        name: {
                            en: "Family Member Treatment"
                        }
                ],
                [
                        code: "SickLeave",
                        name: {
                            en: "Sick Leave"
                        }
                ],
                [
                        code: "Another",
                        name: {
                            en: "Another Reason according to Labour Code"
                        }
                ],
                [
                        code: "CourseAttendance",
                        name: {
                            en: "Course Attendance"
                        }
                ]
        ]
    }*/
}

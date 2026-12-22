// Generated/modified by AI Kilo Code 7.8.1-gratex-019, used model litellm/deepseek-v4.1-flash
package com.gratex.bl.gko

import com.gratex.bl.model.EntityModel
import groovy.transform.CompileStatic
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.stereotype.Component

import static com.gratex.bl.dsl.DslFactory.*


@CompileStatic
@Component
class NoteTypeModel extends EntityModel implements ClassType {

    @Autowired
    GkoColorEnumEntity gkoColorEnumEntity

    @Override
    def init() {
        from(gkoColorEnumEntity.model, object([
                internal   : bool()
                        .name('Internal')
                        .description('Indicates this note type is for internal use only, not visible to customers'),
                restricted : bool()
                        .name('Restricted')
                        .description('Indicates this note type is restricted to specific roles and not visible to all project members')
        ]).name('Note Type').description('Defines a note category (e.g. description, comment, solution) with visibility flags controlling internal and restricted access'))
                .json(false)
    }

    @Override
    String getClassType() { 'NOTP' }

    /*List<? extends Map> data() {
        [
                [
                    "code" : "description",
                    "name" : "Description"

                ], [
                    "code" : "comment",
                    "name" : "Comment"

                ], [
                    "code" : "note",
                    "name" : "Note"

                ], [
                    "code" : "update",
                    "name" : "Update"

                ], [
                    "code" : "solution",
                    "name" : "Solution"

                ], [
                    "code" : "reasonToCancel",
                    "name" : "Reason to cancel"

                ], [
                    "code" : "reasonToWait",
                    "name" : "Reason to wait"

                ], [
                    "code" : "reasonToReturn",
                    "name" : "Reason to return back"

                ], [
                    "code" : "migration",
                    "name" : "Migration info"

                ], [
                    "code" : "pboNote",
                    "name" : "PBO note"

                ], [
                    "code" : "teamLeaderNote",
                    "name" : "Team Leader note"

                ], [
                    "code" : "userNote",
                    "name" : "User note"

                ], [
                    "code" : "workTime",
                    "name" : "Work Time"

                ], [
                    "code" : "projectSpecification",
                    "name" : "Project Specification"

                ], [
                    "code" : "customerCommunication",
                    "name" :  "Customer Communication"
                ]
        ]
    }*/
}

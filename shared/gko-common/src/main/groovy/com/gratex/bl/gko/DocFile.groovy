// Generated/modified by AI Kilo Code 7.8.1-gratex-019, used model litellm/deepseek-v4.1-flash
package com.gratex.bl.gko

import com.gratex.bl.interfaces.persistence.EntityRepository
import com.gratex.bl.model.DmsFile
import com.gratex.bl.model.EntityModel
import groovy.transform.CompileStatic
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.stereotype.Component

import static com.gratex.bl.dsl.DslFactory.*

@CompileStatic
@Component
class DocFile extends EntityModel {

    @Autowired
    DmsFile dmsFile

    @Autowired
    EntityRepository projectDocTypeRepository

    @Override
    def init() {
        from(dmsFile.model,
                object([
                        docFileId  : objectId().generated().itemId().required()
                                .name('Doc File Id')
                                .description('System-generated unique identifier for this document file attachment'),
                        docType    : string().ref(projectDocTypeRepository)
                                .name('Doc Type')
                                .description('Classification of this document file defining its purpose within the project or SLA entity'),
                        entityId   : string().parentRef().parentIdName('code')
                                .name('Entity Id')
                                .description('Identifier of the parent entity (by code) to which this file attachment belongs'),
                        commentId  : objectId().parentRef()
                                .name('Comment Id')
                                .description('Reference to the parent comment this file is attached to, when the attachment originates from a comment'),
                        noteId     : objectId().parentRef()
                                .name('Note Id')
                                .description('Reference to the parent note this file is attached to, when the attachment originates from a note'),
//                        workItemId : objectId().parentRef()
//                                .name('Work Item Id')
//                                .description('Reference to the parent work item this file is attached to'),
//                        communicationId : string().parentRef().parentIdName('code')
//                                .name('Communication Id')
//                                .description('Reference to the parent communication this file is attached to'),
                ]).name('Document File').description('Represents a file or document attachment linked to a project item or SLA entity')
        ).override ('dmsId', item ->
                item.asProperty().itemId(false) 
        ).json(false)
    }
}

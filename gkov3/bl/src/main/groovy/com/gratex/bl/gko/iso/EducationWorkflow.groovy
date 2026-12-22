// Generated/modified by AI Kilo Code 7.8.1-gratex-019, used model litellm/deepseek-v4.1-flash
package com.gratex.bl.gko.iso

import com.gratex.bl.gko.Dictionary
import com.gratex.bl.gko.GkoEnumEntity
import com.gratex.bl.model.WorkflowModel
import groovy.transform.CompileStatic
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.stereotype.Component

import static com.gratex.bl.dsl.DslFactory.*

@CompileStatic
@Component
class EducationWorkflow extends WorkflowModel {

    @Autowired
    EducationModel educationModel

    @Override
    def init() {
       return workflow()
                .name('Education')
                .description('Generic two-state lifecycle workflow for simple code-table entities that can be created and then closed')
                .start(action().name('Start').state('initial'))
               .model(educationModel.model)
                .states([
                initial: state()
                        .name(Dictionary.get('createCloseWorkflow.initial'))
                        .description('Entity is active and open; it can be updated or closed')
                        .color('state', 'yellow-700')
                        .actions([
                        update: action().model(educationModel.model)
                                .name('Update')
                                .description('Update the entity fields while it is in the initial state'),
                        close: action().state('closed')
                                .name('Close')
                                .description('Close the entity, marking it as no longer active')
                ]),
                closed: state()
                        .name(Dictionary.get('createCloseWorkflow.closed'))
                        .description('Entity has been closed; minor updates are still permitted for record-keeping')
                        .color('state', 'light-blue-400')
                        .actions([
                        update: action().model(educationModel.model)
                                .name('Update')
                                .description('Allow minor edits to the closed entity record for administrative purposes')
                ])
                ])
    }
}

// Generated/modified by AI Kilo Code 7.8.1-gratex-019, used model litellm/deepseek-v4.1-flash
package com.gratex.bl.gko

import com.gratex.bl.model.EntityModel
import com.gratex.bl.utils.GkoUtils
import groovy.transform.CompileStatic
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.stereotype.Component

import static com.gratex.bl.dsl.DslFactory.*

@CompileStatic
@Component
class IssueModel extends EntityModel implements ClassTypeHierarchy , CommunicationField {

    @Autowired
    TaskItemInterface taskItemInterface

    @Autowired
    SlaItemInterface slaItemInterface

    @Autowired
    CommunicationModel communicationModel

    @Override
    def init() {
        def base = from(
                taskItemInterface.model,
                slaItemInterface.model,
                object([
                        stepsToReproduceNote  : historyCommunicationField('stepsToReproduce', 'Steps to Reproduce'),
                ]).name('Issue').description('Represents a project-level issue or risk item that needs to be tracked and resolved within the project team')
        ).json(false)

        return GkoUtils.allUserInfoRef(base, '_revision.created.user', '_revision.modified.user')
    }

    @Override
    String getClassType() {
        return 'ISU'   // z Issue.classType
    }

    @Override
    List<String> getParentClassTypes() {
        return [ 'PRJ']
    }
}

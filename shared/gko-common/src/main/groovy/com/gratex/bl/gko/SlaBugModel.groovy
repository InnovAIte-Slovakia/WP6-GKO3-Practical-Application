// Generated/modified by AI Kilo Code 7.8.1-gratex-019, used model litellm/deepseek-v4.1-flash
package com.gratex.bl.gko

import com.gratex.bl.interfaces.persistence.EntityRepository
import com.gratex.bl.interfaces.security.UserInfoRepository
import com.gratex.bl.model.EntityModel
import com.gratex.bl.utils.GkoUtils
import groovy.transform.CompileStatic
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.stereotype.Component

import static com.gratex.bl.dsl.DslFactory.*

@CompileStatic
@Component
class SlaBugModel extends EntityModel implements ClassTypeHierarchy, CommunicationField {

    @Autowired
    TaskItemInterface taskItemInterface

    @Autowired
    SlaItemInterface slaItemInterface

    @Autowired
    UserInfoRepository userInfoRepository

    @Autowired
    EntityRepository projectPartsRepository

    @Autowired
    CommunicationModel communicationModel

    @Override
    def init() {
        def base =from(taskItemInterface.model, slaItemInterface.model, object([
                stepsToReproduceNote  : historyCommunicationField('stepsToReproduce', 'Steps to Reproduce'),
        ])
                .name('SLA Bug')
                .description('Represents a bug reported by a customer under an SLA agreement, tracked from initial registration through investigation, testing, service delivery, and acceptance')
        ).json(false)

        return GkoUtils.allUserInfoRef(base, '_revision.created.user', '_revision.modified.user')
    }

    @Override
    String getClassType() {
        return 'SBUG'
    }

    @Override
    List<String> getParentClassTypes() {
        return [ 'PRJ', 'SBUG', 'SCHR', 'ISU', 'SSUP']
    }
}

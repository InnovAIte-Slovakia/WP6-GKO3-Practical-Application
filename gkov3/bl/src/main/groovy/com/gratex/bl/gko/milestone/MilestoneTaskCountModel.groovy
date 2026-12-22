// Generated/modified by AI Kilo Code 7.8.27, used model deepseek-v4.1-flash
package com.gratex.bl.gko.milestone

import com.gratex.bl.dsl.DslObject
import com.gratex.bl.dsl.DslState
import com.gratex.bl.gko.Dictionary
import com.gratex.bl.gko.GkoColorEnumEntity
import com.gratex.bl.gko.MilestoneWorkflow
import com.gratex.bl.interfaces.persistence.EntityRepository
import com.gratex.bl.model.EntityModel
import com.gratex.bl.model.RevisionModel
import com.gratex.bl.object.MapExt
import groovy.transform.CompileStatic
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.stereotype.Component

import static com.gratex.bl.dsl.DslFactory.*

@CompileStatic
@Component
class MilestoneTaskCountModel extends EntityModel {

    @Autowired
    RevisionModel revisionModel

    @Autowired
    GkoColorEnumEntity gkoColorEnumEntity

    @Autowired
    EntityRepository milestoneRepository, milestoneStateRepository

    @Autowired
    EntityRepository projectRepository

    @Autowired
    MilestoneWorkflow milestoneWorkflow

    @Override
    def init() {
        DslObject result = from(object([
                code           : string().entityId().required(),
                parentProject  : string().ref(projectRepository),
                name           : string(),
                state          : string().ref(milestoneStateRepository),
                parentMilestone: string().ref(milestoneRepository),
                dueDate        : date(),
                initial        : int64(),
                inProgress     : int64(),
                waiting        : int64(),
                completed      : int64(),
                testing        : int64(),
                approved       : int64(),
                canceled       : int64(),
                total          : int64(),
                _revision      : revisionModel.model
        ])).json(false)
        return result
    }
}

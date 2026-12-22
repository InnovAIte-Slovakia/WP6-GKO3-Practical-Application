// Generated/modified by AI Kilo, used model litellm/google/claude-sonnet-4-6
package com.gratex.bl.gko


import com.gratex.bl.model.WorkflowModel
import groovy.transform.CompileStatic
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.stereotype.Component

import static com.gratex.bl.dsl.DslFactory.*

@CompileStatic
@Component
class MilestoneWorkflow extends WorkflowModel {

    @Autowired
    MilestoneModel milestoneModel

    @Override
    def init() {
        return workflow()
                .name('Milestone')
                .description('Manages the lifecycle of a project milestone from active work through completion, waiting, or cancellation')
                .start(action()
                        .name('Start')
                        .description('Entry point; creates the milestone and immediately places it in the in-progress state')
                        .state('inProgress'))
                .serviceModel(milestoneModel.model)
                .states([
                inProgress: state()
                        .name(Dictionary.get('milestoneWorkflow.inProgress'))
                        .description('Milestone is being actively worked on; tasks and deliverables are in progress')
                        .color('state', 'orange-700')
                        .actions([
                        update  : action().internal().model(milestoneModel.model)
                                .name('Update')
                                .description('Edit milestone details while it is actively in progress'),
                        cancel  : action().state('canceled')
                                .name('Cancel')
                                .description('Cancel the milestone, halting all active work permanently'),
                        complete: action().state('completed')
                                .name('Complete')
                                .description('Mark the milestone as completed once all deliverables are done'),
                        wait    : action().state('waiting')
                                .name('Wait')
                                .description('Put the milestone on hold, transitioning it to the waiting state')
                ]),
                canceled: state()
                        .name(Dictionary.get('milestoneWorkflow.canceled'))
                        .description('Milestone has been canceled; no further work is planned')
                        .color('state', 'gray-600')
                        .actions([
                        update: action().internal().model(milestoneModel.model)
                                .name('Update')
                                .description('Allow minor corrections to the canceled milestone record')
                ]),
                completed: state()
                        .name(Dictionary.get('milestoneWorkflow.completed'))
                        .description('Milestone has been fully delivered and marked as complete; can be returned to active work if needed')
                        .color('state', 'light-blue-400')
                        .actions([
                        update    : action().internal().model(milestoneModel.model)
                                .name('Update')
                                .description('Edit milestone details in the completed state'),
                        backToWork: action().state('inProgress')
                                .name('Back To Work')
                                .description('Return the completed milestone to in-progress if further work is required')
                ]),
                waiting: state()
                        .name(Dictionary.get('milestoneWorkflow.waiting'))
                        .description('Milestone is on hold, awaiting external input or unblocking conditions before work can resume')
                        .color('state', 'deep-orange-700')
                        .actions([
                        update    : action().internal().model(milestoneModel.model)
                                .name('Update')
                                .description('Edit milestone details while it is in the waiting state'),
                        backToWork: action().state('inProgress')
                                .name('Back To Work')
                                .description('Resume active work on the milestone, returning it to the in-progress state')
                ])
                ])
    }
}

/* ORIG : {
  "code": "milestoneProcess",
  "transitions": [
    {
      "action": "create",
      "defaultCreate": true,
      "to": "inProgress"
    },
    {
      "action": "cancel",
      "from": [
        "inProgress"
      ],
      "to": "canceled"
    },
    {
      "action": "complete",
      "from": [
        "inProgress"
      ],
      "to": "completed"
    },
    {
      "action": "wait",
      "from": [
        "inProgress"
      ],
      "to": "waiting"
    },
    {
      "action": "backToWork",
      "from": [
        "waiting"
      ],
      "to": "inProgress"
    },
    {
      "action": "backToWork",
      "from": [
        "completed"
      ],
      "to": "inProgress"
    }
  ]
} */

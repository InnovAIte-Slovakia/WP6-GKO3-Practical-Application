
# Milestone State Diagram (milestoneWorkflow)

![Milestone Workflow Diagram (milestoneWorkflow)](milestone-workflow-milestoneWorkflow.svg)



# Milestone Workflow (milestoneWorkflow)



## start state



### State Actions

| Action                      | Target State      | Description            | Roles                  | Predicates             | Rules                  |
|:----------------------------|-------------------|------------------------|------------------------|------------------------|------------------------|
| start | inProgress | Entry point; creates the milestone and immediately places it in the in-progress state |  |  |  |




## canceled state



### State Actions

| Action                      | Target State      | Description            | Roles                  | Predicates             | Rules                  |
|:----------------------------|-------------------|------------------------|------------------------|------------------------|------------------------|
| update | canceled | Allow minor corrections to the canceled milestone record |  |  |  |




## inProgress state



### State Actions

| Action                      | Target State      | Description            | Roles                  | Predicates             | Rules                  |
|:----------------------------|-------------------|------------------------|------------------------|------------------------|------------------------|
| cancel | canceled | Cancel the milestone, halting all active work permanently |  |  |  |
| wait | waiting | Put the milestone on hold, transitioning it to the waiting state |  |  |  |
| update | inProgress | Edit milestone details while it is actively in progress |  |  |  |
| complete | completed | Mark the milestone as completed once all deliverables are done |  |  |  |




## waiting state



### State Actions

| Action                      | Target State      | Description            | Roles                  | Predicates             | Rules                  |
|:----------------------------|-------------------|------------------------|------------------------|------------------------|------------------------|
| backToWork | inProgress | Resume active work on the milestone, returning it to the in-progress state |  |  |  |
| update | waiting | Edit milestone details while it is in the waiting state |  |  |  |




## completed state



### State Actions

| Action                      | Target State      | Description            | Roles                  | Predicates             | Rules                  |
|:----------------------------|-------------------|------------------------|------------------------|------------------------|------------------------|
| backToWork | inProgress | Return the completed milestone to in-progress if further work is required |  |  |  |
| update | completed | Edit milestone details in the completed state |  |  |  |

---

<!-- Generated/modified by AI Kilo Code 7.4.22-gratex-016, used model gti-litellm/deepseek-v4-flash -->

*Generated/modified by AI Kilo Code 7.4.22-gratex-016, used model gti-litellm/deepseek-v4-flash*

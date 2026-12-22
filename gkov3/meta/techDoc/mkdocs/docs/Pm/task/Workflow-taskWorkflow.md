
# Task State Diagram (taskWorkflow)

![Task Workflow Diagram (taskWorkflow)](task-workflow-taskWorkflow.svg)



# Task Workflow (taskWorkflow)



## start state



### State Actions

| Action                      | Target State      | Description            | Roles                  | Predicates             | Rules                  |
|:----------------------------|-------------------|------------------------|------------------------|------------------------|------------------------|
| start | initial | Entry point; creates the task and places it in the initial state awaiting a solver to start work | @projectMember, SS_PMO |  |  |




### Property Permissions by Action

| Action     | Access | Roles                 | Properties            | Denied |
|:-----------|:-------|:----------------------|:----------------------|:-------|
| start | write | — | waitingFor, progress, reasonToWaitNote | yes |




## canceled state



### State Actions

| Action                      | Target State      | Description            | Roles                  | Predicates             | Rules                  |
|:----------------------------|-------------------|------------------------|------------------------|------------------------|------------------------|
| restartWork | inProgress | Reopen the canceled task and resume active work | @projectAdmin, SS_PMO, @approver, @analyst, @solver |  |  |
| update | canceled | Edit task details in the approved state |  |  |  |




### Property Permissions by Action

| Action     | Access | Roles                 | Properties            | Denied |
|:-----------|:-------|:----------------------|:----------------------|:-------|
| update | write | @projectMember, SS_PMO | commentNote |  |
| update | write | SS_PMO, FIN_PPCGHEAD, FIN_PRJCONTROLLING | controllingItems |  |




## approved state



### State Actions

| Action                      | Target State      | Description            | Roles                  | Predicates             | Rules                  |
|:----------------------------|-------------------|------------------------|------------------------|------------------------|------------------------|
| restartWork | inProgress | Reopen the approved task and return it to in-progress if new issues are discovered | @projectAdmin, SS_PMO, @approver, @analyst, @solver, @tester |  |  |
| update | approved | Edit task details in the approved state |  |  |  |




### Property Permissions by Action

| Action     | Access | Roles                 | Properties            | Denied |
|:-----------|:-------|:----------------------|:----------------------|:-------|
| update | write | @projectMember, SS_PMO | commentNote |  |
| update | write | @projectAdmin | parentMilestone |  |
| update | write | SS_PMO, FIN_PPCGHEAD, FIN_PRJCONTROLLING | controllingItems |  |




## inProgress state



### State Actions

| Action                      | Target State      | Description            | Roles                  | Predicates             | Rules                  |
|:----------------------------|-------------------|------------------------|------------------------|------------------------|------------------------|
| cancel | canceled | Cancel the task while it is in progress | @projectAdmin, SS_PMO, @approver, @analyst |  |  |
| wait | waiting | Block the task and record a reason for waiting; requires the waitingFor field to be filled and allows the reason to be entered in reasonToWaitNote | @projectAdmin, SS_PMO, @approver, @analyst, @solver |  |  |
| forTesting | testing | Hand the completed work off to the tester for review | @projectAdmin, SS_PMO, @approver, @analyst, @solver |  |  |
| update | inProgress | Edit task details while the task is in progress |  |  |  |
| complete | completed | Mark the task as completed and set progress to 100% | @projectAdmin, SS_PMO, @approver, @analyst, @solver |  | Set Completed |
| backToInitial | initial | Return the task to the initial state, for example if it was started prematurely | @projectAdmin, SS_PMO, @approver, @analyst, @solver |  |  |




### Action Functions

| Type                  | Name                  | Description            | Implemented In Class   |
|:----------------------|-----------------------|------------------------|------------------------|
| rule | Set Completed | Sets the task progress field to 1.0 (100%) when the task is marked as completed | com.gratex.bl.gko.TaskWorkflow |




### Property Permissions by Action

| Action     | Access | Roles                 | Properties            | Denied |
|:-----------|:-------|:----------------------|:----------------------|:-------|
| update | write | @projectAdmin, SS_PMO | customerInternalSlaId |  |
| update | write | @projectAdmin, SS_PMO, @approver, @analyst, @projectApprover | solver, tester, analyst, approver, taskPriority, ranking, dueDate, parentMilestone |  |
| update | write | @projectMember, SS_PMO | workTimeNote, customerInternalSlaId, solutionNote, descriptionNote, taskType, customerNote, testCaseNote, commitNote, projectTags, commentNote, environment, name, parentItem, progress, category, startDate, lob |  |
| update | write | @solver | solver, tester |  |
| update | write | @tester | tester |  |
| update | write | @slaRequestTask | parentItem, taskType, customerInternalSlaId, taskPriority | yes |
| update | write | SS_PMO, FIN_PPCGHEAD, FIN_PRJCONTROLLING | controllingItems |  |




## waiting state



### State Actions

| Action                      | Target State      | Description            | Roles                  | Predicates             | Rules                  |
|:----------------------------|-------------------|------------------------|------------------------|------------------------|------------------------|
| cancel | canceled | Cancel the task while it is blocked in the waiting state | @projectAdmin, SS_PMO, @approver, @analyst |  |  |
| backToWork | inProgress | Resume active work on the task; clears the waitingFor field | @projectAdmin, SS_PMO, @approver, @analyst, @solver |  | Set Default Solver, Clear Waiting For |
| update | waiting | Edit task details while it is in the waiting state |  |  |  |




### Action Functions

| Type                  | Name                  | Description            | Implemented In Class   |
|:----------------------|-----------------------|------------------------|------------------------|
| rule | Set Default Solver | If no solver is explicitly set on the task, assigns the current user as the solver provided they are a member of the parent project | com.gratex.bl.gko.TaskWorkflow |
| rule | Clear Waiting For | Removes the waitingFor field from the task entity when the task resumes active work from the waiting state | com.gratex.bl.gko.TaskWorkflow |




### Property Permissions by Action

| Action     | Access | Roles                 | Properties            | Denied |
|:-----------|:-------|:----------------------|:----------------------|:-------|
| update | write | @projectAdmin, SS_PMO | customerInternalSlaId |  |
| update | write | @projectAdmin, SS_PMO, @approver, @analyst, @projectApprover | solver, tester, analyst, approver, taskPriority, ranking, dueDate, parentMilestone |  |
| update | write | @projectMember, SS_PMO | workTimeNote, customerInternalSlaId, solutionNote, descriptionNote, taskType, customerNote, testCaseNote, commitNote, projectTags, commentNote, environment, name, parentItem, progress, category, startDate, lob |  |
| update | write | @solver | solver, tester |  |
| update | write | @tester | tester |  |
| update | write | @slaRequestTask | parentItem, taskType, customerInternalSlaId, taskPriority | yes |
| update | write | SS_PMO, FIN_PPCGHEAD, FIN_PRJCONTROLLING | controllingItems |  |




## initial state



### State Actions

| Action                      | Target State      | Description            | Roles                  | Predicates             | Rules                  |
|:----------------------------|-------------------|------------------------|------------------------|------------------------|------------------------|
| cancel | canceled | Cancel the task from the initial state | @projectAdmin, SS_PMO, @approver, @analyst |  |  |
| wait | waiting | Block the task and record a reason for waiting; requires the waitingFor field to be filled and allows the reason to be entered in reasonToWaitNote | @projectAdmin, SS_PMO, @approver, @analyst, @solver |  |  |
| startWork | inProgress | Solver begins active work on the task; if no solver is set, the current user is assigned automatically | @projectAdmin, SS_PMO, @approver, @analyst, @solver |  | Set Default Solver |
| update | initial | Edit task details in the initial state |  |  |  |
| complete | completed | Mark the task as completed directly from the initial state without starting active work | @projectAdmin, SS_PMO, @approver, @analyst, @solver |  | Set Completed |




### Action Functions

| Type                  | Name                  | Description            | Implemented In Class   |
|:----------------------|-----------------------|------------------------|------------------------|
| rule | Set Default Solver | If no solver is explicitly set on the task, assigns the current user as the solver provided they are a member of the parent project | com.gratex.bl.gko.TaskWorkflow |
| rule | Set Completed | Sets the task progress field to 1.0 (100%) when the task is marked as completed | com.gratex.bl.gko.TaskWorkflow |




### Property Permissions by Action

| Action     | Access | Roles                 | Properties            | Denied |
|:-----------|:-------|:----------------------|:----------------------|:-------|
| update | write | @projectAdmin, SS_PMO | customerInternalSlaId |  |
| update | write | @projectAdmin, SS_PMO, @approver, @analyst, @projectApprover | solver, tester, analyst, approver, taskPriority, ranking, dueDate, parentMilestone |  |
| update | write | @projectMember, SS_PMO | workTimeNote, customerInternalSlaId, solutionNote, descriptionNote, taskType, customerNote, testCaseNote, commitNote, projectTags, commentNote, environment, name, parentItem, progress, category, startDate, lob |  |
| update | write | @solver | solver, tester |  |
| update | write | @tester | tester |  |
| update | write | @slaRequestTask | parentItem, taskType, customerInternalSlaId, taskPriority | yes |
| update | write | SS_PMO, FIN_PPCGHEAD, FIN_PRJCONTROLLING | controllingItems |  |




## testing state



### State Actions

| Action                      | Target State      | Description            | Roles                  | Predicates             | Rules                  |
|:----------------------------|-------------------|------------------------|------------------------|------------------------|------------------------|
| cancel | canceled | Cancel the task | @projectAdmin, SS_PMO, @approver, @analyst |  |  |
| backToWork | inProgress | Return the task to in-progress after testing reveals defects or incomplete work | @projectAdmin, SS_PMO, @approver, @analyst, @solver, @tester |  |  |
| update | testing | Edit task details while it is under testing |  |  |  |
| complete | completed | Mark the task as completed after successful testing | @projectAdmin, SS_PMO, @approver, @analyst, @solver, @tester |  | Set Completed |




### Action Functions

| Type                  | Name                  | Description            | Implemented In Class   |
|:----------------------|-----------------------|------------------------|------------------------|
| rule | Set Completed | Sets the task progress field to 1.0 (100%) when the task is marked as completed | com.gratex.bl.gko.TaskWorkflow |




### Property Permissions by Action

| Action     | Access | Roles                 | Properties            | Denied |
|:-----------|:-------|:----------------------|:----------------------|:-------|
| update | write | — | progress | yes |
| update | write | @projectAdmin, SS_PMO | customerInternalSlaId |  |
| update | write | @projectAdmin, SS_PMO, @approver, @analyst, @projectApprover | solver, tester, analyst, approver, taskPriority, ranking, dueDate, parentMilestone |  |
| update | write | @projectMember, SS_PMO | workTimeNote, customerInternalSlaId, solutionNote, descriptionNote, taskType, customerNote, testCaseNote, commitNote, projectTags, commentNote, environment, name, parentItem, progress, category, startDate, lob |  |
| update | write | @solver | solver, tester |  |
| update | write | @tester | tester |  |
| update | write | @slaRequestTask | parentItem, taskType, customerInternalSlaId, taskPriority | yes |
| update | write | SS_PMO, FIN_PPCGHEAD, FIN_PRJCONTROLLING | controllingItems |  |




## completed state



### State Actions

| Action                      | Target State      | Description            | Roles                  | Predicates             | Rules                  |
|:----------------------------|-------------------|------------------------|------------------------|------------------------|------------------------|
| cancel | canceled | Cancel the task | @projectAdmin, SS_PMO, @approver, @analyst |  |  |
| forTesting | testing | Send the completed task to the tester for formal review | @projectAdmin, SS_PMO, @approver, @analyst, @solver |  |  |
| backToWork | inProgress | Return the task to in-progress for further work, for example after a review reveals additional changes are needed | @projectAdmin, SS_PMO, @approver, @analyst, @solver, @tester |  |  |
| approve | approved | Approve the completed task, confirming the work meets acceptance criteria | @projectAdmin, SS_PMO, @approver, @analyst, @tester |  | syncSlaItem |
| update | completed | Edit task details in the completed state |  |  |  |




### Action Functions

| Type                  | Name                  | Description            | Implemented In Class   |
|:----------------------|-----------------------|------------------------|------------------------|
| rule | syncSlaItem |  | com.gratex.bl.gko.TaskWorkflow |




### Property Permissions by Action

| Action     | Access | Roles                 | Properties            | Denied |
|:-----------|:-------|:----------------------|:----------------------|:-------|
| update | write | — | progress | yes |
| update | write | @projectAdmin, SS_PMO | customerInternalSlaId |  |
| update | write | @projectAdmin, SS_PMO, @approver, @analyst, @projectApprover | solver, tester, analyst, approver, taskPriority, ranking, dueDate, parentMilestone |  |
| update | write | @projectMember, SS_PMO | workTimeNote, customerInternalSlaId, solutionNote, descriptionNote, taskType, customerNote, testCaseNote, commitNote, projectTags, commentNote, environment, name, parentItem, progress, category, startDate, lob |  |
| update | write | @solver | solver, tester |  |
| update | write | @tester | tester |  |
| update | write | @slaRequestTask | parentItem, taskType, customerInternalSlaId, taskPriority | yes |
| update | write | SS_PMO, FIN_PPCGHEAD, FIN_PRJCONTROLLING | controllingItems |  |

---

<!-- Generated/modified by AI Kilo Code 7.4.22-gratex-016, used model gti-litellm/deepseek-v4-flash -->

*Generated/modified by AI Kilo Code 7.4.22-gratex-016, used model gti-litellm/deepseek-v4-flash*

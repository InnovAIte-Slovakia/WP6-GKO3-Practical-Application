
# Leave State Diagram (leaveSDWorkflow)

![Leave Workflow Diagram (leaveSDWorkflow)](leave-workflow-leaveSDWorkflow.svg)



# Leave Workflow (leaveSDWorkflow)



## start state



### State Actions

| Action                      | Target State      | Description            | Roles                  | Predicates             | Rules                  |
|:----------------------------|-------------------|------------------------|------------------------|------------------------|------------------------|
| start | initial | Entry point of the SD leave workflow; applies only to SD division employees; resolves department approvers and routes the request to the initial state |  | Is SD Division | Resolve Approvers |




### Action Functions

| Type                  | Name                  | Description            | Implemented In Class   |
|:----------------------|-----------------------|------------------------|------------------------|
| rule | Resolve Approvers | Looks up the department-level approvers for the requester and assigns them to the approvers field for the initial review step | com.gratex.bl.gko.request.LeaveSDWorkflow |
| predicate | Is SD Division | Returns true when the requester's division is SD, routing the leave request through this SD-specific workflow instead of the standard leave workflow | jdk.proxy1. |




### Property Permissions by Action

| Action     | Access | Roles                 | Properties            | Denied |
|:-----------|:-------|:----------------------|:----------------------|:-------|
| start | write | SS_PMO, FIN_PEMGHEAD, FIN_HRMGHEAD, FIN_HRMGMEMBER, FIN_PEMGMEMBER | requester, dateTo, approvers, deputies, dateFrom, firstHalfDay, lastHalfDay, commentNote |  |
| start | write | — | dateTo, approvers, deputies, dateFrom, firstHalfDay, lastHalfDay, commentNote |  |




## canceled state



### State Actions

| Action                      | Target State      | Description            | Roles                  | Predicates             | Rules                  |
|:----------------------------|-------------------|------------------------|------------------------|------------------------|------------------------|
| update | canceled | Allows the approver to make minor corrections to the canceled leave record for administrative purposes | SS_PMO, @requester, @approver |  |  |




### Property Permissions by Action

| Action     | Access | Roles                 | Properties            | Denied |
|:-----------|:-------|:----------------------|:----------------------|:-------|
| update | write | SS_PMO, @requester, @approver | commentNote |  |




## approved state



### State Actions

| Action                      | Target State      | Description            | Roles                  | Predicates             | Rules                  |
|:----------------------------|-------------------|------------------------|------------------------|------------------------|------------------------|
| cancel | canceled | Revokes the full approval and withdraws the leave request to the canceled state | SS_PMO |  |  |
| reject | rejected | Revokes the full approval and moves the leave request to the rejected state | SS_PMO, @approver |  |  |
| update | approved | Allows the approver to make administrative corrections to the fully approved leave record | SS_PMO, @approver |  |  |




### Property Permissions by Action

| Action     | Access | Roles                 | Properties            | Denied |
|:-----------|:-------|:----------------------|:----------------------|:-------|
| cancel | write | SS_PMO, @requester | commentNote |  |
| reject | write | SS_PMO, @approver | commentNote |  |
| update | write | SS_PMO | requester, dateTo, approvers, deputies, dateFrom, firstHalfDay, lastHalfDay, commentNote |  |
| update | write | @approver | commentNote |  |




## inProgress state



### State Actions

| Action                      | Target State      | Description            | Roles                  | Predicates             | Rules                  |
|:----------------------------|-------------------|------------------------|------------------------|------------------------|------------------------|
| cancel | canceled | Withdraws the leave request during processing and moves it to the canceled state | SS_PMO |  |  |
| reject | rejected | Declines the leave request during processing and moves it to the rejected state | SS_PMO |  |  |
| approve | approvedByPMO | Department approver forwards the request for PMO division-level approval; switches the approvers to division-level contacts for the next review step | SS_PMO |  | Resolve Division Approvers |
| update | inProgress | Allows the approver to edit the leave request while it is being processed | SS_PMO |  |  |




### Action Functions

| Type                  | Name                  | Description            | Implemented In Class   |
|:----------------------|-----------------------|------------------------|------------------------|
| rule | Resolve Division Approvers | Replaces the current approvers with division-level approvers (PMO) for the requester, enabling the second-stage approval by the appropriate division authority | com.gratex.bl.gko.request.LeaveSDWorkflow |




### Property Permissions by Action

| Action     | Access | Roles                 | Properties            | Denied |
|:-----------|:-------|:----------------------|:----------------------|:-------|
| update | write | SS_PMO | dateTo, approvers, deputies, dateFrom, firstHalfDay, lastHalfDay, commentNote |  |




## initial state



### State Actions

| Action                      | Target State      | Description            | Roles                  | Predicates             | Rules                  |
|:----------------------------|-------------------|------------------------|------------------------|------------------------|------------------------|
| cancel | canceled | Withdraws the leave request and moves it to the canceled state; permitted for both the requester and the approver | SS_PMO, @requester, @approver |  |  |
| startWork | inProgress | Department approver begins processing the leave request and advances it to the in-progress state for further review | SS_PMO |  |  |
| reject | rejected | Declines the leave request at the initial stage and moves it to the rejected state | SS_PMO, @approver |  |  |
| update | initial | Allows the requester or approver to edit the leave request details while in the initial state | SS_PMO, @requester, @approver |  |  |




### Property Permissions by Action

| Action     | Access | Roles                 | Properties            | Denied |
|:-----------|:-------|:----------------------|:----------------------|:-------|
| update | write | SS_PMO | requester, dateTo, approvers, deputies, dateFrom, firstHalfDay, lastHalfDay, commentNote |  |
| update | write | @requester, @approver | dateTo, approvers, deputies, dateFrom, firstHalfDay, lastHalfDay, commentNote |  |




## rejected state



### State Actions

| Action                      | Target State      | Description            | Roles                  | Predicates             | Rules                  |
|:----------------------------|-------------------|------------------------|------------------------|------------------------|------------------------|
| update | rejected | Allows the approver to make minor edits to the rejected leave record for administrative or audit purposes | SS_PMO, @approver |  |  |




### Property Permissions by Action

| Action     | Access | Roles                 | Properties            | Denied |
|:-----------|:-------|:----------------------|:----------------------|:-------|
| update | write | SS_PMO, @approver | commentNote |  |




## approvedByPMO state



### State Actions

| Action                      | Target State      | Description            | Roles                  | Predicates             | Rules                  |
|:----------------------------|-------------------|------------------------|------------------------|------------------------|------------------------|
| cancel | canceled | PMO approver withdraws the leave request and moves it to the canceled state | SS_PMO, @requester |  |  |
| reject | rejected | PMO approver declines the leave request and moves it to the rejected state | SS_PMO, @approver |  |  |
| approve | approved | PMO approver grants final approval and advances the leave request to the approved state | SS_PMO, @approver |  |  |
| update | approvedByPMO | Allows the PMO approver to edit the leave request before making a final decision | SS_PMO, @approver |  |  |




### Property Permissions by Action

| Action     | Access | Roles                 | Properties            | Denied |
|:-----------|:-------|:----------------------|:----------------------|:-------|
| cancel | write | SS_PMO, @requester | commentNote |  |
| reject | write | SS_PMO, @approver | commentNote |  |
| approve | write | SS_PMO, @approver | commentNote |  |
| update | write | SS_PMO | requester, dateTo, approvers, deputies, dateFrom, firstHalfDay, lastHalfDay, commentNote |  |
| update | write | @approver | commentNote |  |

---

<!-- Generated/modified by AI Kilo Code 7.4.22-gratex-016, used model gti-litellm/deepseek-v4-flash -->

*Generated/modified by AI Kilo Code 7.4.22-gratex-016, used model gti-litellm/deepseek-v4-flash*

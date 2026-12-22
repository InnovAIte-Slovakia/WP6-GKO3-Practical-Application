
# Leave State Diagram (leaveWorkflow)

![Leave Workflow Diagram (leaveWorkflow)](leave-workflow-leaveWorkflow.svg)



# Leave Workflow (leaveWorkflow)



## start state



### State Actions

| Action                      | Target State      | Description            | Roles                  | Predicates             | Rules                  |
|:----------------------------|-------------------|------------------------|------------------------|------------------------|------------------------|
| start | initial | Entry point of the leave workflow; applies only to non-SD divisions; resolves approvers and routes the request to the initial state |  | Is Default Division | Resolve Approvers |




### Action Functions

| Type                  | Name                  | Description            | Implemented In Class   |
|:----------------------|-----------------------|------------------------|------------------------|
| rule | Resolve Approvers | Looks up the approvers for the requester (using the general approver resolver) and assigns them to the approvers field for review | com.gratex.bl.gko.request.LeaveWorkflow |
| predicate | Is Default Division | Returns true when the requester's division is not SD, routing the request through this standard leave workflow instead of the SD-specific variant | jdk.proxy1. |




### Property Permissions by Action

| Action     | Access | Roles                 | Properties            | Denied |
|:-----------|:-------|:----------------------|:----------------------|:-------|
| start | write | SS_PMO, FIN_PEMGHEAD, FIN_HRMGHEAD, FIN_HRMGMEMBER, FIN_PEMGMEMBER | requester, dateTo, approvers, deputies, dateFrom, firstHalfDay, lastHalfDay, commentNote |  |
| start | write | — | dateTo, approvers, deputies, dateFrom, firstHalfDay, lastHalfDay, commentNote |  |




## canceled state



### State Actions

| Action                      | Target State      | Description            | Roles                  | Predicates             | Rules                  |
|:----------------------------|-------------------|------------------------|------------------------|------------------------|------------------------|
| update | canceled | Allows the approver to make minor corrections to the canceled leave record | SS_PMO, @approver, @requester |  |  |




### Property Permissions by Action

| Action     | Access | Roles                 | Properties            | Denied |
|:-----------|:-------|:----------------------|:----------------------|:-------|
| update | write | SS_PMO, @requester, @approver | commentNote |  |




## approved state



### State Actions

| Action                      | Target State      | Description            | Roles                  | Predicates             | Rules                  |
|:----------------------------|-------------------|------------------------|------------------------|------------------------|------------------------|
| cancel | canceled | Revokes the approval and moves the leave request to the canceled state | SS_PMO, @approver |  |  |
| reject | rejected | Revokes the approval and moves the leave request to the rejected state | SS_PMO, @approver |  |  |
| update | approved | Allows the approver to edit the approved leave request for administrative corrections | SS_PMO, @approver |  |  |




### Property Permissions by Action

| Action     | Access | Roles                 | Properties            | Denied |
|:-----------|:-------|:----------------------|:----------------------|:-------|
| cancel | write | SS_PMO, @requester | commentNote |  |
| reject | write | SS_PMO, @approver | commentNote |  |
| update | write | SS_PMO | dateTo, approvers, deputies, dateFrom, firstHalfDay, lastHalfDay, commentNote |  |
| update | write | @requester, @approver | commentNote |  |




## initial state



### State Actions

| Action                      | Target State      | Description            | Roles                  | Predicates             | Rules                  |
|:----------------------------|-------------------|------------------------|------------------------|------------------------|------------------------|
| cancel | canceled | Withdraws the leave request and moves it to the canceled state; permitted for both the requester and the approver | SS_PMO, @requester, @approver |  |  |
| reject | rejected | Declines the leave request and moves it to the rejected state | SS_PMO, @approver |  |  |
| approve | approved | Approves the leave request and advances it to the approved state | SS_PMO, @approver |  |  |
| update | initial | Allows the requester or approver to edit the leave request details while in the initial state | SS_PMO, @requester, @approver |  |  |




### Property Permissions by Action

| Action     | Access | Roles                 | Properties            | Denied |
|:-----------|:-------|:----------------------|:----------------------|:-------|
| cancel | write | SS_PMO, @requester | commentNote |  |
| reject | write | SS_PMO, @approver | commentNote |  |
| update | write | SS_PMO | requester, dateTo, approvers, deputies, dateFrom, firstHalfDay, lastHalfDay, commentNote |  |
| update | write | @requester, @approver | dateTo, approvers, deputies, dateFrom, firstHalfDay, lastHalfDay, commentNote |  |




## rejected state



### State Actions

| Action                      | Target State      | Description            | Roles                  | Predicates             | Rules                  |
|:----------------------------|-------------------|------------------------|------------------------|------------------------|------------------------|
| update | rejected | Allows the approver to make minor edits to the rejected leave record for administrative purposes | SS_PMO, @approver |  |  |




### Property Permissions by Action

| Action     | Access | Roles                 | Properties            | Denied |
|:-----------|:-------|:----------------------|:----------------------|:-------|
| update | write | SS_PMO, @approver | commentNote |  |

---

<!-- Generated/modified by AI Kilo Code 7.4.22-gratex-016, used model gti-litellm/deepseek-v4-flash -->

*Generated/modified by AI Kilo Code 7.4.22-gratex-016, used model gti-litellm/deepseek-v4-flash*

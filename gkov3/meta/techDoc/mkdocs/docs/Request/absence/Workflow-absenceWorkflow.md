
# Absence State Diagram (absenceWorkflow)

![Absence Workflow Diagram (absenceWorkflow)](absence-workflow-absenceWorkflow.svg)



# Absence Workflow (absenceWorkflow)



## start state



### State Actions

| Action                      | Target State      | Description            | Roles                  | Predicates             | Rules                  |
|:----------------------------|-------------------|------------------------|------------------------|------------------------|------------------------|
| start | initial | Entry point of the absence workflow; resolves the department approvers for the requester and routes the request to the initial state |  |  | Resolve Approvers |




### Action Functions

| Type                  | Name                  | Description            | Implemented In Class   |
|:----------------------|-----------------------|------------------------|------------------------|
| rule | Resolve Approvers | Looks up the department-level approvers for the requester and assigns them to the approvers field so that the correct users can review the absence request | com.gratex.bl.gko.request.AbsenceWorkflow |




### Property Permissions by Action

| Action     | Access | Roles                 | Properties            | Denied |
|:-----------|:-------|:----------------------|:----------------------|:-------|
| start | write | SS_PMO, FIN_PEMGHEAD, FIN_HRMGHEAD, FIN_HRMGMEMBER, FIN_PEMGMEMBER | requester, timeFrom, timeTo, approvers, absenceType, commentNote |  |
| start | write | — | timeFrom, timeTo, approvers, absenceType, commentNote |  |




## canceled state



### State Actions

| Action                      | Target State      | Description            | Roles                  | Predicates             | Rules                  |
|:----------------------------|-------------------|------------------------|------------------------|------------------------|------------------------|
| update | canceled | Allows the requester, approver or PMO to add a comment note to the canceled absence request | SS_PMO, @requester, @approver |  |  |




### Property Permissions by Action

| Action     | Access | Roles                 | Properties            | Denied |
|:-----------|:-------|:----------------------|:----------------------|:-------|
| update | write | SS_PMO, @requester, @approver | commentNote |  |




## approved state



### State Actions

| Action                      | Target State      | Description            | Roles                  | Predicates             | Rules                  |
|:----------------------------|-------------------|------------------------|------------------------|------------------------|------------------------|
| reject | rejected | Revokes the approval and moves the absence request to the rejected state | SS_PMO, @approver |  |  |
| update | approved | Allows the approver to edit the approved absence request for administrative corrections | SS_PMO, @requester, @approver |  |  |




### Property Permissions by Action

| Action     | Access | Roles                 | Properties            | Denied |
|:-----------|:-------|:----------------------|:----------------------|:-------|
| reject | write | SS_PMO, @approver | commentNote |  |
| update | write | SS_PMO | timeFrom, timeTo, approvers, absenceType, commentNote |  |
| update | write | @requester, @approver | commentNote |  |




## initial state



### State Actions

| Action                      | Target State      | Description            | Roles                  | Predicates             | Rules                  |
|:----------------------------|-------------------|------------------------|------------------------|------------------------|------------------------|
| cancel | canceled | Cancels the absence request and moves it to the canceled state, by requester | SS_PMO, @requester |  |  |
| approve | approved | Approves the absence request and advances it to the approved state | SS_PMO, @approver |  |  |
| reject | rejected | Declines the absence request and moves it to the rejected state | SS_PMO, @approver |  |  |
| update | initial | Allows the requester or approver to edit the absence request details while in the initial state | SS_PMO, @requester, @approver |  |  |




### Property Permissions by Action

| Action     | Access | Roles                 | Properties            | Denied |
|:-----------|:-------|:----------------------|:----------------------|:-------|
| cancel | write | SS_PMO, @requester | commentNote |  |
| reject | write | SS_PMO, @approver | commentNote |  |
| update | write | SS_PMO, FIN_PEMGHEAD, FIN_HRMGHEAD, FIN_HRMGMEMBER, FIN_PEMGMEMBER | requester, timeFrom, timeTo, approvers, absenceType, commentNote |  |
| update | write | @requester, @approver | timeFrom, timeTo, approvers, absenceType, commentNote |  |




## rejected state



### State Actions

| Action                      | Target State      | Description            | Roles                  | Predicates             | Rules                  |
|:----------------------------|-------------------|------------------------|------------------------|------------------------|------------------------|
| update | rejected | Allows the approver to make minor edits to the rejected absence record for administrative or audit purposes | SS_PMO, @approver |  |  |




### Property Permissions by Action

| Action     | Access | Roles                 | Properties            | Denied |
|:-----------|:-------|:----------------------|:----------------------|:-------|
| update | write | SS_PMO, @approver | commentNote |  |

---

<!-- Generated/modified by AI Kilo Code 7.4.22-gratex-016, used model gti-litellm/deepseek-v4-flash -->

*Generated/modified by AI Kilo Code 7.4.22-gratex-016, used model gti-litellm/deepseek-v4-flash*

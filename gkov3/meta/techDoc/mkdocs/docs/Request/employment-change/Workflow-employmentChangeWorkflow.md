
# Employment Change State Diagram (employmentChangeWorkflow)

![Employment Change Workflow Diagram (employmentChangeWorkflow)](employmentChange-workflow-employmentChangeWorkflow.svg)



# Employment Change Workflow (employmentChangeWorkflow)



## start state



### State Actions

| Action                      | Target State      | Description            | Roles                  | Predicates             | Rules                  |
|:----------------------------|-------------------|------------------------|------------------------|------------------------|------------------------|
| start | initial | Entry point of the employment change workflow; resolves the approvers from the department selected on the request and routes the request to the initial state |  |  | Resolve Approvers |




### Action Functions

| Type                  | Name                  | Description            | Implemented In Class   |
|:----------------------|-----------------------|------------------------|------------------------|
| rule | Resolve Approvers | Looks up the approvers configured on the department selected on the employment change request and assigns them to the approvers field so that the correct users are notified for review | com.gratex.bl.gko.request.EmploymentChangeWorkflow |




## canceled state



### State Actions

| Action                      | Target State      | Description            | Roles                  | Predicates             | Rules                  |
|:----------------------------|-------------------|------------------------|------------------------|------------------------|------------------------|
| update | canceled | Allows minor edits to the canceled employment request for administrative purposes | SS_PMO, @requester, FIN_PEMGHEAD, FIN_HRMGHEAD, FIN_HRMGMEMBER, FIN_PEMGMEMBER |  |  |




### Property Permissions by Action

| Action     | Access | Roles                 | Properties            | Denied |
|:-----------|:-------|:----------------------|:----------------------|:-------|
| update | write | SS_PMO, @requester | commentNote |  |




## approved state



### State Actions

| Action                      | Target State      | Description            | Roles                  | Predicates             | Rules                  |
|:----------------------------|-------------------|------------------------|------------------------|------------------------|------------------------|
| cancel | canceled | Revokes the approval and moves the request to the canceled state | SS_PMO, @requester, @approver, FIN_PEMGHEAD, FIN_HRMGHEAD, FIN_HRMGMEMBER, FIN_PEMGMEMBER |  |  |
| update | approved | Allows editing of the approved employment request before the employee's start date | SS_PMO, FIN_PEMGHEAD, FIN_HRMGHEAD, FIN_HRMGMEMBER, FIN_PEMGMEMBER |  |  |




### Property Permissions by Action

| Action     | Access | Roles                 | Properties            | Denied |
|:-----------|:-------|:----------------------|:----------------------|:-------|
| cancel | write | SS_PMO, @approver, @requester, FIN_PEMGHEAD, FIN_HRMGHEAD, FIN_HRMGMEMBER, FIN_PEMGMEMBER | commentNote |  |
| update | write | SS_PMO, FIN_PEMGHEAD, FIN_HRMGHEAD, FIN_HRMGMEMBER, FIN_PEMGMEMBER | approvers, teamLeader, department, dateFrom, workingHours, commentNote |  |
| update | write | @approver | commentNote |  |




## initial state



### State Actions

| Action                      | Target State      | Description            | Roles                  | Predicates             | Rules                  |
|:----------------------------|-------------------|------------------------|------------------------|------------------------|------------------------|
| cancel | canceled | Withdraws the employment request and moves it to the canceled state | SS_PMO, @requester, FIN_PEMGHEAD, FIN_HRMGHEAD, FIN_HRMGMEMBER, FIN_PEMGMEMBER |  |  |
| reject | rejected | Declines the employment request and moves it to the rejected state | SS_PMO, @approver |  |  |
| approve | approved | Approves the employment request and advances it to the approved state, confirming the onboarding plan | @approver |  |  |
| update | initial | Allows editing of the employment request fields while in the initial state | SS_PMO, @requester, @approver, FIN_PEMGHEAD, FIN_HRMGHEAD, FIN_HRMGMEMBER, FIN_PEMGMEMBER |  |  |




### Property Permissions by Action

| Action     | Access | Roles                 | Properties            | Denied |
|:-----------|:-------|:----------------------|:----------------------|:-------|
| cancel | write | SS_PMO, @approver, @requester | commentNote |  |
| reject | write | SS_PMO, @approver | commentNote |  |
| approve | write | SS_PMO, @approver | commentNote |  |
| update | write | SS_PMO, FIN_PEMGHEAD, FIN_HRMGHEAD, FIN_HRMGMEMBER, FIN_PEMGMEMBER | requester, approvers, teamLeader, department, dateFrom, workingHours, commentNote |  |
| update | write | @requester, @approver | approvers, teamLeader, department, dateFrom, workingHours, commentNote |  |




## rejected state



### State Actions

| Action                      | Target State      | Description            | Roles                  | Predicates             | Rules                  |
|:----------------------------|-------------------|------------------------|------------------------|------------------------|------------------------|
| update | rejected | Allows minor edits to the rejected employment request for administrative or audit purposes | SS_PMO, @approver, FIN_PEMGHEAD, FIN_HRMGHEAD, FIN_HRMGMEMBER, FIN_PEMGMEMBER |  |  |




### Property Permissions by Action

| Action     | Access | Roles                 | Properties            | Denied |
|:-----------|:-------|:----------------------|:----------------------|:-------|
| update | write | SS_PMO, @approver, FIN_PEMGHEAD, FIN_HRMGHEAD, FIN_HRMGMEMBER, FIN_PEMGMEMBER | commentNote |  |

---

<!-- Generated/modified by AI Kilo Code 7.4.22-gratex-016, used model gti-litellm/deepseek-v4-flash -->

*Generated/modified by AI Kilo Code 7.4.22-gratex-016, used model gti-litellm/deepseek-v4-flash*


# Employment Termination State Diagram (employmentTerminationWorkflow)

![Employment Termination Workflow Diagram (employmentTerminationWorkflow)](employmentTermination-workflow-employmentTerminationWorkflow.svg)



# Employment Termination Workflow (employmentTerminationWorkflow)



## start state



### State Actions

| Action                      | Target State      | Description            | Roles                  | Predicates             | Rules                  |
|:----------------------------|-------------------|------------------------|------------------------|------------------------|------------------------|
| start | initial | Entry point of the termination workflow; resolves the division approvers for the requester and routes the request to the initial state |  |  | Resolve Approvers |




### Action Functions

| Type                  | Name                  | Description            | Implemented In Class   |
|:----------------------|-----------------------|------------------------|------------------------|
| rule | Resolve Approvers | Looks up the division-level approvers for the requester and assigns them to the approvers field so that the correct users receive approval tasks | com.gratex.bl.gko.request.EmploymentTerminationWorkflow |




## canceled state



### State Actions

| Action                      | Target State      | Description            | Roles                  | Predicates             | Rules                  |
|:----------------------------|-------------------|------------------------|------------------------|------------------------|------------------------|
| update | canceled | Allows minor edits to the canceled termination request for record-keeping purposes | SS_PMO, @requester, FIN_PEMGHEAD, FIN_HRMGHEAD, FIN_HRMGMEMBER, FIN_PEMGMEMBER |  |  |




### Property Permissions by Action

| Action     | Access | Roles                 | Properties            | Denied |
|:-----------|:-------|:----------------------|:----------------------|:-------|
| update | write | SS_PMO, @approver, @requester, FIN_PEMGHEAD, FIN_HRMGHEAD, FIN_HRMGMEMBER, FIN_PEMGMEMBER | commentNote |  |




## approved state



### State Actions

| Action                      | Target State      | Description            | Roles                  | Predicates             | Rules                  |
|:----------------------------|-------------------|------------------------|------------------------|------------------------|------------------------|
| cancel | canceled | Revokes the approval and moves the request back to the canceled state | SS_PMO, @requester, @approver, FIN_PEMGHEAD, FIN_HRMGHEAD, FIN_HRMGMEMBER, FIN_PEMGMEMBER |  |  |
| update | approved | Allows editing of the approved termination request before it is processed | SS_PMO, FIN_PEMGHEAD, FIN_HRMGHEAD, FIN_HRMGMEMBER, FIN_PEMGMEMBER |  |  |




### Property Permissions by Action

| Action     | Access | Roles                 | Properties            | Denied |
|:-----------|:-------|:----------------------|:----------------------|:-------|
| cancel | write | SS_PMO, @approver, @requester, FIN_PEMGHEAD, FIN_HRMGHEAD, FIN_HRMGMEMBER, FIN_PEMGMEMBER | commentNote |  |
| update | write | SS_PMO, @approver, FIN_PEMGHEAD, FIN_HRMGHEAD, FIN_HRMGMEMBER, FIN_PEMGMEMBER | reasonToTermination, dateTo, approvers, commentNote |  |




## initial state



### State Actions

| Action                      | Target State      | Description            | Roles                  | Predicates             | Rules                  |
|:----------------------------|-------------------|------------------------|------------------------|------------------------|------------------------|
| cancel | canceled | Withdraws the termination request and moves it to the canceled state | SS_PMO, @requester, @approver, FIN_PEMGHEAD, FIN_HRMGHEAD, FIN_HRMGMEMBER, FIN_PEMGMEMBER |  |  |
| approve | approved | Approves the termination request and advances it to the approved state, ready for final processing | @approver |  |  |
| update | initial | Allows editing of the termination request fields while in the initial state | SS_PMO, @requester, @approver, FIN_PEMGHEAD, FIN_HRMGHEAD, FIN_HRMGMEMBER, FIN_PEMGMEMBER |  |  |




### Property Permissions by Action

| Action     | Access | Roles                 | Properties            | Denied |
|:-----------|:-------|:----------------------|:----------------------|:-------|
| cancel | write | SS_PMO, @approver, @requester, FIN_PEMGHEAD, FIN_HRMGHEAD, FIN_HRMGMEMBER, FIN_PEMGMEMBER | commentNote |  |
| approve | write | SS_PMO, @approver, @requester, FIN_PEMGHEAD, FIN_HRMGHEAD, FIN_HRMGMEMBER, FIN_PEMGMEMBER | commentNote |  |
| update | write | SS_PMO, @approver, @requester, FIN_PEMGHEAD, FIN_HRMGHEAD, FIN_HRMGMEMBER, FIN_PEMGMEMBER | reasonToTermination, dateTo, approvers, commentNote |  |

---

<!-- Generated/modified by AI Kilo Code 7.4.22-gratex-016, used model gti-litellm/deepseek-v4-flash -->

*Generated/modified by AI Kilo Code 7.4.22-gratex-016, used model gti-litellm/deepseek-v4-flash*

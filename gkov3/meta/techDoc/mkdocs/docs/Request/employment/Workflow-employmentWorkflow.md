
# Employment State Diagram (employmentWorkflow)

![Employment Workflow Diagram (employmentWorkflow)](employment-workflow-employmentWorkflow.svg)



# Employment Workflow (employmentWorkflow)



## start state



### State Actions

| Action                      | Target State      | Description            | Roles                  | Predicates             | Rules                  |
|:----------------------------|-------------------|------------------------|------------------------|------------------------|------------------------|
| start | initial | Entry point of the employment workflow; resolves the division approvers for the requester and routes the request to the initial state |  |  | Resolve Approvers |




### Action Functions

| Type                  | Name                  | Description            | Implemented In Class   |
|:----------------------|-----------------------|------------------------|------------------------|
| rule | Resolve Approvers | Looks up the division-level approvers for the requester and assigns them to the approvers field so that the correct users are notified for review | com.gratex.bl.gko.request.EmploymentWorkflow |




## canceled state



### State Actions

| Action                      | Target State      | Description            | Roles                  | Predicates             | Rules                  |
|:----------------------------|-------------------|------------------------|------------------------|------------------------|------------------------|
| update | canceled | Allows minor edits to the canceled employment request for administrative purposes | SS_PMO, @requester |  |  |




## approved state



### State Actions

| Action                      | Target State      | Description            | Roles                  | Predicates             | Rules                  |
|:----------------------------|-------------------|------------------------|------------------------|------------------------|------------------------|
| cancel | canceled | Revokes the approval and moves the request to the canceled state | SS_PMO, @requester |  |  |
| update | approved | Allows editing of the approved employment request before the employee's start date | SS_PMO, @requester |  |  |




## initial state



### State Actions

| Action                      | Target State      | Description            | Roles                  | Predicates             | Rules                  |
|:----------------------------|-------------------|------------------------|------------------------|------------------------|------------------------|
| cancel | canceled | Withdraws the employment request and moves it to the canceled state | SS_PMO, @requester |  |  |
| reject | rejected | Declines the employment request and moves it to the rejected state | SS_PMO, @approver |  |  |
| approve | approved | Approves the employment request and advances it to the approved state, confirming the onboarding plan | @approver |  |  |
| update | initial | Allows editing of the employment request fields while in the initial state | SS_PMO, @requester |  |  |




## rejected state



### State Actions

| Action                      | Target State      | Description            | Roles                  | Predicates             | Rules                  |
|:----------------------------|-------------------|------------------------|------------------------|------------------------|------------------------|
| update | rejected | Allows minor edits to the rejected employment request for administrative or audit purposes | SS_PMO, @requester |  |  |

---

<!-- Generated/modified by AI Kilo Code 7.4.22-gratex-016, used model gti-litellm/deepseek-v4-flash -->

*Generated/modified by AI Kilo Code 7.4.22-gratex-016, used model gti-litellm/deepseek-v4-flash*


# User Rights State Diagram (userRightsWorkflow)

![User Rights Workflow Diagram (userRightsWorkflow)](userRights-workflow-userRightsWorkflow.svg)



# User Rights Workflow (userRightsWorkflow)



## start state



### State Actions

| Action                      | Target State      | Description            | Roles                  | Predicates             | Rules                  |
|:----------------------------|-------------------|------------------------|------------------------|------------------------|------------------------|
| start | initial | Entry point of the user rights request workflow; routes the request to the initial state |  |  | Resolve Approvers |




### Action Functions

| Type                  | Name                  | Description            | Implemented In Class   |
|:----------------------|-----------------------|------------------------|------------------------|
| rule | Resolve Approvers | Looks up the approver configured on the selected information store type and assigns it to the approvers field. | com.gratex.bl.gko.request.UserRightsWorkflow |




### Property Permissions by Action

| Action     | Access | Roles                 | Properties            | Denied |
|:-----------|:-------|:----------------------|:----------------------|:-------|
| start | write | — | solver | yes |




## processed state



### State Actions

| Action                      | Target State      | Description            | Roles                  | Predicates             | Rules                  |
|:----------------------------|-------------------|------------------------|------------------------|------------------------|------------------------|




## canceled state



### State Actions

| Action                      | Target State      | Description            | Roles                  | Predicates             | Rules                  |
|:----------------------------|-------------------|------------------------|------------------------|------------------------|------------------------|
| update | canceled |  | SS_PMO |  |  |




## approved state



### State Actions

| Action                      | Target State      | Description            | Roles                  | Predicates             | Rules                  |
|:----------------------------|-------------------|------------------------|------------------------|------------------------|------------------------|
| startWork | inProgress | Starts processing the approved user rights request | @administrator |  |  |
| reject | rejected | Rejects the approved user rights request | @approver, @administrator |  |  |
| supplementation | initial | Requests additional information from the requester, returning to initial state | @approver, @administrator |  |  |
| update | approved | Allows editing of the approved user rights request | SS_PMO, @approver |  |  |




## inProgress state



### State Actions

| Action                      | Target State      | Description            | Roles                  | Predicates             | Rules                  |
|:----------------------------|-------------------|------------------------|------------------------|------------------------|------------------------|
| process | processed | Marks the user rights as processed and provisioned | @administrator |  |  |
| reject | rejected | Rejects the user rights request during processing | @administrator |  |  |
| supplementation | initial | Requests additional information from the requester | @administrator |  |  |
| update | inProgress | Allows editing of the in-progress user rights request | @administrator |  |  |




## initial state



### State Actions

| Action                      | Target State      | Description            | Roles                  | Predicates             | Rules                  |
|:----------------------------|-------------------|------------------------|------------------------|------------------------|------------------------|
| cancel | canceled | Cancels the rights request and moves it to the canceled state, by requester | SS_PMO, @requester |  |  |
| approve | approved | Approves the user rights request and advances it to the approved state | @approver |  |  |
| reject | rejected | Rejects the user rights request | SS_PMO, @approver |  |  |
| update | initial | Allows editing of the user rights request details while in the initial state | SS_PMO, @requester, @approver |  |  |




## rejected state



### State Actions

| Action                      | Target State      | Description            | Roles                  | Predicates             | Rules                  |
|:----------------------------|-------------------|------------------------|------------------------|------------------------|------------------------|
| update | rejected | Allows minor edits to the rejected user rights request | SS_PMO, @approver |  |  |

---

<!-- Generated/modified by AI Kilo Code 7.4.22-gratex-016, used model gti-litellm/deepseek-v4-flash -->

*Generated/modified by AI Kilo Code 7.4.22-gratex-016, used model gti-litellm/deepseek-v4-flash*

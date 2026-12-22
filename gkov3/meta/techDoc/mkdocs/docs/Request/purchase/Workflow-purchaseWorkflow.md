
# Purchase State Diagram (purchaseWorkflow)

![Purchase Workflow Diagram (purchaseWorkflow)](purchase-workflow-purchaseWorkflow.svg)



# Purchase Workflow (purchaseWorkflow)



## start state



### State Actions

| Action                      | Target State      | Description            | Roles                  | Predicates             | Rules                  |
|:----------------------------|-------------------|------------------------|------------------------|------------------------|------------------------|
| start | initial | Entry point of the purchase workflow; resolves the division approvers for the requester, adds the IS director/head approvers for SD requesters, and routes the request to the initial state |  |  | Resolve Approvers |




### Action Functions

| Type                  | Name                  | Description            | Implemented In Class   |
|:----------------------|-----------------------|------------------------|------------------------|
| rule | Resolve Approvers | Looks up the division-level approvers for the requester and assigns them to the approvers field. When the requester belongs to division SD, all active users with the IS_ITSGDIRECTOR or IS_ITSG_HEAD role are added as well. | com.gratex.bl.gko.request.PurchaseWorkflow |




### Property Permissions by Action

| Action     | Access | Roles                 | Properties            | Denied |
|:-----------|:-------|:----------------------|:----------------------|:-------|
| start | write | — | solver | yes |




## processed state



### State Actions

| Action                      | Target State      | Description            | Roles                  | Predicates             | Rules                  |
|:----------------------------|-------------------|------------------------|------------------------|------------------------|------------------------|
| update | processed | Allows the solver to make minor corrections to the processed purchase record | FIN_PPCGHEAD, FIN_PPCGMEMBER |  |  |




### Property Permissions by Action

| Action     | Access | Roles                 | Properties            | Denied |
|:-----------|:-------|:----------------------|:----------------------|:-------|
| update | write | FIN_PPCGHEAD, FIN_PPCGMEMBER | commentNote |  |




## canceled state



### State Actions

| Action                      | Target State      | Description            | Roles                  | Predicates             | Rules                  |
|:----------------------------|-------------------|------------------------|------------------------|------------------------|------------------------|
| update | canceled |  | FIN_PPCGHEAD, FIN_PPCGMEMBER |  |  |




### Property Permissions by Action

| Action     | Access | Roles                 | Properties            | Denied |
|:-----------|:-------|:----------------------|:----------------------|:-------|
| update | write | FIN_PPCGHEAD, FIN_PPCGMEMBER | commentNote |  |




## approved state



### State Actions

| Action                      | Target State      | Description            | Roles                  | Predicates             | Rules                  |
|:----------------------------|-------------------|------------------------|------------------------|------------------------|------------------------|
| cancel | canceled | Cancels the absence request and moves it to the canceled state, by requester | @requester |  |  |
| startWork | inProgress | Solver begins active work on the purchase request and moves it to the in-progress state | FIN_PPCGHEAD, FIN_PPCGMEMBER |  |  |
| reject | rejected | Solver rejects the approved purchase request and moves it to the rejected state | @approver, FIN_PPCGHEAD, FIN_PPCGMEMBER |  |  |
| supplementation | initial | Solver sends the request back to initial state requesting additional information or corrections from the requester | FIN_PPCGHEAD, FIN_PPCGMEMBER |  |  |
| update | approved | Allows the solver to edit purchase request details in the approved state | FIN_PPCGHEAD, FIN_PPCGMEMBER |  |  |




### Property Permissions by Action

| Action     | Access | Roles                 | Properties            | Denied |
|:-----------|:-------|:----------------------|:----------------------|:-------|
| cancel | write | @requester | commentNote |  |
| startWork | write | FIN_PPCGHEAD, FIN_PPCGMEMBER | commentNote |  |
| startWork | write | FIN_PPCGHEAD, FIN_PPCGMEMBER | solver |  |
| reject | write | @approver, FIN_PPCGHEAD, FIN_PPCGMEMBER | commentNote |  |
| supplementation | write | FIN_PPCGHEAD, FIN_PPCGMEMBER | commentNote |  |
| update | write | @approver, FIN_PPCGHEAD, FIN_PPCGMEMBER | requester, requesters, dueDate, name, approvers, commentNote, purchaseType |  |




## inProgress state



### State Actions

| Action                      | Target State      | Description            | Roles                  | Predicates             | Rules                  |
|:----------------------------|-------------------|------------------------|------------------------|------------------------|------------------------|
| process | processed | Solver marks the purchase as fully fulfilled and moves it to the processed state | FIN_PPCGHEAD, FIN_PPCGMEMBER |  |  |
| wait | waiting | Solver puts the purchase request on hold while waiting for external input or resources | FIN_PPCGHEAD, FIN_PPCGMEMBER |  |  |
| reject | rejected | Solver rejects the in-progress purchase request and moves it to the rejected state | FIN_PPCGHEAD, FIN_PPCGMEMBER |  |  |
| update | inProgress | Allows the solver to update purchase details while actively working on it | FIN_PPCGHEAD, FIN_PPCGMEMBER |  |  |




### Property Permissions by Action

| Action     | Access | Roles                 | Properties            | Denied |
|:-----------|:-------|:----------------------|:----------------------|:-------|
| process | write | FIN_PPCGHEAD, FIN_PPCGMEMBER | commentNote |  |
| wait | write | FIN_PPCGHEAD, FIN_PPCGMEMBER | commentNote |  |
| reject | write | FIN_PPCGHEAD, FIN_PPCGMEMBER | commentNote |  |
| update | write | FIN_PPCGHEAD, FIN_PPCGMEMBER | requester, requesters, dueDate, name, approvers, commentNote, purchaseType |  |




## waiting state



### State Actions

| Action                      | Target State      | Description            | Roles                  | Predicates             | Rules                  |
|:----------------------------|-------------------|------------------------|------------------------|------------------------|------------------------|
| backToWork | inProgress | Resumes active processing of the purchase request and moves it back to the in-progress state | FIN_PPCGHEAD, FIN_PPCGMEMBER |  |  |
| update | waiting | Allows the solver to update the waiting purchase request while it is on hold | FIN_PPCGHEAD, FIN_PPCGMEMBER |  |  |




### Property Permissions by Action

| Action     | Access | Roles                 | Properties            | Denied |
|:-----------|:-------|:----------------------|:----------------------|:-------|
| backToWork | write | FIN_PPCGHEAD, FIN_PPCGMEMBER | commentNote |  |
| update | write | FIN_PPCGHEAD, FIN_PPCGMEMBER | commentNote |  |




## initial state



### State Actions

| Action                      | Target State      | Description            | Roles                  | Predicates             | Rules                  |
|:----------------------------|-------------------|------------------------|------------------------|------------------------|------------------------|
| cancel | canceled | Cancels the absence request and moves it to the canceled state, by requester | @requester |  |  |
| approve | approved | Approves the purchase request, advancing it to the approved state where a solver can take it over | @approver |  |  |
| reject | rejected | Declines the purchase request in the initial state and moves it to the rejected state | @approver |  |  |
| update | initial | Allows the requester or approver to edit the purchase request details while in the initial state | @requester, @approver |  |  |




### Property Permissions by Action

| Action     | Access | Roles                 | Properties            | Denied |
|:-----------|:-------|:----------------------|:----------------------|:-------|
| cancel | write | @requester | commentNote |  |
| approve | write | @approver | commentNote |  |
| reject | write | @approver | commentNote |  |
| update | write | @requester, @approver | requester, requesters, dueDate, name, approvers, commentNote, purchaseType |  |




## rejected state



### State Actions

| Action                      | Target State      | Description            | Roles                  | Predicates             | Rules                  |
|:----------------------------|-------------------|------------------------|------------------------|------------------------|------------------------|
| update | rejected | Allows the solver or approver to edit the rejected purchase request for administrative or audit purposes | @approver, @requester, FIN_PPCGHEAD, FIN_PPCGMEMBER |  |  |




### Property Permissions by Action

| Action     | Access | Roles                 | Properties            | Denied |
|:-----------|:-------|:----------------------|:----------------------|:-------|
| update | write | @approver, @requester, FIN_PPCGHEAD, FIN_PPCGMEMBER | commentNote |  |

---

<!-- Generated/modified by AI Kilo Code 7.4.22-gratex-016, used model gti-litellm/deepseek-v4-flash -->

*Generated/modified by AI Kilo Code 7.4.22-gratex-016, used model gti-litellm/deepseek-v4-flash*

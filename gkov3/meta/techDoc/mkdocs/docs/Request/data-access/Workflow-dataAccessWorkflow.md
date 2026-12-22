
# Data Access State Diagram (dataAccessWorkflow)

![Data Access Workflow Diagram (dataAccessWorkflow)](dataAccess-workflow-dataAccessWorkflow.svg)



# Data Access Workflow (dataAccessWorkflow)



## start state



### State Actions

| Action                      | Target State      | Description            | Roles                  | Predicates             | Rules                  |
|:----------------------------|-------------------|------------------------|------------------------|------------------------|------------------------|
| start | initial | Entry point of the DAR workflow; routes the request directly to the initial state awaiting review |  |  | Resolve Approvers |




### Action Functions

| Type                  | Name                  | Description            | Implemented In Class   |
|:----------------------|-----------------------|------------------------|------------------------|
| rule | Resolve Approvers | Looks up the department-level approvers for the requester and assigns them to the approvers field for the initial review step | com.gratex.bl.gko.request.DataAccessWorkflow |




## canceled state



### State Actions

| Action                      | Target State      | Description            | Roles                  | Predicates             | Rules                  |
|:----------------------------|-------------------|------------------------|------------------------|------------------------|------------------------|
| update | canceled | Allows minor edits to the canceled data access request for administrative purposes | SS_PMO, @requester, @approver |  |  |




### Property Permissions by Action

| Action     | Access | Roles                 | Properties            | Denied |
|:-----------|:-------|:----------------------|:----------------------|:-------|
| update | write | SS_PMO, @requester, @approver | commentNote |  |




## approved state



### State Actions

| Action                      | Target State      | Description            | Roles                  | Predicates             | Rules                  |
|:----------------------------|-------------------|------------------------|------------------------|------------------------|------------------------|
| cancel | canceled | Revokes the approval and withdraws the data access request before it reaches the insurer | SS_PMO, @requester, @approver |  |  |
| update | approved | Allows editing of the approved data access request before it is sent to the insurer | SS_PMO, @approver |  |  |
| send | sent |  | SS_PMO, @approver |  |  |




### Property Permissions by Action

| Action     | Access | Roles                 | Properties            | Denied |
|:-----------|:-------|:----------------------|:----------------------|:-------|
| cancel | write | SS_PMO, @requester | commentNote |  |
| update | write | @approver | timeFrom, timeTo, dataAccessRequestOnBehalf, dataAccessType, approvers, project, dataAccessRequestType, dataSystem, commentNote |  |
| send | write | — | timeFrom, timeTo, dataAccessRequestOnBehalf, dataAccessType, approvers, project, dataAccessRequestType, dataSystem, commentNote | yes |




## initial state



### State Actions

| Action                      | Target State      | Description            | Roles                  | Predicates             | Rules                  |
|:----------------------------|-------------------|------------------------|------------------------|------------------------|------------------------|
| cancel | canceled | Withdraws the data access request and moves it to the canceled state | SS_PMO, @requester, @approver |  |  |
| approve | approved | PMO approves the data access request and advances it to the approved state, ready for dispatch to the insurer | SS_PMO, @approver |  |  |
| update | initial | Allows editing of the data access request details while in the initial state | SS_PMO, @requester, @approver |  |  |




### Property Permissions by Action

| Action     | Access | Roles                 | Properties            | Denied |
|:-----------|:-------|:----------------------|:----------------------|:-------|
| cancel | write | SS_PMO, @requester | commentNote |  |
| approve | write | SS_PMO | timeFrom, timeTo, dataAccessRequestOnBehalf, dataAccessType, approvers, project, dataAccessRequestType, dataSystem, commentNote |  |
| update | write | SS_PMO, @requester, @approver | timeFrom, timeTo, dataAccessRequestOnBehalf, dataAccessType, approvers, project, dataAccessRequestType, dataSystem, commentNote |  |




## sent state



### State Actions

| Action                      | Target State      | Description            | Roles                  | Predicates             | Rules                  |
|:----------------------------|-------------------|------------------------|------------------------|------------------------|------------------------|
| update | sent | Allows minor corrections to the sent data access request record after dispatch | SS_PMO, @requester, @approver |  |  |




### Property Permissions by Action

| Action     | Access | Roles                 | Properties            | Denied |
|:-----------|:-------|:----------------------|:----------------------|:-------|
| update | write | SS_PMO, @requester, @approver | commentNote |  |

---

<!-- Generated/modified by AI Kilo Code 7.4.22-gratex-016, used model gti-litellm/deepseek-v4-flash -->

*Generated/modified by AI Kilo Code 7.4.22-gratex-016, used model gti-litellm/deepseek-v4-flash*

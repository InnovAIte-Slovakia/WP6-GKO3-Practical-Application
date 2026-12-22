
# Business Trip Car State Diagram (businessTripCarWorkflow)

![Business Trip Car Workflow Diagram (businessTripCarWorkflow)](businessTripCar-workflow-businessTripCarWorkflow.svg)



# Business Trip Car Workflow (businessTripCarWorkflow)



## start state



### State Actions

| Action                      | Target State      | Description            | Roles                  | Predicates             | Rules                  |
|:----------------------------|-------------------|------------------------|------------------------|------------------------|------------------------|
| start | initial | Entry point of the business trip workflow; resolves the division approvers for the requester and routes the request to the initial state |  |  | Resolve Approvers |




### Action Functions

| Type                  | Name                  | Description            | Implemented In Class   |
|:----------------------|-----------------------|------------------------|------------------------|
| rule | Resolve Approvers |  | com.gratex.bl.gko.request.BusinessTripWorkflow |




## canceled state



### State Actions

| Action                      | Target State      | Description            | Roles                  | Predicates             | Rules                  |
|:----------------------------|-------------------|------------------------|------------------------|------------------------|------------------------|
| update | canceled | Allows the approver to make minor corrections to the canceled leave record for administrative purposes | SS_PMO, @approver |  |  |




### Property Permissions by Action

| Action     | Access | Roles                 | Properties            | Denied |
|:-----------|:-------|:----------------------|:----------------------|:-------|
| update | write | SS_PMO, @requester | commentNote |  |




## approved state



### State Actions

| Action                      | Target State      | Description            | Roles                  | Predicates             | Rules                  |
|:----------------------------|-------------------|------------------------|------------------------|------------------------|------------------------|
| reject | rejected | Revokes the approval and moves the business trip request to the rejected state | SS_PMO, @approver |  |  |
| update | approved | Allows the approver to edit the approved business trip request before it is realized | SS_PMO, @approver |  |  |
| realize | realized | Confirms the trip has taken place; transitions the request to the realized state where actual departure and return times must be provided; company-car trips additionally require both odometer readings | SS_PMO, @requester |  | setDefaultRealDates |




### Action Functions

| Type                  | Name                  | Description            | Implemented In Class   |
|:----------------------|-----------------------|------------------------|------------------------|
| rule | setDefaultRealDates |  | com.gratex.bl.gko.request.BusinessTripWorkflow |




### Property Permissions by Action

| Action     | Access | Roles                 | Properties            | Denied |
|:-----------|:-------|:----------------------|:----------------------|:-------|
| reject | write | SS_PMO, @approver | commentNote |  |
| update | write | SS_PMO | requester, initialOdometerValue, passengers, timeTo, distance, destinationStreet, approvers, dateFromReal, customerName, commentNote, timeFrom, destinationCity, dateToReal, finalOdometerValue, registrationNumber, foreignTrip |  |
| update | write | @approver | commentNote |  |
| realize | write | SS_PMO, @requester | commentNote |  |
| realize | write | SS_PMO, @requester | initialOdometerValue, finalOdometerValue |  |




## initial state



### State Actions

| Action                      | Target State      | Description            | Roles                  | Predicates             | Rules                  |
|:----------------------------|-------------------|------------------------|------------------------|------------------------|------------------------|
| cancel | canceled | Withdraws the leave request and moves it to the canceled state; permitted for both the requester and the approver | SS_PMO, @requester, @approver |  |  |
| approve | approved | Approves the business trip request and advances it to the approved state | SS_PMO, @approver |  |  |
| reject | rejected | Declines the business trip request and moves it to the rejected state | SS_PMO, @approver |  |  |
| update | initial | Allows the requester or approver to edit the trip details while in the initial state | SS_PMO, @requester, @approver |  |  |




## rejected state



### State Actions

| Action                      | Target State      | Description            | Roles                  | Predicates             | Rules                  |
|:----------------------------|-------------------|------------------------|------------------------|------------------------|------------------------|
| update | rejected | Allows the approver to make minor corrections to the rejected business trip record | SS_PMO, @approver |  |  |




### Property Permissions by Action

| Action     | Access | Roles                 | Properties            | Denied |
|:-----------|:-------|:----------------------|:----------------------|:-------|
| update | write | SS_PMO, @approver | commentNote |  |




## realized state



### State Actions

| Action                      | Target State      | Description            | Roles                  | Predicates             | Rules                  |
|:----------------------------|-------------------|------------------------|------------------------|------------------------|------------------------|
| supplementation | approved | Sends the realized trip back to the approved state for additional corrections or clarifications before finalization | SS_PMO, @approver |  |  |
| update | realized | Allows the approver to fill in or correct the actual travel dates (dateFromReal, dateToReal) in the realized state | SS_PMO, @requester |  |  |

---

<!-- Generated/modified by AI Kilo Code 7.4.22-gratex-016, used model gti-litellm/deepseek-v4-flash -->

*Generated/modified by AI Kilo Code 7.4.22-gratex-016, used model gti-litellm/deepseek-v4-flash*

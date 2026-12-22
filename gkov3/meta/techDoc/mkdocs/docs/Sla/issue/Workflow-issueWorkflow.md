
# Issue State Diagram (issueWorkflow)

![Issue Workflow Diagram (issueWorkflow)](issue-workflow-issueWorkflow.svg)



# Issue Workflow (issueWorkflow)



## Global Actions



| Action                      | Target State      | Description            | Roles                  | Predicates             | Rules                  |
|:----------------------------|-------------------|------------------------|------------------------|------------------------|------------------------|
| requestCancel | cancelRequested | Initiates a cancellation request if the current state allows it; routes to the cancelRequested state | @projectAdmin, ESB_SLA, IS_SLADIRECTOR, CUSTOMER, IS_SLAMEMBER, IS_SLAHEAD | Can Request Cancel | Save Cancel Entry State |
| requestFreeze | freezeRequested | Initiates a freeze request if the current state allows it; routes to the freezeRequested state | @projectAdmin, ESB_SLA, IS_SLADIRECTOR, CUSTOMER, IS_SLAMEMBER, IS_SLAHEAD | Can Request Freeze | Save Freeze Entry State |




### Action Functions

| Type                  | Name                  | Description            | Implemented In Class   |
|:----------------------|-----------------------|------------------------|------------------------|
| rule | Save Cancel Entry State | Saves the current workflow state to cancelProcessEnterState so it can be restored if the cancellation is rejected | com.gratex.bl.gko.IssueWorkflow |
| predicate | Can Request Cancel | Returns true when the current state allows a cancellation request; excludes states already in a cancel or freeze process | com.gratex.bl.gko.IssueWorkflow |
| rule | Save Freeze Entry State | Saves the current workflow state to freezeProcessEnterState so it can be restored if the freeze is rejected | com.gratex.bl.gko.IssueWorkflow |
| predicate | Can Request Freeze | Returns true when the current state allows a freeze request; excludes states already in a cancel or freeze process | com.gratex.bl.gko.IssueWorkflow |




## start state



### State Actions

| Action                      | Target State      | Description            | Roles                  | Predicates             | Rules                  |
|:----------------------------|-------------------|------------------------|------------------------|------------------------|------------------------|
| start | initial | Entry point; creates the issue and routes it to the initial state awaiting triage |  |  |  |




### Property Permissions by Action

| Action     | Access | Roles                 | Properties            | Denied |
|:-----------|:-------|:----------------------|:----------------------|:-------|
| start | write | CUSTOMER | customerSlaId, name, customerPriority, lob, investmentAction, projectTags, unfreezePlannedDate, supervisor, referentialRequest, businessPriority, stepsToReproduceNote, descriptionNote |  |
| start | write | @projectAdmin, ESB_SLA, IS_SLADIRECTOR, IS_SLAMEMBER, IS_SLAHEAD | serviceType, dueDate, investmentAction, limit, parentMilestone, solver, proposalPlannedDate, timeDemand, priceExcludingVat, projectTags, customerSlaId, buildNumberForDelivery, proposalPlannedAcceptationDate, transitionLogCorrection, commentNote, businessPriority, billingDate, controllingItems, revisedName, name, parentItem, revisedDescriptionNote, stepsToReproduceNote, billingData, startDate, lob, supervisor, customerInternalSlaId, solutionNote, environmentDeployment, limitItems, descriptionNote, customerPriority, subRequesterCompany, acceptationProtocolSigned, nextStepDate, priceIncludingVat, resolutionTime, submitterCompany, solutionDuration, cooperationNote, environment, servicePlannedDate, build, ranking |  |




## canceled state



### State Actions

| Action                      | Target State      | Description            | Roles                  | Predicates             | Rules                  |
|:----------------------------|-------------------|------------------------|------------------------|------------------------|------------------------|
| update | canceled | Allow minor edits to the canceled issue record for administrative purposes | @projectAdmin, ESB_SLA, IS_SLADIRECTOR, CUSTOMER, IS_SLAMEMBER, IS_SLAHEAD |  |  |




### Property Permissions by Action

| Action     | Access | Roles                 | Properties            | Denied |
|:-----------|:-------|:----------------------|:----------------------|:-------|
| update | write | CUSTOMER | customerSlaId, name, customerPriority, lob, investmentAction, projectTags, unfreezePlannedDate, supervisor, referentialRequest, businessPriority, stepsToReproduceNote, descriptionNote |  |
| update | write | @projectAdmin, ESB_SLA, IS_SLADIRECTOR, IS_SLAMEMBER, IS_SLAHEAD | serviceType, dueDate, investmentAction, limit, parentMilestone, solver, proposalPlannedDate, timeDemand, priceExcludingVat, projectTags, customerSlaId, buildNumberForDelivery, proposalPlannedAcceptationDate, transitionLogCorrection, commentNote, businessPriority, billingDate, controllingItems, revisedName, name, parentItem, revisedDescriptionNote, stepsToReproduceNote, billingData, startDate, lob, supervisor, customerInternalSlaId, solutionNote, environmentDeployment, limitItems, descriptionNote, customerPriority, subRequesterCompany, acceptationProtocolSigned, nextStepDate, priceIncludingVat, resolutionTime, submitterCompany, solutionDuration, cooperationNote, environment, servicePlannedDate, build, ranking |  |




## unfreezeRequested state



### State Actions

| Action                      | Target State      | Description            | Roles                  | Predicates             | Rules                  |
|:----------------------------|-------------------|------------------------|------------------------|------------------------|------------------------|
| acceptUnfreeze | frozen | Accept the freeze request; the support request is frozen and no active work proceeds | @projectAdmin, ESB_SLA, IS_SLADIRECTOR, IS_SLAMEMBER, IS_SLAHEAD |  | Restore Freeze Entry State |
| rejectUnfreeze | frozen | Reject the freeze request; the support request transitions to the freeze rejected state | @projectAdmin, ESB_SLA, IS_SLADIRECTOR, IS_SLAMEMBER, IS_SLAHEAD |  |  |
| update | unfreezeRequested | Edit support request details while an unfreeze request is pending | @projectAdmin, ESB_SLA, IS_SLADIRECTOR, IS_SLAMEMBER, IS_SLAHEAD |  |  |




### Action Functions

| Type                  | Name                  | Description            | Implemented In Class   |
|:----------------------|-----------------------|------------------------|------------------------|
| rule | Restore Freeze Entry State | Restores the workflow state to the saved pre-freeze entry state and clears the stored state | com.gratex.bl.gko.IssueWorkflow |




### Property Permissions by Action

| Action     | Access | Roles                 | Properties            | Denied |
|:-----------|:-------|:----------------------|:----------------------|:-------|
| update | write | @projectAdmin, ESB_SLA, IS_SLADIRECTOR, IS_SLAMEMBER, IS_SLAHEAD | serviceType, dueDate, investmentAction, limit, parentMilestone, solver, proposalPlannedDate, timeDemand, priceExcludingVat, projectTags, customerSlaId, buildNumberForDelivery, proposalPlannedAcceptationDate, transitionLogCorrection, commentNote, businessPriority, billingDate, controllingItems, revisedName, name, parentItem, revisedDescriptionNote, stepsToReproduceNote, billingData, startDate, lob, supervisor, customerInternalSlaId, solutionNote, environmentDeployment, limitItems, descriptionNote, customerPriority, subRequesterCompany, acceptationProtocolSigned, nextStepDate, priceIncludingVat, resolutionTime, submitterCompany, solutionDuration, cooperationNote, environment, servicePlannedDate, build, ranking |  |
| update | write | @projectAdmin, ESB_SLA, IS_SLADIRECTOR, CUSTOMER, IS_SLAMEMBER, IS_SLAHEAD | unfreezeAcceptationNote |  |




## initial state



### State Actions

| Action                      | Target State      | Description            | Roles                  | Predicates             | Rules                  |
|:----------------------------|-------------------|------------------------|------------------------|------------------------|------------------------|
| update | initial | Edit issue details in the initial state | @projectAdmin, ESB_SLA, IS_SLADIRECTOR, IS_SLAMEMBER, IS_SLAHEAD |  |  |
| register | registered | SLA office registers the issue, validates required fields, and advances it to the registered state | @projectAdmin, ESB_SLA, IS_SLADIRECTOR, IS_SLAMEMBER, IS_SLAHEAD |  |  |




### Property Permissions by Action

| Action     | Access | Roles                 | Properties            | Denied |
|:-----------|:-------|:----------------------|:----------------------|:-------|
| update | write | @projectAdmin, ESB_SLA, IS_SLADIRECTOR, IS_SLAMEMBER, IS_SLAHEAD | serviceType, dueDate, investmentAction, limit, parentMilestone, solver, proposalPlannedDate, timeDemand, priceExcludingVat, projectTags, customerSlaId, buildNumberForDelivery, proposalPlannedAcceptationDate, transitionLogCorrection, commentNote, businessPriority, billingDate, controllingItems, revisedName, name, parentItem, revisedDescriptionNote, stepsToReproduceNote, billingData, startDate, lob, supervisor, customerInternalSlaId, solutionNote, environmentDeployment, limitItems, descriptionNote, customerPriority, subRequesterCompany, acceptationProtocolSigned, nextStepDate, priceIncludingVat, resolutionTime, submitterCompany, solutionDuration, cooperationNote, environment, servicePlannedDate, build, ranking |  |




## serviceAccepted state



### State Actions

| Action                      | Target State      | Description            | Roles                  | Predicates             | Rules                  |
|:----------------------------|-------------------|------------------------|------------------------|------------------------|------------------------|
| update | serviceAccepted | Allow minor corrections to the accepted issue record | @projectAdmin, ESB_SLA, IS_SLADIRECTOR, CUSTOMER, IS_SLAMEMBER, IS_SLAHEAD |  |  |




### Property Permissions by Action

| Action     | Access | Roles                 | Properties            | Denied |
|:-----------|:-------|:----------------------|:----------------------|:-------|
| update | write | CUSTOMER | customerSlaId, name, customerPriority, lob, investmentAction, projectTags, unfreezePlannedDate, supervisor, referentialRequest, businessPriority, stepsToReproduceNote, descriptionNote |  |
| update | write | @projectAdmin, ESB_SLA, IS_SLADIRECTOR, IS_SLAMEMBER, IS_SLAHEAD | serviceType, dueDate, investmentAction, limit, parentMilestone, solver, proposalPlannedDate, timeDemand, priceExcludingVat, projectTags, customerSlaId, buildNumberForDelivery, proposalPlannedAcceptationDate, transitionLogCorrection, commentNote, businessPriority, billingDate, controllingItems, revisedName, name, parentItem, revisedDescriptionNote, stepsToReproduceNote, billingData, startDate, lob, supervisor, customerInternalSlaId, solutionNote, environmentDeployment, limitItems, descriptionNote, customerPriority, subRequesterCompany, acceptationProtocolSigned, nextStepDate, priceIncludingVat, resolutionTime, submitterCompany, solutionDuration, cooperationNote, environment, servicePlannedDate, build, ranking |  |




## rejected state



### State Actions

| Action                      | Target State      | Description            | Roles                  | Predicates             | Rules                  |
|:----------------------------|-------------------|------------------------|------------------------|------------------------|------------------------|
| backToRegistered | registered | Return the rejected support request to the registered state for re-evaluation | @projectAdmin, ESB_SLA, IS_SLADIRECTOR, IS_SLAMEMBER, IS_SLAHEAD |  |  |
| update | rejected | Edit support request details after rejection | @projectAdmin, ESB_SLA, IS_SLADIRECTOR, IS_SLAMEMBER, IS_SLAHEAD |  |  |




### Property Permissions by Action

| Action     | Access | Roles                 | Properties            | Denied |
|:-----------|:-------|:----------------------|:----------------------|:-------|
| update | write | @projectAdmin, ESB_SLA, IS_SLADIRECTOR, IS_SLAMEMBER, IS_SLAHEAD | serviceType, dueDate, investmentAction, limit, parentMilestone, solver, proposalPlannedDate, timeDemand, priceExcludingVat, projectTags, customerSlaId, buildNumberForDelivery, proposalPlannedAcceptationDate, transitionLogCorrection, commentNote, businessPriority, billingDate, controllingItems, revisedName, name, parentItem, revisedDescriptionNote, stepsToReproduceNote, billingData, startDate, lob, supervisor, customerInternalSlaId, solutionNote, environmentDeployment, limitItems, descriptionNote, customerPriority, subRequesterCompany, acceptationProtocolSigned, nextStepDate, priceIncludingVat, resolutionTime, submitterCompany, solutionDuration, cooperationNote, environment, servicePlannedDate, build, ranking |  |




## serviceDelivered state



### State Actions

| Action                      | Target State      | Description            | Roles                  | Predicates             | Rules                  |
|:----------------------------|-------------------|------------------------|------------------------|------------------------|------------------------|
| backToWork | solutionInProgress | Customer rejects the delivery and returns the issue to active resolution | @projectAdmin, ESB_SLA, IS_SLADIRECTOR, CUSTOMER, IS_SLAMEMBER, IS_SLAHEAD |  |  |
| update | serviceDelivered | Edit issue details after delivery | @projectAdmin, ESB_SLA, IS_SLADIRECTOR, CUSTOMER, IS_SLAMEMBER, IS_SLAHEAD |  |  |
| accept | serviceAccepted | Customer accepts the delivered resolution; the issue is closed as accepted | @projectAdmin, ESB_SLA, IS_SLADIRECTOR, CUSTOMER, IS_SLAMEMBER, IS_SLAHEAD |  |  |




### Property Permissions by Action

| Action     | Access | Roles                 | Properties            | Denied |
|:-----------|:-------|:----------------------|:----------------------|:-------|
| update | write | CUSTOMER | customerSlaId, name, customerPriority, lob, investmentAction, projectTags, unfreezePlannedDate, supervisor, referentialRequest, businessPriority, stepsToReproduceNote, descriptionNote |  |
| update | write | @projectAdmin, ESB_SLA, IS_SLADIRECTOR, IS_SLAMEMBER, IS_SLAHEAD | serviceType, dueDate, investmentAction, limit, parentMilestone, solver, proposalPlannedDate, timeDemand, priceExcludingVat, projectTags, customerSlaId, buildNumberForDelivery, proposalPlannedAcceptationDate, transitionLogCorrection, commentNote, businessPriority, billingDate, controllingItems, revisedName, name, parentItem, revisedDescriptionNote, stepsToReproduceNote, billingData, startDate, lob, supervisor, customerInternalSlaId, solutionNote, environmentDeployment, limitItems, descriptionNote, customerPriority, subRequesterCompany, acceptationProtocolSigned, nextStepDate, priceIncludingVat, resolutionTime, submitterCompany, solutionDuration, cooperationNote, environment, servicePlannedDate, build, ranking |  |
| update | write | @projectAdmin, ESB_SLA, IS_SLADIRECTOR, CUSTOMER, IS_SLAMEMBER, IS_SLAHEAD | serviceAcceptationNote |  |




## registered state



### State Actions

| Action                      | Target State      | Description            | Roles                  | Predicates             | Rules                  |
|:----------------------------|-------------------|------------------------|------------------------|------------------------|------------------------|
| reject | rejected | Reject the support request as out of scope or not actionable | @projectAdmin, ESB_SLA, IS_SLADIRECTOR, IS_SLAMEMBER, IS_SLAHEAD |  |  |
| update | registered | Edit issue details in the registered state | @projectAdmin, ESB_SLA, IS_SLADIRECTOR, IS_SLAMEMBER, IS_SLAHEAD |  |  |
| solutionToProgress | solutionInProgress | Approve the issue and begin active resolution work | @projectAdmin, ESB_SLA, IS_SLADIRECTOR, IS_SLAMEMBER, IS_SLAHEAD |  |  |




### Property Permissions by Action

| Action     | Access | Roles                 | Properties            | Denied |
|:-----------|:-------|:----------------------|:----------------------|:-------|
| update | write | @projectAdmin, ESB_SLA, IS_SLADIRECTOR, IS_SLAMEMBER, IS_SLAHEAD | serviceType, dueDate, investmentAction, limit, parentMilestone, solver, proposalPlannedDate, timeDemand, priceExcludingVat, projectTags, customerSlaId, buildNumberForDelivery, proposalPlannedAcceptationDate, transitionLogCorrection, commentNote, businessPriority, billingDate, controllingItems, revisedName, name, parentItem, revisedDescriptionNote, stepsToReproduceNote, billingData, startDate, lob, supervisor, customerInternalSlaId, solutionNote, environmentDeployment, limitItems, descriptionNote, customerPriority, subRequesterCompany, acceptationProtocolSigned, nextStepDate, priceIncludingVat, resolutionTime, submitterCompany, solutionDuration, cooperationNote, environment, servicePlannedDate, build, ranking |  |




## frozen state



### State Actions

| Action                      | Target State      | Description            | Roles                  | Predicates             | Rules                  |
|:----------------------------|-------------------|------------------------|------------------------|------------------------|------------------------|
| requestUnfreeze | unfreezeRequested | Request that the frozen support request be unfrozen | @projectAdmin, ESB_SLA, IS_SLADIRECTOR, IS_SLAMEMBER, IS_SLAHEAD |  |  |
| update | frozen | Edit support request details while it is frozen | @projectAdmin, ESB_SLA, IS_SLADIRECTOR, IS_SLAMEMBER, IS_SLAHEAD |  |  |




### Property Permissions by Action

| Action     | Access | Roles                 | Properties            | Denied |
|:-----------|:-------|:----------------------|:----------------------|:-------|
| update | write | @projectAdmin, ESB_SLA, IS_SLADIRECTOR, IS_SLAMEMBER, IS_SLAHEAD | serviceType, dueDate, investmentAction, limit, parentMilestone, solver, proposalPlannedDate, timeDemand, priceExcludingVat, projectTags, customerSlaId, buildNumberForDelivery, proposalPlannedAcceptationDate, transitionLogCorrection, commentNote, businessPriority, billingDate, controllingItems, revisedName, name, parentItem, revisedDescriptionNote, stepsToReproduceNote, billingData, startDate, lob, supervisor, customerInternalSlaId, solutionNote, environmentDeployment, limitItems, descriptionNote, customerPriority, subRequesterCompany, acceptationProtocolSigned, nextStepDate, priceIncludingVat, resolutionTime, submitterCompany, solutionDuration, cooperationNote, environment, servicePlannedDate, build, ranking |  |




## solutionInProgress state



### State Actions

| Action                      | Target State      | Description            | Roles                  | Predicates             | Rules                  |
|:----------------------------|-------------------|------------------------|------------------------|------------------------|------------------------|
| update | solutionInProgress | Edit issue details while resolution is in progress | @projectAdmin, ESB_SLA, IS_SLADIRECTOR, IS_SLAMEMBER, IS_SLAHEAD |  |  |
| deliver | serviceDelivered | Resolution complete; deliver the result to the customer for acceptance | @projectAdmin, ESB_SLA, IS_SLADIRECTOR, IS_SLAMEMBER, IS_SLAHEAD |  |  |




### Property Permissions by Action

| Action     | Access | Roles                 | Properties            | Denied |
|:-----------|:-------|:----------------------|:----------------------|:-------|
| update | write | @projectAdmin, ESB_SLA, IS_SLADIRECTOR, IS_SLAMEMBER, IS_SLAHEAD | serviceType, dueDate, investmentAction, limit, parentMilestone, solver, proposalPlannedDate, timeDemand, priceExcludingVat, projectTags, customerSlaId, buildNumberForDelivery, proposalPlannedAcceptationDate, transitionLogCorrection, commentNote, businessPriority, billingDate, controllingItems, revisedName, name, parentItem, revisedDescriptionNote, stepsToReproduceNote, billingData, startDate, lob, supervisor, customerInternalSlaId, solutionNote, environmentDeployment, limitItems, descriptionNote, customerPriority, subRequesterCompany, acceptationProtocolSigned, nextStepDate, priceIncludingVat, resolutionTime, submitterCompany, solutionDuration, cooperationNote, environment, servicePlannedDate, build, ranking |  |




## freezeRequested state



### State Actions

| Action                      | Target State      | Description            | Roles                  | Predicates             | Rules                  |
|:----------------------------|-------------------|------------------------|------------------------|------------------------|------------------------|
| update | freezeRequested | Edit support request details while a freeze request is pending | @projectAdmin, ESB_SLA, IS_SLADIRECTOR, IS_SLAMEMBER, IS_SLAHEAD |  |  |
| acceptFreeze | frozen | Accept the freeze request; the support request is frozen and no active work proceeds | @projectAdmin, ESB_SLA, IS_SLADIRECTOR, IS_SLAMEMBER, IS_SLAHEAD |  |  |
| rejectFreeze | freezeRequested | Reject the freeze request; the support request transitions to the freeze rejected state | @projectAdmin, ESB_SLA, IS_SLADIRECTOR, IS_SLAMEMBER, IS_SLAHEAD |  | Restore Freeze Entry State |




### Action Functions

| Type                  | Name                  | Description            | Implemented In Class   |
|:----------------------|-----------------------|------------------------|------------------------|
| rule | Restore Freeze Entry State | Restores the workflow state to the saved pre-freeze entry state and clears the stored state | com.gratex.bl.gko.IssueWorkflow |




### Property Permissions by Action

| Action     | Access | Roles                 | Properties            | Denied |
|:-----------|:-------|:----------------------|:----------------------|:-------|
| update | write | @projectAdmin, ESB_SLA, IS_SLADIRECTOR, IS_SLAMEMBER, IS_SLAHEAD | serviceType, dueDate, investmentAction, limit, parentMilestone, solver, proposalPlannedDate, timeDemand, priceExcludingVat, projectTags, customerSlaId, buildNumberForDelivery, proposalPlannedAcceptationDate, transitionLogCorrection, commentNote, businessPriority, billingDate, controllingItems, revisedName, name, parentItem, revisedDescriptionNote, stepsToReproduceNote, billingData, startDate, lob, supervisor, customerInternalSlaId, solutionNote, environmentDeployment, limitItems, descriptionNote, customerPriority, subRequesterCompany, acceptationProtocolSigned, nextStepDate, priceIncludingVat, resolutionTime, submitterCompany, solutionDuration, cooperationNote, environment, servicePlannedDate, build, ranking |  |
| update | write | @projectAdmin, ESB_SLA, IS_SLADIRECTOR, CUSTOMER, IS_SLAMEMBER, IS_SLAHEAD | freezeAcceptationNote |  |




## cancelRequested state



### State Actions

| Action                      | Target State      | Description            | Roles                  | Predicates             | Rules                  |
|:----------------------------|-------------------|------------------------|------------------------|------------------------|------------------------|
| update | cancelRequested | Edit support request details while a cancellation request is pending | @projectAdmin, ESB_SLA, IS_SLADIRECTOR, IS_SLAMEMBER, IS_SLAHEAD |  |  |
| rejectCancel | cancelRequested | Reject the cancellation, restoring the support request to its prior state | @projectAdmin, ESB_SLA, IS_SLADIRECTOR, IS_SLAMEMBER, IS_SLAHEAD |  | Restore Cancel Entry State |
| acceptCancel | canceled | Accept the cancellation; the support request transitions to the canceled state | @projectAdmin, ESB_SLA, IS_SLADIRECTOR, IS_SLAMEMBER, IS_SLAHEAD |  |  |




### Action Functions

| Type                  | Name                  | Description            | Implemented In Class   |
|:----------------------|-----------------------|------------------------|------------------------|
| rule | Restore Cancel Entry State | Restores the workflow state to the saved pre-cancel entry state and clears the stored state | com.gratex.bl.gko.IssueWorkflow |




### Property Permissions by Action

| Action     | Access | Roles                 | Properties            | Denied |
|:-----------|:-------|:----------------------|:----------------------|:-------|
| update | write | @projectAdmin, ESB_SLA, IS_SLADIRECTOR, IS_SLAMEMBER, IS_SLAHEAD | serviceType, dueDate, investmentAction, limit, parentMilestone, solver, proposalPlannedDate, timeDemand, priceExcludingVat, projectTags, customerSlaId, buildNumberForDelivery, proposalPlannedAcceptationDate, transitionLogCorrection, commentNote, businessPriority, billingDate, controllingItems, revisedName, name, parentItem, revisedDescriptionNote, stepsToReproduceNote, billingData, startDate, lob, supervisor, customerInternalSlaId, solutionNote, environmentDeployment, limitItems, descriptionNote, customerPriority, subRequesterCompany, acceptationProtocolSigned, nextStepDate, priceIncludingVat, resolutionTime, submitterCompany, solutionDuration, cooperationNote, environment, servicePlannedDate, build, ranking |  |
| update | write | @projectAdmin, ESB_SLA, IS_SLADIRECTOR, CUSTOMER, IS_SLAMEMBER, IS_SLAHEAD | cancelAcceptationNote |  |

---

<!-- Generated/modified by AI Kilo Code 7.4.22-gratex-016, used model gti-litellm/deepseek-v4-flash -->

*Generated/modified by AI Kilo Code 7.4.22-gratex-016, used model gti-litellm/deepseek-v4-flash*

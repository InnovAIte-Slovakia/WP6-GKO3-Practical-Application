
# Sla Bug State Diagram (slaBugWorkflow)

![Sla Bug Workflow Diagram (slaBugWorkflow)](slaBug-workflow-slaBugWorkflow.svg)



# Sla Bug Workflow (slaBugWorkflow)



## Global Actions



| Action                      | Target State      | Description            | Roles                  | Predicates             | Rules                  |
|:----------------------------|-------------------|------------------------|------------------------|------------------------|------------------------|
| requestCancel | cancelRequested | Initiates a cancellation request if the current state allows it; routes to the cancelRequested state | @projectAdmin, ESB_SLA, IS_SLADIRECTOR, CUSTOMER, IS_SLAMEMBER, IS_SLAHEAD | Can Request Cancel | nextStepDate_requestCancel, Save Cancel Entry State |
| requestFreeze | freezeRequested | Initiates a freeze request if the current state allows it; routes to the freezeRequested state | @projectAdmin, ESB_SLA, IS_SLADIRECTOR, CUSTOMER, IS_SLAMEMBER, IS_SLAHEAD | Can Request Freeze | Save Freeze Entry State, nextStepDate_requestFreeze |




### Action Functions

| Type                  | Name                  | Description            | Implemented In Class   |
|:----------------------|-----------------------|------------------------|------------------------|
| rule | nextStepDate_requestCancel |  | com.gratex.bl.gko.SlaRequestWorkflowExtension |
| rule | Save Cancel Entry State | Saves the current workflow state to cancelProcessEnterState so it can be restored if the cancellation is rejected | com.gratex.bl.gko.SlaBugWorkflow |
| predicate | Can Request Cancel | Returns true when the current state allows a cancellation request; excludes states already in a cancel or freeze process | com.gratex.bl.gko.SlaBugWorkflow |
| rule | Save Freeze Entry State | Saves the current workflow state to freezeProcessEnterState so it can be restored if the freeze is rejected | com.gratex.bl.gko.SlaBugWorkflow |
| rule | nextStepDate_requestFreeze |  | com.gratex.bl.gko.SlaRequestWorkflowExtension |
| predicate | Can Request Freeze | Returns true when the current state allows a freeze request; excludes states already in a cancel or freeze process | com.gratex.bl.gko.SlaBugWorkflow |




## start state



### State Actions

| Action                      | Target State      | Description            | Roles                  | Predicates             | Rules                  |
|:----------------------------|-------------------|------------------------|------------------------|------------------------|------------------------|
| start | initial | Entry point; creates the SLA bug and routes it to the initial state awaiting registration by the SLA office |  |  | nextStepDate_start |




### Action Functions

| Type                  | Name                  | Description            | Implemented In Class   |
|:----------------------|-----------------------|------------------------|------------------------|
| rule | nextStepDate_start |  | com.gratex.bl.gko.SlaRequestWorkflowExtension |




### Property Permissions by Action

| Action     | Access | Roles                 | Properties            | Denied |
|:-----------|:-------|:----------------------|:----------------------|:-------|
| start | write | CUSTOMER | customerSlaId, name, customerPriority, lob, investmentAction, projectTags, unfreezePlannedDate, supervisor, referentialRequest, businessPriority, stepsToReproduceNote, descriptionNote |  |
| start | write | @projectAdmin, ESB_SLA, IS_SLADIRECTOR, IS_SLAMEMBER, IS_SLAHEAD | serviceType, dueDate, investmentAction, limit, parentMilestone, solver, proposalPlannedDate, timeDemand, priceExcludingVat, projectTags, customerSlaId, buildNumberForDelivery, proposalPlannedAcceptationDate, transitionLogCorrection, commentNote, businessPriority, billingDate, controllingItems, revisedName, name, parentItem, revisedDescriptionNote, stepsToReproduceNote, billingData, startDate, lob, supervisor, customerInternalSlaId, solutionNote, environmentDeployment, limitItems, descriptionNote, customerPriority, subRequesterCompany, acceptationProtocolSigned, nextStepDate, priceIncludingVat, resolutionTime, submitterCompany, solutionDuration, environment, servicePlannedDate, build, ranking |  |




## testingAccepted state



### State Actions

| Action                      | Target State      | Description            | Roles                  | Predicates             | Rules                  |
|:----------------------------|-------------------|------------------------|------------------------|------------------------|------------------------|
| update | testingAccepted | Edit bug details after testing acceptance | @projectAdmin, ESB_SLA, IS_SLADIRECTOR, IS_SLAMEMBER, IS_SLAHEAD |  | nextStepDate_update |
| deliverService | serviceDelivered | Deliver the tested solution to the customer for formal acceptance | @projectAdmin, ESB_SLA, IS_SLADIRECTOR, IS_SLAMEMBER, IS_SLAHEAD |  | nextStepDate_deliverService |




### Action Functions

| Type                  | Name                  | Description            | Implemented In Class   |
|:----------------------|-----------------------|------------------------|------------------------|
| rule | nextStepDate_update |  | com.gratex.bl.gko.SlaRequestWorkflowExtension |
| rule | nextStepDate_deliverService |  | com.gratex.bl.gko.SlaRequestWorkflowExtension |




### Property Permissions by Action

| Action     | Access | Roles                 | Properties            | Denied |
|:-----------|:-------|:----------------------|:----------------------|:-------|
| update | write | @projectAdmin, ESB_SLA, IS_SLADIRECTOR, IS_SLAMEMBER, IS_SLAHEAD | serviceType, dueDate, investmentAction, limit, parentMilestone, solver, proposalPlannedDate, timeDemand, priceExcludingVat, projectTags, customerSlaId, buildNumberForDelivery, proposalPlannedAcceptationDate, transitionLogCorrection, commentNote, businessPriority, billingDate, controllingItems, revisedName, name, parentItem, revisedDescriptionNote, stepsToReproduceNote, billingData, startDate, lob, supervisor, customerInternalSlaId, solutionNote, environmentDeployment, limitItems, descriptionNote, customerPriority, subRequesterCompany, acceptationProtocolSigned, nextStepDate, priceIncludingVat, resolutionTime, submitterCompany, solutionDuration, environment, servicePlannedDate, build, ranking |  |




## initial state



### State Actions

| Action                      | Target State      | Description            | Roles                  | Predicates             | Rules                  |
|:----------------------------|-------------------|------------------------|------------------------|------------------------|------------------------|
| update | initial | Edit bug details in the initial state before registration | @projectAdmin, ESB_SLA, IS_SLADIRECTOR, IS_SLAMEMBER, IS_SLAHEAD |  | nextStepDate_update |
| register | registered | SLA office registers the bug, assigns required fields (solver, priority, service type), and advances it to the registered state | @projectAdmin, ESB_SLA, IS_SLADIRECTOR, IS_SLAMEMBER, IS_SLAHEAD |  | nextStepDate_register |




### Action Functions

| Type                  | Name                  | Description            | Implemented In Class   |
|:----------------------|-----------------------|------------------------|------------------------|
| rule | nextStepDate_update |  | com.gratex.bl.gko.SlaRequestWorkflowExtension |
| rule | nextStepDate_register |  | com.gratex.bl.gko.SlaRequestWorkflowExtension |




### Property Permissions by Action

| Action     | Access | Roles                 | Properties            | Denied |
|:-----------|:-------|:----------------------|:----------------------|:-------|
| update | write | @projectAdmin, ESB_SLA, IS_SLADIRECTOR, IS_SLAMEMBER, IS_SLAHEAD | serviceType, dueDate, investmentAction, limit, parentMilestone, solver, proposalPlannedDate, timeDemand, priceExcludingVat, projectTags, customerSlaId, buildNumberForDelivery, proposalPlannedAcceptationDate, transitionLogCorrection, commentNote, businessPriority, billingDate, controllingItems, revisedName, name, parentItem, revisedDescriptionNote, stepsToReproduceNote, billingData, startDate, lob, supervisor, customerInternalSlaId, solutionNote, environmentDeployment, limitItems, descriptionNote, customerPriority, subRequesterCompany, acceptationProtocolSigned, nextStepDate, priceIncludingVat, resolutionTime, submitterCompany, solutionDuration, environment, servicePlannedDate, build, ranking |  |




## rejected state



### State Actions

| Action                      | Target State      | Description            | Roles                  | Predicates             | Rules                  |
|:----------------------------|-------------------|------------------------|------------------------|------------------------|------------------------|
| backToRegistered | registered | Return the rejected bug to the registered state for re-evaluation or correction | @projectAdmin, ESB_SLA, IS_SLADIRECTOR, CUSTOMER, IS_SLAMEMBER, IS_SLAHEAD |  | nextStepDate_backToRegistered |
| update | rejected | Edit bug details after rejection | @projectAdmin, ESB_SLA, IS_SLADIRECTOR, CUSTOMER, IS_SLAMEMBER, IS_SLAHEAD |  | nextStepDate_update |




### Action Functions

| Type                  | Name                  | Description            | Implemented In Class   |
|:----------------------|-----------------------|------------------------|------------------------|
| rule | nextStepDate_backToRegistered |  | com.gratex.bl.gko.SlaRequestWorkflowExtension |
| rule | nextStepDate_update |  | com.gratex.bl.gko.SlaRequestWorkflowExtension |




### Property Permissions by Action

| Action     | Access | Roles                 | Properties            | Denied |
|:-----------|:-------|:----------------------|:----------------------|:-------|
| update | write | CUSTOMER | customerSlaId, name, customerPriority, lob, investmentAction, projectTags, unfreezePlannedDate, supervisor, referentialRequest, businessPriority, stepsToReproduceNote, descriptionNote |  |
| update | write | @projectAdmin, ESB_SLA, IS_SLADIRECTOR, IS_SLAMEMBER, IS_SLAHEAD | serviceType, dueDate, investmentAction, limit, parentMilestone, solver, proposalPlannedDate, timeDemand, priceExcludingVat, projectTags, customerSlaId, buildNumberForDelivery, proposalPlannedAcceptationDate, transitionLogCorrection, commentNote, businessPriority, billingDate, controllingItems, revisedName, name, parentItem, revisedDescriptionNote, stepsToReproduceNote, billingData, startDate, lob, supervisor, customerInternalSlaId, solutionNote, environmentDeployment, limitItems, descriptionNote, customerPriority, subRequesterCompany, acceptationProtocolSigned, nextStepDate, priceIncludingVat, resolutionTime, submitterCompany, solutionDuration, environment, servicePlannedDate, build, ranking |  |




## serviceDelivered state



### State Actions

| Action                      | Target State      | Description            | Roles                  | Predicates             | Rules                  |
|:----------------------------|-------------------|------------------------|------------------------|------------------------|------------------------|
| acceptService | serviceAccepted | Customer formally accepts the delivered solution; the bug is closed as service accepted | @projectAdmin, ESB_SLA, IS_SLADIRECTOR, CUSTOMER, IS_SLAMEMBER, IS_SLAHEAD |  | nextStepDate_acceptService |
| update | serviceDelivered | Edit bug details after service delivery | @projectAdmin, ESB_SLA, IS_SLADIRECTOR, CUSTOMER, IS_SLAMEMBER, IS_SLAHEAD |  | nextStepDate_update |
| doNotAcceptService | serviceNotAccepted | Customer rejects the delivered service; the solution must be revised | @projectAdmin, ESB_SLA, IS_SLADIRECTOR, CUSTOMER, IS_SLAMEMBER, IS_SLAHEAD |  | nextStepDate_doNotAcceptService |




### Action Functions

| Type                  | Name                  | Description            | Implemented In Class   |
|:----------------------|-----------------------|------------------------|------------------------|
| rule | nextStepDate_acceptService |  | com.gratex.bl.gko.SlaRequestWorkflowExtension |
| rule | nextStepDate_update |  | com.gratex.bl.gko.SlaRequestWorkflowExtension |
| rule | nextStepDate_doNotAcceptService |  | com.gratex.bl.gko.SlaRequestWorkflowExtension |




### Property Permissions by Action

| Action     | Access | Roles                 | Properties            | Denied |
|:-----------|:-------|:----------------------|:----------------------|:-------|
| update | write | CUSTOMER | customerSlaId, name, customerPriority, lob, investmentAction, projectTags, unfreezePlannedDate, supervisor, referentialRequest, businessPriority, stepsToReproduceNote, descriptionNote |  |
| update | write | @projectAdmin, ESB_SLA, IS_SLADIRECTOR, IS_SLAMEMBER, IS_SLAHEAD | serviceType, dueDate, investmentAction, limit, parentMilestone, solver, proposalPlannedDate, timeDemand, priceExcludingVat, projectTags, customerSlaId, buildNumberForDelivery, proposalPlannedAcceptationDate, transitionLogCorrection, commentNote, businessPriority, billingDate, controllingItems, revisedName, name, parentItem, revisedDescriptionNote, stepsToReproduceNote, billingData, startDate, lob, supervisor, customerInternalSlaId, solutionNote, environmentDeployment, limitItems, descriptionNote, customerPriority, subRequesterCompany, acceptationProtocolSigned, nextStepDate, priceIncludingVat, resolutionTime, submitterCompany, solutionDuration, environment, servicePlannedDate, build, ranking |  |
| update | write | @projectAdmin, ESB_SLA, IS_SLADIRECTOR, CUSTOMER, IS_SLAMEMBER, IS_SLAHEAD | serviceAcceptationNote |  |




## registered state



### State Actions

| Action                      | Target State      | Description            | Roles                  | Predicates             | Rules                  |
|:----------------------------|-------------------|------------------------|------------------------|------------------------|------------------------|
| reject | rejected | Reject the bug as invalid, out of scope, or a duplicate | @projectAdmin, ESB_SLA, IS_SLADIRECTOR, IS_SLAMEMBER, IS_SLAHEAD |  | nextStepDate_reject |
| update | registered | Edit registered bug details | @projectAdmin, ESB_SLA, IS_SLADIRECTOR, IS_SLAMEMBER, IS_SLAHEAD |  | nextStepDate_update |
| solutionToProgress | solutionInProgress | Begin solution work on the bug, creating an implementation task for tracking the fix | @projectAdmin, ESB_SLA, IS_SLADIRECTOR, IS_SLAMEMBER, IS_SLAHEAD |  | nextStepDate_solutionToProgress, Create Implementation Task |




### Action Functions

| Type                  | Name                  | Description            | Implemented In Class   |
|:----------------------|-----------------------|------------------------|------------------------|
| rule | nextStepDate_reject |  | com.gratex.bl.gko.SlaRequestWorkflowExtension |
| rule | nextStepDate_update |  | com.gratex.bl.gko.SlaRequestWorkflowExtension |
| rule | nextStepDate_solutionToProgress |  | com.gratex.bl.gko.SlaRequestWorkflowExtension |
| rule | Create Implementation Task | Creates an implementation task (type: impl) linked to this SLA bug to track the technical fix work | com.gratex.bl.gko.SlaBugWorkflow |




### Property Permissions by Action

| Action     | Access | Roles                 | Properties            | Denied |
|:-----------|:-------|:----------------------|:----------------------|:-------|
| update | write | @projectAdmin, ESB_SLA, IS_SLADIRECTOR, IS_SLAMEMBER, IS_SLAHEAD | serviceType, dueDate, investmentAction, limit, parentMilestone, solver, proposalPlannedDate, timeDemand, priceExcludingVat, projectTags, customerSlaId, buildNumberForDelivery, proposalPlannedAcceptationDate, transitionLogCorrection, commentNote, businessPriority, billingDate, controllingItems, revisedName, name, parentItem, revisedDescriptionNote, stepsToReproduceNote, billingData, startDate, lob, supervisor, customerInternalSlaId, solutionNote, environmentDeployment, limitItems, descriptionNote, customerPriority, subRequesterCompany, acceptationProtocolSigned, nextStepDate, priceIncludingVat, resolutionTime, submitterCompany, solutionDuration, environment, servicePlannedDate, build, ranking |  |




## frozen state



### State Actions

| Action                      | Target State      | Description            | Roles                  | Predicates             | Rules                  |
|:----------------------------|-------------------|------------------------|------------------------|------------------------|------------------------|
| requestUnfreeze | unfreezeRequested | Request that the frozen support request be unfrozen | @projectAdmin, ESB_SLA, IS_SLADIRECTOR, IS_SLAMEMBER, IS_SLAHEAD |  | Reopen Canceled Tasks, nextStepDate_requestUnfreeze |
| update | frozen | Edit support request details while it is frozen | @projectAdmin, ESB_SLA, IS_SLADIRECTOR, IS_SLAMEMBER, IS_SLAHEAD |  | nextStepDate_update |




### Action Functions

| Type                  | Name                  | Description            | Implemented In Class   |
|:----------------------|-----------------------|------------------------|------------------------|
| rule | Reopen Canceled Tasks | Reopen all canceled tasks related to sla request. | com.gratex.bl.gko.SlaBugWorkflow |
| rule | nextStepDate_requestUnfreeze |  | com.gratex.bl.gko.SlaRequestWorkflowExtension |
| rule | nextStepDate_update |  | com.gratex.bl.gko.SlaRequestWorkflowExtension |




### Property Permissions by Action

| Action     | Access | Roles                 | Properties            | Denied |
|:-----------|:-------|:----------------------|:----------------------|:-------|
| update | write | @projectAdmin, ESB_SLA, IS_SLADIRECTOR, IS_SLAMEMBER, IS_SLAHEAD | serviceType, dueDate, investmentAction, limit, parentMilestone, solver, proposalPlannedDate, timeDemand, priceExcludingVat, projectTags, customerSlaId, buildNumberForDelivery, proposalPlannedAcceptationDate, transitionLogCorrection, commentNote, businessPriority, billingDate, controllingItems, revisedName, name, parentItem, revisedDescriptionNote, stepsToReproduceNote, billingData, startDate, lob, supervisor, customerInternalSlaId, solutionNote, environmentDeployment, limitItems, descriptionNote, customerPriority, subRequesterCompany, acceptationProtocolSigned, nextStepDate, priceIncludingVat, resolutionTime, submitterCompany, solutionDuration, environment, servicePlannedDate, build, ranking |  |




## solved state



### State Actions

| Action                      | Target State      | Description            | Roles                  | Predicates             | Rules                  |
|:----------------------------|-------------------|------------------------|------------------------|------------------------|------------------------|
| toTesting | inTesting | Hand the solution off to the tester for formal verification | @projectAdmin, ESB_SLA, IS_SLADIRECTOR, IS_SLAMEMBER, IS_SLAHEAD |  | nextStepDate_toTesting |
| backToSolutionInProgress | solutionInProgress | Return the bug to active development if additional changes are needed after review | @projectAdmin, ESB_SLA, IS_SLADIRECTOR, IS_SLAMEMBER, IS_SLAHEAD |  | nextStepDate_backToSolutionInProgress, Reopen Implementation Task |
| update | solved | Edit bug details in the solved state | @projectAdmin, ESB_SLA, IS_SLADIRECTOR, IS_SLAMEMBER, IS_SLAHEAD |  | nextStepDate_update |
| deliverService | serviceDelivered | Deliver the solution directly to the customer without a separate testing phase | @projectAdmin, ESB_SLA, IS_SLADIRECTOR, IS_SLAMEMBER, IS_SLAHEAD |  | nextStepDate_deliverService |




### Action Functions

| Type                  | Name                  | Description            | Implemented In Class   |
|:----------------------|-----------------------|------------------------|------------------------|
| rule | nextStepDate_toTesting |  | com.gratex.bl.gko.SlaRequestWorkflowExtension |
| rule | nextStepDate_backToSolutionInProgress |  | com.gratex.bl.gko.SlaRequestWorkflowExtension |
| rule | Reopen Implementation Task | Reopens an implementation task (type: impl) linked to this CHR item to track the effort implementation work | com.gratex.bl.gko.SlaBugWorkflow |
| rule | nextStepDate_update |  | com.gratex.bl.gko.SlaRequestWorkflowExtension |
| rule | nextStepDate_deliverService |  | com.gratex.bl.gko.SlaRequestWorkflowExtension |




### Property Permissions by Action

| Action     | Access | Roles                 | Properties            | Denied |
|:-----------|:-------|:----------------------|:----------------------|:-------|
| update | write | @projectAdmin, ESB_SLA, IS_SLADIRECTOR, IS_SLAMEMBER, IS_SLAHEAD | serviceType, dueDate, investmentAction, limit, parentMilestone, solver, proposalPlannedDate, timeDemand, priceExcludingVat, projectTags, customerSlaId, buildNumberForDelivery, proposalPlannedAcceptationDate, transitionLogCorrection, commentNote, businessPriority, billingDate, controllingItems, revisedName, name, parentItem, revisedDescriptionNote, stepsToReproduceNote, billingData, startDate, lob, supervisor, customerInternalSlaId, solutionNote, environmentDeployment, limitItems, descriptionNote, customerPriority, subRequesterCompany, acceptationProtocolSigned, nextStepDate, priceIncludingVat, resolutionTime, submitterCompany, solutionDuration, environment, servicePlannedDate, build, ranking |  |




## inTesting state



### State Actions

| Action                      | Target State      | Description            | Roles                  | Predicates             | Rules                  |
|:----------------------------|-------------------|------------------------|------------------------|------------------------|------------------------|
| doNotAcceptTest | testingNotAccepted | Testing failed; the bug moves to testing not accepted for further development | @projectAdmin, ESB_SLA, IS_SLADIRECTOR, CUSTOMER, IS_SLAMEMBER, IS_SLAHEAD |  | nextStepDate_doNotAcceptTest |
| acceptTest | testingAccepted | Testing passed; the bug advances to the testing accepted state ready for service delivery | @projectAdmin, ESB_SLA, IS_SLADIRECTOR, CUSTOMER, IS_SLAMEMBER, IS_SLAHEAD |  | nextStepDate_acceptTest |
| update | inTesting | Edit bug details while it is under testing | @projectAdmin, ESB_SLA, IS_SLADIRECTOR, CUSTOMER, IS_SLAMEMBER, IS_SLAHEAD |  | nextStepDate_update |




### Action Functions

| Type                  | Name                  | Description            | Implemented In Class   |
|:----------------------|-----------------------|------------------------|------------------------|
| rule | nextStepDate_doNotAcceptTest |  | com.gratex.bl.gko.SlaRequestWorkflowExtension |
| rule | nextStepDate_acceptTest |  | com.gratex.bl.gko.SlaRequestWorkflowExtension |
| rule | nextStepDate_update |  | com.gratex.bl.gko.SlaRequestWorkflowExtension |




### Property Permissions by Action

| Action     | Access | Roles                 | Properties            | Denied |
|:-----------|:-------|:----------------------|:----------------------|:-------|
| update | write | CUSTOMER | customerSlaId, name, customerPriority, lob, investmentAction, projectTags, unfreezePlannedDate, supervisor, referentialRequest, businessPriority, stepsToReproduceNote, descriptionNote |  |
| update | write | @projectAdmin, ESB_SLA, IS_SLADIRECTOR, IS_SLAMEMBER, IS_SLAHEAD | serviceType, dueDate, investmentAction, limit, parentMilestone, solver, proposalPlannedDate, timeDemand, priceExcludingVat, projectTags, customerSlaId, buildNumberForDelivery, proposalPlannedAcceptationDate, transitionLogCorrection, commentNote, businessPriority, billingDate, controllingItems, revisedName, name, parentItem, revisedDescriptionNote, stepsToReproduceNote, billingData, startDate, lob, supervisor, customerInternalSlaId, solutionNote, environmentDeployment, limitItems, descriptionNote, customerPriority, subRequesterCompany, acceptationProtocolSigned, nextStepDate, priceIncludingVat, resolutionTime, submitterCompany, solutionDuration, environment, servicePlannedDate, build, ranking |  |




## freezeRequested state



### State Actions

| Action                      | Target State      | Description            | Roles                  | Predicates             | Rules                  |
|:----------------------------|-------------------|------------------------|------------------------|------------------------|------------------------|
| update | freezeRequested | Edit support request details while a freeze request is pending | @projectAdmin, ESB_SLA, IS_SLADIRECTOR, IS_SLAMEMBER, IS_SLAHEAD |  | nextStepDate_update |
| acceptFreeze | frozen | Accept the freeze request; the support request is frozen and no active work proceeds | @projectAdmin, ESB_SLA, IS_SLADIRECTOR, IS_SLAMEMBER, IS_SLAHEAD |  | nextStepDate_acceptFreeze, Cancel Opened Tasks |
| rejectFreeze | freezeRequested | Reject the freeze request; the support request transitions to the freeze rejected state | @projectAdmin, ESB_SLA, IS_SLADIRECTOR, IS_SLAMEMBER, IS_SLAHEAD |  | nextStepDate_rejectFreeze, Restore Freeze Entry State |




### Action Functions

| Type                  | Name                  | Description            | Implemented In Class   |
|:----------------------|-----------------------|------------------------|------------------------|
| rule | nextStepDate_update |  | com.gratex.bl.gko.SlaRequestWorkflowExtension |
| rule | nextStepDate_acceptFreeze |  | com.gratex.bl.gko.SlaRequestWorkflowExtension |
| rule | Cancel Opened Tasks | Cancel all opened tasks related to sla request. | com.gratex.bl.gko.SlaBugWorkflow |
| rule | nextStepDate_rejectFreeze |  | com.gratex.bl.gko.SlaRequestWorkflowExtension |
| rule | Restore Freeze Entry State | Restores the workflow state to the saved pre-freeze entry state and clears the stored state | com.gratex.bl.gko.SlaBugWorkflow |




### Property Permissions by Action

| Action     | Access | Roles                 | Properties            | Denied |
|:-----------|:-------|:----------------------|:----------------------|:-------|
| update | write | @projectAdmin, ESB_SLA, IS_SLADIRECTOR, IS_SLAMEMBER, IS_SLAHEAD | serviceType, dueDate, investmentAction, limit, parentMilestone, solver, proposalPlannedDate, timeDemand, priceExcludingVat, projectTags, customerSlaId, buildNumberForDelivery, proposalPlannedAcceptationDate, transitionLogCorrection, commentNote, businessPriority, billingDate, controllingItems, revisedName, name, parentItem, revisedDescriptionNote, stepsToReproduceNote, billingData, startDate, lob, supervisor, customerInternalSlaId, solutionNote, environmentDeployment, limitItems, descriptionNote, customerPriority, subRequesterCompany, acceptationProtocolSigned, nextStepDate, priceIncludingVat, resolutionTime, submitterCompany, solutionDuration, environment, servicePlannedDate, build, ranking |  |
| update | write | @projectAdmin, ESB_SLA, IS_SLADIRECTOR, CUSTOMER, IS_SLAMEMBER, IS_SLAHEAD | freezeAcceptationNote |  |




## testingNotAccepted state



### State Actions

| Action                      | Target State      | Description            | Roles                  | Predicates             | Rules                  |
|:----------------------------|-------------------|------------------------|------------------------|------------------------|------------------------|
| update | testingNotAccepted | Edit bug details after testing rejection | @projectAdmin, ESB_SLA, IS_SLADIRECTOR, IS_SLAMEMBER, IS_SLAHEAD |  | nextStepDate_update |
| solutionToProgress | solutionInProgress | Return the bug to active development to address the testing failures | @projectAdmin, ESB_SLA, IS_SLADIRECTOR, IS_SLAMEMBER, IS_SLAHEAD |  | nextStepDate_solutionToProgress, Reopen Implementation Task |
| backToTesting | inTesting | Return the bug to the testing state without going back to development | @projectAdmin, ESB_SLA, IS_SLADIRECTOR, IS_SLAMEMBER, IS_SLAHEAD |  | nextStepDate_backToTesting |




### Action Functions

| Type                  | Name                  | Description            | Implemented In Class   |
|:----------------------|-----------------------|------------------------|------------------------|
| rule | nextStepDate_update |  | com.gratex.bl.gko.SlaRequestWorkflowExtension |
| rule | nextStepDate_solutionToProgress |  | com.gratex.bl.gko.SlaRequestWorkflowExtension |
| rule | Reopen Implementation Task | Reopens an implementation task (type: impl) linked to this CHR item to track the effort implementation work | com.gratex.bl.gko.SlaBugWorkflow |
| rule | nextStepDate_backToTesting |  | com.gratex.bl.gko.SlaRequestWorkflowExtension |




### Property Permissions by Action

| Action     | Access | Roles                 | Properties            | Denied |
|:-----------|:-------|:----------------------|:----------------------|:-------|
| update | write | @projectAdmin, ESB_SLA, IS_SLADIRECTOR, IS_SLAMEMBER, IS_SLAHEAD | serviceType, dueDate, investmentAction, limit, parentMilestone, solver, proposalPlannedDate, timeDemand, priceExcludingVat, projectTags, customerSlaId, buildNumberForDelivery, proposalPlannedAcceptationDate, transitionLogCorrection, commentNote, businessPriority, billingDate, controllingItems, revisedName, name, parentItem, revisedDescriptionNote, stepsToReproduceNote, billingData, startDate, lob, supervisor, customerInternalSlaId, solutionNote, environmentDeployment, limitItems, descriptionNote, customerPriority, subRequesterCompany, acceptationProtocolSigned, nextStepDate, priceIncludingVat, resolutionTime, submitterCompany, solutionDuration, environment, servicePlannedDate, build, ranking |  |




## canceled state



### State Actions

| Action                      | Target State      | Description            | Roles                  | Predicates             | Rules                  |
|:----------------------------|-------------------|------------------------|------------------------|------------------------|------------------------|
| reopen | canceled | Reopen the canceled bug, restoring the workflow state to where the cancellation was originally requested | @projectAdmin, ESB_SLA, IS_SLADIRECTOR, IS_SLAMEMBER, IS_SLAHEAD |  | Restore Cancel Entry State, nextStepDate_reopen |




### Action Functions

| Type                  | Name                  | Description            | Implemented In Class   |
|:----------------------|-----------------------|------------------------|------------------------|
| rule | Restore Cancel Entry State | Restores the workflow state to the saved pre-cancel entry state and clears the stored state | com.gratex.bl.gko.SlaBugWorkflow |
| rule | nextStepDate_reopen |  | com.gratex.bl.gko.SlaRequestWorkflowExtension |




## unfreezeRequested state



### State Actions

| Action                      | Target State      | Description            | Roles                  | Predicates             | Rules                  |
|:----------------------------|-------------------|------------------------|------------------------|------------------------|------------------------|
| acceptUnfreeze | frozen | Accept the freeze request; the support request is frozen and no active work proceeds | @projectAdmin, ESB_SLA, IS_SLADIRECTOR, IS_SLAMEMBER, IS_SLAHEAD |  | Restore Freeze Entry State, nextStepDate_acceptUnfreeze |
| rejectUnfreeze | frozen | Reject the freeze request; the support request transitions to the freeze rejected state | @projectAdmin, ESB_SLA, IS_SLADIRECTOR, IS_SLAMEMBER, IS_SLAHEAD |  | nextStepDate_rejectUnfreeze |
| update | unfreezeRequested | Edit support request details while an unfreeze request is pending | @projectAdmin, ESB_SLA, IS_SLADIRECTOR, IS_SLAMEMBER, IS_SLAHEAD |  | nextStepDate_update |




### Action Functions

| Type                  | Name                  | Description            | Implemented In Class   |
|:----------------------|-----------------------|------------------------|------------------------|
| rule | Restore Freeze Entry State | Restores the workflow state to the saved pre-freeze entry state and clears the stored state | com.gratex.bl.gko.SlaBugWorkflow |
| rule | nextStepDate_acceptUnfreeze |  | com.gratex.bl.gko.SlaRequestWorkflowExtension |
| rule | nextStepDate_rejectUnfreeze |  | com.gratex.bl.gko.SlaRequestWorkflowExtension |
| rule | nextStepDate_update |  | com.gratex.bl.gko.SlaRequestWorkflowExtension |




### Property Permissions by Action

| Action     | Access | Roles                 | Properties            | Denied |
|:-----------|:-------|:----------------------|:----------------------|:-------|
| update | write | @projectAdmin, ESB_SLA, IS_SLADIRECTOR, IS_SLAMEMBER, IS_SLAHEAD | serviceType, dueDate, investmentAction, limit, parentMilestone, solver, proposalPlannedDate, timeDemand, priceExcludingVat, projectTags, customerSlaId, buildNumberForDelivery, proposalPlannedAcceptationDate, transitionLogCorrection, commentNote, businessPriority, billingDate, controllingItems, revisedName, name, parentItem, revisedDescriptionNote, stepsToReproduceNote, billingData, startDate, lob, supervisor, customerInternalSlaId, solutionNote, environmentDeployment, limitItems, descriptionNote, customerPriority, subRequesterCompany, acceptationProtocolSigned, nextStepDate, priceIncludingVat, resolutionTime, submitterCompany, solutionDuration, environment, servicePlannedDate, build, ranking |  |
| update | write | @projectAdmin, ESB_SLA, IS_SLADIRECTOR, CUSTOMER, IS_SLAMEMBER, IS_SLAHEAD | unfreezeAcceptationNote |  |




## serviceNotAccepted state



### State Actions

| Action                      | Target State      | Description            | Roles                  | Predicates             | Rules                  |
|:----------------------------|-------------------|------------------------|------------------------|------------------------|------------------------|
| backToServiceDelivered | serviceDelivered | Return the bug to the service delivered state without restarting development | @projectAdmin, ESB_SLA, IS_SLADIRECTOR, IS_SLAMEMBER, IS_SLAHEAD |  | nextStepDate_backToServiceDelivered |
| update | serviceNotAccepted | Edit bug details after service rejection | @projectAdmin, ESB_SLA, IS_SLADIRECTOR, IS_SLAMEMBER, IS_SLAHEAD |  | nextStepDate_update |
| solutionToProgress | solutionInProgress | Return the bug to active development to address the customer's rejection | @projectAdmin, ESB_SLA, IS_SLADIRECTOR, IS_SLAMEMBER, IS_SLAHEAD |  | nextStepDate_solutionToProgress, Reopen Implementation Task |




### Action Functions

| Type                  | Name                  | Description            | Implemented In Class   |
|:----------------------|-----------------------|------------------------|------------------------|
| rule | nextStepDate_backToServiceDelivered |  | com.gratex.bl.gko.SlaRequestWorkflowExtension |
| rule | nextStepDate_update |  | com.gratex.bl.gko.SlaRequestWorkflowExtension |
| rule | nextStepDate_solutionToProgress |  | com.gratex.bl.gko.SlaRequestWorkflowExtension |
| rule | Reopen Implementation Task | Reopens an implementation task (type: impl) linked to this CHR item to track the effort implementation work | com.gratex.bl.gko.SlaBugWorkflow |




### Property Permissions by Action

| Action     | Access | Roles                 | Properties            | Denied |
|:-----------|:-------|:----------------------|:----------------------|:-------|
| update | write | @projectAdmin, ESB_SLA, IS_SLADIRECTOR, IS_SLAMEMBER, IS_SLAHEAD | serviceType, dueDate, investmentAction, limit, parentMilestone, solver, proposalPlannedDate, timeDemand, priceExcludingVat, projectTags, customerSlaId, buildNumberForDelivery, proposalPlannedAcceptationDate, transitionLogCorrection, commentNote, businessPriority, billingDate, controllingItems, revisedName, name, parentItem, revisedDescriptionNote, stepsToReproduceNote, billingData, startDate, lob, supervisor, customerInternalSlaId, solutionNote, environmentDeployment, limitItems, descriptionNote, customerPriority, subRequesterCompany, acceptationProtocolSigned, nextStepDate, priceIncludingVat, resolutionTime, submitterCompany, solutionDuration, environment, servicePlannedDate, build, ranking |  |




## serviceAccepted state



### State Actions

| Action                      | Target State      | Description            | Roles                  | Predicates             | Rules                  |
|:----------------------------|-------------------|------------------------|------------------------|------------------------|------------------------|
| reopen | serviceNotAccepted | Reopen the accepted bug if new issues are discovered after acceptance | @projectAdmin, ESB_SLA, IS_SLADIRECTOR, IS_SLAMEMBER, IS_SLAHEAD |  | nextStepDate_reopen |
| update | serviceAccepted | Allow minor corrections to the accepted bug record | @projectAdmin, ESB_SLA, IS_SLADIRECTOR, IS_SLAMEMBER, IS_SLAHEAD |  | nextStepDate_update |




### Action Functions

| Type                  | Name                  | Description            | Implemented In Class   |
|:----------------------|-----------------------|------------------------|------------------------|
| rule | nextStepDate_reopen |  | com.gratex.bl.gko.SlaRequestWorkflowExtension |
| rule | nextStepDate_update |  | com.gratex.bl.gko.SlaRequestWorkflowExtension |




### Property Permissions by Action

| Action     | Access | Roles                 | Properties            | Denied |
|:-----------|:-------|:----------------------|:----------------------|:-------|
| update | write | @projectAdmin, ESB_SLA, IS_SLADIRECTOR, IS_SLAMEMBER, IS_SLAHEAD | serviceType, dueDate, investmentAction, limit, parentMilestone, solver, proposalPlannedDate, timeDemand, priceExcludingVat, projectTags, customerSlaId, buildNumberForDelivery, proposalPlannedAcceptationDate, transitionLogCorrection, commentNote, businessPriority, billingDate, controllingItems, revisedName, name, parentItem, revisedDescriptionNote, stepsToReproduceNote, billingData, startDate, lob, supervisor, customerInternalSlaId, solutionNote, environmentDeployment, limitItems, descriptionNote, customerPriority, subRequesterCompany, acceptationProtocolSigned, nextStepDate, priceIncludingVat, resolutionTime, submitterCompany, solutionDuration, environment, servicePlannedDate, build, ranking |  |




## solutionInProgress state



### State Actions

| Action                      | Target State      | Description            | Roles                  | Predicates             | Rules                  |
|:----------------------------|-------------------|------------------------|------------------------|------------------------|------------------------|
| requestCooperation | cooperation | Request input or data from the customer needed to complete the solution | @projectAdmin, ESB_SLA, IS_SLADIRECTOR, IS_SLAMEMBER, IS_SLAHEAD |  | nextStepDate_requestCooperation |
| update | solutionInProgress | Edit bug details while solution work is in progress | @projectAdmin, ESB_SLA, IS_SLADIRECTOR, IS_SLAMEMBER, IS_SLAHEAD |  | nextStepDate_update |
| toSolved | solved | Mark the solution as complete and advance the bug to the solved state | @projectAdmin, ESB_SLA, IS_SLADIRECTOR, IS_SLAMEMBER, IS_SLAHEAD |  | nextStepDate_toSolved |




### Action Functions

| Type                  | Name                  | Description            | Implemented In Class   |
|:----------------------|-----------------------|------------------------|------------------------|
| rule | nextStepDate_requestCooperation |  | com.gratex.bl.gko.SlaRequestWorkflowExtension |
| rule | nextStepDate_update |  | com.gratex.bl.gko.SlaRequestWorkflowExtension |
| rule | nextStepDate_toSolved |  | com.gratex.bl.gko.SlaRequestWorkflowExtension |




### Property Permissions by Action

| Action     | Access | Roles                 | Properties            | Denied |
|:-----------|:-------|:----------------------|:----------------------|:-------|
| update | write | @projectAdmin, ESB_SLA, IS_SLADIRECTOR, IS_SLAMEMBER, IS_SLAHEAD | serviceType, dueDate, investmentAction, limit, parentMilestone, solver, proposalPlannedDate, timeDemand, priceExcludingVat, projectTags, customerSlaId, buildNumberForDelivery, proposalPlannedAcceptationDate, transitionLogCorrection, commentNote, businessPriority, billingDate, controllingItems, revisedName, name, parentItem, revisedDescriptionNote, stepsToReproduceNote, billingData, startDate, lob, supervisor, customerInternalSlaId, solutionNote, environmentDeployment, limitItems, descriptionNote, customerPriority, subRequesterCompany, acceptationProtocolSigned, nextStepDate, priceIncludingVat, resolutionTime, submitterCompany, solutionDuration, environment, servicePlannedDate, build, ranking |  |




## cancelRequested state



### State Actions

| Action                      | Target State      | Description            | Roles                  | Predicates             | Rules                  |
|:----------------------------|-------------------|------------------------|------------------------|------------------------|------------------------|
| update | cancelRequested | Edit support request details while a cancellation request is pending | @projectAdmin, ESB_SLA, IS_SLADIRECTOR, IS_SLAMEMBER, IS_SLAHEAD |  | nextStepDate_update |
| rejectCancel | cancelRequested | Reject the cancellation, restoring the support request to its prior state | @projectAdmin, ESB_SLA, IS_SLADIRECTOR, IS_SLAMEMBER, IS_SLAHEAD |  | Restore Cancel Entry State, nextStepDate_rejectCancel |
| acceptCancel | canceled | Accept the cancellation; the support request transitions to the canceled state | @projectAdmin, ESB_SLA, IS_SLADIRECTOR, IS_SLAMEMBER, IS_SLAHEAD |  | nextStepDate_acceptCancel, Cancel Opened Tasks |




### Action Functions

| Type                  | Name                  | Description            | Implemented In Class   |
|:----------------------|-----------------------|------------------------|------------------------|
| rule | nextStepDate_update |  | com.gratex.bl.gko.SlaRequestWorkflowExtension |
| rule | Restore Cancel Entry State | Restores the workflow state to the saved pre-cancel entry state and clears the stored state | com.gratex.bl.gko.SlaBugWorkflow |
| rule | nextStepDate_rejectCancel |  | com.gratex.bl.gko.SlaRequestWorkflowExtension |
| rule | nextStepDate_acceptCancel |  | com.gratex.bl.gko.SlaRequestWorkflowExtension |
| rule | Cancel Opened Tasks | Cancel all opened tasks related to sla request. | com.gratex.bl.gko.SlaBugWorkflow |




### Property Permissions by Action

| Action     | Access | Roles                 | Properties            | Denied |
|:-----------|:-------|:----------------------|:----------------------|:-------|
| update | write | @projectAdmin, ESB_SLA, IS_SLADIRECTOR, IS_SLAMEMBER, IS_SLAHEAD | serviceType, dueDate, investmentAction, limit, parentMilestone, solver, proposalPlannedDate, timeDemand, priceExcludingVat, projectTags, customerSlaId, buildNumberForDelivery, proposalPlannedAcceptationDate, transitionLogCorrection, commentNote, businessPriority, billingDate, controllingItems, revisedName, name, parentItem, revisedDescriptionNote, stepsToReproduceNote, billingData, startDate, lob, supervisor, customerInternalSlaId, solutionNote, environmentDeployment, limitItems, descriptionNote, customerPriority, subRequesterCompany, acceptationProtocolSigned, nextStepDate, priceIncludingVat, resolutionTime, submitterCompany, solutionDuration, environment, servicePlannedDate, build, ranking |  |
| update | write | @projectAdmin, ESB_SLA, IS_SLADIRECTOR, CUSTOMER, IS_SLAMEMBER, IS_SLAHEAD | cancelAcceptationNote |  |




## cooperation state



### State Actions

| Action                      | Target State      | Description            | Roles                  | Predicates             | Rules                  |
|:----------------------------|-------------------|------------------------|------------------------|------------------------|------------------------|
| update | cooperation | Edit bug details while waiting for customer cooperation | @projectAdmin, ESB_SLA, IS_SLADIRECTOR, CUSTOMER, IS_SLAMEMBER, IS_SLAHEAD |  | nextStepDate_update |
| provideCooperation | solutionInProgress | Customer has provided the requested input; resume active solution work | @projectAdmin, ESB_SLA, IS_SLADIRECTOR, CUSTOMER, IS_SLAMEMBER, IS_SLAHEAD |  | taskBackToProgress, nextStepDate_provideCooperation |




### Action Functions

| Type                  | Name                  | Description            | Implemented In Class   |
|:----------------------|-----------------------|------------------------|------------------------|
| rule | nextStepDate_update |  | com.gratex.bl.gko.SlaRequestWorkflowExtension |
| rule | taskBackToProgress |  | com.gratex.bl.gko.SlaBugWorkflow |
| rule | nextStepDate_provideCooperation |  | com.gratex.bl.gko.SlaRequestWorkflowExtension |




### Property Permissions by Action

| Action     | Access | Roles                 | Properties            | Denied |
|:-----------|:-------|:----------------------|:----------------------|:-------|
| update | write | CUSTOMER | customerSlaId, name, customerPriority, lob, investmentAction, projectTags, unfreezePlannedDate, supervisor, referentialRequest, businessPriority, stepsToReproduceNote, descriptionNote |  |
| update | write | @projectAdmin, ESB_SLA, IS_SLADIRECTOR, IS_SLAMEMBER, IS_SLAHEAD | serviceType, dueDate, investmentAction, limit, parentMilestone, solver, proposalPlannedDate, timeDemand, priceExcludingVat, projectTags, customerSlaId, buildNumberForDelivery, proposalPlannedAcceptationDate, transitionLogCorrection, commentNote, businessPriority, billingDate, controllingItems, revisedName, name, parentItem, revisedDescriptionNote, stepsToReproduceNote, billingData, startDate, lob, supervisor, customerInternalSlaId, solutionNote, environmentDeployment, limitItems, descriptionNote, customerPriority, subRequesterCompany, acceptationProtocolSigned, nextStepDate, priceIncludingVat, resolutionTime, submitterCompany, solutionDuration, environment, servicePlannedDate, build, ranking |  |

---

<!-- Generated/modified by AI Kilo Code 7.4.22-gratex-016, used model gti-litellm/deepseek-v4-flash -->

*Generated/modified by AI Kilo Code 7.4.22-gratex-016, used model gti-litellm/deepseek-v4-flash*

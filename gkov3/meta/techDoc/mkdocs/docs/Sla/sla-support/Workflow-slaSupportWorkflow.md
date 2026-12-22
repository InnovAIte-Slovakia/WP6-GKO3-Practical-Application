
# Sla Support State Diagram (slaSupportWorkflow)

![Sla Support Workflow Diagram (slaSupportWorkflow)](slaSupport-workflow-slaSupportWorkflow.svg)



# Sla Support Workflow (slaSupportWorkflow)



## Global Actions



| Action                      | Target State      | Description            | Roles                  | Predicates             | Rules                  |
|:----------------------------|-------------------|------------------------|------------------------|------------------------|------------------------|
| requestCancel | cancelRequested | Initiates a cancellation request if the current state allows it; routes to the cancelRequested state | @projectAdmin, ESB_SLA, IS_SLADIRECTOR, CUSTOMER, IS_SLAMEMBER, IS_SLAHEAD | Can Request Cancel | nextStepDate_requestCancel, Save Cancel Entry State |
| requestFreeze | freezeRequested | Initiates a freeze request if the current state allows it; routes to the freezeRequested state | @projectAdmin, ESB_SLA, IS_SLADIRECTOR, CUSTOMER, IS_SLAMEMBER, IS_SLAHEAD | Can Request Freeze | Save Freeze Entry State, nextStepDate_requestFreeze |




### Action Functions

| Type                  | Name                  | Description            | Implemented In Class   |
|:----------------------|-----------------------|------------------------|------------------------|
| rule | nextStepDate_requestCancel |  | com.gratex.bl.gko.SlaRequestWorkflowExtension |
| rule | Save Cancel Entry State | Saves the current workflow state to cancelProcessEnterState so it can be restored if the cancellation is rejected | com.gratex.bl.gko.SlaSupportWorkflow |
| predicate | Can Request Cancel | Returns true when the current state allows a cancellation request; excludes states already in a cancel or freeze process | com.gratex.bl.gko.SlaSupportWorkflow |
| rule | Save Freeze Entry State | Saves the current workflow state to freezeProcessEnterState so it can be restored if the freeze is rejected | com.gratex.bl.gko.SlaSupportWorkflow |
| rule | nextStepDate_requestFreeze |  | com.gratex.bl.gko.SlaRequestWorkflowExtension |
| predicate | Can Request Freeze | Returns true when the current state allows a freeze request; excludes states already in a cancel or freeze process | com.gratex.bl.gko.SlaSupportWorkflow |




## start state



### State Actions

| Action                      | Target State      | Description            | Roles                  | Predicates             | Rules                  |
|:----------------------------|-------------------|------------------------|------------------------|------------------------|------------------------|
| start | initial | Entry point; creates the SLA support request and routes it to the initial state awaiting registration |  |  | nextStepDate_start |




### Action Functions

| Type                  | Name                  | Description            | Implemented In Class   |
|:----------------------|-----------------------|------------------------|------------------------|
| rule | nextStepDate_start |  | com.gratex.bl.gko.SlaRequestWorkflowExtension |




### Property Permissions by Action

| Action     | Access | Roles                 | Properties            | Denied |
|:-----------|:-------|:----------------------|:----------------------|:-------|
| start | write | CUSTOMER | customerSlaId, name, customerPriority, lob, investmentAction, projectTags, unfreezePlannedDate, supervisor, referentialRequest, businessPriority, descriptionNote |  |
| start | write | @projectAdmin, ESB_SLA, IS_SLADIRECTOR, IS_SLAMEMBER, IS_SLAHEAD | serviceType, dueDate, investmentAction, domainExpert, limit, parentMilestone, solver, proposalPlannedDate, timeDemand, priceExcludingVat, projectTags, customerSlaId, buildNumberForDelivery, proposalPlannedAcceptationDate, transitionLogCorrection, commentNote, businessPriority, billingDate, controllingItems, revisedName, name, parentItem, revisedDescriptionNote, billingData, startDate, lob, supervisor, customerInternalSlaId, solutionNote, environmentDeployment, limitItems, descriptionNote, customerPriority, subRequesterCompany, acceptationProtocolSigned, projectPart, nextStepDate, priceIncludingVat, resolutionTime, submitterCompany, solutionDuration, environment, servicePlannedDate, build, ranking |  |




## testingAccepted state



### State Actions

| Action                      | Target State      | Description            | Roles                  | Predicates             | Rules                  |
|:----------------------------|-------------------|------------------------|------------------------|------------------------|------------------------|
| update | testingAccepted | Edit support request details after testing acceptance | @projectAdmin, ESB_SLA, IS_SLADIRECTOR, IS_SLAMEMBER, IS_SLAHEAD |  | nextStepDate_update |
| deliverService | serviceDelivered | Deliver the tested solution to the customer for formal acceptance | @projectAdmin, ESB_SLA, IS_SLADIRECTOR, IS_SLAMEMBER, IS_SLAHEAD |  | nextStepDate_deliverService |




### Action Functions

| Type                  | Name                  | Description            | Implemented In Class   |
|:----------------------|-----------------------|------------------------|------------------------|
| rule | nextStepDate_update |  | com.gratex.bl.gko.SlaRequestWorkflowExtension |
| rule | nextStepDate_deliverService |  | com.gratex.bl.gko.SlaRequestWorkflowExtension |




### Property Permissions by Action

| Action     | Access | Roles                 | Properties            | Denied |
|:-----------|:-------|:----------------------|:----------------------|:-------|
| update | write | @projectAdmin, ESB_SLA, IS_SLADIRECTOR, IS_SLAMEMBER, IS_SLAHEAD | serviceType, dueDate, investmentAction, domainExpert, limit, parentMilestone, solver, proposalPlannedDate, timeDemand, priceExcludingVat, projectTags, customerSlaId, buildNumberForDelivery, proposalPlannedAcceptationDate, transitionLogCorrection, commentNote, businessPriority, billingDate, controllingItems, revisedName, name, parentItem, revisedDescriptionNote, billingData, startDate, lob, supervisor, customerInternalSlaId, solutionNote, environmentDeployment, limitItems, descriptionNote, customerPriority, subRequesterCompany, acceptationProtocolSigned, projectPart, nextStepDate, priceIncludingVat, resolutionTime, submitterCompany, solutionDuration, environment, servicePlannedDate, build, ranking |  |




## initial state



### State Actions

| Action                      | Target State      | Description            | Roles                  | Predicates             | Rules                  |
|:----------------------------|-------------------|------------------------|------------------------|------------------------|------------------------|
| update | initial | Edit support request details before registration | @projectAdmin, ESB_SLA, IS_SLADIRECTOR, IS_SLAMEMBER, IS_SLAHEAD |  | nextStepDate_update |
| register | registered | SLA office registers the support request, assigns required fields, and advances it to the registered state | @projectAdmin, ESB_SLA, IS_SLADIRECTOR, IS_SLAMEMBER, IS_SLAHEAD |  | nextStepDate_register |




### Action Functions

| Type                  | Name                  | Description            | Implemented In Class   |
|:----------------------|-----------------------|------------------------|------------------------|
| rule | nextStepDate_update |  | com.gratex.bl.gko.SlaRequestWorkflowExtension |
| rule | nextStepDate_register |  | com.gratex.bl.gko.SlaRequestWorkflowExtension |




### Property Permissions by Action

| Action     | Access | Roles                 | Properties            | Denied |
|:-----------|:-------|:----------------------|:----------------------|:-------|
| update | write | @projectAdmin, ESB_SLA, IS_SLADIRECTOR, IS_SLAMEMBER, IS_SLAHEAD | serviceType, dueDate, investmentAction, domainExpert, limit, parentMilestone, solver, proposalPlannedDate, timeDemand, priceExcludingVat, projectTags, customerSlaId, buildNumberForDelivery, proposalPlannedAcceptationDate, transitionLogCorrection, commentNote, businessPriority, billingDate, controllingItems, revisedName, name, parentItem, revisedDescriptionNote, billingData, startDate, lob, supervisor, customerInternalSlaId, solutionNote, environmentDeployment, limitItems, descriptionNote, customerPriority, subRequesterCompany, acceptationProtocolSigned, projectPart, nextStepDate, priceIncludingVat, resolutionTime, submitterCompany, solutionDuration, environment, servicePlannedDate, build, ranking |  |




## rejected state



### State Actions

| Action                      | Target State      | Description            | Roles                  | Predicates             | Rules                  |
|:----------------------------|-------------------|------------------------|------------------------|------------------------|------------------------|
| backToRegistered | registered | Return the rejected support request to the registered state for re-evaluation | @projectAdmin, ESB_SLA, IS_SLADIRECTOR, CUSTOMER, IS_SLAMEMBER, IS_SLAHEAD |  | nextStepDate_backToRegistered |
| update | rejected | Edit support request details after rejection | @projectAdmin, ESB_SLA, IS_SLADIRECTOR, CUSTOMER, IS_SLAMEMBER, IS_SLAHEAD |  | nextStepDate_update |




### Action Functions

| Type                  | Name                  | Description            | Implemented In Class   |
|:----------------------|-----------------------|------------------------|------------------------|
| rule | nextStepDate_backToRegistered |  | com.gratex.bl.gko.SlaRequestWorkflowExtension |
| rule | nextStepDate_update |  | com.gratex.bl.gko.SlaRequestWorkflowExtension |




### Property Permissions by Action

| Action     | Access | Roles                 | Properties            | Denied |
|:-----------|:-------|:----------------------|:----------------------|:-------|
| update | write | CUSTOMER | customerSlaId, name, customerPriority, lob, investmentAction, projectTags, unfreezePlannedDate, supervisor, referentialRequest, businessPriority, descriptionNote |  |
| update | write | @projectAdmin, ESB_SLA, IS_SLADIRECTOR, IS_SLAMEMBER, IS_SLAHEAD | serviceType, dueDate, investmentAction, domainExpert, limit, parentMilestone, solver, proposalPlannedDate, timeDemand, priceExcludingVat, projectTags, customerSlaId, buildNumberForDelivery, proposalPlannedAcceptationDate, transitionLogCorrection, commentNote, businessPriority, billingDate, controllingItems, revisedName, name, parentItem, revisedDescriptionNote, billingData, startDate, lob, supervisor, customerInternalSlaId, solutionNote, environmentDeployment, limitItems, descriptionNote, customerPriority, subRequesterCompany, acceptationProtocolSigned, projectPart, nextStepDate, priceIncludingVat, resolutionTime, submitterCompany, solutionDuration, environment, servicePlannedDate, build, ranking |  |




## proposalSubmitted state



### State Actions

| Action                      | Target State      | Description            | Roles                  | Predicates             | Rules                  |
|:----------------------------|-------------------|------------------------|------------------------|------------------------|------------------------|
| rejectProposal | proposalRejected | Customer rejects the proposal; it returns for revision | @projectAdmin, ESB_SLA, IS_SLADIRECTOR, CUSTOMER, IS_SLAMEMBER, IS_SLAHEAD |  | nextStepDate_rejectProposal |
| acceptProposal | proposalAccepted | Customer accepts the proposal; the support request advances to proposal accepted | @projectAdmin, ESB_SLA, IS_SLADIRECTOR, CUSTOMER, IS_SLAMEMBER, IS_SLAHEAD |  | nextStepDate_acceptProposal |
| update | proposalSubmitted | Edit support request details while the proposal awaits customer decision | @projectAdmin, ESB_SLA, IS_SLADIRECTOR, CUSTOMER, IS_SLAMEMBER, IS_SLAHEAD |  | nextStepDate_update |




### Action Functions

| Type                  | Name                  | Description            | Implemented In Class   |
|:----------------------|-----------------------|------------------------|------------------------|
| rule | nextStepDate_rejectProposal |  | com.gratex.bl.gko.SlaRequestWorkflowExtension |
| rule | nextStepDate_acceptProposal |  | com.gratex.bl.gko.SlaRequestWorkflowExtension |
| rule | nextStepDate_update |  | com.gratex.bl.gko.SlaRequestWorkflowExtension |




### Property Permissions by Action

| Action     | Access | Roles                 | Properties            | Denied |
|:-----------|:-------|:----------------------|:----------------------|:-------|
| update | write | CUSTOMER | customerSlaId, name, customerPriority, lob, investmentAction, projectTags, unfreezePlannedDate, supervisor, referentialRequest, businessPriority, descriptionNote |  |
| update | write | @projectAdmin, ESB_SLA, IS_SLADIRECTOR, IS_SLAMEMBER, IS_SLAHEAD | serviceType, dueDate, investmentAction, domainExpert, limit, parentMilestone, solver, proposalPlannedDate, timeDemand, priceExcludingVat, projectTags, customerSlaId, buildNumberForDelivery, proposalPlannedAcceptationDate, transitionLogCorrection, commentNote, businessPriority, billingDate, controllingItems, revisedName, name, parentItem, revisedDescriptionNote, billingData, startDate, lob, supervisor, customerInternalSlaId, solutionNote, environmentDeployment, limitItems, descriptionNote, customerPriority, subRequesterCompany, acceptationProtocolSigned, projectPart, nextStepDate, priceIncludingVat, resolutionTime, submitterCompany, solutionDuration, environment, servicePlannedDate, build, ranking |  |
| update | write | @projectAdmin, ESB_SLA, IS_SLADIRECTOR, CUSTOMER, IS_SLAMEMBER, IS_SLAHEAD | acceptationNote |  |




## serviceDelivered state



### State Actions

| Action                      | Target State      | Description            | Roles                  | Predicates             | Rules                  |
|:----------------------------|-------------------|------------------------|------------------------|------------------------|------------------------|
| acceptService | serviceAccepted | Customer formally accepts the delivered solution; the support request is closed | @projectAdmin, ESB_SLA, IS_SLADIRECTOR, CUSTOMER, IS_SLAMEMBER, IS_SLAHEAD |  | nextStepDate_acceptService |
| update | serviceDelivered | Edit support request details after service delivery | @projectAdmin, ESB_SLA, IS_SLADIRECTOR, CUSTOMER, IS_SLAMEMBER, IS_SLAHEAD |  | nextStepDate_update |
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
| update | write | CUSTOMER | customerSlaId, name, customerPriority, lob, investmentAction, projectTags, unfreezePlannedDate, supervisor, referentialRequest, businessPriority, descriptionNote |  |
| update | write | @projectAdmin, ESB_SLA, IS_SLADIRECTOR, IS_SLAMEMBER, IS_SLAHEAD | serviceType, dueDate, investmentAction, domainExpert, limit, parentMilestone, solver, proposalPlannedDate, timeDemand, priceExcludingVat, projectTags, customerSlaId, buildNumberForDelivery, proposalPlannedAcceptationDate, transitionLogCorrection, commentNote, businessPriority, billingDate, controllingItems, revisedName, name, parentItem, revisedDescriptionNote, billingData, startDate, lob, supervisor, customerInternalSlaId, solutionNote, environmentDeployment, limitItems, descriptionNote, customerPriority, subRequesterCompany, acceptationProtocolSigned, projectPart, nextStepDate, priceIncludingVat, resolutionTime, submitterCompany, solutionDuration, environment, servicePlannedDate, build, ranking |  |
| update | write | @projectAdmin, ESB_SLA, IS_SLADIRECTOR, CUSTOMER, IS_SLAMEMBER, IS_SLAHEAD | serviceAcceptationNote |  |




## supplementation state



### State Actions

| Action                      | Target State      | Description            | Roles                  | Predicates             | Rules                  |
|:----------------------------|-------------------|------------------------|------------------------|------------------------|------------------------|
| provideSupplementation | proposalInProgress | Customer has provided the requested additional information; resume proposal preparation | @projectAdmin, ESB_SLA, IS_SLADIRECTOR, CUSTOMER, IS_SLAMEMBER, IS_SLAHEAD |  | nextStepDate_provideSupplementation |
| update | supplementation | Edit support request details while supplementation is awaited | @projectAdmin, ESB_SLA, IS_SLADIRECTOR, CUSTOMER, IS_SLAMEMBER, IS_SLAHEAD |  | nextStepDate_update |




### Action Functions

| Type                  | Name                  | Description            | Implemented In Class   |
|:----------------------|-----------------------|------------------------|------------------------|
| rule | nextStepDate_provideSupplementation |  | com.gratex.bl.gko.SlaRequestWorkflowExtension |
| rule | nextStepDate_update |  | com.gratex.bl.gko.SlaRequestWorkflowExtension |




### Property Permissions by Action

| Action     | Access | Roles                 | Properties            | Denied |
|:-----------|:-------|:----------------------|:----------------------|:-------|
| update | write | CUSTOMER | customerSlaId, name, customerPriority, lob, investmentAction, projectTags, unfreezePlannedDate, supervisor, referentialRequest, businessPriority, descriptionNote |  |
| update | write | @projectAdmin, ESB_SLA, IS_SLADIRECTOR, IS_SLAMEMBER, IS_SLAHEAD | serviceType, dueDate, investmentAction, domainExpert, limit, parentMilestone, solver, proposalPlannedDate, timeDemand, priceExcludingVat, projectTags, customerSlaId, buildNumberForDelivery, proposalPlannedAcceptationDate, transitionLogCorrection, commentNote, businessPriority, billingDate, controllingItems, revisedName, name, parentItem, revisedDescriptionNote, billingData, startDate, lob, supervisor, customerInternalSlaId, solutionNote, environmentDeployment, limitItems, descriptionNote, customerPriority, subRequesterCompany, acceptationProtocolSigned, projectPart, nextStepDate, priceIncludingVat, resolutionTime, submitterCompany, solutionDuration, environment, servicePlannedDate, build, ranking |  |




## proposalFinished state



### State Actions

| Action                      | Target State      | Description            | Roles                  | Predicates             | Rules                  |
|:----------------------------|-------------------|------------------------|------------------------|------------------------|------------------------|
| backToProposalInProgress | proposalInProgress | Return the finished proposal to in-progress for further revision | @projectAdmin, ESB_SLA, IS_SLADIRECTOR, IS_SLAMEMBER, IS_SLAHEAD |  | nextStepDate_backToProposalInProgress |
| update | proposalFinished | Edit support request details after the proposal is finished | @projectAdmin, ESB_SLA, IS_SLADIRECTOR, IS_SLAMEMBER, IS_SLAHEAD |  | nextStepDate_update |
| submitProposal | proposalSubmitted | Submit the finished proposal to the customer for acceptance or rejection | @projectAdmin, ESB_SLA, IS_SLADIRECTOR, IS_SLAMEMBER, IS_SLAHEAD |  | nextStepDate_submitProposal |
| deliverService | serviceDelivered | Deliver the service directly from the proposal finished state | @projectAdmin, ESB_SLA, IS_SLADIRECTOR, IS_SLAMEMBER, IS_SLAHEAD |  | nextStepDate_deliverService |




### Action Functions

| Type                  | Name                  | Description            | Implemented In Class   |
|:----------------------|-----------------------|------------------------|------------------------|
| rule | nextStepDate_backToProposalInProgress |  | com.gratex.bl.gko.SlaRequestWorkflowExtension |
| rule | nextStepDate_update |  | com.gratex.bl.gko.SlaRequestWorkflowExtension |
| rule | nextStepDate_submitProposal |  | com.gratex.bl.gko.SlaRequestWorkflowExtension |
| rule | nextStepDate_deliverService |  | com.gratex.bl.gko.SlaRequestWorkflowExtension |




### Property Permissions by Action

| Action     | Access | Roles                 | Properties            | Denied |
|:-----------|:-------|:----------------------|:----------------------|:-------|
| update | write | @projectAdmin, ESB_SLA, IS_SLADIRECTOR, IS_SLAMEMBER, IS_SLAHEAD | serviceType, dueDate, investmentAction, domainExpert, limit, parentMilestone, solver, proposalPlannedDate, timeDemand, priceExcludingVat, projectTags, customerSlaId, buildNumberForDelivery, proposalPlannedAcceptationDate, transitionLogCorrection, commentNote, businessPriority, billingDate, controllingItems, revisedName, name, parentItem, revisedDescriptionNote, billingData, startDate, lob, supervisor, customerInternalSlaId, solutionNote, environmentDeployment, limitItems, descriptionNote, customerPriority, subRequesterCompany, acceptationProtocolSigned, projectPart, nextStepDate, priceIncludingVat, resolutionTime, submitterCompany, solutionDuration, environment, servicePlannedDate, build, ranking |  |




## registered state



### State Actions

| Action                      | Target State      | Description            | Roles                  | Predicates             | Rules                  |
|:----------------------------|-------------------|------------------------|------------------------|------------------------|------------------------|
| proposalToProgress | proposalInProgress | Start the proposal phase for the support request | @projectAdmin, ESB_SLA, IS_SLADIRECTOR, IS_SLAMEMBER, IS_SLAHEAD |  | nextStepDate_proposalToProgress, Create SDP Task |
| reject | rejected | Reject the support request as out of scope or not actionable | @projectAdmin, ESB_SLA, IS_SLADIRECTOR, IS_SLAMEMBER, IS_SLAHEAD |  | nextStepDate_reject |
| update | registered | Edit registered support request details | @projectAdmin, ESB_SLA, IS_SLADIRECTOR, IS_SLAMEMBER, IS_SLAHEAD |  | nextStepDate_update |
| solutionToProgress | solutionInProgress | Begin implementation directly, creating an implementation task for tracking | @projectAdmin, ESB_SLA, IS_SLADIRECTOR, IS_SLAMEMBER, IS_SLAHEAD |  | nextStepDate_solutionToProgress, Create Implementation Task |




### Action Functions

| Type                  | Name                  | Description            | Implemented In Class   |
|:----------------------|-----------------------|------------------------|------------------------|
| rule | nextStepDate_proposalToProgress |  | com.gratex.bl.gko.SlaRequestWorkflowExtension |
| rule | Create SDP Task | Creates an sdp task (type: sdp) linked to this CHR item to track the effort sdp work | com.gratex.bl.gko.SlaSupportWorkflow |
| rule | nextStepDate_reject |  | com.gratex.bl.gko.SlaRequestWorkflowExtension |
| rule | nextStepDate_update |  | com.gratex.bl.gko.SlaRequestWorkflowExtension |
| rule | nextStepDate_solutionToProgress |  | com.gratex.bl.gko.SlaRequestWorkflowExtension |
| rule | Create Implementation Task | Creates an implementation task (type: impl) linked to this support request to track the resolution work | com.gratex.bl.gko.SlaSupportWorkflow |




### Property Permissions by Action

| Action     | Access | Roles                 | Properties            | Denied |
|:-----------|:-------|:----------------------|:----------------------|:-------|
| update | write | @projectAdmin, ESB_SLA, IS_SLADIRECTOR, IS_SLAMEMBER, IS_SLAHEAD | serviceType, dueDate, investmentAction, domainExpert, limit, parentMilestone, solver, proposalPlannedDate, timeDemand, priceExcludingVat, projectTags, customerSlaId, buildNumberForDelivery, proposalPlannedAcceptationDate, transitionLogCorrection, commentNote, businessPriority, billingDate, controllingItems, revisedName, name, parentItem, revisedDescriptionNote, billingData, startDate, lob, supervisor, customerInternalSlaId, solutionNote, environmentDeployment, limitItems, descriptionNote, customerPriority, subRequesterCompany, acceptationProtocolSigned, projectPart, nextStepDate, priceIncludingVat, resolutionTime, submitterCompany, solutionDuration, environment, servicePlannedDate, build, ranking |  |




## frozen state



### State Actions

| Action                      | Target State      | Description            | Roles                  | Predicates             | Rules                  |
|:----------------------------|-------------------|------------------------|------------------------|------------------------|------------------------|
| requestUnfreeze | unfreezeRequested | Request that the frozen support request be unfrozen | @projectAdmin, ESB_SLA, IS_SLADIRECTOR, IS_SLAMEMBER, IS_SLAHEAD |  | Reopen Canceled Tasks, nextStepDate_requestUnfreeze |
| update | frozen | Edit support request details while it is frozen | @projectAdmin, ESB_SLA, IS_SLADIRECTOR, IS_SLAMEMBER, IS_SLAHEAD |  | nextStepDate_update |




### Action Functions

| Type                  | Name                  | Description            | Implemented In Class   |
|:----------------------|-----------------------|------------------------|------------------------|
| rule | Reopen Canceled Tasks | Reopen all canceled tasks related to sla request. | com.gratex.bl.gko.SlaSupportWorkflow |
| rule | nextStepDate_requestUnfreeze |  | com.gratex.bl.gko.SlaRequestWorkflowExtension |
| rule | nextStepDate_update |  | com.gratex.bl.gko.SlaRequestWorkflowExtension |




### Property Permissions by Action

| Action     | Access | Roles                 | Properties            | Denied |
|:-----------|:-------|:----------------------|:----------------------|:-------|
| update | write | @projectAdmin, ESB_SLA, IS_SLADIRECTOR, IS_SLAMEMBER, IS_SLAHEAD | serviceType, dueDate, investmentAction, domainExpert, limit, parentMilestone, solver, proposalPlannedDate, timeDemand, priceExcludingVat, projectTags, customerSlaId, buildNumberForDelivery, proposalPlannedAcceptationDate, transitionLogCorrection, commentNote, businessPriority, billingDate, controllingItems, revisedName, name, parentItem, revisedDescriptionNote, billingData, startDate, lob, supervisor, customerInternalSlaId, solutionNote, environmentDeployment, limitItems, descriptionNote, customerPriority, subRequesterCompany, acceptationProtocolSigned, projectPart, nextStepDate, priceIncludingVat, resolutionTime, submitterCompany, solutionDuration, environment, servicePlannedDate, build, ranking |  |




## solved state



### State Actions

| Action                      | Target State      | Description            | Roles                  | Predicates             | Rules                  |
|:----------------------------|-------------------|------------------------|------------------------|------------------------|------------------------|
| toTesting | inTesting | Hand the solution off to the tester for formal verification | @projectAdmin, ESB_SLA, IS_SLADIRECTOR, IS_SLAMEMBER, IS_SLAHEAD |  | nextStepDate_toTesting |
| backToSolutionInProgress | solutionInProgress | Return to active implementation if additional changes are needed | @projectAdmin, ESB_SLA, IS_SLADIRECTOR, IS_SLAMEMBER, IS_SLAHEAD |  | nextStepDate_backToSolutionInProgress, Reopen Implementation Task |
| update | solved | Edit support request details in the solved state | @projectAdmin, ESB_SLA, IS_SLADIRECTOR, IS_SLAMEMBER, IS_SLAHEAD |  | nextStepDate_update |
| deliverService | serviceDelivered | Deliver the solution directly to the customer without a separate testing phase | @projectAdmin, ESB_SLA, IS_SLADIRECTOR, IS_SLAMEMBER, IS_SLAHEAD |  | nextStepDate_deliverService |




### Action Functions

| Type                  | Name                  | Description            | Implemented In Class   |
|:----------------------|-----------------------|------------------------|------------------------|
| rule | nextStepDate_toTesting |  | com.gratex.bl.gko.SlaRequestWorkflowExtension |
| rule | nextStepDate_backToSolutionInProgress |  | com.gratex.bl.gko.SlaRequestWorkflowExtension |
| rule | Reopen Implementation Task | Reopens an implementation task (type: impl) linked to this CHR item to track the effort implementation work | com.gratex.bl.gko.SlaSupportWorkflow |
| rule | nextStepDate_update |  | com.gratex.bl.gko.SlaRequestWorkflowExtension |
| rule | nextStepDate_deliverService |  | com.gratex.bl.gko.SlaRequestWorkflowExtension |




### Property Permissions by Action

| Action     | Access | Roles                 | Properties            | Denied |
|:-----------|:-------|:----------------------|:----------------------|:-------|
| update | write | @projectAdmin, ESB_SLA, IS_SLADIRECTOR, IS_SLAMEMBER, IS_SLAHEAD | serviceType, dueDate, investmentAction, domainExpert, limit, parentMilestone, solver, proposalPlannedDate, timeDemand, priceExcludingVat, projectTags, customerSlaId, buildNumberForDelivery, proposalPlannedAcceptationDate, transitionLogCorrection, commentNote, businessPriority, billingDate, controllingItems, revisedName, name, parentItem, revisedDescriptionNote, billingData, startDate, lob, supervisor, customerInternalSlaId, solutionNote, environmentDeployment, limitItems, descriptionNote, customerPriority, subRequesterCompany, acceptationProtocolSigned, projectPart, nextStepDate, priceIncludingVat, resolutionTime, submitterCompany, solutionDuration, environment, servicePlannedDate, build, ranking |  |




## inTesting state



### State Actions

| Action                      | Target State      | Description            | Roles                  | Predicates             | Rules                  |
|:----------------------------|-------------------|------------------------|------------------------|------------------------|------------------------|
| doNotAcceptTest | testingNotAccepted | Testing failed; the implementation must be revised | @projectAdmin, ESB_SLA, IS_SLADIRECTOR, CUSTOMER, IS_SLAMEMBER, IS_SLAHEAD |  | nextStepDate_doNotAcceptTest |
| acceptTest | testingAccepted | Testing passed; advance to testing accepted, ready for service delivery | @projectAdmin, ESB_SLA, IS_SLADIRECTOR, CUSTOMER, IS_SLAMEMBER, IS_SLAHEAD |  | nextStepDate_acceptTest |
| update | inTesting | Edit support request details while under testing | @projectAdmin, ESB_SLA, IS_SLADIRECTOR, CUSTOMER, IS_SLAMEMBER, IS_SLAHEAD |  | nextStepDate_update |




### Action Functions

| Type                  | Name                  | Description            | Implemented In Class   |
|:----------------------|-----------------------|------------------------|------------------------|
| rule | nextStepDate_doNotAcceptTest |  | com.gratex.bl.gko.SlaRequestWorkflowExtension |
| rule | nextStepDate_acceptTest |  | com.gratex.bl.gko.SlaRequestWorkflowExtension |
| rule | nextStepDate_update |  | com.gratex.bl.gko.SlaRequestWorkflowExtension |




### Property Permissions by Action

| Action     | Access | Roles                 | Properties            | Denied |
|:-----------|:-------|:----------------------|:----------------------|:-------|
| update | write | CUSTOMER | customerSlaId, name, customerPriority, lob, investmentAction, projectTags, unfreezePlannedDate, supervisor, referentialRequest, businessPriority, descriptionNote |  |
| update | write | @projectAdmin, ESB_SLA, IS_SLADIRECTOR, IS_SLAMEMBER, IS_SLAHEAD | serviceType, dueDate, investmentAction, domainExpert, limit, parentMilestone, solver, proposalPlannedDate, timeDemand, priceExcludingVat, projectTags, customerSlaId, buildNumberForDelivery, proposalPlannedAcceptationDate, transitionLogCorrection, commentNote, businessPriority, billingDate, controllingItems, revisedName, name, parentItem, revisedDescriptionNote, billingData, startDate, lob, supervisor, customerInternalSlaId, solutionNote, environmentDeployment, limitItems, descriptionNote, customerPriority, subRequesterCompany, acceptationProtocolSigned, projectPart, nextStepDate, priceIncludingVat, resolutionTime, submitterCompany, solutionDuration, environment, servicePlannedDate, build, ranking |  |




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
| rule | Cancel Opened Tasks | Cancel all opened tasks related to sla request. | com.gratex.bl.gko.SlaSupportWorkflow |
| rule | nextStepDate_rejectFreeze |  | com.gratex.bl.gko.SlaRequestWorkflowExtension |
| rule | Restore Freeze Entry State | Restores the workflow state to the saved pre-freeze entry state and clears the stored state | com.gratex.bl.gko.SlaSupportWorkflow |




### Property Permissions by Action

| Action     | Access | Roles                 | Properties            | Denied |
|:-----------|:-------|:----------------------|:----------------------|:-------|
| update | write | @projectAdmin, ESB_SLA, IS_SLADIRECTOR, IS_SLAMEMBER, IS_SLAHEAD | serviceType, dueDate, investmentAction, domainExpert, limit, parentMilestone, solver, proposalPlannedDate, timeDemand, priceExcludingVat, projectTags, customerSlaId, buildNumberForDelivery, proposalPlannedAcceptationDate, transitionLogCorrection, commentNote, businessPriority, billingDate, controllingItems, revisedName, name, parentItem, revisedDescriptionNote, billingData, startDate, lob, supervisor, customerInternalSlaId, solutionNote, environmentDeployment, limitItems, descriptionNote, customerPriority, subRequesterCompany, acceptationProtocolSigned, projectPart, nextStepDate, priceIncludingVat, resolutionTime, submitterCompany, solutionDuration, environment, servicePlannedDate, build, ranking |  |
| update | write | @projectAdmin, ESB_SLA, IS_SLADIRECTOR, CUSTOMER, IS_SLAMEMBER, IS_SLAHEAD | freezeAcceptationNote |  |




## proposalInProgress state



### State Actions

| Action                      | Target State      | Description            | Roles                  | Predicates             | Rules                  |
|:----------------------------|-------------------|------------------------|------------------------|------------------------|------------------------|
| finishProposal | proposalFinished | Mark the proposal draft as finished, ready for final review and submission | @projectAdmin, ESB_SLA, IS_SLADIRECTOR, IS_SLAMEMBER, IS_SLAHEAD |  | nextStepDate_finishProposal |
| update | proposalInProgress | Edit support request details while the proposal is being prepared | @projectAdmin, ESB_SLA, IS_SLADIRECTOR, IS_SLAMEMBER, IS_SLAHEAD |  | nextStepDate_update |
| requestSupplementation | supplementation | Request additional information from the customer needed to complete the proposal | @projectAdmin, ESB_SLA, IS_SLADIRECTOR, IS_SLAMEMBER, IS_SLAHEAD |  | nextStepDate_requestSupplementation |




### Action Functions

| Type                  | Name                  | Description            | Implemented In Class   |
|:----------------------|-----------------------|------------------------|------------------------|
| rule | nextStepDate_finishProposal |  | com.gratex.bl.gko.SlaRequestWorkflowExtension |
| rule | nextStepDate_update |  | com.gratex.bl.gko.SlaRequestWorkflowExtension |
| rule | nextStepDate_requestSupplementation |  | com.gratex.bl.gko.SlaRequestWorkflowExtension |




### Property Permissions by Action

| Action     | Access | Roles                 | Properties            | Denied |
|:-----------|:-------|:----------------------|:----------------------|:-------|
| update | write | @projectAdmin, ESB_SLA, IS_SLADIRECTOR, IS_SLAMEMBER, IS_SLAHEAD | serviceType, dueDate, investmentAction, domainExpert, limit, parentMilestone, solver, proposalPlannedDate, timeDemand, priceExcludingVat, projectTags, customerSlaId, buildNumberForDelivery, proposalPlannedAcceptationDate, transitionLogCorrection, commentNote, businessPriority, billingDate, controllingItems, revisedName, name, parentItem, revisedDescriptionNote, billingData, startDate, lob, supervisor, customerInternalSlaId, solutionNote, environmentDeployment, limitItems, descriptionNote, customerPriority, subRequesterCompany, acceptationProtocolSigned, projectPart, nextStepDate, priceIncludingVat, resolutionTime, submitterCompany, solutionDuration, environment, servicePlannedDate, build, ranking |  |




## testingNotAccepted state



### State Actions

| Action                      | Target State      | Description            | Roles                  | Predicates             | Rules                  |
|:----------------------------|-------------------|------------------------|------------------------|------------------------|------------------------|
| update | testingNotAccepted | Edit support request details after testing rejection | @projectAdmin, ESB_SLA, IS_SLADIRECTOR, IS_SLAMEMBER, IS_SLAHEAD |  | nextStepDate_update |
| solutionToProgress | solutionInProgress | Return to active implementation to address testing failures | @projectAdmin, ESB_SLA, IS_SLADIRECTOR, IS_SLAMEMBER, IS_SLAHEAD |  | nextStepDate_solutionToProgress, Reopen Implementation Task |
| backToTesting | inTesting | Return to the testing state without restarting implementation | @projectAdmin, ESB_SLA, IS_SLADIRECTOR, IS_SLAMEMBER, IS_SLAHEAD |  | nextStepDate_backToTesting |




### Action Functions

| Type                  | Name                  | Description            | Implemented In Class   |
|:----------------------|-----------------------|------------------------|------------------------|
| rule | nextStepDate_update |  | com.gratex.bl.gko.SlaRequestWorkflowExtension |
| rule | nextStepDate_solutionToProgress |  | com.gratex.bl.gko.SlaRequestWorkflowExtension |
| rule | Reopen Implementation Task | Reopens an implementation task (type: impl) linked to this CHR item to track the effort implementation work | com.gratex.bl.gko.SlaSupportWorkflow |
| rule | nextStepDate_backToTesting |  | com.gratex.bl.gko.SlaRequestWorkflowExtension |




### Property Permissions by Action

| Action     | Access | Roles                 | Properties            | Denied |
|:-----------|:-------|:----------------------|:----------------------|:-------|
| update | write | @projectAdmin, ESB_SLA, IS_SLADIRECTOR, IS_SLAMEMBER, IS_SLAHEAD | serviceType, dueDate, investmentAction, domainExpert, limit, parentMilestone, solver, proposalPlannedDate, timeDemand, priceExcludingVat, projectTags, customerSlaId, buildNumberForDelivery, proposalPlannedAcceptationDate, transitionLogCorrection, commentNote, businessPriority, billingDate, controllingItems, revisedName, name, parentItem, revisedDescriptionNote, billingData, startDate, lob, supervisor, customerInternalSlaId, solutionNote, environmentDeployment, limitItems, descriptionNote, customerPriority, subRequesterCompany, acceptationProtocolSigned, projectPart, nextStepDate, priceIncludingVat, resolutionTime, submitterCompany, solutionDuration, environment, servicePlannedDate, build, ranking |  |




## canceled state



### State Actions

| Action                      | Target State      | Description            | Roles                  | Predicates             | Rules                  |
|:----------------------------|-------------------|------------------------|------------------------|------------------------|------------------------|
| reopen | canceled | Reopen the canceled support request, restoring the workflow state to where the cancellation was requested | @projectAdmin, ESB_SLA, IS_SLADIRECTOR, IS_SLAMEMBER, IS_SLAHEAD |  | Restore Cancel Entry State, nextStepDate_reopen |




### Action Functions

| Type                  | Name                  | Description            | Implemented In Class   |
|:----------------------|-----------------------|------------------------|------------------------|
| rule | Restore Cancel Entry State | Restores the workflow state to the saved pre-cancel entry state and clears the stored state | com.gratex.bl.gko.SlaSupportWorkflow |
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
| rule | Restore Freeze Entry State | Restores the workflow state to the saved pre-freeze entry state and clears the stored state | com.gratex.bl.gko.SlaSupportWorkflow |
| rule | nextStepDate_acceptUnfreeze |  | com.gratex.bl.gko.SlaRequestWorkflowExtension |
| rule | nextStepDate_rejectUnfreeze |  | com.gratex.bl.gko.SlaRequestWorkflowExtension |
| rule | nextStepDate_update |  | com.gratex.bl.gko.SlaRequestWorkflowExtension |




### Property Permissions by Action

| Action     | Access | Roles                 | Properties            | Denied |
|:-----------|:-------|:----------------------|:----------------------|:-------|
| update | write | @projectAdmin, ESB_SLA, IS_SLADIRECTOR, IS_SLAMEMBER, IS_SLAHEAD | serviceType, dueDate, investmentAction, domainExpert, limit, parentMilestone, solver, proposalPlannedDate, timeDemand, priceExcludingVat, projectTags, customerSlaId, buildNumberForDelivery, proposalPlannedAcceptationDate, transitionLogCorrection, commentNote, businessPriority, billingDate, controllingItems, revisedName, name, parentItem, revisedDescriptionNote, billingData, startDate, lob, supervisor, customerInternalSlaId, solutionNote, environmentDeployment, limitItems, descriptionNote, customerPriority, subRequesterCompany, acceptationProtocolSigned, projectPart, nextStepDate, priceIncludingVat, resolutionTime, submitterCompany, solutionDuration, environment, servicePlannedDate, build, ranking |  |
| update | write | @projectAdmin, ESB_SLA, IS_SLADIRECTOR, CUSTOMER, IS_SLAMEMBER, IS_SLAHEAD | unfreezeAcceptationNote |  |




## serviceNotAccepted state



### State Actions

| Action                      | Target State      | Description            | Roles                  | Predicates             | Rules                  |
|:----------------------------|-------------------|------------------------|------------------------|------------------------|------------------------|
| backToServiceDelivered | serviceDelivered | Return to the service delivered state without restarting implementation | @projectAdmin, ESB_SLA, IS_SLADIRECTOR, IS_SLAMEMBER, IS_SLAHEAD |  | nextStepDate_backToServiceDelivered |
| update | serviceNotAccepted | Edit support request details after service rejection | @projectAdmin, ESB_SLA, IS_SLADIRECTOR, IS_SLAMEMBER, IS_SLAHEAD |  | nextStepDate_update |
| solutionToProgress | solutionInProgress | Return to active implementation to address the customer's rejection | @projectAdmin, ESB_SLA, IS_SLADIRECTOR, IS_SLAMEMBER, IS_SLAHEAD |  | nextStepDate_solutionToProgress, Reopen Implementation Task |




### Action Functions

| Type                  | Name                  | Description            | Implemented In Class   |
|:----------------------|-----------------------|------------------------|------------------------|
| rule | nextStepDate_backToServiceDelivered |  | com.gratex.bl.gko.SlaRequestWorkflowExtension |
| rule | nextStepDate_update |  | com.gratex.bl.gko.SlaRequestWorkflowExtension |
| rule | nextStepDate_solutionToProgress |  | com.gratex.bl.gko.SlaRequestWorkflowExtension |
| rule | Reopen Implementation Task | Reopens an implementation task (type: impl) linked to this CHR item to track the effort implementation work | com.gratex.bl.gko.SlaSupportWorkflow |




### Property Permissions by Action

| Action     | Access | Roles                 | Properties            | Denied |
|:-----------|:-------|:----------------------|:----------------------|:-------|
| update | write | @projectAdmin, ESB_SLA, IS_SLADIRECTOR, IS_SLAMEMBER, IS_SLAHEAD | serviceType, dueDate, investmentAction, domainExpert, limit, parentMilestone, solver, proposalPlannedDate, timeDemand, priceExcludingVat, projectTags, customerSlaId, buildNumberForDelivery, proposalPlannedAcceptationDate, transitionLogCorrection, commentNote, businessPriority, billingDate, controllingItems, revisedName, name, parentItem, revisedDescriptionNote, billingData, startDate, lob, supervisor, customerInternalSlaId, solutionNote, environmentDeployment, limitItems, descriptionNote, customerPriority, subRequesterCompany, acceptationProtocolSigned, projectPart, nextStepDate, priceIncludingVat, resolutionTime, submitterCompany, solutionDuration, environment, servicePlannedDate, build, ranking |  |




## serviceAccepted state



### State Actions

| Action                      | Target State      | Description            | Roles                  | Predicates             | Rules                  |
|:----------------------------|-------------------|------------------------|------------------------|------------------------|------------------------|
| reopen | serviceNotAccepted | Reopen the accepted support request if issues are discovered after acceptance | @projectAdmin, ESB_SLA, IS_SLADIRECTOR, IS_SLAMEMBER, IS_SLAHEAD |  | nextStepDate_reopen |
| update | serviceAccepted | Allow minor corrections to the accepted support request record | @projectAdmin, ESB_SLA, IS_SLADIRECTOR, IS_SLAMEMBER, IS_SLAHEAD |  | nextStepDate_update |




### Action Functions

| Type                  | Name                  | Description            | Implemented In Class   |
|:----------------------|-----------------------|------------------------|------------------------|
| rule | nextStepDate_reopen |  | com.gratex.bl.gko.SlaRequestWorkflowExtension |
| rule | nextStepDate_update |  | com.gratex.bl.gko.SlaRequestWorkflowExtension |




### Property Permissions by Action

| Action     | Access | Roles                 | Properties            | Denied |
|:-----------|:-------|:----------------------|:----------------------|:-------|
| update | write | @projectAdmin, ESB_SLA, IS_SLADIRECTOR, IS_SLAMEMBER, IS_SLAHEAD | serviceType, dueDate, investmentAction, domainExpert, limit, parentMilestone, solver, proposalPlannedDate, timeDemand, priceExcludingVat, projectTags, customerSlaId, buildNumberForDelivery, proposalPlannedAcceptationDate, transitionLogCorrection, commentNote, businessPriority, billingDate, controllingItems, revisedName, name, parentItem, revisedDescriptionNote, billingData, startDate, lob, supervisor, customerInternalSlaId, solutionNote, environmentDeployment, limitItems, descriptionNote, customerPriority, subRequesterCompany, acceptationProtocolSigned, projectPart, nextStepDate, priceIncludingVat, resolutionTime, submitterCompany, solutionDuration, environment, servicePlannedDate, build, ranking |  |




## solutionInProgress state



### State Actions

| Action                      | Target State      | Description            | Roles                  | Predicates             | Rules                  |
|:----------------------------|-------------------|------------------------|------------------------|------------------------|------------------------|
| requestCooperation | cooperation | Request input or data from the customer needed to complete the implementation | @projectAdmin, ESB_SLA, IS_SLADIRECTOR, IS_SLAMEMBER, IS_SLAHEAD |  | nextStepDate_requestCooperation |
| update | solutionInProgress | Edit support request details while implementation is in progress | @projectAdmin, ESB_SLA, IS_SLADIRECTOR, IS_SLAMEMBER, IS_SLAHEAD |  | nextStepDate_update |
| toSolved | solved | Mark the implementation as complete and advance to the solved state | @projectAdmin, ESB_SLA, IS_SLADIRECTOR, IS_SLAMEMBER, IS_SLAHEAD |  | nextStepDate_toSolved |




### Action Functions

| Type                  | Name                  | Description            | Implemented In Class   |
|:----------------------|-----------------------|------------------------|------------------------|
| rule | nextStepDate_requestCooperation |  | com.gratex.bl.gko.SlaRequestWorkflowExtension |
| rule | nextStepDate_update |  | com.gratex.bl.gko.SlaRequestWorkflowExtension |
| rule | nextStepDate_toSolved |  | com.gratex.bl.gko.SlaRequestWorkflowExtension |




### Property Permissions by Action

| Action     | Access | Roles                 | Properties            | Denied |
|:-----------|:-------|:----------------------|:----------------------|:-------|
| update | write | @projectAdmin, ESB_SLA, IS_SLADIRECTOR, IS_SLAMEMBER, IS_SLAHEAD | serviceType, dueDate, investmentAction, domainExpert, limit, parentMilestone, solver, proposalPlannedDate, timeDemand, priceExcludingVat, projectTags, customerSlaId, buildNumberForDelivery, proposalPlannedAcceptationDate, transitionLogCorrection, commentNote, businessPriority, billingDate, controllingItems, revisedName, name, parentItem, revisedDescriptionNote, billingData, startDate, lob, supervisor, customerInternalSlaId, solutionNote, environmentDeployment, limitItems, descriptionNote, customerPriority, subRequesterCompany, acceptationProtocolSigned, projectPart, nextStepDate, priceIncludingVat, resolutionTime, submitterCompany, solutionDuration, environment, servicePlannedDate, build, ranking |  |




## proposalAccepted state



### State Actions

| Action                      | Target State      | Description            | Roles                  | Predicates             | Rules                  |
|:----------------------------|-------------------|------------------------|------------------------|------------------------|------------------------|
| update | proposalAccepted | Edit support request details after proposal acceptance | @projectAdmin, ESB_SLA, IS_SLADIRECTOR, IS_SLAMEMBER, IS_SLAHEAD |  | nextStepDate_update |
| solutionToProgress | solutionInProgress | Begin implementation work on the accepted support request | @projectAdmin, ESB_SLA, IS_SLADIRECTOR, IS_SLAMEMBER, IS_SLAHEAD |  | nextStepDate_solutionToProgress |




### Action Functions

| Type                  | Name                  | Description            | Implemented In Class   |
|:----------------------|-----------------------|------------------------|------------------------|
| rule | nextStepDate_update |  | com.gratex.bl.gko.SlaRequestWorkflowExtension |
| rule | nextStepDate_solutionToProgress |  | com.gratex.bl.gko.SlaRequestWorkflowExtension |




### Property Permissions by Action

| Action     | Access | Roles                 | Properties            | Denied |
|:-----------|:-------|:----------------------|:----------------------|:-------|
| update | write | @projectAdmin, ESB_SLA, IS_SLADIRECTOR, IS_SLAMEMBER, IS_SLAHEAD | serviceType, dueDate, investmentAction, domainExpert, limit, parentMilestone, solver, proposalPlannedDate, timeDemand, priceExcludingVat, projectTags, customerSlaId, buildNumberForDelivery, proposalPlannedAcceptationDate, transitionLogCorrection, commentNote, businessPriority, billingDate, controllingItems, revisedName, name, parentItem, revisedDescriptionNote, billingData, startDate, lob, supervisor, customerInternalSlaId, solutionNote, environmentDeployment, limitItems, descriptionNote, customerPriority, subRequesterCompany, acceptationProtocolSigned, projectPart, nextStepDate, priceIncludingVat, resolutionTime, submitterCompany, solutionDuration, environment, servicePlannedDate, build, ranking |  |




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
| rule | Restore Cancel Entry State | Restores the workflow state to the saved pre-cancel entry state and clears the stored state | com.gratex.bl.gko.SlaSupportWorkflow |
| rule | nextStepDate_rejectCancel |  | com.gratex.bl.gko.SlaRequestWorkflowExtension |
| rule | nextStepDate_acceptCancel |  | com.gratex.bl.gko.SlaRequestWorkflowExtension |
| rule | Cancel Opened Tasks | Cancel all opened tasks related to sla request. | com.gratex.bl.gko.SlaSupportWorkflow |




### Property Permissions by Action

| Action     | Access | Roles                 | Properties            | Denied |
|:-----------|:-------|:----------------------|:----------------------|:-------|
| update | write | @projectAdmin, ESB_SLA, IS_SLADIRECTOR, IS_SLAMEMBER, IS_SLAHEAD | serviceType, dueDate, investmentAction, domainExpert, limit, parentMilestone, solver, proposalPlannedDate, timeDemand, priceExcludingVat, projectTags, customerSlaId, buildNumberForDelivery, proposalPlannedAcceptationDate, transitionLogCorrection, commentNote, businessPriority, billingDate, controllingItems, revisedName, name, parentItem, revisedDescriptionNote, billingData, startDate, lob, supervisor, customerInternalSlaId, solutionNote, environmentDeployment, limitItems, descriptionNote, customerPriority, subRequesterCompany, acceptationProtocolSigned, projectPart, nextStepDate, priceIncludingVat, resolutionTime, submitterCompany, solutionDuration, environment, servicePlannedDate, build, ranking |  |
| update | write | @projectAdmin, ESB_SLA, IS_SLADIRECTOR, CUSTOMER, IS_SLAMEMBER, IS_SLAHEAD | cancelAcceptationNote |  |




## proposalRejected state



### State Actions

| Action                      | Target State      | Description            | Roles                  | Predicates             | Rules                  |
|:----------------------------|-------------------|------------------------|------------------------|------------------------|------------------------|
| update | proposalRejected | Edit support request details after proposal rejection | @projectAdmin, ESB_SLA, IS_SLADIRECTOR, IS_SLAMEMBER, IS_SLAHEAD |  | nextStepDate_update |
| submitProposal | proposalSubmitted | Resubmit the revised proposal to the customer | @projectAdmin, ESB_SLA, IS_SLADIRECTOR, IS_SLAMEMBER, IS_SLAHEAD |  | nextStepDate_submitProposal |
| backToProposalnProgress | proposalInProgress | Return the rejected proposal to in-progress for revision | @projectAdmin, ESB_SLA, IS_SLADIRECTOR, IS_SLAMEMBER, IS_SLAHEAD |  | nextStepDate_backToProposalnProgress |




### Action Functions

| Type                  | Name                  | Description            | Implemented In Class   |
|:----------------------|-----------------------|------------------------|------------------------|
| rule | nextStepDate_update |  | com.gratex.bl.gko.SlaRequestWorkflowExtension |
| rule | nextStepDate_submitProposal |  | com.gratex.bl.gko.SlaRequestWorkflowExtension |
| rule | nextStepDate_backToProposalnProgress |  | com.gratex.bl.gko.SlaRequestWorkflowExtension |




### Property Permissions by Action

| Action     | Access | Roles                 | Properties            | Denied |
|:-----------|:-------|:----------------------|:----------------------|:-------|
| update | write | @projectAdmin, ESB_SLA, IS_SLADIRECTOR, IS_SLAMEMBER, IS_SLAHEAD | serviceType, dueDate, investmentAction, domainExpert, limit, parentMilestone, solver, proposalPlannedDate, timeDemand, priceExcludingVat, projectTags, customerSlaId, buildNumberForDelivery, proposalPlannedAcceptationDate, transitionLogCorrection, commentNote, businessPriority, billingDate, controllingItems, revisedName, name, parentItem, revisedDescriptionNote, billingData, startDate, lob, supervisor, customerInternalSlaId, solutionNote, environmentDeployment, limitItems, descriptionNote, customerPriority, subRequesterCompany, acceptationProtocolSigned, projectPart, nextStepDate, priceIncludingVat, resolutionTime, submitterCompany, solutionDuration, environment, servicePlannedDate, build, ranking |  |




## cooperation state



### State Actions

| Action                      | Target State      | Description            | Roles                  | Predicates             | Rules                  |
|:----------------------------|-------------------|------------------------|------------------------|------------------------|------------------------|
| update | cooperation | Edit support request details while waiting for customer cooperation | @projectAdmin, ESB_SLA, IS_SLADIRECTOR, CUSTOMER, IS_SLAMEMBER, IS_SLAHEAD |  | nextStepDate_update |
| provideCooperation | solutionInProgress | Customer has provided the requested input; resume active implementation work | @projectAdmin, ESB_SLA, IS_SLADIRECTOR, CUSTOMER, IS_SLAMEMBER, IS_SLAHEAD |  | taskBackToProgress, nextStepDate_provideCooperation |




### Action Functions

| Type                  | Name                  | Description            | Implemented In Class   |
|:----------------------|-----------------------|------------------------|------------------------|
| rule | nextStepDate_update |  | com.gratex.bl.gko.SlaRequestWorkflowExtension |
| rule | taskBackToProgress |  | com.gratex.bl.gko.SlaSupportWorkflow |
| rule | nextStepDate_provideCooperation |  | com.gratex.bl.gko.SlaRequestWorkflowExtension |




### Property Permissions by Action

| Action     | Access | Roles                 | Properties            | Denied |
|:-----------|:-------|:----------------------|:----------------------|:-------|
| update | write | CUSTOMER | customerSlaId, name, customerPriority, lob, investmentAction, projectTags, unfreezePlannedDate, supervisor, referentialRequest, businessPriority, descriptionNote |  |
| update | write | @projectAdmin, ESB_SLA, IS_SLADIRECTOR, IS_SLAMEMBER, IS_SLAHEAD | serviceType, dueDate, investmentAction, domainExpert, limit, parentMilestone, solver, proposalPlannedDate, timeDemand, priceExcludingVat, projectTags, customerSlaId, buildNumberForDelivery, proposalPlannedAcceptationDate, transitionLogCorrection, commentNote, businessPriority, billingDate, controllingItems, revisedName, name, parentItem, revisedDescriptionNote, billingData, startDate, lob, supervisor, customerInternalSlaId, solutionNote, environmentDeployment, limitItems, descriptionNote, customerPriority, subRequesterCompany, acceptationProtocolSigned, projectPart, nextStepDate, priceIncludingVat, resolutionTime, submitterCompany, solutionDuration, environment, servicePlannedDate, build, ranking |  |

---

<!-- Generated/modified by AI Kilo Code 7.4.22-gratex-016, used model gti-litellm/deepseek-v4-flash -->

*Generated/modified by AI Kilo Code 7.4.22-gratex-016, used model gti-litellm/deepseek-v4-flash*

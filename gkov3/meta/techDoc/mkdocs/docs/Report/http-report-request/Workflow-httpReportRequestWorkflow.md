
# Http Report Request State Diagram (httpReportRequestWorkflow)

![Http Report Request Workflow Diagram (httpReportRequestWorkflow)](httpReportRequest-workflow-httpReportRequestWorkflow.svg)



# Http Report Request Workflow (httpReportRequestWorkflow)



## Global Actions



| Action                      | Target State      | Description            | Roles                  | Predicates             | Rules                  |
|:----------------------------|-------------------|------------------------|------------------------|------------------------|------------------------|
| delete |  |  |  |  | deleteEntity |




### Action Functions

| Type                  | Name                  | Description            | Implemented In Class   |
|:----------------------|-----------------------|------------------------|------------------------|
| rule | deleteEntity |  | com.gratex.bl.httpreport.workflow.HttpReportRequestWorkflow |




## start state



### State Actions

| Action                      | Target State      | Description            | Roles                  | Predicates             | Rules                  |
|:----------------------------|-------------------|------------------------|------------------------|------------------------|------------------------|
| start (followUpSent) | queued |  |  | followUpSent | validateParams, immediateRun, copyFollowUp |
| start (followUpNotSent) |  |  |  |  |  |




### Action Functions

| Type                  | Name                  | Description            | Implemented In Class   |
|:----------------------|-----------------------|------------------------|------------------------|
| rule | validateParams |  | com.gratex.bl.httpreport.workflow.HttpReportRequestWorkflow |
| rule | immediateRun |  | com.gratex.bl.httpreport.workflow.HttpReportRequestWorkflow |
| rule | copyFollowUp |  | com.gratex.bl.httpreport.workflow.HttpReportRequestWorkflow |
| predicate | followUpSent |  | com.gratex.bl.httpreport.workflow.HttpReportRequestWorkflow |




## processed state



### State Actions

| Action                      | Target State      | Description            | Roles                  | Predicates             | Rules                  |
|:----------------------------|-------------------|------------------------|------------------------|------------------------|------------------------|




## inProgress state



### State Actions

| Action                      | Target State      | Description            | Roles                  | Predicates             | Rules                  |
|:----------------------------|-------------------|------------------------|------------------------|------------------------|------------------------|
| process (altSuccess) | processed |  |  | processReport |  |
| process (altFailure) | failed |  |  |  |  |




### Action Functions

| Type                  | Name                  | Description            | Implemented In Class   |
|:----------------------|-----------------------|------------------------|------------------------|
| predicate | processReport |  | com.gratex.bl.httpreport.workflow.HttpReportRequestWorkflow |




## queued state



### State Actions

| Action                      | Target State      | Description            | Roles                  | Predicates             | Rules                  |
|:----------------------------|-------------------|------------------------|------------------------|------------------------|------------------------|
| process (altSuccess) | processed |  |  | processReport |  |
| process (altFailure) | failed |  |  |  |  |
| toInProgress | inProgress |  |  |  |  |




### Action Functions

| Type                  | Name                  | Description            | Implemented In Class   |
|:----------------------|-----------------------|------------------------|------------------------|
| predicate | processReport |  | com.gratex.bl.httpreport.workflow.HttpReportRequestWorkflow |




## failed state



### State Actions

| Action                      | Target State      | Description            | Roles                  | Predicates             | Rules                  |
|:----------------------------|-------------------|------------------------|------------------------|------------------------|------------------------|

---

<!-- Generated/modified by AI Kilo Code 7.4.22-gratex-016, used model gti-litellm/deepseek-v4-flash -->

*Generated/modified by AI Kilo Code 7.4.22-gratex-016, used model gti-litellm/deepseek-v4-flash*


# Finding State Diagram (inactivateWorkflow)

![Finding Workflow Diagram (inactivateWorkflow)](finding-workflow-inactivateWorkflow.svg)



# Finding Workflow (inactivateWorkflow)



## start state



### State Actions

| Action                      | Target State      | Description            | Roles                  | Predicates             | Rules                  |
|:----------------------------|-------------------|------------------------|------------------------|------------------------|------------------------|
| start | initial |  |  |  |  |




## inactive state



### State Actions

| Action                      | Target State      | Description            | Roles                  | Predicates             | Rules                  |
|:----------------------------|-------------------|------------------------|------------------------|------------------------|------------------------|
| update | inactive |  |  |  |  |




## initial state



### State Actions

| Action                      | Target State      | Description            | Roles                  | Predicates             | Rules                  |
|:----------------------------|-------------------|------------------------|------------------------|------------------------|------------------------|
| activate | active |  |  |  |  |
| update | initial |  |  |  |  |




## active state



### State Actions

| Action                      | Target State      | Description            | Roles                  | Predicates             | Rules                  |
|:----------------------------|-------------------|------------------------|------------------------|------------------------|------------------------|
| update | active |  |  |  |  |
| deactivate | inactive |  |  |  | Require Closed Resulting Actions |




### Action Functions

| Type                  | Name                  | Description            | Implemented In Class   |
|:----------------------|-----------------------|------------------------|------------------------|
| rule | Require Closed Resulting Actions | Finishing a finding is allowed only when all Resulting Actions (RACT) linked to the finding are in the canceled or closed state. Otherwise the transition is rejected with HTTP 400 and the offending Resulting Action codes. | jdk.proxy1. |

---

<!-- Generated/modified by AI Kilo Code 7.4.22-gratex-016, used model gti-litellm/deepseek-v4-flash -->

*Generated/modified by AI Kilo Code 7.4.22-gratex-016, used model gti-litellm/deepseek-v4-flash*

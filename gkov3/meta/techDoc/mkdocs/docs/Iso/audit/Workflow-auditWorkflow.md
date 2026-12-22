
# Audit State Diagram (auditWorkflow)

![Audit Workflow Diagram (auditWorkflow)](audit-workflow-auditWorkflow.svg)



# Audit Workflow (auditWorkflow)



## start state



### State Actions

| Action                      | Target State      | Description            | Roles                  | Predicates             | Rules                  |
|:----------------------------|-------------------|------------------------|------------------------|------------------------|------------------------|
| start | initial |  |  |  |  |




## canceled state



### State Actions

| Action                      | Target State      | Description            | Roles                  | Predicates             | Rules                  |
|:----------------------------|-------------------|------------------------|------------------------|------------------------|------------------------|
| update | canceled |  |  |  |  |




## approved state



### State Actions

| Action                      | Target State      | Description            | Roles                  | Predicates             | Rules                  |
|:----------------------------|-------------------|------------------------|------------------------|------------------------|------------------------|
| cancel | canceled |  |  |  |  |
| update | approved |  |  |  |  |
| close | closed |  |  |  | Require Inactive Findings |




### Action Functions

| Type                  | Name                  | Description            | Implemented In Class   |
|:----------------------|-----------------------|------------------------|------------------------|
| rule | Require Inactive Findings | Closing an audit is allowed only when all Findings linked to the audit are in the inactive state. Otherwise the transition is rejected with HTTP 400 and the offending Finding codes. | jdk.proxy1. |




## initial state



### State Actions

| Action                      | Target State      | Description            | Roles                  | Predicates             | Rules                  |
|:----------------------------|-------------------|------------------------|------------------------|------------------------|------------------------|
| cancel | canceled |  |  |  |  |
| approve | approved |  |  |  |  |
| update | initial |  |  |  |  |




## closed state



### State Actions

| Action                      | Target State      | Description            | Roles                  | Predicates             | Rules                  |
|:----------------------------|-------------------|------------------------|------------------------|------------------------|------------------------|
| update | closed |  |  |  |  |

---

<!-- Generated/modified by AI Kilo Code 7.4.22-gratex-016, used model gti-litellm/deepseek-v4-flash -->

*Generated/modified by AI Kilo Code 7.4.22-gratex-016, used model gti-litellm/deepseek-v4-flash*

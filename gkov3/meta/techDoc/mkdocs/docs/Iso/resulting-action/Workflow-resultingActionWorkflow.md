
# Resulting Action State Diagram (resultingActionWorkflow)

![Resulting Action Workflow Diagram (resultingActionWorkflow)](resultingAction-workflow-resultingActionWorkflow.svg)



# Resulting Action Workflow (resultingActionWorkflow)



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
| setToProgess | inProgress |  |  |  |  |
| update | approved |  |  |  |  |




## inProgress state



### State Actions

| Action                      | Target State      | Description            | Roles                  | Predicates             | Rules                  |
|:----------------------------|-------------------|------------------------|------------------------|------------------------|------------------------|
| cancel | canceled |  |  |  |  |
| reviewTheEffectiveness | effectivenessReview |  |  |  |  |
| update | inProgress |  |  |  |  |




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




## effectivenessReview state



### State Actions

| Action                      | Target State      | Description            | Roles                  | Predicates             | Rules                  |
|:----------------------------|-------------------|------------------------|------------------------|------------------------|------------------------|
| cancel | canceled |  |  |  |  |
| reprocess | inProgress |  |  |  |  |
| update | effectivenessReview |  |  |  |  |
| close | closed |  |  |  |  |

---

<!-- Generated/modified by AI Kilo Code 7.4.22-gratex-016, used model gti-litellm/deepseek-v4-flash -->

*Generated/modified by AI Kilo Code 7.4.22-gratex-016, used model gti-litellm/deepseek-v4-flash*


# Project State Diagram (projectWorkflow)

![Project Workflow Diagram (projectWorkflow)](project-workflow-projectWorkflow.svg)



# Project Workflow (projectWorkflow)



## start state



### State Actions

| Action                      | Target State      | Description            | Roles                  | Predicates             | Rules                  |
|:----------------------------|-------------------|------------------------|------------------------|------------------------|------------------------|
| start | inProgress | Entry point; creates the project and immediately places it in the in-progress state |  |  |  |




## inProgress state



### State Actions

| Action                      | Target State      | Description            | Roles                  | Predicates             | Rules                  |
|:----------------------------|-------------------|------------------------|------------------------|------------------------|------------------------|
| update | inProgress | Update project details |  |  |  |
| close | closed | Close the project permanently |  |  | Require No Open Tasks |
| toSupported | supported | Transition the project to the supported maintenance phase |  |  |  |




### Action Functions

| Type                  | Name                  | Description            | Implemented In Class   |
|:----------------------|-----------------------|------------------------|------------------------|
| rule | Require No Open Tasks | A project can be closed only when none of its tasks is in the initial, inProgress or testing state. Otherwise the transition is rejected with HTTP 400 and the codes of the open tasks. | jdk.proxy1. |




## closed state



### State Actions

| Action                      | Target State      | Description            | Roles                  | Predicates             | Rules                  |
|:----------------------------|-------------------|------------------------|------------------------|------------------------|------------------------|
| update | closed | Allow minor corrections to the closed project record |  |  |  |




## supported state



### State Actions

| Action                      | Target State      | Description            | Roles                  | Predicates             | Rules                  |
|:----------------------------|-------------------|------------------------|------------------------|------------------------|------------------------|
| update | supported | Update project details in supported state |  |  |  |
| close | closed | Close the project |  |  | Require No Open Tasks |




### Action Functions

| Type                  | Name                  | Description            | Implemented In Class   |
|:----------------------|-----------------------|------------------------|------------------------|
| rule | Require No Open Tasks | A project can be closed only when none of its tasks is in the initial, inProgress or testing state. Otherwise the transition is rejected with HTTP 400 and the codes of the open tasks. | jdk.proxy1. |

---

<!-- Generated/modified by AI Kilo Code 7.4.22-gratex-016, used model gti-litellm/deepseek-v4-flash -->

*Generated/modified by AI Kilo Code 7.4.22-gratex-016, used model gti-litellm/deepseek-v4-flash*

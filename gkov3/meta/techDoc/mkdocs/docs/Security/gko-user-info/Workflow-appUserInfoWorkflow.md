
# Gko User Info State Diagram (appUserInfoWorkflow)

![Gko User Info Workflow Diagram (appUserInfoWorkflow)](gkoUserInfo-workflow-appUserInfoWorkflow.svg)



# Gko User Info Workflow (appUserInfoWorkflow)



## start state



### State Actions

| Action                      | Target State      | Description            | Roles                  | Predicates             | Rules                  |
|:----------------------------|-------------------|------------------------|------------------------|------------------------|------------------------|
| start | active |  |  |  |  |




## active state



### State Actions

| Action                      | Target State      | Description            | Roles                  | Predicates             | Rules                  |
|:----------------------------|-------------------|------------------------|------------------------|------------------------|------------------------|
| disable | disabled |  |  |  | Require No Open Tasks |
| update | active |  |  |  |  |




### Action Functions

| Type                  | Name                  | Description            | Implemented In Class   |
|:----------------------|-----------------------|------------------------|------------------------|
| rule | Require No Open Tasks | A user can be disabled only when they are not the solver of any task in the initial or inProgress state, unless an approved Employment Termination (ETR) exists for that user. Otherwise the transition is rejected with the codes of the open tasks. | com.gratex.bl.security.AppUserInfoWorkflow |




## disabled state



### State Actions

| Action                      | Target State      | Description            | Roles                  | Predicates             | Rules                  |
|:----------------------------|-------------------|------------------------|------------------------|------------------------|------------------------|
| activate | active |  |  |  |  |

---

<!-- Generated/modified by AI Kilo Code 7.4.22-gratex-016, used model gti-litellm/deepseek-v4-flash -->

*Generated/modified by AI Kilo Code 7.4.22-gratex-016, used model gti-litellm/deepseek-v4-flash*

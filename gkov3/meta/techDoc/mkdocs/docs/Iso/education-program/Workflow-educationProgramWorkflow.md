
# Education Program State Diagram (educationProgramWorkflow)

![Education Program Workflow Diagram (educationProgramWorkflow)](educationProgram-workflow-educationProgramWorkflow.svg)



# Education Program Workflow (educationProgramWorkflow)



## start state



### State Actions

| Action                      | Target State      | Description            | Roles                  | Predicates             | Rules                  |
|:----------------------------|-------------------|------------------------|------------------------|------------------------|------------------------|
| start | initial |  |  |  |  |




## initial state



### State Actions

| Action                      | Target State      | Description            | Roles                  | Predicates             | Rules                  |
|:----------------------------|-------------------|------------------------|------------------------|------------------------|------------------------|
| update | initial | Update the entity fields while it is in the initial state |  |  |  |
| close | closed | Close the entity, marking it as no longer active |  |  |  |




## closed state



### State Actions

| Action                      | Target State      | Description            | Roles                  | Predicates             | Rules                  |
|:----------------------------|-------------------|------------------------|------------------------|------------------------|------------------------|
| update | closed | Allow minor edits to the closed entity record for administrative purposes |  |  |  |

---

<!-- Generated/modified by AI Kilo Code 7.4.22-gratex-016, used model gti-litellm/deepseek-v4-flash -->

*Generated/modified by AI Kilo Code 7.4.22-gratex-016, used model gti-litellm/deepseek-v4-flash*

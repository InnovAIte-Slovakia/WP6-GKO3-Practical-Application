# Next Step Date Config

## Next Step Date Config UML Model

![Next Step Date Config Class Diagram](nextStepDateConfig-class.svg)





## Next Step Date Config Overview

**Base URL** : `pm/next-step-date-config`

**Database Table** : `pm.next.step.date.config`

### URL Permissions

Permissions required to call the REST endpoints of `pm/next-step-date-config`. They are independent of the workflow action permissions.

| Operation | Tokens                | Roles                 |
|:----------|:----------------------|:----------------------|
| read | pm#read | ESB_SLA, SS_PMO, IS_SLADIRECTOR, FIN_PPCGHEAD, FIN_PRJCONTROLLING, ALL_MEMBER, IS_SLAMEMBER, IS_SLAHEAD |
| write | sla#office | ESB_SLA, IS_SLADIRECTOR, IS_SLAMEMBER, IS_SLAHEAD |




## Next Step Date Config Model

**Description** :

Interface providing migration-related metadata fields for tracking data imported from legacy systems

| Field                 | Name              | Description     | Data type | Length        | Flags         |
|:----------------------|-------------------|-----------------|-----------|---------------|---------------|
| **calculation** | Calculation | Named calculation applied to the transaction time. Supported value: nextBusinessDayEnd (end of the next business day, skipping non-working days and holidays) | String | 512 |  |
| **critical24x7** | Critical Incidents handled 24x7 | Critical Incidents handled 24x7 | Boolean |  |  |
| **hours** | Hours | Number of business hours to add to the current transaction time | Int |  |  |
| **_migrationFiltered** | Migration Filtered | Filtered subset of the migration payload after processing, retaining only fields relevant to the target entity structure | json |  |  |
| **code** | Entity Id | Unique entity identifier (primary key) | String | 512 | required, calculated, entityId |
| **previous** | Set Previous | Recomputes the next step date from the latest previous transition that is not configured with "previous" | Boolean |  |  |
| **businessHours** | Calculated for Business Hours | Calculated within customer Business Hours time only | Boolean |  |  |
| **project** | Projects | Projects (and their descendants) for which this configuration applies | Ref<project> | 512 | required |
| **cumulatedHours** | Cumulated Hours | Number of business hours to add on top of the remaining business time until the current next step date | Int |  |  |
| **unset** | Unset | Clears the next step date | Boolean |  |  |
| **_migrationSla** | Migration SLA | Raw JSON payload from the legacy SLA system import, stored internally and not exposed through the public API | json |  |  |
| **priorities** | Priorities | Customer/business priorities this item applies to; empty means all priorities | Array<String<Ref<projectPriority>>> |  |  |
| **toStates** | To States | Target workflow states this item applies to; empty means all states | Array<string> |  |  |
| **fromStates** | From States | Source workflow states this item applies to; empty means all states | Array<string> |  |  |
| **_migration** | Migration | Raw JSON payload from the legacy system import, stored internally and not exposed through the public API | json |  |  |
| **name** | Name | Display name of code table row | String | 512 | required, resolve, localized |
| **property** | Property | Name of a date/time property on the SLA item to use as the next step date (rounded up to minute) | String | 512 |  |
| **serviceTypes** | Service Types | SLA service types this item applies to; empty means all service types | Array<String<Ref<serviceType>>> |  |  |
| **disabled** | Disabled | Indicates this enum/lookup entry is disabled and should not be offered for selection in the UI or API | Boolean |  |  |
| **actions** | Actions | Workflow action names this item applies to; empty means all actions | Array<string> |  |  |




### Entity Rules

| Type                  | Rule Name         | Description            | Implemented In Class   |
|:----------------------|-------------------|------------------------|------------------------|
| init | Generate Id | Generates a unique limit code with the LIMI prefix using GkoUtils.generateEntityCode, ensuring every limit record has a distinct identifier | com.gratex.bl.gko.NextStepDateConfigModel |

---

<!-- Generated/modified by AI Kilo Code 7.4.22-gratex-016, used model gti-litellm/deepseek-v4-flash -->

*Generated/modified by AI Kilo Code 7.4.22-gratex-016, used model gti-litellm/deepseek-v4-flash*

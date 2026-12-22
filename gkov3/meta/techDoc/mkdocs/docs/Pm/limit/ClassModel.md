# Limit

## Limit UML Model

![Limit Class Diagram](limit-class.svg)





## Limit Overview

**Base URL** : `pm/limit`

**Database Table** : `pm.limit`

### URL Permissions

Permissions required to call the REST endpoints of `pm/limit`. They are independent of the workflow action permissions.

| Operation | Tokens                | Roles                 |
|:----------|:----------------------|:----------------------|
| read | pm#read | ESB_SLA, SS_PMO, IS_SLADIRECTOR, FIN_PPCGHEAD, FIN_PRJCONTROLLING, ALL_MEMBER, IS_SLAMEMBER, IS_SLAHEAD |
| write | sla#office | ESB_SLA, IS_SLADIRECTOR, IS_SLAMEMBER, IS_SLAHEAD |




## Limit Model

**Description** :

Interface providing migration-related metadata fields for tracking data imported from legacy systems

| Field                 | Name              | Description     | Data type | Length        | Flags         |
|:----------------------|-------------------|-----------------|-----------|---------------|---------------|
| **priceExcludingVat** | Price Excluding VAT | The contracted price for this SLA limit excluding value-added tax, used for billing calculations | Decimal |  |  |
| **_migrationFiltered** | Migration Filtered | Filtered subset of the migration payload after processing, retaining only fields relevant to the target entity structure | json |  |  |
| **code** | Entity Id | Unique entity identifier (primary key) | String | 512 | required, calculated, entityId |
| **project** | Project | Project to which this SLA limit applies; each limit record references exactly one project | Ref<project> | 512 | required |
| **_migrationSla** | Migration SLA | Raw JSON payload from the legacy SLA system import, stored internally and not exposed through the public API | json |  |  |
| **_migration** | Migration | Raw JSON payload from the legacy system import, stored internally and not exposed through the public API | json |  |  |
| **name** | Name | Display name of code table row | String | 512 | required, resolve, localized |
| **disabled** | Disabled | Indicates this enum/lookup entry is disabled and should not be offered for selection in the UI or API | Boolean |  |  |
| **currency** | Currency | Currency of the limit price, derived from the assigned project and kept in sync on every save | Ref<currencyEnum> | 512 | calculated |




### Entity Rules

| Type                  | Rule Name         | Description            | Implemented In Class   |
|:----------------------|-------------------|------------------------|------------------------|
| init | Generate Id | Generates a unique limit code with the LIMI prefix using GkoUtils.generateEntityCode, ensuring every limit record has a distinct identifier | com.gratex.bl.gko.LimitModel |
| save | Resolve Currency | Derives the limit currency from the assigned project currency, so the price is always expressed in the project currency as in the legacy Currency value object | com.gratex.bl.gko.LimitModel |

---

<!-- Generated/modified by AI Kilo Code 7.4.22-gratex-016, used model gti-litellm/deepseek-v4-flash -->

*Generated/modified by AI Kilo Code 7.4.22-gratex-016, used model gti-litellm/deepseek-v4-flash*

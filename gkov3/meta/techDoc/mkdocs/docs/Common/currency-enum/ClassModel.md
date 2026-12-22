# Currency Enum

## Currency Enum UML Model

![Currency Enum Class Diagram](currencyEnum-class.svg)





## Currency Enum Overview

**Base URL** : `common/currency-enum`

**Database Table** : `common.currency.enum`

### URL Permissions

Permissions required to call the REST endpoints of `common/currency-enum`. They are independent of the workflow action permissions.

| Operation | Tokens                | Roles                 |
|:----------|:----------------------|:----------------------|
| read | enums#read | SS_PMO, ALL_MEMBER |




## Currency Enum Model

**Description** :

Interface providing migration-related metadata fields for tracking data imported from legacy systems

| Field                 | Name              | Description     | Data type | Length        | Flags         |
|:----------------------|-------------------|-----------------|-----------|---------------|---------------|
| **_migrationFiltered** | Migration Filtered | Filtered subset of the migration payload after processing, retaining only fields relevant to the target entity structure | json |  |  |
| **code** | Entity Id | Unique entity identifier (primary key) | String | 512 | required, calculated, entityId |
| **decimalPoint** | Decimal Point | Character used as the decimal separator for amounts in this currency (e.g. , or .) | String | 512 |  |
| **sign** | Sign | Currency symbol displayed alongside monetary amounts (e.g. €, $, £) | String | 512 |  |
| **scale** | Scale | Number of decimal places used when displaying or storing monetary amounts in this currency | Int |  |  |
| **_migrationSla** | Migration SLA | Raw JSON payload from the legacy SLA system import, stored internally and not exposed through the public API | json |  |  |
| **isDefault** | Is Default | Indicates whether this currency is the default currency used when none is explicitly specified | Boolean |  |  |
| **_migration** | Migration | Raw JSON payload from the legacy system import, stored internally and not exposed through the public API | json |  |  |
| **name** | Name | Display name of code table row | String | 512 | required, resolve, localized |
| **disabled** | Disabled | Indicates this enum/lookup entry is disabled and should not be offered for selection in the UI or API | Boolean |  |  |
| **signPosition** | Sign Position | Position of the currency sign relative to the amount: BEFORE_AMOUNT, AFTER_AMOUNT, or IN_DECIMAL | String | 512 |  |

---

<!-- Generated/modified by AI Kilo Code 7.4.22-gratex-016, used model gti-litellm/deepseek-v4-flash -->

*Generated/modified by AI Kilo Code 7.4.22-gratex-016, used model gti-litellm/deepseek-v4-flash*

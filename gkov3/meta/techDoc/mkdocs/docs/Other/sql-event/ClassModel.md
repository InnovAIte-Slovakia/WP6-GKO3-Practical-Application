# Sql Event

## Sql Event UML Model

![Sql Event Class Diagram](sqlEvent-class.svg)





## Sql Event Overview

**Base URL** : `N/A`

**Database Table** : `N.A`

## Sql Event Model

**Description** :



| Field                 | Name              | Description     | Data type | Length        | Flags         |
|:----------------------|-------------------|-----------------|-----------|---------------|---------------|
| **runAs** | Run as user | Run in context of specific user | String | 512 |  |
| **eventId** | Event generated id | Event id generated automatically by framework. | objectId |  | required, entityId, generated |
| **server** | Server | Specific identification of server that will process event, used for debugging events | String | 512 |  |
| **lastErrorStack** | Last error stack trace | Error stack trace from the last retry | String | 32768 |  |
| **retryCount** | Retry count | Count how many times event was already executed with error | Int |  | required |
| **entityId** | Parent entity id | Parent entity id - foreign key. | String | 512 | calculated |
| **maxRetryCount** | Max retry count | Max number of event execution retries before event is blocked | Int |  | required |
| **priority** | Event priority | Event priority, highest priority is processed as the first | Int |  | required |
| **repository** | Repository | Identification of repository bean | String | 512 |  |
| **nextRetryTime** | Next planned retry time, initial value is executionTime |  | Datetime |  | required |
| **transactionId** | Transaction id | Transaction id of the last retry | objectId |  | required |
| **nextRetryDelay** | Delay time when next retry will be planner. This time is increased with number of retries |  | Duration |  | required |
| **executionTime** | Execution time | The original time when event is to be executed | Datetime |  | required |
| **blocked** | Blocked | Event is blocked when set to true | Boolean |  |  |
| **spanContext** | Span context | Observability span context containing free attributes | Object |  |  |
| **disabled** | Disabled | Event is disabled when set to true | Boolean |  |  |
| **beanName** | Bean name/id | Identification of handler bean | String | 512 | required |
| **parameters** | Parameters | Free event parameters, can contain complex json structures | Object |  |  |
| **errors** | Entity events | Events registered on entity. | Array<Object> |  |  |




## Error Model

**Database Table** : `N.A_errors`

**Description** :

Array of errors from last (max 10) retries

| Field                 | Name              | Description     | Data type | Length        | Flags         |
|:----------------------|-------------------|-----------------|-----------|---------------|---------------|
| **traceId** | Trace Id |  | String | 512 |  |
| **spanId** | Span Id |  | String | 512 |  |
| **payload** | Error payload | Error payload | String | 512 |  |
| **created** | Error entry date created | Date time when error was created | Datetime |  | required |
| **message** | Error message | Error message | String | 512 | required |
| **transactionId** | Transaction id | Transaction id where error was created | objectId |  | required |

---

<!-- Generated/modified by AI Kilo Code 7.4.22-gratex-016, used model gti-litellm/deepseek-v4-flash -->

*Generated/modified by AI Kilo Code 7.4.22-gratex-016, used model gti-litellm/deepseek-v4-flash*

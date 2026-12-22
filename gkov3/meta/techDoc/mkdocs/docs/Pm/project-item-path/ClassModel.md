# Project Item Path

## Project Item Path UML Model

![Project Item Path Class Diagram](projectItemPath-class.svg)





## Project Item Path Overview

**Base URL** : `N/A`

**Database Table** : `N.A`

## Project Item Path Model

**Description** :

Represents a single ancestor entry in the hierarchical path from the root project down to a project item

| Field                 | Name              | Description     | Data type | Length        | Flags         |
|:----------------------|-------------------|-----------------|-----------|---------------|---------------|
| **code** | Code | Code of the project item at this hierarchy level | String | 512 |  |
| **level** | Level |  | Int |  |  |
| **pathId** | Path Id | System-generated unique identifier for this path entry | Int |  | entityId |
| **classType** | Class Type | Class type of the ancestor project item (e.g. PRJ, TSK, MIL, BUG) | String | 512 |  |
| **parentId** | Parent Id | Entity code of the ancestor project item at this path level | String | 512 |  |
| **directParent** | Direct Parent | Indicates whether this entry is the immediate parent of the current item | Boolean |  |  |

---

<!-- Generated/modified by AI Kilo Code 7.4.22-gratex-016, used model gti-litellm/deepseek-v4-flash -->

*Generated/modified by AI Kilo Code 7.4.22-gratex-016, used model gti-litellm/deepseek-v4-flash*

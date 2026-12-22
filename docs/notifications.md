---
title: "Notifikačný subsystém – ako funguje a aké má štruktúry"
created: 2026-11-25
status: draft v1.2
ai-marking: "Generated/modified by AI Kilo Code 7.8.32, used model litellm/deepseek-v4.1-flash"
related: "core-workflow, http-json, gko-common, brq/iso/sla/project workflows"
---

# Notifikačný subsystém – ako funguje a aké má štruktúry

*Generated/modified by AI Kilo Code 7.8.32, used model litellm/deepseek-v4.1-flash*

<!-- Generated/modified by AI Kilo Code 7.8.32, used model litellm/deepseek-v4.1-flash -->

Tento dokument popisuje univerzálny zber notifikácií pre **všetky workflow entity** v GKO aj SLA: requesty (BRQ), ISO, SLA (SBUG/SCHR/SSUP), projektové položky (PRJ/TSK/MIL/ISU), interné updaty a sub-workflow.

Dokument je technický. Pre rýchle zapnutie konkrétneho profilu stačí kapitola [Aktivácia](#aktivácia).

---

## 1. Laický prehľad

Notifikácie nie sú naviazané na konkrétnu rodinu entít. Celý zber stojí na jednom mieste – vo workflow engine – a preto funguje rovnako pre requesty, ISO, SLA aj projektové položky.

Zjednodušene:

1. Používateľ vykoná akciu (create, update, approve, reject, …).
2. Workflow engine prechod aplikuje a po jeho uložení zavolá `DocumentNotificationCollector.onTransitionApplied(...)`.
3. Collector si prechod **len zapamätá** do stavu transakcie. Nič neposiela a nič hneď nezapisuje.
4. Keď sa request/transakcia uzavrie, collector zistí, či transakcia skončila úspešne (`lastTransactionError == null`) alebo zlyhala.
5. Vyberie zodpovedajúce **notification profily**, prechody zdedí, zoskupí a zapíše ich do **notification outboxu** ako `PENDING`.
6. Asynchrónny dispatcher outbox spracuje a odošle e-mail. Request na SMTP nečaká.

Výsledok je teda dvojvrstvový:

| Vrstva | Čo obsahuje | Kedy vzniká |
|---|---|---|
| `NotificationProfile` | pravidlo, ktoré prechody ma zaujímajú a kam/ako sa majú notifikovať | ručne / API |
| `NotificationOutbox` | konkrétny záznam „čo sa stalo“ + správa + stav doručenia | automaticky pri uzavretí transakcie |

---

## 2. Architektúra a komponenty

```mermaid
flowchart LR
    subgraph Workflow
        WFI[CoreWorkflowInstance]
        WFE[CoreWorkflowEngine]
        WFS[JsonSchemaWorkflowService]
    end

    subgraph Notifications
        IFACE[DocumentNotificationCollector]
        COLL[AbstractDocumentNotificationCollector]
        PROF[NotificationProfile]
        OUT[NotificationOutbox]
        DISP[NotificationOutboxDispatcher]
    end

    subgraph Mail
        MAIL[MailService]
    end

    WFI -->|apply / rejected| IFACE
    WFE -->|start unavailable| IFACE
    WFS -->|safety-net failure| IFACE
    IFACE --> COLL
    COLL -->|match| PROF
    COLL -->|PENDING record| OUT
    COLL -->|kick| DISP
    DISP -->|send| MAIL
    DISP -->|SENT / SKIPPED / FAILED| OUT
```

### 2.1 Hlavné triedy a súbory

| Komponent | Súbor | Zodpovednosť |
|---|---|---|
| `DocumentNotificationCollector` | `shared/spring-boot-libs/interfaces/src/main/groovy/com/gratex/bl/interfaces/notification/DocumentNotificationCollector.java` | verejné rozhranie collectora |
| `AbstractDocumentNotificationCollector` | `shared/gko-common/src/main/groovy/com/gratex/bl/gko/notification/AbstractDocumentNotificationCollector.groovy` | zber, snapshot, matching, dedupe, grouping, zápis outboxu |
| `DefaultDocumentNotificationCollector` | `shared/gko-common/.../notification/DefaultDocumentNotificationCollector.groovy` | funkčný fallback pre GKO aj SLA |
| `NoOpDocumentNotificationCollector` | `shared/gko-common/.../notification/NoOpDocumentNotificationCollector.groovy` | no-op implementácia, ak je zber vypnutý |
| `GkoDocumentNotificationCollector` | `gkov3/bl/src/main/groovy/com/gratex/bl/gko/notification/GkoDocumentNotificationCollector.groovy` | `@Primary` implementácia v GKO |
| `NotificationProfileModel` | `shared/gko-common/.../notification/NotificationProfileModel.groovy` | model pravidiel |
| `NotificationOutboxModel` | `shared/gko-common/.../notification/NotificationOutboxModel.groovy` | model outboxu |
| `NotificationOutboxDispatcher` | `shared/gko-common/.../notification/NotificationOutboxDispatcher.groovy` | asynchrónne doručenie e-mailov |
| `NotificationApplicationContext` | `shared/gko-common/.../notification/NotificationApplicationContext.groovy` | registrácia repozitárov a REST controllerov v GKO aj SLA |

### 2.2 Kde je hook

| Miesto | Metóda | Význam |
|---|---|---|
| `CoreWorkflowInstance` | `apply()` po `persistWorkflow()` | úspešne aplikovaný prechod |
| `CoreWorkflowInstance` | `action()` pred throw `WF_ACTION_UNAVAILABLE` | nedostupná akcia |
| `CoreWorkflowInstance` | `state()` pred throw `WF_STATE_UNAVAILABLE` | nedostupný cieľový stav |
| `CoreWorkflowEngine` | `init()` pri `WF_START_UNAVAILABLE` | workflow sa nepodarilo ani začať |
| `CoreWorkflowEngine` | `createInstance()` | nastaví collector na `CoreWorkflowInstance` |
| `JsonSchemaWorkflowService` | `createJson()` / `updateJson()` catch | safety-net pre validácie, permissions, stale update a chybu commitu |

Hook je zámerne v shared vrstve, nie v jednotlivých rodinách. Nová workflow rodina preto dostane zber automaticky.

---

## 3. Životný cyklus jedného prechodu

```mermaid
sequenceDiagram
    participant WF as CoreWorkflowInstance
    participant C as DocumentNotificationCollector
    participant T as TransactionContext
    participant O as NotificationOutbox
    participant D as NotificationOutboxDispatcher
    participant M as MailService

    WF->>C: onTransitionApplied(workflow, context)
    C->>T: getCloseable("documentNotificationCollector")
    alt state neexistuje
        C->>T: putCloseable(state)
    end
    C->>C: zapamätaj TransitionAttempt
    Note over C: žiadny zápis do DB, žiadny e-mail
    T-->>C: close() pri ukončení execution scope
    C->>C: vyhodnoť lastTransactionError
    C->>C: profily + dedupe + grouping
    alt transakcia úspešná
        C->>O: create(PENDING, SUCCESS)
    else transakcia zlyhala
        C->>O: create(PENDING, FAILURE + errorCode)
    end
    C-->>D: kick()
    D->>M: send(mail)
    D->>O: update status SENT / SKIPPED / FAILED
```

### 3.1 Prečo je stav v `TransactionContext`

Stav zberu sa **nedrží v business context**. Ukladá sa cez:

```groovy
tctx.putCloseable('documentNotificationCollector', state)
tctx.getCloseable('documentNotificationCollector')
```

Výhody:

- stav je izolovaný per request/transakcia,
- pri zatvorení execution scope sa automaticky zavolá `close()`,
- `close()` vie prečítať `entityManager.lastTransactionError`,
- do business dát sa nič nezanáša.

Pri zatváraní sa používa upravený `CoreTransactionContext.clear()`: closeable sa z mapy **odstráni pred** zavolaním `close()`. Dôvod je praktický – flush outboxu otvára novú transakciu a tá môže registrovať ďalšie closeables.

---

## 4. Verejné rozhranie collectora

`DocumentNotificationCollector` má tieto metódy:

| Metóda | Význam |
|---|---|
| `isActive()` | true, ak sme v execution scope a zber nie je potlačený |
| `onTransitionApplied(WorkflowInstance, EntityContext)` | úspešne aplikovaný prechod |
| `onTransitionRejected(WorkflowInstance, EntityContext, Throwable)` | zamietnutý prechod s existujúcim `WorkflowInstance` |
| `onTransitionRejected(EntityContext, String workflowId, String action, Throwable)` | zamietnutie bez `WorkflowInstance` (napr. `WF_START_UNAVAILABLE`) |
| `addField(String, Object)` | doplní pole do notifikácie |
| `addChangedField(String, Object)` | doplní zmenené pole |
| `addRecipient(String)` | pridá príjemcu (kód, login alebo e-mail) |
| `addTag(String)` | pridá tag |
| `addNote(String)` | pridá poznámku |
| `put(String, Object)` / `get(String)` | pomocné úložisko v rámci zberu |
| `suppress()` / `isSuppressed()` | potlačí zber do konca scope |
| `snapshot()` | hlboká, sanitizovaná kópia stavu |
| `flush()` | explicitný flush (testy, špeciálne prípady) |

Pravidlá (`initRule`, `inputRule`, `saveRule`, `readRule`, `deleteRule`) môžu collector autowirovať a **len dopĺňať dáta**. Nikdy nerozhodujú o `SUCCESS`/`FAILURE` – o tom rozhoduje výhradne výsledok transakcie a workflow hooky.

Metódy collectora sú mimo aktívneho execution scope no-op. `readRule` bez prechodu síce môže doplniť polia, ale nevytvorí outbox záznam, pretože žiadny `TransitionAttempt` nevznikol.

---

## 5. Štruktúra `NotificationProfile`

Profil je bežná perzistentná entita. Kolekcia:

```text
global.common.notificationProfile
```

REST endpoint:

```text
/common/notification-profile/
```

### 5.1 Polia

| Pole | Typ | Default | Význam |
|---|---|---|---|
| `code` | string | generované `NPR-…` | identifikátor profilu; pri create sa neposiela |
| `name` | string | – | čitateľný názov |
| `active` | bool | `true` | neaktívne profily sa ignorujú |
| `workflowIds` | array<string> | prázdne = všetko | workflow id; podporuje `*` ako celú hodnotu |
| `classTypes` | array<string> | prázdne = všetko | class type dokumentu (napr. `BTR`, `INC`, `TSK`); podporuje `*` ako celú hodnotu |
| `repositories` | array<string> | prázdne = všetko | názov repozitára (napr. `businessTrip`, `slaChr`); podporuje `*` ako celú hodnotu |
| `project` | ref `projectRepository` | – | ak je vyplnený, profil platí len pre tento projekt |
| `includeSubProjects` | bool | `false` | rozšíri matching aj na potomkov projektu |
| `projectFields` | array<string> | `parentProject`, `project`, `controllingProject` | polia, z ktorých sa hľadá projekt dokumentu |
| `recipients` | array<string> | – | statickí príjemcovia (kód, login, e-mail) |
| `recipientFields` | array<string> | – | polia entity s príjemcami |
| `priority` | int32 | `0` | vyššie číslo = skôr sa vyhodnocuje |
| `stopOnMatch` | bool | `false` | po prvom matchi sa nižšie priority už neskúšajú |
| `grouping` | enum | `PER_TRANSACTION` | spôsob zoskupenia záznamov |
| `notifyOnSuccess` | bool | `true` | notifikovať úspešné prechody |
| `notifyOnFailure` | bool | `true` | notifikovať zlyhané prechody |
| `subjectTemplate` | string | predvolený | šablóna predmetu |
| `textTemplate` | string | predvolený | šablóna tela správy |
| `maxFields` | int32 | `200` | limit polí v snapshotе |
| `maxValueLength` | int32 | `2000` | limit dĺžky hodnoty v snapshotе |

### 5.2 Placeholdery v šablónach

Dostupné sú napríklad:

| Placeholder | Hodnota |
|---|---|
| `${outcome}` | `SUCCESS` / `FAILURE` |
| `${action}` | akcia prechodu |
| `${sourceState}` | zdrojový stav |
| `${targetState}` | cieľový stav |
| `${entityId}` | id dokumentu |
| `${workflowId}` | workflow id |
| `${profile}` | kód profilu |
| `${profileName}` | názov profilu |
| `${errorCode}` | kód chyby pri `FAILURE` |

### 5.3 Príklad create requestu

`code` sa neposiela – generuje ho `initRule` a vráti sa v `Location` hlavičke.

```bash
BASE="${BASE:?set BASE, e.g. http://localhost:8060/gko/svc}"
TOKEN="${TOKEN:?set TOKEN first}"

curl -sS -X POST "$BASE/common/notification-profile/" \
  -H "Authorization: Bearer $TOKEN" \
  -H 'Content-Type: application/json' \
  -d @- <<'JSON'
{
  "name": "All BRQ workflows",
  "active": true,
  "workflowIds": [
    "dataAccessWorkflow",
    "absenceWorkflow",
    "businessTripWorkflow",
    "businessTripCarWorkflow",
    "leaveSDWorkflow",
    "leaveWorkflow",
    "userRightsWorkflow",
    "employmentWorkflow",
    "employmentChangeWorkflow",
    "employmentTerminationWorkflow",
    "purchaseWorkflow"
  ],
  "classTypes": ["*"],
  "repositories": ["*"],
  "priority": 100,
  "grouping": "PER_TRANSACTION",
  "notifyOnSuccess": true,
  "notifyOnFailure": true
}
JSON
```

---

## 6. Štruktúra `NotificationOutbox`

Outbox je perzistentná entita. Kolekcia:

```text
global.common.notificationOutbox
```

REST endpoint (read-only):

```text
/common/notification-outbox/
```

### 6.1 Polia

| Pole | Typ | Význam |
|---|---|---|
| `code` | string | generované `NOB-…` |
| `status` | enum | `PENDING`, `SENT`, `FAILED`, `SKIPPED` |
| `transactionId` | string | transakcia, v ktorej prechod vznikol |
| `entityId` | string | root dokument (pri sub-workflow parent dokument) |
| `workflowId` | string | workflow prechodu |
| `profile` | string | kód profilu, ktorý matchol |
| `grouping` | string | použité zoskupenie |
| `outcome` | enum | `SUCCESS` / `FAILURE` |
| `action` | string | prvá akcia skupiny |
| `sourceState` | string | prvý zdrojový stav |
| `targetState` | string | posledný cieľový stav |
| `errorCode` | string | kód prvej chyby |
| `errorMessage` | string | text prvej chyby |
| `attemptCount` | int32 | počet zoskupených prechodov |
| `recipients` | array<string> | vyriešené e-mailové adresy |
| `subject` | string | vyrenderovaný predmet |
| `text` | string | vyrenderované telo |
| `payload` | object | sanitizovaný snapshot prechodov, pôvodnej entity (`original`) a polí |
| `created` | string | ISO-8601 čas vytvorenia |
| `sent` | string | ISO-8601 čas odoslania |
| `deliveryError` | string | posledná chyba doručenia |

### 6.2 Význam statusov

| Status | Kedy vzniká | Kto ho nastaví |
|---|---|---|
| `PENDING` | pri zápise outboxu | collector |
| `SENT` | e-mail bol odovzdaný `MailService` | dispatcher |
| `SKIPPED` | profil nemá príjemcov alebo nie je `MailService` | dispatcher |
| `FAILED` | doručenie zlyhalo | dispatcher |

`outcome` je výsledok workflow prechodu, `status` je výsledok doručenia. Preto môže existovať `outcome=SUCCESS` a `status=SKIPPED`.

### 6.3 Obsah `payload`

`payload` obsahuje sanitizovanú kópiu toho, čo collector vyzbieral. Nikdy neobsahuje živé `MapExt`/`ListExt` referencie.

```json
{
  "transitions": [
    {
      "transactionId": "8f4c1d7e-3f6a-4a0e-9d4f-1d2f6a7b8c90",
      "documentId": "ABS-26-00000101",
      "entityId": "ABS-26-00000101",
      "repository": "absence",
      "classType": "ABS",
      "workflowId": "absenceWorkflow",
      "parentWorkflowId": null,
      "subWorkflowId": null,
      "action": "approve",
      "sourceState": "initial",
      "targetState": "approved",
      "outcome": "SUCCESS",
      "errorCode": null,
      "errorMessage": null,
      "directProject": null,
      "pathProjects": [],
      "referencedProjects": [],
      "capturedAt": "2026-11-25T19:01:56.683Z",
      "entity": {
        "code": "ABS-26-00000101",
        "absenceType": "HO",
        "requester": "sd-sdgmember",
        "approvers": [],
        "timeFrom": "2026-11-27T08:30:00",
        "timeTo": "2026-11-27T17:30:00",
        "workingDays": 1,
        "workflow": {
          "state": {
            "code": "approved"
          }
        }
      },
      "originalEntity": {
        "code": "ABS-26-00000101",
        "absenceType": "HO",
        "requester": "sd-sdgmember",
        "approvers": [],
        "timeFrom": "2026-11-27T08:30:00",
        "timeTo": "2026-11-27T17:30:00",
        "workingDays": 1,
        "workflow": {
          "state": {
            "code": "initial"
          }
        }
      },
      "fields": {},
      "changedFields": {},
      "recipients": [],
      "tags": [],
      "notes": []
    }
  ],
  "original": {
    "code": "ABS-26-00000101",
    "absenceType": "HO",
    "requester": "sd-sdgmember",
    "workflow": {
      "state": {
        "code": "initial"
      }
    }
  },
  "fields": {},
  "changedFields": {},
  "tags": [],
  "notes": []
}
```

`payload.original` je pôvodná entita prvého prechodu v skupine, ktorý mal dostupný original. Pri každom prechode je plná pôvodná entita aj v `transitions[].originalEntity`.

Prázdne mapy/listy môžu byť v JSON serializácii vynechané podľa nastavenia serializéra.

---

## 7. Matching profilov

Profil sa aplikuje, len ak sedia **všetky** nastavené filtre:

1. `workflowIds` – prázdne alebo `*` znamená všetko. Pri sub-workflow sa kontroluje aj `parentWorkflowId`.
2. `classTypes` – prázdne alebo `*` znamená všetko.
3. `repositories` – prázdne alebo `*` znamená všetko.
4. `project` – ak je vyplnený, dokument musí patriť do projektu.

Profily sa radia podľa `priority` zostupne. Ak profil matchne a má `stopOnMatch=true`, nižšie profily sa už nevyhodnocujú.

Wildcard je iba hodnota `*` (celá položka zoznamu). Prefixové ani suffixové vzory ako `brq*` sa nepodporujú; pre obmedzenie na BRQ treba uviesť konkrétne workflow id alebo class type.

### 7.1 Projektový matching

Priorita zdrojov projektu:

1. `projectFields` z profilu, inak default `parentProject`, `project`, `controllingProject`.
2. Pre projektové položky sa berie aj `path[]` – záznamy s `classType=PRJ`.
3. Pre requesty sa cieľový projekt dohľadá cez `projectRepository` a jeho `path` (kvôli potomkom).

Pravidlá:

| Situácia | Výsledok |
|---|---|
| Profil bez `project` | globálny profil, matchne všetko |
| Dokument bez projektu + profil s `project` | nematchne |
| Dokument priamo v projekte | matchne |
| Dokument v podprojekte + `includeSubProjects=false` | nematchne |
| Dokument v podprojekte + `includeSubProjects=true` | matchne |
| ISO dokument bez projektovej väzby | dostane len globálne profily |

### 7.2 Dedupe a grouping

Deduplikačný kľúč je:

```text
transactionId + entityId + workflowId + subWorkflowId + action + sourceState + targetState + outcome
```

`grouping` rozhoduje, koľko outbox záznamov z matchnutých prechodov vznikne:

| Grouping | Kľúč skupiny | Typické použitie |
|---|---|---|
| `PER_TRANSACTION` | profil + transakcia | jeden request = jeden záznam |
| `PER_DOCUMENT` | profil + root dokument | parent + sub-workflow do jedného záznamu |
| `PER_PROFILE` | profil | všetky dokumenty v transakcii do jedného záznamu |
| `DIGEST` | profil + transakcia | pripravené pre budúce dávkové zhrnutie |

Poznámka: `DIGEST` je v aktuálnej implementácii správa ako `PER_TRANSACTION`; nejde o časové okno cez viac requestov.

---

## 8. Úspech, zlyhanie a commit

Rozhodujúce je, čo je v `entityManager.lastTransactionError` **v čase zatvorenia execution scope**:

| Stav pri close | Výsledok pre nepotvrdené prechody |
|---|---|
| `lastTransactionError == null` | `SUCCESS` |
| `lastTransactionError != null` | `FAILURE` + `errorCode`/`errorMessage` |

Dôležité dôsledky:

- Ak `apply()` prešlo, ale commit zlyhal, výsledok je **FAILURE**, nie SUCCESS.
- Ak akcia vôbec neexistovala (`WF_ACTION_UNAVAILABLE`), vznikne `FAILURE` záznam aj bez zmeny stavu.
- Ak sa workflow nepodarilo začať (`WF_START_UNAVAILABLE`), vznikne `FAILURE` záznam s akciou `start`.
- Zamietnutý prechod je `FAILURE` vždy, aj keby okolitá transakcia neskôr commitla.
- Viac failure hookov pre ten istý prechod sa deduplikuje – nevzniknú dva záznamy.

### 8.1 Error kódy

`errorCode` sa berie z `FrameworkException.code`, napr.:

- `WorkflowExceptions.WF_ACTION_UNAVAILABLE`
- `WorkflowExceptions.WF_STATE_UNAVAILABLE`
- `WorkflowExceptions.WF_START_UNAVAILABLE`

Pre výnimky mimo `FrameworkException` sa použije simple name triedy (napr. `RuntimeException`).

---

## 9. Snapshot a bezpečnosť

`snapshot()` a `payload` sú hlboké kópie plain máp. `snapshot()` používa default limity (200 polí / 2000 znakov), `payload` pri zápise používa limity z matchnutého profilu (`maxFields`, `maxValueLength`).

Collector pri každom prechode ukladá aj **pôvodnú podobu entity** z `ctx.originalValueMap` (fallback `ctx.original`) ako `originalEntity`. Pri create je prázdna. Vďaka tomu vidíš v notifikácii starú aj novú hodnotu a vieš lepšie vyhodnotiť zosumarizované dáta:

- `payload.transitions[].entity` – stav po prechode,
- `payload.transitions[].originalEntity` – stav pred prechodom,
- `payload.original` – pôvodná entita prvého prechodu v skupine (convenience pre jednoduché prípady).

Sanitizácia platí rovnako pre `entity`, `originalEntity` aj `original`:

- `MapExt`/`ListExt` sa rekurzívne prevedú na `LinkedHashMap`/`ArrayList`,
- cykly sa zachytia ako `<cycle>`,
- `Date`, `Calendar`, `Temporal` sa prevedú na string,
- `Enum` sa prevedie na `name()`,
- stringy sa orežú na `maxValueLength`,
- počet polí sa oreže na `maxFields`,
- hĺbka rekurzie je limitovaná.

Tým sa zabráni tomu, aby sa do outboxu dostali živé referencie alebo nekonečné štruktúry.

### 9.1 Ochrana proti rekurzii

Collector ignoruje:

- zmeny v repozitároch, ktorých názov začína na `notification` (teda aj `notificationProfile` a `notificationOutbox`),
- zmeny, ktoré bežia pod notifikačným používateľom.

Notifikačný používateľ je JVM property:

```bash
-Dnotification.collector.user=system-notification
```

Default je `system-notification`.

---

## 10. Asynchrónne doručenie

Outbox zapisuje collector, ale e-maily odosiela `NotificationOutboxDispatcher`.

### 10.1 Kedy sa dispatcher spustí

- po zápise outboxu cez `kick()` – asynchrónne, v daemon vlákne,
- periodicky cez cron, default `0/30 * * * * ?`.

### 10.2 Nastavenia

| Property | Default | Význam |
|---|---|---|
| `notification.mail.from` | `noreply@example.com` | From adresa |
| `notification.outbox.cron` | `0/30 * * * * ?` | cron pre doručenie |
| `notification.outbox.batch` | `50` | max záznamov na jeden beh |
| `notification.collector.mode` | `default` | `default` = funkčný collector, `none` = no-op |

### 10.3 Príjemcovia

Príjemcovia sa skladajú z:

1. `profile.recipients`,
2. `profile.recipientFields` (hodnoty z entity snapshotu),
3. `collector.addRecipient(...)`.

Hodnota, ktorá obsahuje `@`, sa berie ako e-mail. Inak sa skúsi nájsť používateľ podľa kódu alebo loginu a použiť jeho e-mail.

Ak výsledný zoznam príjemcov zostane prázdny, dispatcher záznam označí ako `SKIPPED`. Záznam v outboxe zostáva dostupný na diagnostiku.

---

## 11. REST a perzistencia

### 11.1 Endpointy

| Endpoint | Metódy | Poznámka |
|---|---|---|
| `/common/notification-profile/` | GET, POST, PUT/POST update | write je povolený; `code` sa pri create neposiela |
| `/common/notification-outbox/` | GET | read-only; write je vypnutý |

### 11.2 Kolekcie

| Kolekcia | Účel |
|---|---|
| `global.common.notificationProfile` | profily |
| `global.common.notificationOutbox` | záznamy o prechodoch a doručení |

### 11.3 Overenie outboxu

```bash
BASE="${BASE:?set BASE, e.g. http://localhost:8060/gko/svc}"
TOKEN="${TOKEN:?set TOKEN first}"

curl -sS -G "$BASE/common/notification-outbox/" \
  --data-urlencode 'eq(profile,NPR-1234567890abcdef)' \
  -H "Authorization: Bearer $TOKEN"
```

Podľa potreby možno filtrovať aj `entityId`, `outcome` alebo `status`:

```bash
curl -sS -G "$BASE/common/notification-outbox/" \
  --data-urlencode 'eq(entityId,ABS-26-00000101)' \
  --data-urlencode 'eq(outcome,FAILURE)' \
  -H "Authorization: Bearer $TOKEN"
```

---

## 12. Aktivácia

Zber je defaultne zapnutý (`notification.collector.mode=default`). Netreba meniť konfiguráciu aplikácie – stačí vytvoriť profil.

Postup:

1. Vytvor `NotificationProfile` s `workflowIds`, `classTypes` alebo `repositories`.
2. Ak chceš obmedziť projekt, nastav `project` a prípadne `includeSubProjects`.
3. Ak chceš e-maily, nastav `recipients` alebo `recipientFields`.
4. Prechody sa začnú zapisovať do outboxu pri najbližšom requeste.

Príklad pre všetky BRQ workflowy je v kapitole [5.3](#53-príklad-create-requestu).

### 12.1 Vypnutie

```text
-Dnotification.collector.mode=none
```

V tomto režime je aktívny `NoOpDocumentNotificationCollector` a nič sa nezbiera.

---

## 13. Príklady (Examples)

### 13.1 Reakcia na zmenu poľa počas `initial.update`

Cieľ: keď je absencia v stave `initial` a používateľ zmení pole `name`, doplniť do notifikácie custom informáciu.

Použi **action rule na `initial.update`**, nie `inputRule`:

- `inputRule` sa spúšťa pri každom inpute vrátane create,
- action rule sa spustí len pri konkrétnom prechode `update` v stave `initial`,
- action rule beží pred `persistWorkflow()` a pred `onTransitionApplied(...)`, takže collector už vidí doplnené dáta.

#### 13.1.1 Inject collectora

V triede workflow (napr. `AbsenceWorkflow`):

```groovy
import com.gratex.bl.interfaces.notification.DocumentNotificationCollector

@Autowired(required = false)
DocumentNotificationCollector documentNotificationCollector
```

#### 13.1.2 Action rule

V `AbsenceWorkflow.init()` pri existujúcej `update` akcii v stave `initial` doplň `.rule(...)`:

```groovy
def updateAction = action()
        .internal()
        .model(absenceModel.model)
        .allow(['@requester', '@approver', 'pm#office'])
        .name('Update')
        .description('Update in the initial state')
        .rule(function('notifyNameChange')
                .name('Notify Name Change')
                .description('Adds the changed name to the notification payload'), ctx -> {
            if (!ctx.isChanged('name'))
                return

            DocumentNotificationCollector collector = documentNotificationCollector
            if (collector == null || !collector.isActive())
                return

            Object newName = ctx.valueMap.get('name')
            collector.addChangedField('name', newName)
            collector.addNote("Name changed to ${newName}")
            collector.addTag('name-changed')
        })
```

Následne v `initial.actions` použi `update: updateAction`.

#### 13.1.3 Kam sa dáta zapíšu

| Volanie v rule | Kde to nájdeš v outboxe |
|---|---|
| `addChangedField('name', value)` | `payload.transitions[].changedFields.name`, `payload.changedFields.name` |
| `addField('customKey', value)` | `payload.transitions[].fields.customKey`, `payload.fields.customKey` |
| `addNote('text')` | `payload.transitions[].notes`, `payload.notes` |
| `addTag('tag')` | `payload.transitions[].tags`, `payload.tags` |
| `addRecipient('user alebo email')` | `recipients` v outboxe; ovplyvní doručenie |
| `put('key', value)` / `get('key')` | iba interný stav collectora počas requestu; nie je v outbox `payload` |
| – (automaticky) | `payload.transitions[].originalEntity`, `payload.original` |

#### 13.1.4 Dôležité upozornenia

- V aktuálnom `AbsenceModel` pole `name` nie je. Ak ho nemáš vo svojej verzii, nahraď `'name'` za reálne pole (napr. `'commentNote'`) alebo `name` najprv doplň do modelu.
- `ctx.isChanged('name')` porovnáva aktuálnu hodnotu s pôvodnou hodnotou entity. Collector už pôvodnú entitu ukladá automaticky do `originalEntity` / `payload.original`, takže rule ju nemusí kopírovať. Ak potrebuješ starú hodnotu pre vlastnú poznámku, použi `ctx.originalValueMap?.get('name')`.
- Custom polia (`addField`, `addChangedField`, `addNote`, `addTag`) sú v outbox `payload`. Predvolený e-mailový `textTemplate` ich automaticky nezobrazí, pretože pozná len pevné placeholdery (`${outcome}`, `${action}`, `${sourceState}`, `${targetState}`, `${entityId}`, `${workflowId}`, `${profile}`, `${profileName}`, `${errorCode}`). Ak ich chceš aj v tele e-mailu, treba doplniť renderovanie custom polí v `AbstractDocumentNotificationCollector.buildRecord`.
- Rule nesmie rozhodovať o `SUCCESS`/`FAILURE`; iba dopĺňa dáta. O výsledku rozhoduje transakcia a workflow hooky.

---

## 14. Testovanie a logy

### 14.1 Unit testy

`shared/gko-common/src/test/groovy/com/gratex/bl/gko/notification/NotificationSupportTest.groovy` overuje:

- wildcard matching,
- sanitizáciu a limity snapshotu,
- extrakciu error kódu,
- projektový matching a `includeSubProjects`,
- dedupe kľúč pre sub-workflow,
- grouping parent + sub-workflow do jedného záznamu,
- `SUCCESS`/`FAILURE` rozhodnutie podľa `lastTransactionError`,
- prítomnosť pôvodnej entity v `originalEntity` a `payload.original`.

### 14.2 Scenario test

`gkov3/bl/src/test/groovy/com/gratex/bl/ai/scenario/AbsenceNotificationWorkflowScenarioTest.groovy`:

1. vytvorí absenciu → `initial`,
2. zmení dokument → stále `initial`,
3. schváli → `approved`,
4. po každom kroku zapíše nové outbox záznamy do adresára.

Default výstup:

```text
gkov3/bl/build/notification-logs/absence-notification-<timestamp>/
├── 01-create-initial.json
├── 02-update-initial.json
├── 03-approve-approved.json
└── summary.json
```

Vlastný adresár:

```bash
NOTIFICATION_LOG_DIR=/tmp/absence-notification \
SLAV3_CLIENT_SECRET="$GKOV3_CLIENT_SECRET" \
TEST_ENVIRONMENT=local \
./gradlew :bl-gko:test \
  --tests "com.gratex.bl.ai.scenario.AbsenceNotificationWorkflowScenarioTest" \
  -I /tmp/kilo/enable-tests.gradle
```

`/tmp/kilo/enable-tests.gradle` je init script, ktorý zruší globálny exclude testov. Repozitár má v `build.gradle` nastavené `test { exclude '**/*' }`, takže bez neho sa test nespustí. Obsah init scriptu:

```groovy
import org.gradle.api.tasks.testing.Test

gradle.projectsEvaluated {
    allprojects {
        tasks.withType(Test).configureEach {
            setExcludes([])
        }
    }
}
```

---

## 15. Obmedzenia a poznámky

- `DIGEST` zatiaľ nezlučuje záznamy z viacerých requestov do časového okna.
- Profil sa vyhodnocuje až pri zatvorení scope, preto zmena profilu počas requestu ovplyvní až ďalší request.
- Outbox sa zapisuje po commite business transakcie. Pri páde aplikácie tesne po commite môže záznam chýbať; voliteľné `_events` markery neboli implementované.
- Dispatcher nemá distribuovaný lock. Pri viacerých replikách môže teoreticky doručiť ten istý `PENDING` záznam viackrát.
- REST permissions sú v `NotificationApplicationContext` nastavené na `ALLOW_ALL`; pred produkčným nasadením ich treba zúžiť.
- `NotificationProfile.code` je generovaný; pri create ho neposielaj, inak validácia odmietne request ako extraneous key.

---

## 16. Cross-references

| Oblasť | Dokument / kód |
|---|---|
| Workflow lifecycle | `shared/spring-boot-libs/core-workflow/src/main/groovy/com/gratex/bl/workflow/CoreWorkflowInstance.groovy` |
| Workflow engine | `shared/spring-boot-libs/core-workflow/src/main/groovy/com/gratex/bl/workflow/CoreWorkflowEngine.groovy` |
| JSON/workflow service | `shared/spring-boot-libs/http-json/src/main/groovy/com/gratex/bl/service/JsonSchemaWorkflowService.groovy` |
| Transaction context | `shared/spring-boot-libs/core/src/main/java/com/gratex/bl/context/CoreTransactionContext.java` |
| Notifikačné modely | `shared/gko-common/src/main/groovy/com/gratex/bl/gko/notification/` |
| GKO primary collector | `gkov3/bl/src/main/groovy/com/gratex/bl/gko/notification/` |
| Testy | `shared/gko-common/src/test/groovy/com/gratex/bl/gko/notification/`, `gkov3/bl/src/test/groovy/com/gratex/bl/ai/scenario/` |
| Absence workflow | `gkov3/bl/src/main/groovy/com/gratex/bl/gko/request/AbsenceWorkflow.groovy` |

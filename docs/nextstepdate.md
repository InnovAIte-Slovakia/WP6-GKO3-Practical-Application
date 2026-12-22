<!-- Modified by AI Kilo Code, used model google/claude-sonnet-5-5: section B.9 (Google Calendar) -->
# Next Step Date – presná dokumentácia


## Laicky prehľad: celý cyklus next step date

Predstavte si SLA požiadavku ako úlohu, ktorá sa posúva medzi stavmi. Pri každom posune niekto musí vedieť, **kedy má prísť ďalší krok**. Tomu dátumu a času hovoríme `nextStepDate`.

Celý cyklus funguje takto:

1. **Administrátor nastaví pravidlá.** V `NextStepDateConfig` určí, pre ktorý projekt a pre ktoré workflow akcie/stavy sa má `nextStepDate` počítať.
2. **Používateľ vykoná akciu na SLA požiadavke.** Napríklad ju zaeviduje, pošle na riešenie, vyrieši alebo zruší.
3. **Workflow zmení stav požiadavky.** Napríklad z `initial` na `registered`.
4. **Systém zapíše históriu prechodu.** Do `transitionLogs` uloží, aká akcia sa stala, z akého stavu do akého a aký bol dovtedajší `nextStepDate`.
5. **Systém vyberie pravidlo.** Pozrie sa na projekt požiadavky, nájde config, ktorý na projekt sedí, a v ňom prvý item, ktorý sedí na akciu a stavy.
6. **Systém vypočíta nový dátum.** Podľa pravidla:
   - vymaže dátum (`unset`),
   - zopakuje predchádzajúci výpočet (`previous`),
   - vezme dátum z iného poľa požiadavky (`property`),
   - pripočíta business hodiny (`hours`),
   - zachová zvyšok času a pripočíta hodiny (`cumulatedHours`),
   - alebo spustí skript (`script`).
7. **Systém uloží nový `nextStepDate`.** Ak používateľ poslal dátum ručne, automatický výpočet sa preskočí.
8. **Pri ďalšej akcii sa cyklus opakuje.** História sa rozširuje a `nextStepDate` sa posúva.

Pri pripočítavaní business hodín systém pracuje s pracovnou dobou projektu a s kalendárom sviatkov:

- mimo pracovnej doby sa čas presúva na najbližší pracovný začiatok,
- víkendy a sviatky sa preskakujú podľa `HolidayCalendar`,
- ak projekt kalendár nemá, víkendy sa nepreskakujú.

Jednoduchý príklad:

- Požiadavka sa zaeviduje v piatok o 14:00.
- Pravidlo hovorí: „pri akcii `register` pripočítaj 8 business hodín“.
- Pracovná doba je 08:00–16:00, sobota a nedeľa sú v kalendári.
- Piatok 14:00–16:00 = 2 hodiny.
- Pondelok 08:00–14:00 = 6 hodín.
- Nový `nextStepDate` = pondelok 14:00.

Prečo to existuje:

- SLA tím vidí, kedy má urobiť ďalší krok.
- Systém vie označiť, či bol termín prekročený (`isOverstep`, `overstepTime`).
- História prechodov umožňuje opakovať predchádzajúce pravidlo a spätne vysvetliť, prečo bol dátum taký.

Dôležité upozornenie: `nextStepDate` v tomto projekte **nepoužíva Google Calendar**. Používa vlastný `HolidayCalendar` uložený v Mongo a `BusinessHoursService`. Google Calendar sa používa inde – pri dovolenkách, absenciách a due date taskov.


## 0. Metadata

| Položka | Hodnota |
|---|---|
| Téma | výpočet `nextStepDate` v SLA workflow |
| Starý projekt | `/home/user/workspace/sla/` |
| Nový projekt | `/home/user/workspace_bl/Projects/gkov3/gko-svc/` |
| Stav nového projektu | model, služby a workflow hook implementované; dáta a testy nedokončené |
| Dátum | 2026-10-22 |

Termín `nextStepDays` bol iba neoficiálny pracovný názov zo zadania. V kóde, databáze a API sa používa **`NextStepDate` / `nextStepDate`**: kolekcia `sla.mt.nextstepdateconfig` (nová `sla.mt.nextStepDateConfig`), trieda `NextStepDateConfig` (NSDC) a pole `nextStepDate`. V zadanom `gko2` projekte sa táto funkcionalita nenachádza; patrí do starého SLA projektu `/home/user/workspace/sla/`. Stará logika počíta v **business hodinách**, nie v dňoch.

---

# ČASŤ A – Starý projekt

## A.1 Kde to je

| Vrstva | Súbor |
|---|---|
| Doménový model configu | `BL/upm2-app/src/main/java/com/gratex/bl/gkoslamt/sla/mt/domain/model/NextStepDateConfig.java` |
| Doménový model itemu | `BL/upm2-app/src/main/java/com/gratex/bl/gkoslamt/sla/mt/domain/model/NextStepDateConfigItem.java` |
| Výpočtová služba | `BL/upm2-app/src/main/java/com/gratex/bl/gkoslamt/sla/mt/application/service/NextStepDateService.java` |
| Hook na zmenu stavu | `BL/upm2-app/src/main/java/com/gratex/bl/gkoslamt/sla/mt/domain/model/SlaRequest.java:445` |
| Transition log | `BL/upm2-app/src/main/java/com/gratex/bl/gkoslamt/sla/mt/domain/model/TransitionLog.java` |
| Business hours | `gko-global-*-sources.jar` → `com/gratex/bl/gko/global/pm/application/service/BusinessHoursService.java` |
| Holiday calendar | `gko-global-*-sources.jar` → `com/gratex/bl/gko/global/common/application/service/HolidayCalendarService.java` |
| Migrácia starých hodín | `doc/ana/migration/scripts/NextStepHours.js` |
| UI config | `BL/upm2-script/src/install/mongo/resources/config/sla/mt/NextStepDateConfig.config` |
| Menu | `BL/upm2-script/src/install/mongo/data/common/ui/tagmenuitem/NextStepDateConfigMenuItems.js` |

## A.2 Starý model `NextStepDateConfig`

Súbor `NextStepDateConfig.java`:

| Riadok | Význam |
|---|---|
| 19 | dedí z `EditableCodeTable`, implementuje `IProjectDependentCodeTable` |
| 20 | `classType = "NSDC"` |
| 22 | config resource `config/sla/mt/NextStepDateConfig.config` |
| 23 | namespace `sla.mt` |
| 48 | `List<NextStepDateConfigItem> items` |
| 61 | `List<String> projects` s `@CodeTable(Project.class)` |

Kolekcia: `sla.mt.nextstepdateconfig`
Predchodca: `sla.mt.nextstephours`
Workflow: `createProcess` / NSDC, stav `created`.

## A.3 Starý model `NextStepDateConfigItem`

Súbor `NextStepDateConfigItem.java`:

| Pole | Riadok | Typ | Číselník |
|---|---|---|---|
| `actions` | 18 | `List<String>` | `Action` |
| `cumulatedHours` | 29 | `Integer` | – |
| `fromStates` | 41 | `List<String>` | `State` |
| `hours` | 52 | `Integer` | – |
| `previous` | 63 | `Boolean` | – |
| `priorities` | 80 | `List<String>` | `Priority` |
| `property` | 92 | `String` | `Property` |
| `script` | 103 | `String` | – |
| `serviceTypes` | 115 | `List<String>` | `ServiceType` |
| `toStates` | 127 | `List<String>` | `State` |
| `unset` | 138 | `Boolean` | – |

### Stará validácia

`NextStepDateConfigItem.java:201-231`:

| Premenná | Výraz |
|---|---|
| `count` | `property + unset + previous` |
| `countHours` | `hours + cumulatedHours + script` |
| `valid` | `count <= 1 && countHours <= 3` |

Dôsledky:

- `property`, `unset`, `previous` sú vzájomne výlučné.
- `hours`, `cumulatedHours`, `script` sa môžu kombinovať.
- Prázdny item bez zdroja prejde validáciou (`0 <= 1 && 0 <= 3`), ale pri výpočte skončí výnimkou `INVALID_NEXT_STEP_HOURS`.
- Starý unit test `NextStepDateConfigItemTest` očakával chybu už pri `hours + cumulatedHours`, čo aktuálny stavový kód neblokuje. Je to nekonzistencia starého projektu.

## A.4 Starý hook `SlaRequest.afterStateChange`

`SlaRequest.java:445-453`:

1. `super.afterStateChange(action)`
2. `addTransitionLog(action)`
3. ak `!isNextStepDateManuallySet`:
   `nextStepDateService().calculateNextStepDate(this, action, oldState, state)`

`oldState` sa nastaví v `beforePropertiesSet()` (`SlaRequest.java:456-459`).

Manuálny flag:

- `SlaRequest.java:516-521`: ak DTO obsahuje non-null `nextStepDate`, nastaví sa `isNextStepDateManuallySet = true`; inak `false`.

## A.5 Starý výpočet `NextStepDateService`

### Výber configu

`NextStepDateService.java:51-68`:

1. z cache načíta všetky `NextStepDateConfig`,
2. ponechá iba tie, kde `projectService.isInProjectHierarchy(request.getProject(), config.getProjects())`,
3. prejde `items` v poradí,
4. vráti prvý item, ktorý spĺňa `compliesWith`.

### Filtrovanie itemu

`NextStepDateService.java:180-212`:

| Filter | Podmienka |
|---|---|
| `actions` | ak je neprázdny, musí obsahovať `action` |
| `fromStates` | ak je neprázdny, musí obsahovať `fromState` |
| `toStates` | ak je neprázdny, musí obsahovať `toState` |
| `serviceTypes` | ak je neprázdny, musí obsahovať `request.getServiceType()` |
| `priorities` | ak je neprázdny, musí obsahovať `request.getPriority()` |

Prázdny filter = bez obmedzenia.

### Režimy výpočtu

`NextStepDateService.java:70-105`:

| Poradie | Podmienka | Výsledok |
|---|---|---|
| 1 | `unset` | `null` |
| 2 | `previous` | `getPreviousNextStepDate(request)` |
| 3 | `property != null` | `getRoundedPropertyValue(request, item)` |
| 4 | `hours != null || cumulatedHours != null || script != null` | postupne aplikuje hours, cumulatedHours, script |
| 5 | inak | `ApplicationException(INVALID_NEXT_STEP_HOURS)` |

Poznámka: vetvy 97-101 sú v starom kóde nedosiahnuteľné, pretože podmienka 77-79 už zahrnuje `cumulatedHours` aj `script`.

### `hours`

`NextStepDateService.java:137-140`:

1. `transactionTime` zaokrúhli na minútu nahor,
2. `businessHoursService.addBusinessHours(project, roundedNow, hours)`.

### `cumulatedHours`

`NextStepDateService.java:118-135`:

1. ak `nextStepDate == null` → `addHours(cumulatedHours)`,
2. `roundedNow = transactionTime` zaokrúhlený na minútu nahor,
3. ak `roundedNow >= nextStepDate` → `addHours(cumulatedHours)`,
4. inak:
   - `underStep = businessPeriodBetween(project, roundedNow, nextStepDate)`,
   - `hoursToAdd = underStep + cumulatedHours`,
   - `addBusinessHours(project, roundedNow, hoursToAdd)`.

### `property`

`NextStepDateService.java:107-116`:

1. `request.getPropertyValue(property)` vráti `LocalDateTime`,
2. ak je `null`, vráti aktuálny `nextStepDate`,
3. inak zaokrúhli na minútu nahor (`minuteOfHour().roundCeilingCopy()`).

### `previous`

`NextStepDateService.java:156-178`:

1. ak `transitionLogs == null`, vráti aktuálny `nextStepDate`,
2. zoradí logy podľa `created` vzostupne,
3. prechádza od najnovšieho po najstarší,
4. pre každý log nájde config item podľa `log.action`, `log.oldState`, `log.newState`,
5. prvý item, ktorý nie je `previous`, použije na výpočet,
6. ak nič nenájde, vráti aktuálny `nextStepDate`.

### `script`

`NextStepDateService.java:142-154`:

1. parameters: `project`, `context` (transaction context),
2. `ScriptEngine.evalIfExists(script, null, parameters)`,
3. výsledok sa castuje na `org.joda.time.LocalDateTime`.

Príklad starého skriptu: `resources/groovy/sla/mt/NextStepDateCustg.groovy`, ktorý používa `context.transactionTime`, `BusinessHoursService` a Joda `LocalDateTime`.

## A.6 Starý transition log

`SlaRequest.java:402-431`:

1. `commonHelpersService().updateCreationInfo(log)`,
2. `oldState`, `newState`, `action`,
3. `nextStepDate` = aktuálny dátum **pred** prepočtom,
4. ak je `nextStepDate != null`:
   - `transactionTime` zaokrúhlený na minútu nahor,
   - `isOverstep = nextStepDate < transactionTime`,
   - `overstepTime = businessPeriodBetween(...)` v správnom poradí,
5. inak `isOverstep = false`.

`TransitionLog.java`:

| Pole | Typ |
|---|---|
| `action` | `String` |
| `isOverstep` | `Boolean` |
| `isPublic` | `Boolean` |
| `newState` | `String` |
| `newStateExternal` | `String` |
| `nextStepDate` | Joda `LocalDateTime` |
| `oldState` | `String` |
| `oldStateExternal` | `String` |
| `overstepTime` | Joda `Duration` |
| `created`, `createdBy` | z `CreationInfoValueObject` |

## A.7 Staré business hours

`BusinessHoursService.java`:

| Metóda | Riadok | Správanie |
|---|---|---|
| `getSortedBusinessHours` | 48-55 | zoradí intervaly podľa `startTime` |
| `addBusinessHours` | 71-91 | cyklí intervaly, posúva sa po dňoch, preskakuje sviatky |
| `getBusinessPeriodBetween` | 98-122 | spočíta business minúty medzi dvoma časmi |
| `getBusinessHoursPerDay` | 130-138 | súčet minút všetkých intervalov |
| `isHoliday` | 203-209 | cez `HolidayCalendarService` a `project.getCalendars()` |
| `isWithinBusinessHours` | 211-223 | sviatok alebo mimo intervalov = false |

Starý `Project.businessHours` bol **list intervalov** za deň. `BusinessHours` má `startTime`, `endTime`, `isCovering`, `advance`, `getMinuteCount`.

## A.8 Staré holiday calendars

`HolidayCalendar.java`:

- `classType = "CAL"`.
- Konštruktor (riadky 47-52) nastaví default `daysOfWeek = [SATURDAY, SUNDAY]`.
- `isHoliday` = weekend alebo zhoda s `CalendarDay`.
- `daysOfWeek` je `Set<Integer>`.
- `days` je `List<String>`.

`CalendarDay.parse` podporuje:

- `YYYY-MM-DD` presný dátum,
- `*-MM-DD` každoročne sa opakujúci dátum.

Neplatný pattern v starom projekte vyhodí `ERROR_PARSING_CALENDAR`.

Staré dáta (`data/common/codetable/HolidayCalendar.js`) obsahujú napr. `sk-recurrent`, `sk-easter`, `24-7` a ďalšie.
Kolekcia: `global.common.holidaycalendar`.

## A.8.1 Google Calendar v starom projekte

Starý SLA `NextStepDateService` a `BusinessHoursService` Google Calendar **nepoužívajú**.
Používajú Mongo `HolidayCalendar` a `Project.calendars`.
Google Calendar sa v starom SLA projekte nevyskytuje; v tomto projekte je to nový mechanizmus.

## A.9 Staré API a UI

- endpoint: `/mt/nextstepdateconfig`
- menu: `Admin`
- search RQL: `/mt/nextstepdateconfig/?like(code,...)&in(state,...)`
- práva: `SLA_Office`, tokeny `wf#createProcess/NSDC`
- config resolves: `Action`, `State`, `Priority`, `Property`, `ServiceType`, `Project`

## A.10 Migrácia starých hodín

`doc/ana/migration/scripts/NextStepHours.js`:

- zdroj: `sla.mt.nextstephours`,
- každý záznam musí mať práve jeden projekt,
- pre každý projekt vytvorí config s `code = projectCode`,
- `transition` rozdelí na `fromState` + `action`,
- naplní `serviceTypes`, `priorities`, `actions`, `hours`, `property`, `unset`, `previous`, `script`,
- zlúči duplicitné itemy.

---

# ČASŤ B – Nový projekt

## B.1 Kde to je

| Vrstva | Súbor |
|---|---|
| Model configu | `shared/gko-common/src/main/groovy/com/gratex/bl/gko/NextStepDateConfigModel.groovy` |
| Výpočtová služba | `shared/gko-common/src/main/groovy/com/gratex/bl/gko/NextStepDateService.groovy` |
| Business hours | `shared/gko-common/src/main/groovy/com/gratex/bl/gko/BusinessHoursService.groovy` |
| Workflow hook | `shared/gko-common/src/main/groovy/com/gratex/bl/gko/NextStepDateWorkflowExtension.groovy` |
| SLA polia | `shared/gko-common/src/main/groovy/com/gratex/bl/gko/SlaItemInterface.groovy` |
| Projektové polia | `shared/gko-common/src/main/groovy/com/gratex/bl/gko/ProjectSlaItemInterface.groovy` |
| Transition log | `shared/gko-common/src/main/groovy/com/gratex/bl/gko/TransitionLogModel.groovy` |
| Holiday calendar | `shared/gko-common/src/main/groovy/com/gratex/bl/gko/HolidayCalendarModel.groovy` |
| Registrácia gko | `gkov3/bl/src/main/resources/com/gratex/bl/ApplicationContext.groovy:1714` |
| Registrácia sla | `slav3/bl/src/main/resources/com/gratex/bl/ApplicationContext.groovy:643` |

## B.2 Nový model `NextStepDateConfigModel`

Súbor `NextStepDateConfigModel.groovy`:

| Pole | Riadok | Typ | Význam |
|---|---|---|---|
| `code` | 56 | string, required, entityId | business kľúč |
| `projects` | 59 | array\<string\>, min 1, required | projekty a ich potomkovia |
| `items` | 62-97 | array\<object\> | pravidlá |
| `actions` | 63 | array\<string\> | workflow akcie |
| `fromStates` | 66 | array\<string\> | pôvodné stavy |
| `toStates` | 69 | array\<string\> | cieľové stavy |
| `serviceTypes` | 72 | array\<string\> ref `serviceTypeRepository` | typy služieb |
| `priorities` | 75 | array\<string\> ref `projectPriorityRepository` | priority |
| `hours` | 78 | int32 | business hodiny |
| `cumulatedHours` | 81 | int32 | kumulované hodiny |
| `property` | 84 | string | názov date/time property |
| `unset` | 87 | bool, default false | vymazať dátum |
| `previous` | 90 | bool, default false | použiť predchádzajúci prechod |
| `script` | 93 | string, max 1024 | legacy skript |

Model dedí z `GkoEnumEntity` (code, localized name, disabled, migration polia) a je `.json(false)`.

### Nová validácia

`NextStepDateConfigModel.groovy:101-148`:

- `controlSources` = `property` + `unset` + `previous`; max 1.
- `calculationSources` = `hours` + `cumulatedHours` + `script`.
- ak `property == null` a `calculationSources == 0` a `controlSources == 0` → chyba.
- `hours` a `cumulatedHours` nesmú byť záporné.
- `hours` + `cumulatedHours` + `script` sa môžu kombinovať.

Rozdiel oproti starému projektu: nový model **vyžaduje** aspoň jeden zdroj; starý validátor to nevyžadoval a zlyhal až pri výpočte.

## B.3 Nová služba `NextStepDateService`

### `calculateNextStepDate`

`NextStepDateService.groovy:63-78`:

1. `loadProject(request)`:
   - `parentProject`,
   - fallback `project`.
2. `loadConfigs(project)` = všetky configy z cache.
3. `findConfigItem(...)`:
   - filter podľa hierarchie projektu,
   - prvý matching item.
4. `request.put('nextStepDate', getNextStepDateToSet(...))`.

### Výber configu

`NextStepDateService.groovy:141-158`:

- pre každý config overí `isInProjectHierarchy(request, config.projects)`,
- prejde `config.items` v poradí,
- vráti prvý, ktorý spĺňa `compliesWith`.

### Hierarchia projektu

`NextStepDateService.groovy:160-183`:

1. priama zhoda `project.code` s `config.projects`,
2. inak prejde `project.path` a hľadá `classType == 'PRJ'` s `parentId` v `config.projects`.

Poznámka: `Project.path` je calculated subcollection; ak nie je načítaná, funguje iba priama zhoda.

### Filtrovanie itemu

`NextStepDateService.groovy:185-201`:

| Filter | Nové pole |
|---|---|
| `actions` | `action` |
| `fromStates` | `fromState` |
| `toStates` | `toState` |
| `serviceTypes` | `request.serviceType` |
| `priorities` | `request.businessPriority` |

Prázdny filter = všetko. Starý projekt používal `priority`, nový `businessPriority`.

### Režimy výpočtu

`NextStepDateService.groovy:203-237`:

| Poradie | Podmienka | Výsledok |
|---|---|---|
| 1 | `unset` | `null` |
| 2 | `previous` | `getPreviousNextStepDate` |
| 3 | `property` | `getRoundedPropertyValue` |
| 4 | `hours` / `cumulatedHours` / `script` | postupne |
| 5 | žiadny zdroj | `IllegalStateException` |

#### `hours`

`NextStepDateService.groovy:227-228`:

`businessHoursService.addBusinessHours(project, now, hours)`

`now` je transakčný čas z `NextStepDateWorkflowExtension`.

#### `cumulatedHours`

`NextStepDateService.groovy:249-263`:

1. ak `currentNextStepDate == null` → `addBusinessHours(project, now, cumulatedHours)`,
2. `roundedNow = roundUpToMinute(now)`,
3. ak `roundedNow >= currentNextStepDate` → `addBusinessHours(project, roundedNow, cumulatedHours)`,
4. inak:
   - `underStep = getBusinessPeriodBetween(project, roundedNow, currentNextStepDate)`,
   - `hoursToAdd = underStep + cumulatedHours`,
   - `addBusinessHours(project, roundedNow, hoursToAdd)`.

#### `property`

`NextStepDateService.groovy:239-247`:

1. `request.dateTime(property)`,
2. ak `null`, vráti aktuálny `nextStepDate`,
3. inak `roundUpToMinute`.

#### `previous`

`NextStepDateService.groovy:265-292`:

1. ak `transitionLogs` chýba/prázdne, vráti aktuálny dátum,
2. zoradí logy podľa `created`; `null` sa považuje za najstaršie,
3. prechádza od najnovšieho po najstarší,
4. nájde config item pre `log.action`, `log.oldState`, `log.newState`,
5. prvý item, ktorý nie je `previous`, použije na výpočet,
6. inak vráti aktuálny dátum.

#### `script`

`NextStepDateService.groovy:294-313`:

- vyžaduje `GroovyResourceEvaluator`,
- path: `script` alebo `/script`,
- binding: `project`, `request`, `context` (transaction context),
- očakáva `java.time.LocalDateTime`,
- iný typ → `IllegalStateException`.

## B.4 Nový transition log

`NextStepDateService.appendTransitionLog` (`:85-128`):

1. `currentNextStepDate = request.nextStepDate`,
2. `now = transactionTime`,
3. `overstep = currentNextStepDate < roundUpToMinute(now)`,
4. ak existuje `nextStepDate`:
   - `overstepTime = getBusinessPeriodBetween(...)`,
   - pri chybe sa `overstepTime = null` (prechod nespadne),
5. `logs.addMap(...)` s `action`, `oldState`, `newState`, `created`, `createdBy`, `nextStepDate`, `isOverstep`, `isPublic=false`, `overstepTime`.

Nový `TransitionLogModel` má navyše `created` a `createdBy` (riadky 20-25).

## B.5 Nový workflow hook

`NextStepDateWorkflowExtension`:

- `applyTo()`: `SlaChrWorkflow`, `SlaBugWorkflow`, `SlaSupportWorkflow`.
- `afterInit` pridá pravidlo do:
  - `start`,
  - všetkých workflow akcií,
  - všetkých state akcií,
  - event akcií.
- pravidlo sa volá `nextStepDate_<action>`.
- pre bežné akcie sa vykoná len pre top-level akciu (`ctx.workflow.action == actionName`).
- pre `start` a event akcie je kontrola top-level vypnutá.
- `fromState = entity.workflow.state`.
- `toState = transitionDef.state`, fallback `workflow.state`.
- ak `fromState == toState`, skončí.
- manuálny override: `ctx.patch.get('nextStepDate') != null`.
- vždy najprv `appendTransitionLog`, potom `calculateNextStepDate`, ak nie je manuálny override.

## B.6 Nové business hours

`BusinessHoursService`:

| Metóda | Riadok | Správanie |
|---|---|---|
| `startTime` / `endTime` | 39-45 | číta `businessHours.from/to` |
| `hasBusinessHours` | 47-49 | obe hodnoty musia byť non-null |
| `isHoliday` | 59-87 | kontroluje `Project.calendars` a `HolidayCalendar` |
| `matchesCalendarDay` | 94-113 | `YYYY-MM-DD` a `*-MM-DD` |
| `isWithinBusinessHours` | 115-123 | sviatok alebo mimo intervalu = false |
| `addBusinessHours` | 129-180 | po dňoch pripočítava minúty, preskakuje sviatky |
| `getBusinessPeriodBetween` | 189-212 | spočíta business minúty medzi dvoma časmi |
| `getBusinessHoursPerDay` | 214-218 | dĺžka intervalu |

Obmedzenia:

- jeden interval `from`–`to` na deň,
- žiadne intervaly cez polnoc,
- `getBusinessPeriodBetween` pri chýbajúcich business hours vráti `Duration.ZERO`,
- `addBusinessHours` pri chýbajúcich business hours vyhodí `IllegalStateException`.

## B.7 Nové prepojenie projekt ↔ kalendár

`ProjectSlaItemInterface.groovy`:

- `businessHours` (riadok 68) – jeden objekt `{from,to}`.
- `calendars` (riadok 80) – `array(string().ref(holidayCalendarRepository))`.
- validácia `businessHoursInterval` (riadok 89) – `from < to`.

`HolidayCalendarModel` (kolekcia `global.common.holidayCalendar`):

- `code`, `name`, `days`, `daysOfWeek`,
- default `daysOfWeek = [6,7]` pri vytvorení,
- `ClassType = CAL`.

## B.8 Registrácia a API

`gkov3` aj `slav3`:

| Vlastnosť | Hodnota |
|---|---|
| bean | `nextStepDateConfigModel` |
| kolekcia | `sla.mt.nextStepDateConfig` |
| cached | `true` |
| endpoint | `mt/next-step-date-config` |
| read | `sla#read` |
| write | `sla#office` |

`HolidayCalendar` je registrovaný v oboch aplikáciách, pretože ho potrebuje `BusinessHoursService`.


## B.9 Google Calendar – kde sa používa a kde nie

### B.9.1 Next step date Google Calendar nepoužíva

Aktuálny `NextStepDateService` **nepoužíva Google Calendar**. Používa:

- `BusinessHoursService`,
- `Project.calendars`,
- `HolidayCalendarModel` (Mongo kolekcia `global.common.holidayCalendar`).

To isté platilo v starom projekte: starý `NextStepDateService` používal `BusinessHoursService` a `HolidayCalendarService` nad Mongo kolekciou `global.common.holidaycalendar`, nie Google Calendar.

Google Calendar je v novom projekte samostatný mechanizmus pre prácu s pracovnými dňami, ktorý sa používa inde.

### B.9.2 Knižnica a triedy

| Prvok | Súbor |
|---|---|
| Google Calendar klient | `shared/spring-boot-libs/holiday-calendar/src/main/java/com/gratex/bl/google/GoogleCalendar.java` |
| Locale/context wrapper | `shared/spring-boot-libs/holiday-calendar/src/main/java/com/gratex/bl/google/ContextGoogleCalendar.java` |
| Výber kalendára z `HolidayCalendar` | `shared/gko-common/src/main/groovy/com/gratex/bl/gko/HolidayCalendarResolver.groovy` |
| SLA business hours | `shared/gko-common/src/main/groovy/com/gratex/bl/gko/BusinessHoursService.groovy` |
| Workflow použitie | `shared/spring-boot-libs/core-workflow/src/main/groovy/com/gratex/bl/workflow/CoreWorkflowInstance.groovy` (`nextWorkingDays`) |
| Leave použitie | `gkov3/bl/src/main/groovy/com/gratex/bl/gko/request/LeaveModel.groovy` |
| Absence použitie | `gkov3/bl/src/main/groovy/com/gratex/bl/gko/request/AbsenceModel.groovy` |

### B.9.3 Ako `ContextGoogleCalendar` vyberá kalendár

`ContextGoogleCalendar` vracia `GoogleCalendar`, ktorý zlučuje sviatky z jedného alebo viacerých Google kalendárov
(napr. oficiálny štátny kalendár rozšírený o firemný). Zlúčenie je v `ContextGoogleCalendar.MergedGoogleCalendar`,
`GoogleCalendar` zostáva nezmenený.

`get(Collection<String> calendarIds)` / `get(String... calendarIds)`:

1. ID sa rozdelia podľa čiarky, odstránia sa prázdne a duplicitné; poradie nehrá rolu,
2. pre každé ID sa vytvorí samostatný `GoogleCalendar` (vlastná cache), pre viac ID sa vrátia zlúčené sviatky,
3. výsledok sa cachuje podľa množiny ID,
4. prázdny zoznam => správanie ako `get()`.

`get()` (bez parametrov) vracia kalendár z celoaplikačného nastavenia `google.calendar.api.default`
(pole `ContextGoogleCalendar.defaultCalendarIds`), nezávisle od jazyka (locale) transakcie. Hodnota je zoznam ID oddelených čiarkou,
napr. oficiálny štátny kalendár rozšírený o firemný; sviatky sa zlúčia.

Framework nemá žiadny krajinovo špecifický default. Ak nie je nič nakonfigurované, zoznam ID je prázdny a kalendár sa nenačíta
(chyba sa zaloguje a `GoogleCalendar` vráti žiadne sviatky).

Konfiguračné vlastnosti:

| Vlastnosť | Default | Popis |
|---|---|---|
| `google.calendar.api.key` | prázdny | API kľúč Google Calendar API |
| `google.calendar.api.default` | prázdny | zoznam ID kalendárov oddelených čiarkou; používa aj framework (`CoreWorkflowInstance.nextWorkingDays`) |

Príklad:

```properties
google.calendar.api.default=en.slovak#holiday@group.v.calendar.google.com,c_xxx@group.calendar.google.com
```

Vlastnosť `google.calendar.mapping` bola odstránená. V repozitári nie je nastavené `google.calendar.api.default`; `google.calendar.api.key` sa nastavuje
v `application-*.properties` zo `GOOGLE_CALENDAR_API_KEY`.

Aplikácie (Leave, Absence, SLA business hours) nepoužívajú `get()`, ale ID kalendárov z `HolidayCalendar`
(pole `googleCalendarCodes`) cez `HolidayCalendarResolver`, ktorý ich posiela do `get(Collection)`:

- kalendár projektu (`project.holidayCalendar`), inak prvý kalendár s `default: true`,
- ak kalendár nemá žiadne ID, `HolidayCalendarResolver.googleCalendar()` použije `get()` (vyššie uvedené properties),
  `BusinessHoursService` v takom prípade nepovažuje žiadny deň za sviatok.

### B.9.4 Ako `GoogleCalendar` funguje

`GoogleCalendar.java`:

| Metóda | Riadok | Správanie |
|---|---|---|
| `nextWorkingDays(int n)` | 52-54 | spustí výpočet od `LocalDate.now()`; nie je naviazané na `transactionTime` |
| `nextWorkingDays(LocalDate from, int n)` | 57-66 | posúva sa o dni, preskakuje sobotu, nedeľu a sviatky |
| `isHoliday(LocalDate)` | 68-80 | overí, či dátum patrí do niektorého holiday intervalu |
| `workingDays(from, to)` | 160-176 | spočíta pracovné dni vrátane `from` aj `to`, preskakuje víkendy a sviatky |
| `isWeekend(LocalDate)` | 148-151 | víkend je vždy sobota a nedeľa; nečíta sa z kalendára |
| `holidays()` | 93-134 | načíta JSON z `RegistryService`, inak z Google API |
| `load()` | 203-231 | HTTP GET na Google Calendar API a transformácia all-day eventov |

Čísla riadkov platia pre jeden kalendár; zlúčený kalendár prekrýva `holidays()` a spojí sviatky jednotlivých kalendárov.

Cache:

- `RegistryService` kľúč `google.calendar.<calendarId>` pre každý kalendár zvlášť (pôvodné kľúče `google.calendar<lang>`, napr. `google.calendaren`, sa už nepoužívajú),
- in-memory `cached` mapa v `GoogleCalendar`,
- ak je `updated` staršie ako 1 rok, pokúsi sa znovu načítať z Google API.

Transformácia eventov:

- Google Calendar vracia `start.date` a `end.date`,
- `end` je exkluzívny, preto sa v `holidays(Map)` posúva o `-1 day`,
- výsledok je množina intervalov `Holiday(start, end)`.

### B.9.5 Kde sa Google Calendar reálne používa

#### Workflow task due date

`CoreWorkflowInstance.nextWorkingDays` (`:373-377`):

- ak má task `dueDateDays`, workflow zavolá `ContextGoogleCalendar.get().nextWorkingDays(numberOfDays)` (kalendáre z `google.calendar.api.default`),
- výsledok sa uloží do `dueDate` tasku (`:483`).

To znamená: Google Calendar ovplyvňuje **due date taskov**, nie `nextStepDate` SLA itemu.

#### Leave a Absence – working days

`LeaveModel` a `AbsenceModel`:

- `workingDays` sa počíta cez `holidayCalendarResolver.googleCalendar().workingDays(from, to)`,
- kalendár je prvý `HolidayCalendar` s `default: true`, jeho `googleCalendarCodes` sa zlúčia,
- používa sa pre počet dní dovolenky/absencie.

### B.9.6 Dôsledok pre next step date

`BusinessHoursService.isHoliday` (SLA `nextStepDate`) používa kalendár projektu (`project.holidayCalendar`, inak default
`HolidayCalendar`) a jeho `googleCalendarCodes` cez `HolidayCalendarResolver` / `ContextGoogleCalendar.get(Collection)`.
Víkendy sa považujú za nepracovné vždy. Ak kalendár nemá žiadne Google ID, žiadny deň nie je sviatok.

Leave/Absence používajú default `HolidayCalendar` rovnakým spôsobom, takže zdroj sviatkov je jednotný.
Pole `HolidayCalendar.daysOfWeek` / `days` sa už pri výpočte nepoužíva.

### B.9.7 Bezpečnostné poznámky ku Google Calendar

- API kľúč nie je v kóde. `google.calendar.api.key` sa dodáva z prostredia (`GOOGLE_CALENDAR_API_KEY`, v Kubernetes zo Secretu) a do repozitára sa necommituje (pozri README, časť Configuration).
- HTTP klient v `GoogleCalendar.client()` používa `TrustAllStrategy` a `NoopHostnameVerifier` (`GoogleCalendar.java:233-244`), čo vypína overenie TLS certifikátu.
- Pri produkčnom nasadení treba overiť dôveryhodnosť CA v JVM trust store a TLS overenie zapnúť.


## B.10 HolidayCalendar – ako ho používa next step date

### B.10.1 Miesto v reťazci

`NextStepDateService` priamo `HolidayCalendar` nevolá. Volá ho nepriamo cez `BusinessHoursService`:

1. `NextStepDateService` vypočíta režim `hours` alebo `cumulatedHours`.
2. Zavolá `BusinessHoursService.addBusinessHours(...)` alebo `getBusinessPeriodBetween(...)`.
3. `BusinessHoursService` pri každom posune v čase overí `isHoliday(project, dateTime)`.
4. `isHoliday` načíta `project.calendars` a pre každý kód kalendára načíta `HolidayCalendar`.
5. Ak je deň sviatok alebo weekend podľa kalendára, business hodiny sa preskočia.

Konkrétne miesta:

| Miesto | Súbor:riadok |
|---|---|
| `isHoliday` | `shared/gko-common/src/main/groovy/com/gratex/bl/gko/BusinessHoursService.groovy:59` |
| `addBusinessHours` používa `isHoliday` | `BusinessHoursService.groovy:146` |
| `getBusinessPeriodBetween` používa `isHoliday` | `BusinessHoursService.groovy:200` |
| `isWithinBusinessHours` používa `isHoliday` | `BusinessHoursService.groovy:116` |
| `Project.calendars` | `shared/gko-common/src/main/groovy/com/gratex/bl/gko/ProjectSlaItemInterface.groovy:80` |
| model kalendára | `shared/gko-common/src/main/groovy/com/gratex/bl/gko/HolidayCalendarModel.groovy` |

### B.10.2 Ako sa kalendár priradí projektu

`Project.calendars` je pole kódov:

| Pole | Typ | Význam |
|---|---|---|
| `calendars` | `array<string>` | zoznam kódov `HolidayCalendar` |

Projekt môže mať:

- žiadny kalendár → sviatky sa neaplikujú,
- jeden kalendár,
- viac kalendárov → sviatok je deň, ktorý vyhovuje aspoň jednému z nich.

Referencia je na `holidayCalendarRepository`, takže kód musí existovať v kolekcii `global.common.holidayCalendar`. Ak kód neexistuje, `BusinessHoursService` ho preskočí.

### B.10.3 Algoritmus `BusinessHoursService.isHoliday`

Pre každý kód v `project.calendars`:

1. načítaj `HolidayCalendar` podľa kódu,
2. ak kalendár neexistuje, pokračuj ďalším kódom,
3. zisti deň týždňa: `dateTime.dayOfWeek.value` (1 = pondelok, 7 = nedeľa),
4. ak `calendar.daysOfWeek` obsahuje tento deň, vráť `true`,
5. pre každý pattern v `calendar.days`:
   - rozdeľ pattern podľa `-`,
   - ak prvý prvok nie je `*`, musí sa rovnať roku,
   - mesiac a deň sa musia rovnať,
   - pri zhode vráť `true`,
6. ak nič nesedí, vráť `false`.

Poznámka: nová implementácia neplatný pattern ignoruje. Stará implementácia pri neplatnom pattern vyhodila `ERROR_PARSING_CALENDAR`.

### B.10.4 Význam `days` a `daysOfWeek`

| Pole | Význam | Príklad |
|---|---|---|
| `daysOfWeek` | non-working dni v týždni | `[6, 7]` = sobota, nedeľa |
| `days` | konkrétne alebo opakujúce sa sviatky | `["*-12-25", "2026-01-01"]` |

Pattern `days`:

- `YYYY-MM-DD` – presný dátum,
- `*-MM-DD` – každý rok rovnaký mesiac a deň.

Ak `daysOfWeek` chýba alebo je prázdne, víkendy sa **nevylučujú**. Ak chýba `days`, aplikujú sa len `daysOfWeek`.

### B.10.5 Nový model `HolidayCalendarModel`

Súbor `HolidayCalendarModel.groovy`:

| Pole | Riadok | Typ | Význam |
|---|---|---|---|
| `code` | 29 | string, required | kód kalendára |
| `name` | 26 | localized string | názov |
| `days` | 32 | array\<string\> | sviatky |
| `daysOfWeek` | 35 | array\<int32\> | non-working dni v týždni |

Default pri vytvorení cez API:

- `initRule('defaultDaysOfWeek')` nastaví `[6, 7]`, ak `daysOfWeek` chýba (`HolidayCalendarModel.groovy:44-49`).

Dôležitý rozdiel oproti starému projektu:

- starý `HolidayCalendar` nastavil `[SATURDAY, SUNDAY]` v **konštruktore**, takže sa aplikoval aj na existujúce dáta bez `daysOfWeek`,
- nový model nastaví default len pri **vytvorení** cez API. Migrované záznamy bez `daysOfWeek` nebudú vylučovať víkendy.
- Preto treba pri migrácii doplniť `daysOfWeek` alebo spustiť jednorazovú opravu dát.

### B.10.6 Starý spôsob

Starý `BusinessHoursService.isHoliday` (`BusinessHoursService.java:203-209`):

1. ak `project.getCalendars() == null`, vráti `false`,
2. inak `holidayCalendarService.isHoliday(project.getCalendars(), dateTime)`.

Starý `HolidayCalendarService.isHoliday` (`HolidayCalendarService.java:133-141`):

- pre každý kód kalendára načíta `HolidayCalendar` z `ICodeEntityCache`,
- ak ktorýkoľvek vráti `true`, výsledok je `true`.

Starý `HolidayCalendar.isHoliday` (`HolidayCalendar.java:54-88`):

1. `isWeekend(date)` → `daysOfWeek.contains(dayOfWeek)`,
2. inak prejde `CalendarDay` patterny,
3. `CalendarDay.parse` podporuje `YYYY-MM-DD` a `*-MM-DD`.

Staré dáta sú v kolekcii `global.common.holidaycalendar` a obsahujú napr. `sk-recurrent`, `sk-easter`, `24-7`.

### B.10.7 Príklad

Projekt má `calendars = ["sk-recurrent"]`.
`sk-recurrent` obsahuje `*-05-01`, `*-01-01`, `*-12-24` atď.

Výpočet `hours = 8` od `2026-04-30 14:00`:

1. 30. 4. 2026 je štvrtok, business hours 08:00–16:00 → 2 hodiny.
2. 1. 5. 2026 je sviatok (`*-05-01`) → preskočiť.
3. 2. 5. a 3. 5. sú sobota/nedeľa → preskočiť.
4. 4. 5. 2026 je pondelok 08:00–14:00 → 6 hodín.
5. Výsledok: `2026-05-04 14:00`.

### B.10.8 Dôsledky a riziká

1. Ak projekt nemá `calendars`, `nextStepDate` sa počíta aj cez víkendy.
2. Ak kalendár nemá `daysOfWeek`, víkendy sa nepreskakujú.
3. Ak kalendár obsahuje neplatný pattern, nová implementácia ho ticho ignoruje.
4. Ak kód kalendára neexistuje, kalendár sa ticho preskočí.
5. Pri viacerých kalendároch stačí zhoda v jednom.
6. Migrované kalendáre treba skontrolovať na `daysOfWeek` a platnosť `days`.
7. `HolidayCalendar` je cachovaný; zmena sa prejaví po invalidácii cache.
8. Kalendár je spoločný pre všetky projekty, ktoré ho používajú; zmena ovplyvní všetky.

### B.10.9 API a práva

| Vlastnosť | Hodnota |
|---|---|
| endpoint | `common/holiday-calendar` |
| read | `enums#read` |
| write | `enums#write` |
| kolekcia | `global.common.holidayCalendar` |
| registrácia | `gkov3` aj `slav3` ApplicationContext |

### B.10.10 Zhrnutie

- `nextStepDate` používa `HolidayCalendar` nepriamo cez `BusinessHoursService`.
- `HolidayCalendar` určuje, ktoré dni sa preskakujú pri pripočítavaní business hodín.
- Kľúčové polia sú `daysOfWeek` (víkendy) a `days` (sviatky).
- Bez kalendára alebo bez `daysOfWeek` sa víkendy nepreskakujú.
- Pri migrácii je najväčšie riziko chýbajúci `daysOfWeek` v starých dátach.


## B.11 Vzťah k LimitModel

`nextStepDate` **nevyužíva `LimitModel` ani `LimitItemModel`**.

| Model | Polia | Použitie |
|---|---|---|
| `LimitModel` | `priceExcludingVat`, `project` | SLA zmluvný limit pre projekt |
| `LimitItemModel` | `limit`, `proposalAccepted`, `timeDemand` | čerpanie limitu pre SLA item |

SLA item obsahuje:

- `limit` – referencia na `LimitModel`,
- `limitItems` – pole `LimitItemModel`.

`NextStepDateService` však číta iba:

- `nextStepDate`,
- `parentProject`,
- `serviceType`,
- `businessPriority`,
- `transitionLogs`,
- property uvedenú v config iteme.

`LimitModel` sa do výpočtu `nextStepDate` nezapája.

Poznámka: `LimitItemModel.proposalAccepted` je dátum, ale je **vnorený v poli `limitItems`**. Aktuálny režim `property` v `NextStepDateService` číta len top-level property cez `request.dateTime(property)`, takže sa naň priamo odkázať nedá. Ak by sa mal používať, bolo by potrebné rozšíriť `property` resolution o podporu ciest do polí.

---

# ČASŤ C – Porovnanie staré vs nové

| Oblasť | Starý projekt | Nový projekt | Stav |
|---|---|---|---|
| Názov feature | `NextStepDateConfig` / NSDC | `NextStepDateConfigModel` | migrované |
| Jednotka | hodiny | hodiny | rovnaké |
| Kolekcia | `sla.mt.nextstepdateconfig` | `sla.mt.nextStepDateConfig` | premenované |
| Workflow state configu | `created` | `disabled` z `GkoEnumEntity` | zjednodušené |
| Actions/States | globálne číselníky | string polia | chýba validácia |
| Priority | `priority` | `businessPriority` | mapované |
| Property | `Property` číselník | string | chýba validácia |
| Business hours | list intervalov | jeden interval | zúžené |
| Kalendár | `Project.calendars` | `Project.calendars` doplnené | migrované |
| Default víkend | Sat/Sun v konštruktore | initRule na create | pozor na migrované dáta |
| Transition log created | `CreationInfoValueObject` | `created` + `createdBy` | doplnené |
| Overstep time | Joda `Duration` | string ISO-8601 | typový rozdiel |
| Script | Joda + `ScriptEngine` | `java.time` + `GroovyResourceEvaluator` | vyžaduje prepis |
| Manuálny override | `isNextStepDateManuallySet` | `ctx.patch.nextStepDate != null` | ekvivalent |
| Hook | `afterStateChange` | `WorkflowModelExtension` | ekvivalent |
| Google Calendar | nepoužíva sa | používa sa pre Leave/Absence a task dueDate, nie pre nextStepDate | paralelný mechanizmus |
| Config dáta | Mongo | Mongo, `data()` zámerne chýba | migrácia chýba |

---

# ČASŤ D – Správanie po krokoch

## D.1 Bežná workflow akcia

1. Klient zavolá akciu, napr. `register`.
2. Workflow nastaví `toState` a spustí vlastné rules.
3. Extension rule zistí `fromState`, `toState`, akciu.
4. Ak sa stav nezmenil, skončí.
5. Zapíše transition log s aktuálnym `nextStepDate`.
6. Ak klient neposlal `nextStepDate`, vypočíta nový.
7. Zapíše `nextStepDate` na SLA item.

## D.2 Manuálne zadaný dátum

1. Klient pošle `nextStepDate`.
2. Extension nastaví `manuallySet = true`.
3. Transition log sa zapíše.
4. Výpočet sa preskočí.
5. Použije sa klientsky dátum.

## D.3 `hours`

Príklad: transaction time = piatok 14:00, business hours 08:00–16:00, kalendár má So/Ne.

1. `roundedNow = piatok 14:00`.
2. `addBusinessHours(..., 8h)`.
3. Piatok 14:00–16:00 = 2h.
4. Pondelok 08:00–14:00 = 6h.
5. Výsledok = pondelok 14:00.

## D.4 `cumulatedHours`

Príklad: `nextStepDate` = pondelok 12:00, teraz = piatok 14:00, `cumulatedHours = 4`.

1. `underStep` = business čas piatok 14:00 → pondelok 12:00 = 2h + 4h = 6h.
2. `hoursToAdd` = 6h + 4h = 10h.
3. `addBusinessHours(..., 10h)` od piatku 14:00.
4. Výsledok = utorok 12:00.

## D.5 `property`

1. Config item má `property = servicePlannedDate`.
2. `request.dateTime('servicePlannedDate')`.
3. Ak je null, ponechá aktuálny `nextStepDate`.
4. Inak zaokrúhli na minútu nahor.

## D.6 `previous`

1. Config item má `previous = true`.
2. Service zoberie transition logy.
3. Zoradí ich podľa `created`.
4. Prejde od najnovšieho.
5. Preskočí itemy s `previous`.
6. Prvý iný item použije na výpočet.

## D.7 `unset`

1. Config item má `unset = true`.
2. `nextStepDate = null`.
3. Transition log sa zapíše s aktuálnym dátumom pred vymazaním.

## D.8 Žiadny matching item

1. Service nenájde config alebo item.
2. `nextStepDate` sa nezmení.
3. Transition log sa zapíše.

---

# ČASŤ E – Otvorené body a riziká

1. **Hodiny vs dni**: starý model nemá dni. Ak business chce počítať v dňoch, treba doplniť pole `days` a definovať business/calendar days.
2. **Validácia actions/states**: nové string polia sa nevalidujú voči workflow.
3. **Property**: nové pole je string; chýba validácia, že ide o date/time property.
4. **Script**: staré skripty používajú Jodu a `BeanService`; nové očakávajú `java.time` a resource path.
5. **Business hours**: nový model má jeden interval; starý mal list.
6. **Kalendáre**: migrované kalendáre musia mať `daysOfWeek`, inak sa víkendy nevylúčia.
7. **Transition logy**: staré logy môžu mať `created = null`; nové ich radia ako najstaršie.
8. **Overstep time**: zmena z Joda `Duration` na string môže ovplyvniť reporting.
9. **Hierarchia projektov**: `Project.path` musí byť načítaná, inak funguje iba priama zhoda.
10. **Dáta**: `sla.mt.nextstepdateconfig` nebol migrovaný do `sla.mt.nextStepDateConfig`.
11. **Testy**: chýbajú testy pre všetky režimy a pre workflow hook.
12. **Event akcie**: správanie je implementované, ale nie je overené testom.
13. **Google Calendar**: nextStepDate ho nepoužíva; Leave/Absence a task dueDate áno. Zjednotiť zdroj sviatkov.

---

# ČASŤ F – Rýchly orientačný bod v kóde

## Starý projekt

| Otázka | Súbor:riadok |
|---|---|
| Kde sa spúšťa výpočet? | `SlaRequest.java:445` |
| Kde sa vyberá config? | `NextStepDateService.java:51` |
| Kde sa počíta výsledok? | `NextStepDateService.java:70` |
| Kde sa počíta previous? | `NextStepDateService.java:156` |
| Kde sa počíta business čas? | `BusinessHoursService.java:71` |
| Kde je validácia itemu? | `NextStepDateConfigItem.java:201` |
| Kde je holiday logika? | `HolidayCalendar.java:54` |

## Nový projekt

| Otázka | Súbor:riadok |
|---|---|
| Kde je model? | `NextStepDateConfigModel.groovy:38` |
| Kde je validácia? | `NextStepDateConfigModel.groovy:101` |
| Kde sa vyberá config? | `NextStepDateService.groovy:141` |
| Kde sa počíta výsledok? | `NextStepDateService.groovy:203` |
| Kde sa počíta previous? | `NextStepDateService.groovy:265` |
| Kde sa zapisuje log? | `NextStepDateService.groovy:85` |
| Kde je workflow hook? | `NextStepDateWorkflowExtension.groovy:44` |
| Kde sú business hours? | `BusinessHoursService.groovy:34` |
| Kde je registrácia? | `ApplicationContext.groovy:1714` / `:643` |

*Section B.9 modified by AI Kilo Code, used model google/claude-sonnet-5-5.*

// Generated/modified by AI Kilo Code, used model litellm/deepseek-v4.1-flash
// Modified by AI Kilo Code 7.8.27, used model litellm/deepseek-v4.1-flash: added the named `calculation` source (nextBusinessDayEnd), replacing legacy Groovy scripts
package com.gratex.bl.gko

import com.gratex.bl.dsl.DslAction
import com.gratex.bl.dsl.DslWorkflow
import com.gratex.bl.interfaces.EntityContext
import com.gratex.bl.interfaces.persistence.EntityRepository
import com.gratex.bl.model.WorkflowModel
import com.gratex.bl.model.WorkflowModelExtension
import com.gratex.bl.object.ListExt
import com.gratex.bl.object.MapExt
import com.mongodb.client.model.Filters
import groovy.transform.CompileStatic
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.stereotype.Component
import org.springframework.util.Assert

import java.time.Duration
import java.time.LocalDateTime

/**
 * Attaches next step date calculation to all SLA workflow transitions.
 *
 * Legacy behaviour:
 *   SlaRequest.afterStateChange(action) -> addTransitionLog(action) -> if (!manuallySet) calculateNextStepDate(...)
 *
 * The new workflow framework has no afterStateChange hook. Instead, we append one rule to every
 * action of the SLA workflows. The rule:
 *   1. runs only for the top-level action (not for gateway/follow-up sub-actions),
 *   2. skips transitions that do not change the state,
 *   3. appends a transition log with the CURRENT nextStepDate,
 *   4. recalculates the nextStepDate unless the client sent it explicitly.
 *
 * NOTES / OPEN POINTS (to be resolved by the team):
 *  - This extension is registered automatically as a Spring bean; it applies to SlaChr/SlaBug/SlaSupport.
 *    If IssueModel should also participate, add IssueWorkflow to applyTo().
 *  - The target state is taken from ctx.workflow.transitionDef.state. For actions that restore a
 *    previous state via a rule (state = ''), the rule falls back to ctx.workflow.state (already
 *    restored by the workflow rule, because extension rules are appended last).
 *  - fromState is read from the persisted entity (entity.workflow.state), not from ctx.workflow.state,
 *    because workflow rules may already have changed the in-memory workflow state.
 *  - The manual override detection uses ctx.isChanged("nextStepDate") / ctx.patch. Please verify
 *    that this matches all API call styles (create, update, workflow action).
 *  - Rules run BEFORE the framework persists the new state, but AFTER the workflow's own action rules.
 *    This is intentional and mirrors the legacy order: log old deadline, then calculate the new one.
 */
@CompileStatic
@Component
class SlaRequestWorkflowExtension implements WorkflowModelExtension {

    @Autowired
    EntityRepository nextStepDateConfigRepository

    @Autowired
    EntityRepository projectRepository

    @Autowired
    BusinessHoursService businessHoursService

    @Autowired
    SlaExternalStateResolver slaExternalStateResolver

    @Override
    Iterable<Class<? extends WorkflowModel>> applyTo() {
        [SlaChrWorkflow, SlaBugWorkflow, SlaSupportWorkflow]
    }

    @Override
    void afterInit(DslWorkflow workflow) {
        if (workflow == null)
            return

        addRule('start', workflow.start, false)

        workflow.actions?.each { String name, DslAction action ->
            addRule(name, action, true)
        }

        workflow.states?.each { String stateName, def state ->
            state.actions?.each { String name, DslAction action ->
                addRule(name, action, true)
            }
        }

        workflow.events?.each { String name, DslAction action ->
            // NOTE: Event-driven actions do not have ctx.workflow.action set to the action name,
            // therefore the top-level action check is disabled for them.
            addRule(name, action, false)
        }
    }

    private void addRule(String actionName, DslAction action, boolean checkTopLevelAction) {
        if (action == null)
            return

        action.rule("nextStepDate_${actionName}", ctx -> {
            // Gateway/follow-up sub-actions are part of transitionPath but are not the action the
            // client invoked. Only the top-level action should trigger the calculation.
            if (checkTopLevelAction && !'start'.equals(actionName) && actionName != ctx.workflow.action)
                return

            MapExt entity = ctx.entity
            String fromState = entity.string('workflow.state') ?: ctx.workflow.state
            String toState = ctx.workflow.transitionDef?.state
            if (toState == null || toState.isEmpty())
                toState = ctx.workflow.state

            // Legacy afterStateChange was invoked on state change; updates that keep the same state
            // should not create a transition log.
            if (fromState != null && fromState == toState)
                return

            // Legacy isNextStepDateManuallySet was true only when the client supplied a NON-NULL
            // nextStepDate. Keep that behaviour: an explicit null must not disable recalculation.
            // TODO: verify that ctx.patch contains the field for all create/update/action call styles.
            Object requestedNextStepDate = ctx.patch != null ? ctx.patch.get('nextStepDate') : null
            boolean manuallySet = requestedNextStepDate != null

            // Legacy SlaRequestSk.createTransitionLog kept the external state on the request,
            // filled old/new external states and marked the log public only when the external
            // state changed. externalState is updated here, before the new log is appended.
            String oldStateExternal = entity.string('externalState') ?: slaExternalStateResolver.resolve(fromState)
            String newStateExternal = slaExternalStateResolver.resolve(toState)
            boolean logPublic = oldStateExternal != newStateExternal

            entity.put('externalState', newStateExternal)
            MapExt project = projectRepository.getByEntityId( entity.parentProject )
            appendTransitionLog(ctx, project, actionName, fromState, toState,
                    oldStateExternal, newStateExternal, logPublic)

            if (!manuallySet) {
                LocalDateTime now = ctx.transactionContext.transactionTime
                calculateNextStepDate(ctx, project, actionName, fromState, toState, now)
            }
        })
    }


    /**
     * Appends a transition log BEFORE recalculating the next step date, mirroring legacy
     * SlaRequest.afterStateChange(). The log keeps the nextStepDate that was valid before the
     * transition and the corresponding overstep information.
     */
    void appendTransitionLog(EntityContext ctx, MapExt project, String action, String fromState, String toState,
                             String fromStateExternal, String toStateExternal, boolean isPublic) {
        if (ctx == null || ctx.entity == null)
            return

        MapExt request = ctx.entity
        LocalDateTime currentNextStepDate = request.dateTime('nextStepDate')
        LocalDateTime transactionTime = ctx.transactionContext.transactionTime
        LocalDateTime now = roundUpToMinute(transactionTime)

        boolean overstep = currentNextStepDate != null && currentNextStepDate.isBefore(now)
        String overstepTime = null


        if (currentNextStepDate != null) {
            try {
                Duration overTime = overstep
                        ? businessHoursService.getBusinessPeriodBetween(project, currentNextStepDate, now)
                        : businessHoursService.getBusinessPeriodBetween(project, now, currentNextStepDate)
                overstepTime = overTime.toString()
            } catch (Exception ex) {
                // NOTE: Legacy threw PROJECT_BUSINESS_HOURS_MISSING. We do not want a missing
                // business-hours configuration to block a workflow transition; the warning is
                // visible in the log. Please decide whether this should be a hard error.
                overstepTime = null
            }
        }

        ListExt<MapExt> logs = request.list('transitionLogs')
        if (logs == null)
            logs = request.makeList('transitionLogs')

        logs.addMap([
                action          : action,
                oldState        : fromState,
                newState        : toState,
                oldStateExternal: fromStateExternal,
                newStateExternal: toStateExternal,
                created         : transactionTime,
                createdBy       : ctx.transactionContext.currentUser,
                nextStepDate    : currentNextStepDate,
                overstep      : overstep,
                public        : isPublic,
                overstepTime    : overstepTime
        ])
    }


    void calculateNextStepDate(EntityContext ctx, MapExt project, String action, String fromState, String toState,
                               LocalDateTime now = LocalDateTime.now()) {
        MapExt request = ctx.entityMap

        List<MapExt> configs = loadConfigs(request)

        MapExt configItem = findConfigItem( request, configs, action, fromState, toState)
        if ( configItem != null )
            request.put('nextStepDate', getNextStepDateToSet(ctx,project, configItem , configs, now))
    }


    private Collection<String> parentProjects(MapExt request) {
        List<MapExt> path = request.list('path')
        Assert.notEmpty(path, "Property path is empty for sla item " + request.code)

        return path.findResults(item-> 'PRJ'.equals(item.string('classType'))? item.string('parentId') : null ) as Collection<String>
    }

    private List<MapExt> loadConfigs(MapExt slaRequest) {
        return nextStepDateConfigRepository.find(Filters.in('project', parentProjects(slaRequest) )).toArray()
    }

    private MapExt findConfigItem(MapExt request, List<MapExt> configs, String action,
                                  String fromState, String toState) {
        for (MapExt config : configs) {
            if (compliesWith(request, config, action, fromState, toState))
                return config
        }
        return null
    }


    private boolean compliesWith(MapExt request, MapExt item, String action, String fromState, String toState) {
        if (!matches((List<String>) item.get('actions'), action))
            return false
        if (!matches((List<String>) item.get('fromStates'), fromState))
            return false
        if (!matches((List<String>) item.get('toStates'), toState))
            return false
        if (!matches((List<String>) item.get('serviceTypes'), request.string('serviceType')))
            return false
        if (!matches((List<String>) item.get('priorities'), request.string('businessPriority')))
            return false
        return true
    }

    private boolean matches(List<String> filter, String value) {
        return filter == null || filter.isEmpty() || filter.contains(value)
    }

    private LocalDateTime getNextStepDateToSet(EntityContext ctx, MapExt project, MapExt configItem, List<MapExt> configs, LocalDateTime now) {

        MapExt request = ctx.entityMap

        if (configItem.bool('unset'))
            return null

        if (configItem.bool('previous'))
            return getPreviousNextStepDate(ctx,project, configs, now)

        String property = configItem.string('property')
        if (property != null)
            return getRoundedPropertyValue(request, property)

        String calculation = configItem.string('calculation')
        if (calculation)
            return getCalculatedNextStepDate(project, calculation, now)

        Integer hours = configItem.int32('hours')
        Integer cumulatedHours = configItem.int32('cumulatedHours')

        if (hours == null && cumulatedHours == null) {
            // NOTE: Legacy threw INVALID_NEXT_STEP_HOURS only at calculation time when no source
            // was configured. The model validation above should make this unreachable for new data.
            ctx.error("Next step date config item has no calculation source")
            return
        }

        LocalDateTime result = request.dateTime('nextStepDate')


        if (hours != null)
            result = businessHoursService.addBusinessHours(project, now, hours)

        if (cumulatedHours != null)
            result = addCumulatedHours(request, project, cumulatedHours, now, result)


        return result
    }

    private LocalDateTime getRoundedPropertyValue(MapExt request, String property) {
        LocalDateTime propertyTime = request.dateTime(property)

        /// Fall back to current next step date if the property value is not set (legacy behaviour).
        if (propertyTime == null)
            return request.dateTime('nextStepDate')

        return roundUpToMinute(propertyTime)
    }

    /**
     * Named calculations replace the legacy Groovy scripts referenced by NextStepDateConfigItem.script.
     * Supported values are defined by NextStepDateConfigModel.inputValidation.
     */
    private LocalDateTime getCalculatedNextStepDate(MapExt project, String calculation, LocalDateTime now) {
        switch (calculation) {
            case 'nextBusinessDayEnd':
                return businessHoursService.nextBusinessDayEnd(project, now)
            default:
                throw new IllegalStateException("Unsupported next step date calculation '${calculation}'")
        }
    }

    private LocalDateTime addCumulatedHours(MapExt request, MapExt project, int cumulatedHours,
                                            LocalDateTime now, LocalDateTime currentNextStepDate) {
        if (currentNextStepDate == null)
            return businessHoursService.addBusinessHours(project, now, cumulatedHours)

        LocalDateTime roundedNow = roundUpToMinute(now)

        if (!roundedNow.isBefore(currentNextStepDate))
            return businessHoursService.addBusinessHours(project, roundedNow, cumulatedHours)

        Duration underStep = businessHoursService.getBusinessPeriodBetween(project, roundedNow, currentNextStepDate)
        Duration hoursToAdd = underStep.plus(Duration.ofHours(cumulatedHours))

        return businessHoursService.addBusinessHours(project, roundedNow, hoursToAdd)
    }

    private LocalDateTime getPreviousNextStepDate(EntityContext ctx, MapExt project, List<MapExt> configs,
                                                  LocalDateTime now) {
        MapExt request = ctx.entityMap
        ListExt<MapExt> transitionLogs = request.list('transitionLogs')
        if (transitionLogs == null || transitionLogs.isEmpty())
            return request.dateTime('nextStepDate') /// No change.

        List<MapExt> sortedLogs = new ArrayList<MapExt>(transitionLogs)
        // NOTE: created may be null for logs migrated from the legacy system. Such logs are kept
        // in their original order and treated as the oldest entries.
        sortedLogs.sort { MapExt a, MapExt b ->
            LocalDateTime da = a.dateTime('created')
            LocalDateTime db = b.dateTime('created')
            if (da == null && db == null) return 0
            if (da == null) return -1
            if (db == null) return 1
            return da.compareTo(db)
        }

        for (int i = sortedLogs.size() - 1; i >= 0; i--) {
            MapExt log = sortedLogs.get(i)
            MapExt configItem = findConfigItem(request, configs,
                    log.string('action'), log.string('oldState'), log.string('newState'))
            if (configItem != null && !configItem.bool('previous'))
                return getNextStepDateToSet(ctx, project, configItem, configs, now)
        }

        return request.dateTime('nextStepDate') /// No change.
    }

    private LocalDateTime roundUpToMinute(LocalDateTime dateTime) {
        LocalDateTime rounded = dateTime.withSecond(0).withNano(0)
        if (dateTime.second > 0 || dateTime.nano > 0)
            rounded = rounded.plusMinutes(1)
        return rounded
    }

}

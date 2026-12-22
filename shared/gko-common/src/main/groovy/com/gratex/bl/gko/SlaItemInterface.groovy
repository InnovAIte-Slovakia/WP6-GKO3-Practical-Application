// Generated/modified by AI Kilo Code 7.8.27, used model litellm/deepseek-v4.1-flash
// Modified by AI Kilo Code 7.4.22-gratex-016, used model google/claude-sonnet-5-5: slaItem view exposes customerInternalSlaId (sla-bridge looks items up by it)
package com.gratex.bl.gko

import com.gratex.bl.dsl.DslCopyFlag
import com.gratex.bl.gko.security.UserProjectSecurity
import com.gratex.bl.gko.security.UserProjectSecurityCache
import com.gratex.bl.interfaces.EntityContext
import com.gratex.bl.interfaces.RuleContext
import com.gratex.bl.interfaces.events.Event
import com.gratex.bl.interfaces.persistence.EntityRepository
import com.gratex.bl.interfaces.security.PermissionService
import com.gratex.bl.interfaces.security.UserInfoRepository
import com.gratex.bl.interfaces.service.EntityService
import com.gratex.bl.model.EntityModel
import com.gratex.bl.object.ListExt
import com.gratex.bl.object.MapExt
import com.gratex.bl.util.MapDiffUtils
import com.mongodb.client.model.Filters
import groovy.transform.CompileStatic
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.context.annotation.Lazy
import org.springframework.stereotype.Component

import static com.gratex.bl.dsl.DslFactory.*
/*
Migration hints :

"ImplementationRequest" extends "SlaRequestSk" extends "SlaRequest"

SupportRequest extends SlaRequestSk
Chr extends ImplementationRequest
Bug extends ImplementationRequest

obsolete :

SlaRequestSk - switches, additionalProperties, dates, discount, priceExcludingVatUndiscounted, unfreezePlannedDate
ImplementationRequest - implementationCategory
SlaRequest - contact*/

@CompileStatic
@Component
class SlaItemInterface extends EntityModel implements CommunicationField, TransitionLogField {

    @Autowired
    UserInfoRepository userInfoRepository

    @Autowired
    EntityModel coreEntity

    @Autowired
    @Lazy
    EntityService slaItemService

    @Autowired
    @Lazy
    EntityService taskService

    @Autowired
    PermissionService permissionService

    @Autowired
    EntityRepository allUserInfoRepository,
                     gkoUserInfoRepository,
                     slaUserInfoRepository,
                     projectPriorityRepository,
                     serviceTypeRepository,
                     projectTagRepository,
                     companyRepository,
                     investmentActionRepository,
                     taskPriorityRepository,
                     businessPriorityRepository,
                     entitiesStatesRepository

    @Autowired
    EntityRepository projectEnvironmentRepository

    @Autowired
    BillingDataModel billingData

    @Autowired
    TransitionLogModel transitionLog

    @Autowired
    MigrationSlaInterface migrationSlaInterface

    @Autowired
    SlaLimitInterface slaLimitInterface

    @Autowired
    CommunicationModel communicationModel

    @Autowired
    @Lazy
    UserProjectSecurityCache userProjectSecurityCache

    @Override
    def init() {
        from(
                coreEntity.model,
                migrationSlaInterface.model,
                object([
                        revisedName              : string().description("Translated name provided by customer to real meaning"),

                        cancelRequestNote        : communicationField('cancelRequest', 'Cancel Request'),  //  action cancelRequest, transition prop
                        freezeRequestNote        : communicationField('freezeRequest', 'Freeze Request'),  //  action freezeRequest, transition prop
                        unfreezeRequestNote      : communicationField('unfreezeRequest', 'UnFreeze Request'),  //  action freezeRequest, transition prop

                        cancelRejectionNote      : communicationField('cancelRequest', 'Cancel Request'),  //  action cancelRequest, transition prop
                        freezeRejectionNote      : communicationField('freezeRequest', 'Freeze Request'),  //  action freezeRequest, transition prop
                        unfreezeRejectionNote    : communicationField('unfreezeRequest', 'UnFreeze Request'),  //  action freezeRequest, transition prop

                        cancelAcceptationNote    : communicationField('cancelRequest', 'Cancel Request'),  //  action cancelRequest, transition prop
                        freezeAcceptationNote    : communicationField('freezeRequest', 'Freeze Request'),  //  action freezeRequest, transition prop
                        unfreezeAcceptationNote  : communicationField('unfreezeRequest', 'UnFreeze Request'),  //  action freezeRequest, transition prop

                        revisedDescriptionNote   : historyCommunicationField('revisedDescription', 'Revised Description'),
                        rejectionNote            : communicationField('rejection', 'Rejection'), // GTI note, action reject, transition prop
                        cooperationNote          : communicationField('cooperation', 'Cooperation'),  //  action requestCooperation | provideCooperation, transition prop
                        serviceRejectionNote     : communicationField('serviceRejection', 'Service Rejection'),    // Customer note, action rejectService, transition prop
                        serviceAcceptationNote   : communicationField('serviceAcceptation', 'Service Acceptation'), // Customer note, not required prop

                        cancelProcessEnterState  : string().internal().calculated()
                                .description("Internal field capturing the workflow state at which the cancellation process was initiated. Derived automatically, not directly editable."),
                        freezeProcessEnterState  : string().internal().calculated()
                                .description("Internal field capturing the workflow state at which the freeze process was initiated. Derived automatically, not directly editable."),
                        customerSlaId            : string()
                                .description("External SLA identifier assigned by the customer for cross-referencing with the customer's own tracking system."),
                        activeCompany            : string().calculated().ref(companyRepository),
                        build                    : string()
                                .description("Build version or identifier associated with this SLA item, indicating the software build in which the issue or change is delivered."),
                        nextStepDate             : dateTime()
                                .description("Planned date and time for the next action or follow-up step on this SLA item."),
                        taskPriority             : string().ref(taskPriorityRepository)/*.required()*/.calculated()
                                .description("Internal priority of the task as defined by the project team. References the project priority code table."),
                        customerPriority         : string().ref(reference(projectPriorityRepository).predicate('checkProjectMatch', ctx -> {
                            return ctx.getRefEntity().string('project') in ProjectItemInterface.projectsFromPath(ctx)
                        }))
                                .description("Priority of the task as reported by the customer. References the project priority code table."),
                        businessPriority         : string().ref(reference(businessPriorityRepository).predicate('checkProjectMatch', ctx -> {
                            return ctx.getRefEntity().string('project') in ProjectItemInterface.projectsFromPath(ctx)
                        }))
                                .description("Customer priority of this SLA item as assessed by the SLA office. References the project priority code table."),
                        sdpVersion               : int32().calculated()
                                .description("Version number of the Software Delivery Plan (SDP) associated with this SLA item."),
                        serviceType              : string().ref(reference(serviceTypeRepository).predicate('checkProjectMatch', ctx -> {
                            return ctx.getRefEntity().string('project') in ProjectItemInterface.projectsFromPath(ctx)
                        }))
                                .description("Type of service this SLA item falls under. References the service type code table."),
                        solutionDuration         : duration()
                                .description("Estimated or actual duration required to deliver the solution for this SLA item."),
                        supervisor               : string().ref(reference(slaUserInfoRepository)
                                .predicate('checkProjectSupervisor', ctx -> {
                                    return userProjectSecurityCache.hasRole(ctx, ctx.getRefEntityId(), UserProjectSecurity.SUPERVISOR)
                                }))
                                .description("User assigned as supervisor for this SLA item. References the user info code table."),
                        solver                   : string().ref(reference(gkoUserInfoRepository)
                                .predicate('checkProjectMember', ctx -> {
                                    return userProjectSecurityCache.isMember(ctx, ctx.getRefEntityId())
                                }))
                                .name('Solver')
                                .description('User responsible for implementing this SLA request; references the user info code table. Responsible approver for Impl task'),
                        timeDemand               : duration()
                                .description("Estimated or actual time demand for this SLA item (legacy SlaRequest.timeDemand was a Duration)."),
                        submitterCompany         : string().ref(companyRepository)
                                .description("Company that submitted this SLA item (the requesting organisation). References the company code table."),
                        subRequesterCompany      : string().ref(companyRepository)
                                .description("Sub-requester company on whose behalf this SLA item was submitted. References the company code table."),
                        investmentAction         : string().ref(investmentActionRepository)
                                .description("Investment action this SLA item is associated with for financial tracking purposes. References the investment action code table."),
                        transitionLogs           : array(
                                transitionLog.model.copy(DslCopyFlag.Properties).json(false).sub(collection('transitionLog'))
                        ).maxItems(32768).calculated()
                                .description("Log of workflow state transitions for this SLA item, recording when and how the item moved between states. Managed by the server: entries are appended by workflow transition rules and cannot be supplied by clients."),
                        transitionLogCorrection  : transitionLogField(),

                        acceptationProtocolSigned: date()
                                .description("Date on which the acceptance protocol for this SLA item was signed by the customer."),
                        billingData              : array(billingData.model)
                                .description("List of billing data records associated with this SLA item, used for invoicing and financial reporting."),
                        billingDate              : date()
                                .description("Date on which this SLA item is to be billed to the customer."),
                        buildNumberForDelivery   : string()
                                .description("Build number in which the solution for this SLA item is packaged for delivery to the customer."),
                        environmentDeployment    : string().ref(projectEnvironmentRepository)
                                .description("The current environment where the item is deployed (e.g. DEV, TEST, PROD). References the project environment code table."),

                        externalState            : string().calculated().ref(entitiesStatesRepository, false)
                                .description("State of this SLA item as reported in an external system (e.g. customer's ticketing system), used for synchronisation purposes. Derived by the server from the workflow state and cannot be supplied by clients."),
                ]),
                slaLimitInterface.model,
                object([
                        priceExcludingVat             : currency().minimum(0)
                                .description("Agreed price for this SLA item excluding VAT, expressed in the project's currency."),
                        priceIncludingVat             : currency().minimum(0)
                                .description("Agreed price for this SLA item including VAT, expressed in the project's currency."),

                        proposalPlannedAcceptationDate: dateTime()
                                .description("Planned date and time by which the customer is expected to accept the proposal for this SLA item."),
                        proposalPlannedDate           : dateTime()
                                .description("Planned date and time by which the proposal for this SLA item is to be submitted to the customer."),
                        servicePlannedDate            : dateTime()
                                .description("Planned date and time by which the service or solution for this SLA item is to be delivered."),
                        resolutionTime                : duration()
                                .description("Total time taken or allowed to resolve this SLA item, used for SLA compliance tracking."),
                ]).description("Shared interface model for all SLA-governed items (bugs, change requests, support requests). Captures SLA-specific tracking fields including customer identifiers, business priority, service type, billing data, pricing, limit tracking, workflow transition logs, and key planned dates.")

        )
                .denyRead(['billingData', 'controllingItems',
                           'limitItems', 'revisedName',
                           'proposalPlannedDate', 'ranking', 'resolutionTime',
                           'servicePlannedDate'],
                        ['sla#customer'])

                .json(false)
                .inputRule('refreshTaskPriority', ctx -> {
                    if (!ctx.isNew() && ctx.isChanged('customerPriority', 'parentMilestone')) {
                        updateSlaTask(ctx)
                    }
                })
                .saveRule(function('deduplicateTransitionLogs')
                        .name('Deduplicate Transition Logs')
                        .description("""\
Normalizes the server-managed transitionLogs collection. Older entities (and updates sent by clients \
before transitionLogs became calculated) can contain identical duplicated entries; they are collapsed \
here so the collection keeps only the real transitions."""), ctx -> {
                    ListExt<MapExt> logs = ctx.entityMap.list('transitionLogs')
                    if (logs == null || logs.size() < 2)
                        return

                    Set<String> seen = new HashSet<>()
                    boolean changed = false
                    Iterator<MapExt> iterator = logs.iterator()
                    while (iterator.hasNext()) {
                        if (!seen.add(transitionLogKey(iterator.next()))) {
                            iterator.remove()
                            changed = true
                        }
                    }
                    if (changed)
                        logs.removeLookupIds()
                })
                .initRule(function('copySlaItem')
                        .name('Copy SLA Item')
                        .description("""\
Synchronises the SLA item data to the shared SlaItemModel after each save. On creation, \
calls slaItemService.create with the item code, name, class type and all common SLA attributes \
exposed by SlaItemModel."""), ctx -> {
                    MapExt map = ctx.entityMap
                    String classType = ((ClassTypeHierarchy) ctx.repository.modelBean).getClassType()
                    Map patch = slaItemPatch(map)
                    patch.remove('workflow')
                    slaItemService.create([
                            "code"   : map.code,
                            classType: classType
                    ] + patch)
                })
                .saveRule(function('calculateActiveCompany'), ctx -> {
                    String state = ctx.entityMap.string('workflow.state')
                    List<String> customerStates = ['rejected',
                                                   'canceled',
                                                   'frozen',
                                                   'proposalSubmitted',
                                                   'proposalSupervised',
                                                   'appraisalSubmitted',
                                                   'appraisalSupervised',
                                                   'serviceDelivered',
                                                   'acceptationProtocolSent',
                                                   'supplementation',
                                                   'cooperation',
                                                   'inTesting']

                    List<String> switchingStates = ['freezeRequested',
                                                    'unfreezeRequested',
                                                    'cancelRequested']

                    if (state in customerStates)
                        ctx.entityMap.activeCompany = ctx.entityMap.company
                    else if (state in switchingStates) {
                        ctx.entityMap.activeCompany = permissionService.hasPrivilege('sla#customer') ? 'GTI' : ctx.entityMap.company
                    } else
                        ctx.entityMap.activeCompany = 'GTI'
                }).saveRule(function('copySlaItem')
                .name('Copy SLA Item')
                .description("""\
Synchronises the SLA item data to the shared SlaItemModel after each save. On update, \
calls slaItemService.update with the latest common SLA attributes exposed by SlaItemModel."""), ctx -> {
            MapExt map = ctx.entityMap
            Map patch = slaItemPatch(map)
            if (ctx.isChanged(patch.keySet()))
                slaItemService.update(map.code, patch)
        })


    }

    private static Map<String, Object> slaItemPatch(MapExt map) {
        MapExt workflow = map.map('workflow')
        String workflowId = workflow?.string('workflowId')
        String workflowState = workflow?.string('state')
        Map workflowData = null
        if (workflowId != null && workflowState != null) {
            workflowData = [
                    context   : workflowId + '-' + workflowState,
                    workflowId: workflowId,
                    state     : workflowState
            ]
        }
        return [
                name                 : map.name,
                parentProject        : map.parentProject,
                parentMilestone      : map.parentMilestone,
                parentSlaRequest     : map.parentSlaRequest,
                startDate            : map.startDate,
                dueDate              : map.dueDate,
                customerSlaId        : map.customerSlaId,
                customerInternalSlaId: map.customerInternalSlaId,
                businessPriority     : map.businessPriority,
                serviceType          : map.serviceType,
                externalState        : map.externalState,
                nextStepDate         : map.nextStepDate,
                supervisor           : map.supervisor,
                solver               : map.solver,
                limit                : map.limit,
                lob                  : map.lob,
                activeCompany        : map.activeCompany ?: 'GTI',
                workflow             : workflowData
        ]
    }

    private static String transitionLogKey(MapExt log) {
        return ['action', 'oldState', 'newState', 'created', 'createdBy', 'nextStepDate',
                'overstep', 'public', 'overstepTime', 'oldStateExternal', 'newStateExternal']
                .collect { String property -> String.valueOf(log.get(property)) }
                .join('\u0001')
    }

    protected void updateSlaTask(EntityContext ctx) {

        ctx.transactionContext.withUser(null, user -> {
            String slaCode = ctx.entity.code
            List<MapExt> tasks = taskService.repository.find(Filters.and(
                    Filters.eq('parentSlaRequest', slaCode),
                    Filters.in('workflow.state', ['initial', 'completed', 'inProgress', 'waiting', 'testing']),
            )).trackChanges(true).toArray()
            String customerPriority = ctx.entityMap.customerPriority
            MapExt priority = projectPriorityRepository.getByEntityId(customerPriority)

            for (task in tasks) {
                taskService.update(task, [
                        parentMilestone: ctx.entity.parentMilestone,
                        taskPriority   : priority?.taskPriority
                ])
            }
        })

    }

}

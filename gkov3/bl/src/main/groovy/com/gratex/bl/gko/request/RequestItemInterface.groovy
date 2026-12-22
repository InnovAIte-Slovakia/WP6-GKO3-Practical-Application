// Generated/modified by AI Kilo Code 7.8.27, used model litellm/deepseek-v4.1-flash
/*
Direct subclasses of BasicRequest
AbsenceRequest
BusinessTripRequest
DataAccessRequest
EmploymentTerminationRequest
LeaveRequest
NamedBasicRequest (base that other requests extend)

ToDo ?
Indirect subclasses (via the bases above)
BusinessTripCarRequest ← BusinessTripRequest
NamedBasicRequest → TaskBasicRequest → PurchaseRequest, SupportRequest, UserRightsRequest
NamedBasicRequest → TaskBasicRequest
NamedBasicRequest → EmploymentRequest, EmploymentRequestChange
*/

package com.gratex.bl.gko.request

import com.gratex.bl.dsl.DslObject
import com.gratex.bl.gko.ClassType
import com.gratex.bl.gko.CommentField
import com.gratex.bl.gko.CommentModel
import com.gratex.bl.gko.MigrationInterface
import com.gratex.bl.interfaces.persistence.EntityRepository
import com.gratex.bl.interfaces.security.UserInfoRepository
import com.gratex.bl.interfaces.service.EntityService
import com.gratex.bl.model.BaseHistoryStructure
import com.gratex.bl.model.EntityModel
import com.gratex.bl.interfaces.EntityContext
import com.gratex.bl.model.EventInterface
import com.gratex.bl.object.MapExt
import com.gratex.bl.utils.GkoUtils
import com.gratex.bl.workflow.model.WorkflowInterface
import groovy.transform.CompileStatic
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.context.annotation.Lazy
import org.springframework.stereotype.Component

import static com.gratex.bl.dsl.DslFactory.*

@CompileStatic
@Component
class RequestItemInterface extends EntityModel implements CommentField {

    private static final String GTI_TEAMLEADER_ROLE = 'GTI_TEAMLEADER'

    @Autowired
    EntityModel coreEntity

    @Autowired
    WorkflowInterface workflowInterface

    @Autowired
    UserInfoRepository userInfoRepository

    @Autowired
    EntityRepository divisionRepository,
                       departmentRepository

    @Autowired
    CommentModel commentModel

    @Autowired
    @Lazy
    EntityService requestItemService


    @Autowired
    BaseHistoryStructure baseHistoryStructure

    @Autowired
    MigrationInterface migrationInterface

    @Autowired
    EventInterface eventInterface

    @Autowired @Lazy
    EntityRepository entitiesStatesRepository

    DslObject historyModel() {
        DslObject eh = baseHistoryStructure.historyStructure().json(false)
        eh.properties([
                state : string().ref(entitiesStatesRepository,false)
        ])
        //overwriting global history object to use sub collection
        eh.sub ( collection('history').global(false).lazyLoad())
    }


    @Override
    def init() {
        from(coreEntity.model,
                migrationInterface.model,
                workflowInterface.model,
                eventInterface.model,
                object([
                        _history : array(historyModel()).skipHistory().calculated().internal()
                                .projectionExclude() //optimization for lists where only adding to tail is allowed
                                .framework(),
                        division           : string().ref(divisionRepository).calculated()
                                .name('Division')
                                .description('Division of the requester, populated automatically from the current user\'s profile at creation time'),
                        department         : string().ref(departmentRepository).calculated()
                                .name('Department')
                                .description('Department of the requester, populated automatically from the current user\'s profile at creation time'),
                        requester          : string().ref(userInfoRepository)
                                .name('Requester')
                                .description('User who submitted the request; defaults to the currently logged-in user if not explicitly specified'),
                        commentNote: commentField('comment', 'Comment', 'Free-text note attached to this project entity'),
                        approvers          : array(string().ref(userInfoRepository))
                                .name('Approvers')
                                .description('List of users authorized to approve this request; populated automatically based on the requester\'s division or department'),
                        approvedBy         : array(string().ref(userInfoRepository)).calculated()
                                .name('Approved By')
                                .description('List of users who have already approved this request; calculated and updated as approvals are recorded'),

                        // Derived from token bl#accessLevel/external; expose as read-only
                        isExternalRequester: bool().calculated()
                                .name('Is External Requester')
                                .description('Indicates whether the requester is an external user (derived from the access-level claim in the authentication token; read-only)')
                ]).name('Request Item Interface').description('Shared base interface mixed into all request entity types, providing common fields (requester, division, department, approvers, notes) and lifecycle rules for code generation, requester resolution, and request-item synchronization')
        ).json(false)
                .initRule(function('generateId')
                        .name('Generate Id')
                        .description('''Generates a unique entity code for the request by calling GkoUtils.generateEntityCode with the class type discriminator of the target entity (e.g. LE, BTR, DAR).
The code is written to the entity map and serves as the human-readable identifier for the request.'''), ctx -> {
                    String classType = ((ClassType) ctx.repository.modelBean).classType
                    Map map = (Map) ctx.entity
                    map.code = GkoUtils.generateEntityCode(ctx, classType)
                })
                .initRule(function("calculate")
                        .name('Calculate Defaults')
                        .description('''Populates division and department on the new request from the current user\'s profile stored in the transaction context when they were not explicitly provided on the input.
Sets the requester to the currently logged-in user if no requester was explicitly provided on the input.'''), ctx -> {
                    calculateRequestDefaults(ctx)
                })
                .inputRule(function("defaultRequester")
                        .name('Set Default Requester')
                        .description("""\
                        Sets the requester to the currently logged-in user when a new request is created without an explicit requester."""), ctx -> {
                    if (!ctx.isNew())
                        return

                    if (!ctx.valueMap.requester)
                        ctx.valueMap.requester = ctx.transactionContext.currentUser
                })
                .allowRead(['approvers', 'approvedBy'], ['@requester', '@approver'])
                .tokenPredicate('@requester', ctx -> {
                    ctx.transactionContext.currentUser == ctx.valueMap.requester
                })
                .tokenPredicate('@approver', ctx -> {
                    List approvers = (List) ctx.valueMap.approvers
                    approvers != null && approvers.contains(ctx.transactionContext.currentUser)
                })
                .saveRule(function('copyRequestItem')
                        .name('Copy Request Item')
                        .description('''Keeps the denormalized RequestItem summary record in sync with the actual request.
On creation (isNew), creates a new RequestItem with the request code, name, class type, current workflow state, and date/time fields.
On update, patches the existing RequestItem identified by the request code with the latest name, workflow state, and date/time fields.
The workflow is stored as a workflow object with the combined <workflowId>-<state> context code (resolved against AllEntitiesStates), workflowId and state matching the RequestItemModel workflow field.
Date/time fields are resolved by the concrete model bean via RequestItemDates.resolveRequestItemDates.'''), ctx -> {
                    MapExt map = ctx.entityMap
                    String classType = ((ClassType) ctx.repository.modelBean).classType
                    Map<String, Object> dates = ((RequestItemDates) ctx.repository.modelBean).resolveRequestItemDates(map, ctx.transactionContext)

                    MapExt workflow = map.map('workflow')
                    String workflowId = workflow?.string('workflowId')
                    String workflowState = workflow?.string('state')
                    Map<String, Object> workflowData = null
                    if (workflowId != null && workflowState != null) {
                        workflowData = new LinkedHashMap<String, Object>()
                        workflowData.put('context', workflowId + '-' + workflowState)
                        workflowData.put('workflowId', workflowId)
                        workflowData.put('state', workflowState)
                    }

                    if (ctx.isNew())
                        requestItemService.create(
                                [
                                        "code"    : map.code,
                                        "name"    : map.name,
                                        classType : classType,
                                        "division" : map.division,
                                        "department" : map.department,
                                        "approvers" : map.approvers,
                                        workflow  : workflowData
                                ] + dates
                        )
                    else
                        requestItemService.update(map.code,
                                [
                                        "name"    : map.name,
                                        "approvers" : map.approvers,
                                        workflow  : workflowData
                                ] + dates
                        )
                })
    }

    private static void calculateRequestDefaults(EntityContext ctx) {
        Map map = (Map) ctx.entity

        map.division = map.division ?: ctx.transactionContext.currentUserInfo.string('division')
        map.department = map.department ?: ctx.transactionContext.currentUserInfo.string('department')
        map.requester = map.requester ?: ctx.transactionContext.currentUser
    }

    void validateTeamLeaderRole(EntityContext ctx) {
        Map map = ctx.valueMap

        Object teamLeader = map.teamLeader
        String teamLeaderCode = teamLeader instanceof Map ? (String) ((Map) teamLeader).get('code') : teamLeader as String
        if (!teamLeaderCode) {
            return
        }

        MapExt teamLeaderEntity = userInfoRepository.getByEntityId(teamLeaderCode)
        if (teamLeaderEntity == null) {
            return
        }

        Object rolesValue = teamLeaderEntity.get('roles')
        List roles = rolesValue instanceof Collection ? (List) rolesValue : []
        boolean hasTeamLeaderRole = false
        for (Object role : roles) {
            String roleCode = role instanceof Map ? (String) ((Map) role).get('code') : role as String
            if (roleCode == GTI_TEAMLEADER_ROLE) {
                hasTeamLeaderRole = true
                break
            }
        }

        if (!hasTeamLeaderRole) {
            ctx.error("Team leader ${teamLeaderCode} must have the ${GTI_TEAMLEADER_ROLE} role")
        }
    }
}

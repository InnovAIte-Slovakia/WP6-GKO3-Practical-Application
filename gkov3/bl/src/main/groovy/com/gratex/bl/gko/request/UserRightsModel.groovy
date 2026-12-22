// Generated/modified by AI Kilo Code 7.8.27, used model litellm/deepseek-v4.1-flash
package com.gratex.bl.gko.request

import com.gratex.bl.gko.ClassType
import com.gratex.bl.interfaces.EntityContext
import com.gratex.bl.interfaces.RuleContext
import com.gratex.bl.interfaces.TransactionContext
import com.gratex.bl.interfaces.persistence.EntityRepository
import com.gratex.bl.interfaces.security.PermissionService
import com.gratex.bl.interfaces.security.UserInfoRepository
import com.gratex.bl.model.EntityModel
import com.gratex.bl.object.MapExt
import groovy.transform.CompileStatic
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.stereotype.Component

import static com.gratex.bl.dsl.DslFactory.*

@CompileStatic
@Component
class UserRightsModel extends EntityModel implements ClassType, RequestItemDates {
    @Autowired
    RequestItemInterface requestItemInterface

    @Autowired EntityRepository informationStoreTypeRepository
    @Autowired EntityRepository informationStoreRepository
    @Autowired EntityRepository userRightsTypeRepository
    @Autowired EntityRepository projectAllRepository
    @Autowired UserInfoRepository userInfoRepository
    @Autowired PermissionService permissionService

    @Autowired
    EntityRepository gkoUserInfoRepository

    // z administrators si vyberies jedneho solvera (solver je rola - field role na userovi)
    // administratori su z information store type

    @Override
    def init() {
        from(
                requestItemInterface.model,
                object([
                        requesters: array(string().ref(userInfoRepository))
                                .name('Requesters')
                                .description('Users for whom a separate user rights request should be created; one of them is assigned to the original request'),
                        dueDate: date()
                                .name('Due Date')
                                .description('Deadline by which the user rights should be provisioned, derived automatically from request processing rules'),
                        solver : string().ref(userInfoRepository)//solver je rola (na userovi field role), pouziva sa na vypocet
                                .name('Solver')
                                .description('User responsible for processing and fulfilling this user rights request'),
                        storeType : string().ref(informationStoreTypeRepository, [ 'projectRequired' ]).required()
                                .name('Store Type')
                                .description('Type of information store for which access rights are being requested; determines the responsible administrator and approver'),
                        store : string().ref(informationStoreRepository).required()
                                .name('Store')
                                .description('Specific information store instance to which access is being requested'),
                        project : string().ref(projectAllRepository)
                                .name('Project')
                                .description('Project associated with the access request; required when the selected store type mandates a project reference'),
                        rightsType : string().ref(userRightsTypeRepository).required()
                                .name('Rights Type')
                                .description('Level or type of access rights being requested for the specified information store'),
                        validTo : date()
                                .name('Valid To')
                                .description('Expiry date after which the granted access rights should be revoked'),
                        administrators: array(string().ref(gkoUserInfoRepository))
                                .name('Administrators')
                                .description('List of administrators assigned to oversee and manage the granted user rights for this store'),
                        userRightGroup: string().calculated()
                                .name('User Rights Group')
                                .description('Identifier of the split group; set on every user rights request created together to the code of the original request. The original request references its own code and split copies reference the original code, so all members can be fetched by filtering on this field')
                ]).name('User Rights').description('Represents a request for granting or modifying a user\'s access rights to a specific information store, including the rights type, validity period, and associated project')
        ).json(false)
                .inputRule(function('splitRequesters')
                        .name('Split Requesters')
                        .description('''On creation only, creates a separate user rights request for every user in requesters.
When requesters is empty, only the original user rights request for the requester is created.
When requesters is filled, the original request is assigned to one of them and a separate request is created for every remaining requester.
If the requester is present in requesters, the original request stays assigned to that requester; otherwise the first requester becomes the requester of the original request.
The original request stores its own code in the userRightGroup field and every split copy stores the original code, so the whole split group can be fetched by filtering on userRightGroup.
Clears the requesters field after splitting.'''), { RuleContext ctx ->
                    split(ctx)
                })
                .tokenPredicate('@solver', ctx -> {
                    ctx.transactionContext.currentUser == ctx.valueMap.solver
                })
                .tokenPredicate('@administrator', ctx -> {
                    isAdministrator(ctx)
                })
    }

    private static void split(RuleContext ctx) {
        if (!ctx.isNew()) {
            return
        }

        if (!ctx.valueMap.userRightGroup) {
            ctx.valueMap.userRightGroup = ctx.valueMap.code
        }

        List<String> requesters = getRequestersForSplit(ctx)
        ctx.valueMap.requesters = null

        if (!requesters) {
            return
        }

        String requester = participantCode(ctx.valueMap.requester)
        if (requester != null && requesters.remove(requester)) {
            // the requester already owns the original request
        } else {
            ctx.valueMap.requester = requesters.remove(0)
        }

        Map<String, Object> copy = getCopyOfEntity(ctx)

        requesters.each { String p ->
            copy.requester = p
            ctx.service.create(copy)
        }
    }

    private static List<String> getRequestersForSplit(RuleContext ctx) {
        return participantCodes(ctx.valueMap.requesters).unique() as List<String>
    }

    private static String participantCode(Object value) {
        if (value instanceof Map) return (value as Map).get('code') as String
        return value as String
    }

    private static List<String> participantCodes(Object value) {
        if (!(value instanceof Collection)) return Collections.emptyList()
        return ((Collection) value)
                .collect { Object item -> participantCode(item) }
                .findAll { String code -> code != null } as List<String>
    }

    private static Map<String, Object> getCopyOfEntity(RuleContext ctx) {
        def original = ctx.valueMap
        return [
                dueDate       : original.dueDate,
                solver        : original.solver,
                storeType     : original.storeType,
                store         : original.store,
                project       : original.project,
                rightsType    : original.rightsType,
                validTo       : original.validTo,
                administrators: original.administrators,
                userRightGroup: original.code,
        ] as Map<String, Object>
    }

    private boolean isAdministrator(EntityContext ctx) {
        String currentUser = ctx.transactionContext.currentUser
        if (!currentUser) {
            return false
        }

        List<String> administrators = resolveStoreTypeAdministrators(ctx.valueMap.storeType)
        if (!administrators) {
            return false
        }

        if (administrators.contains(currentUser)) {
            return true
        }

        String login = userInfoRepository.getByEntityId(currentUser)?.get('login') as String
        if (login && administrators.contains(login)) {
            return true
        }

        return permissionService.hasRole(administrators as String[])
    }

    private List<String> resolveStoreTypeAdministrators(Object storeTypeValue) {
        String storeTypeCode
        if (storeTypeValue instanceof Map) {
            storeTypeCode = (storeTypeValue as Map).get('code') as String
        } else {
            storeTypeCode = storeTypeValue as String
        }

        if (!storeTypeCode) {
            return Collections.emptyList()
        }

        def storeType = informationStoreTypeRepository.getByEntityId(storeTypeCode)
        Object administrators = storeType?.get('administrators')
        if (!administrators) {
            return Collections.emptyList()
        }

        if (administrators instanceof Collection) {
            return participantCodes(administrators)
        }

        List<String> result = []
        (administrators as String).split(',').each { String it ->
            String trimmed = it.trim()
            if (trimmed) {
                result.add(trimmed)
            }
        }
        return result
    }


    @Override
    Map<String, Object> resolveRequestItemDates(MapExt map, TransactionContext tctx) {
        def timeTo = map.date('validTo')
        return [
            startDate: null,
            dueDate  : map.get('dueDate'),
            timeFrom: null,
            timeTo  : tctx.getLocalDateTime(timeTo ? timeTo.plusDays(1) : null),
        ]
    }

    @Override
    String getClassType() { 'UR' }
}

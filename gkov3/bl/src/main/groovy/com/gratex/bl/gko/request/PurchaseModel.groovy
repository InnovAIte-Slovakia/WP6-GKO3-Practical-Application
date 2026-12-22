// Generated/modified by AI Kilo Code 7.8.27, used model litellm/deepseek-v4.1-flash
package com.gratex.bl.gko.request

import com.gratex.bl.gko.ClassType
import com.gratex.bl.interfaces.RuleContext
import com.gratex.bl.interfaces.TransactionContext
import com.gratex.bl.interfaces.persistence.EntityRepository
import com.gratex.bl.interfaces.security.UserInfoRepository
import com.gratex.bl.model.EntityModel
import com.gratex.bl.object.MapExt
import groovy.transform.CompileStatic
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.stereotype.Component

import static com.gratex.bl.dsl.DslFactory.*

@CompileStatic
@Component
class PurchaseModel extends EntityModel implements ClassType, RequestItemDates {
    @Autowired
    RequestItemInterface requestItemInterface

    @Autowired
    UserInfoRepository userInfoRepository

    @Autowired
    EntityRepository purchaseTypeRepository

    @Override
    def init() {
        from(requestItemInterface.model,
                object([ 
                        name: string().resolve().required()
                                .name('Name')
                                .description('Short descriptive name of the item or service to be purchased'),
                        requesters: array(string().ref(userInfoRepository))
                                .name('Requesters')
                                .description('Users for whom a separate purchase request should be created; one of them is assigned to the original request'),
                        dueDate: date()
                                .name('Due Date')
                                .description('Target date by which the purchase should be completed, derived from request processing rules'),
                        solver : string().ref(userInfoRepository)
                                .name('Solver')
                                .description('User responsible for fulfilling and processing this purchase request'),
                        purchaseGroup: string().calculated()
                                .name('Purchase Group')
                                .description('Identifier of the split group; set on every purchase request created together to the code of the original request. The original request references its own code and split copies reference the original code, so all members can be fetched by filtering on this field'),
                        purchaseType: string().ref(purchaseTypeRepository)
                                .name('Purchase Type')
                                .description('Category of the purchase (e.g. hardware, software, service) that classifies the request for processing'),
                ]).name('Purchase').description('Represents a purchase request for a specific item or service, supporting split creation across multiple requesters and tracking the responsible solver through the approval workflow'))
                .inputRule(function('splitRequesters')
                        .name('Split Requesters')
                        .description('''On creation only, creates the split purchase requests for the extra requesters.
When requesters is empty, only the original purchase request for the requester is created.
When requesters is filled, the original purchase request is assigned to one of them and a separate purchase request is created for every remaining requester.
If the requester is present in requesters, the original request stays assigned to that requester; otherwise the first requester becomes the requester of the original request.
The original request stores its own code in the purchaseGroup field and every split copy stores the original code, so the whole split group can be fetched by filtering on purchaseGroup.
Clears the requesters field after splitting.'''), { RuleContext ctx ->
                    split(ctx)
                })
                .json(false)
                .tokenPredicate('@solver', ctx -> {
                    ctx.entityMap.solver == ctx.transactionContext.currentUser
                })
    }

    private static void split(RuleContext ctx) {
        if (!ctx.isNew()) {
            return
        }

        if (!ctx.valueMap.purchaseGroup) {
            ctx.valueMap.purchaseGroup = ctx.valueMap.code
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
                name         : original.name,
                dueDate      : original.dueDate,
                solver       : original.solver,
                purchaseType : original.purchaseType,
                purchaseGroup: original.code
        ] as Map<String, Object>
    }

    @Override
    Map<String, Object> resolveRequestItemDates(MapExt map, TransactionContext tctx) {
        return [
            startDate: null,
            dueDate  : map.get('dueDate'),
            timeFrom: null,
            timeTo  : null
        ]
    }

    @Override
    String getClassType() { 'PUR' }
}

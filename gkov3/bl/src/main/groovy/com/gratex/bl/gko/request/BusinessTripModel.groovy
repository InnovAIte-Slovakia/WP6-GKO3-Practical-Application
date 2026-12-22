// Generated/modified by AI Kilo Code 7.8.1-gratex-019, used model litellm/deepseek-v4.1-flash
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
import org.springframework.context.annotation.Lazy
import org.springframework.stereotype.Component

import java.time.LocalDateTime

import static com.gratex.bl.dsl.DslFactory.*

@CompileStatic
@Component
class BusinessTripModel extends EntityModel implements ClassType, RequestItemDates {

    @Autowired
    RequestItemInterface requestItemInterface

    @Autowired
    EntityRepository meansOfTransportRepository

    @Autowired
    @Lazy
    EntityRepository businessTripRepository

    @Autowired
    @Lazy
    EntityRepository businessTripCarRepository

    @Autowired
    UserInfoRepository userInfoRepository

    @Override
    def init() {
        from(
                requestItemInterface.model,
                object([
                        dateFrom        : date().calculated()
                                .name('Date From')
                                .description('Start date of the business trip, derived automatically from the timeFrom field'),
                        dateTo          : date().calculated()
                                .name('Date To')
                                .description('End date of the business trip, derived automatically from the timeTo field'),
                        timeFrom        : dateTime().required()
                                .name('Time From')
                                .description('Exact departure date and time of the business trip; must be earlier than timeTo'),
                        timeTo          : dateTime().required()
                                .name('Time To')
                                .description('Exact return date and time of the business trip; must be later than timeFrom'),
                        meansOfTransport: string().ref(meansOfTransportRepository).required()
                                .name('Means Of Transport')
                                .description('Mode of transport used for the business trip (e.g. company car, plane, train, bus)'),
                        destinationCity : string().required()
                                .name('Destination City')
                                .description('City or location that is the primary destination of the business trip'),
                        customerName    : string()
                                .name('Customer Name')
                                .description('Name of the customer or partner being visited during the business trip'),
                        foreignTrip     : bool()
                                .name('Foreign Trip')
                                .description('Indicates whether the business trip destination is abroad, which may affect allowances and documentation requirements'),
                        requesters      : array(string().ref(userInfoRepository))
                                .name('Requesters')
                                .description('Users for whom a separate business trip request should be created; one of them is assigned to the original request'),
                        dateFromReal    : dateTime()
                                .name('Date From Real')
                                .description('Actual departure date and time as recorded after the trip is realized; required when the trip moves to the realized state'),
                        dateToReal      : dateTime()
                                .name('Date To Real')
                                .description('Actual return date and time as recorded after the trip is realized; required when the trip moves to the realized state'),
                        businessTrip    : string().ref(businessTripRepository).calculated()
                                .name('Business Trip')
                                .description('Reference to the original business trip request from which this record was split when multiple requesters were specified'),
                        businessTripGroup: string().calculated()
                                .name('Business Trip Group')
                                .description('Identifier of the split group; set on every business trip request created together to the code of the original request. The original request references its own code and split copies reference the original code, so all members can be fetched by filtering on this field'),
                        businessTripCar : string().ref(businessTripCarRepository).calculated()
                                .name('Business Trip Car')
                                .description('Reference to the associated business trip car request created when the means of transport is a company car'),
                ]).name('Business Trip').description('Represents an employee business trip request with departure and return times, destination, transport mode, and optional multi-person split into individual trip records')
        ).initRule(function('validateAndDeriveDates')
                .name('Validate And Derive Dates')
                .description('''Validates that timeFrom is strictly before timeTo; throws an IllegalArgumentException if the order is violated.
When both times are provided, derives dateFrom and dateTo by extracting the date part of timeFrom and timeTo respectively.'''), { ctx ->
            def e = ctx.valueMap

            if (e.timeFrom && e.timeTo) {
                LocalDateTime from = (LocalDateTime) e.timeFrom
                LocalDateTime to = (LocalDateTime) e.timeTo

                if (!from.isBefore(to)) {
                    throw new IllegalArgumentException('timeFrom must be before timeTo')
                }

                e.dateFrom = ctx.transactionContext.getLocalDate(from)
                e.dateTo =  ctx.transactionContext.getLocalDate(to)
            }
        }).inputRule(function('splitRequesters')
                .name('Split Requesters')
                .description('''On creation only, creates the split business trip requests for the requesters.
When requesters is empty, only the original business trip request for the requester is created.
When requesters is filled, the original business trip request is assigned to one of them and a separate business trip request is created for every remaining requester.
If the requester is present in requesters, the original request stays assigned to that requester; otherwise the first requester becomes the requester of the original request.
The original request stores its own code in the businessTripGroup field and every split copy stores the original code, so the whole split group can be fetched by filtering on businessTripGroup.
Clears the requesters field after splitting.'''), { RuleContext ctx ->
            split(ctx)
        }).json(false)
    }

    @Override
    String getClassType() { 'BTR' }

    @Override
    Map<String, Object> resolveRequestItemDates(MapExt map, TransactionContext tctx) {
        [
            startDate: map.get('dateFrom'),
            dueDate  : map.get('dateTo'),
            timeFrom: map.get('timeFrom'),
            timeTo  : map.get('timeTo')
        ]
    }

    protected void split(RuleContext ctx) {
        if (!ctx.isNew()) {
            return
        }

        if (!ctx.valueMap.businessTripGroup) {
            ctx.valueMap.businessTripGroup = ctx.valueMap.code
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

    /**
     * Resolves a reference value to its entity code. Rule contexts may expose references
     * either as plain codes or as maps with a {@code code} entry.
     */
    protected static String participantCode(Object value) {
        if (value instanceof Map) return (value as Map).get('code') as String
        return value as String
    }

    /**
     * Resolves a collection of reference values to their entity codes.
     */
    protected static List<String> participantCodes(Object value) {
        if (!(value instanceof Collection)) return Collections.emptyList()
        return ((Collection) value)
                .collect { Object item -> participantCode(item) }
                .findAll { String code -> code != null }
    }

    private static Map<String, Object> getCopyOfEntity(RuleContext ctx) {
        def original = ctx.valueMap
        return [
                timeFrom         : original.timeFrom,
                timeTo           : original.timeTo,
                destinationCity  : original.destinationCity,
                customerName     : original.customerName,
                foreignTrip      : original.foreignTrip,
                meansOfTransport : original.meansOfTransport,
                businessTrip     : original.code,
                businessTripGroup: original.code,
        ] as Map<String, Object>
    }
}

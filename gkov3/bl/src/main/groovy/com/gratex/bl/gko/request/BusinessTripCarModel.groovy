// Generated/modified by AI Kilo Code 7.8.40, used model litellm/deepseek-v4.1-flash
package com.gratex.bl.gko.request

import com.gratex.bl.dsl.DslObject
import com.gratex.bl.gko.ClassType
import com.gratex.bl.interfaces.RuleContext
import com.gratex.bl.interfaces.service.EntityService
import com.gratex.bl.object.MapExt
import com.mongodb.client.model.Filters
import groovy.transform.CompileStatic
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.context.annotation.Lazy
import org.springframework.stereotype.Component

import static com.gratex.bl.dsl.DslFactory.*

/**
 * BusinessTripCarRequest extends BusinessTripRequest -> compose BusinessTripModel + car-specific fields
 */
@CompileStatic
@Component
class BusinessTripCarModel extends BusinessTripModel implements ClassType {
    static final String MEANS_OF_CAR = 'CAR'

    @Autowired
    @Lazy
    EntityService businessTripService


    @Override
    def init() {
        // Build the base model through super.init() so the inherited input rules (including the
        // splitRequesters rule) are bound to this instance and dispatch to the BTRC split override.
        // Using businessTripModel.model instead would bind them to the base bean and silently skip
        // the passenger split for company-car requests.
        DslObject base = (DslObject) super.init()

        DslObject result = from(base,
                object([
                        passengers          : array(string().ref(userInfoRepository))
                                .name('Passengers')
                                .description('List of colleagues sharing this company-car trip; on creation a separate car trip request is generated for each passenger'),
                        destinationStreet   : string().required()
                                .name('Destination Street')
                                .description('Street address of the trip destination, used for route planning and odometer tracking'),
                        registrationNumber  : string().required()
                                .name('Registration Number')
                                .description('Licence plate number of the company car used for this business trip'),
                        initialOdometerValue: int32().minimum(1)
                                .name('Initial Odometer Value')
                                .description('Odometer reading (in km) at the start of the trip, used together with the final reading to calculate total distance; required when the trip is realized'),
                        finalOdometerValue  : int32().minimum(1)
                                .name('Final Odometer Value')
                                .description('Odometer reading (in km) at the end of the trip, recorded after the trip is completed; required when the trip is realized'),
                        distance            : int32().minimum(1)
                                .name('Distance')
                                .description('Total distance driven during the trip in kilometres, calculated from initial and final odometer values'),
                        meansOfTransport    : string().ref(meansOfTransportRepository).calculated().required()
                                .name('Means Of Transport')
                                .description('Mode of transport; always set to CAR automatically by the initRule, overriding any other selection'),
                        businessTrips       : array(string().ref(businessTripRepository)).calculated()
                                .name('Business Trips')
                                .description('Business trip requests created by splitting this car trip request, one for each passenger'),
                ]).name('Business Trip Car').description('Extends the standard business trip request with company-car-specific details (passengers, licence plate, odometer readings, distance); means of transport is always locked to CAR')
        ).exclude([
                'requesters', 'businessTrip', 'businessTripGroup', 'businessTripCar'
        ]).initRule(function('meansOfTransport')
                .name('Set Means Of Transport')
                .description('Unconditionally sets the meansOfTransport field to CAR, ensuring all business trip car requests are correctly categorized regardless of the value provided on input'), { ctx ->
            ctx.valueMap.meansOfTransport = MEANS_OF_CAR
        }).readRule(function('resolveBusinessTrips')
                .name('Resolve Business Trips')
                .description('''\
Loads all business trip requests whose businessTripCar field references this car trip request and exposes their codes
in the calculated businessTrips array. The array is derived on read, so it always reflects the current split result.'''), { RuleContext ctx ->
            if(!ctx.isFind()) {
                MapExt entity = ctx.entityMap
                String code = entity.string('code')

                entity.businessTrips = code
                        ? businessTripRepository.find(Filters.eq('businessTripCar', code))
                        .securityFilter(false)
                        .toArray()
                        .collect { MapExt trip -> trip.string('code') }
                        : []
            }
        }).json(false)

    }

    @Override
    String getClassType() { 'BTRC' }

    @Override
    protected void split(RuleContext ctx) {
        List<String> passengers = getNewPassengersForSplit(ctx)

        if (!passengers) {
            return
        }

        def copy = getCopyOfEntity(ctx)

        passengers.each { String r ->
            if (childTripExists(ctx, r)) {
                return
            }
            copy.requester = r
            businessTripService.create(copy)
        }
    }

    /**
     * Returns passengers that were added in this request and do not have a split business trip yet.
     * On creation all passengers except the requester are returned. On update only passengers that
     * are not present in the persisted original are returned, so new participants get their own
     * business trip while removed passengers are left untouched.
     */
    private static List<String> getNewPassengersForSplit(RuleContext ctx) {
        List<String> passengers = participantCodes(ctx.valueMap.passengers)

        if (!passengers) {
            return Collections.emptyList()
        }

        String requester = participantCode(ctx.valueMap.requester)
        List<String> originalPassengers = participantCodes(ctx.originalValueMap?.passengers)

        return passengers.findAll { String it ->
            it != requester && !originalPassengers.contains(it)
        }.unique()
    }

    /**
     * Guards the split against duplicates. A business trip for the same car trip and requester
     * must exist at most once.
     */
    private boolean childTripExists(RuleContext ctx, String requester) {
        String code = (String) ctx.valueMap.get('code')

        if (!code) {
            return false
        }

        return !businessTripRepository
                .find(Filters.and(
                        Filters.eq('businessTripCar', code),
                        Filters.eq('requester', requester)))
                .securityFilter(false)
                .toArray()
                .isEmpty()
    }

    private static Map<String, Object> getCopyOfEntity(RuleContext ctx) {
        def original = ctx.valueMap
        return [
                timeFrom            : original.timeFrom,
                timeTo              : original.timeTo,
                destinationCity     : original.destinationCity,
                customerName        : original.customerName,
                foreignTrip         : original.foreignTrip,
                meansOfTransport    : MEANS_OF_CAR,
                businessTripCar     : original.code
        ] as Map<String, Object>
    }
}

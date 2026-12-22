// Generated/modified by AI Kilo Code 7.4.22-gratex-016, used model deepseek-v4.1-flash
package com.gratex.bl.config

import groovy.transform.CompileStatic

/**
 * Next step date configuration (legacy SLA NSDC) replicated on every created project.
 *
 * The template is the legacy {@code nsdc.json} dump: one NSDC record with
 * {@code code/name = UNQ} and an ordered list of {@code items}. The GKOv3 entity stores a
 * single rule per record (the legacy {@code items} array was flattened into scalar
 * properties and {@code projects} became the required {@code project} reference), so every
 * item below becomes one {@code /mt/next-step-date-config/} record per project.
 *
 * The constants are intentionally explicit: this is the single place where the next step
 * date behaviour applied to every project is visible.
 *
 * Generated/modified by AI Kilo Code 7.4.22-gratex-016, used model deepseek-v4.1-flash
 */
@CompileStatic
class NextStepDateConfig {

    /** Display name (and legacy code) of the NSDC configuration, used as the record name prefix. */
    static final String CONFIGURATION_NAME = 'UNQ'

    /** Legacy NSDC had no business-hours flag; the calculation uses plain hours. */
    static final boolean BUSINESS_HOURS = false

    /** Legacy NSDC did not distinguish 24x7 critical incidents. */
    static final boolean CRITICAL_24X7 = false

    /** The configuration must be active in the constructed snapshot. */
    static final boolean DISABLED = false

    /**
     * One flattened next step date rule, mirroring a single entry of the legacy NSDC
     * {@code items} array.
     */
    static final class Item {

        /** Human-readable description of the rule (used in test logging only). */
        final String description

        /** Legacy service type codes this rule applies to; empty means all service types. */
        final List<String> serviceTypes

        /** Workflow action names this rule applies to; empty means all actions. */
        final List<String> actions

        /** Source workflow states this rule applies to; empty means all states. */
        final List<String> fromStates

        /** Business hours to add to the current transaction time. */
        final Integer hours

        /** Business hours to add on top of the remaining business time. */
        final Integer cumulatedHours

        /** SLA item date/time property used as the next step date. */
        final String property

        /** Clears the next step date. */
        final boolean unset

        /** Recomputes the next step date from the previous transition. */
        final boolean previous

        Item(Map values) {
            this.description = values['description'] as String
            this.serviceTypes = (values['serviceTypes'] ?: []) as List<String>
            this.actions = (values['actions'] ?: []) as List<String>
            this.fromStates = (values['fromStates'] ?: []) as List<String>
            this.hours = values['hours'] as Integer
            this.cumulatedHours = values['cumulatedHours'] as Integer
            this.property = values['property'] as String
            this.unset = values['unset'] == Boolean.TRUE
            this.previous = values['previous'] == Boolean.TRUE
        }

    }

    /**
     * The legacy NSDC item list, in the same order as {@code nsdc.json}:
     *
     * <ol>
     *   <li>{@code create} — adds 4 business hours</li>
     *   <li>registration/lifecycle actions — clears the next step date ({@code unset})</li>
     *   <li>{@code acceptService}, {@code doNotAcceptService} from the delivered states — clears it</li>
     *   <li>{@code solutionToProgress} from {@code serviceNotAccepted} — clears it</li>
     *   <li>{@code deliverService} from the proposal/solution states — adds 20 business hours</li>
     *   <li>cancel/freeze rejections — reuses the previous next step date ({@code previous})</li>
     *   <li>{@code acceptFreeze}, {@code rejectUnfreeze} — uses the {@code unfreezePlannedDate} property</li>
     * </ol>
     *
     * Each item sets at most one control source ({@code property}, {@code unset} or
     * {@code previous}) and, when it does not control the date, a number of hours, as
     * required by the 'Validate Item Calculation Sources' input validation.
     */
    static final List<Item> ITEMS = [
            new Item([
                    description : 'Create action adds 4 business hours',
                    serviceTypes: ['INF'],
                    actions     : ['create'],
                    hours       : 4,
            ]),
            new Item([
                    description : 'Registration and lifecycle actions clear the next step date',
                    serviceTypes: ['INF'],
                    actions     : ['register', 'reject', 'backToRegistered', 'requestSupplementation',
                                   'provideSupplementation', 'requestCooperation', 'provideCooperation',
                                   'requestCancel', 'acceptCancel', 'requestFreeze', 'requestUnfreeze'],
                    unset       : true,
            ]),
            new Item([
                    description : 'Service acceptation clears the next step date',
                    serviceTypes: ['INF'],
                    actions     : ['acceptService', 'doNotAcceptService'],
                    fromStates  : ['serviceDelivered', 'acceptationProtocolSent'],
                    unset       : true,
            ]),
            new Item([
                    description : 'Moving a not-accepted service back to progress clears the next step date',
                    serviceTypes: ['INF'],
                    actions     : ['solutionToProgress'],
                    fromStates  : ['serviceNotAccepted'],
                    unset       : true,
            ]),
            new Item([
                    description : 'Service delivery adds 20 business hours',
                    serviceTypes: ['INF'],
                    actions     : ['deliverService'],
                    fromStates  : ['proposalFinished', 'solutionInProgress'],
                    hours       : 20,
            ]),
            new Item([
                    description : 'Cancel/freeze rejections reuse the previous next step date',
                    serviceTypes: ['INF'],
                    actions     : ['rejectCancel', 'rejectFreeze', 'acceptUnfreeze'],
                    previous    : true,
            ]),
            new Item([
                    description : 'Freeze acceptation uses the unfreeze planned date',
                    serviceTypes: ['INF'],
                    actions     : ['acceptFreeze', 'rejectUnfreeze'],
                    property    : 'unfreezePlannedDate',
            ]),
    ]

}

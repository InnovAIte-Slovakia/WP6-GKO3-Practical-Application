// Generated/modified by AI Kilo Code 7.4.22-gratex-016, used model google/claude-sonnet-5-5
package com.gratex.bl.sla.bridge

import groovy.transform.CompileStatic

/**
 * Body of the request sent to sla-bridge. Serialized to JSON as is.
 */
@CompileStatic
class SlaBridgeEvent {

    /** Id of the queued event, stable between retries, so the bridge can deduplicate. */
    String eventId

    /** The class type of the changed entity: SBUG, SCHR, SSUP, ISU or TSK. */
    String classType

    /** Id of the changed entity. */
    String entityId

    /** Only the changed properties of the entity, with their NEW values (null value = the property was cleared). */
    Map diff

    /** Workflow action that caused the change, null for a plain update. */
    String action

    /** True when the entity was created by the change. */
    Boolean created

    /** User who made the change. */
    String user

    /** Properties the bridge needs for decisions, after the change (changed or not). */
    Map entity

    /** The same properties before the change, null for a created entity. */
    Map before

    /** Parent project: code, providerCompany, customer, applicationFeatures. */
    Map project


    @Override
    String toString() {
        return "SlaBridgeEvent[eventId=$eventId, classType=$classType, entityId=$entityId, action=$action]"
    }
}

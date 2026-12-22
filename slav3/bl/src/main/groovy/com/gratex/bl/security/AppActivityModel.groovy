// Modified by AI Kilo Code, used model google/claude-sonnet-5-5: activities defined with DslActivities
package com.gratex.bl.security

import com.gratex.bl.model.ActivityModel
import com.gratex.bl.model.SecurityModel
import groovy.transform.CompileStatic
import org.springframework.stereotype.Component

import static com.gratex.bl.dsl.DslFactory.*

@CompileStatic
@Component
class AppActivityModel extends ActivityModel {
        @Override
        def init() {
                activities(
                        activity('slaCustomer').tokens('sla#customer'),
                        activity('gtiMember').tokens('pm#office', 'sla#office', 'pm#controlling', 'pm#read', 'pm#write')
                )
        }
}

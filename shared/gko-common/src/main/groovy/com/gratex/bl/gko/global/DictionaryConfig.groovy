package com.gratex.bl.gko.global

import groovy.transform.CompileStatic
import org.springframework.boot.context.event.ApplicationReadyEvent
import org.springframework.context.event.EventListener
import org.springframework.stereotype.Component

/**
 * Custom dictionary entries for main application.
 * Add or override entries from gko-common here.
 */
@CompileStatic
@Component
class DictionaryConfig {
    
    @EventListener(ApplicationReadyEvent)
    void init() {
        // Add custom entries here to override gko-common defaults
        // Format: '{WorkflowClassName}.{stateName}' -> 'Display Name'
        // Example:
        // Dictionary.registerCustom([
        //     'TaskWorkflow.initial': 'Custom Initial Name'
        // ])
    }
}
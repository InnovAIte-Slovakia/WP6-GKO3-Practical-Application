// Generated/modified by AI Kilo Code 7.8.40, used model litellm/google/claude-sonnet-5-5
package com.gratex.bl.controller

import com.gratex.bl.gko.notification.NotificationAllowedSetService
import com.gratex.bl.interfaces.service.EntityService
import groovy.transform.CompileStatic
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.http.HttpStatus
import org.springframework.http.MediaType
import org.springframework.http.ResponseEntity
import org.springframework.stereotype.Controller
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RequestParam
import org.springframework.web.bind.annotation.ResponseBody

/**
 * Read endpoint of the allowed set: the triggers of one notification profile the current user may
 * switch off or on again. The user changes the choice by saving an override on
 * {@code common/notification-override}; this endpoint only reads.
 *
 * <p>GET {@code /notification/allowed-set?profile=<profile code>}</p>
 *
 * <p>Generated/modified by AI Kilo Code 7.8.40, used model litellm/google/claude-sonnet-5-5</p>
 */
@Controller
@CompileStatic
@RequestMapping(value = "/notification/allowed-set")
class NotificationAllowedSetController {

    @Autowired
    EntityService gkoUserInfoService

    @Autowired
    NotificationAllowedSetService notificationAllowedSetService

    @ResponseBody
    @GetMapping(produces = MediaType.APPLICATION_JSON_VALUE)
    ResponseEntity<Object> view(@RequestParam(value = 'profile', required = false) String profile) {
        if (profile == null || profile.trim().isEmpty()) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body([message: 'Parameter profile is required'] as Object)
        }
        Map view = notificationAllowedSetService.view(profile, gkoUserInfoService.tctx())
        if (view == null) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body([message: "Profile ${profile} not found".toString()] as Object)
        }
        return ResponseEntity.ok(view as Object)
    }
}

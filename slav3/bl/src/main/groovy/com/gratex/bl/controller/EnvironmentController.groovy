// Generated/modified by AI Kilo Code 7.8.27-gratex-028, used model litellm/deepseek-v4.1-flash
package com.gratex.bl.controller

import com.gratex.bl.application.ApplicationEnvironment
import com.gratex.bl.buildinfo.BuildInfo
import com.gratex.bl.etag.BuildInfoETag
import com.gratex.bl.interfaces.TransactionContext
import com.gratex.bl.interfaces.security.PermissionService
import com.gratex.bl.interfaces.security.SecurityPrivilege
import com.gratex.bl.interfaces.security.SecurityPrivilegeCacheProvider
import com.gratex.bl.interfaces.security.UserRoleRepository
import com.gratex.bl.interfaces.service.EntityService
import com.gratex.bl.service.JsonEntityService
import groovy.transform.CompileStatic
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.http.MediaType
import org.springframework.stereotype.Controller
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.ResponseBody


@Controller
@CompileStatic
@RequestMapping(value = "/environment")
class EnvironmentController {

    @Autowired
    BuildInfo buildInfo

    @Autowired
    BuildInfoETag buildInfoETag

    @Autowired
    EntityService slaUserInfoService

    @Autowired
    SecurityPrivilegeCacheProvider securityPrivilegeCacheProvider

    @Autowired
    PermissionService permissionService

    @Autowired
    UserRoleRepository userRoleRepository

    @Autowired
    ApplicationEnvironment applicationEnvironment


    @ResponseBody
    @GetMapping(value = "/envInfo", produces = MediaType.APPLICATION_JSON_VALUE)
    def envInfo() {
        def e = System.getenv()
        def p = System.getProperties()
        [
            'env' : e,
            'properties' : p
        ]
    }

    @ResponseBody
    @GetMapping(value = "/info", produces = MediaType.APPLICATION_JSON_VALUE)
    def info() {

        TransactionContext tctx =  slaUserInfoService.tctx()

        def currentUser = tctx.currentUser


            def usr = slaUserInfoService.getByEntityId(currentUser)
            def user = usr as Map

            user.uid = user.login //for backward UI fw compatibility

            def tokens = []
            securityPrivilegeCacheProvider.forEach {
                SecurityPrivilege securityToken ->
                    if (permissionService.hasPrivilege([securityToken.token]))
                        tokens << securityToken.token

            }

            Set activities = new HashSet()
            tctx.currentUserInfo.roles.each { it ->
                def role = userRoleRepository.getByEntityId( it.toString() )
                ((List) ((Map)role)?.activities).each { activities.add(it)}
            }

            return [
                    buildInfo : buildInfo.getVersion(),
                    languages : applicationEnvironment.allowedLanguageIds(),
                    defaultLanguage : applicationEnvironment.defaultLanguageId,
                    tokens : tokens,
                    activities : activities,
                    userInfo : usr
            ]
    }

}
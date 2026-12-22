// Generated/modified by AI Kilo Code 7.8.27-gratex-028, used model litellm/deepseek-v4.1-flash
package com.gratex.bl.controller

import com.gratex.bl.application.ApplicationEnvironment
import com.gratex.bl.buildinfo.BuildInfo
import com.gratex.bl.etag.BuildInfoETag
import com.gratex.bl.gko.request.ApproverResolver
import com.gratex.bl.interfaces.TransactionContext
import com.gratex.bl.interfaces.security.PermissionService
import com.gratex.bl.interfaces.security.SecurityPrivilege
import com.gratex.bl.interfaces.security.SecurityPrivilegeCacheProvider
import com.gratex.bl.interfaces.security.UserInfoRepository
import com.gratex.bl.interfaces.security.UserRoleRepository
import com.gratex.bl.interfaces.service.EntityService
import com.gratex.bl.object.MapExt
import com.gratex.bl.util.Assert
import com.gratex.bl.util.CloneUtils
import groovy.transform.CompileStatic
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.beans.factory.annotation.Value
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
    EntityService gkoUserInfoService

    @Autowired
    UserInfoRepository userInfoRepository

    @Autowired
    SecurityPrivilegeCacheProvider securityPrivilegeCacheProvider

    @Autowired
    PermissionService permissionService

    @Autowired
    UserRoleRepository userRoleRepository

    @Autowired
    ApplicationEnvironment applicationEnvironment

    @Autowired
    ApproverResolver approverResolver

    @Value('${spring.servlet.multipart.max-file-size}')
    String maxFileSize

    @Value('${spring.servlet.multipart.max-request-size}')
    String maxRequestSize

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

        TransactionContext tctx = gkoUserInfoService.tctx()

        MapExt usr = tctx.currentUserInfo
        Assert.notNull(usr)?.message( "User is null for login ${tctx.currentLogin} ")

        MapExt user = CloneUtils.clone(usr)

        user.uid = user.login //for backward UI fw compatibility

        List tokens = []
        securityPrivilegeCacheProvider.forEach {
            SecurityPrivilege securityToken ->
                if (permissionService.hasPrivilege([securityToken.token]))
                    tokens << securityToken.token
        }

        Set activities = new HashSet()
        List roles = []
        Set<String> roleCodes = new HashSet<>()
        user.roles = roles
        userInfoRepository.roles(usr).each ( item -> {
            MapExt role = userRoleRepository.getByEntityId(item.toString())
            if ( role == null)
                return
            ((List) role.activities)?.each ( act-> activities.add(act) )
            roleCodes.add(role.code.toString())
            roles.add([
                    code : role.code,
                    name : role.name
            ])
        })

        Map<String, List<String>> viewTokens = [
                'view#request#out-of-office-today'        : ['ALL_MEMBER'],
                'view#request#out-of-office'              : ['ALL_MEMBER'],
                'view#request#all-open-requests'          : ['ALL_MEMBER'],
                'view#request#my-requests'                : ['ALL_MEMBER'],
                'view#request#my-open-requests'           : ['ALL_MEMBER'],
                'view#request#all-request-items'          : ['ALL_MEMBER'],
                'view#request#all-absences'               : ['ALL_MEMBER'],
                'view#request#all-leaves'                 : ['ALL_MEMBER'],
                'view#request#dar-per-day'                : ['ALL_MEMBER'],
                'view#request#requests-to-solve-itsg'     : ['IS_ITSG_HEAD', 'IS_ITSGDIRECTOR', 'IS_ITSGMEMBER'],
                'view#request#requests-to-solve-pmo'      : ['SS_PMO'],
                'view#request#requests-to-solve-ppcg'     : ['FIN_PPCGHEAD', 'FIN_PPCGDIRECTOR', 'FIN_PPCGMEMBER'],
                'view#request#le-requests-to-process-pemg': ['FIN_PEMGMEMBER', 'FIN_PEMGDIRECTOR', 'FIN_PEMGHEAD'],
                'view#request#approved-and-realized-btr'  : ['CASH_CLERK']
        ]

        viewTokens.each { String token, List<String> tokenRoles ->
            if (tokenRoles.any { String roleCode -> roleCodes.contains(roleCode) })
                tokens.add(token)
        }

        String currentUserCode = tctx.currentUser
        if (currentUserCode && approverResolver.getApprovers(currentUserCode).contains(currentUserCode)) {
            tokens.add('view#request#requests-to-approve-other')
            tokens.add('view#request#requests-to-approve-absence')
            tokens.add('view#request#requests-to-approve-leave')
        }

        return [
                buildInfo      : buildInfo.getVersion(),
                languages      : applicationEnvironment.allowedLanguageIds(),
                defaultLanguage: applicationEnvironment.defaultLanguageId,
                tokens         : tokens,
                activities     : activities,
                userInfo       : user,
                maxFileSize    : Integer.parseInt(maxFileSize.replace("MB", "")) * 1024 * 1024,
                maxRequestSize    : Integer.parseInt(maxRequestSize.replace("MB", "")) * 1024 * 1024,
        ]
    }

}
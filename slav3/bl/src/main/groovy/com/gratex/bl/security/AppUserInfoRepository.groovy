package com.gratex.bl.security

import com.gratex.bl.interfaces.security.UserRoleRepository
import com.gratex.bl.interfaces.service.EntityService
import com.gratex.bl.model.EntityModel
import com.gratex.bl.mongo.MongoUserInfoRepository
import com.gratex.bl.object.MapExt
import com.gratex.bl.service.JsonEntityService
import com.gratex.bl.util.MapUtils
import groovy.transform.CompileStatic
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.context.annotation.Lazy
import org.springframework.security.core.Authentication
import org.springframework.security.core.authority.SimpleGrantedAuthority
import org.springframework.security.core.context.SecurityContextHolder
import org.springframework.security.oauth2.core.ClaimAccessor
import org.springframework.security.core.userdetails.User

@CompileStatic
class AppUserInfoRepository extends MongoUserInfoRepository {
    AppUserInfoRepository(EntityModel modelBean) {
        super(modelBean)
    }

    @Override
    boolean authorizeUser(MapExt userInfo) {
        userInfo['workflow.state'] == "active"
    }

    @Autowired
    UserRoleRepository userRoleRepository

    @Lazy
    @Autowired
    EntityService slaUserInfoService

    @Override
    List<String> roles(MapExt map) {
        List<String> userRoles = (List<String>)map.get('roles')
        Set<String> join = userRoles == null ? new HashSet<String>() : new HashSet<String>(userRoles)

        Authentication authentication = SecurityContextHolder.context.getAuthentication()
        if ( authentication != null ) {
            Object principal = authentication.getPrincipal()
            if ( principal instanceof ClaimAccessor) {
                Map claims = principal.getClaims()
                def gr = claims["groups"] as List<String>
                if (gr == null) {
                    gr = ['CUSTOMER']
                }
                Set<String> groups = new HashSet(gr)

                List<MapExt> roles = userRoleRepository.find().toArray()
                for (r in roles) {
                    if (groups.contains(r.code)) {
                        join.add(r.code.toString())
                    }
                }
            } else if (principal instanceof User ) {
                join.addAll (
                        principal.authorities.findResults( item-> item instanceof SimpleGrantedAuthority ? item.toString() : null ))
            }
        }


        def code = map.get('code')
        def e = slaUserInfoService.repository.getByEntityId(code)
        def newRolesList = new ArrayList<String>(join)
        def oldRolesList = (ArrayList<String>)(e.roles ? e.roles : [])

        if (newRolesList.toSet() != oldRolesList.toSet()) {
            slaUserInfoService.update(code, ["roles" : newRolesList])
        }

        return newRolesList
    }
}
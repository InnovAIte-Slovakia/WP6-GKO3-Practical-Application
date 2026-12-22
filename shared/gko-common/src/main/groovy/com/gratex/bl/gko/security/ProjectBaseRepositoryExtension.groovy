package com.gratex.bl.gko.security

import com.gratex.bl.interfaces.TransactionContext
import com.gratex.bl.interfaces.security.PermissionService
import com.gratex.bl.repository.CoreEntityRepositoryExtension
import com.mongodb.client.model.Filters
import groovy.transform.CompileStatic
import org.bson.conversions.Bson
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.stereotype.Component

@Component
@CompileStatic
class ProjectBaseRepositoryExtension extends CoreEntityRepositoryExtension{

    @Autowired
    PermissionService permissionService

    @Autowired
    UserProjectSecurityCache userProjectSecurityCache

    String projectPropertyName

    @Override
    Bson securityFilter(TransactionContext tctx) {

        if (permissionService.hasPrivilege('pm#office', 'sla#office', 'pm#controlling' ))
            return null

        //TODO: is in cache
        UserProjectSecurity cachedProjects = userProjectSecurityCache.get(tctx.currentUser)
        Collection<String> projects = cachedProjects.memberProjects
        if ( !projects ){
            projects = ['N/A']
        }

        return Filters.in(projectPropertyName, projects  )

    }

}

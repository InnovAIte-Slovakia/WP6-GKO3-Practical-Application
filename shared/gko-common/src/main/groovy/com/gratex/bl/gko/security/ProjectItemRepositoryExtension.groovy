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
class ProjectItemRepositoryExtension extends ProjectBaseRepositoryExtension{

    ProjectItemRepositoryExtension(){
            projectPropertyName = 'parentProject'
        }
}

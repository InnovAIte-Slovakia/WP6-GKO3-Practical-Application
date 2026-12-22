// Generated/modified by AI RooCode 3.51.1, used model google/claude-sonnet-4-6
package com.gratex.bl.gko

import com.gratex.bl.exception.FrameworkException
import com.gratex.bl.exception.code.ApplicationExceptions
import com.gratex.bl.gko.security.UserProjectSecurity
import com.gratex.bl.gko.security.UserProjectSecurityCache
import com.gratex.bl.interfaces.EntityContext
import com.gratex.bl.interfaces.persistence.EntityRepository
import com.gratex.bl.interfaces.security.PermissionService
import com.gratex.bl.model.EntityModel
import groovy.transform.CompileStatic
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.context.annotation.Lazy
import org.springframework.stereotype.Component

import static com.gratex.bl.dsl.DslFactory.*

@CompileStatic
@Component
class ProjectModel extends EntityModel implements ClassTypeHierarchy {
    @Autowired
    ProjectEntityInterface projectEntityInterface

    @Autowired
    ProjectItemEstimateInterface projectItemEstimateInterface

    @Autowired
    ProjectSlaItemInterface projectSlaItemInterface

    @Autowired
    EntityRepository companyRepository

    @Autowired
    MigrationInterface migrationInterface

    @Autowired
    MigrationSlaInterface migrationSlaInterface

    @Autowired
    EntityRepository applicationFeatureRepository

    @Autowired @Lazy
    UserProjectSecurityCache userProjectSecurityCache

    @Autowired
    PermissionService permissionService

    void checkWritePermissionsPmo(EntityContext ctx, String projectProperty = 'project') {
        checkWritePermissions( ctx, projectProperty, ['pm#office'])
    }

    void checkWritePermissionsSla(EntityContext ctx, String projectProperty = 'project') {
        checkWritePermissions( ctx, projectProperty, ['sla#office'])
    }

    void checkWritePermissions(EntityContext ctx, String projectProperty, List<String> adminTokens) {

        if ( permissionService.hasPrivilege(adminTokens)  )
            return

        UserProjectSecurity cachedProjects = userProjectSecurityCache.get(ctx.transactionContext.currentUser)

        if ( !cachedProjects.adminProjects.contains(ctx.entityMap.string(projectProperty)) )
            throw new FrameworkException(ApplicationExceptions.INSUFFICIENT_PRIVILEGES)
    }

    @Override
    def init() {
        from ( projectEntityInterface.model, projectItemEstimateInterface.model, projectSlaItemInterface.model,
                migrationInterface.model,
                migrationSlaInterface.model,
                object([
                        code: string().dbRequired().entityId().createIndex(true).regexp ( '^[a-zA-Z0-9_-]+$')
                                .name("Entity Id")
                                .description("Unique entity identifier (primary key)"),
                    "customer": string().ref(companyRepository).required()
                        .description("The customer company this project is being delivered for. References the company code table."),
                    "providerCompany": string().ref(companyRepository)
                        .description("The provider (supplier) company responsible for delivering this project. References the company code table."),
                    "slaProject": bool()
                        .description("Indicates whether this project is governed by a Service Level Agreement (SLA). When true, SLA tracking and reporting apply."),
                    "applicationFeatures": array(string().ref(applicationFeatureRepository))
                        .description("Application features enabled for this project. References the application feature code table.")
                ])
        ).exclude(['parentMilestone']).override('parentItem', item->
                item.asProperty().required(false).deleteRule('parentItemRemoved', ctx -> {
                    //TODO: special calculation of path
                    if (ctx.originalEntity.list('path')) {
                        ctx.error('not implemented special project path calculation')
                    }
                })

        )
                .json(false)
                .description("Entity model for a top-level project (classType PRJ). Combines project item, estimate, and SLA interfaces with project-specific fields: the customer company, the provider company, and an SLA flag.")
    }

    @Override
    List<String> getParentClassTypes() {
        return ['PRJ']
    }

    @Override
    String getClassType() {
        return 'PRJ'
    }
}

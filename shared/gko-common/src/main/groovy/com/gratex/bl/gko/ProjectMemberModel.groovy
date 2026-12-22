// Generated/modified by AI Kilo Code 7.8.1-gratex-019, used model litellm/deepseek-v4.1-flash
// Modified by AI Kilo Code 7.8.40, used model deepseek-v4.1-flash: generate the PMB code only when the caller did not provide one, so JSON data imports with explicit codes are not queued twice and do not fail with a duplicate primary key
package com.gratex.bl.gko

import com.gratex.bl.exception.FrameworkException
import com.gratex.bl.exception.code.ApplicationExceptions
import com.gratex.bl.gko.security.UserProjectSecurity
import com.gratex.bl.gko.security.UserProjectSecurityCache
import com.gratex.bl.interfaces.EntityContext
import com.gratex.bl.interfaces.persistence.EntityRepository
import com.gratex.bl.model.EntityModel
import com.gratex.bl.object.ListExt
import com.gratex.bl.object.MapExt
import com.gratex.bl.utils.GkoUtils
import groovy.transform.CompileStatic
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.context.annotation.Lazy
import org.springframework.stereotype.Component

import static com.gratex.bl.dsl.DslFactory.*


@CompileStatic
@Component
/**
 * Represents implementation task during the implementation phase, delivery will be the application build
 */
class ProjectMemberModel extends EntityModel {

    @Autowired
    GkoEnumEntity gkoEnumEntity

    @Autowired @Lazy
    ProjectModel projectModel

    @Autowired @Lazy
    EntityRepository projectRepository

    @Autowired
    EntityRepository allUserInfoRepository

    @Autowired
    EntityRepository projectRoleRepository

    @Autowired @Lazy
    UserProjectSecurityCache userProjectSecurityCache

    @Override
    def init() {
        from ( gkoEnumEntity.model,
                object([
                        project : string().required().ref(projectRepository).createCacheIndex()
                                .name('Project')
                                .description('The project this member belongs to; scoped per-project with a cache index for fast lookup'),
                        user :    string().ref(allUserInfoRepository).required()
                                .name('User')
                                .description('The team member user assigned to this project'),
                        //role - role urcene pre ocenovanie
                        role : string().ref(reference(projectRoleRepository)
                                .predicate(function('sameProjects')
                                        .name('Same Projects')
                                        .description('Validates that the selected role is defined on the current project or one of its ancestor projects; prevents cross-project role assignment'), ctx -> {
                                    String directProjectCode = ctx.entityMap.string('project')
                                    MapExt directProject = projectRepository.getByEntityId(directProjectCode)
                                    List<String> projectCodes = [directProjectCode]

                                    ListExt<MapExt> path = directProject.list('path')
                                    if ( path != null )
                                        for ( item in path)
                                            projectCodes.add(item.string('parentId'))

                                    if ( !projectCodes.contains(ctx.refEntity.string('project'))) {
                                        ctx.error("Project role must be defined on the projects $projectCodes")
                                        return false
                                    }

                                    return true
                                }))
                                .name('Role')
                                .description('The project role assigned to this member for work estimation and billing; must be defined on the current project or one of its ancestor projects'),
                        admin : bool().required().defaultValue(false)
                                .name('Admin')
                                .description('Indicates this member has administrative rights on the project including SLA items, should be appointed if SLA part is driven mainly by local project admin, not by SLA office'),
                        approver : bool().required().defaultValue(false)
                                .name('Approver')
                                .description('Indicates this member can approve tasks on the project'),
                        tester : bool().required().defaultValue(false)
                                .name('Tester')
                                .description('Indicates this member performs testing activities on the project'),
                        solver : bool().required().defaultValue(false)
                                .name('Solver')
                                .description('Indicates this member can be assigned as a solver for tasks and SLA items'),
                        analyst : bool().required().defaultValue(false)
                                .name('Analyst')
                                .description('Indicates this member performs analysis work on the project'),

                        //SLA
                        supervisor : bool().required().defaultValue(false)
                                .name('Supervisor')
                                .description('Indicates this member acts as a supervisor for SLA items on the project'),
                        salesUser : bool().required().defaultValue(false)
                                .name('Sales User')
                                .description('Indicates this member has a sales role on the project'),
                ]).name('Project Member').description('Represents a team member assigned to a project with their role and permission flags (admin, approver, tester, solver, analyst, supervisor, sales)')
        ).exclude(['name']).json(false)
                .initRule(function('generateId')
                        .name('Generate Id')
                        .description('Generates a unique project member code with prefix PMB using GkoUtils.generateEntityCode'), ctx -> {
                    Map map = (Map) ctx.entity
                    if (!map.code)
                        map.code = GkoUtils.generateEntityCode(ctx, 'PMB')
                })
                .inputValidation('checkWritePermissions', ctx -> {
                    projectModel.checkWritePermissionsPmo(ctx)
                })
        .saveRule('releaseUserProjectCache', ctx ->
                userProjectSecurityCache.release(ctx.entityMap.user)
        )
    }


}

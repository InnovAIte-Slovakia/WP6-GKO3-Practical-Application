// Generated/modified by AI Kilo Code 7.8.27, used model litellm/deepseek-v4.1-flash
package com.gratex.bl.security

import com.gratex.bl.exception.FrameworkException
import com.gratex.bl.exception.code.ApplicationExceptions
import com.gratex.bl.interfaces.persistence.EntityRepository
import com.gratex.bl.interfaces.security.PermissionService
import com.gratex.bl.model.WorkflowModel
import com.gratex.bl.object.MapExt
import com.mongodb.client.model.Filters
import groovy.transform.CompileStatic
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.stereotype.Component

import static com.gratex.bl.dsl.DslFactory.*

@Component
@CompileStatic
class AppUserInfoWorkflow extends WorkflowModel {

    @Autowired
    GkoAppUserInfo appUserInfo

    @Autowired
    PermissionService permissionService

    @Autowired(required = false)
    EntityRepository taskRepository

    @Autowired(required = false)
    EntityRepository employmentTerminationRepository

    @Override
    def init() {
        //todo - moze spravovat ss.pmo, nastavit security allow(
        workflow()
                .name( 'User Workflow')
                .model ( appUserInfo.model.include([ '_revision']))
                .start ( action().state('active') )
                .states ([
                        'active' : state().actions ([
                                        disable : action().state( 'disabled')
                                                .rule(function('requireNoOpenTasks')
                                                        .name('Require No Open Tasks')
                                                        .description('''\
A user can be disabled only when they are not the solver of any task in the initial or inProgress state,
unless an approved Employment Termination (ETR) exists for that user. Otherwise the transition is rejected
with the codes of the open tasks.'''), ctx -> {
                                                    String userCode = (String) ctx.valueMap.get('code')
                                                    if (!userCode || taskRepository == null) {
                                                        return
                                                    }

                                                    List<MapExt> openTasks = taskRepository.find(Filters.and(
                                                            Filters.eq('solver', userCode),
                                                            Filters.in('workflow.state', ['initial', 'inProgress'])))
                                                            .securityFilter(false)
                                                            .toArray()

                                                    if (!openTasks) {
                                                        return
                                                    }

                                                    boolean approvedEtr = employmentTerminationRepository != null &&
                                                            employmentTerminationRepository.find(Filters.and(
                                                                    Filters.eq('requester', userCode),
                                                                    Filters.eq('workflow.state', 'approved')))
                                                                    .securityFilter(false)
                                                                    .first() != null

                                                    if (!approvedEtr) {
                                                        String codes = openTasks.collect { MapExt task -> task.string('code') }.join(', ')
                                                        throw new FrameworkException(ApplicationExceptions.INTERNAL_VALIDATION_ERROR, null, null,
                                                                "User cannot be disabled because they have open tasks and no approved Employment Termination (ETR): $codes")
                                                    }
                                                }),
                                        update : action().state("active")
                                                .model( appUserInfo.model)
                                                .internal()


                        ]),
                        'disabled' : state().actions([
                                        activate :action().state('active')
                                        ])


                ])

    }

}

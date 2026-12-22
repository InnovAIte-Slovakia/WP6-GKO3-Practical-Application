package com.gratex.bl.security

import com.gratex.bl.interfaces.security.PermissionService
import com.gratex.bl.model.WorkflowModel
import groovy.transform.CompileStatic
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.stereotype.Component
import static com.gratex.bl.dsl.DslFactory.*

@Component
@CompileStatic
class AppUserInfoWorkflow extends WorkflowModel {

    @Autowired
    SlaAppUserInfo appUserInfo

    @Autowired
    PermissionService permissionService


    protected boolean allowUpdate(Map entity) {
        Map wf = (Map) entity.workflow
        wf.state == 'active' && permissionService.hasPrivilege('user#write')
    }


    @Override
    def init() {
        //todo - moze spravovat ss.pmo, nastavit security allow(
        workflow()
                .name( 'User Workflow')
                .model ( appUserInfo.model.include([ '_revision']))
                .start ( action().state('active'))
                .states ([
                        'active' : state().actions ([
                                        disable : action().state( 'disabled'),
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

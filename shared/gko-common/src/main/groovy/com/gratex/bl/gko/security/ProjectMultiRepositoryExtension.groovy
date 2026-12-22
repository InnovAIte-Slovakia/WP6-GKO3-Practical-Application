package com.gratex.bl.gko.security


import groovy.transform.CompileStatic
import org.springframework.stereotype.Component

@Component
@CompileStatic
class ProjectMultiRepositoryExtension extends ProjectBaseRepositoryExtension{

    ProjectMultiRepositoryExtension(){
            projectPropertyName = 'projects'
        }
}

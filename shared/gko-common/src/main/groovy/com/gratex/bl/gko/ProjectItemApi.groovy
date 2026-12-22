package com.gratex.bl.gko


import com.gratex.bl.interfaces.persistence.EntityRepository
import com.gratex.bl.interfaces.service.EntityService
import groovy.transform.CompileStatic
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.context.annotation.Lazy
import org.springframework.stereotype.Component

/**
 * Model with common attributes of all project items. Serves as a common read only/calculated data source when query is needed across project items of different types.
 */
@CompileStatic
@Component
class ProjectItemApi {

    @Autowired @Lazy
    EntityService projectService, milestoneService,
                  taskService, bugService, chrService, supportService,
                  slaBugService, slaChrService, slaSupportService


    EntityService serviceByClass(String classType) {
        switch (classType) {
            case 'PRJ' -> projectService
            case 'MIL' -> milestoneService

            case 'TSK' -> taskService
            case 'BUG' -> bugService

            case 'CHR' -> chrService
            case 'SUP' -> supportService

            case 'SBUG' -> slaBugService
            case 'SCHR' -> slaChrService
            case 'SSUP' -> slaSupportService
        }
    }

    EntityRepository repoByClass(String classType) {
        return serviceByClass(classType).repository
    }
}

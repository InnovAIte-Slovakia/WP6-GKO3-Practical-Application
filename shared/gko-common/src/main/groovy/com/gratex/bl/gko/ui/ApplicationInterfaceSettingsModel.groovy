package com.gratex.bl.gko.ui

import com.gratex.bl.interfaces.persistence.EntityRepository
import com.gratex.bl.model.CoreEntity
import com.gratex.bl.model.EntityModel
import groovy.transform.CompileStatic
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.stereotype.Component

import static com.gratex.bl.dsl.DslFactory.*

@CompileStatic
@Component
class ApplicationInterfaceSettingsModel extends EntityModel {

    @Override
    def init() {
        from(
                object([
                        code: string().required().entityId().createIndex(true),
                        settings : json()
                ])
        ).json(false)
    }
}
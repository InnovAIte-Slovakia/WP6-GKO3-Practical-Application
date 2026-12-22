package com.gratex.bl.gko.iso

import com.gratex.bl.gko.ClassType
import com.gratex.bl.interfaces.persistence.EntityRepository
import com.gratex.bl.interfaces.security.UserInfoRepository
import com.gratex.bl.model.EntityModel
import com.gratex.bl.utils.GkoUtils
import groovy.transform.CompileStatic
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.stereotype.Component

import static com.gratex.bl.dsl.DslFactory.*

/**
 * ISO Incident (INC).
 *
 * IMPORTANT: legacy model referenced SuspectedIncident (SINC). Customer requested to remove SINC,
 * therefore this model does NOT reference suspectedIncident.
 */
@CompileStatic
@Component
class IncidentModel extends EntityModel implements ClassType {

    @Autowired
    IsoDocumentInterface isoDocumentInterface

    @Autowired(required = false)
    UserInfoRepository userInfoRepository

    @Autowired(required = false)
    EntityRepository importanceRepository

    @Autowired(required = false)
    EntityRepository incidentCategoryRepository

    @Autowired(required = false)
    EntityRepository typeOfIncidentRepository

    @Autowired(required = false)
    EntityRepository sourceRepository

    @Override
    def init() {
        from(
                isoDocumentInterface.model,
                object([
                        dateOfIncident      : dateTime(),
                        accidentEnd         : dateTime(),
                        transitionToNormal  : dateTime(),

                        //description         : noteModel.model,
                        place               : string(),
                        reason              : string(),

                        owner               : string().ref(userInfoRepository),
                        importance          : string().ref(importanceRepository),
                        incidentCategory    : string().ref(incidentCategoryRepository),
                        typeOfIncident      : string().ref(typeOfIncidentRepository),
                ])
        ).json(false)
                .initRule('generateId', ctx -> {
                    Map map = (Map) ctx.entity
                    map.code = GkoUtils.generateEntityCode(ctx, getClassType())
                })
    }

    @Override
    String getClassType() { 'INC' }
}
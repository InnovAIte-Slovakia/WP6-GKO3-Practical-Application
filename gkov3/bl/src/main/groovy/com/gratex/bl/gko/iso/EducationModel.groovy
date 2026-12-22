package com.gratex.bl.gko.iso

import com.gratex.bl.gko.ClassType
import com.gratex.bl.interfaces.persistence.EntityRepository
import com.gratex.bl.interfaces.security.UserInfoRepository
import com.gratex.bl.model.EntityModel
import com.gratex.bl.utils.GkoUtils
import groovy.transform.CompileStatic
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.context.annotation.Lazy
import org.springframework.stereotype.Component

import static com.gratex.bl.dsl.DslFactory.*

/**
 * ISO Education (EDU).
 *
 * Note: legacy entity had rich Description attachment (eduAttachment). We keep it as string placeholder.
 */
@CompileStatic
@Component
class EducationModel extends EntityModel implements ClassType {

    @Autowired
    IsoDocumentInterface isoDocumentInterface

    @Autowired(required = false)
    UserInfoRepository userInfoRepository

    @Autowired(required = false)
    EntityRepository educationCategoryRepository

    @Autowired(required = false)
    EntityRepository educationProgramRepository

    @Autowired(required = false)
    EntityRepository programNameRepository

    @Autowired
    @Lazy
    EntityRepository purchaseRepository

    @Override
    def init() {
        from(
                isoDocumentInterface.model.exclude(['name']),
                object([
                        educationCategory: string().ref(educationCategoryRepository),
                        owner            : string().ref(userInfoRepository),
                        educationProgram : string().ref(educationProgramRepository),
                        programName      : string().ref(programNameRepository),
                        realizationDate  : date(),
                        isoValidFrom     : date(),
                        isoValidTo       : date(),

                        //Poznamka : nasjkor vznikne PUR na kurz/certifikat. Ked spravia kurz (neskor), tak potom si zaeviduju, ze na ktore PUR sa kurz odkazuje
                        purchase         : array(string().ref(purchaseRepository)),
                ])
        ).json(false)
                .initRule('generateId', ctx -> {
                    Map map = (Map) ctx.entity
                    map.code = GkoUtils.generateEntityCode(ctx, getClassType())
                })
    }

    @Override
    String getClassType() { 'EDU' }
}

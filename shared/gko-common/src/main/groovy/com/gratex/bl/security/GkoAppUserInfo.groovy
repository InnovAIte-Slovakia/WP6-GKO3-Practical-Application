package com.gratex.bl.security

import com.gratex.bl.dsl.DslObject
import com.gratex.bl.gko.ClassType
import com.gratex.bl.interfaces.persistence.EntityRepository
import com.gratex.bl.interfaces.security.UserInfoRepository
import com.gratex.bl.utils.GkoUtils
import groovy.transform.CompileStatic
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.context.annotation.Lazy
import org.springframework.stereotype.Component

import static com.gratex.bl.dsl.DslFactory.*

@Component
@CompileStatic
class GkoAppUserInfo extends AppUserInfo implements ClassType {

    @Autowired @Lazy
    UserInfoRepository userInfoRepository

    @Autowired
    EntityRepository departmentRepository

    @Autowired
    EntityRepository divisionRepository

//    @Autowired
//    EntityRepository expertCategoryRepository
//
//    @Autowired
//    EntityRepository expertLevelRepository

    @Override
    def init() {
        DslObject base = ((DslObject) super.init()).exclude(['internal'])

        from(base,
                object([
                        workingHours           : string().ref(workingHoursRepository),
                        pboNote                : commentField('pboNote', 'PBO Note'),
                        teamLeaderNote         : commentField('teamLeaderNote', 'Team Leader Note'),
                        userNote               : commentField('userNote', 'User Note'),
                department: string().ref(departmentRepository),
                division   : string().ref(divisionRepository),
                oouAbsolvedOn          : date(),
                initialGtiTraining     : date(),
                startDate              : date(),
                terminationDate        : date(),
                personalId             : string().name('personal id'),
                inactivityReason       : string().name('inactivity reason'),
                seniorExecutives       : array(string().ref(userInfoRepository)).name('senior executives'),
                excludedFromWorkReport : bool().name('excluded from work report'),
        ])).json(false).initRule(function('generateId')
                .name('Generate Id')
                .description('''Generates a unique entity code for the request by calling GkoUtils.generateEntityCode with the class type discriminator of the target entity (e.g. LE, BTR, DAR).
The code is written to the entity map and serves as the human-readable identifier for the request.'''), ctx -> {
            String classType = ((ClassType) ctx.repository.modelBean).classType
            Map map = (Map) ctx.entity
            if ( !map.code )
                map.code = GkoUtils.generateEntityCode(ctx, classType)
        })
    }

    @Override
    String getClassType() {
        return "USR"
    }
}

package com.gratex.bl.gko.iso

import com.gratex.bl.gko.ClassType
import com.gratex.bl.gko.CommentField
import com.gratex.bl.gko.CommentModel
import com.gratex.bl.interfaces.persistence.EntityRepository
import com.gratex.bl.interfaces.security.UserInfoRepository
import com.gratex.bl.model.EntityModel
import com.gratex.bl.model.HistoryInterface
import com.gratex.bl.utils.GkoUtils
import groovy.transform.CompileStatic
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.stereotype.Component

import static com.gratex.bl.dsl.DslFactory.*

@CompileStatic
@Component
class AuditModel extends EntityModel implements ClassType, CommentField {

    @Autowired
    IsoDocumentInterface isoDocumentInterface

    @Autowired(required = false)
    UserInfoRepository userInfoRepository

    @Autowired
    EntityRepository auditedStandardsRepository

    @Autowired
    EntityRepository auditTypeRepository

    @Autowired
    CommentModel commentModel

    @Autowired
    HistoryInterface historyInterface

    @Override
    def init() {
        from(historyInterface.model,
                isoDocumentInterface.model,
                object([
                        auditedStandards    : array(string().ref(auditedStandardsRepository)),
                        auditors     : string(),
                        auditType    : string().ref(auditTypeRepository),
                        leader       : string().ref(userInfoRepository).required(),
                        plannedStart : dateTime().required(),
                        plannedEnd   : dateTime().required(),
                        processOwners: array(string().ref(userInfoRepository)),
                        team         : array(string().ref(userInfoRepository)),

                        scheduleNote     : commentField('schedule', 'Schedule'),
                        reportNote       : commentField('report', 'Report'),
                        certificateNote  : commentField('certificate', 'Certificate')
                ])
        ).json(false)
        .initRule('generateId', ctx -> {
            Map map = (Map) ctx.entity
            map.code = GkoUtils.generateEntityCode(ctx, getClassType())
        })
    }

    @Override
    String getClassType() { return 'ADT' }
}

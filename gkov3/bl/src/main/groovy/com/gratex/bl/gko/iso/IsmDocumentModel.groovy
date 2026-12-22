package com.gratex.bl.gko.iso

import com.gratex.bl.gko.ClassType
import com.gratex.bl.gko.CommentField
import com.gratex.bl.gko.CommentModel
import com.gratex.bl.interfaces.persistence.EntityRepository
import com.gratex.bl.interfaces.security.UserInfoRepository
import com.gratex.bl.model.EntityModel
import com.gratex.bl.utils.GkoUtils
import groovy.transform.CompileStatic
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.stereotype.Component

import static com.gratex.bl.dsl.DslFactory.*

/**
 * ISO ISM Document (ISMDOC).
 */
@CompileStatic
@Component
class IsmDocumentModel extends EntityModel implements ClassType, CommentField  {

    @Autowired
    IsoDocumentInterface isoDocumentInterface

    @Autowired(required = false)
    EntityRepository documentTypeRepository

    @Autowired(required = false)
    EntityRepository processRepository

    @Autowired(required = false)
    UserInfoRepository userInfoRepository

    @Autowired
    CommentModel commentModel

    @Override
    def init() {
        from(
                isoDocumentInterface.model,
                object([
                        documentType        : string().ref(documentTypeRepository),
                        editionDate         : date(),
                        process             : array(string().ref(processRepository)),
                        responsibleExecutor : string().ref(userInfoRepository),
                        changesNote         : commentField('changes', 'Changes', 'Changes'),
                        attachmentNote      : commentField('attachment', 'Attachment', 'Attachment'),
                ])
        ).json(false)
                .initRule('generateId', ctx -> {
                    Map map = (Map) ctx.entity
                    map.code = GkoUtils.generateEntityCode(ctx, getClassType())
                })
    }

    @Override
    String getClassType() { 'ISMDOC' }
}